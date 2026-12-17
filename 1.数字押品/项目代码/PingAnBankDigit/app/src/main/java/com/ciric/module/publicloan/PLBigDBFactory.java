/**
 * 
 */
package com.ciric.module.publicloan;

import java.util.ArrayList;
import java.util.List;

import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.util.Log;

import com.ciric.bean.CheckPlanBean;
import com.ciric.bean.CheckPlanUpload;
import com.ciric.bean.InventoryPosition;
import com.ciric.db.DBOpenHelper;

/**
 * <p>@author tangjn</p>
 * <p>@date 2017-3-14</p>
 */
public class PLBigDBFactory
{

	private DBOpenHelper dbhelper;
	private Context context;
	public PLBigDBFactory(Context context)
	{
		dbhelper=new DBOpenHelper(context, "ipms_digit.db", null, 7);
		this.context=context;
	}
	/************************************************************************************************************
	 * new inventory
	 ************************************************************************************************************/
	
	/***
	 * get inventory type from table:plan_info
	 * 盘点任务范围：00：全部，01非全库盘
	 * @param id
	 * @return
	 */
	public boolean isInventoryAll(String id){
		String mysql = "select type from plan_info where planid='"+id+"'";	
		Cursor cursor=dbhelper.getWritableDatabase().rawQuery(mysql, null);
		String type="";
		while(cursor.moveToNext())
		{
			type = cursor.getString(0);				
		}
		dbhelper.getWritableDatabase().close();
		if(type.equals("00"))
		{
			return true;
		}
		return false;
	}

	/***
	 * get inventory type from table:plan_info
	 * 盘点任务范围：00：全部，01非全库盘
	 * @param id
	 * @return
	 */
	public boolean isLossInventoryAll(String id){
		String mysql = "select type from loss_plan_info where planid='"+id+"'";
		Cursor cursor=dbhelper.getWritableDatabase().rawQuery(mysql, null);
		String type="";
		while(cursor.moveToNext())
		{
			type = cursor.getString(0);
		}
		dbhelper.getWritableDatabase().close();
		if(type.equals("00"))
		{
			return true;
		}
		return false;
	}

	/***
	 * get inventory type from table:plan_info
	 * 盘点任务范围：00：全部，01非全库盘
	 * @param id
	 * @return
	 */
	public boolean isSpotInventoryAll(String id){
		String mysql = "select type from spot_plan_info where planid='"+id+"'";
		Cursor cursor=dbhelper.getWritableDatabase().rawQuery(mysql, null);
		String type="";
		while(cursor.moveToNext())
		{
			type = cursor.getString(0);
		}
		dbhelper.getWritableDatabase().close();
		if(type.equals("00"))
		{
			return true;
		}
		return false;
	}
	
