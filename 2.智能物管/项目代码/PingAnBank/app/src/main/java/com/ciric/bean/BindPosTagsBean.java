package com.ciric.bean;

public class BindPosTagsBean {
	String pos;//任务号 货架位
	String partsition;//隔栏位
	String[] tag_nos;//实物标签列表
	
	public BindPosTagsBean(){
		
	}
	public BindPosTagsBean(String pos,String partsition,String[] tag_nos){
		this.pos = pos;
		this.partsition = partsition;
		this.tag_nos = tag_nos;
	}
	
	public String getPos() {
		return pos;
	}

	public void setPos(String task_no) {
		this.pos = task_no;
	}

	public String getPartsition() {
		return partsition;
	}

	public void setPartsition(String partsition) {
		this.partsition = partsition;
	}

	public String[] getTag_nos() {
		return tag_nos;
	}

	public void setTag_nos(String[] tag_nos) {
		this.tag_nos = tag_nos;
	}
}
