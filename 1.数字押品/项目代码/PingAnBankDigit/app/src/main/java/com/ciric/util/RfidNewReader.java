package com.ciric.util;
import java.util.HashMap;

import com.ciric.activity.CrashApplication;
import com.ciric.bean.ScanType;
import com.rfid.hard1.HardwareInfo;

import rfid.lib.client.RfidClient;
import rfid.lib.client.RfidException;
import rfid.lib.client.ScanCycleDataReceiver;
import rfid.lib.client.bean.EPC;
import rfid.lib.client.utils.Messager;

import com.rfid.hard1.Power;
import com.rscja.deviceapi.RFIDWithUHFUART;
import com.rscja.deviceapi.entity.UHFTAGInfo;
//import com.rscja.deviceapi.RFIDWithUHF;

import android.app.ProgressDialog;
import android.content.Context;
import android.os.AsyncTask;
import android.os.Handler;
import android.os.Message;
import android.text.TextUtils;
import android.util.Log;
import android.widget.Toast;

public class RfidNewReader {
	private static RfidClient rfid;
	private static Context context;
	private static Handler handler;
	private static int power 		= 30;
	private static int sleeptime 	= 1;
	
//	public RFIDWithUHF mReader;
	public RFIDWithUHFUART mReader;
	private boolean loopFlag = false;//是否正在扫描
	public RfidNewReader(Context _context,Handler _handler,int _power,int _sleeptime){
		context 	= _context;
		handler 	= _handler;
		power 		= _power;
		sleeptime 	= _sleeptime;
		initReader();
	}
	
	public void initReader(){
		if(CrashApplication.isNewDevice){
			try {
//				mReader = RFIDWithUHF.getInstance();
				mReader = RFIDWithUHFUART.getInstance();
			} catch (Exception ex) {
				Toast.makeText(context, "RFID模块不存在",
						Toast.LENGTH_SHORT).show();
				return;
			}
			if (mReader != null) {
				new InitTask().execute();
			}
			return;
		}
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
		if(CrashApplication.isNewDevice){
//			if (mReader.startInventoryTag((byte)0, (byte)0)) {
//				loopFlag = true;
//				new TagThread(0).start();
//			} else {
//				mReader.stopInventory();
//			}
			if (mReader.startInventoryTag()) {
				loopFlag = true;
				new TagThread(0).start();
			} else {
				mReader.stopInventory();
			}
			return;
		}
//		if(!checkDevice()) return;	
		Sound.vibrate_ms(context,100);
		new Thread(){
			@Override
			public void run() {
				super.run();
				try {
					if (rfid != null) {
						Log.e("RFID status","running");
						if (ScanType.EPC.equals("EPC")) {
							Log.e("scantype","epc");
							rfid.scanCycle(new ScanCycleDataReceiver() {
								
								public void onScanCycleDataReceived(EPC epc) {
									String data = epc.getEpc();
//									Log.e("data",data);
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
		if(CrashApplication.isNewDevice){
			if (loopFlag) {
				loopFlag = false;
				if (mReader.stopInventory()) {
				} else {
					//失败
				}
			}
		}
		try {
			boolean re = rfid.scanCycleStop(1000);
			if(re){
				Sound.vibrate_ms(context,100);
			}
		} catch (RfidException e) {
			e.printStackTrace();
		}
	}
	
	public void setPower(int power,int sleeptime){
		try {
			rfid.setPower(power, 1000);
			rfid.setSleepTime(sleeptime, 1000);
		} catch (RfidException e) {
			System.out.println("设置功率失败!");
			e.printStackTrace();
		}
	}
	
	public void openDevice(){
		if(CrashApplication.isNewDevice){
			return;
		}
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
					e1.printStackTrace();
				}				
			}
		} catch (RfidException e) {
			System.out.println("获取RFID发生错误!");
			e.printStackTrace();
		}
	}
	
	public void closeDevice(){
		if(CrashApplication.isNewDevice){
			return;
		}
		try {
			rfid.closeDevice();
		} catch (RfidException e) {
			e.printStackTrace();
		}
	}
	
	public void powerOn(){
		if(CrashApplication.isNewDevice){
			return;
		}
		// 电源开启
		Power.on();
	}
	
	public void powerDown(){
		if(CrashApplication.isNewDevice){
			mReader.free();
			return;
		}
		Power.off();
	}
	
	public void delay(long timeMS){
		try {
			Thread.sleep(timeMS);
		} catch (InterruptedException e) {
			e.printStackTrace();
		}
	}
	////////////////////////////////////////////////////////////////////////////////////////////////////////
	/**
	 * 以下代码为兼容新设备，遵循开闭
	 */
	////////////////////////////////////////////////////////////////////////////////////////////////////////
	/**
	 * 设备上电异步类
	 */	
	public class InitTask extends AsyncTask<String, Integer, Boolean> {
		ProgressDialog mypDialog;
		
		@Override
		protected Boolean doInBackground(String... params) {
			return mReader.init();
		}

		@Override
		protected void onPostExecute(Boolean result) {
			super.onPostExecute(result);

			mypDialog.cancel();

			if (!result) {
//				Toast.makeText(context, "设备上电失败，您需要重启一下软件或设备",
//						Toast.LENGTH_SHORT).show();
			}else{
				mReader.setPower(power);
			}
		}

		@Override
		protected void onPreExecute() {
			// TODO Auto-generated method stub
			super.onPreExecute();

			mypDialog = new ProgressDialog(context);
			mypDialog.setProgressStyle(ProgressDialog.STYLE_SPINNER);
			mypDialog.setMessage("正在检查RFID模块...");
			mypDialog.setCanceledOnTouchOutside(false);
			mypDialog.show();
		}
	}
	
	class TagThread extends Thread {

		private int mBetween = 80;
		HashMap<String, String> map;

		public TagThread(int iBetween) {
			mBetween = iBetween;
		}

		public void run() {
//			String[] res = null;
			while (loopFlag) {
//				res = mReader.readTagFromBuffer();//.readTagFormBuffer();
				UHFTAGInfo res = mReader.readTagFromBuffer();//.readTagFormBuffer();
				if (res != null) {
//					String epcStr = mReader.convertUiiToEPC(res[1]);
					String epcStr = res.getEPC();
					if (!TextUtils.isEmpty(epcStr)) {
						String info = "--BB--" + epcStr + "--BB--";
						Messager.send(handler, 0x02, info);
					}
				}
				try {
					sleep(mBetween);
				} catch (InterruptedException e) {
					e.printStackTrace();
				}
			}
		}
	}
//	public RFIDWithUHF getReader(){
//		return mReader;
//	}
public RFIDWithUHFUART getReader(){
	return mReader;
}
}
