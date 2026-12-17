package com.ciric.db;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import com.ciric.bean.CheckPlanUpload;

import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.util.Log;
import android.widget.Toast;

public class BigDBFactory {
	private DBOpenHelper dbhelper;
	private Context context;
	public BigDBFactory(Context context)
	{
		dbhelper=new DBOpenHelper(context, "ipms_digit.db", null, 7);
		this.context=context;
	}
	/**
	 * 上传更新
	 * @return
	 */
	public int upLoadCheckPlanUpdate()
	{
	    ContentValues cv=new ContentValues();
		cv.put("plan_state", "2");
		String[] whereArgs=new String[]{"1"};
		int result=dbhelper.getReadableDatabase().update("plan_info", cv, "plan_state=?",whereArgs);
		return result;
		
	}
	/*盘点上传信息组装*/
//	public List<CheckPlanUpload> getCheckUploads()
//	{
//		List<CheckPlanUpload> check_uploads=new ArrayList<CheckPlanUpload>();
//		CheckPlanUpload check_upload=null;
//		String sql="select planid from plan_info where plan_state='1'";//上传
//		Cursor cursor=dbhelper.getReadableDatabase().rawQuery(sql, null);
//		while (cursor.moveToNext()) {
//			check_upload=new CheckPlanUpload();
//			String planid=cursor.getString(0);
//			check_upload.setPlan_id(planid);
//			StringBuffer pawnids_bf=new StringBuffer();
//			String sql_pawnids="select tag_id,sys_position_id,state,scan_position_id from check_plan where planid='"+planid+"'";
//			Cursor cursor2=dbhelper.getReadableDatabase().rawQuery(sql_pawnids, null);
//			System.out.println("checksize"+cursor2.getColumnCount());
//			while(cursor2.moveToNext())
//			{
//				String state = cursor2.getString(2);
//				String sys_posi = cursor2.getString(1).trim();
//				String scan_posi = cursor2.getString(3).trim();
//				if(state.equals("0")){
//					state = "3";//盘亏了
//				}if(state.equals("1")){
//					if(sys_posi.equals(scan_posi)){
//						state = "1";//正常
//					}else{
//						state = "2";//盘盈
//					}
//				}
//				pawnids_bf.append("#"+cursor2.getString(0)+"_"+cursor2.getString(1)+"_"+state);
//			}
//			pawnids_bf.delete(0, 1);
//			check_upload.setPwinds(pawnids_bf.toString());
//			check_uploads.add(check_upload);
//		}
//		return check_uploads;
//	}
	
	
	
