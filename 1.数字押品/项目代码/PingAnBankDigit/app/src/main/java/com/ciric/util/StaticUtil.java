package com.ciric.util;

import java.io.Serializable;

public class StaticUtil implements Serializable{
	/**
	 * 
	 */
	private static final long serialVersionUID = 1L;
	//入库
	public static String ACCOUNTINPUT="01";
	//变更入库
	public static String ACCOUNTINPUTCHANGE="02";
	//调阅归还
	public static String ACCOUNTRETURN="04";
	//移交出库
	public static String ACCOUNTOUTPUT="06";
	//调阅借出
	public static String ACCOUNTBORROW="03";
	
	//销户归档
	public static String ACCDESTROY="05";
	
	
	public static String ACCOUNTTYPE_ZHZL="账户资料";
	public static String ACCOUNTTYPE_YJK="印鉴卡";
	public static String ACCOUNTTYPE_GDYP="个贷押品";
	public static String ACCOUNTTYPE_PZ="凭证";
	public static String ACCOUNTTYPE_PJ="票据";
	public static String ACCOUNTTYPE_PJ2="商票银票";
	public static String ACCOUNTTYPE_PL="公贷";
	//IP地址
	public static String HTTPHEAD="http://";
	public static String HTTPPATH="/znwg/server/Servlet";
	
	//权限
	public static String GEDAI="个贷管理";
	public static String ZHANGHUZILIAO="账户资料管理";
	public static String YINJIANKA="印鉴卡管理";
	public static String PINGZHENG="凭证管理";
	public static String PIAOJU = "票据管理";
	public static String PIAOJU2 = "票据管理2";
	public static String PUBLICLOAN = "公贷管理";

	public static String YPTZ = "押品台账";

	//操作名称
	public static String TYPEIN="开户入库";
	public static String TYPEINCHANGE="变更入库";
	public static String TYPERETURN="调阅归还";
	public static String TYPEBORROW="调阅借出";
	public static String TYPEOUT="移交出库";
	public static String TYPEDES="销户归档";
	
	//票据操作类型代码optype
	public static String OPTYPEBILLINPUT = "01";
	public static String OPTYPEBILLOUT = "02";
	public static String OPTYPEBILLADD = "03";
	
	//票据操作类型定义optype def
	public static String OPTYPEBILLINPUT_NAME = "入库";
	public static String OPTYPEBILLOUT_NAME = "出库";
	public static String OPTYPEBILLADD_NAME = "资料补充";
	
}
