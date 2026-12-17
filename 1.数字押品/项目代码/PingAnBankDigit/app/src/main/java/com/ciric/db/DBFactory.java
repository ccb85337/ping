package com.ciric.db;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import com.alibaba.fastjson.JSON;
import com.ciric.bean.Account;
import com.ciric.bean.Apply;
import com.ciric.bean.CheckPlanBean;
import com.ciric.bean.CheckPlanTagsStateBean;
import com.ciric.bean.CheckPlanTaskBean;
import com.ciric.bean.CheckPlanUploadBean;
import com.ciric.bean.InputBean;
import com.ciric.bean.InputTaskBean;
import com.ciric.bean.InventoryPosition;
import com.ciric.bean.PubInOutBean;
import com.ciric.bean.TransferPlanTaskBean;
import com.ciric.bean.TransferTaskBean;
import com.ciric.util.StaticUtil;
import com.ciric.util.Tools;

import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.util.Log;

public class DBFactory {
	private DBOpenHelper dbhelper;
	public DBFactory(Context context)
	{
		dbhelper=new DBOpenHelper(context, "ipms_digit.db", null, 7);
	}
	
	public boolean save(String sql)
	{
		dbhelper.getWritableDatabase().execSQL(sql);
		return true;
	}
	public boolean update(String sql)
	{
		 dbhelper.getWritableDatabase().execSQL(sql);
		return true;
		
	}
	public Cursor select(String sql)
	{
		Cursor cursor=dbhelper.getReadableDatabase().rawQuery(sql,null);
		return cursor;
	}
	//按单条，更新出入库信息
	public int updateInputState(String tab_no,String tab_state)
	{
	//	String sql="update input set tab_state='"+tab_state+"' where tab_no='"+tab_no+"'";	
		ContentValues cv=new ContentValues();
		cv.put("tab_state", tab_state);
		 String[] whereArgs=new String[]{tab_no};
		return dbhelper.getWritableDatabase().update("input", cv, "tab_no=?",whereArgs);	
	}
	//查询出入库信息 
	public List<InputBean> getInputBeans(String isInput,String[] tab_state,String[] task_no,String[] tab_no)
	{
		List<InputBean> inputs=new ArrayList<InputBean>();
	    InputBean input=null;
		String sql="select * from input where isInput='"+isInput+"'";
		if(tab_state!=null)
		{
			sql+=" and tab_state in('";
			for(int i=0;i<tab_state.length;i++)
			{
			 sql+=tab_state[i]+"','";
			}
		    sql=sql.substring(0, sql.length()-2)+")";
		}
		if(task_no!=null)
		{
			sql+=" and task_no in('";
		for(int i=0;i<task_no.length;i++)
			{
			 sql+=task_no[i]+"','";
			}
		    sql=sql.substring(0, sql.length()-2)+")";
		}
		if(tab_no!=null)
		{
			sql+=" and tab_no in('";
			for(int i=0;i<tab_no.length;i++)
			{
			 sql+=tab_no[i]+"','";
			}
		    sql=sql.substring(0, sql.length()-2)+")";
		}
		Cursor cursor=dbhelper.getWritableDatabase().rawQuery(sql, null);
		while(cursor.moveToNext())
		{
			input=new InputBean(cursor.getInt(0), 
					cursor.getString(1), 
					cursor.getString(2),
					cursor.getString(3), 
					cursor.getString(4), 
					cursor.getString(5), 
					cursor.getString(6), 
					cursor.getString(7), 
					cursor.getString(8),
					cursor.getString(9),
					cursor.getString(10));
			inputs.add(input);
		}
		return inputs;
	}
	public List<String> getTaskNo()
	{
		List<String> task_no=new ArrayList<String>();
		String sql="select distinct task_no from input ";
		Cursor cursor=dbhelper.getWritableDatabase().rawQuery(sql, null);
		while(cursor.moveToNext())
		{
			task_no.add(cursor.getString(0));
		}
		cursor.close();
		return task_no;
	}
	//标签完成信息的更新
	public int updatePubInOutState(String tab_state,String tab_no,String task_no,String type,String finishTime)
	{
		ContentValues cv=new ContentValues();
		cv.put("tab_state", tab_state);
		cv.put("finish_time", finishTime);
		 String[] whereArgs=new String[]{tab_no,task_no,type};
		int result= dbhelper.getWritableDatabase().update("pubInOut", cv, "tab_no=? and task_no=? and type=?",whereArgs);
		dbhelper.getWritableDatabase().close();
		return result;
	}
	//判断是否存在 标签 
	public boolean isExsit(String tab_no)
	{
		boolean b=false;
		String sql="select * from input where tab_no='"+tab_no+"'";
		Cursor cursor=dbhelper.getWritableDatabase().rawQuery(sql, null);
		while(cursor.moveToNext())
		{
			System.out.println("存在！！！！！！！！");
			b=true;
		}
		cursor.close();
		return b;
	}
	//获取任务信息，按状态获取，如果传null只默认加载全部
	public List<InputTaskBean> getInputTaskBeans(String type,String tab_state)
	{
		List<InputTaskBean> tasks=new ArrayList<InputTaskBean>();
		InputTaskBean task=null;
		String sql="select distinct task_no from input ";
		
		Cursor cursor=dbhelper.getWritableDatabase().rawQuery(sql, null);
		while(cursor.moveToNext())
		{
			
			task=new InputTaskBean();
			String task_no=cursor.getString(0);
			task.setTask_no(task_no);
			if(tab_state==null)
			{
				task.setInputs(getInputBeans(type, null, new String[]{task_no}, null));
			}
			else
			{
				task.setInputs(getInputBeans(type, new String[]{tab_state}, new String[]{task_no}, null));
			}
			
			task.setUnDeal(getInputBeans(type, new String[]{"0","1"}, new String[]{task_no}, null).size()+"");
			tasks.add(task);
		}
		cursor.close();
		return tasks;
	}
	/**
	 * 
	 * @param task_no 任务号
	 * @param type 类型 1,2 ，3,4出库、借出、归还，入库
	 * @param isPartial
	 * @param tab_no
	 * @param yapin_no
	 * @param borrower
	 * @param creater
	 * @param create_time
	 * @param finish_time
	 * @param tab_state
	 * @return 插入是否成功
	 */
	public boolean savePubInOut(String task_no,String type,
			 String isPartial,
			 String tab_no,
			 String yapin_no,
			 String	borrower,
			 String creater,
			 String create_time,
			 String finish_time,
			 String tab_state)//,String position
	{
		boolean b=true;
		ContentValues cv=new ContentValues();
		cv.put(" task_no",task_no);
		cv.put(" type",type);
		cv.put(" isPartial",isPartial);
		cv.put(" tab_no",tab_no);
		cv.put(" yapin_no",yapin_no);
		cv.put("borrower",borrower);
		cv.put(" creater",creater);
		cv.put(" create_time",create_time);
		cv.put(" finish_time",finish_time);
		cv.put(" tab_state",tab_state);
//		cv.put("field1", position);//货架位
		try{
		dbhelper.getReadableDatabase().insert("pubInOut","_id",cv);
		}
		catch(Exception ex)
		{
			ex.printStackTrace();
			b=false;
		}
		return b;
	}
	//根据是否完全处理既是，部分归还和全部归还
	public List<PubInOutBean> getPubInOutBeans(String type,String tab_state,String isPartial)//按状态
	{
		if(isPartial == null){
			List<PubInOutBean> pubInoutBeans=new ArrayList<PubInOutBean>();
			PubInOutBean pubInoutBean=null;
			String sql="select * from pubInOut where 1=1";
			if(type!=null)
			{
				sql+= " and type='"+type+"'";
			}
			if(tab_state!=null)
			{
				sql+= " and tab_state='"+tab_state+"'";
			}
			Cursor cursor=dbhelper.getWritableDatabase().rawQuery(sql, null);
			while(cursor.moveToNext())
			{
//				System.out.println("在dbfactory里面"+cursor.getString(1));
				pubInoutBean=new PubInOutBean(cursor.getInt(0), //id
						cursor.getString(1),
						cursor.getString(2),
						cursor.getString(3), 
						cursor.getString(4),
						cursor.getString(5), 
						cursor.getString(6), 
						cursor.getString(7), 
						cursor.getString(8),
						cursor.getString(9),
						cursor.getString(10));
				pubInoutBeans.add(pubInoutBean);
			}
			cursor.close();
			dbhelper.getWritableDatabase().close();
			return pubInoutBeans;
		}else{
			List<PubInOutBean> pubInoutBeans=new ArrayList<PubInOutBean>();
			PubInOutBean pubInoutBean=null;
			String sql="select * from pubInOut where 1=1";
			if(type!=null)
			{
				sql+= " and type='"+type+"'";
			}
			if(tab_state!=null)
			{
				sql+= " and tab_state='"+tab_state+"'";
			}
			if(isPartial != null){
				sql+= " and isPartial='"+isPartial+"'";
			}
			
			System.out.println("查询数据库信息：" + sql);
			
			Cursor cursor=dbhelper.getWritableDatabase().rawQuery(sql, null);
			System.out.println("查询数据库信息标签个数：" + cursor.getCount());
			while(cursor.moveToNext())
			{
//				System.out.println("在dbfactory里面"+cursor.getString(1));
				pubInoutBean=new PubInOutBean(cursor.getInt(0), //id
						cursor.getString(1),
						cursor.getString(2),
						cursor.getString(3), 
						cursor.getString(4),
						cursor.getString(5), 
						cursor.getString(6), 
						cursor.getString(7), 
						cursor.getString(8),
						cursor.getString(9),
						cursor.getString(10));
				System.out.println("实物编号:" + pubInoutBean.getTab_no());
				System.out.println("是否全部处理:" + pubInoutBean.getIsPartial());
				pubInoutBeans.add(pubInoutBean);
			}
			cursor.close();
			dbhelper.getWritableDatabase().close();
			return pubInoutBeans;
		}

	}
	/**
	 * @param type 类型
	 * @param tab_state 传入null默认查询全部，存在值按标签状态查询
	 * @return 返回公用的出入库信息
	 */
	public List<PubInOutBean> getPubInOutBeans(String type,String tab_state)//按状态
	{
		List<PubInOutBean> pubInoutBeans=new ArrayList<PubInOutBean>();
		PubInOutBean pubInoutBean=null;
		String sql="select * from pubInOut where 1=1";
		if(type!=null)
		{
			sql+= " and type='"+type+"'";
		}
		if(tab_state!=null)
		{
			sql+= " and tab_state='"+tab_state+"'";
		}
		Cursor cursor=dbhelper.getWritableDatabase().rawQuery(sql, null);
		while(cursor.moveToNext())
		{
//			System.out.println("在dbfactory里面"+cursor.getString(1));
			pubInoutBean=new PubInOutBean(cursor.getInt(0), //id
					cursor.getString(1),
					cursor.getString(2),
					cursor.getString(3), 
					cursor.getString(4),
					cursor.getString(5), 
					cursor.getString(6), 
					cursor.getString(7), 
					cursor.getString(8),
					cursor.getString(9),
					cursor.getString(10));
			pubInoutBeans.add(pubInoutBean);
		}
		cursor.close();
		dbhelper.getWritableDatabase().close();
		return pubInoutBeans;
	}
	/**
	 * 
	 * @param tab_state 将要更新成的标签状态
	 * @param tab_no   被更新的标签
	 * @param type     被更新的类型
	 * @param task_no 任务号
	 * @return 被影响的数据条数
	 */
	public int updatePubInOutState(String tab_state,String tab_no,String task_no,String type)
	{
		ContentValues cv=new ContentValues();
		cv.put("tab_state", tab_state);
		 String[] whereArgs=new String[]{tab_no,task_no,type};
		int result= dbhelper.getWritableDatabase().update("pubInOut", cv, "tab_no=? and task_no=? and type=?",whereArgs);
		dbhelper.getWritableDatabase().close();
		return result;
	}
	public boolean isExistPubInOut(String tab_no,String task_no,String type)
	{
		boolean isExist=false;
		String sql="select * from pubInOut where tab_no='"+tab_no+"' and task_no='"+task_no+"'"+" and type='"+type+"'";
		Cursor cursor=dbhelper.getWritableDatabase().rawQuery(sql, null);
		while(cursor.moveToNext())
		{
			System.out.println("存在");
			isExist=true;
		}
		cursor.close();
		return isExist;
	}
	
