package com.ciric.bean;

import java.io.Serializable;
import java.util.ArrayList;

public class AccountPositionConfirm implements Serializable{
	/**
	 * 
	 */
	private static final long serialVersionUID = 1L;
	private String optype;
	private String task_id;
	private String userid;
	private String username;
	private String orgid;
	private ArrayList<AccountPosition> positions;
	public String getOptype() {
		return optype;
	}
	public void setOptype(String optype) {
		this.optype = optype;
	}
	public String getTask_id() {
		return task_id;
	}
	public void setTask_id(String task_id) {
		this.task_id = task_id;
	}

	public String getUserid() {
		return userid;
	}

	public void setUserid(String userid) {
		this.userid = userid;
	}

	public String getUsername() {
		return username;
	}
	public void setUsername(String username) {
		this.username = username;
	}
	public ArrayList<AccountPosition> getPositions() {
		return positions;
	}
	public void setPositions(ArrayList<AccountPosition> positions) {
		this.positions = positions;
	}
	public String getOrgid() {
		return orgid;
	}
	public void setOrgid(String orgid) {
		this.orgid = orgid;
	}
	public AccountPositionConfirm(String optype, String task_id, String userid,
			String username, String orgid, ArrayList<AccountPosition> positions) {
		super();
		this.optype = optype;
		this.task_id = task_id;
		this.userid = userid;
		this.username = username;
		this.orgid = orgid;
		this.positions = positions;
	}
	public AccountPositionConfirm() {
		super();
	}
	
	
	
}