	public List<CheckPlanUpload> getCheckUploads()
	{
		String isAllCheck="0";//盘库类型
		List<CheckPlanUpload> check_uploads=new ArrayList<CheckPlanUpload>();
		CheckPlanUpload check_upload=null;
		String sql="select planid,type from plan_info where plan_state='1'";//上传
		Cursor cursor=dbhelper.getReadableDatabase().rawQuery(sql, null);
		while (cursor.moveToNext()) {
			isAllCheck = cursor.getString(1);//给盘库类型赋值
			check_upload=new CheckPlanUpload();
			String planid=cursor.getString(0);
			check_upload.setPlan_id(planid);
			StringBuffer pawnids_bf=new StringBuffer();
			String sql_pawnids="select tag_id,sys_position_id,state,scan_position_id from check_plan where planid='"+planid+"'";
			Cursor cursor2=dbhelper.getReadableDatabase().rawQuery(sql_pawnids, null);
			System.out.println("checksize"+cursor2.getColumnCount());
			while(cursor2.moveToNext())
			{
				String state = cursor2.getString(2);
				String sys_posi = cursor2.getString(1);//系统位置
				String scan_posi = cursor2.getString(3);//扫描位置
				if(state.equals("0")){
					state = "3";//盘亏了
				}else if(state.equals("1")){//盘到了，但是 还要判断是正常还是盘盈
					if(sys_posi.equals(scan_posi)){//不相等也是正常的,不能算盘盈
						//do nothing
						state = "1";//正常
					}else{
						state="1";
					}
				}else if(state.equals("2")){
					state = "2";//盘盈了
				}
				//需要注意的是，所在仓位应该是盘点到的位置还是系统的位置呢，这里用的是扫面到的仓位
				pawnids_bf.append("#"+cursor2.getString(0)+"_"+scan_posi+"_"+state);
			}
			/*************************************************************/
			//盘盈操作,首先需要判断是否是全酷盘吧
			if(isAllCheck.equals("1")){//"1"是全库盘的标志
				String sql_more="select tag_id,scan_position_id from check_more where planid='"+planid+"'";
				Cursor cursor3=dbhelper.getReadableDatabase().rawQuery(sql_more, null);
				while(cursor3.moveToNext())
				{
					String tag_id_more = cursor3.getString(0);
					String posi_more = cursor3.getString(1);
					pawnids_bf.append("#"+tag_id_more+"_"+posi_more+"_"+"2");
				}
			}
			
			/*************************************************************/
			pawnids_bf.delete(0, 1);
			Log.e("check_xml", pawnids_bf.toString());
			check_upload.setPwinds(pawnids_bf.toString());
			check_uploads.add(check_upload);
		}
		dbhelper.getWritableDatabase().close();
		return check_uploads;
	}
	/**
	 *cvs插入内容数组
	 */
	/*public boolean savePubInOutAll(ContentValues[] cvs)//,String position
	{
		boolean b=true;
		SQLiteDatabase  db=null;
		try{
			db=dbhelper.getReadableDatabase();
			db.beginTransaction();
			for(int i=0;i<cvs.length;i++)
			{
				ContentValues cv=cvs[i];
				System.out.println(cv.get("task_no"));
				db.insert("pubInOut","id",cv);
			}
			db.setTransactionSuccessful();
		}
		catch(Exception ex)
		{
			ex.printStackTrace();
			b=false;
		}
		finally
		{
			db.endTransaction();
		}
		return b;
	}*/
	public boolean savePlanInfo(String planid,String planname,String plan_state,String type,String number,String date,String description)
	{
		boolean b=false;
		ContentValues cv=new ContentValues();
		cv.put("planid", planid);
		cv.put("planname", planname);
		cv.put("plan_state", plan_state);
		cv.put("type", type);
		cv.put("number", number);
		cv.put("date", date);
		cv.put("description", description);
		try{
			dbhelper.getReadableDatabase().insert("plan_info", "id", cv);
			b=true;
			
		}
		catch(Exception ex)
		{
			b=false;
			ex.printStackTrace();
		}
			return b;
	}
	public boolean saveCheckAll(List<ContentValues> cvs)
	{
		boolean b=true;
		SQLiteDatabase  db=null;
		try{
			db=dbhelper.getReadableDatabase();
			db.beginTransaction();
			for(int i=0;i<cvs.size();i++)
			{
				ContentValues cv=cvs.get(i);
				db.insert("check_plan","id",cv);
			}
			db.setTransactionSuccessful();
			
		}
		catch(Exception ex)
		{
			ex.printStackTrace();
			b=false;
		}
		finally
		{
			db.endTransaction();
		}
		return b;
	}
	public boolean existPlan(String planid)
	{
		System.out.println("existPlan");
		boolean b=false;
		String existPlan="select * from plan_info where planid='"+planid+"'";
		Cursor cursor=dbhelper.getReadableDatabase().rawQuery(existPlan,null);
		while(cursor.moveToNext())
		{
		//	Toast.makeText(context, "存在", Toast.LENGTH_LONG).show();
			b=true;
		}
		return b;
	}
	
