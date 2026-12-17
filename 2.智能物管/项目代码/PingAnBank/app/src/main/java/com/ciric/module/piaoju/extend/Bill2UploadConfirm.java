/**
 * 
 */
package com.ciric.module.piaoju.extend;

import java.io.Serializable;
import java.util.ArrayList;

/**
 * <p>@author tangjn</p>
 * <p>@date 2016-6-26</p>
 */
public class Bill2UploadConfirm implements Serializable
{
	private static final long serialVersionUID = 1L;
	private String optype;
	private String userId;
	private String username;
	private ArrayList<Bill2Apply> applys;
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
	public ArrayList<Bill2Apply> getApplys()
	{
		return applys;
	}
	public void setApplys(ArrayList<Bill2Apply> applys)
	{
		this.applys = applys;
	}
	public Bill2UploadConfirm(String optype, String userId, String username,
			ArrayList<Bill2Apply> applys)
	{
		super();
		this.optype = optype;
		this.userId = userId;
		this.username = username;
		this.applys = applys;
	}
	public Bill2UploadConfirm()
	{
		super();
	}
	
	
}
