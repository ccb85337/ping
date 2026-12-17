package com.ciric.bean;

public class ShelveDownLoadRequest {
	private String optype;
	private String orgid;
	private String userId;
	private String username;
	public String getOptype() {
		return optype;
	}
	public void setOptype(String optype) {
		this.optype = optype;
	}
	
	public String getOrgid() {
		return orgid;
	}
	public void setOrgid(String orgid) {
		this.orgid = orgid;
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
	public String  toString()
	{
		return "optype:"+optype+" orgid:"+orgid+" userId:"+userId+"" +
				" username:"+username;
	}
}
