package com.ciric.bean;

public class PlanOverView {
	private String plan_id;
	private int total_tags;
	private int unread_tags;
	private boolean mycheck;
	public PlanOverView() {
		super();
	}
	public PlanOverView(String plan_id, int total_tags, int unread_tags,
			boolean mycheck) {
		super();
		this.plan_id = plan_id;
		this.total_tags = total_tags;
		this.unread_tags = unread_tags;
		this.mycheck = mycheck;
	}
	public String getPlan_id() {
		return plan_id;
	}
	public void setPlan_id(String plan_id) {
		this.plan_id = plan_id;
	}
	public int getTotal_tags() {
		return total_tags;
	}
	public void setTotal_tags(int total_tags) {
		this.total_tags = total_tags;
	}
	public int getUnread_tags() {
		return unread_tags;
	}
	public void setUnread_tags(int unread_tags) {
		this.unread_tags = unread_tags;
	}
	public boolean isMycheck() {
		return mycheck;
	}
	public void setMycheck(boolean mycheck) {
		this.mycheck = mycheck;
	}
}
