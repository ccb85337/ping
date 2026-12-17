/**
 * 
 */
package com.ciric.module.publicloan;

/**
 * <p>@author tangjn</p>
 * <p>@date 2017-6-28</p>
 */
public class PLApplyBean
{
	private String taskId;
	private String rfidCode;
	public String getTaskId()
	{
		return taskId;
	}
	public void setTaskId(String taskId)
	{
		this.taskId = taskId;
	}
	public String getRfidCode()
	{
		return rfidCode;
	}
	public void setRfidCode(String rfidCode)
	{
		this.rfidCode = rfidCode;
	}
	public PLApplyBean(String taskId, String rfidCode)
	{
		super();
		this.taskId = taskId;
		this.rfidCode = rfidCode;
	}
	public PLApplyBean()
	{
		super();
	}
	
	
}
