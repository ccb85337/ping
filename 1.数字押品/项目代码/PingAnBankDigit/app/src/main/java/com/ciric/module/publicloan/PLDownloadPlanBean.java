/**
 * 
 */
package com.ciric.module.publicloan;

import java.io.Serializable;
import java.util.ArrayList;

/**
 * <p>@author tangjn</p>
 * <p>@date 2016-7-12</p>
 */
public class PLDownloadPlanBean implements Serializable
{

	/**
	 * 
	 */
	private static final long serialVersionUID = 1L;
	private String planid;//
	private String planname;//
	private String type;//
	private String number;//
	private String date;//
	private String checkType;
	
	private ArrayList<PLDownloadRfidCodes> pawnids;

	public String getPlanid()
	{
		return planid;
	}

	public void setPlanid(String planid)
	{
		this.planid = planid;
	}

	public String getPlanname()
	{
		return planname;
	}

	public void setPlanname(String planname)
	{
		this.planname = planname;
	}

	public String getType()
	{
		return type;
	}

	public void setType(String type)
	{
		this.type = type;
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

	public String getCheckType() {
		return checkType;
	}

	public void setCheckType(String checkType) {
		this.checkType = checkType;
	}

	public ArrayList<PLDownloadRfidCodes> getPawnids()
	{
		return pawnids;
	}

	public void setPawnids(ArrayList<PLDownloadRfidCodes> pawnids)
	{
		this.pawnids = pawnids;
	}

	public PLDownloadPlanBean(String planid, String planname, String type,
			String number, String date, ArrayList<PLDownloadRfidCodes> pawnids)
	{
		super();
		this.planid = planid;
		this.planname = planname;
		this.type = type;
		this.number = number;
		this.date = date;
		this.pawnids = pawnids;
	}

	public PLDownloadPlanBean()
	{
		super();
	}
	
}
