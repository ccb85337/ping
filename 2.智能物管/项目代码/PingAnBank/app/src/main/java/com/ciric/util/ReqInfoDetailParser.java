package com.ciric.util;

import java.io.InputStream;
import java.io.StringWriter;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import javax.xml.parsers.SAXParser;
import javax.xml.parsers.SAXParserFactory;
import javax.xml.transform.OutputKeys;
import javax.xml.transform.Result;
import javax.xml.transform.Transformer;
import javax.xml.transform.TransformerFactory;
import javax.xml.transform.sax.SAXTransformerFactory;
import javax.xml.transform.sax.TransformerHandler;
import javax.xml.transform.stream.StreamResult;
import org.xml.sax.Attributes;
import org.xml.sax.SAXException;
import org.xml.sax.helpers.DefaultHandler;

//import com.ciric.bean.CheckPlanUpload;
import com.ciric.bean.InfoDetailBean;
import com.ciric.bean.InputUpLoadRequest;
import com.ciric.bean.LoginResponse;
import com.ciric.bean.LoginResponseLab;
//import com.ciric.bean.TransferUploadBean;
import com.ciric.db.DBFactory;

import android.annotation.SuppressLint;
import android.content.Context;
import android.util.Log;
import android.widget.Toast;
//
//import com.ciric.bean.CheckBean;
//import com.ciric.bean.InputBean;
//import com.ciric.bean.InputDownLoadRequest;
//import com.ciric.bean.InputUpLoadRequest;
//import com.ciric.db.DBFactory;

public class ReqInfoDetailParser  {
	//private DBFactory dbFactory=null;
	private Context context;
	private DBFactory dbfactory=null;
	private InfoDetailBean detailBean  = new InfoDetailBean();
	public ReqInfoDetailParser(Context context)
	{
		this.context=context;
		dbfactory=new DBFactory(context);
	//	dbFactory=new DBFactory(context);
	}
	public InfoDetailBean parse(InputStream is) throws Exception {
		SAXParserFactory factory = SAXParserFactory.newInstance();	//取得SAXParserFactory实例
		SAXParser parser = factory.newSAXParser();					//从factory获取SAXParser实例
		MyHandler handler = new MyHandler();						//实例化自定义Handler
		parser.parse(is, handler);
		return handler.getDetailBean();
	}
	
