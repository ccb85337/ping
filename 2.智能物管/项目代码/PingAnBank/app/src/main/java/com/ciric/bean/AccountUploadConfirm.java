package com.ciric.bean;

import java.io.Serializable;
import java.util.ArrayList;

public class AccountUploadConfirm implements Serializable{
	/**
	 * 
	 */
	private static final long serialVersionUID = 1L;
	private String optype;
	private String userid;
	private String username;
	private ArrayList<AccountApply> applys;
	public String getOptype() {
		return optype;
	}
	public void setOptype(String optype) {
		this.optype = optype;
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
	public ArrayList<AccountApply> getApplys() {
		return applys;
	}
	public void setApplys(ArrayList<AccountApply> applys) {
		this.applys = applys;
	}
	public AccountUploadConfirm(String optype, String user_id,
			String user_name, ArrayList<AccountApply> applys) {
		super();
		this.optype = optype;
		this.userid = user_id;
		this.username = user_name;
		this.applys = applys;
	}
	public AccountUploadConfirm() {
		super();
	}	
}	
