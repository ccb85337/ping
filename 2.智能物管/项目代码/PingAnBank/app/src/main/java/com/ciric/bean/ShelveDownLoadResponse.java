package com.ciric.bean;

public class ShelveDownLoadResponse {
	private String task;

	public String getTask() {
		return task;
	}

	public void setTask(String task) {
		this.task = task;
	}
	@Override
	public String toString() {
		return "task:" +task;
	}
}
