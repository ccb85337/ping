package com.ciric.util;

import java.io.InputStream;
import javax.xml.parsers.SAXParser;
import javax.xml.parsers.SAXParserFactory;
import org.xml.sax.Attributes;
import org.xml.sax.SAXException;
import org.xml.sax.helpers.DefaultHandler;
import android.annotation.SuppressLint;
import android.content.Context;
public class RetValueParser  {
	private Context context;
	public RetValueParser(Context context)
	{
		this.context=context;
	}
	public String parse(InputStream is) throws Exception {
		SAXParserFactory factory = SAXParserFactory.newInstance();	//取得SAXParserFactory实例
		SAXParser parser = factory.newSAXParser();					//从factory获取SAXParser实例
		MyHandler handler = new MyHandler();						//实例化自定义Handler
		parser.parse(is, handler);	
		return handler.getResult();
	}
	
	
	
	//需要重写DefaultHandler的方法
	private class MyHandler extends DefaultHandler {

		private StringBuilder builder;
		private String result;
		
		public String getResult() {
			return result;
		}
		@Override
		public void startDocument() throws SAXException {
			super.startDocument();
			///inputs = new ArrayList<InputBean>();
			builder = new StringBuilder();
		}
		@Override
		public void startElement(String uri, String localName, String qName, Attributes attributes) throws SAXException {
			super.startElement(uri, localName, qName, attributes);
			if (localName.equals("retvalue")) {
				builder.setLength(0);	//将字符长度设置为0 以便重新开始读取元素内的字符节点
			}
			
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
			if(localName.equals("retvalue"))
					{
				result=builder.toString();
					}
		}
	}
}
