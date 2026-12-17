/**
 * 
 */
package com.ciric.module.publicloan;

/**
 * <p>@author tangjn</p>
 * <p>@date 2017-6-29</p>
 */
public class PLDetailBean
{
	private String rfidCode; // 实物编号
	private String proveNum;//权证数量
	private String proveNo;//权证编号
	private String closeBagId;//权证封包编号
	private String ownerName; // 抵押/出质人名称
	private String mortgageCode; // 押品编号
	private String proveType;//权证类型
	private String partsition;//隔栏位

	private String mortgageType; // 押品类型
	private String contractCode; // 合同编号
	private String contractMoney; // 合同金额
	private String certId; // 抵押/出质人证件号码
	private String guarantyCurrency; // 币种
	private String confirmValue; // 我行认定价值
	private String storeCode; // 仓位编号
	private String imageNo; // 影像编号

	public String getProveNum() {
		return proveNum;
	}

	public void setProveNum(String proveNum) {
		this.proveNum = proveNum;
	}

	public String getProveNo() {
		return proveNo;
	}

	public void setProveNo(String proveNo) {
		this.proveNo = proveNo;
	}

	public String getCloseBagId() {
		return closeBagId;
	}

	public void setCloseBagId(String closeBagId) {
		this.closeBagId = closeBagId;
	}

	public String getProveType() {
		return proveType;
	}

	public void setProveType(String proveType) {
		this.proveType = proveType;
	}

	public String getPartsition() {
		return partsition;
	}

	public void setPartsition(String partsition) {
		this.partsition = partsition;
	}
	public String getRfidCode()
	{
		return rfidCode;
	}
	public void setRfidCode(String rfidCode)
	{
		this.rfidCode = rfidCode;
	}
	public String getMortgageType()
	{
		return mortgageType;
	}
	public void setMortgageType(String mortgageType)
	{
		this.mortgageType = mortgageType;
	}
	public String getMortgageCode()
	{
		return mortgageCode;
	}
	public void setMortgageCode(String mortgageCode)
	{
		this.mortgageCode = mortgageCode;
	}
	public String getContractCode()
	{
		return contractCode;
	}
	public void setContractCode(String contractCode)
	{
		this.contractCode = contractCode;
	}
	public String getContractMoney()
	{
		return contractMoney;
	}
	public void setContractMoney(String contractMoney)
	{
		this.contractMoney = contractMoney;
	}
	public String getOwnerName()
	{
		return ownerName;
	}
	public void setOwnerName(String ownerName)
	{
		this.ownerName = ownerName;
	}
	public String getCertId()
	{
		return certId;
	}
	public void setCertId(String certId)
	{
		this.certId = certId;
	}
	public String getGuarantycurrency()
	{
		return guarantyCurrency;
	}
	public void setGuarantycurrency(String guarantycurrency)
	{
		this.guarantyCurrency = guarantycurrency;
	}
	public String getConfirmValue()
	{
		return confirmValue;
	}
	public void setConfirmValue(String confirmValue)
	{
		this.confirmValue = confirmValue;
	}
	public String getStoreCode()
	{
		return storeCode;
	}
	public void setStoreCode(String storeCode)
	{
		this.storeCode = storeCode;
	}
	public String getImageNo()
	{
		return imageNo;
	}
	public void setImageNo(String imageNo)
	{
		this.imageNo = imageNo;
	}
	public PLDetailBean(String rfidCode, String mortgageType,
			String mortgageCode, String contractCode, String contractMoney,
			String ownerName, String certId, String guarantycurrency,
			String confirmValue, String storeCode, String imageNo)
	{
		super();
		this.rfidCode = rfidCode;
		this.mortgageType = mortgageType;
		this.mortgageCode = mortgageCode;
		this.contractCode = contractCode;
		this.contractMoney = contractMoney;
		this.ownerName = ownerName;
		this.certId = certId;
		this.guarantyCurrency = guarantycurrency;
		this.confirmValue = confirmValue;
		this.storeCode = storeCode;
		this.imageNo = imageNo;
	}
	public PLDetailBean()
	{
		super();
	}
	
	
}