	public void deleteInputAll()
	{
		dbhelper.getWritableDatabase().execSQL("delete from input");
	}
	
	/***********************************************************************************\
	*---------------------------------------------------------------------------------
	* 以下是盘点任务DB操作
	* --------------------------------------------------------------------------------
	\***********************************************************************************/	
	//判断是否已经存在符合的计划编号和标签ID 
	public boolean isCheckPlanExsit(String tab_no,String plan_id)
	{
	boolean b=false;
	String sql="select * from check_plan where tag_id='"+tab_no+"' and planid='"+plan_id+"'";
	Cursor cursor=dbhelper.getWritableDatabase().rawQuery(sql, null);
	while(cursor.moveToNext())
	{
		System.out.println("存在！！！！！！！！");
		b=true;
	}
	cursor.close();
	dbhelper.getWritableDatabase().close();
	return b;
	}

//	public boolean isMoreExist(String planid,String tag){
//		boolean b=false;
//		String sql="select * from check_more where planid='"+planid+"' and tag_id='"+tag+"'";
//		Cursor cursor=dbhelper.getWritableDatabase().rawQuery(sql, null);
//		while(cursor.moveToNext())
//		{
//			//System.out.println("存在！！！！！！！！");
//			b=true;
//		}
//		dbhelper.getWritableDatabase().close();
//		return b;
//		
//	}
	
	public boolean isMoreExist(SQLiteDatabase db,String planid,String tag){
		boolean b=false;
		String sql="select * from check_more where planid='"+planid+"' and tag_id='"+tag+"'";
		Cursor cursor=db.rawQuery(sql, null);
		while(cursor.moveToNext())
		{
			//System.out.println("存在！！！！！！！！");
			b=true;
		}
		cursor.close();
		//dbhelper.getWritableDatabase().close();
		return b;
		
	}
	public List<String> getCheckMoreRFIDformIf(String planid){
		SQLiteDatabase  db=null;
		db = dbhelper.getWritableDatabase();
		List<String> list = new ArrayList<String>();
		String sql="select * from check_more where planid='"+planid+"'";
		Cursor cursor=db.rawQuery(sql, null);
		while(cursor.moveToNext())
		{
			list.add(cursor.getString(2));
		}
		cursor.close();
//		db.close();
		return list;
		
	}
	
