/**
 * 
 */
package com.ciric.module.publicloan;

import java.io.Serializable;

/**
 * <p>@author tangjn</p>
 * <p>@date 2016-7-12</p>
 */
public class PLDownloadRequestBean implements Serializable
{
	/**
	 * 
	 */
	private static final long serialVersionUID = 1L;
	private String userId;
	private String token;
	private String userName;
	private String orgId;

	private String moduleType;
	private String checkType;


	private String businessType;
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
	public String getOrgId()
	{
		return orgId;
	}
	public void setOrgId(String orgId)
	{
		this.orgId = orgId;
	}
	public String getModuleType() {
		return moduleType;
	}

	public void setModuleType(String moduleType) {
		this.moduleType = moduleType;
	}
	public String getBusinessType() {
		return businessType;
	}

	public void setBusinessType(String businessType) {
		this.businessType = businessType;
	}

	public String getCheckType() {
		return checkType;
	}

	public void setCheckType(String checkType) {
		this.checkType = checkType;
	}

	public static long getSerialversionuid()
	{
		return serialVersionUID;
	}
	public PLDownloadRequestBean(String userId, String userName, String orgId,String moduleType,String businessType,String checkType)
	{
		super();
		this.userId = userId;
		this.userName = userName;
		this.orgId = orgId;
		this.moduleType = moduleType;
		this.businessType = businessType;
		this.checkType = checkType;
	}
	public PLDownloadRequestBean()
	{
		super();
	}
	
	
	
	
	
//	private String umcode;
//	private String orgid;
//	private String ipAddr;
//	public String getUmcode()
//	{
//		return umcode;
//	}
//	public void setUmcode(String umcode)
//	{
//		this.umcode = umcode;
//	}
//	public String getOrgid()
//	{
//		return orgid;
//	}
//	public void setOrgid(String orgid)
//	{
//		this.orgid = orgid;
//	}
//	public String getIpAddr()
//	{
//		return ipAddr;
//	}
//	public void setIpAddr(String ipAddr)
//	{
//		this.ipAddr = ipAddr;
//	}
	
	

}