	/***
	 * get inventory tags by a task id.
	 * @param id
	 * @return
	 */
	public List<CheckPlanUpload> getInventoryUploads(String id)
	{
		boolean isAllCheck=false;//盘库类型
		List<CheckPlanUpload> check_uploads=new ArrayList<CheckPlanUpload>();
		CheckPlanUpload check_upload=null;
		
		isAllCheck = isInventoryAll(id);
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
				state = "03";//盘亏了
			}else if(state.equals("1")){//盘到了，但是 还要判断是正常还是盘盈
				if(sys_posi.equals(scan_posi)){//不相等也是正常的,不能算盘盈
					//do nothing
					state = "01";//正常
				}else{
					state = "01";
				}
			}else if(state.equals("2")){
				state = "02";//盘盈了
			}
			//需要注意的是，所在仓位应该是盘点到的位置还是系统的位置呢，这里用的是扫面到的仓位
			pawnids_bf.append("#"+cursor2.getString(0)+"_"+state);
		}
		/*************************************************************/
		//盘盈操作,首先需要判断是否是全酷盘吧
		if(isAllCheck){//"1"是全库盘的标志
			String sql_more="select tag_id,scan_position_id from check_more where planid='"+id+"'";
			Cursor cursor3=dbhelper.getReadableDatabase().rawQuery(sql_more, null);
			while(cursor3.moveToNext())
			{
				String tag_id_more = cursor3.getString(0);
				String posi_more = cursor3.getString(1);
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
	 * get inventory tags by a task id.
	 * @param id
	 * @return
	 */
	public List<CheckPlanUpload> getLossInventoryUploads(String id)
	{
		boolean isAllCheck=false;//盘库类型
		List<CheckPlanUpload> check_uploads=new ArrayList<CheckPlanUpload>();
		CheckPlanUpload check_upload=null;

		isAllCheck = isLossInventoryAll(id);
		check_upload=new CheckPlanUpload();

		check_upload.setPlan_id(id);
		StringBuffer pawnids_bf=new StringBuffer();
		String sql_pawnids="select tag_id,sys_position_id,state,scan_position_id from loss_check_plan where planid='"+id+"'";
		Cursor cursor2=dbhelper.getReadableDatabase().rawQuery(sql_pawnids, null);
		System.out.println("checksize"+cursor2.getColumnCount());
		while(cursor2.moveToNext())
		{
			String state = cursor2.getString(2);
			String sys_posi = cursor2.getString(1);//系统位置
			String scan_posi = cursor2.getString(3);//扫描位置
			if(state.equals("0")){
				state = "03";//盘亏了
			}else if(state.equals("1")){//盘到了，但是 还要判断是正常还是盘盈
				if(sys_posi.equals(scan_posi)){//不相等也是正常的,不能算盘盈
					//do nothing
					state = "01";//正常
				}else{
					state = "01";
				}
			}else if(state.equals("2")){
				state = "02";//盘盈了
			}
			//需要注意的是，所在仓位应该是盘点到的位置还是系统的位置呢，这里用的是扫面到的仓位
			pawnids_bf.append("#"+cursor2.getString(0)+"_"+state);
		}
		/*************************************************************/
		//盘盈操作,首先需要判断是否是全酷盘吧
		if(isAllCheck){//"1"是全库盘的标志
			String sql_more="select tag_id,scan_position_id from loss_check_more where planid='"+id+"'";
			Cursor cursor3=dbhelper.getReadableDatabase().rawQuery(sql_more, null);
			while(cursor3.moveToNext())
			{
				String tag_id_more = cursor3.getString(0);
				String posi_more = cursor3.getString(1);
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

	public List<CheckPlanUpload> getSpotInventoryUploads(String id)
	{
		boolean isAllCheck=false;//盘库类型
		List<CheckPlanUpload> check_uploads=new ArrayList<CheckPlanUpload>();
		CheckPlanUpload check_upload=null;

		isAllCheck = isSpotInventoryAll(id);
		check_upload=new CheckPlanUpload();

		check_upload.setPlan_id(id);
		StringBuffer pawnids_bf=new StringBuffer();
		String sql_pawnids="select tag_id,sys_position_id,state,scan_position_id from spot_check_plan where planid='"+id+"'";
		Cursor cursor2=dbhelper.getReadableDatabase().rawQuery(sql_pawnids, null);
		System.out.println("checksize"+cursor2.getColumnCount());
		while(cursor2.moveToNext())
		{
			String state = cursor2.getString(2);
			String sys_posi = cursor2.getString(1);//系统位置
			String scan_posi = cursor2.getString(3);//扫描位置
			if(state.equals("1")){
				state = "04";//盘亏了
			}else if(state.equals("2")){//盘到了，但是 还要判断是正常还是盘盈
				if(sys_posi.equals(scan_posi)){//不相等也是正常的,不能算盘盈
					//do nothing
					state = "02";//正常
				}else{
					state = "02";
				}
			}
//			else if(state.equals("2")){
//				state = "02";//盘盈了
//			}
			//需要注意的是，所在仓位应该是盘点到的位置还是系统的位置呢，这里用的是扫面到的仓位
			pawnids_bf.append("#"+cursor2.getString(0)+"_"+state);
		}
		/*************************************************************/
		//盘盈操作,首先需要判断是否是全酷盘吧
		if(isAllCheck){//"1"是全库盘的标志
			String sql_more="select tag_id,scan_position_id from spot_check_more where planid='"+id+"'";
			Cursor cursor3=dbhelper.getReadableDatabase().rawQuery(sql_more, null);
			while(cursor3.moveToNext())
			{
				String tag_id_more = cursor3.getString(0);
				String posi_more = cursor3.getString(1);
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

	/***
	 * get inventory state from table:plan_info
	 * state 0:default
	 * state 1:inventorying
	 * state 2:finished
	 * @param id
	 * @return
	 */
	public String getLossInventoryState(String id){
		String mysql = "select plan_state from loss_plan_info where planid='"+id+"'";
		Cursor cursor=dbhelper.getWritableDatabase().rawQuery(mysql, null);
		String state="";
		while(cursor.moveToNext())
		{
			state = cursor.getString(0);
		}
		dbhelper.getWritableDatabase().close();
		return state;
	}

	public String getSpotInventoryState(String id){
		String mysql = "select plan_state from spot_plan_info where planid='"+id+"'";
		Cursor cursor=dbhelper.getWritableDatabase().rawQuery(mysql, null);
		String state="";
		while(cursor.moveToNext())
		{
			state = cursor.getString(0);
		}
		dbhelper.getWritableDatabase().close();
		return state;
	}

	public String getSpotInventoryCheckType(String id){
		String mysql = "select checkType from spot_plan_info where planid='"+id+"'";
		Cursor cursor=dbhelper.getWritableDatabase().rawQuery(mysql, null);
		String checkType="";
		while(cursor.moveToNext())
		{
			checkType = cursor.getString(0);
		}
		dbhelper.getWritableDatabase().close();
		return checkType;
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
//		dbhelper.getWritableDatabase().close();
		
		return plan;
	}

	public String getLossPlanStateUseTrans(SQLiteDatabase db,String planid){
		String plan="";
		String mysql = "select plan_state from loss_plan_info where planid='"+planid+"'";
		Cursor cursor=db.rawQuery(mysql, null);
		while(cursor.moveToNext())
		{
			plan = cursor.getString(0);
		}
		cursor.close();
//		dbhelper.getWritableDatabase().close();

		return plan;
	}

	public String getSpotPlanStateUseTrans(SQLiteDatabase db,String planid){
		String plan="";
		String mysql = "select plan_state from spot_plan_info where planid='"+planid+"'";
		Cursor cursor=db.rawQuery(mysql, null);
		while(cursor.moveToNext())
		{
			plan = cursor.getString(0);
		}
		cursor.close();
//		dbhelper.getWritableDatabase().close();

		return plan;
	}
	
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

	public boolean isLossMoreExist(SQLiteDatabase db,String planid,String tag){
		boolean b=false;
		String sql="select * from loss_check_more where planid='"+planid+"' and tag_id='"+tag+"'";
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

	public boolean isSpotMoreExist(SQLiteDatabase db,String planid,String tag){
		boolean b=false;
		String sql="select * from spot_check_more where planid='"+planid+"' and tag_id='"+tag+"'";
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
//					cv.put("scan_position_id", position_id);
					String[] whereArgs=new String[]{tag_id,"2",plan_id};
					//更新标签状态
					result = db.update("check_plan", cv, "tag_id=? and state<>? and planid = ?",whereArgs);
					//如果结果为0，插入盘盈列表
					if(result==0){
						//如果存在相同的标签，就不插入
						if(!(isMoreExist(db,plan_id,tag_id))){
							if(tags[i].length()==16){//必须是押品标签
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

	public int updateLossCheckPlanTagsState(String plan_id,String[] tags,String position_id, String state){
		SQLiteDatabase  db=null;
		int result=0;
		int totalResult=0;
		try{
			db= dbhelper.getWritableDatabase();
			db.beginTransaction();
			if(!getLossPlanStateUseTrans(db,plan_id).equals("2")){
				for(int i=0;i<tags.length;i++)
				{
					String tag_id = tags[i];
					ContentValues cv=new ContentValues();
					cv.put("state", state);
//					cv.put("scan_position_id", position_id);
					String[] whereArgs=new String[]{tag_id,"2",plan_id};
					//更新标签状态
					result = db.update("loss_check_plan", cv, "tag_id=? and state<>? and planid = ?",whereArgs);
					//如果结果为0，插入盘盈列表
					if(result==0){
						//如果存在相同的标签，就不插入
						if(!(isLossMoreExist(db,plan_id,tag_id))){
							if(tags[i].length()==16){//必须是押品标签
								db.execSQL("insert into loss_check_more(planid,tag_id,sys_position_id,scan_position_id,state) " +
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

	public int updateSpotCheckPlanTagsState(String plan_id,String[] tags,String position_id, String state){
		SQLiteDatabase  db=null;
		int result=0;
		int totalResult=0;
		try{
			db= dbhelper.getWritableDatabase();
			db.beginTransaction();
			if(!getSpotPlanStateUseTrans(db,plan_id).equals("2")){
				for(int i=0;i<tags.length;i++)
				{
					String tag_id = tags[i];
					ContentValues cv=new ContentValues();
					cv.put("state", state);
//					cv.put("scan_position_id", position_id);
					String[] whereArgs=new String[]{tag_id,"2",plan_id};
					//更新标签状态
					result = db.update("spot_check_plan", cv, "tag_id=? and state<>? and planid = ?",whereArgs);
					//如果结果为0，插入盘盈列表
					if(result==0){
						//如果存在相同的标签，就不插入
						if(!(isSpotMoreExist(db,plan_id,tag_id))){
							if(tags[i].length()==16){//必须是押品标签
								db.execSQL("insert into spot_check_more(planid,tag_id,sys_position_id,scan_position_id,state) " +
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

	public int updateSpotCheckPhotoPlanTagsState(String plan_id,String businessId,String[] tags,String position_id, String state){
		SQLiteDatabase  db=null;
		int result=0;
		int totalResult=0;
		try{
			db= dbhelper.getWritableDatabase();
			db.beginTransaction();
			if(!getSpotPlanStateUseTrans(db,plan_id).equals("2")){
				for(int i=0;i<tags.length;i++)
				{
					String tag_id = tags[i];
					ContentValues cv=new ContentValues();
					cv.put("state", state);
//					cv.put("scan_position_id", position_id);
					String[] whereArgs=new String[]{tag_id,businessId,"2",plan_id};
					//更新标签状态
					result = db.update("spot_check_plan", cv, "tag_id=? and businessId=? and state<>? and planid = ?",whereArgs);
					//如果结果为0，插入盘盈列表
					if(result==0){
						//如果存在相同的标签，就不插入
						if(!(isSpotMoreExist(db,plan_id,tag_id))){
							if(tags[i].length()==16){//必须是押品标签
								db.execSQL("insert into spot_check_more(planid,tag_id,sys_position_id,scan_position_id,state) " +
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
	public int updateLossInventoryTaskState(String id,String now_state,String new_state)
	{
		ContentValues cv=new ContentValues();
		cv.put("plan_state", new_state);
		String[] whereArgs=new String[]{id,now_state};
		int result=dbhelper.getReadableDatabase().update("loss_plan_info", cv, "planid= ? and plan_state<> ?",whereArgs);
		return result;
	}


	public int updateSpotInventoryTaskState(String id,String now_state,String new_state)
	{
		ContentValues cv=new ContentValues();
		cv.put("plan_state", new_state);
		String[] whereArgs=new String[]{id,now_state};
		int result=dbhelper.getReadableDatabase().update("spot_plan_info", cv, "planid= ? and plan_state<> ?",whereArgs);
		return result;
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

	/***************************************\
	 * 新盘点相关2015-10-23
	 \***************************************/

	public ArrayList<InventoryPosition> getPositionsByLossTaskId(String task_id){
		ArrayList<InventoryPosition> list=new ArrayList<InventoryPosition>();
		String sql="select sys_position_id,sum(state='0') from loss_check_plan where planid='"+task_id+"' group by sys_position_id order by sys_position_id asc";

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

	public ArrayList<InventoryPosition> getPositionsBySpotTaskId(String task_id){
		ArrayList<InventoryPosition> list=new ArrayList<InventoryPosition>();
		String sql="select sys_position_id,sum(state='0') from spot_check_plan where planid='"+task_id+"' group by sys_position_id order by sys_position_id asc";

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

	/********************************************************************************************\
	 * 获取对应任务号的所有标签
	 \********************************************************************************************/
	public ArrayList<CheckPlanBean> getMatchTaskNoTagsForLossCheckPlan(String selectCondition){
		String mysql = "select * from loss_check_plan where "+selectCondition;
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

	/********************************************************************************************\
	 * 获取对应任务号的所有标签
	 \********************************************************************************************/
	public ArrayList<CheckPlanBean> getMatchTaskNoTagsForSpotCheckPlan(String selectCondition){
		String mysql = "select * from spot_check_plan where "+selectCondition;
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

	public int getLossNumber(String select_condition){
		int number = 0;
		String sql="select count(*) from loss_check_plan where "+select_condition;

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

	public int getSpotNumber(String select_condition){
		int number = 0;
		String sql="select count(*) from spot_check_plan where "+select_condition;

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
}
