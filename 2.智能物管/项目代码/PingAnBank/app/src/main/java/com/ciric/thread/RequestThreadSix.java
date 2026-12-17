/**
 * 
 */
package com.ciric.thread;

/**
 * <p>@author tangjn</p>
 * <p>@date 2017-6-26</p>
 */
import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStreamWriter;
import java.net.HttpURLConnection;
import java.net.URL;
import java.util.ArrayList;

import android.os.Handler;
import android.os.Message;
import android.util.Log;

import com.alibaba.fastjson.JSON;
import com.ciric.bean.ResponseBean;
import com.ciric.http.StreamTool;

import org.ksoap2.HeaderProperty;
import org.ksoap2.SoapEnvelope;
import org.ksoap2.serialization.SoapObject;
import org.ksoap2.serialization.SoapSerializationEnvelope;
import org.ksoap2.transport.HttpsTransportSE;
import org.xmlpull.v1.XmlPullParserException;

public class RequestThreadSix extends Thread
{
//	private Handler handler;
//	private String method_name;
//	private String pwd;
//	private String req_xml;
//	private String request_key;
//	private String result = "NULL";
//	private String soapAction;
//	private String targetNameSpace;
//	private int upOrDown;
//	private String url;
//
//	public RequestThreadSix(String request_key, String req_xml, String targetNameSpace, String method_name, String url, Handler handler, int upOrDownFlag) {
//		this.request_key = request_key;
//		this.req_xml = req_xml;
//		this.targetNameSpace = targetNameSpace;
//		this.method_name = method_name;
//		this.url = url;
//		this.handler = handler;
//		this.upOrDown = upOrDownFlag;
//		soapAction = targetNameSpace + method_name;
//	}
//
//	@Override // java.lang.Thread, java.lang.Runnable
//	public void run() {
//		CallWebServiceLogin();
//	}
//
//	public void CallWebServiceLogin() {
////		RequestData requestData = new RequestData(this);
////		requestData.setUrl("https://" + url + "/consume/stp/emp/rfid-core-digit/znwg/service/MobileServiceSix/" + method_name);
////		requestData.post(req_xml);
////		Log.e("httpsLog","https://" + url + "/consume/stp/emp/rfid-core-digit/znwg/service/MobileServiceSix/" + method_name);
////		Log.e("httpsLog",req_xml);
//
//
//		Message msg = new Message();
//		msg.what = upOrDown;
//		msg.arg1 = 0;
//
//		try {
//			String html;
//			String urldizhi="https://" + url + "/consume/stp/emp/rfid-core-digit/znwg/service/MobileServiceSix/" + method_name; //请求地址
//			Log.e("httpsLog",req_xml);
//			Log.e("httpsLog",urldizhi);
//			URL url=new URL(urldizhi);
//			HttpURLConnection conn = (HttpURLConnection) url.openConnection();
//			conn.setConnectTimeout(50000);//超时时间
//			conn.setRequestMethod("POST");
//			conn.setDoOutput(true);
//			conn.setRequestProperty("Content-Type", "application/json");
//			OutputStreamWriter out = new OutputStreamWriter(conn.getOutputStream());
//			out.write(req_xml);
//			out.flush();
//			out.close();
//
//			InputStream inputStream=conn.getInputStream();
//			byte[] data= StreamTool.read(inputStream);
//			html = new String(data, "utf-8");
//
//			ResponseBean responseBean = JSON.parseObject(html, ResponseBean.class);
//			if (responseBean.getCode() != null){
//				if (!responseBean.getCode().equals("000")) {
//					result = responseBean.getMsg();
//					msg.arg1 = -1;
//				} else {
//					result = html;
//				}
//			}else if (responseBean.getRetvalue() != null){
//				if (!responseBean.getRetvalue().equals("000")) {
//					result = responseBean.getMsg();
//					msg.arg1 = -1;
//				} else {
//					result = html;
//				}
//			}
//			msg.obj = result;
//			Log.e("httpsLog",result);
//		} catch (IOException e) {
//			msg.arg1 = -1;
//			msg.obj = "网络异常";
//			e.printStackTrace();
//		} catch (XmlPullParserException e) {
//			msg.arg1 = -1;
//			msg.obj = "解析出错";
//			e.printStackTrace();
//		}catch (Exception e){
//			msg.arg1 = -1;
//			msg.obj = e.getMessage();
//			e.printStackTrace();
//		}
//		handler.sendMessage(msg);
//	}
//
////		Message msg = new Message();
////		msg.what = upOrDown;
////		msg.arg1 = 0;
////		try {
////			String WSDL = "https://" + url + "/consume/stp/emp/rfid-core-digit/znwg/service/MobileServiceSix";
////			Log.e("http", WSDL);
////			SoapObject soap = new SoapObject(targetNameSpace, method_name);
////			Log.e("req_xml", req_xml);
////			soap.addProperty(request_key, req_xml);
////			SoapSerializationEnvelope envelope = new SoapSerializationEnvelope(SoapEnvelope.VER10);
////			envelope.dotNet = true;
////			envelope.bodyOut = soap;
////			HttpTransportSE ht = new HttpTransportSE(WSDL, 60000);
////			ht.debug = true;
////			Log.e("SoapAction", soapAction);
////			Log.e("http", WSDL);
////			Log.e("soapAction", soapAction);
////			ArrayList<HeaderProperty> headerPropertyArrayList = new ArrayList<>();
////			headerPropertyArrayList.add(new HeaderProperty("Connection", "close"));
////			ht.call(soapAction, envelope, headerPropertyArrayList);
////			Log.e("soapObject前", "soapObject前");
////			SoapObject object = (SoapObject) envelope.bodyIn;
////			Log.e("soapObject后", "soapObject后");
////			if (object == null) {
////				result = "请确认网络连接是否正常，目标IP地址和端口是否正确，服务是否开启";
////				msg.arg1 = -1;
////			} else {
////				result = object.getProperty(0).toString();
////			}
////			msg.obj = result;
////			Log.e("result—>", result);
////
////
////		} catch (IOException e) {
////			msg.arg1 = -1;
////			msg.obj = "请求超时";
////			e.printStackTrace();
////		} catch (XmlPullParserException e2) {
////			msg.arg1 = -1;
////			msg.obj = e2.getMessage();
////			e2.printStackTrace();
////		} catch (Exception e3) {
////			msg.arg1 = -1;
////			msg.obj = e3.getMessage();
////			e3.printStackTrace();
////		}
////		handler.sendMessage(msg);
////	}
//
//	@Override
//	public void onSuccess(String response) {
//		Log.e("httpsLog",response);
//	}
//
//	@Override
//	public void onFail(IOException e) {
//		Log.e("httpsLog",e.toString());
//	}
//
////	private String url;
////	private Handler handler;
////	private String result="NULL";
////	private String req_xml;
////	private String targetNameSpace;
////	private String method_name;
////	private String request_key;
////	private String soapAction;
////	private int upOrDown;
////	public RequestThreadSix(String request_key,String req_xml,String targetNameSpace,String method_name, String url, Handler handler,int upOrDownFlag) {
////		request_key = request_key;
////		req_xml = req_xml;
////		targetNameSpace = targetNameSpace;
////		method_name = method_name;
////		url = url;
////		handler = handler;
////		upOrDown = upOrDownFlag;
////		soapAction = targetNameSpace+method_name;
////	}
////
////	@Override
////	public void run() {
////
////		CallWebServiceLogin();
////	}
////
////	public void CallWebServiceLogin() {
////		Message msg = new Message();
////		msg.what = upOrDown;
////		msg.arg1 = 0;
////
////		try {
////			// WSDL文档中的命名空间
////			//String targetNameSpace = "http://tempuri.org/";
////			// WSDL文档中的URL
//////			String WSDL = "http://" + url + "/znwg/service/MobileServiceSix";
//////			Log.e("http", WSDL);
////			URL u = new URL("https",url,"/consume/stp/emp/rfid-core/znwg/service/MobileServiceSix");//"rsb-stg.pingan.com.cn"
////			SoapObject soap = new SoapObject(targetNameSpace, method_name);
////			Log.e("req_xml", req_xml);
////			soap.addProperty(request_key, req_xml);
////			SoapSerializationEnvelope envelope = new SoapSerializationEnvelope(SoapEnvelope.VER10);
////			envelope.dotNet = true;
////			envelope.bodyOut = soap;
////			// 创建基于JavaSE的Http传输层对象
//////			HttpTransportSE ht = new HttpTransportSE(WSDL,60000);
////			HttpsTransportSE ht = new HttpsTransportSE(u.getHost(), u.getPort(), u.getFile(), 60000);
////			ht.debug = true;
////			{
////				ArrayList<HeaderProperty> headerPropertyArrayList = new ArrayList<HeaderProperty>();
////				headerPropertyArrayList.add(new HeaderProperty("Connection", "close"));
////				ht.call(soapAction, envelope, headerPropertyArrayList);
////			}
////			// 获取返回的数据
////			SoapObject object = (SoapObject) envelope.bodyIn;
////			// 获取返回的结果
////			if (object == null) {
////				result = "请确认网络连接是否正常，目标IP地址和端口是否正确，服务是否开启";
////				msg.arg1 = -1;
////			} else {
////				result = object.getProperty(0).toString();
////			}
////			msg.obj = result;
////			Log.e("result—>",result );
////
////		} catch (IOException e) {
////
////			msg.arg1 = -1;
////			msg.obj = "网络异常";
////			e.printStackTrace();
////		} catch (XmlPullParserException e) {
////			msg.arg1 = -1;
////			msg.obj = "解析出错";
////			e.printStackTrace();
////		}catch (Exception e){
////			msg.arg1 = -1;
////			msg.obj = e.getMessage();
////			e.printStackTrace();
////		}
////		handler.sendMessage(msg);
////	}

