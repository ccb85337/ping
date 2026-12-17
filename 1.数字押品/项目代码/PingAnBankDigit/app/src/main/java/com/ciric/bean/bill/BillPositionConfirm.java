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
public class BillPositionConfirm implements Serializable
{
	private static final long serialVersionUID = 1L;
	private String optype;
	private String task_id;
	private String userId;
	private String username;

	private String orgId;
	private ArrayList<BillPosition> positions;
	public String getOptype()
	{
		return optype;
	}
	public void setOptype(String optype)
	{
		this.optype = optype;
	}
	public String getTask_id()
	{
		return task_id;
	}
	public void setTask_id(String task_id)
	{
		this.task_id = task_id;
	}
	public String getUserId() {
		return userId;
	}
	public String getOrgId() {
		return orgId;
	}

	public void setOrgId(String orgId) {
		this.orgId = orgId;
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

	public ArrayList<BillPosition> getPositions()
	{
		return positions;
	}
	public void setPositions(ArrayList<BillPosition> positions)
	{
		this.positions = positions;
	}
	public BillPositionConfirm(String optype, String task_id, String userId,
			String username, String orgId, ArrayList<BillPosition> positions)
	{
		super();
		this.optype = optype;
		this.task_id = task_id;
		this.userId = userId;
		this.username = username;
		this.orgId = orgId;
		this.positions = positions;
	}
	public BillPositionConfirm()
	{
		super();
	}
	
	
	
	
}
