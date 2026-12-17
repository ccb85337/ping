package com.ciric.bean;

import java.io.Serializable;
import java.util.ArrayList;

public class AccountApply implements Serializable{
	/**
	 * 
	 */
	private static final long serialVersionUID = 1L;
	private String applyid;
	private ArrayList<String> pawnids;
	public String getApplyid() {
		return applyid;
	}
	public void setApplyid(String applyid) {
		this.applyid = applyid;
	}
	public ArrayList<String> getPawnids() {
		return pawnids;
	}
	public void setPawnids(ArrayList<String> pawnids) {
		this.pawnids = pawnids;
	}
	public AccountApply(String applyid, ArrayList<String> pawnids) {
		super();
		this.applyid = applyid;
		this.pawnids = pawnids;
	}
	public AccountApply() {
		super();
	}
	
}
