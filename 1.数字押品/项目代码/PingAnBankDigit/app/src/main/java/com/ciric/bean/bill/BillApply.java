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
public class BillApply implements Serializable
{
	private static final long serialVersionUID = 1L;
	private String applyid;
	private ArrayList<String> rfid_codes;
	public String getApplyid()
	{
		return applyid;
	}
	public void setApplyid(String applyid)
	{
		this.applyid = applyid;
	}
	public ArrayList<String> getRfid_codes()
	{
		return rfid_codes;
	}
	public void setRfid_codes(ArrayList<String> rfid_codes)
	{
		this.rfid_codes = rfid_codes;
	}
	public BillApply(String applyid, ArrayList<String> rfid_codes)
	{
		super();
		this.applyid = applyid;
		this.rfid_codes = rfid_codes;
	}
	public BillApply()
	{
		super();
	}
	
	
	

}
