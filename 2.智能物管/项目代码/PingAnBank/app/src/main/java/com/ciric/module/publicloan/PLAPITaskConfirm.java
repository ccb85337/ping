/**
 * 
 */
package com.ciric.module.publicloan;
import java.util.ArrayList;
/**
 * <p>@author tangjn</p>
 * <p>@date 2017-6-28</p>
 */
public class PLAPITaskConfirm
{
	private String userId;
	private String userName;
	private String opType;
	private ArrayList<PLApplyBean> applys;
	
	
	public PLAPITaskConfirm(String userId, String userName, String opType,
			ArrayList<PLApplyBean> applys)
	{
		super();
		this.userId = userId;
		this.userName = userName;
		this.opType = opType;
		this.applys = applys;
	}


	public String getUserId()
	{
		return userId;
	}


	public void setUserId(String userId)
	{
		this.userId = userId;
	}


	public String getUserName()
	{
		return userName;
	}


	public void setUserName(String userName)
	{
		this.userName = userName;
	}


	public String getOpType()
	{
		return opType;
	}


	public void setOpType(String opType)
	{
		this.opType = opType;
	}


	public ArrayList<PLApplyBean> getApplys()
	{
		return applys;
	}


	public void setApplys(ArrayList<PLApplyBean> applys)
	{
		this.applys = applys;
	}


	public PLAPITaskConfirm()
	{
		super();
	}
}
