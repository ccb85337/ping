package com.ciric.adapter;

import java.util.List;

import com.ciric.bean.InputBean;

public class InputTaskBean {
	private String task_no;
	private List<InputBean> inputs;
	private String unDeal;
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
	
