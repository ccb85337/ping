package com.ciric.util;
import java.io.ByteArrayInputStream;
import java.io.InputStream;

import javax.xml.parsers.SAXParser;
import javax.xml.parsers.SAXParserFactory;

import org.xml.sax.Attributes;
import org.xml.sax.SAXException;
import org.xml.sax.helpers.DefaultHandler;

import android.util.Log;


public class resultParser {
	public String parse(String retvalueParser) throws Exception {
		InputStream is = new ByteArrayInputStream(retvalueParser.getBytes());
		SAXParserFactory factory = SAXParserFactory.newInstance();	//取得SAXParserFactory实例
		SAXParser parser = factory.newSAXParser();					//从factory获取SAXParser实例
		MyHandler handler = new MyHandler();						//实例化自定义Handler
		parser.parse(is, handler);									//根据自定义Handler规则解析输入流
		return handler.getBooks();
	}
	//需要重写DefaultHandler的方法
	private class MyHandler extends DefaultHandler {
		private StringBuilder builder;
		private String targetName;
		private String result = "";
		//返回解析后得到的Book对象集合
		public String getBooks() {
//			String redultRe = "";
//			if(result.equals("000")){
//				redultRe = "上传成功";
//			}else if(result.equals("100")){
//				redultRe = "UM登陆验证失败";
//			}else if(result.equals("101")){
//				redultRe = "用户不存在";
//			}else if(result.equals("102")){
//				redultRe = "应用系统错误";
//			}else if(result.equals("103")){
//				redultRe = "请求文件格式错误";
//			}
			
			return result;
		}
		
		@Override
		public void startDocument() throws SAXException {
			super.startDocument();
			builder = new StringBuilder();
		}

		@Override
		public void startElement(String uri, String localName, String qName, Attributes attributes) throws SAXException {
			super.startElement(uri, localName, qName, attributes);
			this.targetName = localName;
			if (this.targetName.equals("retvalue")) {
				builder.setLength(0);	//将字符长度设置为0 以便重新开始读取元素内的字符节点
			}
		}
		@Override
		public void characters(char[] ch, int start, int length) throws SAXException {
			super.characters(ch, start, length);
			if(this.targetName.equals("retvalue")){
				builder.append(ch, start, length);	//将读取的字符数组追加到builder中
			}
		}
		
		@Override
		public void endElement(String uri, String localName, String qName) throws SAXException {
			super.endElement(uri, localName, qName);
			if (localName.equals("retvalue")) {
				result = builder.toString();
//				Log.i("XML",input.toString());
			}
		}
	}
	
}
