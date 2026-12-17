/**
 * 
 */
package com.ciric.module.piaoju.extend;

import java.util.ArrayList;

/**
 * <p>@author tangjn</p>
 * <p>@date 2017-4-14</p>
 */
public class Bill2Revoke
{
	private String userId;
	private String username;
	private ArrayList<Bill2RevokeApplyId> applyids;
	public Bill2Revoke(String userId, String username,
			ArrayList<Bill2RevokeApplyId> applyids)
	{
		super();
		this.userId = userId;
		this.username = username;
		this.applyids = applyids;
	}
	public Bill2Revoke()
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
	public ArrayList<Bill2RevokeApplyId> getApplyids()
	{
		return applyids;
	}
	public void setApplyids(ArrayList<Bill2RevokeApplyId> applyids)
	{
		this.applyids = applyids;
	}
	
	
}