	public int updatePubInOutState(String tab_state,String tab_no[],String task_no,String type)
	{
		SQLiteDatabase  db=null;
		int result=0;
		try{
			db= dbhelper.getWritableDatabase();
			db.beginTransaction();
		for(int i=0;i<tab_no.length;i++)
		{
			ContentValues cv=new ContentValues();
			cv.put("tab_state", tab_state);
		 String[] whereArgs=new String[]{tab_no[i],task_no,type};
		 result+=db.update("pubInOut", cv, "tab_no=? and task_no=? and type=?",whereArgs);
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
		}
		return result;
	}
	
	
	
	/***************************
	 * 调拨
	 * 任务明细插入数据库
	 * 调拨任务使用事务处理把下载任务明细保存到数据库中
	 * 使用事务可以极大提高软件的性能,在处理大数据的时候优势特别明显
	 * @param cvs
	 * @return
	 */
		public boolean saveTransferAll(List<ContentValues> cvs)
		{
			boolean b=true;
			SQLiteDatabase  db=null;
			try{
				db=dbhelper.getReadableDatabase();
				db.beginTransaction();
				for(int i=0;i<cvs.size();i++)
				{
					ContentValues cv=cvs.get(i);
					db.insert("transfer","id",cv);
				}
				db.setTransactionSuccessful();
				
			}
			catch(Exception ex)
			{
				ex.printStackTrace();
				b=false;
			}
			finally
			{
				db.endTransaction();
				dbhelper.getWritableDatabase().close();
			}
			return b;
		}
	/*************
	 * 调拨概要表中是否存在调拨任务
	 */
		public boolean existTransferPlan(String planid)
		{
			//System.out.println("existPlan");
			boolean b=false;
			String existPlan="select * from transfer_plan_info where planid='"+planid+"'";
			Cursor cursor=dbhelper.getReadableDatabase().rawQuery(existPlan,null);
			while(cursor.moveToNext())
			{
				b=true;
			}
			dbhelper.getWritableDatabase().close();
			return b;
		}
		
	/****
	 * 将调拨任务保存到调拨概要表中
	 * @param planid
	 * @param planname
	 * @param plan_state
	 * @param type
	 * @param number
	 * @param date
	 * @param description
	 * @return
	 */
		public boolean saveTransferPlanInfo(String planid,String planname,String plan_state,String type,String number,String date,String description)
		{
			boolean b=false;
			ContentValues cv=new ContentValues();
			cv.put("planid", planid);
			cv.put("planname", planname);
			cv.put("plan_state", plan_state);
			cv.put("type", type);
			cv.put("number", number);
			cv.put("date", date);
			cv.put("description", description);
			try{
				dbhelper.getReadableDatabase().insert("transfer_plan_info", "id", cv);
				b=true;
				dbhelper.getWritableDatabase().close();
			}
			catch(Exception ex)
			{
				b=false;
				ex.printStackTrace();
			}
				return b;
		}
	
		/************************************************************************************************************
		 * new inventory
		 ************************************************************************************************************/
		
		/***
		 * get inventory tags by a task id.
		 * @param id
		 * @return
		 */
		public List<CheckPlanUpload> getInventoryUploads(String id)
		{
			String isAllCheck="0";//盘库类型
			List<CheckPlanUpload> check_uploads=new ArrayList<CheckPlanUpload>();
			CheckPlanUpload check_upload=null;
			
			isAllCheck = getInventoryType(id);
			check_upload=new CheckPlanUpload();
			
			check_upload.setPlan_id(id);
			StringBuffer pawnids_bf=new StringBuffer();
			String sql_pawnids="select tag_id,sys_position_id,state,scan_position_id from check_plan where planid='"+id+"'";
			Cursor cursor2=dbhelper.getReadableDatabase().rawQuery(sql_pawnids, null);
			System.out.println("checksize"+cursor2.getColumnCount());
			while(cursor2.moveToNext())
			{
				String state = cursor2.getString(2);
				String sys_posi = cursor2.getString(1);//系统位置
				String scan_posi = cursor2.getString(3);//扫描位置
				if(state.equals("0")){
					state = "3";//盘亏了
				}else if(state.equals("1")){//盘到了，但是 还要判断是正常还是盘盈
					if(sys_posi.equals(scan_posi)){//不相等也是正常的,不能算盘盈
						//do nothing
						state = "1";//正常
					}else{
						state="1";
					}
				}else if(state.equals("2")){
					state = "2";//盘盈了
				}
				//需要注意的是，所在仓位应该是盘点到的位置还是系统的位置呢，这里用的是扫面到的仓位
				pawnids_bf.append("#"+cursor2.getString(0)+"_"+scan_posi+"_"+state);
			}
			/*************************************************************/
			//盘盈操作,首先需要判断是否是全酷盘吧
			if(isAllCheck.equals("1")){//"1"是全库盘的标志
				String sql_more="select tag_id,scan_position_id from check_more where planid='"+id+"'";
				Cursor cursor3=dbhelper.getReadableDatabase().rawQuery(sql_more, null);
				while(cursor3.moveToNext())
				{
					String tag_id_more = cursor3.getString(0);
					String posi_more = cursor3.getString(1);
					pawnids_bf.append("#"+tag_id_more+"_"+posi_more+"_"+"2");
				}
			}
				
			/*************************************************************/
			pawnids_bf.delete(0, 1);
			Log.e("check_xml", pawnids_bf.toString());
			check_upload.setPwinds(pawnids_bf.toString());
			check_uploads.add(check_upload);
			//}
			dbhelper.getWritableDatabase().close();
			return check_uploads;
		}
		
		/***
		 * get inventory tags by a task id. PingZheng use.
		 * @param id
		 * @return
		 */
		public List<CheckPlanUpload> getInventoryUploads_PingZheng(String id)
		{
			String isAllCheck="0";//盘库类型
			List<CheckPlanUpload> check_uploads=new ArrayList<CheckPlanUpload>();
			CheckPlanUpload check_upload=null;
			
			isAllCheck = getInventoryType(id);
			check_upload=new CheckPlanUpload();
			
			check_upload.setPlan_id(id);
			StringBuffer pawnids_bf=new StringBuffer();
			String sql_pawnids="select tag_id,sys_position_id,state,scan_position_id from check_plan where planid='"+id+"'";
			Cursor cursor2=dbhelper.getReadableDatabase().rawQuery(sql_pawnids, null);
			System.out.println("checksize"+cursor2.getColumnCount());
			while(cursor2.moveToNext())
			{
				String state = cursor2.getString(2);
				if(state.equals("0")){
					state = "03";//盘亏了
				}else if(state.equals("1")){//盘到了，但是 还要判断是正常还是盘盈
					state="01";
				}else if(state.equals("2")){
					state = "02";//盘盈了
				}
				//需要注意的是，所在仓位应该是盘点到的位置还是系统的位置呢，这里用的是扫面到的仓位
				pawnids_bf.append("#"+cursor2.getString(0)+"_"+state);
			}
			/*************************************************************/
			//盘盈操作,首先需要判断是否是全酷盘吧
			if(isAllCheck.equals("1")){//"1"是全库盘的标志
				String sql_more="select tag_id,scan_position_id from check_more where planid='"+id+"'";
				Cursor cursor3=dbhelper.getReadableDatabase().rawQuery(sql_more, null);
				while(cursor3.moveToNext())
				{
					String tag_id_more = cursor3.getString(0);
					pawnids_bf.append("#"+tag_id_more+"_"+"02");
				}
			}
				
			/*************************************************************/
			pawnids_bf.delete(0, 1);
			Log.e("check_xml", pawnids_bf.toString());
			check_upload.setPwinds(pawnids_bf.toString());
			check_uploads.add(check_upload);
			//}
			dbhelper.getWritableDatabase().close();
			return check_uploads;
		}
	
		/***
		 * get inventory type from table:plan_info
		 * type 1:inventory all of a storeroom
		 * type 0:not all
		 * @param id
		 * @return
		 */
		public String getInventoryType(String id){
			String mysql = "select type from plan_info where planid='"+id+"'";	
			Cursor cursor=dbhelper.getWritableDatabase().rawQuery(mysql, null);
			String type="";
			while(cursor.moveToNext())
			{
				type = cursor.getString(0);				
			}
			dbhelper.getWritableDatabase().close();
			return type;
		}
		
		/***
		 * get inventory state from table:plan_info
		 * state 0:default
		 * state 1:inventorying
		 * state 2:finished
		 * @param id
		 * @return
		 */
		public String getInventoryState(String id){
			String mysql = "select plan_state from plan_info where planid='"+id+"'";	
			Cursor cursor=dbhelper.getWritableDatabase().rawQuery(mysql, null);
			String state="";
			while(cursor.moveToNext())
			{
				state = cursor.getString(0);				
			}
			dbhelper.getWritableDatabase().close();
			return state;
		}
		
		
}
