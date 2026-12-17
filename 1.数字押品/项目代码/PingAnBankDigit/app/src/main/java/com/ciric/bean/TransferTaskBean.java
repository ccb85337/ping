package com.ciric.bean;

public class TransferTaskBean {
	private String transferid;
	private String planname;
	private String tag_id;
	private String outuser;
	private String posi_now;
	private String posi_new;
	private String state;
	private String finish_date;
	private boolean mycheck;

	public String getTransferid() {
		return transferid;
	}

	public void setTransferid(String transferid) {
		this.transferid = transferid;
	}

	public String getPlanname() {
		return planname;
	}

	public void setPlanname(String planname) {
		this.planname = planname;
	}

	public String getTag_id() {
		return tag_id;
	}

	public void setTag_id(String tag_id) {
		this.tag_id = tag_id;
	}

	public String getOutuser() {
		return outuser;
	}

	public void setOutuser(String outuser) {
		this.outuser = outuser;
	}

	public String getPosi_now() {
		return posi_now;
	}

	public void setPosi_now(String posi_now) {
		this.posi_now = posi_now;
	}

	public String getPosi_new() {
		return posi_new;
	}

	public void setPosi_new(String posi_new) {
		this.posi_new = posi_new;
	}

	public String getState() {
		return state;
	}

	public void setState(String state) {
		this.state = state;
	}

	public String getFinish_date() {
		return finish_date;
	}

	public void setFinish_date(String finish_date) {
		this.finish_date = finish_date;
	}

	public boolean isMycheck() {
		return mycheck;
	}

	public void setMycheck(boolean mycheck) {
		this.mycheck = mycheck;
	}

	public TransferTaskBean(String transferid, String planname, String tag_id,
			String outuser, String posi_now, String posi_new, String state,
			String finish_date, boolean mycheck) {
		super();
		this.transferid = transferid;
		this.planname = planname;
		this.tag_id = tag_id;
		this.outuser = outuser;
		this.posi_now = posi_now;
		this.posi_new = posi_new;
		this.state = state;
		this.finish_date = finish_date;
		this.mycheck = mycheck;
	}

	public TransferTaskBean() {
		super();
	}
	
	
	
	
}
