package com.ciric.thread;
import java.io.ByteArrayInputStream;
import java.io.InputStream;
import java.util.ArrayList;
import android.content.Context;
import android.os.Handler;
import android.os.Message;
import com.ciric.bean.TransferPlanTaskBean;
import com.ciric.db.DBFactory;
import com.ciric.util.Tools;
import com.ciric.util.TransferParser;

public class TransferDownloadHandlerThread extends Thread{
	private Context context;
	private String transfer_task;
	private DBFactory dbfactory;
	private Handler handler;
	private String sql;
	private ArrayList<TransferPlanTaskBean> transferTaskPlan_list = new ArrayList<TransferPlanTaskBean>();
	public TransferDownloadHandlerThread(Handler mhandler,Context mcontext,String xml,DBFactory mdbfactory,String msql){
		this.context = mcontext;
		this.transfer_task = xml;
		this.dbfactory = mdbfactory;
		this.handler = mhandler;
		this.sql = msql;
	}
	@Override
	public void run() {
		// TODO 自动生成的方法存根
		super.run();
		try{
			parseXMLdb(transfer_task);
		}catch(Exception e){
			Tools.writeLog(context, "【调拨任务-解析下载数据并插入数据库】"+e.toString()+"\n\n");
		}finally{
			transferTaskPlan_list = initTaskList();
			Message msg = new Message();
			msg.what=0x114;
			msg.obj = transferTaskPlan_list;
			handler.sendMessage(msg);
		}
		
	}
	
	
	private void parseXMLdb(String check_xml) {
		TransferParser parser =new TransferParser(context);
		try {
			InputStream is = new   ByteArrayInputStream(check_xml.getBytes());
			parser.parse(is);
		} catch (Exception e) {
			e.printStackTrace();
		}
	}
	
//	public ArrayList<TransferTaskBean> initTaskList(){
//		return dbfactory.getTransferTaskClass(sql);
//	}
	
	public ArrayList<TransferPlanTaskBean> initTaskList(){
		return dbfactory.getTransferPlanTaskList();
	}
}
