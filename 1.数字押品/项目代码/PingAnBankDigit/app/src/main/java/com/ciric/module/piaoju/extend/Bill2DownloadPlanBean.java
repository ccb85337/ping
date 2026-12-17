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
public class Bill2DownloadPlanBean implements Serializable
{

	/**
	 * 
	 */
	private static final long serialVersionUID = 1L;
	private String planid;//
	private String scope;//
	private String number;//
	private String date;//
	private String username;
	private String planname;//
	private String is_all;
	private ArrayList<Bill2DownloadRfidCodes> pawnids;
	public String getPlanid()
	{
		return planid;
	}
	public void setPlanid(String planid)
	{
		this.planid = planid;
	}
	public String getScope()
	{
		return scope;
	}
	public void setScope(String scope)
	{
		this.scope = scope;
	}
	public String getNumber()
	{
		return number;
	}
	public void setNumber(String number)
	{
		this.number = number;
	}
	public String getDate()
	{
		return date;
	}
	public void setDate(String date)
	{
		this.date = date;
	}
	public String getUsername()
	{
		return username;
	}
	public void setUsername(String username)
	{
		this.username = username;
	}
	public String getPlanname()
	{
		return planname;
	}
	public void setPlanname(String planname)
	{
		this.planname = planname;
	}
	public String getIs_all()
	{
		return is_all;
	}
	public void setIs_all(String is_all)
	{
		this.is_all = is_all;
	}
	public ArrayList<Bill2DownloadRfidCodes> getPawnids()
	{
		return pawnids;
	}
	public void setPawnids(ArrayList<Bill2DownloadRfidCodes> pawnids)
	{
		this.pawnids = pawnids;
	}
}
