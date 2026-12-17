package com.ciric.service;


import java.io.File;
import java.io.FileOutputStream;
import java.io.OutputStream;
import java.util.List;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

import com.ciric.bean.CheckPlanUpload;
import com.ciric.db.BigDBFactory;
import com.ciric.db.DBFactory;
import com.ciric.thread.RequestThread;
import com.ciric.util.CheckParser;
import com.ciric.util.Tools;
import com.ciric.util.VisitWebService;
import com.ciric.util.resultParser;

import android.app.Service;
import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;
import android.content.IntentFilter;
import android.content.SharedPreferences;
import android.os.Handler;
import android.os.IBinder;
import android.os.Message;
import android.util.Log;


/**
 * 上传盘点任务的服务
 * @author Administrator
 *
 */
public class UpLoadService extends Service {
	private MyReceiver mReceiver;
	//服务接收的
	private static final String action="android.intent.action.UpLoadService";
	private static final int STOP=0x001;//数据
	private static final int UPLOAD=0x002;//数据
	
	//服务要发送的一些Action
	public static final String UPLOADING="com.ciric.action.UPLOADING";//正在更新不接受
	public static final String UPLOAD_ERRO="com.ciric.action.UPLOAD_ERRO";//更新失败
	public static final String UPLOAD_FINISHED="com.ciric.action.UPLOAD_FINISHED";//更新完成
    public static final String UPLOAD_NO_DATA="com.ciric.action.UPLOAD_NO_DATA";
	/* 内部 handler传递消息用到的what参数*/
	private static final int ERRO=1;
	private static final int FINISHED=2;
	/* 控制服务是否接收上传意图*/
	private static boolean isUpLoading=false;
	
	private static final int NO_UPLOAD_TASK=0x222;
	
	/**
		 * handler用来接收消息，来发送广播更新播放时间
		 */
	private Context mContext;
	Handler mHandler=new Handler()
	{
		public void handleMessage(Message msg) {
				
			if(msg.what==FINISHED)
			{
				resultParser ParserResult = new resultParser();
				try {
					String result = ParserResult.parse(msg.obj.toString());
					if(result.equals("000")){
						//返回 
						Log.e("result", msg.obj.toString());
						new BigDBFactory(mContext).upLoadCheckPlanUpdate();
						Intent intent=new Intent();
						intent.setAction(UPLOAD_FINISHED);
						sendBroadcast(intent);
					}else{
						Intent intent=new Intent();
						intent.setAction(UPLOAD_ERRO);
						sendBroadcast(intent);
					}
				} catch (Exception e) {
					// TODO Auto-generated catch block
					e.printStackTrace();
				}
				
				isUpLoading=false;
			}
			if(msg.what==ERRO)
			{
				Intent intent=new Intent();
				intent.setAction(UPLOAD_ERRO);
				sendBroadcast(intent);
				isUpLoading=false;
			}
			if(msg.what==NO_UPLOAD_TASK){
				Log.e("obj",msg.obj.toString());
				Intent intent=new Intent();
				intent.setAction(UPLOAD_NO_DATA);
				sendBroadcast(intent);
				isUpLoading=false;
			}
			
			}
		};
	
	@Override
	public IBinder onBind(Intent arg0) {
		return null;
	}
	
	@Override
	public void onCreate() {
		Log.e("service", "onCreate");
		/*注册广播 接收器 添加过滤，只接受action为com.ciric.service.UpLoadService的广播 */
		mReceiver = new MyReceiver();
		IntentFilter filter = new IntentFilter();
		filter.addAction(action);
		registerReceiver(mReceiver, filter);
		mContext=getApplicationContext();
	}
	
	@Override
	public void onStart(Intent intent, int startId) {
		// TODO Auto-generated method stub
		super.onStart(intent, startId);
		Log.e("service", "onStart");
	}

	@Override
	public void onDestroy() {
		super.onDestroy();
		Log.v("service", "onDestory");
		unregisterReceiver(mReceiver);
	}
	@Override
	public int onStartCommand(Intent intent, int flags, int startId) {
		
		int cmd=intent.getIntExtra("cmd", 0);//指令
		switch(cmd)
		{
		case STOP:
			stopSelf();
			break;
		case UPLOAD:
			Log.e("service", "isUpLoading");
			if(isUpLoading)//如果正在上传不接受请求.....
			{
				Intent local_intent=new Intent();
				local_intent.setAction(UPLOADING);
				sendBroadcast(local_intent);
			}else
			{
				ExecutorService exec=Executors.newCachedThreadPool();
				exec.execute(new UpLoadThread());
			    isUpLoading=true;
			}
		}
		return startId;
	}
	private class MyReceiver extends BroadcastReceiver{
		@Override
		public void onReceive(Context context, Intent intent) {
			int local_cmd=intent.getIntExtra("cmd", 0);
			if(local_cmd==STOP)
			{
				Log.e("stop service", "stop service");
				stopSelf();
			}
		}
	}
	private final class UpLoadThread implements Runnable
	{
		public void run() {
			try{//有数据
				DBFactory dbfactory = new DBFactory(mContext);
				Log.e("result",String.valueOf(dbfactory.isExistUploadPlan()));
				if(dbfactory.isExistUploadPlan()){
					List<CheckPlanUpload> checkPlans=new BigDBFactory(mContext).getCheckUploads();
					String upLoad_xml=new CheckParser(mContext).serialize_up_check_plan(checkPlans);
					Tools.writeLog(getApplicationContext(), "【完成盘点任务上传】"+upLoad_xml+"\n\n");
					//访问的接口
	//				String url="10.14.22.211:80";
					System.out.println(upLoad_xml);
				    SharedPreferences preferences = getSharedPreferences("mySetting",Context.MODE_PRIVATE);
					String url = preferences.getString("ipPort", "0").toString();
					String Login="checkPlanUpLoad";
					int what=FINISHED;
					VisitWebService webService=new VisitWebService(mHandler, url, upLoad_xml, Login,what);
					webService.CallWebServiceLogin();
				}else{//没有任务
					Message amsg = new Message();
					amsg.what=NO_UPLOAD_TASK;
					amsg.obj="没有需要提交的任务";
					mHandler.sendMessage(amsg);
				}
			}
			catch(Exception e)
			{
				e.printStackTrace();
				mHandler.sendEmptyMessage(ERRO);
			}
			}
			
		}
		
	}

