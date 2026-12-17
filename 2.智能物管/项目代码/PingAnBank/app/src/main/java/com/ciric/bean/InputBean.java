package com.ciric.bean;

public class InputBean {
	private Integer id;
	private String tab_no;
	private String task_no;
	private String tab_state;//0初始 //1：已扫描 2.
	private String  type;//这个类型是什么、、、请求的类型
	private String  name;//押品编号
	private String  field;
	private String down_time;
	private String finish_time;
	private String isInput;//是入库为1，不是为0
	private String locate_state;//借款人姓名
	public String getTab_no() {
		return tab_no;
	}
	public void setTab_no(String tab_no) {
		this.tab_no = tab_no;
	}
	public String getTask_no() {
		return task_no;
	}
	public void setTask_no(String task_no) {
		this.task_no = task_no;
	}
	public String getTab_state() {
		return tab_state;
	}
	public void setTab_state(String tab_state) {
		this.tab_state = tab_state;
	}
	public Integer getId() {
		return id;
	}
	public void setId(Integer id) {
		this.id = id;
	}
	public String getType() {
		return type;
	}
	public void setType(String type) {
		this.type = type;
	}
	public String getName() {
		return name;
	}
	public void setName(String name) {
		this.name = name;
	}
	public String getField() {
		return field;
	}
	public void setField(String field) {
		this.field = field;
	}
	public String getDown_time() {
		return down_time;
	}
	public void setDown_time(String down_time) {
		this.down_time = down_time;
	}
	public String getFinish_time() {
		return finish_time;
	}
	public void setFinish_time(String finish_time) {
		this.finish_time = finish_time;
	}
	public String getIsInput() {
		return isInput;
	}
	public void setIsInput(String isInput) {
		this.isInput = isInput;
	}
	
	public String getLocate_state() {
		return locate_state;
	}
	public void setLocate_state(String locate_state) {
		this.locate_state = locate_state;
	}
	
	public InputBean(Integer id, String tab_no, String task_no,
			String tab_state, String type, String name, String field,
			String down_time, String finish_time, String isInput,
			String locate_state) {
		super();
		this.id = id;
		this.tab_no = tab_no;
		this.task_no = task_no;
		this.tab_state = tab_state;
		this.type = type;
		this.name = name;
		this.field = field;
		this.down_time = down_time;
		this.finish_time = finish_time;
		this.isInput = isInput;
		this.locate_state = locate_state;
	}
	public InputBean()
	{
		super();
	};

}
