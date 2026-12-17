/**
 * 
 */
package com.ciric.module.piaoju;

import java.io.Serializable;

/**
 * <p>@author tangjn</p>
 * <p>@date 2016-7-13</p>
 */
public class BillDownloadRfidCodes implements Serializable
{
	/**
	 * 
	 */
	private static final long serialVersionUID = 1L;
	private String rfidcode;
	private String position;
	public String getRfidcode()
	{
		return rfidcode;
	}
	public void setRfidcode(String rfidcode)
	{
		this.rfidcode = rfidcode;
	}
	public String getPosition()
	{
		return position;
	}
	public void setPosition(String position)
	{
		this.position = position;
	}
	
	

}
