package com.ciric.bean;

import java.io.Serializable;

public class VoucherDetailRequest implements Serializable{
	/**
	 * 
	 */
	private static final long serialVersionUID = 1L;
	private String voucherId;
	private String orgId;
	public String getVoucherId()
	{
		return voucherId;
	}
	public void setVoucherId(String voucherId)
	{
		this.voucherId = voucherId;
	}
	public String getOrgId()
	{
		return orgId;
	}
	public void setOrgId(String orgId)
	{
		this.orgId = orgId;
	}
}