	public void insetCheckMoreData(List<String> list,String plan_id,String position_id){
		SQLiteDatabase  db=null;
		db = dbhelper.getWritableDatabase();
//		db.beginTransaction();
		for (int i = 0; i < list.size(); i++) {
			db.execSQL("insert into check_more(planid,tag_id,sys_position_id,scan_position_id,state) " +
					"values('"+plan_id+"','"+list.get(i)+"','"+position_id+"','"+position_id+"','"+2+"')");
		}
//		db.setTransactionSuccessful();
//		db.enableWriteAheadLogging();
//		cursor.close();
	}
	/********************************************************************************************\
	* 分类查询
	\********************************************************************************************/
	//public ArrayList<CheckPlanTaskBean> getCheckPlanTaskClass(){
//		String mysql = "select planid,create_date,scope,number,state,type from check_plan group by planid;";
//		ArrayList<CheckPlanTaskBean> checkplantask_list = new ArrayList<CheckPlanTaskBean>();
//		CheckPlanTaskBean CheckPlanTaskClass;
//		Cursor cursor=dbhelper.getWritableDatabase().rawQuery(mysql, null);
//		String planid;
//		String create_date;
//		String scope;
//		String number;
//		String state;
//		String type;
//		int unhandler;
//		while(cursor.moveToNext())
//		{
//			planid = cursor.getString(0);
//			create_date = cursor.getString(1);
//			scope = cursor.getString(2);
//			number = cursor.getString(3);
//			state = cursor.getString(4);
//			type = cursor.getString(5);
//			unhandler = getCheckPlanUnhandlerNumber(planid);
//			if(unhandler>0){
//				state="unfinish";//未完成
//			}
//			else{
//				state="finish";//完成
//			}
//			CheckPlanTaskClass = new CheckPlanTaskBean(planid,create_date,scope,number,state,type,false);
//			checkplantask_list.add(CheckPlanTaskClass);
//		}
//		dbhelper.getWritableDatabase().close();
//		return checkplantask_list;
	//}

	//获取待任务个数
	public int getCheckPlanUnhandlerNumber(String task_no){
		String mysql = "select count(*) from check_plan  where state<>'2' and planid ='"+task_no+"';";
		int num=0;
		Cursor cursor=dbhelper.getWritableDatabase().rawQuery(mysql, null);
		while(cursor.moveToNext())
		{
			num=cursor.getInt(0);
		}
		cursor.close();
		dbhelper.getWritableDatabase().close();
		Log.e("unread_number", String.valueOf(num));
		return num;
	};
	/********************************************************************************************\
	 * 获取对应任务号的所有标签
	\********************************************************************************************/
		public ArrayList<CheckPlanBean> getMatchTaskNoTagsForCheckPlan(String selectCondition){
			String mysql = "select * from check_plan where "+selectCondition;
			Log.e("mysql", mysql);
			ArrayList<CheckPlanBean> inputTaskList = new ArrayList<CheckPlanBean>();
			CheckPlanBean cpb;
			Cursor cursor=dbhelper.getWritableDatabase().rawQuery(mysql, null);
			String planid;//计划ID
			String scope;//描述
			String type;//类型
			String number;//计划包含标签数量
			String plan_creater;//用户名
			String create_date;//计划日期
			String tag_id;//标签ID
			String sys_position_id;//仓位ID
			String scan_position_id;
			String state;//状态  
			String finish_date;//完成时间
			String businessId;
			String mortgageCode;
			int num=0;
			while(cursor.moveToNext())
			{
				planid = cursor.getString(1);
				scope = cursor.getString(2);
				type = cursor.getString(3);
				number = cursor.getString(4);
				plan_creater = cursor.getString(5);
				create_date = cursor.getString(6);
				finish_date = cursor.getString(7);
				tag_id = cursor.getString(8);
				sys_position_id = cursor.getString(9);
				scan_position_id = cursor.getString(10);
				state = cursor.getString(11);
				businessId = cursor.getString(12);
				mortgageCode = cursor.getString(13);

				cpb = new CheckPlanBean(planid,scope,type,number,plan_creater,create_date,tag_id,sys_position_id,scan_position_id,state,finish_date,businessId,mortgageCode);
				inputTaskList.add(cpb);
				num++;
			}
			cursor.close();
			dbhelper.getWritableDatabase().close();
			Log.e("num", String.valueOf(num));
			return inputTaskList;
		}
		public List<String> getCheckPlanTagIdformId(String id){
			String mysql = "select * from check_plan where planid='"+id+"'";
			Log.e("mysql", mysql);
			ArrayList<String> inputTaskList = new ArrayList<String>();
			Cursor cursor=dbhelper.getWritableDatabase().rawQuery(mysql, null);
			String tag_id;//标签ID
			while(cursor.moveToNext())
			{
				tag_id = cursor.getString(8);
				inputTaskList.add(tag_id);
			}
			cursor.close();
//			dbhelper.getWritableDatabase().close();
			return inputTaskList;
		}
		
	//按单条，更新出入库信息
//	public int updateCheckState(String tag_id,String position_id,String state)
//	{
////		String sql="update input set tab_state='"+tab_state+"' where tab_no='"+tab_no+"'";	
//	ContentValues cv=new ContentValues();
//	cv.put("state", state);
//	cv.put("scan_position_id", position_id);
//	String[] whereArgs=new String[]{tag_id,"2"};
//	int result= dbhelper.getWritableDatabase().update("check_plan", cv, "tag_id=? and state<>?",whereArgs);
//	dbhelper.getWritableDatabase().close();
//	return result;
//	}
		
//按单条，更新出入库信息
public int updateCheckState(String plan_id,String tag_id,String position_id,String state)
{
	int result=0;
	if(!getPlanState(plan_id).equals("2")){
		//	String sql="update input set tab_state='"+tab_state+"' where tab_no='"+tab_no+"'";	
		ContentValues cv=new ContentValues();
		cv.put("state", state);
		cv.put("scan_position_id", position_id);
		//	Log.e("货架位",position_id);
		String[] whereArgs=new String[]{tag_id,"2",plan_id};
		result= dbhelper.getWritableDatabase().update("check_plan", cv, "tag_id=? and state<>? and planid=?",whereArgs);
		dbhelper.getWritableDatabase().close();
	}
	return result;
}

public String getPlanState(String planid){
	String plan="";
	String mysql = "select plan_state from plan_info where planid='"+planid+"'";
	Cursor cursor=dbhelper.getWritableDatabase().rawQuery(mysql, null);
	while(cursor.moveToNext())
	{
		plan = cursor.getString(0);
	}
	cursor.close();
	dbhelper.getWritableDatabase().close();		
	return plan;
}

public int updatePlanInfoState(String planid)
{
	int result=0;
	ContentValues cv=new ContentValues();
	cv.put("plan_state", "1");
	String[] whereArgs=new String[]{planid,"2"};
	result= dbhelper.getWritableDatabase().update("plan_info", cv, "planid=? and plan_state<>?",whereArgs);
	dbhelper.getWritableDatabase().close();
	return result;
}		
		
public boolean isExistUploadPlan()
{
	boolean isExist=false;
	String sql="select * from plan_info where plan_state='1'";
	Cursor cursor=dbhelper.getWritableDatabase().rawQuery(sql, null);
	while(cursor.moveToNext())
	{
		isExist=true;
	}
	cursor.close();
	return isExist;
}


public String getPlanStateUseTrans(SQLiteDatabase db,String planid){
	String plan="";
	String mysql = "select plan_state from plan_info where planid='"+planid+"'";
	Cursor cursor=db.rawQuery(mysql, null);
	while(cursor.moveToNext())
	{
		plan = cursor.getString(0);
	}
	cursor.close();
//	dbhelper.getWritableDatabase().close();
	
	return plan;
}
/*******************************************************************************\
* 获取选中任务中已扫状态标签的个数
\*******************************************************************************/
public int getCheckPlanSelectedTagsReadedNumber(ArrayList<String> task_list,String read_state){
	int tags_numebr=0;
	for(int i=0;i<task_list.size();i++){
		String task_no = task_list.get(i);
		tags_numebr+=getACheckPlanSelectedTaskReadedTagNumber(task_no,read_state);
	}
	return tags_numebr;
}
		
public int getACheckPlanSelectedTaskReadedTagNumber(String task_ID,String read_type){
	int num=0;
	String mysql = "select * from check_plan where planid='"+task_ID+"' and state='"+read_type+"'";
	Log.e("mysql", mysql);
	Cursor cursor=dbhelper.getWritableDatabase().rawQuery(mysql, null);
	while(cursor.moveToNext())
	{
		num++;
	}
	cursor.close();
//	dbhelper.getWritableDatabase().close();
	Log.e("num", String.valueOf(num));
	return num;
}
		
