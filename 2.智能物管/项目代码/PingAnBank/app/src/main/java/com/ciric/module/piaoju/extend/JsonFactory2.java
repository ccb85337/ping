/**
 * 
 */
package com.ciric.module.piaoju.extend;

import java.util.ArrayList;
import java.util.Date;

import org.json.JSONArray;
import org.json.JSONObject;

import com.ciric.module.piaoju.BillDownloadPlanBean;
import com.ciric.module.piaoju.BillDownloadReturnBean;
import com.ciric.module.piaoju.BillDownloadRfidCodes;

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
public class JsonFactory2
{
	public ArrayList<Bill2DownloadReturnBean> json2Bean_ID(
			ArrayList<String> jsons)
	{
		// to bean
		ArrayList<Bill2DownloadReturnBean> dList = new ArrayList<Bill2DownloadReturnBean>();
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
				if (!obj.isNull("retvalue"))
				{
					retvalue = obj.getString("retvalue");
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
				ArrayList<Bill2DownloadPlanBean> planList = new ArrayList<Bill2DownloadPlanBean>();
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
						JSONArray pawns = null;
						JSONObject objApply = plans.getJSONObject(i);
						if (!objApply.isNull("planid"))
						{
							planid = objApply.getString("planid");
						}
						if (!objApply.isNull("planname"))
						{
							planname = objApply.getString("planname");
						}
						if (!objApply.isNull("scope"))
						{
							scope = objApply.getString("scope");
						}
						if (!objApply.isNull("type"))
						{
							type = objApply.getString("type");
						}
						if (!objApply.isNull("number"))
						{
							number = objApply.getString("number");
						}
						if (!objApply.isNull("date"))
						{
							createtime = objApply.getString("date");
						}
						if (!objApply.isNull("pawnids"))
						{
							pawns = objApply.getJSONArray("pawnids");
						}

						ArrayList<Bill2DownloadRfidCodes> rfidPositions = new ArrayList<Bill2DownloadRfidCodes>();
						for(int j=0;j<pawns.length();j++)
						{
							String rfidcode ="";
							String ticketno ="";
							String tickettype =""; 
							String ticketamount = "";
							JSONObject objPawn = pawns.getJSONObject(j);
							if (!objPawn.isNull("rfidcode"))
							{
								rfidcode = objPawn.getString("rfidcode");
							}
							if (!objPawn.isNull("ticketno"))
							{
								ticketno = objPawn.getString("ticketno");
							}
							if (!objPawn.isNull("tickettype"))
							{
								tickettype = objPawn.getString("tickettype");
							}
							if (!objPawn.isNull("ticketamount"))
							{
								ticketamount = objPawn.getString("ticketamount");
							}
							
							Bill2DownloadRfidCodes prc = new Bill2DownloadRfidCodes();
							prc.setRfidcode(rfidcode);
							prc.setTicketamount(ticketamount);
							prc.setTickettype(tickettype);
							prc.setTicketno(ticketno);
							rfidPositions.add(prc);
						}
						
						Bill2DownloadPlanBean plan = new Bill2DownloadPlanBean();
						plan.setPlanid(planid);
						plan.setPlanname(planname);
						plan.setScope(scope);
						plan.setIs_all(type);
						plan.setDate(createtime);
						plan.setNumber(number);
						plan.setPawnids(rfidPositions);
						planList.add(plan);
					}
				} else
				{
					Log.e("error", "plan is empty");
				}
				Log.e("planlist size",String.valueOf(planList.size()));
				// to bean
				Bill2DownloadReturnBean id = new Bill2DownloadReturnBean();
				id.setMsg(msg);
				id.setPlans(planList);
				id.setRetvalue(retvalue);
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
