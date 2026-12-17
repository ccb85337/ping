package com.ciric.util;

import android.app.ProgressDialog;
import android.content.Context;
import android.content.SharedPreferences;
import android.os.AsyncTask;
import android.os.Handler;
import android.text.TextUtils;
import android.util.Log;
import android.widget.Toast;

import com.ciric.activity.CrashApplication;
import com.ciric.bean.ScanType;
import com.rfid.hard1.HardwareInfo;
import com.rfid.hard1.Power;
import com.rscja.deviceapi.RFIDWithUHFUART;
import com.rscja.deviceapi.entity.UHFTAGInfo;

import java.util.HashMap;

import org.xmlpull.v1.XmlPullParser;

import rfid.lib.client.RfidClient;
import rfid.lib.client.RfidException;
import rfid.lib.client.ScanCycleDataReceiver;
import rfid.lib.client.bean.EPC;
import rfid.lib.client.type.SerialPortDeviceType;
import rfid.lib.client.type.UHFRfidType;

public class RfidReader {
    private static Context context;
    private static Handler handler;

    /* renamed from: rfid  reason: collision with root package name */
    private static RfidClient f17rfid;
    private boolean loopFlag = false;
    public RFIDWithUHFUART mReader;
    private static int power = 30;
    private static int sleeptime = 1;

    public RfidReader(Context _context, Handler _handler, int _power, int _sleeptime) {
        context = _context;
        handler = _handler;
        sleeptime = _sleeptime;
        SharedPreferences spmysetting = _context.getSharedPreferences("mySetting", 0);
        power = spmysetting.getInt("power", 14) + 10;
        initReader();
    }

    public void initReader() {
        if (CrashApplication.isNewDevice) {
            try {
                mReader = RFIDWithUHFUART.getInstance();
                if (mReader != null) {
                    new InitTask().execute(new String[0]);
                }
            } catch (Exception e) {
                Toast.makeText(context, "RFID模块不存在", Toast.LENGTH_SHORT).show();
            }
        } else {
            new Thread(new Runnable() { // from class: com.ciric.util.RfidReader.1
                @Override // java.lang.Runnable
                public void run() {
                    powerOn();
                    delay(100L);
                    openDevice();
                    delay(100L);
                    setPower(RfidReader.power, RfidReader.sleeptime);
                }
            }).start();
        }
    }

    /* JADX WARN: Type inference failed for: r0v2, types: [com.ciric.util.RfidReader$2] */
    public void startRead() {
        if (!CrashApplication.isNewDevice) {
            Sound.vibrate_ms(context, 100);
            new Thread() { // from class: com.ciric.util.RfidReader.2
                @Override // java.lang.Thread, java.lang.Runnable
                public void run() {
                    super.run();
                    try {
                        if (RfidReader.f17rfid != null) {
                            Log.e("RFID status", "running");
                            if (ScanType.EPC.equals("EPC")) {
                                Log.e("scantype", "epc");
                                RfidReader.f17rfid.scanCycle(new ScanCycleDataReceiver() { // from class: com.ciric.util.RfidReader.2.1
                                    @Override // rfid.lib.client.ScanCycleDataReceiver
                                    public void onScanCycleDataReceived(EPC epc) {
                                        String info;
                                        String data = epc.getEpc();
                                        if (!TextUtils.isEmpty(data)) {
                                            String info2 = String.valueOf(String.valueOf(XmlPullParser.NO_NAMESPACE) + epc.getPc()) + "--BB--" + epc.getEpc();
                                            if (epc.isHaveRSSI()) {
                                                info = String.valueOf(info2) + "--BB--" + epc.getRssi();
                                            } else {
                                                info = String.valueOf(info2) + "--BB--NONE";
                                            }
                                            Messager.send(RfidReader.handler, 2, info);
                                        }
                                    }

                                    @Override // rfid.lib.client.ScanCycleDataReceiver
                                    public void receiveException(RfidException ex) {
                                    }
                                });
                            }
                        } else {
                            Log.e("RFID status", "null");
                        }
                    } catch (RfidException e) {
                    }
                }
            }.start();
        } else if (mReader.startInventoryTag()) {
            loopFlag = true;
            new TagThread(0).start();
        } else {
            mReader.stopInventory();
        }
    }

