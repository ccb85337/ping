/**
 * 
 */
package com.ciric.module.piaoju.extend;

import java.io.Serializable;
import java.util.ArrayList;

/**
 * <p>
 * 
 * @author tangjn
 *         </p>
 *         <p>
 * @date 2016-7-12
 *       </p>
 */
public class Bill2UploadBean implements Serializable
{
	/**
	 * 
	 */
	private static final long serialVersionUID = 1L;
//	private String umcode;
	private String username;
	private String userId;

	private String orgId;
	private String token;
	private String planid;
	private String ipAddr;
	private String moduleType;
	private String businessType;
//	private String rfidcodes;
	private ArrayList<String> pawnids;
	private String checkType;
	
	
	public String getUsername()
	{
		return username;
	}
	public void setUsername(String username)
	{
		this.username = username;
	}
	public String getUserId() {
		return userId;
	}

	public void setUserId(String userId) {
		this.userId = userId;
	}
	
	public ArrayList<String> getPawnids()
	{
		return pawnids;
	}
	public void setPawnids(ArrayList<String> pawnids)
	{
		this.pawnids = pawnids;
	}
	//	public String getUmcode()
//	{
//		return umcode;
//	}
//	public void setUmcode(String umcode)
//	{
//		this.umcode = umcode;
//	}
	public String getIpAddr()
	{
		return ipAddr;
	}
	public void setIpAddr(String ipAddr)
	{
		this.ipAddr = ipAddr;
	}

	public String getOrgId() {
		return orgId;
	}

	public void setOrgId(String orgId) {
		this.orgId = orgId;
	}

	public String getToken() {
		return token;
	}

	public void setToken(String token) {
		this.token = token;
	}

	public String getPlanid()
	{
		return planid;
	}
	public void setPlanid(String planid)
	{
		this.planid = planid;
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

	public String getCheckType() {
		return checkType;
	}

	public void setCheckType(String checkType) {
		this.checkType = checkType;
	}
//	public String getRfidcodes()
//	{
//		return rfidcodes;
//	}
//	public void setRfidcodes(String rfidcodes)
//	{
//		this.rfidcodes = rfidcodes;
//	}

}
