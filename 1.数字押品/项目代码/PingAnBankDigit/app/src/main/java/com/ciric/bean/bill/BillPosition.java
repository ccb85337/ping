/**
 * 
 */
package com.ciric.bean.bill;

import java.io.Serializable;
import java.util.ArrayList;

/**
 * <p>@author tangjn</p>
 * <p>@date 2016-6-26</p>
 */
public class BillPosition implements Serializable
{
	private static final long serialVersionUID = 1L;
	private String position;
	private ArrayList<String> rfid_codes;
	public String getPosition()
	{
		return position;
	}
	public void setPosition(String position)
	{
		this.position = position;
	}
	public ArrayList<String> getRfid_codes()
	{
		return rfid_codes;
	}
	public void setRfid_codes(ArrayList<String> rfid_codes)
	{
		this.rfid_codes = rfid_codes;
	}
	public BillPosition(String position, ArrayList<String> rfid_codes)
	{
		super();
		this.position = position;
		this.rfid_codes = rfid_codes;
	}
	public BillPosition()
	{
		super();
	}
	
	
	
	
	
	

}
