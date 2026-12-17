/**
 * 
 */
package com.ciric.module.publicloan;

import java.util.ArrayList;

/**
 * <p>@author tangjn</p>
 * <p>@date 2017-6-28</p>
 */
public class PLPositionBean
{
	private String position;
	private String partsition;
	private ArrayList<String> pawnids;
	public PLPositionBean(String position, ArrayList<String> pawnids)
	{
		super();
		this.position = position;
		this.pawnids = pawnids;
	}
	public String getPosition()
	{
		return position;
	}
	public void setPosition(String position)
	{
		this.position = position;
	}
	public String getPartsition() {
		return partsition;
	}

	public void setPartsition(String partsition) {
		this.partsition = partsition;
	}
	public ArrayList<String> getPawnids()
	{
		return pawnids;
	}
	public void setPawnids(ArrayList<String> pawnids)
	{
		this.pawnids = pawnids;
	}
	public PLPositionBean()
	{
		super();
	}
	
	
}
