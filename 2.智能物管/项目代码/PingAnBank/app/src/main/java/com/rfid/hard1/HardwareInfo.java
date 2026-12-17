/**
 * 
 */
package com.rfid.hard1;

/**
 * <p>@author tangjn</p>
 * <p>@date 2016-7-5</p>
 */
public class HardwareInfo
{
	public static String MODEL_NEW = "LC707";
	
	public static String getModel(){
		return android.os.Build.MODEL;
	}
	
	public static boolean isNewHardware(){
		if(getModel().equals(MODEL_NEW)){
			return true;
		}else{
			return false;
		}
	}
}
