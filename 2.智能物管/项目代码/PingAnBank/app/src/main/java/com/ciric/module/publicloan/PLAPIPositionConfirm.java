/**
 * 
 */
package com.ciric.module.publicloan;
import java.util.ArrayList;
/**
 * <p>@author tangjn</p>
 * <p>@date 2017-6-28</p>
 */
public class PLAPIPositionConfirm
{
	private String optype;
	private String orgid;
	private String userId;
	private String username;
	private ArrayList<PLPositionBean> positions;
	public PLAPIPositionConfirm()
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
	public ArrayList<PLPositionBean> getPositions()
	{
		return positions;
	}
	public void setPositions(ArrayList<PLPositionBean> positions)
	{
		this.positions = positions;
	}
	
	public String getOptype()
	{
		return optype;
	}
	public void setOptype(String optype)
	{
		this.optype = optype;
	}
	public String getOrgid()
	{
		return orgid;
	}
	public void setOrgid(String orgid)
	{
		this.orgid = orgid;
	}
	public PLAPIPositionConfirm(String optype, String orgid, String userId,
			String username, ArrayList<PLPositionBean> positions)
	{
		super();
		this.optype = optype;
		this.orgid = orgid;
		this.userId = userId;
		this.username = username;
		this.positions = positions;
	}
	
	
	
}
