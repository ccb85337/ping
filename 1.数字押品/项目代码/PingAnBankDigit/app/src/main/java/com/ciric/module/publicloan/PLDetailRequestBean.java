/**
 * 
 */
package com.ciric.module.publicloan;

import java.io.Serializable;

/**
 * <p>@author tangjn</p>
 * <p>@date 2017-7-23</p>
 */
public class PLDetailRequestBean implements Serializable
{

	/**
	 * 
	 */
	private static final long serialVersionUID = 1L;
	private String rfidCode;
	private String userId;
	private String token;
	private String userName;
	private String moduleType;
	public String getRfidCode()
	{
		return rfidCode;
	}
	public void setRfidCode(String rfidCode)
	{
		this.rfidCode = rfidCode;
	}
	public String getUserId()
	{
		return userId;
	}
	public void setUserId(String userId)
	{
		this.userId = userId;
	}
	public String getToken() {
		return token;
	}

	public void setToken(String token) {
		this.token = token;
	}
	public String getUserName()
	{
		return userName;
	}
	public void setUserName(String userName)
	{
		this.userName = userName;
	}
	public String getModuleType() {
		return moduleType;
	}

	public void setModuleType(String moduleType) {
		this.moduleType = moduleType;
	}
	public PLDetailRequestBean(String rfidCode, String userId, String userName,String moduleType)
	{
		super();
		this.rfidCode = rfidCode;
		this.userId = userId;
		this.userName = userName;
		this.moduleType = moduleType;
	}
	public PLDetailRequestBean()
	{
		super();
	}
	
	
	
}
