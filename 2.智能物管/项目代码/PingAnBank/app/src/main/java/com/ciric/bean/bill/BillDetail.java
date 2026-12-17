/**
 * 
 */
package com.ciric.bean.bill;

import java.io.Serializable;

/**
 * <p>@author tangjn</p>
 * <p>@date 2016-6-27</p>
 */
public class BillDetail implements Serializable
{
	/**
	 * 
	 */
	private static final long serialVersionUID = 1L;
	private String rfid_code;
	private String business_no;
	private String bill_type;
	private String handle_time;
	private String in_time;
	private String manage_orgno;
	private String bill_no;
	private String billout_time;
	private String billout_account;
	private String pay_man;
	private String pay_account;
	private String pay_account_bank;
	private String pay_bank_no;
	private String pay_bank_address;
	private String money;
	private String acceptor;
	private String acc_no;
	private String payee;
	private String payee_cardid;
	private String payee_account_bank;
	private String billout_person;
	private String bill_sw_state;
	private String is_video;
	private String is_flaw;
	private String is_print;
	private String bq_print_time;
	private String bq_print_man;
	private String barcode;
	private String position;
	private String bill_info_id;
	public String getRfid_code()
	{
		return rfid_code;
	}
	public void setRfid_code(String rfid_code)
	{
		this.rfid_code = rfid_code;
	}
	public String getBusiness_no()
	{
		return business_no;
	}
	public void setBusiness_no(String business_no)
	{
		this.business_no = business_no;
	}
	public String getBill_type()
	{
		return bill_type;
	}
	public void setBill_type(String bill_type)
	{
		this.bill_type = bill_type;
	}
	public String getHandle_time()
	{
		return handle_time;
	}
	public void setHandle_time(String handle_time)
	{
		this.handle_time = handle_time;
	}
	public String getIn_time()
	{
		return in_time;
	}
	public void setIn_time(String in_time)
	{
		this.in_time = in_time;
	}
	public String getManage_orgno()
	{
		return manage_orgno;
	}
	public void setManage_orgno(String manage_orgno)
	{
		this.manage_orgno = manage_orgno;
	}
	public String getBill_no()
	{
		return bill_no;
	}
	public void setBill_no(String bill_no)
	{
		this.bill_no = bill_no;
	}
	public String getBillout_time()
	{
		return billout_time;
	}
	public void setBillout_time(String billout_time)
	{
		this.billout_time = billout_time;
	}
	public String getBillout_account()
	{
		return billout_account;
	}
	public void setBillout_account(String billout_account)
	{
		this.billout_account = billout_account;
	}
	public String getPay_man()
	{
		return pay_man;
	}
	public void setPay_man(String pay_man)
	{
		this.pay_man = pay_man;
	}
	public String getPay_account()
	{
		return pay_account;
	}
	public void setPay_account(String pay_account)
	{
		this.pay_account = pay_account;
	}
	public String getPay_account_bank()
	{
		return pay_account_bank;
	}
	public void setPay_account_bank(String pay_account_bank)
	{
		this.pay_account_bank = pay_account_bank;
	}
	public String getPay_bank_no()
	{
		return pay_bank_no;
	}
	public void setPay_bank_no(String pay_bank_no)
	{
		this.pay_bank_no = pay_bank_no;
	}
	public String getPay_bank_address()
	{
		return pay_bank_address;
	}
	public void setPay_bank_address(String pay_bank_address)
	{
		this.pay_bank_address = pay_bank_address;
	}
	public String getMoney()
	{
		return money;
	}
	public void setMoney(String money)
	{
		this.money = money;
	}
	public String getAcceptor()
	{
		return acceptor;
	}
	public void setAcceptor(String acceptor)
	{
		this.acceptor = acceptor;
	}
	public String getAcc_no()
	{
		return acc_no;
	}
	public void setAcc_no(String acc_no)
	{
		this.acc_no = acc_no;
	}
	public String getPayee()
	{
		return payee;
	}
	public void setPayee(String payee)
	{
		this.payee = payee;
	}
	public String getPayee_cardid()
	{
		return payee_cardid;
	}
	public void setPayee_cardid(String payee_cardid)
	{
		this.payee_cardid = payee_cardid;
	}
	public String getPayee_account_bank()
	{
		return payee_account_bank;
	}
	public void setPayee_account_bank(String payee_account_bank)
	{
		this.payee_account_bank = payee_account_bank;
	}
	public String getBillout_person()
	{
		return billout_person;
	}
	public void setBillout_person(String billout_person)
	{
		this.billout_person = billout_person;
	}
	public String getBill_sw_state()
	{
		return bill_sw_state;
	}
	public void setBill_sw_state(String bill_sw_state)
	{
		this.bill_sw_state = bill_sw_state;
	}
	public String getIs_video()
	{
		return is_video;
	}
	public void setIs_video(String is_video)
	{
		this.is_video = is_video;
	}
	public String getIs_flaw()
	{
		return is_flaw;
	}
	public void setIs_flaw(String is_flaw)
	{
		this.is_flaw = is_flaw;
	}
	public String getIs_print()
	{
		return is_print;
	}
	public void setIs_print(String is_print)
	{
		this.is_print = is_print;
	}
	public String getBq_print_time()
	{
		return bq_print_time;
	}
	public void setBq_print_time(String bq_print_time)
	{
		this.bq_print_time = bq_print_time;
	}
	public String getBq_print_man()
	{
		return bq_print_man;
	}
	public void setBq_print_man(String bq_print_man)
	{
		this.bq_print_man = bq_print_man;
	}
	public String getBarcode()
	{
		return barcode;
	}
	public void setBarcode(String barcode)
	{
		this.barcode = barcode;
	}
	public String getPosition()
	{
		return position;
	}
	public void setPosition(String position)
	{
		this.position = position;
	}
	public String getBill_info_id()
	{
		return bill_info_id;
	}
	public void setBill_info_id(String bill_info_id)
	{
		this.bill_info_id = bill_info_id;
	}
}
