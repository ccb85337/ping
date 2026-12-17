package com.ciric.bean;

import java.io.Serializable;

public class AccDetailRequest implements Serializable{
	/**
	 * 
	 */
	private static final long serialVersionUID = 1L;
	private String rfidcode;
	private String userId;
	private String token;
	private String username;
	public String getRfidcode() {
		return rfidcode;
	}
	public void setRfidcode(String rfidcode) {
		this.rfidcode = rfidcode;
	}
	public String getUserId() {
		return userId;
	}

	public void setUserId(String userId) {
		this.userId = userId;
	}
	public String getToken() {
		return token;
	}

	public void setToken(String token) {
		this.token = token;
	}
	public String getUsername() {
		return username;
	}
	public void setUsername(String username) {
		this.username = username;
	}
	
}
