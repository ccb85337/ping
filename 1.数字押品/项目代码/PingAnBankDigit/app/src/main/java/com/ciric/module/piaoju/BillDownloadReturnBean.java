/**
 * 
 */
package com.ciric.module.piaoju;

import java.io.Serializable;
import java.util.ArrayList;

/**
 * <p>@author tangjn</p>
 * <p>@date 2016-7-12</p>
 */
public class BillDownloadReturnBean implements Serializable
{

	/**
	 * 
	 */
	private static final long serialVersionUID = 1L;
	
	private String code;
	private String msg;
	private String trantime;
	private ArrayList<BillDownloadPlanBean> plans;
	public String getCode()
	{
		return code;
	}
	public void setCode(String code)
	{
		this.code = code;
	}
	public String getMsg()
	{
		return msg;
	}
	public void setMsg(String msg)
	{
		this.msg = msg;
	}
	public ArrayList<BillDownloadPlanBean> getPlans()
	{
		return plans;
	}
	public void setPlans(ArrayList<BillDownloadPlanBean> plans)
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
