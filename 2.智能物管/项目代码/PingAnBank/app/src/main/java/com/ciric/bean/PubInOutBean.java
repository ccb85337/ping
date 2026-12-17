package com.ciric.bean;
/**
 * 出入库借出归还公用类
 * @author Administrator
 *
 */
public class PubInOutBean {
	private int id;
	
	private String task_no;//任务编号
	private String type;//类型 1出库 2借出 3归还 4入库 5货架确认
	
	private String isPartial;//是否为全部处理1为全部0部分
	private String 	tab_no;//标签号
	private String yapin_no;//押品编号
	private String	borrower;//借款人
	private String 	creater;//创建者
	private String create_time;
	private String finish_time;
	private String tab_state;//标签状态 0初始1完成
	private String field1 ;
	private String field2;
	private String field3;
	
	public PubInOutBean(int id, String task_no, String type,
			String isPartial, String tab_no, String yapin_no, String borrower,
			String creater, String create_time, String finish_time,
			String tab_state) {
		super();
		this.id = id;
		this.task_no = task_no;
		this.type = type;
		this.isPartial = isPartial;
		this.tab_no = tab_no;
		this.yapin_no = yapin_no;
		this.borrower = borrower;
		this.creater = creater;
		this.create_time = create_time;
		this.finish_time = finish_time;
		this.tab_state = tab_state;
	}
	public int getId() {
		return id;
	}
	public void setId(int id) {
		this.id = id;
	}
	public String getTask_no() {
		return task_no;
	}
	public void setTask_no(String task_no) {
		this.task_no = task_no;
	}
	public String getType() {
		return type;
	}
	public void setType(String type) {
		this.type = type;
	}
	public String getIsPartial() {
		return isPartial;
	}
	public void setIsPartial(String isPartial) {
		this.isPartial = isPartial;
	}
	public String getTab_no() {
		return tab_no;
	}
	public void setTab_no(String tab_no) {
		this.tab_no = tab_no;
	}
	public String getYapin_no() {
		return yapin_no;
	}
	public void setYapin_no(String yapin_no) {
		this.yapin_no = yapin_no;
	}
	public String getBorrower() {
		return borrower;
	}
	public void setBorrower(String borrower) {
		this.borrower = borrower;
	}
	public String getCreater() {
		return creater;
	}
	public void setCreater(String creater) {
		this.creater = creater;
	}
	public String getCreate_time() {
		return create_time;
	}
	public void setCreate_time(String create_time) {
		this.create_time = create_time;
	}
	public String getFinish_time() {
		return finish_time;
	}
	public void setFinish_time(String finish_time) {
		this.finish_time = finish_time;
	}
	public String getTab_state() {
		return tab_state;
	}
	public void setTab_state(String tab_state) {
		this.tab_state = tab_state;
	}
	public String getField1() {
		return field1;
	}
	public void setField1(String field1) {
		this.field1 = field1;
	}
	public String getField2() {
		return field2;
	}
	public void setField2(String field2) {
		this.field2 = field2;
	}
	public String getField3() {
		return field3;
	}
	public void setField3(String field3) {
		this.field3 = field3;
	}
	
}
