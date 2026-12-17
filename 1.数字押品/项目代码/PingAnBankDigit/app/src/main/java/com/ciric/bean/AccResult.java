package com.ciric.bean;

import java.io.Serializable;

public class AccResult implements Serializable {
	/**
	 * 
	 */
	private static final long serialVersionUID = 1L;
	private String retvalue;
	private String msg;
	private String tran_time;
	public AccResult(String retvalue, String msg, String tran_time) {
		super();
		this.retvalue = retvalue;
		this.msg = msg;
		this.tran_time = tran_time;
	}
	public AccResult() {
		super();
	}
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
	public String getTran_time() {
		return tran_time;
	}
	public void setTran_time(String tran_time) {
		this.tran_time = tran_time;
	}
	
}
