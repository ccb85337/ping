package com.ciric.util;
import com.ciric.bean.ScanType;
import com.rfid.hard1.HardwareInfo;

import rfid.lib.client.RfidClient;
import rfid.lib.client.RfidException;
import rfid.lib.client.ScanCycleDataReceiver;
import rfid.lib.client.bean.EPC;
import rfid.lib.client.utils.CommunicateShell;
import rfid.lib.client.utils.Messager;
import com.rfid.hard1.Power;
import android.content.Context;
import android.os.Handler;
import android.text.TextUtils;
import android.util.Log;
import android.widget.Toast;

public class CopyOfRfidReader {
	private static RfidClient rfid;
	private static Context context;
	private static Handler handler;
	private static int power 		= 30;
	private static int sleeptime 	= 1;
	public CopyOfRfidReader(Context _context,Handler _handler,int _power,int _sleeptime){
		context 	= _context;
		handler 	= _handler;
		power 		= _power;
		sleeptime 	= _sleeptime;
		initReader();
	}
	
	
	public void initReader(){
		//上电
		powerOn();
		//延时100毫秒
		delay(100);
		//打开串口
		openDevice();	
		//延时100毫秒
		delay(100);
		//设置功率和休眠时间
		setPower(power,sleeptime);
	}
	
	public void startRead(){
//		if(!checkDevice()) return;	
		Sound.vibrate_ms(context,100);
		new Thread(){
			@Override
			public void run() {
				// TODO Auto-generated method stub
				super.run();
				try {
					if (rfid != null) {
						Log.e("RFID status","running");
						if (ScanType.EPC.equals("EPC")) {
							Log.e("scantype","epc");
							rfid.scanCycle(new ScanCycleDataReceiver() {
	
								
								public void onScanCycleDataReceived(EPC epc) {
									String data = epc.getEpc();
									Log.e("data",data);
									if (!TextUtils.isEmpty(data)) {
										
										String info = "";
										info += epc.getPc();
										info += "--BB--" + epc.getEpc();
										if (epc.isHaveRSSI()) {
											info += "--BB--" + epc.getRssi();
										} else {
											info += "--BB--" + "NONE";
										}
										Messager.send(handler, 0x02, info);
									}
								}
	
								
								public void receiveException(RfidException ex) {
									//ac.writeLog(" scanCycleWithRSSI-ScanCycleDataReceiver-receiveException", ex);
								}
							});
						}
					}else{
						Log.e("RFID status","null");
					}
				} catch (RfidException e) {
					//ac.writeLog(" rfid.scanCycleWithRSSI", e);
				}
			}			
		}.start();
	}
	
	public void stopRead(){
		try {
			boolean re = rfid.scanCycleStop(1000);
			if(re){
				Sound.vibrate_ms(context,100);
			}
		} catch (RfidException e) {
			// TODO Auto-generated catch block
			e.printStackTrace();
		}
	}
	
	public void setPower(int power,int sleeptime){
		try {
			rfid.setPower(power, 1000);
			rfid.setSleepTime(sleeptime, 1000);
		} catch (RfidException e) {
			// TODO Auto-generated catch block
			System.out.println("设置功率失败!");
			e.printStackTrace();
		}
	}
	
	public boolean checkDevice(){
//		try {
//			if(rfid.opened()){
//				return true;
//			}else{
//				Toast.makeText(context, "读写器打开失败，请3s后再尝试", Toast.LENGTH_SHORT).show();
				openDevice();
				return true;
//			}
//		} catch (RfidException e) {
//			// TODO Auto-generated catch block
//			e.printStackTrace();
//		}
//		return false;
	}
	
	public void openDevice(){
		try {
			rfid = RfidClient.getInstance();
			if (rfid != null) {
				try {
					if(HardwareInfo.isNewHardware()){
						rfid.openDevice("UHFRfid305", "/dev/ttyHSL1");
					}else{
						rfid.openDevice("UHFRfid305", "/dev/ttyMSM2");
					}
					
				} catch (RfidException e1) {
					//writeLog(" rfid.openDevice()", e1);
					e1.printStackTrace();
				}				
			}
		} catch (RfidException e) {
			System.out.println("获取RFID发生错误!");
			e.printStackTrace();
		}
	}
	
	public void closeDevice(){
		try {
			rfid.closeDevice();
		} catch (RfidException e) {
			// TODO Auto-generated catch block
			e.printStackTrace();
		}
	}
	
	public void powerOn(){
		// 电源开启
		Power.on();
	}
	
	public void powerDown(){
		Power.off();
	}
	
	public void delay(long timeMS){
		try {
			Thread.sleep(timeMS);
		} catch (InterruptedException e) {
			e.printStackTrace();
		}
	}
}
