/**
 * 
 */
package com.ciric.module.piaoju;

import java.io.Serializable;
import java.util.ArrayList;

/**
 * <p>@author tangjn</p>
 * <p>@date 2016-7-19</p>
 */
public class BillAllocatePosition implements Serializable
{

	/**
	 * 
	 */
	private static final long serialVersionUID = 1L;
	private String position;
	private ArrayList<String> rfids;
	public String getPosition()
	{
		return position;
	}
	public void setPosition(String position)
	{
		this.position = position;
	}
	public ArrayList<String> getRfids()
	{
		return rfids;
	}
	public void setRfids(ArrayList<String> rfids)
	{
		this.rfids = rfids;
	}
	
	

}
