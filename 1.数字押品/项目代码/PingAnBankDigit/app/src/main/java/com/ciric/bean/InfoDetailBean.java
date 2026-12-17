package com.ciric.bean;

public class InfoDetailBean {
	private String retvalue;
	private String level3type;
	private String position;
	private String touser;
	private String czinfo;
	private String credate;
	public String getLevel3type() {
		return level3type;
	}
	public void setLevel3type(String level3type) {
		this.level3type = level3type;
	}
	public String getPosition() {
		return position;
	}
	public void setPosition(String position) {
		this.position = position;
	}
	public String getTouser() {
		return touser;
	}
	public void setTouser(String touser) {
		this.touser = touser;
	}
	public String getCzinfo() {
		return czinfo;
	}
	public void setCzinfo(String czinfo) {
		this.czinfo = czinfo;
	}
	public String getCredate() {
		return credate;
	}
	public void setCredate(String credate) {
		this.credate = credate;
	}
	public String getRetvalue() {
		return retvalue;
	}
	public void setRetvalue(String retvalue) {
		this.retvalue = retvalue;
	}
	public InfoDetailBean(String retvalue, String level3type, String position,
			String touser, String czinfo, String credate) {
		super();
		this.retvalue = retvalue;
		this.level3type = level3type;
		this.position = position;
		this.touser = touser;
		this.czinfo = czinfo;
		this.credate = credate;
	}
	public InfoDetailBean() {
		super();
	}

	
}