    public void stopRead() {
        if (!CrashApplication.isNewDevice) {
            try {
                boolean re = f17rfid.scanCycleStop(1000);
                if (re) {
                    Sound.vibrate_ms(context, 100);
                }
            } catch (RfidException e) {
                e.printStackTrace();
            }
        } else if (loopFlag) {
            loopFlag = false;
            mReader.stopInventory();
        }
    }

    public void setPower(int power2, int sleeptime2) {
        if (CrashApplication.isNewDevice) {
            try {
                mReader.setPower(power2);
                int power0 = mReader.getPower();
                Log.e("功率", "新设备功率" + power0);
            } catch (Throwable e) {
                System.out.println("设置功率失败!");
                e.printStackTrace();
            }
        } else {
            try {
                f17rfid.setPower(power2, 1000);
                f17rfid.setSleepTime(sleeptime2, 1000);
                int power = f17rfid.getPower(1000);
                Log.e("功率：", "旧设备功率" + power);
            } catch (RfidException e) {
                System.out.println("设置功率失败!");
                e.printStackTrace();
            }
        }
    }

    /* JADX WARN: Unsupported multi-entry loop pattern (BACK_EDGE: B:11:0x0020 -> B:15:0x0004). Please submit an issue!!! */
    public void openDevice() {
        if (!CrashApplication.isNewDevice) {
            try {
                f17rfid = RfidClient.getInstance();
                if (f17rfid != null) {
                    try {
                        if (HardwareInfo.isNewHardware()) {
                            f17rfid.openDevice(UHFRfidType.UHFRfid305, "/dev/ttyHSL1");
                        } else {
                            f17rfid.openDevice(UHFRfidType.UHFRfid305, SerialPortDeviceType.SerialPortDevice001);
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
    }

    public void closeDevice() {
        if (!CrashApplication.isNewDevice) {
            try {
                f17rfid.closeDevice();
            } catch (RfidException e) {
                e.printStackTrace();
            }
        }
    }

    public void powerOn() {
        if (!CrashApplication.isNewDevice) {
            Power.on();
        }
    }

    public void powerDown() {
        if (CrashApplication.isNewDevice) {
            mReader.free();
        } else {
            Power.off();
        }
    }

    public void delay(long timeMS) {
        try {
            Thread.sleep(timeMS);
        } catch (InterruptedException e) {
            e.printStackTrace();
        }
    }

    /* loaded from: classes.dex */
    public class InitTask extends AsyncTask<String, Integer, Boolean> {
        ProgressDialog mypDialog;

        public InitTask() {
        }

        /* JADX INFO: Access modifiers changed from: protected */
        public Boolean doInBackground(String... params) {
            return Boolean.valueOf(mReader.init());
        }

        /* JADX INFO: Access modifiers changed from: protected */
        public void onPostExecute(Boolean result) {
            super.onPostExecute(result);
            if (!result.booleanValue()) {
                Toast.makeText(RfidReader.context, "设备上电失败，您需要重启一下软件或设备", Toast.LENGTH_SHORT).show();
            } else {
                mReader.setPower(RfidReader.power);
            }
        }

        @Override // android.os.AsyncTask
        protected void onPreExecute() {
            super.onPreExecute();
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
                UHFTAGInfo res = mReader.readTagFromBuffer();
                if (res != null) {
//					String epcStr = mReader.convertUiiToEPC(res[1]);
                    String tid = res.getTid();
                    String epcStr = res.getEPC();
                    Log.e("epc",epcStr);
                    String rssiStr = res.getRssi();
                    if (!TextUtils.isEmpty(epcStr)) {
                        String info = tid + "--BB--" + epcStr + "--BB--" + rssiStr;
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

    public RFIDWithUHFUART getReader() {
        return mReader;
    }
}