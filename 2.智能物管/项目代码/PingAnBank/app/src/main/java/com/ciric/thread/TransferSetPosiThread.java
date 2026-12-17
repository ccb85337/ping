package com.ciric.thread;
import java.io.ByteArrayInputStream;
import java.io.InputStream;
import java.util.ArrayList;
import android.content.Context;
import android.os.Handler;
import android.os.Message;
import android.util.Log;
import com.ciric.bean.CheckPlanBean;
import com.ciric.bean.TransferPlanTaskBean;
import com.ciric.bean.TransferTaskBean;
import com.ciric.db.DBFactory;
import com.ciric.util.Tools;
import com.ciric.util.TransferParser;

public class TransferSetPosiThread extends Thread{
	private Context context;
	private DBFactory dbfactory;
	private Handler handler;
	private ArrayList<TransferTaskBean> transferTaskPlan_list = new ArrayList<TransferTaskBean>();
	private ArrayList<String> tag_id_list = new ArrayList<String>();
	private String posi;
	private String task_id;
	int result;
	public TransferSetPosiThread(Handler mhandler,Context mcontext,DBFactory mdbfactory,ArrayList<String> my_tag_id_list,String posi,String task_id){
		this.context = mcontext;
		this.dbfactory = mdbfactory;
		this.handler = mhandler;
		this.tag_id_list = my_tag_id_list;
		this.posi = posi;
		this.task_id = task_id;
	}
	@Override
	public void run() {
		// TODO 自动生成的方法存根
		super.run();
		try{
			Log.e("1", "1");
			result = dbfactory.boundPosi(tag_id_list,posi,task_id);	
			Log.e("2", "2");
		}catch(Exception e){
			Tools.writeLog(context, "【调拨任务-获取选中任务所有标签失败】"+e.toString()+"\n\n");
		}finally{
			Log.e("3", "3");
			Message msg = new Message();
			msg.what=0x116;
			msg.obj = result;
			handler.sendMessage(msg);
			Log.e("4", "4");
		}
		
	}

	
}
