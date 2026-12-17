package com.ciric.thread;

import com.ciric.util.VisitWebService;

import android.os.Handler;

public class RequestThread implements Runnable{//implements Runnable
	private Handler mHandler;
	private String url;//IP和端口
	private String loginInfo;//请求数据
	private String method;//方法名称
	private int what;//标志
	public RequestThread(Handler mHandler, String url, String loginInfo,String method,int what){
		this.mHandler=mHandler;
		this.url=url;
		this.loginInfo=loginInfo;
		this.method=method;
		this.what=what;
	}
	public void run() {
		new VisitWebService(mHandler, url, loginInfo, method,what).CallWebServiceLogin();
//		new VisitWebService(mHandler, url, loginInfo, method,what).CallHttpLogin();
	}
}
