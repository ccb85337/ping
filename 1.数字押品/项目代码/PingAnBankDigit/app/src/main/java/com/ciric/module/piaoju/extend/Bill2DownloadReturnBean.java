/**
 * 
 */
package com.ciric.module.piaoju.extend;

import java.io.Serializable;
import java.util.ArrayList;

/**
 * <p>@author tangjn</p>
 * <p>@date 2016-7-12</p>
 */
public class Bill2DownloadReturnBean implements Serializable
{

	/**
	 * 
	 */
	private static final long serialVersionUID = 1L;
	
	private String retvalue;
	private String msg;
	private String trantime;
	private ArrayList<Bill2DownloadPlanBean> plans;

	public String getRetvalue()
	{
		return retvalue;
	}
	public void setRetvalue(String retvalue)
	{
		this.retvalue = retvalue;
	}
	public String getMsg()
	{
		return msg;
	}
	public void setMsg(String msg)
	{
		this.msg = msg;
	}
	public ArrayList<Bill2DownloadPlanBean> getPlans()
	{
		return plans;
	}
	public void setPlans(ArrayList<Bill2DownloadPlanBean> plans)
	{
		this.plans = plans;
	}
	public String getTrantime()
	{
		return trantime;
	}
	public void setTrantime(String trantime)
	{
		this.trantime = trantime;
	}
	
	
	
	
	

}
