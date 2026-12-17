package com.ciric.util;

import java.io.InputStream;
import java.io.StringWriter;
import java.util.ArrayList;
import java.util.List;

import javax.xml.parsers.SAXParser;
import javax.xml.parsers.SAXParserFactory;
import javax.xml.transform.OutputKeys;
import javax.xml.transform.Result;
import javax.xml.transform.Transformer;
import javax.xml.transform.TransformerConfigurationException;
import javax.xml.transform.TransformerFactory;
import javax.xml.transform.sax.SAXTransformerFactory;
import javax.xml.transform.sax.TransformerHandler;
import javax.xml.transform.stream.StreamResult;

import org.xml.sax.Attributes;
import org.xml.sax.SAXException;
import org.xml.sax.helpers.DefaultHandler;

import android.util.Log;

import com.ciric.bean.LocationResponse;
import com.ciric.bean.ShelveDownLoadResponse;

public class LocationParser {
	//押品信息返回的解析InputStream
	public List<LocationResponse> parse(InputStream is) throws Exception {
		SAXParserFactory factory = SAXParserFactory.newInstance();	//取得SAXParserFactory实例
		SAXParser parser = factory.newSAXParser();					//从factory获取SAXParser实例
		MyHandler handler = new MyHandler();						//实例化自定义Handler
		parser.parse(is, handler);									//根据自定义Handler规则解析输入流
		return handler.getBooks();
	}	
	//查询押品信息接口请求xml生成
	public String requestInStr(String pwanid,String orgid) throws TransformerConfigurationException, SAXException{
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
	    handler.characters(pwanid.toCharArray(), 0, pwanid.length());
	    handler.endElement(uri, localName, "pawnid");
	    
	    handler.startElement(uri, localName, "orgid", null);
	    handler.characters(orgid.toCharArray(), 0, orgid.length());
	    handler.endElement(uri, localName, "orgid");
	    
	    handler.endElement(uri, localName, "root");
	    handler.endDocument();
		return writer.toString();		
	}
	//需要重写DefaultHandler的方法
	private class MyHandler extends DefaultHandler {
		private List<LocationResponse> inputs;
		private LocationResponse inResponse;
		private String tagName;
		private StringBuilder builder1;
		private StringBuilder builder2;
		private StringBuilder builder3;
		//返回解析后得到的Book对象集合
		public List<LocationResponse> getBooks() {
			return inputs;
		}
		//startDocument
		@Override
		public void startDocument() throws SAXException {
//			super.startDocument();
			this.inputs = new ArrayList<LocationResponse>();
			this.builder1 = new StringBuilder();
			this.builder2 = new StringBuilder();
			this.builder3 = new StringBuilder();
		}
		//startElement
		@Override
		public void startElement(String uri, String localName, String qName, Attributes attributes) throws SAXException {
//			super.startElement(uri, localName, qName, attributes);
			this.tagName = localName;
			if(this.tagName.equals("root")){
				inResponse = new LocationResponse();
			}
		}
		//characters
		@Override
		public void characters(char[] ch, int start, int length) throws SAXException {
			if(this.tagName != null){
				String data = new String(ch, start, length);
				if(this.tagName.equals("level3type")){
//					builder1.append(data);
					inResponse.setHousePaperWork(data);
				}
				if(this.tagName.equals("position")){
//					builder2.append(data);
					inResponse.setPostionNum(data);
				}
				if(this.tagName.equals("credate")){
//					builder3.append(data);
					inResponse.setCreateTime(data);
				}
			}
		}
		//endElement
		@Override
		public void endElement(String uri, String localName, String qName) throws SAXException {
			super.endElement(uri, localName, qName);
			
			
			if(localName.equals("root")){
//				inResponse.setHousePaperWork(builder1.toString());
//				inResponse.setPostionNum(builder2.toString());
//				inResponse.setCreateTime(builder3.toString());
				inputs.add(inResponse);
			}
			this.tagName = null;
		}
	}
}