	private String url;
	private Handler handler;
	private String result="NULL";
	private String req_xml;
	private String targetNameSpace;
	private String method_name;
	private String request_key;
	private String soapAction;
	private int upOrDown;
	public RequestThreadSix(String request_key,String req_xml,String targetNameSpace,String method_name, String url, Handler handler,int upOrDownFlag) {
		this.request_key = request_key;
		this.req_xml = req_xml;
		this.targetNameSpace = targetNameSpace;
		this.method_name = method_name;
		this.url = url;
		this.handler = handler;
		this.upOrDown = upOrDownFlag;
		soapAction = targetNameSpace+method_name;
	}

	@Override
	public void run() {

		CallWebServiceLogin();
	}

	public void CallWebServiceLogin() {
		Message msg = new Message();
		msg.what = upOrDown;
		msg.arg1 = 0;

		try {
			// WSDL文档中的命名空间
			//String targetNameSpace = "http://tempuri.org/";
			// WSDL文档中的URL
//			String WSDL = "http://" + url + "/znwg/service/MobileServiceSix";
//			Log.e("http", WSDL);
			URL u = new URL("https",url,"/consume/stp/emp/rfid-core/znwg/service/MobileServiceSix");//"rsb-stg.pingan.com.cn"
			SoapObject soap = new SoapObject(targetNameSpace, method_name);
			Log.e("req_xml", req_xml);
			soap.addProperty(request_key, req_xml);
			SoapSerializationEnvelope envelope = new SoapSerializationEnvelope(SoapEnvelope.VER10);
			envelope.dotNet = true;
			envelope.bodyOut = soap;
			// 创建基于JavaSE的Http传输层对象
//			HttpTransportSE ht = new HttpTransportSE(WSDL,60000);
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
			Log.e("result—>",result );

		} catch (IOException e) {

			msg.arg1 = -1;
			msg.obj = "网络异常";
			e.printStackTrace();
		} catch (XmlPullParserException e) {
			msg.arg1 = -1;
			msg.obj = "解析出错";
			e.printStackTrace();
		}catch (Exception e){
			msg.arg1 = -1;
			msg.obj = e.getMessage();
			e.printStackTrace();
		}
		handler.sendMessage(msg);
	}
}




