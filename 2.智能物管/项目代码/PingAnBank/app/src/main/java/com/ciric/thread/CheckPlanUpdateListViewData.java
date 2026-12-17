package com.ciric.thread;
import java.util.ArrayList;

import com.ciric.bean.CheckPlanBean;
import com.ciric.db.DBFactory;
import com.ciric.util.ThreadMessageHandler;
import com.ciric.util.Tools;

import android.content.Context;
import android.os.Handler;
import android.os.Looper;
import android.os.Message;
import android.util.Log;
public class CheckPlanUpdateListViewData extends Thread{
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
	public CheckPlanUpdateListViewData(Context context,Handler handler,DBFactory mydbfactory){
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
				if(msg.what==ThreadMessageHandler.SEND_TO_HANDLER_UPDATA_LISTVIEW_THREAD){//如果接收到数据
					try{
						Log.e("被选中的数据列表",String.valueOf((ArrayList<String>)msg.obj));
						ArrayList<CheckPlanBean> updateList = getSelectedTaskTags((ArrayList<String>)msg.obj);
						if(updateList.size()>0){
							Message mymsg = new Message();
							mymsg.what = ThreadMessageHandler.SEND_TO_UI_THREAD_HANDLER_SCAN_LISTVIEW_FINISH;
							mymsg.obj = updateList;
							uihandler.sendMessage(mymsg);
						}else{
							Log.e("无更新数据", "无更新数据");
						}
					
					}catch(Exception e){
						Tools.writeLog(mContext,"【盘点更新listView数据异常-在更新线程中】"+e.toString()+"\n\n");
					}
				}else{
					
				}
			}	
		};
		Looper.loop();  
		Log.e("run","end");
	}
	
	
	public ArrayList<CheckPlanBean> getSelectedTaskTags(ArrayList<String> taskId_list){
		String sqlConditon="";
		ArrayList<CheckPlanBean> tags_list = new ArrayList<CheckPlanBean>();
		if(taskId_list.size()==1)
		{
			sqlConditon="planid = '"+taskId_list.get(0)+"'";
		}
		else if(taskId_list.size()>1){
			for(int i=0;i<taskId_list.size();i++){
				if(i<(taskId_list.size()-1)){
					sqlConditon=sqlConditon+"planid='"+taskId_list.get(i)+"' or ";
				}
				if(i==(taskId_list.size()-1)){
					sqlConditon=sqlConditon+"planid='"+taskId_list.get(i)+"'";
				}
				
			}
			
		}
		if(taskId_list.size()>0){
			tags_list = dbfactory.getMatchTaskNoTagsForCheckPlan(sqlConditon);
		}else{
			return tags_list;
		}
		return tags_list;
	}
	
}
