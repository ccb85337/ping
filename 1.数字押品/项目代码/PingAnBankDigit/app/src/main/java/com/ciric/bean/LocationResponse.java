package com.ciric.bean;

public class LocationResponse {
	private String housePaperWork;
	private String postionNum;
	private String createTime;
	public LocationResponse(){}
	public String getHousePaperWork() {
		return housePaperWork;
	}
	public void setHousePaperWork(String housePaperWork) {
		this.housePaperWork = housePaperWork;
	}
	public String getPostionNum() {
		return postionNum;
	}
	public void setPostionNum(String postionNum) {
		this.postionNum = postionNum;
	}
	public String getCreateTime() {
		return createTime;
	}
	public void setCreateTime(String createTime) {
		this.createTime = createTime;
	}
	 @Override  
	 public String toString() {  
		 return "房产证: " + this.housePaperWork + "，位置：" + this.postionNum + ",创建时间: " + this.createTime;
//		 return this.housePaperWork + this.postionNum + this.createTime;
	 }  

}
