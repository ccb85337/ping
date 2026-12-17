package com.ciric.thread;

import android.os.Handler;

import com.ciric.util.TokenService;
import com.ciric.util.VisitWebService;

public class RequestPostThread implements Runnable{//implements Runnable
    private Handler mHandler;
    private String url;//IP和端口

    private int what;//标志
    public RequestPostThread(Handler mHandler, String url,int what){
        this.mHandler=mHandler;
        this.url=url;
        this.what=what;
    }
    public void run() {
        new TokenService(mHandler, url, what).CallWebServiceLogin();
//		new VisitWebService(mHandler, url, loginInfo, method,what).CallHttpLogin();
    }
}