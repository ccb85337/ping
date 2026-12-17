package com.ciric.thread;
import java.io.ByteArrayInputStream;
import java.io.InputStream;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.Map;

import android.content.Context;
import android.os.Handler;
import android.os.Looper;
import android.os.Message;
import android.util.Log;

import com.ciric.adapter.TransferPlanSelectAdapter;
import com.ciric.bean.TransferTaskBean;
import com.ciric.db.DBFactory;
import com.ciric.util.ThreadMessageHandler;
import com.ciric.util.Tools;
import com.ciric.util.TransferParser;

public class TransferTagsCompareThread extends Thread{
	public  Handler mHandler;
	private Handler uiHanlder;
	private Context context;
	private String transfer_task;
	private DBFactory dbfactory;
	private Handler handler;
	private String sql;
	private String[] tags;
	private String plan_id;
	private Map<String,String> matchMap  = new HashMap<String,String>();
	private ArrayList<TransferTaskBean> transferTaskPlan_list = new ArrayList<TransferTaskBean>();
	private ArrayList<TransferTaskBean> matchSelectedTaskIdTagsList = new ArrayList<TransferTaskBean>();
	public TransferTagsCompareThread(Handler mhandler,Context mcontext,DBFactory mdbfactory){
		this.context = mcontext;
		this.dbfactory = mdbfactory;
		this.uiHanlder = mhandler;
	}
	
	
	public String getPlan_id() {
		return plan_id;
	}


	public void setPlan_id(String plan_id) {
		this.plan_id = plan_id;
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
				if(msg.what==0x122){//如果接收到数据
					try{
						//Log.e("数据列表",String.valueOf((ArrayList<String>)msg.obj));
						matchMap  = dbfactory.getMatchTags((String[])msg.obj, plan_id);
						Message mymsg = new Message();
						mymsg.what = 0x123;
						mymsg.obj = matchMap;
						uiHanlder.sendMessage(mymsg);
					
					}catch(Exception e){
						Tools.writeLog(context,"【盘点更新已读数据异常-在更新线程中】"+e.toString()+"\n\n");
					}
				}else{
					
				}
			}	
		};
		Looper.loop();  
		Log.e("run","end");
		
	}
	
}
