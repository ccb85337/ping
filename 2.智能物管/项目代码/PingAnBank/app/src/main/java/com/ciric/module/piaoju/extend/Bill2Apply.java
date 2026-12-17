/**
 * 
 */
package com.ciric.module.piaoju.extend;

import java.io.Serializable;
import java.util.ArrayList;

/**
 * <p>@author tangjn</p>
 * <p>@date 2016-6-26</p>
 */
public class Bill2Apply implements Serializable
{
	private static final long serialVersionUID = 1L;
	private String applyid;
	private String rfid_code;
	public String getApplyid()
	{
		return applyid;
	}
	public void setApplyid(String applyid)
	{
		this.applyid = applyid;
	}
	
	public String getRfid_code()
	{
		return rfid_code;
	}
	public void setRfid_code(String rfid_code)
	{
		this.rfid_code = rfid_code;
	}
	public Bill2Apply()
	{
		super();
	}
	public Bill2Apply(String applyid, String rfid_code)
	{
		super();
		this.applyid = applyid;
		this.rfid_code = rfid_code;
	}
}
