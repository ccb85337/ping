/**
 * 
 */
package com.ciric.module.publicloan;
import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.util.Log;

import java.util.ArrayList;
import java.util.List;

import com.ciric.bean.Account;
import com.ciric.bean.CheckPlanTaskBean;
import com.ciric.db.DBOpenHelper;
import com.ciric.util.StaticUtil;
/**
 * <p>@author tangjn</p>
 * <p>@date 2017-3-13</p>
 */


public class PLDBFactory
{
	private DBOpenHelper dbhelper;

	public PLDBFactory(Context context)
	{
		dbhelper = new DBOpenHelper(context, "ipms.db", null, 4);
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
		Cursor cursor = dbhelper.getReadableDatabase().rawQuery(sql, null);
		return cursor;
	}

	// 在任务主表中获取任务列表
	public ArrayList<CheckPlanTaskBean> getCheckPlanTaskList(String pawntype)
	{
		String mysql = "select planid,planname,plan_state,type,number,date,description from plan_info ";
		if (pawntype.equals("个贷"))
		{
			// pawntype.equals("个贷")
			mysql += "where description like '%" + pawntype
					+ "%' or description like '%小微%'";
		} else
		{
			// pawntype.equals("个贷")
			mysql += "where description like '%" + pawntype + "%'";
		}
		mysql += " order by date desc";
		ArrayList<CheckPlanTaskBean> checkplantask_list = new ArrayList<CheckPlanTaskBean>();
		CheckPlanTaskBean CheckPlanTaskClass;
		Cursor cursor = dbhelper.getWritableDatabase().rawQuery(mysql, null);
		String planid;
		String planname;
		String plan_state;
		String type;
		String number;
		String date;
		String description;
		// int unhandler;
		while (cursor.moveToNext())
		{
			planid = cursor.getString(0);
			planname = cursor.getString(1);
			plan_state = cursor.getString(2);
			type = cursor.getString(3);
			number = cursor.getString(4);
			date = cursor.getString(5);
			description = cursor.getString(6);
			// unhandler = getCheckPlanUnhandlerNumber(planid);
			if (plan_state.equals("0"))
			{
				plan_state = "unfinish";// 未完成
			} else if (plan_state.equals("1"))
			{
				plan_state = "working";
			} else if (plan_state.equals("2"))
			{
				plan_state = "finish";// 完成
			}
			CheckPlanTaskClass = new CheckPlanTaskBean(planid, planname, date,
					description, number, plan_state, type, false);
			checkplantask_list.add(CheckPlanTaskClass);
		}
		cursor.close();
		dbhelper.getWritableDatabase().close();
		return checkplantask_list;
	}

	public boolean isCheckPlanExist(String planid)
	{
		boolean b = false;
		String existPlan = "select * from plan_info where planid='" + planid
				+ "'";
		Cursor cursor = dbhelper.getReadableDatabase()
				.rawQuery(existPlan, null);
		while (cursor.moveToNext())
		{
			b = true;
		}
		return b;
	}

	public boolean savePlanInfo(String planid, String planname,
			String plan_state, String type, String number, String date,
			String description)
	{
		boolean b = false;
		ContentValues cv = new ContentValues();
		cv.put("planid", planid);
		cv.put("planname", planname);
		cv.put("plan_state", plan_state);
		cv.put("type", type);
		cv.put("number", number);
		cv.put("date", date);
		cv.put("description", description);
		try
		{
			dbhelper.getReadableDatabase().insert("plan_info", "id", cv);
			b = true;

		} catch (Exception ex)
		{
			b = false;
			ex.printStackTrace();
		}
		return b;
	}

	public boolean saveCheckAll(List<ContentValues> cvs)
	{
		boolean b = true;
		SQLiteDatabase db = null;
		try
		{
			db = dbhelper.getReadableDatabase();
			db.beginTransaction();
			for (int i = 0; i < cvs.size(); i++)
			{
				ContentValues cv = cvs.get(i);
				db.insert("check_plan", "id", cv);
			}
			db.setTransactionSuccessful();
		} catch (Exception ex)
		{
			ex.printStackTrace();
			b = false;
		} finally
		{
			db.endTransaction();
		}
		return b;
	}

	/**
	 * new 2016-06-17
	 */
	public void saveCheckPlans(ArrayList<PLDownloadReturnBean> dList)
	{
		List<ContentValues> cvs = new ArrayList<ContentValues>();
		Log.e("d list size:", String.valueOf(dList.size()));
		for (int i = 0; i < dList.size(); i++)
		{
			// get download data obj
			PLDownloadReturnBean id = dList.get(i);
			// get plan list
			ArrayList<PLDownloadPlanBean> ips = id.getPlans();
			Log.e("plans list size:", String.valueOf(ips.size()));
			for (int j = 0; j < ips.size(); j++)
			{
				// get a plan
				PLDownloadPlanBean ip = ips.get(j);
				if (!isCheckPlanExist(ip.getPlanid()))
				{
					// plan does not exist,save plan info to table plan_info
					// scope define in static 
					savePlanInfo(ip.getPlanid(), ip.getPlanname(), "0",
							ip.getType(),
							ip.getNumber(), ip.getDate(), StaticUtil.ACCOUNTTYPE_PL);
					for (int kk = 0; kk < ip.getPawnids().size(); kk++)
					{
						PLDownloadRfidCodes prc = ip.getPawnids().get(kk);
						// save plan detail to plan
						ContentValues cv = new ContentValues();
						cv.put("planid", ip.getPlanid());
						cv.put("scope", "");
						cv.put("type", ip.getType());
						cv.put("number", ip.getNumber());
						cv.put("plan_creater", "");
						cv.put("create_date", ip.getDate());
						cv.put("tag_id", prc.getRfidCode());//rfid编号
						cv.put("sys_position_id",prc.getStoreCode());//票据号码
						cv.put("scan_position_id","");//票面金额
						cv.put("state", "0");
						cv.put("finish_date", "");//票据类型
						cvs.add(cv);
					}
				}
			}
		}
		saveCheckAll(cvs);
	}
}
