/**
 * 
 */
package com.ciric.util;
import android.app.Activity;
import android.content.Context;
import android.view.inputmethod.InputMethodManager;

/**
 * <p>@author tangjn</p>
 * <p>@date 2016-4-11</p>
 */
public class InputUtil
{
	public static void hideSoftInput(Context ctx,Activity at){
		
		InputMethodManager imm = (InputMethodManager)ctx.getSystemService(Context.INPUT_METHOD_SERVICE); 
		if (imm.isActive()) {
			//imm.toggleSoftInput(InputMethodManager.SHOW_IMPLICIT, InputMethodManager.HIDE_NOT_ALWAYS);
			imm.hideSoftInputFromWindow(at.getCurrentFocus().getWindowToken(), InputMethodManager.HIDE_NOT_ALWAYS);
		}
	}
}
