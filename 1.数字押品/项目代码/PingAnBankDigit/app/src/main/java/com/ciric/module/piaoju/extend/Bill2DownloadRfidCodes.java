/**
 * 
 */
package com.ciric.module.piaoju.extend;

import java.io.Serializable;

/**
 * <p>@author tangjn</p>
 * <p>@date 2016-7-13</p>
 */
public class Bill2DownloadRfidCodes implements Serializable
{
	/**
	 * 
	 */
	private static final long serialVersionUID = 1L;
	private String rfidcode;
	private String ticketno;
	private String tickettype;
	private String ticketamount;
	public String getRfidcode()
	{
		return rfidcode;
	}
	public void setRfidcode(String rfidcode)
	{
		this.rfidcode = rfidcode;
	}
	public String getTicketno()
	{
		return ticketno;
	}
	public void setTicketno(String ticketno)
	{
		this.ticketno = ticketno;
	}
	public String getTickettype()
	{
		return tickettype;
	}
	public void setTickettype(String tickettype)
	{
		this.tickettype = tickettype;
	}
	public String getTicketamount()
	{
		return ticketamount;
	}
	public void setTicketamount(String ticketamount)
	{
		this.ticketamount = ticketamount;
	}
}
