/**
 * 
 */
package com.ciric.module.piaoju;

import java.util.ArrayList;
import java.util.Date;

import org.json.JSONArray;
import org.json.JSONObject;
import android.util.Log;

/**
 * <p>
 * 
 * @author tangjn
 *         </p>
 *         <p>
 * @date 2016-7-12
 *       </p>
 */
public class JsonFactory
{
	public ArrayList<BillDownloadReturnBean> json2Bean_ID(
			ArrayList<String> jsons)
	{
		// to bean
		ArrayList<BillDownloadReturnBean> dList = new ArrayList<BillDownloadReturnBean>();
		Log.e("json size:",String.valueOf(jsons.size()));
		for (int m = 0; m < jsons.size(); m++)
		{
			String json = jsons.get(m);
			try
			{
				String retvalue = "";
				String msg = "";
				JSONArray plans = null;
				JSONObject obj = new JSONObject(json);
				if (!obj.isNull("code"))
				{
					retvalue = obj.getString("code");
				}
				if (!obj.isNull("msg"))
				{
					msg = obj.getString("msg");
				}
				if (!obj.isNull("plans"))
				{
					plans = obj.getJSONArray("plans");
				}
				// to bean
				ArrayList<BillDownloadPlanBean> planList = new ArrayList<BillDownloadPlanBean>();
				if (plans.length() > 0)
				{
					Log.e("plans size:",String.valueOf(plans.length()));
					for (int i = 0; i < plans.length(); i++)
					{
						String planid = "";
						String planname = "";
						String scope = "";
						String type = "";
						String number = "";
						String createtime = "";
						String pawns = null;
						JSONObject objApply = plans.getJSONObject(i);
						if (!objApply.isNull("planid"))
						{
							planid = objApply.getString("planid");
						}
						if (!objApply.isNull("task_name"))
						{
							planname = objApply.getString("task_name");
						}
						if (!objApply.isNull("scope"))
						{
							scope = objApply.getString("scope");
						}
						if (!objApply.isNull("is_all"))
						{
							type = objApply.getString("is_all");
						}
						if (!objApply.isNull("number"))
						{
							number = objApply.getString("number");
						}
						if (!objApply.isNull("date"))
						{
							createtime = objApply.getString("date");
						}
						if (!objApply.isNull("rfidcodes"))
						{
							pawns = objApply.getString("rfidcodes");
						}

						String[] codePositions = pawns.split("#");
						Log.e(planid+" tag position numbers:",String.valueOf(codePositions.length));
						String code = "";
						String position = "";
						ArrayList<BillDownloadRfidCodes> rfidPositions = new ArrayList<BillDownloadRfidCodes>();
						for (int j = 0; j < codePositions.length; j++)
						{
							String[] temp = codePositions[j].split("_");
							if (temp.length == 2)
							{
								code = temp[0];
								position = temp[1];
								BillDownloadRfidCodes prc = new BillDownloadRfidCodes();
								prc.setPosition(position);
								prc.setRfidcode(code);
								rfidPositions.add(prc);
							}
						}
						
						BillDownloadPlanBean plan = new BillDownloadPlanBean();
						plan.setPlanid(planid);
						plan.setPlanname(planname);
						plan.setScope(scope);
						plan.setIs_all(type);
						plan.setDate(createtime);
						plan.setNumber(number);
						plan.setRfidPosition(rfidPositions);
						planList.add(plan);
					}
				} else
				{
					Log.e("error", "plan is empty");
				}
				Log.e("planlist size",String.valueOf(planList.size()));
				// to bean
				BillDownloadReturnBean id = new BillDownloadReturnBean();
				id.setMsg(msg);
				id.setPlans(planList);
				id.setCode(retvalue);
				id.setTrantime(String.valueOf(new Date()));
				dList.add(id);
			} catch (Exception e)
			{
				e.printStackTrace();
			} finally
			{
			}
		}
		return dList;
	}

}
