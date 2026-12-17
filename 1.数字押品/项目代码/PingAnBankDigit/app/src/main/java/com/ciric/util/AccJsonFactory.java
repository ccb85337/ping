package com.ciric.util;
import java.util.ArrayList;
import java.util.List;
import com.ciric.bean.AccResult;
import com.ciric.bean.Account;
import com.ciric.bean.AccountDetail;
public class AccJsonFactory {
	/***
	 * 将给定的json字符串解析到账户对象中,一般是在下载请求中用到
	 * @param Json
	 * @return
	 */
	public List<Account> parserJsonToAccount(String json){
		ArrayList<Account> acc_list = new ArrayList<Account>();
		//
		//....
		//
		return acc_list;
	}
	
	public List<AccResult> parserJsonToResult(String json){
		ArrayList<AccResult> result_list = new ArrayList<AccResult>();
		//
		//..
		//
		return result_list;
	}
	
	public List<AccountDetail> parserJsonToDetail(String json){
		ArrayList<AccountDetail> detail_list = new ArrayList<AccountDetail>();
		//
		//..
		//
		return detail_list;
	}
}
