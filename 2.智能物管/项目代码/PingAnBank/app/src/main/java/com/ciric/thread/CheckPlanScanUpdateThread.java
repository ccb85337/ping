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
public class CheckPlanScanUpdateThread extends Thread{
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
	public CheckPlanScanUpdateThread(Context context,Handler handler,DBFactory mydbfactory){
		this.uihandler = handler;
		this.dbfactory = mydbfactory;
		this.mContext = context;
		Log.e("hello", "hello");
	}
	@Override
	public void run() {
		// TODO 自动生成的方法存根
		super.run();
		Log.e("run","start");
		Looper.prepare();  
		mHandler = new Handler(){
			@Override
			public void handleMessage(Message msg) {
				// TODO 自动生成的方法存根
				super.handleMessage(msg);
/****************************************************************************************************
* 扫描数据更新DB
****************************************************************************************************/
				if(msg.what==ThreadMessageHandler.SEND_TO_HANDLER_SCAN_DATA_THREAD){//如果接收到数据
					String[] tags = (String[])msg.obj;
					//Log.e("==--==",String.valueOf(tags));
					//Log.e("#######",String.valueOf(tags.length));
					try{
						Log.e("plan_id",plan_id);
						Log.e("positions",position);
						int updateNumber=0;
						if((updateNumber = dbfactory.updateCheckPlanTagsState(plan_id,tags,position, "1"))>0){
							Log.e("扫描更新数据数量", String.valueOf(updateNumber));
							Message noteUpdateReaded = new Message();
							noteUpdateReaded.what = ThreadMessageHandler.SEND_TO_UI_THREAD_HANDLER_SCAN_DATA_FINISH;
							noteUpdateReaded.obj = "update";
							uihandler.sendMessage(noteUpdateReaded);
							Log.e("send", "send");
						}else{
							//do nothing ;
						}
					}catch(Exception e){
						Tools.writeLog(mContext,"【盘点扫描数据更新异常-在更新线程中】"+e.toString()+"\n\n");
					}
				}
/****************************************************************************************************
 * ListView数据更新
 ****************************************************************************************************/
				else if(msg.what==ThreadMessageHandler.SEND_TO_HANDLER_UPDATA_LISTVIEW_THREAD){//如果接收到数据
					ArrayList<CheckPlanBean> updateList = new ArrayList<CheckPlanBean>();
					try{
						Log.e("被选中的数据列表",String.valueOf((ArrayList<String>)msg.obj));
						updateList = getSelectedTaskTags((ArrayList<String>)msg.obj);
						if(updateList.size()>0){
							
						}else{
							Log.e("无更新数据", "无更新数据");
						}
						
					
					}catch(Exception e){
						Tools.writeLog(mContext,"【盘点更新listView数据异常-在更新线程中】"+e.toString()+"\n\n");
					}
					finally{
						Message mymsg = new Message();
						mymsg.what = ThreadMessageHandler.SEND_TO_UI_THREAD_HANDLER_SCAN_LISTVIEW_FINISH;
						mymsg.obj = updateList;
						uihandler.sendMessage(mymsg);
					}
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
