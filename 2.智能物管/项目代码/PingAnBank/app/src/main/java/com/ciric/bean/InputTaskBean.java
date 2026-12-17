package com.ciric.bean;

import java.util.List;


public class InputTaskBean {
	private String task_no;
	private List<InputBean> inputs;
	private String unDeal;
	private String task_no_state;
	public String getTask_no_state() {
		return task_no_state;
	}
	public void setTask_no_state(String task_no_state) {
		this.task_no_state = task_no_state;
	}
	public String getTask_no() {
		return task_no;
	}
	public void setTask_no(String task_no) {
		this.task_no = task_no;
	}
	public List<InputBean> getInputs() {
		return inputs;
	}
	public void setInputs(List<InputBean> inputs) {
		this.inputs = inputs;
	}
	public String getUnDeal() {
		return unDeal;
	}
	public void setUnDeal(String unDeal) {
		this.unDeal = unDeal;
	}
	
	
}
	
