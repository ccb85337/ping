/**
 * 
 */
package com.ciric.module.publicloan;
import java.util.ArrayList;
/**
 * <p>@author tangjn</p>
 * <p>@date 2017-6-28</p>
 */
public class PLAPIPositionConfirm
{
	private String optype;

	private String orgId;
	private String userId;
	private String token;
	private String username;
	private String moduleType;
	private String businessType;
	private ArrayList<PLPositionBean> positions;
	public PLAPIPositionConfirm()
	{
		super();
	}
	public String getUserId() {
		return userId;
	}

	public void setUserId(String userId) {
		this.userId = userId;
	}
	public String getToken() {
		return token;
	}

	public void setToken(String token) {
		this.token = token;
	}
	public String getUsername()
	{
		return username;
	}
	public void setUsername(String username)
	{
		this.username = username;
	}
	public ArrayList<PLPositionBean> getPositions()
	{
		return positions;
	}
	public void setPositions(ArrayList<PLPositionBean> positions)
	{
		this.positions = positions;
	}
	public String getOrgId() {
		return orgId;
	}

	public void setOrgId(String orgId) {
		this.orgId = orgId;
	}
	public String getOptype()
	{
		return optype;
	}
	public void setOptype(String optype)
	{
		this.optype = optype;
	}

	public String getModuleType() {
		return moduleType;
	}

	public void setModuleType(String moduleType) {
		this.moduleType = moduleType;
	}

	public String getBusinessType() {
		return businessType;
	}

	public void setBusinessType(String businessType) {
		this.businessType = businessType;
	}

	public PLAPIPositionConfirm(String optype, String orgId, String userId,
			String username, ArrayList<PLPositionBean> positions)
	{
		super();
		this.optype = optype;
		this.orgId = orgId;
		this.userId = userId;
		this.username = username;
		this.positions = positions;
	}
	
	
	
}
