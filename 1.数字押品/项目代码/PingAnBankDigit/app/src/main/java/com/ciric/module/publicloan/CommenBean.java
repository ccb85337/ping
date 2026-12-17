package com.ciric.module.publicloan;

import java.io.Serializable;

/**
 * Created by Administrator on 2016/6/21.
 */
public class CommenBean  implements Serializable{
    public boolean select = false;
    public boolean bind = false;
    public boolean scaned = false;
    public String status;//状态
    
    public String planid;
    
    public String epccode; // 实物编号
    public String businessType;
    public String fileno; // 押品编号
    public String borrower;//借款人
    public String position;
    public String proveNum;//权证数量
    public String proveNo;//权证编号
//    public String proveCertOrgName;//权证发证机关
//    public String proveCertDate;//权证发证日期
//    public String proveDueDate;//权证到期日期
    public String closeBagId;//权证封包编号
//    public String crdtCustName;//授信客户名称
    public String mortgageCode;//押品编号
    public String proveType;//权证类型
    public String ownerName;//抵押/出质人名称
//    public String ctrId;//合同流水号
    public String partsition;//隔栏位

    public boolean isScaned()
	{
		return scaned;
	}

	public void setScaned(boolean scaned)
	{
		this.scaned = scaned;
	}

	public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }

    public boolean isSelect()
    {
        return select;
    }

    public void setSelect(boolean select)
    {
        this.select = select;
    }

    public String getPlanid()
    {
        return planid;
    }

    public void setPlanid(String planid)
    {
        this.planid = planid;
    }

    public String getBusinessType() {
        return businessType;
    }

    public void setBusinessType(String businessType) {
        this.businessType = businessType;
    }

    public String getFileno() {
        return fileno;
    }

    public void setFileno(String fileno) {
        this.fileno = fileno;
    }

    public String getEpccode() {
        return epccode;
    }

    public void setEpccode(String epccode) {
        this.epccode = epccode;
    }

    public String getBorrower() {
        return borrower;
    }

    public void setBorrower(String borrower) {
        this.borrower = borrower;
    }

    public String getPosition() {
        return position;
    }

    public void setPosition(String position) {
        this.position = position;
    }

    public boolean isBind() {
        return bind;
    }

    public void setBind(boolean bind) {
        this.bind = bind;
    }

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

    public String getOwnerName() {
        return ownerName;
    }

    public void setOwnerName(String ownerName) {
        this.ownerName = ownerName;
    }

    public String getCloseBagId() {
        return closeBagId;
    }

    public void setCloseBagId(String closeBagId) {
        this.closeBagId = closeBagId;
    }

    public String getMortgageCode() {
        return mortgageCode;
    }

    public void setMortgageCode(String mortgageCode) {
        this.mortgageCode = mortgageCode;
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

    public CommenBean(boolean select, boolean bind, boolean scaned, String status, String planid, String epccode, String fileno, String borrower, String position, String proveNum, String proveNo, String closeBagId, String mortgageCode, String proveType, String ownerName, String partsition,String businessType) {
        this.select = select;
        this.bind = bind;
        this.scaned = scaned;
        this.status = status;
        this.planid = planid;
        this.epccode = epccode;
        this.fileno = fileno;
        this.borrower = borrower;
        this.position = position;
        this.proveNum = proveNum;
        this.proveNo = proveNo;
        this.closeBagId = closeBagId;
        this.mortgageCode = mortgageCode;
        this.proveType = proveType;
        this.ownerName = ownerName;
        this.partsition = partsition;
        this.businessType = businessType;
    }

    public CommenBean() {

    }
}
