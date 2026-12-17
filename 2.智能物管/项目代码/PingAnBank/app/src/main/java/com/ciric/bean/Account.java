package com.ciric.bean;
import java.io.Serializable;
import java.util.ArrayList;
public class Account implements Serializable{
	/**
	 * 
	 */
	private static final long serialVersionUID = 1L;
	private String apply_id;
	private String apply_type;
	private String rfid_code;
	private String acc_no;
	private String acc_name;
	private String position;
	private String trans_time;
	private String state;
	private ArrayList<Account> target;
	
	public ArrayList<Account> getTarget() {
		return target;
	}
	public void setTarget(ArrayList<Account> target) {
		this.target = target;
	}
	public Account(String apply_id, String apply_type, String rfid_code,
			String acc_no, String acc_name, String position, String trans_time,
			String state) {
		super();
		this.apply_id = apply_id;
		this.apply_type = apply_type;
		this.rfid_code = rfid_code;
		this.acc_no = acc_no;
		this.acc_name = acc_name;
		this.position = position;
		this.trans_time = trans_time;
		this.state = state;
	}
	public Account(String apply_id, String apply_type, String rfid_code,
			String acc_no, String acc_name, String position, String trans_time,
			String state, ArrayList<Account> target) {
		super();
		this.apply_id = apply_id;
		this.apply_type = apply_type;
		this.rfid_code = rfid_code;
		this.acc_no = acc_no;
		this.acc_name = acc_name;
		this.position = position;
		this.trans_time = trans_time;
		this.state = state;
		this.target = target;
	}
	public Account() {
		super();
	}
	public String getApply_id() {
		return apply_id;
	}
	public void setApply_id(String apply_id) {
		this.apply_id = apply_id;
	}
	public String getApply_type() {
		return apply_type;
	}
	public void setApply_type(String apply_type) {
		this.apply_type = apply_type;
	}
	public String getRfid_code() {
		return rfid_code;
	}
	public void setRfid_code(String rfid_code) {
		this.rfid_code = rfid_code;
	}
	public String getAcc_no() {
		return acc_no;
	}
	public void setAcc_no(String acc_no) {
		this.acc_no = acc_no;
	}
	public String getAcc_name() {
		return acc_name;
	}
	public void setAcc_name(String acc_name) {
		this.acc_name = acc_name;
	}
	public String getPosition() {
		return position;
	}
	public void setPosition(String position) {
		this.position = position;
	}
	
	public String getTrans_time() {
		return trans_time;
	}
	public void setTrans_time(String trans_time) {
		this.trans_time = trans_time;
	}
	public String getState() {
		return state;
	}
	public void setState(String state) {
		this.state = state;
	}
	
}
