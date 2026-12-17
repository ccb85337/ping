package com.ciric.bean;

public class TransferPlanTaskBean {
	private String task_id;
	private String planname;
	private String create_date;
	private String scope;
	private String plan_number;
	private String plan_state;
	private String type;
	private boolean mycheck;
	public TransferPlanTaskBean() {
		super();
	}
	
	

	
	public TransferPlanTaskBean(String task_id, String planname,
			String create_date, String scope, String plan_number,
			String plan_state, String type, boolean mycheck) {
		super();
		this.task_id = task_id;
		this.planname = planname;
		this.create_date = create_date;
		this.scope = scope;
		this.plan_number = plan_number;
		this.plan_state = plan_state;
		this.type = type;
		this.mycheck = mycheck;
	}

	public String getPlanname() {
		return planname;
	}
	public void setPlanname(String planname) {
		this.planname = planname;
	}
	public String getType() {
		return type;
	}

	public void setType(String type) {
		this.type = type;
	}

	public String getTask_id() {
		return task_id;
	}
	public void setTask_id(String task_id) {
		this.task_id = task_id;
	}
	public String getCreate_date() {
		return create_date;
	}
	public void setCreate_date(String create_date) {
		this.create_date = create_date;
	}
	public String getScope() {
		return scope;
	}
	public void setScope(String scope) {
		this.scope = scope;
	}
	public String getPlan_number() {
		return plan_number;
	}
	public void setPlan_number(String plan_number) {
		this.plan_number = plan_number;
	}
	public String getPlan_state() {
		return plan_state;
	}
	public void setPlan_state(String plan_state) {
		this.plan_state = plan_state;
	}
	public boolean isMycheck() {
		return mycheck;
	}
	public void setMycheck(boolean mycheck) {
		this.mycheck = mycheck;
	}
}
