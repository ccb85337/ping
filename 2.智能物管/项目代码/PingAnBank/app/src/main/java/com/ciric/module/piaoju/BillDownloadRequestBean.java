/**
 * 
 */
package com.ciric.module.piaoju;

import java.io.Serializable;

/**
 * <p>@author tangjn</p>
 * <p>@date 2016-7-12</p>
 */
public class BillDownloadRequestBean implements Serializable
{
	/**
	 * 
	 */
	private static final long serialVersionUID = 1L;
	private String umcode;
	private String orgid;
	private String ipAddr;
	public String getUmcode()
	{
		return umcode;
	}
	public void setUmcode(String umcode)
	{
		this.umcode = umcode;
	}
	public String getOrgid()
	{
		return orgid;
	}
	public void setOrgid(String orgid)
	{
		this.orgid = orgid;
	}
	public String getIpAddr()
	{
		return ipAddr;
	}
	public void setIpAddr(String ipAddr)
	{
		this.ipAddr = ipAddr;
	}
	
	

}
