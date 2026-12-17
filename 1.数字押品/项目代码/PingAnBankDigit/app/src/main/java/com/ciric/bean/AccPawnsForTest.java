package com.ciric.bean;

import java.io.Serializable;
import java.util.ArrayList;

public class AccPawnsForTest implements Serializable{
	/**
	 * 
	 */
	private static final long serialVersionUID = 1L;
	private String rfid_code;
	private String acc_no;
	private String position;
	private String acc_name;
	private ArrayList<AccPawnsForTest> target_pawn;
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
	public String getPosition() {
		return position;
	}
	public void setPosition(String position) {
		this.position = position;
	}
	public String getAcc_name() {
		return acc_name;
	}
	public void setAcc_name(String acc_name) {
		this.acc_name = acc_name;
	}
	public ArrayList<AccPawnsForTest> getTarget_pawn() {
		return target_pawn;
	}
	public void setTarget_pawn(ArrayList<AccPawnsForTest> target_pawn) {
		this.target_pawn = target_pawn;
	}
	
	
}
