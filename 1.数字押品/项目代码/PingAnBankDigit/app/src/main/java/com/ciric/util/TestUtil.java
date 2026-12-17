package com.ciric.util;

import java.util.ArrayList;

import android.content.Context;
import android.util.Log;

import com.alibaba.fastjson.JSON;
import com.ciric.bean.AccApplyForTest;
import com.ciric.bean.AccDownloadForTest;
import com.ciric.bean.AccPawnsForTest;

public class TestUtil {
	public static String[] tags = {
		"090007020220141105010",
		"090007020220141106022",
		"090007020220141106021",
		"090007020220141105011",
		"090007020220141106023",
		"090007020220141106024",
		"090007020220141105013",
		"090007020220141106027",
		
		"090007020220141106028",
		"090007020220141105015",
		"090007020220141106031",
		"090007020220141106032",
		"090007020220141105010",
		"090007020220141105017",
		"090007020220141106035",
		"090007020220141106036",
		"090007020220141105019",
		"090007020220141106039",
		//1开头是一些无用数据
		"190007020220141105010",
		"190007020220141106022",
		"190007020220141106021",
		"190007020220141105011",
		"190007020220141106023",
		"190007020220141106024",
		"190007020220141105013",
		"190007020220141106027",
		"190007020220141106028",
		"190007020220141105015",
		"190007020220141106031",
		"190007020220141106032",
		"190007020220141105010",
		"190007020220141105017",
		"190007020220141106035",
		"190007020220141106036",
		"190007020220141105019",
		"190007020220141106039",
		
		"090007020220141106040",
		"090007020220141105021",
		"090007020220141105043",};
	/****
	 * 出库与借出模拟数据
	 */
	
	public static String[] tags_out_zhzl = {
//		"090007020220141105019",
//		"090007020220141106039",
		"090203000220150721003",
		"090203000220150721002",
		"081003000320150720005",
		"081003000320150720004",
		"081003000320150720003",
		"081003000320150720002"
	};
	public static String[] tags_borrow_zhzl = {
		"090007020220141106035",
		"090007020220141106036",	
	};
	public static String[] tags_out_yjk = {
		"090007020220141105010",
		"090007020220141105017",
	};
	public static String[] tags_borrow_yjk = {
		"190007020220141106031",
		"190007020220141106032"
	};
	/***********
	 * 入库与归还
	 */
	public static String[] tags_in_zhzl = {
//		"090007020220141106028",
//		"090007020220141105015",
		"090007020220070613008",
		"090007020220070613009",
		"090007020220070613006",
		"090204000120150717001",
		"090204000220150717001",
		"090204000120150717002"
	};
	
	public static String[] tags_in_change_zhzl = {
		"090007020220080307001",
		"090007020220060521001",
	};
	
	public static String[] tags_return_zhzl = {
		"090007020220141105013",
		"090007020220141106027",
	};
	public static String[] tags_in_yjk = {
		"090007020220141106023",
		"090007020220141106024",
	};
	public static String[] tags_return_yjk = {
		"090007020220141105021",
		"090007020220141105043",
	};
	/********
	 * 销户归档目标集合
	 */
	public static String[] des_target_1	=	{
		"090204000120150716001",
		"090204000220150716002",
	};
	public static String[] des_target_2	=	{
		"090007020220100701029",
		"090007020220141105011",
	};
	/****
	 *	销户归档
	 */
	public static String[] des	=	{
		"090204000120150716002",
		"090204000220150716001",
	};
//	public static String OUT_ZHZL="账户资料";
//	public static String BRO_ZHZL="tags_out_zhzl";
//	public static String OUT_YJK="tags_out_zhzl";
//	public static String BRO_YJK="tags_out_zhzl";
	
	
	/**************************************
	 * 测试使用数据
	 */
	//模拟入库申请的数据
	public static String applysJSON(Context mContext,String[] tags,String applyid1,String applyid2,String applytype,String type,String accno,String accname){
		ArrayList<AccApplyForTest> applys = new ArrayList<AccApplyForTest>();
		ArrayList<AccPawnsForTest> pawns = new ArrayList<AccPawnsForTest>();
		ArrayList<AccPawnsForTest> pawns1 = new ArrayList<AccPawnsForTest>();
				
		for(int i=0;i<tags.length;i++){
			AccPawnsForTest accPawns = new AccPawnsForTest();
			accPawns.setAcc_name(accname);
			accPawns.setAcc_no(accno);
			accPawns.setPosition("");
			accPawns.setRfid_code(tags[i]);
			accPawns.setTarget_pawn(null);

			if(i<1){
				pawns.add(accPawns);
			}else{
				pawns1.add(accPawns);
			}
		}
		Tools.writeLog(mContext, "pawns"+JSON.toJSONStringWithDateFormat(pawns, "yyyy-MM-dd HH:mm:ss")+"\r\n");
		Tools.writeLog(mContext, "pawns1"+JSON.toJSONStringWithDateFormat(pawns1, "yyyy-MM-dd HH:mm:ss")+"\r\n");
		AccApplyForTest accApply = new AccApplyForTest();
		accApply.setApply_id(applyid1);
		accApply.setApply_type(applytype);
		accApply.setType(type);
		accApply.setPawns(pawns);
			
		applys.add(accApply);
			
		AccApplyForTest accApply2 = new AccApplyForTest();
		accApply2.setApply_id(applyid2);
		accApply2.setApply_type(applytype);
		accApply2.setType(type);
		accApply2.setPawns(pawns1);
			
		applys.add(accApply2);
			
		AccDownloadForTest accDownload = new AccDownloadForTest();
		accDownload.setRetvalue("000");
		accDownload.setTrantime("2015-06-19 12:12:12");
		accDownload.setMsg("请求成功!");
		accDownload.setApplys(applys);
			
		String mjson = JSON.toJSONStringWithDateFormat(accDownload, "yyyy-MM-dd HH:mm:ss");	
		Log.e("download",mjson);
		System.out.println(mjson);
		Tools.writeLog(mContext, mjson+"\r\n");
		return mjson;
	}
	
