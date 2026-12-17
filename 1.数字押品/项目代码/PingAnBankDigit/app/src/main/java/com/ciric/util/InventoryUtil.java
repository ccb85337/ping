package com.ciric.util;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.io.UnsupportedEncodingException;

import com.ciric.bean.InventoryPosition;

import android.graphics.drawable.AnimationDrawable;
import android.view.View;
import android.widget.RelativeLayout;
import android.widget.TextView;

public class InventoryUtil {
    public static String SELECT_DATA_UNSCAN ="0";
    public static String SELECT_DATA_SCANED ="1";
	/**
	 * 
	 * @param inputStream
	 * @return
	 */
	public static String getString(InputStream inputStream) {  
	    InputStreamReader inputStreamReader = null;  
	    try {  
	        inputStreamReader = new InputStreamReader(inputStream, "utf8");  
	    } catch (UnsupportedEncodingException e1) {  
	        e1.printStackTrace();  
	    }  
	    BufferedReader reader = new BufferedReader(inputStreamReader);  
	    StringBuffer sb = new StringBuffer("");  
	    String line;  
	    try {  
	        while ((line = reader.readLine()) != null) {  
	            sb.append(line);  
	            sb.append("\n");  
	        }  
	    } catch (IOException e) {  
	        e.printStackTrace();  
	    }  
	    return sb.toString();  
	}  
	public static String getStringGBK(InputStream inputStream) {  
	    InputStreamReader inputStreamReader = null;  
	    try {  
	        inputStreamReader = new InputStreamReader(inputStream, "GBK");  
	    } catch (UnsupportedEncodingException e1) {  
	        e1.printStackTrace();  
	    }  
	    BufferedReader reader = new BufferedReader(inputStreamReader);  
	    StringBuffer sb = new StringBuffer("");  
	    String line;  
	    try {  
	        while ((line = reader.readLine()) != null) {  
	            sb.append(line);  
	            sb.append("\n");  
	        }  
	    } catch (IOException e) {  
	        e.printStackTrace();  
	    }  
	    return sb.toString();  
	}  
	/*******
	 * start
	 */
	public static void startLoadingAnimate(RelativeLayout loadingCon,AnimationDrawable loadingAnimation,View DirectInitLoading,TextView tvinfo,String info){		
		if(loadingCon.getVisibility()==View.GONE){
			loadingCon.setVisibility(View.VISIBLE);
			if(DirectInitLoading.getVisibility() == View.GONE){
				tvinfo.setText(info);
				DirectInitLoading.setVisibility(View.VISIBLE);				
				loadingAnimation.start();
			}
			else{
				if(loadingAnimation!=null){  
				    loadingAnimation.stop();
				    DirectInitLoading.setVisibility(View.GONE);
				}
			}
		}
		else{
			loadingCon.setVisibility(View.GONE);
		}
	}
	
	/*****
	 * stop 
	 */
	public static void stopLoadingAnimate(RelativeLayout loadingCon,AnimationDrawable loadingAnimation,View DirectInitLoading){
		if(loadingAnimation!=null&&loadingAnimation.isRunning()){
			loadingAnimation.stop();//数据返回就停止动画
			DirectInitLoading.setVisibility(View.GONE);//数据返回停止动画后将动画容器隐藏
			loadingCon.setVisibility(View.GONE);//隐藏动画容器
		}
	}
	
	public static boolean isLoadingShowing(RelativeLayout loadingCon,AnimationDrawable loadingAnimation,View DirectInitLoading){
		if(loadingAnimation!=null&&loadingAnimation.isRunning()&&(DirectInitLoading.getVisibility() == View.VISIBLE)&&(loadingCon.getVisibility()==View.VISIBLE)){
			return true;
		}else{
			return false;
		}
	}
	
	/***
	 * 根据相应的值产生选中信息
	 * @return
	 */
	public static String getSelectedInfo(boolean isSelectAll,String position,boolean isShowAll,String state){
		String info="";
		if(isSelectAll){
			info = "全部货架";
		}else{
			info = "货架"+position;
		}
		
		if(isShowAll){
			info += " 的 全部实物";
		}else{
			if(state.equals(SELECT_DATA_UNSCAN)){
				info += " 的 未盘点实物";
			}else if(state.equals(SELECT_DATA_SCANED)){					
				info += " 的 已盘点实物";
			}
		}
		return info;
	}
	
	/**
	 * 获取某个货架标签总数
	 * @param isSelectAll
	 * @param position
	 * @param isShowAll
	 * @param state
	 * @return
	 */
	public static String getSelectTotalSQLCondition(String id,boolean isSelectAll,String position,boolean isShowAll,String state){
		String sqlCondition = " planid= '"+id+"'";
		if(isSelectAll){
			sqlCondition+="";
		}else{
			sqlCondition+=" and sys_position_id = '"+position+"'"; 
		}
		return sqlCondition;
	}
	/***
	 * 根据盘点设置中获取某个货架的扫描或者未扫描总数
	 * @param isSelectAll
	 * @param position
	 * @param isShowAll
	 * @param state
	 * @return
	 */
	public static String getSelectScanSQLCondition(String id,boolean isSelectAll,String position,boolean isShowAll,String state){
		String sqlCondition = " planid= '"+id+"'";
		if(isSelectAll){
			sqlCondition+="";
		}else{
			sqlCondition+=" and sys_position_id = '"+position+"'"; 
		}
		
		if(isShowAll){
			sqlCondition += "";
		}else{
			if(state.equals("0")){
				sqlCondition += " and state='0'";
			}else if(state.equals("1")){
				sqlCondition += " and state='1'";
			}
		}
		return sqlCondition;
	}
	
	/**
	 * 任务标签总数
	 * @return
	 */
	public static String getAllTotalSQLCondition(String id){
		return " planid= '"+id+"'";
	}
	/***
	 * 任务扫描到的总数
	 * @return
	 */
	public static String getAllScanedSQLCondition(String id){
		return " planid= '"+id+"' and state='1'";
	}

	/***
	 * 任务扫描到的总数
	 * @return
	 */
	public static String getAllSpotScanedSQLCondition(String id){
		return " planid= '"+id+"' and state='2'";
	}
}