	//上传请求xml格式数据请求
	public String serialize_req_detailInfo(String pawnid) throws Exception {
		SAXTransformerFactory factory = (SAXTransformerFactory) TransformerFactory.newInstance();//取得SAXTransformerFactory实例
		TransformerHandler handler = factory.newTransformerHandler();			//从factory获取TransformerHandler实例
		Transformer transformer = handler.getTransformer();						//从handler获取Transformer实例
		transformer.setOutputProperty(OutputKeys.ENCODING, "UTF-8");			// 设置输出采用的编码方式
		transformer.setOutputProperty(OutputKeys.INDENT, "yes");				// 是否自动添加额外的空白
		transformer.setOutputProperty(OutputKeys.OMIT_XML_DECLARATION, "no");	// 是否忽略XML声明
		
		StringWriter writer = new StringWriter();
		Result result = new StreamResult(writer);
	    handler.setResult(result);
	    
	    String uri = "";	//代表命名空间的URI 当URI无值时 须置为空字符串
	    String localName = "";	//命名空间的本地名称(不包含前缀) 当没有进行命名空间处理时 须置为空字符串
	    
	    handler.startDocument();
	    handler.startElement(uri, localName, "root", null);
	    
	    handler.startElement(uri, localName, "pawnid", null);	
    	char[] ch_type = String.valueOf(pawnid).toCharArray();
    	handler.characters(ch_type, 0, ch_type.length);	
    	handler.endElement(uri, localName, "pawnid");
    	
    	handler.startElement(uri, localName, "orgid", null);
    	char[] ch_username = LoginResponseLab.get(context).getLoginResponse().getOrgid().toCharArray();
    	handler.characters(ch_username, 0, ch_username.length);	
    	handler.endElement(uri, localName, "orgid");
    	
    	handler.startElement(uri, localName, "userid", null);
    	char[] ch_userid = LoginResponseLab.get(context).getLoginResponse().getUserid().toCharArray();
    	handler.characters(ch_userid, 0, ch_userid.length);	
    	handler.endElement(uri, localName, "userid");
    	
	    handler.endElement(uri, localName, "root");
	    handler.endDocument();
		return writer.toString();
	}
//	//需要重写DefaultHandler的方法
//	private class MyHandler extends DefaultHandler {
//
//		private StringBuilder builder;	 
//		private InfoDetailBean infoDetail;
//		public InfoDetailBean getDetailBean(){
//			return infoDetail;
//		}
//		@Override
//		public void startDocument() throws SAXException {
//			super.startDocument();
//			builder = new StringBuilder();
//		}
//
//		@Override
//		public void startElement(String uri, String localName, String qName, Attributes attributes) throws SAXException {
//			super.startElement(uri, localName, qName, attributes);
//			if (localName.equals("root")) {
//				infoDetail=new InfoDetailBean();
//			}
//			builder.setLength(0);	//将字符长度设置为0 以便重新开始读取元素内的字符节点
//		}
//		
//		@Override
//		public void characters(char[] ch, int start, int length) throws SAXException {
//			super.characters(ch, start, length);
//			builder.append(ch, start, length);	//将读取的字符数组追加到builder中
//		}
//		
//		@SuppressLint("SimpleDateFormat")
//		@Override
//		public void endElement(String uri, String localName, String qName) throws SAXException {
//			super.endElement(uri, localName, qName);
//			System.out.println("endElement");
//			if (localName.equals("level3type")) {  
//				infoDetail.setLevel3type(builder.toString());
//            }else if(localName.equals("position")){
//            	infoDetail.setPosition(builder.toString());
//            }else if (localName.equals("touser")) {  
//            	infoDetail.setTouser(builder.toString());  
//            } else if (localName.equals("czinfo")) {  
//            	infoDetail.setCzinfo(builder.toString());  
//            } else if (localName.equals("credate")) {  
//            	infoDetail.setCredate(builder.toString());  
//            }  
//		}
//	}
	//需要重写DefaultHandler的方法
		private class MyHandler extends DefaultHandler {

			private InfoDetailBean infoDetail ;
			private StringBuilder builder;
			
			public InfoDetailBean getDetailBean(){
				return infoDetail;
			}
			@Override
			public void startDocument() throws SAXException {
				super.startDocument();
				///inputs = new ArrayList<InputBean>();
				infoDetail = new InfoDetailBean();
				infoDetail.setRetvalue("error");
				infoDetail.setCredate("error");
				infoDetail.setLevel3type("error");
				infoDetail.setPosition("error");
				infoDetail.setTouser("error");
				infoDetail.setCzinfo("error");
				builder = new StringBuilder();
			}

			@Override
			public void startElement(String uri, String localName, String qName, Attributes attributes) throws SAXException {
				super.startElement(uri, localName, qName, attributes);
				if (localName.equals("root")) {
					infoDetail=new InfoDetailBean();
				}
				builder.setLength(0);	//将字符长度设置为0 以便重新开始读取元素内的字符节点
			}
			
			@Override
			public void characters(char[] ch, int start, int length) throws SAXException {
				super.characters(ch, start, length);
				builder.append(ch, start, length);	//将读取的字符数组追加到builder中
			}
			
			@SuppressLint("SimpleDateFormat")
			@Override
			public void endElement(String uri, String localName, String qName) throws SAXException {
				super.endElement(uri, localName, qName);
				if(localName.equals("retvalue")){
					infoDetail.setRetvalue(builder.toString());
				}else if (localName.equals("level3type")) {  
					infoDetail.setLevel3type(builder.toString());
	            }else if(localName.equals("position")){
	            	infoDetail.setPosition(builder.toString());
	            }else if (localName.equals("touser")) {  
	            	infoDetail.setTouser(builder.toString());  
	            } else if (localName.equals("czinfo")) {  
	            	infoDetail.setCzinfo(builder.toString());  
	            } else if (localName.equals("credate")) {  
	            	infoDetail.setCredate(builder.toString());  
	            }
				
			}
		}
}
