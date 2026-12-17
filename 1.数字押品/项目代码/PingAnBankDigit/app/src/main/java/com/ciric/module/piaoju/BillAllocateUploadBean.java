/**
 * 
 */
package com.ciric.module.piaoju;

import java.io.Serializable;
import java.util.ArrayList;

/**
 * <p>@author tangjn</p>
 * <p>@date 2016-7-19</p>
 */
public class BillAllocateUploadBean implements Serializable
{
	/**
	 * 
	 */
	private static final long serialVersionUID = 1L;
	private String userId;
	private String username;

	private String orgId;
	private ArrayList<BillAllocatePosition> positions;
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
	public String getOrgId() {
		return orgId;
	}

	public void setOrgId(String orgId) {
		this.orgId = orgId;
	}
	public ArrayList<BillAllocatePosition> getPositions()
	{
		return positions;
	}
	public void setPositions(ArrayList<BillAllocatePosition> positions)
	{
		this.positions = positions;
	}
}
