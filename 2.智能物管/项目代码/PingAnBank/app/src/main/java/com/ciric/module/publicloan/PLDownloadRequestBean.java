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
	private String userName;
	private String orgId;
	public String getUserId()
	{
		return userId;
	}
	public void setUserId(String userId)
	{
		this.userId = userId;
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
	public static long getSerialversionuid()
	{
		return serialVersionUID;
	}
	public PLDownloadRequestBean(String userId, String userName, String orgId)
	{
		super();
		this.userId = userId;
		this.userName = userName;
		this.orgId = orgId;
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
