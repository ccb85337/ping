/**
 * 
 */
package com.ciric.module.publicloan;

import java.io.Serializable;

/**
 * <p>@author tangjn</p>
 * <p>@date 2016-7-13</p>
 */
public class PLDownloadRfidCodes implements Serializable
{
	/**
	 * 
	 */
	private static final long serialVersionUID = 1L;
	private String storeCode;
	private String mortgageType;
	private String mortgageCode;
	private String rfidCode;
	private String businessId;
	private String status;
	public String getStoreCode()
	{
		return storeCode;
	}
	public void setStoreCode(String storeCode)
	{
		this.storeCode = storeCode;
	}
	public String getMortgageType()
	{
		return mortgageType;
	}
	public void setMortgageType(String mortgageType)
	{
		this.mortgageType = mortgageType;
	}
	public String getMortgageCode()
	{
		return mortgageCode;
	}
	public void setMortgageCode(String mortgageCode)
	{
		this.mortgageCode = mortgageCode;
	}
	public String getRfidCode()
	{
		return rfidCode;
	}
	public void setRfidCode(String rfidCode)
	{
		this.rfidCode = rfidCode;
	}
	public String getBusinessId() {
		return businessId;
	}

	public void setBusinessId(String businessId) {
		this.businessId = businessId;
	}
	public String getStatus() {
		return status;
	}

	public void setStatus(String status) {
		this.status = status;
	}
	public PLDownloadRfidCodes(String storeCode, String mortgageType,
			String mortgageCode, String rfidCode)
	{
		super();
		this.storeCode = storeCode;
		this.mortgageType = mortgageType;
		this.mortgageCode = mortgageCode;
		this.rfidCode = rfidCode;
	}
	public PLDownloadRfidCodes()
	{
		super();
	}
	
	
	
}