	//获取任务信息，按状态获取，如果传null只默认加载全部
	public List<CheckPlanUploadBean> getCheckPlanTaskBeans(String state,ArrayList<String> taskId_list)
	{
	List<CheckPlanUploadBean> tasks=new ArrayList<CheckPlanUploadBean>();
	CheckPlanUploadBean task=null;
	for(int i=0;i<taskId_list.size();i++){
		task=new CheckPlanUploadBean();
		String task_no = taskId_list.get(i);
		task.setPlan_id(task_no);
		//!!!!!!!!!!!!!!!!!!!!!!!!!!!!!!!!!!!!!!!!!!!!!!!!!!!!!!!!!!!!!!!
		//特别注意：如果该任务下已读标签个数为0，就不能放入tasks中。
		//!!!!!!!!!!!!!!!!!!!!!!!!!!!!!!!!!!!!!!!!!!!!!!!!!!!!!!!!!!!!!!!
		ArrayList<CheckPlanTagsStateBean> check_state_bean = getReadCheckBean(task_no,state);
		if(check_state_bean.size()>0){
			task.setCheck_plan_tags_state_bean(check_state_bean);
			tasks.add(task);
		}
			
	}
	Log.e("选中任务已读标签数：", String.valueOf(tasks.size()));
	return tasks;
	}

	/********************************************************************************************\
	* 获取对应任务号的所有标签
	\********************************************************************************************/
	public ArrayList<CheckPlanTagsStateBean> getReadCheckBean(String task_ID,String read_state){
	String mysql = "select tag_id ,scan_position_id,state from check_plan where planid='"+task_ID+"' and state='"+read_state+"'";
	Log.e("mysql", mysql);
	ArrayList<CheckPlanTagsStateBean> CheckTaskList = new ArrayList<CheckPlanTagsStateBean>();
	CheckPlanTagsStateBean cp;
	Cursor cursor=dbhelper.getWritableDatabase().rawQuery(mysql, null);
	String tab_no;
	String position;
	String state;

	int num=0;
	while(cursor.moveToNext())
	{
		tab_no = cursor.getString(0);
		position = cursor.getString(1);
		state = cursor.getString(2);
					
		cp = new CheckPlanTagsStateBean(tab_no,position,state);
		CheckTaskList.add(cp);
		num++;
	}
	cursor.close();
	dbhelper.getWritableDatabase().close();
	Log.e("盘点"+task_ID+"标签数量", String.valueOf(num));
	return CheckTaskList;
	}
	//
	//在任务主表中获取任务列表
	public ArrayList<CheckPlanTaskBean> getCheckPlanTaskList(String pawntype){
		String mysql = "select planid,planname,plan_state,type,number,date,description from plan_info ";
		if(pawntype.equals("个贷")){
			//pawntype.equals("个贷")
			mysql+="where description like '%"+pawntype+"%' or description like '%小微%'";
		}else{
			//pawntype.equals("个贷")
			mysql+="where description like '%"+pawntype+"%'";
		}
		mysql+=" order by date desc";
		ArrayList<CheckPlanTaskBean> checkplantask_list = new ArrayList<CheckPlanTaskBean>();
		CheckPlanTaskBean CheckPlanTaskClass;
		Cursor cursor=dbhelper.getWritableDatabase().rawQuery(mysql, null);
		String planid;
		String planname;
		String plan_state;
		String type;
		String number;
		String date;
		String description;
		//int unhandler;
		while(cursor.moveToNext())
		{
			planid = cursor.getString(0);
			planname = cursor.getString(1);
			plan_state = cursor.getString(2);
			type = cursor.getString(3);
			number = cursor.getString(4);
			date = cursor.getString(5);
			description =  cursor.getString(6);
			//unhandler = getCheckPlanUnhandlerNumber(planid);
			if(plan_state.equals("0")){
				plan_state="unfinish";//未完成
			}else if(plan_state.equals("1")){
				plan_state = "working";
			}
			else if(plan_state.equals("2")){
				plan_state="finish";//完成
			}
			CheckPlanTaskClass = new CheckPlanTaskBean(planid,planname,date,description,number,plan_state,type,false);
			checkplantask_list.add(CheckPlanTaskClass);
		}
		cursor.close();
		dbhelper.getWritableDatabase().close();
		return checkplantask_list;
	}

	public String getCheckPlanname(String planid){
		String mysql = "select planname from plan_info where planid='"+planid+"'";	
		Cursor cursor=dbhelper.getWritableDatabase().rawQuery(mysql, null);
		String planname="";
		while(cursor.moveToNext())
		{
			planname = cursor.getString(0);				
		}
		cursor.close();
		dbhelper.getWritableDatabase().close();
		return planname;
	}
	public int updateCheckPlanTagsStateAll(String plan_id, String[] tags, String position_id, String state) {
        SQLiteDatabase db = null;
        int result = 0;
        int totalResult = 0;
        String allString;
        String allPositionId;
        StringBuilder tagString = new StringBuilder();
        try {
            db = dbhelper.getWritableDatabase();
            db.beginTransaction();
            if (!getPlanStateUseTrans(db, plan_id).equals("2")) {//未完成提交
                for (int i = 0; i < tags.length-1; i++) {
                    tagString.append("'"+tags[i]+"',");
                }
                tagString.append("'"+tags[tags.length-1]+"'");//最后一项没有逗号
            }
            allString = "update check_plan set state = '1' where planid = '"+plan_id+"' and tag_id in ("+ tagString.toString() + ") ;";
            allPositionId = "update check_plan set scan_position_id = '"+position_id+"' where planid = '"+plan_id+"';";

            db.execSQL(allString);
            db.execSQL(allPositionId);
            db.setTransactionSuccessful();
        } catch (Exception ex) {
            ex.printStackTrace();
        } finally {
            db.endTransaction();
            //需要关闭数据库20180128
//            db.close();
        }
        return totalResult;
    }
	public int updateCheckPlanTagsState(String plan_id,String[] tags,String position_id, String state){
		SQLiteDatabase  db=null;
		int result=0;
		int totalResult=0;
		try{
			db= dbhelper.getWritableDatabase();
			db.beginTransaction();
			if(!getPlanStateUseTrans(db,plan_id).equals("2")){	
				for(int i=0;i<tags.length;i++)
				{
					String tag_id = tags[i];				
					ContentValues cv=new ContentValues();
					cv.put("state", state);
					cv.put("scan_position_id", position_id);
					String[] whereArgs=new String[]{tag_id,"2",plan_id};
					//更新标签状态
					result = db.update("check_plan", cv, "tag_id=? and state<>? and planid = ?",whereArgs);
					//如果结果为0，插入盘盈列表
					if(result==0){
						//如果存在相同的标签，就不插入
						if(!(isMoreExist(db,plan_id,tag_id))){
							if(tags[i].length()==21){//必须是押品标签
								db.execSQL("insert into check_more(planid,tag_id,sys_position_id,scan_position_id,state) " +
									"values('"+plan_id+"','"+tag_id+"','"+position_id+"','"+position_id+"','"+2+"')");
							}
						}
					}
					totalResult+=result;					
				}
			}
			db.setTransactionSuccessful();
		}
		catch(Exception ex)
		{
			ex.printStackTrace();
		}
		finally
		{
			db.endTransaction();
			//db.close();
		}
		return totalResult;
	}
	
