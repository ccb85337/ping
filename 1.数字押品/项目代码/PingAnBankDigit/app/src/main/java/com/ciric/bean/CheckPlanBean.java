package com.ciric.bean;

import java.io.Serializable;

public class CheckPlanBean implements Serializable {
	private String planid;//计划ID
	private String scope;//描述
	private String type;//类型
	private String number;//计划包含标签数量
	private String plan_creater;//用户名
	private String create_date;//计划日期
	private String tag_id;//标签ID
	private String sys_position_id;//仓位ID
	private String scan_position_id;
	private String state;//状态  
	private String finish_date;//完成时间
	private String businessId;
	private String mortgageCode;

	public CheckPlanBean(String planid, String scope, String type,
			String number, String plan_creater, String create_date,
			String tag_id, String sys_position_id, String scan_position_id,
			String state, String finish_date,String businessId,String mortgageCode) {
		super();
		this.planid = planid;
		this.scope = scope;
		this.type = type;
		this.number = number;
		this.plan_creater = plan_creater;
		this.create_date = create_date;
		this.tag_id = tag_id;
		this.sys_position_id = sys_position_id;
		this.scan_position_id = scan_position_id;
		this.state = state;
		this.finish_date = finish_date;
		this.businessId = businessId;
		this.mortgageCode = mortgageCode;
	}
	public String getPlanid() {
		return planid;
	}
	public void setPlanid(String planid) {
		this.planid = planid;
	}
	public String getScope() {
		return scope;
	}
	public void setScope(String scope) {
		this.scope = scope;
	}
	public String getType() {
		return type;
	}
	public void setType(String type) {
		this.type = type;
	}
	public String getNumber() {
		return number;
	}
	public void setNumber(String number) {
		this.number = number;
	}
	public String getPlan_creater() {
		return plan_creater;
	}
	public void setPlan_creater(String plan_creater) {
		this.plan_creater = plan_creater;
	}
	public String getCreate_date() {
		return create_date;
	}
	public void setCreate_date(String create_date) {
		this.create_date = create_date;
	}
	public String getTag_id() {
		return tag_id;
	}
	public void setTag_id(String tag_id) {
		this.tag_id = tag_id;
	}
	
	public String getSys_position_id() {
		return sys_position_id;
	}
	public void setSys_position_id(String sys_position_id) {
		this.sys_position_id = sys_position_id;
	}
	public String getScan_position_id() {
		return scan_position_id;
	}
	public void setScan_position_id(String scan_position_id) {
		this.scan_position_id = scan_position_id;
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

	public String getBusinessId() {
		return businessId;
	}

	public void setBusinessId(String businessId) {
		this.businessId = businessId;
	}
	public String getMortgageCode() {
		return mortgageCode;
	}

	public void setMortgageCode(String mortgageCode) {
		this.mortgageCode = mortgageCode;
	}

}
