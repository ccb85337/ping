package com.ciric.bean;

import java.io.Serializable;
import java.util.ArrayList;

public class AccDownloadForTest implements Serializable{
	/**
	 * 
	 */
	private static final long serialVersionUID = 1L;
	private String retvalue;
	private String msg;
	private String trantime;
	private ArrayList<AccApplyForTest> applys;
	public String getRetvalue() {
		return retvalue;
	}
	public void setRetvalue(String retvalue) {
		this.retvalue = retvalue;
	}
	public String getMsg() {
		return msg;
	}
	public void setMsg(String msg) {
		this.msg = msg;
	}
	
	public String getTrantime() {
		return trantime;
	}
	public void setTrantime(String trantime) {
		this.trantime = trantime;
	}
	public ArrayList<AccApplyForTest> getApplys() {
		return applys;
	}
	public void setApplys(ArrayList<AccApplyForTest> applys) {
		this.applys = applys;
	}
	
}