	/**
	 * this use in PingZheng
	 * <p>@author tangjn</p>
	 * <p>@date 2016-4-21</p>
	 * @param plan_id
	 * @param tags
//	 * @param position_id
	 * @param state
	 * @return
	 */
	public int updateCheckPlanTagsState_PingZheng(String plan_id,String[] tags, String state){
		SQLiteDatabase  db=null;
		int result=0;
		int totalResult=0;
		try{
			db= dbhelper.getWritableDatabase();
			db.beginTransaction();
			if(!getPlanStateUseTrans(db,plan_id).equals("2")){	
				for(int i=0;i<tags.length;i++)
				{
					String tag_id = tags[i];				
					ContentValues cv=new ContentValues();
					cv.put("state", state);
					String[] whereArgs=new String[]{tag_id,"2",plan_id};
					//更新标签状态
					result = db.update("check_plan", cv, "tag_id=? and state<>? and planid = ?",whereArgs);
					//如果结果为0，插入盘盈列表
					if(result==0){
						//如果存在相同的标签，就不插入
						if(!(isMoreExist(db,plan_id,tag_id))){
							if(tags[i].length()==21){//必须是押品标签
								db.execSQL("insert into check_more(planid,tag_id,state) " +
									"values('"+plan_id+"','"+tag_id+"','"+2+"')");
							}
						}
					}
					totalResult+=result;					
				}
			}
			db.setTransactionSuccessful();
		}
		catch(Exception ex)
		{
			ex.printStackTrace();
		}
		finally
		{
			db.endTransaction();
			//db.close();
		}
		return totalResult;
	}
	/********************************************************************************************\
	 *-------------------------------------
	 * 调拨DB操作
	 * ------------------------------------
	\********************************************************************************************/
	//判断是否已经存在符合的计划编号和标签ID 
	public boolean isTransferPlanExsit(String tab_no,String plan_id)
	{
		boolean b=false;
		String sql="select * from transfer where tag_id='"+tab_no+"' and transfersid='"+plan_id+"'";
		Cursor cursor=dbhelper.getWritableDatabase().rawQuery(sql, null);
		while(cursor.moveToNext())
		{
			System.out.println("存在！！！！！！！！");
			b=true;
		}
		cursor.close();
		dbhelper.getWritableDatabase().close();
		return b;
	}

	/********************************************************************************************\
	 * 分类查询
	\********************************************************************************************/
		public ArrayList<TransferTaskBean> getTransferTaskClass(String condition){
			ArrayList<TransferTaskBean> transferplantask_list = new ArrayList<TransferTaskBean>();
			String mysql;
			if(condition.equals("null")){
				return transferplantask_list;
			}else{
				mysql = "select transfersid,planname,outuser,tag_id,posi_now,posi_new,state,date_finish from transfer "+condition+";";
			//			 select transfersid,outuser,tag_id,posi_now,posi_new,state,date_finish from transfer where state<>'2';
			}
			Log.e("class sql ", mysql);
//			ArrayList<TransferTaskBean> transferplantask_list = new ArrayList<TransferTaskBean>();
			TransferTaskBean transferTaskBean;
			Cursor cursor=dbhelper.getWritableDatabase().rawQuery(mysql, null);
			String transfersid;
			String planname;
			String outuser;
			String tag_id;
			String posi_now;
			String posi_new;
			String state;
			String finish_date;
			while(cursor.moveToNext())
			{
				transfersid = cursor.getString(0);
				planname = cursor.getString(1);
				outuser = cursor.getString(2);
				tag_id = cursor.getString(3);
				posi_now = cursor.getString(4);
				posi_new = cursor.getString(5);
				state = cursor.getString(6);
				finish_date = cursor.getString(7);
				transferTaskBean = new TransferTaskBean(transfersid,planname,tag_id,outuser,posi_now,posi_new,state,finish_date,false);
				transferplantask_list.add(transferTaskBean);
			}
			cursor.close();
			dbhelper.getWritableDatabase().close();
			return transferplantask_list;
		}

		
		public ArrayList<String> getPositionTags(String mysql){
			ArrayList<String> tagid_list = new ArrayList<String>();
			String tag_id;
			Cursor cursor=dbhelper.getWritableDatabase().rawQuery(mysql, null);
			while(cursor.moveToNext())
			{
				tag_id =  cursor.getString(0);
				tagid_list.add(tag_id);
			}
			cursor.close();
			dbhelper.getWritableDatabase().close();
			return tagid_list;
		}
		
		public TransferTaskBean getMatckTagsBean(String sql){
			
			TransferTaskBean transferTaskBean = new TransferTaskBean();
			Cursor cursor=dbhelper.getWritableDatabase().rawQuery(sql, null);
			String transfersid;
			String planname;
			String outuser;
			String tag_id;
			String posi_now;
			String posi_new;
			String state;
			String finish_date;
			while(cursor.moveToNext())
			{
				transfersid = cursor.getString(0);
				planname = cursor.getString(1);
				outuser = cursor.getString(2);
				tag_id = cursor.getString(3);
				posi_now = cursor.getString(4);
				posi_new = cursor.getString(5);
				state = cursor.getString(6);
				finish_date = cursor.getString(7);
				transferTaskBean = new TransferTaskBean(transfersid,planname,tag_id,outuser,posi_now,posi_new,state,finish_date,false);
				//transferplantask_list.add(transferTaskBean);
			}
			cursor.close();
			dbhelper.getWritableDatabase().close();
			return transferTaskBean;
		}
		

		public String getPositionNewByTagID(String sql){
			String position_new = "0";
			Cursor cursor=dbhelper.getWritableDatabase().rawQuery(sql, null);
			while(cursor.moveToNext())
			{
				position_new = cursor.getString(0);
			}
			cursor.close();
			dbhelper.getWritableDatabase().close();
			return position_new;
		}
		//
		//
		//获取新仓位列表
		public ArrayList<String> getPositionList(String sql){
			ArrayList<String> posi_list = new ArrayList<String>();
			String position_new = "0";
			Cursor cursor=dbhelper.getWritableDatabase().rawQuery(sql, null);
			while(cursor.moveToNext())
			{
				Log.e("posi_new",position_new);
				position_new = cursor.getString(0);
				posi_list.add(position_new);
			}
			cursor.close();
			dbhelper.getWritableDatabase().close();
			return posi_list;
		}
		
		//获取任务ID列表
		public ArrayList<String> getTransferIdList(){
			ArrayList<String> transferid_list = new ArrayList<String>();
			String transferId;
			String mysql = "select transfersid from transfer group by transfersid;";
			Cursor cursor=dbhelper.getWritableDatabase().rawQuery(mysql, null);
			while(cursor.moveToNext())
			{
				transferId =  cursor.getString(0);
				transferid_list.add(transferId);
			}
			cursor.close();
			dbhelper.getWritableDatabase().close();
			return transferid_list;
		}
		
		//获取某个任务下所有标签的数量
		public String getATaskTagsCnt(String transfersid){
			String sql = "select count(*) from transfer where transfersid='"+transfersid+"'";
			String number="0";
			Cursor cursor=dbhelper.getWritableDatabase().rawQuery(sql, null);
			while(cursor.moveToNext())
			{
				number = cursor.getString(0);
			}
			cursor.close();	
			dbhelper.getWritableDatabase().close();
			return number;
		}
		//是否全部处理
		public String isHandlerAllTagsInATask(String transfersid){
			String sql = "select count(*) from transfer where transfersid='"+transfersid+"' and posi_new<>'0'";
			String number="0";
			Cursor cursor=dbhelper.getWritableDatabase().rawQuery(sql, null);
			while(cursor.moveToNext())
			{
				number = cursor.getString(0);
			}
			cursor.close();	
			dbhelper.getWritableDatabase().close();
			return number;
		}
		
