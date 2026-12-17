package com.ciric.util;

import java.io.InputStream;
import java.io.StringWriter;
import java.util.HashMap;
import java.util.Map;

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
import android.annotation.SuppressLint;
import android.content.Context;
import com.ciric.bean.LoginResponse;

public class LoginPaser  {
	//构造
	public LoginPaser(Context context){
		//do nothing
	}
	//登陆返回字符串的解析
	/**************************************************************************
	 * <?xml version="1.0" encoding="utf-8"?>
	 * 		<root>
	 *			<retvalue>000</retvalue>
	 *			<userId>fs1</userId>
	 *			<orgId>0_2</orgId>
	 *			<username>佛山经办岗</username>
	 *			<orgname>佛山分行</orgname>
	 *		</root>
	 **************************************************************************/
	public LoginResponse parse(InputStream is) throws Exception {
		SAXParserFactory factory = SAXParserFactory.newInstance();	//取得SAXParserFactory实例
		SAXParser parser = factory.newSAXParser();					//从factory获取SAXParser实例
		MyHandler handler = new MyHandler();						//实例化自定义Handler
		parser.parse(is, handler);	
		return handler.getLoginRes();
	}
	//生成登陆请求的XML字符串
	/**************************************************************************
	 *  <?xml version="1.0" encoding="UTF-8"?>
	 *  <root>
	 * 		<umcode>fs1</umcode>
	 * 		<password>123456</password>
	 *	</root>
	 **************************************************************************/
	public String serialize(LoginResponse login) throws Exception {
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
	    char[] ch = null;
	    handler.startElement(uri, localName, "umcode", null);	//开始一个name元素 没有属性
	    ch = String.valueOf(login.getUserId()).toCharArray();
	    handler.characters(ch, 0, ch.length);	//设置name元素的文本节点
	    handler.endElement(uri, localName, "umcode");
	    	
	    handler.startElement(uri, localName, "password", null);
	    ch=String.valueOf(login.getPassword()).toCharArray();
	    handler.characters(ch, 0, ch.length);	//设置name元素的文本节点
	    handler.endElement(uri, localName, "password");

		handler.startElement(uri, localName, "loginContextToken", null);
		ch=String.valueOf(login.getLoginContextToken()).toCharArray();
		handler.characters(ch, 0, ch.length);	//设置name元素的文本节点
		handler.endElement(uri, localName, "loginContextToken");

		handler.startElement(uri, localName, "digitApkVersion", null);
		ch=String.valueOf(login.getDigitApkVersion()).toCharArray();
		handler.characters(ch, 0, ch.length);	//设置name元素的文本节点
		handler.endElement(uri, localName, "digitApkVersion");

	    handler.endElement(uri, localName, "root");
	    handler.endDocument();
	    
		return writer.toString();
	}
	//需要重写DefaultHandler的方法
	private class MyHandler extends DefaultHandler {
		private LoginResponse loginRes;
		private StringBuilder builder;
		public LoginResponse getLoginRes() {
			return loginRes;
		}
		//xml文档开始
		@Override
		public void startDocument() throws SAXException {
			super.startDocument();
			builder = new StringBuilder();
		}
		//xml节点开始
		@Override
		public void startElement(String uri, String localName, String qName, Attributes attributes) throws SAXException {
			super.startElement(uri, localName, qName, attributes);
			if (localName.equals("root")) {
				loginRes=new LoginResponse();
			}
			builder.setLength(0);	//将字符长度设置为0 以便重新开始读取元素内的字符节点
		}
		//
		@Override
		public void characters(char[] ch, int start, int length) throws SAXException {
			super.characters(ch, start, length);
			builder.append(ch, start, length);	//将读取的字符数组追加到builder中
		}
		//节点结束
		@SuppressLint("SimpleDateFormat")
		@Override
		public void endElement(String uri, String localName, String qName) throws SAXException {
			super.endElement(uri, localName, qName);
			if (localName.equals("retvalue")) {  
				loginRes.setRetValue(builder.toString());
            } else if (localName.equals("orgid")) {
            	loginRes.setOrgId(builder.toString());
            } else if (localName.equals("username")) {  
            	loginRes.setUsername(builder.toString());  
            } else if (localName.equals("orgname")) {  
            	loginRes.setOrgname(builder.toString());  
            }else if (localName.equals("userid")) {  
            	loginRes.setUserId(builder.toString());
            }else if (localName.equals("token")) {
				loginRes.setToken(builder.toString());
			}else if (localName.equals("roleno")){
            	String temp  = builder.toString();
            	String [] roles = temp.split("_");
            	Map<String,String> roleMap = new HashMap<String,String>();
            	for(int i=0;i<roles.length;i++){
            		roleMap.put(roles[i], roles[i]);
            	}
            	loginRes.setRoles(roleMap);
            }
		}
	}
}
