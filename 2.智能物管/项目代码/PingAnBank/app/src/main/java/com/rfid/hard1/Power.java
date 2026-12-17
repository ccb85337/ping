package com.rfid.hard1;

import java.io.IOException;

import rfid.lib.client.utils.CommunicateShell;
/**
 * 电源操作工具类.<br>
 * <br>
 * CreateDate: 2015-7-25<br>
 * Copyright: Copyright(c) 2015-7-25<br>
 * 
 * @since v1.0.0
 * @Description 2015-7-25::创建此类</br>
 */
public class Power {
	/**
	 * 开启电源.<br>
	 * <br>
	 * 
	 * @Description 2015-7-25::创建此方法</br>
	 */
	public static void on() {
		if (HardwareInfo.isNewHardware()) {
			try {
				System.out.println("电源开");
				CommunicateShell
						.postShellComm("echo off > /sys/class/gpio_switch/gpio_fucn4");// 切换到超高频
				CommunicateShell
						.postShellComm("echo on >/sys/class/gpio_switch/vbat_en");// Vbat
				try {
					Thread.sleep(100);
				} catch (InterruptedException e) {
				}
				CommunicateShell
						.postShellComm("echo on >/sys/class/gpio_switch/usb_dc_en");// 5V电源
				CommunicateShell
						.postShellComm("echo on > /sys/class/gpio_switch/gpio_fucn2");// 超高频使能
			} catch (IOException e) {
				e.printStackTrace();
			}
		} else {
			try {
				CommunicateShell.postShellComm("echo on >/proc/usb_dc_en");// 3v电源
				CommunicateShell.postShellComm("echo on >/proc/vbat_en");// 3v电源
				CommunicateShell.postShellComm("echo on >/proc/gpio127_ctl");// 16脚
			} catch (IOException e) {
				e.printStackTrace();
			}
			
			// GPIO调为RFID方式
			try {
				Thread.sleep(80);
				CommunicateShell.postShellComm("echo off >/proc/gpio77_ctl");
				CommunicateShell.postShellComm("echo off >/proc/gpio130_ctl");
				CommunicateShell.postShellComm("echo off >/proc/gpio76_ctl");
			} catch (Exception e) {
				e.printStackTrace();
			}
		}
	}

	/**
	 * 关闭电源.<br>
	 * <br>
	 * 
	 * @Description 2015-7-25::创建此方法</br>
	 */
	public static void off() {
		if (HardwareInfo.isNewHardware()) {
			try {
				CommunicateShell
						.postShellComm("echo off > /sys/class/gpio_switch/gpio_fucn2");// 超高频使能
																						// 关
				CommunicateShell
						.postShellComm("echo off >/sys/class/gpio_switch/usb_dc_en");// 5V电源
				try {
					Thread.sleep(100);
				} catch (InterruptedException e) {
				}
				CommunicateShell
						.postShellComm("echo off >/sys/class/gpio_switch/vbat_en");// Vbat
				System.out.println("电源关");
			} catch (IOException e) {
				e.printStackTrace();
			}
		} else {
			try {
				CommunicateShell.postShellComm("echo off >/proc/gpio127_ctl");// 16脚
				CommunicateShell.postShellComm("echo off >/proc/usb_dc_en");// 3v电源
				CommunicateShell.postShellComm("echo off >/proc/vbat_en");// 3v电源
			} catch (IOException e) {
				e.printStackTrace();
			}
		}
	}
}
