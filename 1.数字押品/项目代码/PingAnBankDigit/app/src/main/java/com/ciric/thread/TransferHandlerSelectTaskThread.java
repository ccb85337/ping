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

public class TransferHandlerSelectTaskThread extends Thread{
	private Context context;
	private DBFactory dbfactory;
	private Handler handler;
	private ArrayList<TransferTaskBean> transferTaskPlan_list = new ArrayList<TransferTaskBean>();
	private ArrayList<String> task_id_list = new ArrayList<String>();
	public TransferHandlerSelectTaskThread(Handler mhandler,Context mcontext,DBFactory mdbfactory,ArrayList<String> my_task_id_list){
		this.context = mcontext;
		this.dbfactory = mdbfactory;
		this.handler = mhandler;
		this.task_id_list = my_task_id_list;
	}
	@Override
	public void run() {
		// TODO 自动生成的方法存根
		super.run();
		try{
			transferTaskPlan_list = getSelectedTaskTags(task_id_list);
			
		}catch(Exception e){
			Tools.writeLog(context, "【调拨任务-获取选中任务所有标签失败】"+e.toString()+"\n\n");
		}finally{
			Message msg = new Message();
			msg.what=0x115;
			msg.obj = transferTaskPlan_list;
			handler.sendMessage(msg);
		}
		
	}

	public ArrayList<TransferTaskBean> getSelectedTaskTags(ArrayList<String> taskId_list){
		String sqlConditon="";
		ArrayList<TransferTaskBean> tags_list = new ArrayList<TransferTaskBean>();
		if(taskId_list.size()==1)
		{
			sqlConditon="transfersid = '"+taskId_list.get(0)+"'";
		}
		else if(taskId_list.size()>1){
			for(int i=0;i<taskId_list.size();i++){
				if(i<(taskId_list.size()-1)){
					sqlConditon=sqlConditon+"transfersid='"+taskId_list.get(i)+"' or ";
				}
				if(i==(taskId_list.size()-1)){
					sqlConditon=sqlConditon+"transfersid='"+taskId_list.get(i)+"'";
				}
				
			}
			
		}
		Log.e("sqlCondition", sqlConditon);
		if(taskId_list.size()>0){
			tags_list = dbfactory.getMatchTaskNoTagsForTransferPlan(sqlConditon);
		}else{
			return tags_list;
		}
		return tags_list;
	}
}
