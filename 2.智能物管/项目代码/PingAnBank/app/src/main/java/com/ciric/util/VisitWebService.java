package com.ciric.util;

import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStreamWriter;
import java.net.HttpURLConnection;
import java.net.URL;
import java.util.ArrayList;

import org.ksoap2.HeaderProperty;
import org.ksoap2.SoapEnvelope;
import org.ksoap2.serialization.SoapObject;
import org.ksoap2.serialization.SoapSerializationEnvelope;
import org.ksoap2.transport.HttpsTransportSE;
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

//	public void CallWebServiceLogin() {
//		Message msg = new Message();
//		msg.what = what;
//		msg.arg1 = 0;
//
//		try {
//			String html;
//			String urldizhi="https://" + url + "/consume/stp/emp/rfid-core/znwg/service/MobileService/" + method; //请求地址
//			URL url=new URL(urldizhi);
//			HttpURLConnection conn = (HttpURLConnection) url.openConnection();
//			conn.setConnectTimeout(50000);//超时时间
//			conn.setRequestMethod("POST");
//			conn.setDoOutput(true);
//			conn.setRequestProperty("Content-Type", "application/json");
//			OutputStreamWriter out = new OutputStreamWriter(conn.getOutputStream());
//			out.write(loginInfo);
//			out.flush();
//			out.close();
//
//			InputStream inputStream=conn.getInputStream();
//			byte[] data= StreamTool.read(inputStream);
//			html = new String(data, "utf-8");
//
//			ResponseBean responseBean = JSON.parseObject(html, ResponseBean.class);
//			if (!responseBean.getCode().equals("200")) {
//				result = responseBean.getMsg();
//				msg.arg1 = -1;
//			} else {
//				result = responseBean.getData();
//			}
//			msg.obj = result;
//		} catch (IOException e) {
//			msg.arg1 = -1;
//			e.printStackTrace();
//			msg.obj = e;
//		} catch (XmlPullParserException e2) {
//			msg.arg1 = -1;
//			msg.obj = e2.getMessage();
//		} catch (Exception e3) {
//			msg.arg1 = -1;
//			msg.obj = e3.getMessage();
//		}
//		mHandler.sendMessage(msg);
//	}

	public void CallWebServiceLogin() {
		Message msg = new Message();
		msg.what = what;
		msg.arg1 = 0;
		try {
			// WSDL文档中的命名空间,平安测试
			String targetNameSpace = "http://com/znwg/server/mobile/MobileService";
			//WSDL,平安银行测试,url = 10.14.22.211:80
//			String WSDL = "http://" + url + "/znwg/service/MobileService";
			URL u = new URL("https",url,"/consume/stp/emp/rfid-core/znwg/service/MobileService");//"rsb-stg.pingan.com.cn"
			// soap1.1版本中该soap要求的Action
			String soapAction = "http://com/znwg/server/mobile/MobileService/"+method;

			SoapObject soap = new SoapObject(targetNameSpace, method);
			soap.addProperty("loginRequest", loginInfo.toString());
			SoapSerializationEnvelope envelope = new SoapSerializationEnvelope(SoapEnvelope.VER10);
			envelope.dotNet = true;
			envelope.bodyOut = soap;
//			HttpTransportSE ht = new HttpTransportSE(WSDL,60000);//需改成HttpTransportSE
			HttpsTransportSE ht = new HttpsTransportSE(u.getHost(), u.getPort(), u.getFile(), 60000);
			ht.debug = true;
			{
				ArrayList<HeaderProperty> headerPropertyArrayList = new ArrayList<HeaderProperty>();
				headerPropertyArrayList.add(new HeaderProperty("Connection", "close"));
				ht.call(soapAction, envelope, headerPropertyArrayList);
			}
			// 获取返回的数据
			SoapObject object = (SoapObject) envelope.bodyIn;
			// 获取返回的结果
			if (object == null) {
				result = "请确认网络连接是否正常，目标IP地址和端口是否正确，服务是否开启";
				msg.arg1 = -1;
			} else {
				result = object.getProperty(0).toString();
			}
			msg.obj = result;
		} catch (IOException e) {
			msg.arg1 = -1;
			e.printStackTrace();
			msg.obj = "网络不畅,请检查网络!";
		} catch (XmlPullParserException e) {
			msg.arg1 = -1;
			msg.obj = e.getMessage();
		}catch (Exception e){
			msg.arg1 = -1;
			msg.obj = e.getMessage();
		}
		mHandler.sendMessage(msg);
	}
}
