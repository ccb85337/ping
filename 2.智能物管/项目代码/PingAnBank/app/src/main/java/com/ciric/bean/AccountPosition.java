package com.ciric.bean;

import java.io.Serializable;
import java.util.ArrayList;

public class AccountPosition implements Serializable{
	/**
	 * 
	 */
	private static final long serialVersionUID = 1L;
	private String position;
	private String partsition;//∏Ù¿∏Œª
	private ArrayList<String> pawnids;
	public String getPosition() {
		return position;
	}
	public void setPosition(String position) {
		this.position = position;
	}
	public String getPartsition() {
		return partsition;
	}

	public void setPartsition(String partsition) {
		this.partsition = partsition;
	}
	public ArrayList<String> getPawnids() {
		return pawnids;
	}
	public void setPawnids(ArrayList<String> pawnids) {
		this.pawnids = pawnids;
	}
	public AccountPosition(String position, ArrayList<String> pawnids) {
		super();
		this.position = position;
		this.pawnids = pawnids;
	}
	public AccountPosition() {
		super();
	}
	
	
}
