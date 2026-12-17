package com.ciric.bean;

import java.io.Serializable;

public class AccountDetail implements Serializable{

	/**
	 * 
	 */
	private static final long serialVersionUID = 1L;
	private String rfid_code;//rfid标签编号
	private String client_code;//客户代码
	private String acc_type;//账户类型
	private String acc_no;//账号
	private String acc_nature;//
	private String acc_name;//账户名称
	private String accept_site;//受理网点
	private String seal_card_no;//印鉴卡编号
	private String state;//状态
	private String data_num;//数量
	private String in_date;//入库时间
	private String position;//所属货架位
	public AccountDetail(String rfid_code, String client_code, String acc_type,
			String acc_no, String acc_nature, String acc_name,
			String accept_site, String seal_card_no, String state,
			String data_num, String in_date, String position) {
		super();
		this.rfid_code = rfid_code;
		this.client_code = client_code;
		this.acc_type = acc_type;
		this.acc_no = acc_no;
		this.acc_nature = acc_nature;
		this.acc_name = acc_name;
		this.accept_site = accept_site;
		this.seal_card_no = seal_card_no;
		this.state = state;
		this.data_num = data_num;
		this.in_date = in_date;
		this.position = position;
	}
	public AccountDetail() {
		super();
	}
	public String getRfid_code() {
		return rfid_code;
	}
	public void setRfid_code(String rfid_code) {
		this.rfid_code = rfid_code;
	}
	public String getClient_code() {
		return client_code;
	}
	public void setClient_code(String client_code) {
		this.client_code = client_code;
	}
	public String getAcc_type() {
		return acc_type;
	}
	public void setAcc_type(String acc_type) {
		this.acc_type = acc_type;
	}
	public String getAcc_no() {
		return acc_no;
	}
	public void setAcc_no(String acc_no) {
		this.acc_no = acc_no;
	}
	public String getAcc_nature() {
		return acc_nature;
	}
	public void setAcc_nature(String acc_nature) {
		this.acc_nature = acc_nature;
	}
	public String getAcc_name() {
		return acc_name;
	}
	public void setAcc_name(String acc_name) {
		this.acc_name = acc_name;
	}
	public String getAccept_site() {
		return accept_site;
	}
	public void setAccept_site(String accept_site) {
		this.accept_site = accept_site;
	}
	public String getSeal_card_no() {
		return seal_card_no;
	}
	public void setSeal_card_no(String seal_card_no) {
		this.seal_card_no = seal_card_no;
	}
	public String getState() {
		return state;
	}
	public void setState(String state) {
		this.state = state;
	}
	public String getData_num() {
		return data_num;
	}
	public void setData_num(String data_num) {
		this.data_num = data_num;
	}
	public String getIn_date() {
		return in_date;
	}
	public void setIn_date(String in_date) {
		this.in_date = in_date;
	}
	public String getPosition() {
		return position;
	}
	public void setPosition(String position) {
		this.position = position;
	}
	
}
