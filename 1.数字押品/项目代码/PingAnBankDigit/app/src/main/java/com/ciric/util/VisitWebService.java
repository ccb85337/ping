package com.ciric.util;

import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStreamWriter;
import java.net.HttpURLConnection;
import java.net.URL;
import org.xmlpull.v1.XmlPullParserException;
import android.os.Handler;
import android.os.Message;
import com.alibaba.fastjson.JSON;
import com.ciric.bean.ResponseBean;
import com.ciric.http.StreamTool;

public class VisitWebService{
	private String loginInfo;
	private Handler mHandler;
	private String method;
	private String result;
	private String url;
	private int what;

	public VisitWebService(Handler mHandler, String url, String loginInfo, String method, int what) {
		this.mHandler = mHandler;
		this.url = url;
		this.loginInfo = loginInfo;
		this.method = method;
		this.what = what;
	}

	public void CallWebServiceLogin() {
		Message msg = new Message();
		msg.what = what;
		msg.arg1 = 0;

		try {
			String html;
			String urldizhi="https://" + url + "/consume/stp/emp/rfid-core-digit/znwg/service/MobileService/" + method; //请求地址
			URL url=new URL(urldizhi);
			HttpURLConnection conn = (HttpURLConnection) url.openConnection();
			conn.setConnectTimeout(50000);//超时时间
			conn.setRequestMethod("POST");
			conn.setDoOutput(true);
			conn.setRequestProperty("Content-Type", "application/json");
			OutputStreamWriter out = new OutputStreamWriter(conn.getOutputStream());
			out.write(loginInfo);
			out.flush();
			out.close();

			InputStream inputStream=conn.getInputStream();
			byte[] data= StreamTool.read(inputStream);
			html = new String(data, "utf-8");

			ResponseBean responseBean = JSON.parseObject(html, ResponseBean.class);
			if (!responseBean.getCode().equals("200")) {
				result = responseBean.getMsg();
				msg.arg1 = -1;
			} else {
				result = responseBean.getData();
			}
			msg.obj = result;
		} catch (IOException e) {
			msg.arg1 = -1;
			e.printStackTrace();
			msg.obj = e;
		} catch (XmlPullParserException e2) {
			msg.arg1 = -1;
			msg.obj = e2.getMessage();
		} catch (Exception e3) {
			msg.arg1 = -1;
			msg.obj = e3.getMessage();
		}
		mHandler.sendMessage(msg);
	}
}
