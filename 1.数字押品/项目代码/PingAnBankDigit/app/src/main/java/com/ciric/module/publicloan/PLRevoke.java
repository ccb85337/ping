/**
 * 
 */
package com.ciric.module.publicloan;

import java.util.ArrayList;

/**
 * <p>@author tangjn</p>
 * <p>@date 2017-4-14</p>
 */
public class PLRevoke
{
	private String userId;
	private String username;
	private ArrayList<PLRevokeApplyId> applyids;
	public PLRevoke(String userId, String username,
			ArrayList<PLRevokeApplyId> applyids)
	{
		super();
		this.userId = userId;
		this.username = username;
		this.applyids = applyids;
	}
	public PLRevoke()
	{
		super();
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
	public ArrayList<PLRevokeApplyId> getApplyids()
	{
		return applyids;
	}
	public void setApplyids(ArrayList<PLRevokeApplyId> applyids)
	{
		this.applyids = applyids;
	}
	
	
}
