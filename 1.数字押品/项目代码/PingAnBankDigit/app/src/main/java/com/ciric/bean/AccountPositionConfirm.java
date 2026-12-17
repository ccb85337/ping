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
	private String userId;
	private String token;
	private String username;
	private String orgId;
	private String moduleType;
	private String businessType;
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

	public String getUserId() {
		return userId;
	}

	public void setUserId(String userId) {
		this.userId = userId;
	}
	public String getUsername() {
		return username;
	}
	public void setUsername(String username) {
		this.username = username;
	}

	public String getToken() {
		return token;
	}

	public void setToken(String token) {
		this.token = token;
	}
	public ArrayList<AccountPosition> getPositions() {
		return positions;
	}
	public void setPositions(ArrayList<AccountPosition> positions) {
		this.positions = positions;
	}
	public String getOrgId() {
		return orgId;
	}

	public void setOrgId(String orgId) {
		this.orgId = orgId;
	}
	public String getModuleType() {
		return moduleType;
	}

	public void setModuleType(String moduleType) {
		this.moduleType = moduleType;
	}

	public String getBusinessType() {
		return businessType;
	}

	public void setBusinessType(String businessType) {
		this.businessType = businessType;
	}
	public AccountPositionConfirm(String optype, String task_id, String userId,
			String username, String orgId, ArrayList<AccountPosition> positions,String moduleType,String businessType) {
		super();
		this.optype = optype;
		this.task_id = task_id;
		this.userId = userId;
		this.username = username;
		this.orgId = orgId;
		this.positions = positions;
		this.moduleType = moduleType;
		this.businessType = businessType;
	}
	public AccountPositionConfirm() {
		super();
	}
	
	
	
}
