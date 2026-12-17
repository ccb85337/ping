/**
 * 
 */
package com.ciric.module.piaoju.extend;
import java.io.Serializable;
/**
 * <p>@author tangjn</p>
 * <p>@date 2017-3-14</p>
 */
public class Bill2Detail implements Serializable
	{
		/**
		 * 
		 */
		private static final long serialVersionUID = 1L;
		private String rfid_code;
		private String busi_type;
		private String detail_id;
		private String batch_no;
		private String old_consumer_seq_no;
		private String now_consumer_seq_no;
		private String rgctid;
		private String bill_no;
		private String bill_type;
		private String bill_amount;
		private String remi_dt;
		private String due_dt;
		private String acpt_dt;
		private String remi_name;
		private String remi_acct_no;
		private String remi_bank_no;
		private String remi_bank_name;
		private String payee_name;
		private String payee_acct_no;
		private String payee_bank_no;
		private String payee_bank_name;
		private String acpt_name;
		private String acpt_acct_no;
		private String deal_user_no;
		private String auth_user_no;
		private String acpt_bank_no;
		private String acpt_bank_name;
		private String chargeup_process;
		private String chargeup_check;
		private String image_no;
		public String getRfid_code()
		{
			return rfid_code;
		}
		public void setRfid_code(String rfid_code)
		{
			this.rfid_code = rfid_code;
		}
		public String getBusi_type()
		{
			return busi_type;
		}
		public void setBusi_type(String busi_type)
		{
			this.busi_type = busi_type;
		}
		public String getDetail_id()
		{
			return detail_id;
		}
		public void setDetail_id(String detail_id)
		{
			this.detail_id = detail_id;
		}
		public String getBatch_no()
		{
			return batch_no;
		}
		public void setBatch_no(String batch_no)
		{
			this.batch_no = batch_no;
		}
		public String getOld_consumer_seq_no()
		{
			return old_consumer_seq_no;
		}
		public void setOld_consumer_seq_no(String old_consumer_seq_no)
		{
			this.old_consumer_seq_no = old_consumer_seq_no;
		}
		public String getNow_consumer_seq_no()
		{
			return now_consumer_seq_no;
		}
		public void setNow_consumer_seq_no(String now_consumer_seq_no)
		{
			this.now_consumer_seq_no = now_consumer_seq_no;
		}
		public String getRgctid()
		{
			return rgctid;
		}
		public void setRgctid(String rgctid)
		{
			this.rgctid = rgctid;
		}
		
		public String getBill_no()
		{
			return bill_no;
		}
		public void setBill_no(String bill_no)
		{
			this.bill_no = bill_no;
		}
		public String getBill_type()
		{
			return bill_type;
		}
		public void setBill_type(String bill_type)
		{
			this.bill_type = bill_type;
		}
		public String getBill_amount()
		{
			return bill_amount;
		}
		public void setBill_amount(String bill_amount)
		{
			this.bill_amount = bill_amount;
		}
		public String getRemi_dt()
		{
			return remi_dt;
		}
		public void setRemi_dt(String remi_dt)
		{
			this.remi_dt = remi_dt;
		}
		public String getDue_dt()
		{
			return due_dt;
		}
		public void setDue_dt(String due_dt)
		{
			this.due_dt = due_dt;
		}
		public String getAcpt_dt()
		{
			return acpt_dt;
		}
		public void setAcpt_dt(String acpt_dt)
		{
			this.acpt_dt = acpt_dt;
		}
		public String getRemi_name()
		{
			return remi_name;
		}
		public void setRemi_name(String remi_name)
		{
			this.remi_name = remi_name;
		}
		public String getRemi_acct_no()
		{
			return remi_acct_no;
		}
		public void setRemi_acct_no(String remi_acct_no)
		{
			this.remi_acct_no = remi_acct_no;
		}
		public String getRemi_bank_no()
		{
			return remi_bank_no;
		}
		public void setRemi_bank_no(String remi_bank_no)
		{
			this.remi_bank_no = remi_bank_no;
		}
		public String getRemi_bank_name()
		{
			return remi_bank_name;
		}
		public void setRemi_bank_name(String remi_bank_name)
		{
			this.remi_bank_name = remi_bank_name;
		}
		public String getPayee_name()
		{
			return payee_name;
		}
		public void setPayee_name(String payee_name)
		{
			this.payee_name = payee_name;
		}
		public String getPayee_acct_no()
		{
			return payee_acct_no;
		}
		public void setPayee_acct_no(String payee_acct_no)
		{
			this.payee_acct_no = payee_acct_no;
		}
		public String getPayee_bank_no()
		{
			return payee_bank_no;
		}
		public void setPayee_bank_no(String payee_bank_no)
		{
			this.payee_bank_no = payee_bank_no;
		}
		public String getPayee_bank_name()
		{
			return payee_bank_name;
		}
		public void setPayee_bank_name(String payee_bank_name)
		{
			this.payee_bank_name = payee_bank_name;
		}
		public String getAcpt_name()
		{
			return acpt_name;
		}
		public void setAcpt_name(String acpt_name)
		{
			this.acpt_name = acpt_name;
		}
		public String getAcpt_acct_no()
		{
			return acpt_acct_no;
		}
		public void setAcpt_acct_no(String acpt_acct_no)
		{
			this.acpt_acct_no = acpt_acct_no;
		}
		public String getDeal_user_no()
		{
			return deal_user_no;
		}
		public void setDeal_user_no(String deal_user_no)
		{
			this.deal_user_no = deal_user_no;
		}
		public String getAuth_user_no()
		{
			return auth_user_no;
		}
		public void setAuth_user_no(String auth_user_no)
		{
			this.auth_user_no = auth_user_no;
		}
		public String getAcpt_bank_no()
		{
			return acpt_bank_no;
		}
		public void setAcpt_bank_no(String acpt_bank_no)
		{
			this.acpt_bank_no = acpt_bank_no;
		}
		public String getAcpt_bank_name()
		{
			return acpt_bank_name;
		}
		public void setAcpt_bank_name(String acpt_bank_name)
		{
			this.acpt_bank_name = acpt_bank_name;
		}
		public String getChargeup_process()
		{
			return chargeup_process;
		}
		public void setChargeup_process(String chargeup_process)
		{
			this.chargeup_process = chargeup_process;
		}
		public String getChargeup_check()
		{
			return chargeup_check;
		}
		public void setChargeup_check(String chargeup_check)
		{
			this.chargeup_check = chargeup_check;
		}
		public String getImage_no()
		{
			return image_no;
		}
		public void setImage_no(String image_no)
		{
			this.image_no = image_no;
		}
		
	}

