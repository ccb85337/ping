package com.ciric.bean;

import java.util.ArrayList;
import java.util.Map;

public class LoginResponse {
	private String userId; //“≤æÕ «umcode
	private String password;//√‹¬Î
	private String loginContextToken;
	private String digitApkVersion;
	private String retValue;
	private String token;
	private String orgId;
	private String username;
	private String orgname;
	private String ip;
	private Map<String,String> roles;
	private final String shelveFlag = "F";
	public String getUserId() {
		return userId;
	}

	public void setUserId(String userId) {
		this.userId = userId;
	}
	public String getPassword() {
		return password;
	}
	public void setPassword(String password) {
		this.password = password;
	}
	public String getLoginContextToken() {
		return loginContextToken;
	}

	public void setLoginContextToken(String loginContextToken) {
		this.loginContextToken = loginContextToken;
	}

	public String getDigitApkVersion() {
		return digitApkVersion;
	}

	public void setDigitApkVersion(String digitApkVersion) {
		this.digitApkVersion = digitApkVersion;
	}

	public String getRetValue() {
		return retValue;
	}
	public void setRetValue(String retValue) {
		this.retValue = retValue;
	}
	public String getToken() {
		return token;
	}

	public void setToken(String token) {
		this.token = token;
	}
	public String getOrgId() {
		return orgId;
	}

	public void setOrgId(String orgId) {
		this.orgId = orgId;
	}
	public String getUsername() {
		return username;
	}
	public void setUsername(String username) {
		this.username = username;
	}
	public String getOrgname() {
		return orgname;
	}
	public void setOrgname(String orgname) {
		this.orgname = orgname;
	}
	public String getIp() {
		return ip;
	}
	public void setIp(String ip) {
		this.ip = ip;
	}
	public String getShelveFlag() {
		return shelveFlag;
	}
	public Map<String, String> getRoles() {
		return roles;
	}
	public void setRoles(Map<String, String> roles) {
		this.roles = roles;
	}
	
}
