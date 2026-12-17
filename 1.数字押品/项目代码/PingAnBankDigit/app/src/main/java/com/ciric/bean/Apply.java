package com.ciric.bean;

import java.io.Serializable;

public class Apply implements Serializable{

	/**
	 * 
	 */
	private static final long serialVersionUID = 1L;
	private String applyId;
	private String downloadTime;
	private String applyState;
	public String getApplyId() {
		return applyId;
	}
	public void setApplyId(String applyId) {
		this.applyId = applyId;
	}
	public String getDownloadTime() {
		return downloadTime;
	}
	public void setDownloadTime(String downloadTime) {
		this.downloadTime = downloadTime;
	}
	public String getApplyState() {
		return applyState;
	}
	public void setApplyState(String applyState) {
		this.applyState = applyState;
	}
	public Apply(String applyId, String downloadTime, String applyState) {
		super();
		this.applyId = applyId;
		this.downloadTime = downloadTime;
		this.applyState = applyState;
	}
	public Apply() {
		super();
	}
	
}
