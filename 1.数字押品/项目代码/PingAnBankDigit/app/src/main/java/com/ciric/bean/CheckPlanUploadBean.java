package com.ciric.bean;

import java.util.ArrayList;

public class CheckPlanUploadBean {
	private String plan_id;
	private ArrayList<CheckPlanTagsStateBean> check_plan_tags_state_bean;
	public String getPlan_id() {
		return plan_id;
	}
	public void setPlan_id(String plan_id) {
		this.plan_id = plan_id;
	}
	public ArrayList<CheckPlanTagsStateBean> getCheck_plan_tags_state_bean() {
		return check_plan_tags_state_bean;
	}
	public void setCheck_plan_tags_state_bean(
			ArrayList<CheckPlanTagsStateBean> check_plan_tags_state_bean) {
		this.check_plan_tags_state_bean = check_plan_tags_state_bean;
	}
	
	
}
