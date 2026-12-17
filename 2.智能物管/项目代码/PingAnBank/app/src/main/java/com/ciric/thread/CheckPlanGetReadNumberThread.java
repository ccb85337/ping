package com.ciric.thread;
import java.util.ArrayList;

import com.ciric.db.DBFactory;
import com.ciric.util.ThreadMessageHandler;
import com.ciric.util.Tools;

import android.content.Context;
import android.os.Handler;
import android.os.Looper;
import android.os.Message;
import android.util.Log;
public class CheckPlanGetReadNumberThread extends Thread{
	private Handler uihandler;
	public Handler mHandler;
	private DBFactory dbfactory;
	private Context mContext;
	private String plan_id;
	private String position;
	
	public String getPlan_id() {
		return plan_id;
	}
	public void setPlan_id(String plan_id) {
		this.plan_id = plan_id;
	}
	public String getPosition() {
		return position;
	}
	public void setPosition(String position) {
		this.position = position;
	}
	public CheckPlanGetReadNumberThread(Context context,Handler handler,DBFactory mydbfactory){
		this.uihandler = handler;
		this.dbfactory = mydbfactory;
		this.mContext = context;
	}
	@Override
	public void run() {
		// TODO 自动生成的方法存根
		super.run();
		Log.e("run","start");
		Looper.prepare();  
		mHandler = new Handler(){
			@SuppressWarnings("unchecked")
			@Override
			public void handleMessage(Message msg) {
				// TODO 自动生成的方法存根
				super.handleMessage(msg);
				if(msg.what==ThreadMessageHandler.SEND_TO_HANDLER_UPDATA_READNUMBER_THREAD){//如果接收到数据
					try{
						Log.e("数据列表",String.valueOf((ArrayList<String>)msg.obj));
						int number = dbfactory.getCheckPlanSelectedTagsReadedNumber((ArrayList<String>)msg.obj, "1");
						Message mymsg = new Message();
						mymsg.what = ThreadMessageHandler.SEND_TO_UI_THREAD_HANDLER_UPDATA_READNUMBER_FINISH;
						mymsg.obj = number;
						uihandler.sendMessage(mymsg);
					
					}catch(Exception e){
						Tools.writeLog(mContext,"【盘点更新已读数据异常-在更新线程中】"+e.toString()+"\n\n");
					}
				}else{
					
				}
			}	
		};
		Looper.loop();  
		Log.e("run","end");
	}
	
}
