/**
 * 
 */
package com.ciric.bean.bill;

import java.io.Serializable;
import java.util.ArrayList;

/**
 * <p>@author tangjn</p>
 * <p>@date 2016-6-26</p>
 */
public class BillUploadConfirm implements Serializable
{
	private static final long serialVersionUID = 1L;
	private String optype;
	private String userId;
	private String username;
	private ArrayList<BillApply> applys;
	public String getOptype()
	{
		return optype;
	}
	public void setOptype(String optype)
	{
		this.optype = optype;
	}
	public String getUserId() {
		return userId;
	}

	public void setUserId(String userId) {
		this.userId = userId;
	}
	public String getUsername()
	{
		return username;
	}
	public void setUsername(String username)
	{
		this.username = username;
	}
	public ArrayList<BillApply> getApplys()
	{
		return applys;
	}
	public void setApplys(ArrayList<BillApply> applys)
	{
		this.applys = applys;
	}
	public BillUploadConfirm(String optype, String userId, String username,
			ArrayList<BillApply> applys)
	{
		super();
		this.optype = optype;
		this.userId = userId;
		this.username = username;
		this.applys = applys;
	}
	public BillUploadConfirm()
	{
		super();
	}
	
	
}
