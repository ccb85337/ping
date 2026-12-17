package com.ciric.thread;

import java.io.ByteArrayInputStream;
import java.io.InputStream;

import android.content.Context;
import android.os.Handler;
import android.os.Message;
import android.util.Log;

import com.ciric.bean.InfoDetailBean;
import com.ciric.bean.TransferTaskBean;
import com.ciric.util.ReqInfoDetailParser;

public class GetDetailInfo {
	private Context context;
	private String tag_id;
	//private RequestThread request;
	private Handler handler;
	private Handler handlerThis;
	private String IP;
	private boolean isGetDate = false;
	private InfoDetailBean infobean  = new InfoDetailBean();
	public GetDetailInfo(Context mycontext,Handler myhandler ,String mytag_id,String ip){
		this.context = mycontext;
		this.tag_id = mytag_id;
		this.handler = myhandler;
		this.IP = ip;
		handlerThis = new Handler(){
			@Override
			public void handleMessage(Message msg) {
				// TODO 自动生成的方法存根
				super.handleMessage(msg);
				if(msg.what==0x234){
					//infobean = new InfoDetailBean("","请求失败","请求失败","请求失败","请求失败","请求失败");
					String response_infodetal_xml = msg.obj.toString();
					Log.e("response_infodetal_xml_hello", response_infodetal_xml);
					ReqInfoDetailParser detailInfo_parser =new ReqInfoDetailParser(context);
					InputStream detail_is = new   ByteArrayInputStream(response_infodetal_xml.getBytes());
					if(response_infodetal_xml.length()>38){
						try {
							infobean = detailInfo_parser.parse(detail_is);
							isGetDate=true;
							Log.e("retValue", infobean.getRetvalue());
							
						} catch (Exception e) {
							// TODO 自动生成的 catch 块
							e.printStackTrace();
						}
					}else{
						infobean = new InfoDetailBean("error","error","error","error","error","error");
					}
					//Log.e("bf", "2");
					Message mymsg = new Message();
					mymsg.what = 0x113;
					mymsg.obj = infobean;
					handler.sendMessage(mymsg);
				}
			}			
		};
				
	}
	
	public void getDetailInfo(){
		//XML解析
		ReqInfoDetailParser detailInfo_parser =new ReqInfoDetailParser(context);
		try {
			//生成XML请求
			String req_detailinfo_xml = detailInfo_parser.serialize_req_detailInfo(tag_id);
			Log.e("详情请求xml", req_detailinfo_xml);
			//Log.e("detailInfo_req", req_detailinfo_xml);
			RequestThreads request = new RequestThreads(
					"inXml",
					req_detailinfo_xml,
					"http://com/znwg/server/mobile/MobileService/",
					"findPawnInfoByCode",
					IP,
					handlerThis,
					0x234);
			request.start();
		} catch (Exception e) {
			// TODO 自动生成的 catch 块
			e.printStackTrace();
		}
		
		//return infobean;
	}
}