		public boolean isSubmit(String transfersid){
			String sql = "select count(*) from transfer where transfersid='"+transfersid+"' and state='2'";
			int number=0;
			Cursor cursor=dbhelper.getWritableDatabase().rawQuery(sql, null);
			while(cursor.moveToNext())
			{
				number = cursor.getInt(0);
			}
			cursor.close();	
			dbhelper.getWritableDatabase().close();
			if(number>0){
				return true;
			}else {
				return false;
			}
		}
		public ArrayList<String> finishiList(String sql){
			Cursor cursor=dbhelper.getWritableDatabase().rawQuery(sql, null);
			ArrayList<String> list = new ArrayList<String>();
			while(cursor.moveToNext())
			{
				String task= cursor.getString(0);
				list.add(task);
			}
			cursor.close();
			dbhelper.getWritableDatabase().close();
			return list;
		}
		public void delete(String sql){
			dbhelper.getWritableDatabase().execSQL(sql);
			dbhelper.getWritableDatabase().close();
		}
/*********************************************************************/
/***盘点处理大数据***/
/*********************************************************************/
//		public int boundPosi(ArrayList<String> tagid_list,String position){
//			SQLiteDatabase  db=null;
//			int result=0;
//			int totalResult=0;
//			try{
//				db= dbhelper.getWritableDatabase();
//				db.beginTransaction();
//				
//				for(int i=0;i<tagid_list.size();i++){			
//					ContentValues cv=new ContentValues();
//					cv.put("posi_new", position);
//					cv.put("state", 1);
//					String[] whereArgs=new String[]{tagid_list.get(i),"2"};
//					//更新标签状态
//					result = db.update("transfer", cv, "tag_id=? and state<>? ",whereArgs);
//					totalResult+=result;
//				}
//				db.setTransactionSuccessful();
//			}
//			catch(Exception ex)
//			{
//				ex.printStackTrace();
//			}
//			finally
//			{
//				db.endTransaction();
//				//db.close();
//			}
//			return totalResult;
//		}
//		
//		
//		public TransferTaskBean dbgetMatckTagsBean(String sql,SQLiteDatabase db){
//			
//			TransferTaskBean transferTaskBean = new TransferTaskBean();
//			Cursor cursor=db.rawQuery(sql, null);
//			String transfersid;
//			String transfersname;
//			String outuser;
//			String tag_id;
//			String posi_now;
//			String posi_new;
//			String state;
//			String finish_date;
//			while(cursor.moveToNext())
//			{
//				transfersid = cursor.getString(0);
//				transfersname = cursor.getString(1);
//				outuser = cursor.getString(2);
//				tag_id = cursor.getString(3);
//				posi_now = cursor.getString(4);
//				posi_new = cursor.getString(5);
//				state = cursor.getString(6);
//				finish_date = cursor.getString(7);
//				transferTaskBean = new TransferTaskBean(transfersid,transfersname,tag_id,outuser,posi_now,posi_new,state,finish_date,true);
//				//transferplantask_list.add(transferTaskBean);
//			}
//			//dbhelper.getWritableDatabase().close();
//			return transferTaskBean;
//		}
//		
//		//获取标签实体
//		public ArrayList<TransferTaskBean> getScanTagObjectList(ArrayList<String> tag_in_plan){
//			ArrayList<TransferTaskBean> searchGetTagsList = new  ArrayList<TransferTaskBean>();
//			SQLiteDatabase  db=null;
//			try{
//				db= dbhelper.getWritableDatabase();
//				db.beginTransaction();
//				for(int i=0;i<tag_in_plan.size();i++){
//					String sql  = "select transfersid,planname,outuser,tag_id,posi_now,posi_new,state,date_finish from transfer where tag_id='"+tag_in_plan.get(i)+"';";
//					TransferTaskBean tagBean = dbgetMatckTagsBean(sql,db);
//					searchGetTagsList.add(tagBean);
//				}
//			}
//			catch(Exception e){
//				e.printStackTrace();
//			}
//			finally
//			{
//				db.endTransaction();
//				//db.close();
//			}
//			return searchGetTagsList;
//		}
		/*****************************************************************
		 * 大数据处理绑定位置	
		 * @param tagid_list
		 * @param position
		 * @return
		 */
			public int boundPosi(ArrayList<String> tagid_list,String position,String taskid){
				SQLiteDatabase  db=null;
				int result=0;
				int totalResult=0;
				try{
					db= dbhelper.getWritableDatabase();
					db.beginTransaction();
					
					for(int i=0;i<tagid_list.size();i++){			
						ContentValues cv=new ContentValues();
						cv.put("posi_new", position);
						cv.put("state", 1);
						String[] whereArgs=new String[]{tagid_list.get(i),"2",taskid};
						//更新标签状态
						result = db.update("transfer", cv, "tag_id=? and state<>? and transfersid=?",whereArgs);
						totalResult+=result;
					}
					db.setTransactionSuccessful();
				}
				catch(Exception ex)
				{
					ex.printStackTrace();
				}
				finally
				{
					db.endTransaction();
					//db.close();
				}
				return totalResult;
			}
			
			
			public TransferTaskBean dbgetMatckTagsBean(String sql,SQLiteDatabase db){
				
				TransferTaskBean transferTaskBean = new TransferTaskBean();
				Cursor cursor=db.rawQuery(sql, null);
				String transfersid;
				String transfersname;
				String outuser;
				String tag_id;
				String posi_now;
				String posi_new;
				String state;
				String finish_date;
				while(cursor.moveToNext())
				{
					transfersid = cursor.getString(0);
					transfersname = cursor.getString(1);
					outuser = cursor.getString(2);
					tag_id = cursor.getString(3);
					posi_now = cursor.getString(4);
					posi_new = cursor.getString(5);
					state = cursor.getString(6);
					finish_date = cursor.getString(7);
					transferTaskBean = new TransferTaskBean(transfersid,transfersname,tag_id,outuser,posi_now,posi_new,state,finish_date,false);
					//transferplantask_list.add(transferTaskBean);
				}
				cursor.close();
				//dbhelper.getWritableDatabase().close();
				return transferTaskBean;
			}
			
