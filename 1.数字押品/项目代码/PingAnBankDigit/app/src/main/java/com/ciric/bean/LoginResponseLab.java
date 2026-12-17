package com.ciric.bean;

import android.content.Context;

public class LoginResponseLab {
	private static LoginResponseLab sLoginResponseLab;
	private Context mContext;
	private LoginResponse loginResponse;
	private LoginResponseLab(Context appContext){
		mContext = appContext;
	}
	
	public static LoginResponseLab get(Context c){
		if(sLoginResponseLab==null){
			sLoginResponseLab = new LoginResponseLab(c.getApplicationContext());
		}return sLoginResponseLab;
	}

	public LoginResponse getLoginResponse() {
		return loginResponse;
	}

	public void setLoginResponse(LoginResponse loginResponse) {
		this.loginResponse = loginResponse;
	}
	
	
	
}