	public static String applysJSONDes(Context mContext,String[] tags,String[] target1,String[] target2,String applyid1,String applyid2,String applytype,String type,String accno,String accname){
		ArrayList<AccApplyForTest> applys = new ArrayList<AccApplyForTest>();
		ArrayList<AccPawnsForTest> pawns = new ArrayList<AccPawnsForTest>();
		ArrayList<AccPawnsForTest> pawns1 = new ArrayList<AccPawnsForTest>();
				
		for(int i=0;i<tags.length;i++){
			AccPawnsForTest accPawns = new AccPawnsForTest();
			accPawns.setAcc_name(accname);
			accPawns.setAcc_no(accno);
			accPawns.setPosition("");
			accPawns.setRfid_code(tags[i]);
			accPawns.setTarget_pawn(null);

			if(i<1){
				
				ArrayList<AccPawnsForTest> target_list = new ArrayList<AccPawnsForTest>();
				for(int m=0;m<target1.length;m++){
					AccPawnsForTest target = new AccPawnsForTest();
					target.setAcc_name(accname);
					target.setAcc_no(accno);
					target.setRfid_code(target1[m]);
					target.setPosition("010203");
					target_list.add(target);
					accPawns.setTarget_pawn(target_list);
					
				}
				pawns.add(accPawns);
			}else{
				ArrayList<AccPawnsForTest> target_list = new ArrayList<AccPawnsForTest>();
				for(int n=0;n<target2.length;n++){
					AccPawnsForTest target = new AccPawnsForTest();
					target.setAcc_name(accname);
					target.setAcc_no(accno);
					target.setRfid_code(target2[n]);
					target.setPosition("080706");
					target_list.add(target);
					accPawns.setTarget_pawn(target_list);
//					pawns.add(accPawns);
					
				}
				pawns1.add(accPawns);
				
			}
		}
		Tools.writeLog(mContext, "pawns"+JSON.toJSONStringWithDateFormat(pawns, "yyyy-MM-dd HH:mm:ss")+"\r\n");
		Tools.writeLog(mContext, "pawns1"+JSON.toJSONStringWithDateFormat(pawns1, "yyyy-MM-dd HH:mm:ss")+"\r\n");
		AccApplyForTest accApply = new AccApplyForTest();
		accApply.setApply_id(applyid1);
		accApply.setApply_type(applytype);
		accApply.setType(type);
		accApply.setPawns(pawns);
			
		applys.add(accApply);
			
		AccApplyForTest accApply2 = new AccApplyForTest();
		accApply2.setApply_id(applyid2);
		accApply2.setApply_type(applytype);
		accApply2.setType(type);
		accApply2.setPawns(pawns1);
			
		applys.add(accApply2);
			
		AccDownloadForTest accDownload = new AccDownloadForTest();
		accDownload.setRetvalue("000");
		accDownload.setTrantime("2015-06-19 12:12:12");
		accDownload.setMsg("请求成功!");
		accDownload.setApplys(applys);
			
		String mjson = JSON.toJSONStringWithDateFormat(accDownload, "yyyy-MM-dd HH:mm:ss");	
		Log.e("download",mjson);
		System.out.println(mjson);
		Tools.writeLog(mContext, mjson+"\r\n");
		return mjson;
	}
	
}