			//获取标签实体
			public ArrayList<TransferTaskBean> getScanTagObjectList(ArrayList<String> tag_in_plan){
				ArrayList<TransferTaskBean> searchGetTagsList = new  ArrayList<TransferTaskBean>();
				SQLiteDatabase  db=null;
				try{
					db= dbhelper.getWritableDatabase();
					db.beginTransaction();
					for(int i=0;i<tag_in_plan.size();i++){
						String sql  = "select transfersid,planname,outuser,tag_id,posi_now,posi_new,state,date_finish from transfer where tag_id='"+tag_in_plan.get(i)+"';";
						TransferTaskBean tagBean = dbgetMatckTagsBean(sql,db);
						searchGetTagsList.add(tagBean);
					}
				}
				catch(Exception e){
					e.printStackTrace();
				}
				finally
				{
					db.endTransaction();
					//db.close();
				}
				return searchGetTagsList;
			}
		/**************
		 * 获取调拨任务列表，提供给任务选择界面
		 */
			//在任务主表中获取任务列表
			public ArrayList<TransferPlanTaskBean> getTransferPlanTaskList(){
				String mysql = "select planid,planname,plan_state,type,number,date,description from transfer_plan_info;";
				ArrayList<TransferPlanTaskBean> transferplantask_list = new ArrayList<TransferPlanTaskBean>();
				TransferPlanTaskBean transferPlanTaskBean;
				Cursor cursor=dbhelper.getWritableDatabase().rawQuery(mysql, null);
				String planid;
				String planname;
				String plan_state;
				String type;
				String number;
				String date;
				String description;
				//int unhandler;
				while(cursor.moveToNext())
				{
					planid = cursor.getString(0);
					planname = cursor.getString(1);
					plan_state = cursor.getString(2);
					type = cursor.getString(3);
					number = cursor.getString(4);
					date = cursor.getString(5);
					description =  cursor.getString(6);
					//unhandler = getCheckPlanUnhandlerNumber(planid);
					if(plan_state.equals("0")){
						plan_state="unfinish";//未完成
					}else if(plan_state.equals("1")){
						plan_state = "working";
					}
					else if(plan_state.equals("2")){
						plan_state="finish";//完成
					}
					transferPlanTaskBean = new TransferPlanTaskBean(planid,planname,date,description,number,plan_state,type,false);
					transferplantask_list.add(transferPlanTaskBean);
				}
				cursor.close();
				dbhelper.getWritableDatabase().close();
				return transferplantask_list;
			}
		/***********
		 * 获取对应任务号的所有调拨任务标签
		 */
			public ArrayList<CheckPlanBean> getMatchTaskNoTagsForTransferPlan_1(String selectCondition){
				String mysql = "select * from transfer where "+selectCondition;
				Log.e("mysql", mysql);
				ArrayList<CheckPlanBean> inputTaskList = new ArrayList<CheckPlanBean>();
				CheckPlanBean cpb;
				Cursor cursor=dbhelper.getWritableDatabase().rawQuery(mysql, null);
				String planid;//计划ID
				String scope;//描述
				String type;//类型
				String number;//计划包含标签数量
				String plan_creater;//用户名
				String create_date;//计划日期
				String tag_id;//标签ID
				String sys_position_id;//仓位ID
				String scan_position_id;
				String state;//状态  
				String finish_date;//完成时间
				String businessId;
				String mortgageCode;
				int num=0;
				while(cursor.moveToNext())
				{
					planid = cursor.getString(1);
					scope = cursor.getString(2);
					type = cursor.getString(3);
					number = cursor.getString(4);
					plan_creater = cursor.getString(5);
					create_date = cursor.getString(6);
					finish_date = cursor.getString(7);
					tag_id = cursor.getString(8);
					sys_position_id = cursor.getString(9);
					scan_position_id = cursor.getString(10);
					state = cursor.getString(11);
					businessId = cursor.getString(12);
					mortgageCode = cursor.getString(13);
					
					cpb = new CheckPlanBean(planid,scope,type,number,plan_creater,create_date,tag_id,sys_position_id,scan_position_id,state,finish_date,businessId,mortgageCode);
					inputTaskList.add(cpb);
					num++;
				}
				cursor.close();
				dbhelper.getWritableDatabase().close();
				Log.e("num", String.valueOf(num));
				return inputTaskList;
			}
			
		public ArrayList<TransferTaskBean> getMatchTaskNoTagsForTransferPlan(String sql_condition){
				ArrayList<TransferTaskBean> transfer_list = new ArrayList<TransferTaskBean>();
				TransferTaskBean transferTaskBean = new TransferTaskBean();
				String sql = "select transfersid,planname,outuser,tag_id,posi_now,posi_new,state,date_finish from transfer where "+sql_condition;
				Cursor cursor=dbhelper.getWritableDatabase().rawQuery(sql, null);
				String transfersid;
				String transfersname;
				String outuser;
				String tag_id;
				String posi_now;
				String posi_new;
				String state;
				String finish_date;
				while(cursor.moveToNext())
				{
					transfersid = cursor.getString(0);
					transfersname = cursor.getString(1);
					outuser = cursor.getString(2);
					tag_id = cursor.getString(3);
					posi_now = cursor.getString(4);
					posi_new = cursor.getString(5);
					state = cursor.getString(6);
					finish_date = cursor.getString(7);
					transferTaskBean = new TransferTaskBean(transfersid,transfersname,tag_id,outuser,posi_now,posi_new,state,finish_date,true);
					//transferplantask_list.add(transferTaskBean);
					transfer_list.add(transferTaskBean);
				}
				cursor.close();
				dbhelper.getWritableDatabase().close();
				return transfer_list;
			}

		public Map<String,String> getMatchTags(String[] tags,String plan_id){
			SQLiteDatabase  db=null;
			Cursor cursor = null;
			Map<String,String> matchMap  = new HashMap<String,String>();
			String tag_id=null;
			try{
				db= dbhelper.getWritableDatabase();
				db.beginTransaction();
				for(int i=0;i<tags.length;i++){
					cursor = db.rawQuery("select tag_id from transfer where tag_id = '"+tags[i]+"' and transfersid='"+plan_id+"';",null);
					while(cursor.moveToNext())
					{
						tag_id = cursor.getString(0);
						matchMap.put(tag_id, tag_id);
						cursor.close();
					}
				}
				db.setTransactionSuccessful();
			}catch(Exception e){
				e.printStackTrace();
			}finally{
				db.endTransaction();
			}
			return matchMap;
		}

		public String getATaskName(String task_id){
			SQLiteDatabase  db=null;
			Cursor cursor = null;
			String task_name=null;
			Log.e("task_id", task_id);
			try{
				db= dbhelper.getWritableDatabase();
				db.beginTransaction();
				String sql = "select planname from transfer where transfersid='"+task_id+"';";
				Log.e("sql", sql);
				cursor = db.rawQuery(sql, null);
				while(cursor.moveToNext()){
					task_name = cursor.getString(0);
				}
				db.setTransactionSuccessful();
			}
			catch(Exception ex)
			{
				ex.printStackTrace();
			}
			finally
			{
				db.endTransaction();
				Log.e("task_name", task_name);
				//db.close();
			}
			return task_name;
		}

		public int updatePartTransferTagList(String taskid,String position){
			SQLiteDatabase  db=null;
//			Log.e("旧地址：", position);
//			Log.e("任务id:", taskid);
			int result=0;
			try{
				db= dbhelper.getWritableDatabase();
				db.beginTransaction();
				
				ContentValues cv=new ContentValues();
				cv.put("posi_new", position);
				cv.put("state", 1);
				String[] whereArgs=new String[]{taskid};
				//更新标签状态
				result = db.update("transfer", cv, "posi_new="+0+" and state<>"+2+" and transfersid=?",whereArgs);
				db.setTransactionSuccessful();
			}
			catch(Exception ex)
			{
				ex.printStackTrace();
			}
			finally
			{
				db.endTransaction();
//				Log.e("设置就地址数量", String.valueOf(result));
				//db.close();
			}
			return result;
		}

