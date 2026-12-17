package com.ciric.bean;

import java.io.Serializable;
import java.util.ArrayList;

public class AccApplyForTest implements Serializable{
	/**
	 * 
	 */
	private static final long serialVersionUID = 1L;
	private String apply_id;
	private String apply_type;
	private String type;
	
	public String getType() {
		return type;
	}
	public void setType(String type) {
		this.type = type;
	}
	private ArrayList<AccPawnsForTest> pawns;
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
	public ArrayList<AccPawnsForTest> getPawns() {
		return pawns;
	}
	public void setPawns(ArrayList<AccPawnsForTest> pawns) {
		this.pawns = pawns;
	}
	
}
