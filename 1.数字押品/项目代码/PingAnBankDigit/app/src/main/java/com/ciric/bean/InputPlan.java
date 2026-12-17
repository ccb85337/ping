package com.ciric.bean;

public class InputPlan {
	private String tagId;
	private String taskId;
	private String readState;
	public InputPlan() {
		super();
	}
	
	public InputPlan(String tagId, String taskId, String readState) {
		super();
		this.tagId = tagId;
		this.taskId = taskId;
		this.readState = readState;
	}

	public String getTagId() {
		return tagId;
	}
	public void setTagId(String tagId) {
		this.tagId = tagId;
	}
	public String getTaskId() {
		return taskId;
	}
	public void setTaskId(String taskId) {
		this.taskId = taskId;
	}
	public String getReadState() {
		return readState;
	}
	public void setReadState(String readState) {
		this.readState = readState;
	}
	
}	
