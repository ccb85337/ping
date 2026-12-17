package com.ciric.bean;

public class CheckPlanTagsStateBean {
	private String tag_id;
	private String position;
	private String check_state;
	
	
	public CheckPlanTagsStateBean(String tag_id, String position,
			String check_state) {
		super();
		this.tag_id = tag_id;
		this.position = position;
		this.check_state = check_state;
	}
	public String getTag_id() {
		return tag_id;
	}
	public void setTag_id(String tag_id) {
		this.tag_id = tag_id;
	}
	public String getPosition() {
		return position;
	}
	public void setPosition(String position) {
		this.position = position;
	}
	public String getCheck_state() {
		return check_state;
	}
	public void setCheck_state(String check_state) {
		this.check_state = check_state;
	}
	
}