	/********************************************************************************************************\
	 * 	二期
	\********************************************************************************************************/
		/****
		 * 判断入库任务是否存在
		 */
		public boolean isExistAccountTask(String applyid,String rfid_code,String type)
		{
			boolean isExist=false;
			String sql="select * from pabaccount where apply_id='"+applyid+"' and rfid_code='"+rfid_code+"'"+" and apply_type='"+type+"'";
			Cursor cursor=dbhelper.getWritableDatabase().rawQuery(sql, null);
			while(cursor.moveToNext())
			{
				System.out.println("存在");
				Log.e("任务"+applyid+";"+rfid_code+";"+type, "存在");
				isExist=true;
			}
			cursor.close();
			return isExist;
		}
		/*****
		 * 获取申请单列表
		 */
		public ArrayList<Apply> getApplyList(String apply_type,String type){
			ArrayList<Apply> applys=new ArrayList<Apply>();
			String sql;
			if(apply_type.equals(StaticUtil.ACCDESTROY)){
				sql="select * from pabaccount where apply_type='"+apply_type+"' group by apply_id order by tran_time desc;";
			}else{
				sql="select * from pabaccount where apply_type='"+apply_type+"' and type like '%"+type+"%' group by apply_id order by tran_time desc;";
			}
			
				
			Cursor cursor=dbhelper.getWritableDatabase().rawQuery(sql, null);
			while(cursor.moveToNext())
			{
				Apply ap =new Apply(
					//cursor.getInt(0), //id
					cursor.getString(1),
					cursor.getString(7),
					cursor.getString(10));
					applys.add(ap);
				}
			cursor.close();
			dbhelper.getWritableDatabase().close();
			return applys;
		 }
		/****
		 * 入库
		 */
		public boolean downloadAccountToDB(
				String apply_id,
				String apply_type,
				String rfid_code,
				String acc_name,
				String acc_no,
				String position,
				String tran_time,
				String state,
				String type,
				String apply_state){
			boolean b=true;
			ContentValues cv=new ContentValues();
			cv.put(" apply_id",apply_id);
			cv.put(" apply_type",apply_type);
			cv.put(" rfid_code",rfid_code);
			cv.put(" acc_no",acc_no);
			cv.put(" acc_name",acc_name);
			cv.put(" position",position);
			cv.put(" tran_time",tran_time);
			cv.put(" state",state);
			cv.put(" type", type);
			cv.put(" apply_state", apply_state);
			try{
				dbhelper.getReadableDatabase().insert("pabaccount","_id",cv);
			}
			catch(Exception ex)
			{
				ex.printStackTrace();
				b=false;
			}
			return b;
		}
		/******
		 * 获取入库任务
		 */
		public ArrayList<Account> getInAccountTaskList(String apply_type,String state,String type,String apply_id){
			ArrayList<Account> accouts=new ArrayList<Account>();
			String sql="";
			if(apply_type.equals(StaticUtil.ACCDESTROY)){
				sql="select * from pabaccount where apply_type='"+apply_type+"' and state='"+state+"' and type='parent' and apply_id='"+apply_id+"' order by position asc";
			}else{
				sql="select * from pabaccount where apply_type='"+apply_type+"' and state='"+state+"' and type like '%"+type+"%' and apply_id='"+apply_id+"' order by position asc";
			}
			Cursor cursor=dbhelper.getWritableDatabase().rawQuery(sql, null);
			while(cursor.moveToNext())
			{
				Account acc =new Account(
//						cursor.getInt(0), //id
						cursor.getString(1),
						cursor.getString(2),
						cursor.getString(3), 
						cursor.getString(4),
						cursor.getString(5), 
						cursor.getString(6), 
						cursor.getString(7), 
						cursor.getString(8));
				accouts.add(acc);
			}
			cursor.close();
			dbhelper.getWritableDatabase().close();
			return accouts;
		}
		
		public ArrayList<Account> getDestroyTaskList(String apply_type,String state,String apply_id){
			ArrayList<Account> accouts=new ArrayList<Account>();
			String sql="select * from pabaccount where apply_type='"+apply_type+"' and state='"+state+"' and apply_id='"+apply_id+"' and type='parent' order by tran_time desc";
			
			Cursor cursor=dbhelper.getWritableDatabase().rawQuery(sql, null);
			while(cursor.moveToNext())
			{
				Account acc =new Account();
//						cursor.getInt(0), //id
				acc.setApply_id(cursor.getString(1));
				acc.setApply_type(cursor.getString(2));
				acc.setRfid_code(cursor.getString(3)); 
				acc.setAcc_no(cursor.getString(4));
				acc.setAcc_name(cursor.getString(5)); 
				acc.setPosition(cursor.getString(6)); 
				acc.setTrans_time(cursor.getString(7)); 
				acc.setState(cursor.getString(8));
				acc.setTarget(getTargetList(cursor.getString(1),apply_type,state,cursor.getString(4)));
				accouts.add(acc);
			}
			cursor.close();
			dbhelper.getWritableDatabase().close();
			Log.e("all", JSON.toJSONString(accouts));
			return accouts;
		}
		
		public ArrayList<Account> getTargetList(String apply_id,String apply_type,String state,String acc_no){
			ArrayList<Account> accouts=new ArrayList<Account>();
			String sql="select * from pabaccount where apply_id='"+apply_id+"' and apply_type='"+apply_type+"' and state='"+state+"' and acc_no='"+acc_no+"' and type='child' order by tran_time desc";
			
			Cursor cursor=dbhelper.getWritableDatabase().rawQuery(sql, null);
			Log.e("child number",String.valueOf(cursor.getColumnCount()));
			while(cursor.moveToNext())
			{
				Account acc =new Account(
//						cursor.getInt(0), //id
						cursor.getString(1),
						cursor.getString(2),
						cursor.getString(3), 
						cursor.getString(4),
						cursor.getString(5), 
						cursor.getString(6), 
						cursor.getString(7), 
						cursor.getString(8));
				accouts.add(acc);
			}
			cursor.close();
			dbhelper.getWritableDatabase().close();
			Log.e("children", JSON.toJSONString(accouts));
			return accouts;
		}
		
		
		/***************************************\
		 * 新盘点相关2015-10-23
		\***************************************/
		
		public ArrayList<InventoryPosition> getPositionsByTaskId(String task_id){
			ArrayList<InventoryPosition> list=new ArrayList<InventoryPosition>();
			String sql="select sys_position_id,sum(state='0') from check_plan where planid='"+task_id+"' group by sys_position_id order by sys_position_id asc";
			
			Cursor cursor=dbhelper.getWritableDatabase().rawQuery(sql, null);
			Log.e("child number",String.valueOf(cursor.getColumnCount()));
			while(cursor.moveToNext())
			{
				InventoryPosition ip = new InventoryPosition();
				ip.setPosition(cursor.getString(0));
				ip.setSelected(false);
				ip.setUnscanNumber(cursor.getString(1));
				//ip.setUnscanNumber(String.valueOf(getOnePositionUnScanNumber(task_id,cursor.getString(0))));
				list.add(ip);
			}
			cursor.close();
			dbhelper.getWritableDatabase().close();
			return list;
		}
		
//		public int getOnePositionUnScanNumber(String taskid,String position){
//			int number=0;
//			String sql="select count(*) from check_plan where planid='"+taskid+"' and sys_position_id ='"+position+"' and state='0'";
//			
//			Cursor cursor=dbhelper.getWritableDatabase().rawQuery(sql, null);
//			Log.e("child number",String.valueOf(cursor.getColumnCount()));
//			while(cursor.moveToNext())
//			{			
//				number = cursor.getInt(0);			
//			}
//			cursor.close();
//			dbhelper.getWritableDatabase().close();
//			return number;
//		}
		
		public int getNumber(String select_condition){
			int number = 0;
			String sql="select count(*) from check_plan where "+select_condition;
			
			Cursor cursor=dbhelper.getWritableDatabase().rawQuery(sql, null);
			Log.e("child number",String.valueOf(cursor.getColumnCount()));
			while(cursor.moveToNext())
			{
				number = cursor.getInt(0);
			}
			cursor.close();
			dbhelper.getWritableDatabase().close();
			return number;
		}	
		
		/********************************************************
		 * new inventory
		 ********************************************************/
		/***
		 * upload the inventory task state.
		 * state 0:default
		 * state 1:inventorying
		 * state 2:finish
		 * @param id
		 * @return
		 */
		public int updateInventoryTaskState(String id,String now_state,String new_state)
		{
		    ContentValues cv=new ContentValues();		    
			cv.put("plan_state", new_state);			
			String[] whereArgs=new String[]{id,now_state};
			int result=dbhelper.getReadableDatabase().update("plan_info", cv, "planid= ? and plan_state<> ?",whereArgs);
			return result;			
		}
		
//		public int updateInventoryTagsState(String id,String now_state,String new_state)
//		{
//		    ContentValues cv=new ContentValues();		    
//			cv.put("state", new_state);			
//			String[] whereArgs=new String[]{id,now_state};
//			int result=dbhelper.getReadableDatabase().update("check_plan", cv, "planid= ? and state= ?",whereArgs);
//			return result;			
//		}
}
