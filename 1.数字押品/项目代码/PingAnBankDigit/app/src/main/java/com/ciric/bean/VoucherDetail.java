/**
 * 
 */
package com.ciric.bean;

/**
 * <p>@author tangjn</p>
 * <p>@date 2016-4-20</p>
 */
public class VoucherDetail
{
	//凭证类型
	private String voucherType;
	//凭证数量
	private String quantity;
	//入库时间
	private String in_date;
	//凭证起始号码段
	private String s_number;
	//凭证终止号码段
	private String e_number;
	//凭证名称
	private String voucher_name;
	//盒装规格
	private String lv1_number;
	//箱装规格
	private String lv2_number;
	//是否打印标签
	private String is_print;
	//打印操作人
	private String print_pre;
	//打印时间
	private String print_time;
	//是否作废
	private String is_invalid;
	//作废操作人
	private String invalid_pre;
	//作废时间
	private String invalid_time;
	//凭证代码
	private String voucher_no;
	public String getVoucherType()
	{
		return voucherType;
	}
	public void setVoucherType(String voucherType)
	{
		this.voucherType = voucherType;
	}
	public String getQuantity()
	{
		return quantity;
	}
	public void setQuantity(String quantity)
	{
		this.quantity = quantity;
	}
	public String getIn_date()
	{
		return in_date;
	}
	public void setIn_date(String in_date)
	{
		this.in_date = in_date;
	}
	public String getS_number()
	{
		return s_number;
	}
	public void setS_number(String s_number)
	{
		this.s_number = s_number;
	}
	public String getE_number()
	{
		return e_number;
	}
	public void setE_number(String e_number)
	{
		this.e_number = e_number;
	}
	public String getVoucher_name()
	{
		return voucher_name;
	}
	public void setVoucher_name(String voucher_name)
	{
		this.voucher_name = voucher_name;
	}
	public String getLv1_number()
	{
		return lv1_number;
	}
	public void setLv1_number(String lv1_number)
	{
		this.lv1_number = lv1_number;
	}
	public String getLv2_number()
	{
		return lv2_number;
	}
	public void setLv2_number(String lv2_number)
	{
		this.lv2_number = lv2_number;
	}
	public String getIs_print()
	{
		return is_print;
	}
	public void setIs_print(String is_print)
	{
		this.is_print = is_print;
	}
	public String getPrint_pre()
	{
		return print_pre;
	}
	public void setPrint_pre(String print_pre)
	{
		this.print_pre = print_pre;
	}
	public String getPrint_time()
	{
		return print_time;
	}
	public void setPrint_time(String print_time)
	{
		this.print_time = print_time;
	}
	public String getIs_invalid()
	{
		return is_invalid;
	}
	public void setIs_invalid(String is_invalid)
	{
		this.is_invalid = is_invalid;
	}
	public String getInvalid_pre()
	{
		return invalid_pre;
	}
	public void setInvalid_pre(String invalid_pre)
	{
		this.invalid_pre = invalid_pre;
	}
	public String getInvalid_time()
	{
		return invalid_time;
	}
	public void setInvalid_time(String invalid_time)
	{
		this.invalid_time = invalid_time;
	}
	public String getVoucher_no()
	{
		return voucher_no;
	}
	public void setVoucher_no(String voucher_no)
	{
		this.voucher_no = voucher_no;
	}
	public VoucherDetail()
	{
		super();
	}
	
	
	
	
	
}
