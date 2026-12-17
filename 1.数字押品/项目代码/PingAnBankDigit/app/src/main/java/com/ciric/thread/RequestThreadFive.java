/**
 * 
 */
package com.ciric.thread;
import java.io.IOException;
import java.net.URL;
import java.util.ArrayList;

import org.ksoap2.HeaderProperty;
//import org.json.JSONException;
//import org.json.JSONObject;
import org.ksoap2.SoapEnvelope;
import org.ksoap2.serialization.SoapObject;
import org.ksoap2.serialization.SoapSerializationEnvelope;
import org.ksoap2.transport.HttpTransportSE;
import org.ksoap2.transport.HttpsTransportSE;
import org.xmlpull.v1.XmlPullParserException;

import android.content.Context;
import android.content.SharedPreferences;
import android.os.Handler;
import android.os.Message;
import android.util.Log;
/**
 * <p>@author tangjn</p>
 * <p>@date 2017-3-13</p>
 */
public class RequestThreadFive extends Thread
{
	private Handler handler;
	private String method_name;
	private String pwd;
	private String req_xml;
	private String request_key;
	private String result = "NULL";
	private String soapAction;
	private String targetNameSpace;
	private int upOrDown;
	String url;
	private String username;

	public RequestThreadFive(String request_key, String req_xml, String targetNameSpace, String method_name, String url, Handler handler, int upOrDownFlag) {
		this.request_key = request_key;
		this.req_xml = req_xml;
		this.targetNameSpace = targetNameSpace;
		this.method_name = method_name;
		this.url = url;
		this.handler = handler;
		this.upOrDown = upOrDownFlag;
		this.soapAction = String.valueOf(targetNameSpace) + method_name;
	}

	@Override // java.lang.Thread, java.lang.Runnable
	public void run() {
		CallWebServiceLogin();
	}

	public void CallWebServiceLogin() {
		Message msg = new Message();
		msg.what = upOrDown;
		msg.arg1 = 0;
		try {
			String WSDL = "https://" + url + "/consume/stp/emp/rfid-core-digit/znwg/service/MobileServiceFive";
			Log.e("http", WSDL);
			SoapObject soap = new SoapObject(targetNameSpace, method_name);
			Log.e("req_xml", req_xml);
			soap.addProperty(request_key, req_xml);
			SoapSerializationEnvelope envelope = new SoapSerializationEnvelope(100);
			envelope.dotNet = true;
			envelope.bodyOut = soap;
			HttpTransportSE ht = new HttpTransportSE(WSDL, 60000);
			ht.debug = true;
			Log.e("SoapAction", soapAction);
			Log.e("http", WSDL);
			Log.e("soapAction", soapAction);
			ArrayList<HeaderProperty> headerPropertyArrayList = new ArrayList<>();
			headerPropertyArrayList.add(new HeaderProperty("Connection", "close"));
			ht.call(soapAction, envelope, headerPropertyArrayList);
			Log.e("soapObject前", "soapObject前");
			SoapObject object = (SoapObject) envelope.bodyIn;
			Log.e("soapObject后", "soapObject后");
			if (object == null) {
				result = "请确认网络连接是否正常，目标IP地址和端口是否正确，服务是否开启";
				msg.arg1 = -1;
			} else {
				result = object.getProperty(0).toString();
			}
			msg.obj = result;
			Log.e("result—>", result);
		} catch (IOException e) {
			msg.arg1 = -1;
			msg.obj = "请求超时";
			e.printStackTrace();
		} catch (XmlPullParserException e2) {
			msg.arg1 = -1;
			msg.obj = e2.getMessage();
			e2.printStackTrace();
		} catch (Exception e3) {
			msg.arg1 = -1;
			msg.obj = e3.getMessage();
			e3.printStackTrace();
		}
		handler.sendMessage(msg);
	}

//	private String username;
//	private String pwd;
//	String url;
//	private Handler handler;
//	private String result="NULL";
//	private String req_xml;
//	private String targetNameSpace;
//	private String method_name;
//	private String request_key;
//	private String soapAction;
//	private int upOrDown;
//	public RequestThreadFive(String request_key,String req_xml,String targetNameSpace,String method_name, String url, Handler handler,int upOrDownFlag) {
//		request_key = request_key;
//		req_xml = req_xml;
//		targetNameSpace = targetNameSpace;
//		method_name = method_name;
//		url = url;
//		handler = handler;
//		upOrDown = upOrDownFlag;
//		soapAction = targetNameSpace+method_name;
//	}
//
//	@Override
//	public void run() {
//
//		CallWebServiceLogin();
//	}
//
//	public void CallWebServiceLogin() {
//		Message msg = new Message();
//		msg.what = upOrDown;
//		msg.arg1 = 0;
//
//		try {
//			// WSDL文档中的命名空间
//			//String targetNameSpace = "http://tempuri.org/";
//			// WSDL文档中的URL
////			String WSDL = "http://" + url + "/znwg/service/MobileServiceFive";
//			URL u = new URL("https",url,"/consume/stp/emp/rfid-core/znwg/service/MobileServiceFive");//"rsb-stg.pingan.com.cn"
//			SoapObject soap = new SoapObject(targetNameSpace, method_name);
//			Log.e("req_xml", req_xml);
//			soap.addProperty(request_key, req_xml);
//			SoapSerializationEnvelope envelope = new SoapSerializationEnvelope(
//					SoapEnvelope.VER10);
//			envelope.dotNet = true;
//			envelope.bodyOut = soap;
////			HttpTransportSE ht = new HttpTransportSE(WSDL,60000);
//			HttpsTransportSE ht = new HttpsTransportSE(u.getHost(), u.getPort(), u.getFile(), 60000);
//			ht.debug = true;
//			Log.e("SoapAction", soapAction);
//			{
//				ArrayList<HeaderProperty> headerPropertyArrayList = new ArrayList<HeaderProperty>();
//				headerPropertyArrayList.add(new HeaderProperty("Connection", "close"));
//				ht.call(soapAction, envelope, headerPropertyArrayList);
//			}
//			// 获取返回的数据
//			Log.e("soapObject前", "soapObject前");
//			SoapObject object = (SoapObject) envelope.bodyIn;
//			Log.e("soapObject后", "soapObject后");
//			// 获取返回的结果
//			if (object == null) {
//				result = "请确认网络连接是否正常，目标IP地址和端口是否正确，服务是否开启";
//				msg.arg1 = -1;
//			} else {
//				result = object.getProperty(0).toString();
//			}
//			msg.obj = result;
//			Log.e("result—>",result );
//
//		} catch (IOException e) {
//			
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
}

