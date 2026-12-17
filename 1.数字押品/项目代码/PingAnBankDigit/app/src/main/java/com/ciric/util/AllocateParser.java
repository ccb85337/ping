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

import com.ciric.bean.BindPosTagsBean;
import com.ciric.bean.LoginResponse;
import com.ciric.bean.ShelveDownLoadResponse;
import com.ciric.bean.shelveTaskAndTag;
public class AllocateParser {
	public List<ShelveDownLoadResponse> parse(InputStream is) throws Exception {
		SAXParserFactory factory = SAXParserFactory.newInstance();	//取得SAXParserFactory实例
		SAXParser parser = factory.newSAXParser();					//从factory获取SAXParser实例
		MyHandler handler = new MyHandler();						//实例化自定义Handler
		parser.parse(is, handler);									//根据自定义Handler规则解析输入流
		return handler.getBooks();
	}
	//上架成功之后提交xml(调用“货架位确认接口”上传信息)
	public String serialize(String pawntype,List<BindPosTagsBean> taskTags,String typeFlag,LoginResponse LoginRes) throws Exception {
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
	    
	    handler.startElement(uri, localName, "type", null);
	    handler.characters(typeFlag.toCharArray(), 0, typeFlag.length());
	    handler.endElement(uri, localName, "type");
	    
	    handler.startElement(uri, localName, "pawntype", null);
	    handler.characters(pawntype.toCharArray(), 0, pawntype.length());
	    handler.endElement(uri, localName, "pawntype");
		
	    handler.startElement(uri, localName, "orgId", null);
	    handler.characters(LoginRes.getOrgId().toCharArray(), 0, LoginRes.getOrgId().length());
	    handler.endElement(uri, localName, "orgId");
	    
	    handler.startElement(uri, localName, "username", null);
	    handler.characters(LoginRes.getUsername().toCharArray(), 0, LoginRes.getUsername().length());
	    handler.endElement(uri, localName, "username");
	    
	    handler.startElement(uri, localName, "userid", null);
	    handler.characters(LoginRes.getUserId().toCharArray(), 0, LoginRes.getUserId().length());
	    handler.endElement(uri, localName, "userid");
	    
	    handler.startElement(uri, localName, "positions", null);
	    
//	    handler.characters("dfe".toCharArray(), 0, "dfe".length());
	    
	    char[] ch = null;
	    for (BindPosTagsBean input : taskTags) {
	    	String taskStr = "";
	    	for(String task:input.getTag_nos()){
	    		taskStr = taskStr + task + "_";
	    	}
	    	taskStr = taskStr.substring(0, taskStr.length()-1);
	    	
	    	handler.startElement(uri, localName, "position", null);
	    	
	    	handler.startElement(uri, localName, "posnumber", null);
//	    	System.out.println(input.getPositoinId());
	    	handler.characters(input.getPos().toCharArray(), 0, input.getPos().length());
	    	handler.endElement(uri, localName,"posnumber");

			//隔栏位
			handler.startElement(uri, localName, "partsition", null);
			handler.characters(input.getPartsition().toCharArray(), 0, input.getPartsition().length());
			handler.endElement(uri, localName,"partsition");
	    	
	    	handler.startElement(uri, localName, "pawnids", null);
//	    	System.out.println(input.getTagValue());
	    	handler.characters(taskStr.toCharArray(), 0, taskStr.length());
	    	handler.endElement(uri, localName,"pawnids");
	    	
	    	handler.endElement(uri, localName,"position");
	    }
	    handler.endElement(uri, localName,"positions");
	    
	    handler.endElement(uri, localName, "root");
	    handler.endDocument();
		return writer.toString();
	}
	//上架任务请求xml(调用“押品出入库确认信息下载”下载计划信息)
	public String requestInStr(String orgId,String userid,String username) throws TransformerConfigurationException, SAXException{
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
	    
	    handler.startElement(uri, localName, "optype", null);
	    handler.characters("5".toCharArray(), 0, "5".length());
	    handler.endElement(uri, localName, "optype");
	    
	    handler.startElement(uri, localName, "orgId", null);
	    handler.characters(orgId.toCharArray(), 0, orgId.length());
	    handler.endElement(uri, localName, "orgId");
	    
	    handler.startElement(uri, localName, "userid", null);
	    handler.characters(userid.toCharArray(), 0, userid.length());
	    handler.endElement(uri, localName, "userid");
	    
	    handler.startElement(uri, localName, "username", null);
	    handler.characters(username.toCharArray(), 0, username.length());
	    handler.endElement(uri, localName, "username");
	    
	    handler.endElement(uri, localName, "root");
	    handler.endDocument();
		return writer.toString();		
	}
	//需要重写DefaultHandler的方法
	private class MyHandler extends DefaultHandler {
		private List<ShelveDownLoadResponse> inputs;
		private ShelveDownLoadResponse input;
		private StringBuilder builder;
		private String targetName;
		//返回解析后得到的Book对象集合
		public List<ShelveDownLoadResponse> getBooks() {
			return inputs;
		}
		
		@Override
		public void startDocument() throws SAXException {
			super.startDocument();
			inputs = new ArrayList<ShelveDownLoadResponse>();
			builder = new StringBuilder();
		}

		@Override
		public void startElement(String uri, String localName, String qName, Attributes attributes) throws SAXException {
			super.startElement(uri, localName, qName, attributes);
			this.targetName = localName;
			if (this.targetName.equals("task")) {
				input = new ShelveDownLoadResponse();
			}
			builder.setLength(0);	//将字符长度设置为0 以便重新开始读取元素内的字符节点
		}
		@Override
		public void characters(char[] ch, int start, int length) throws SAXException {
			super.characters(ch, start, length);
			if(this.targetName.equals("task")){
				builder.append(ch, start, length);	//将读取的字符数组追加到builder中
			}
		}
		
		@Override
		public void endElement(String uri, String localName, String qName) throws SAXException {
			super.endElement(uri, localName, qName);
			if (localName.equals("task")) {
				input.setTask(builder.toString());
//				Log.i("XML",input.toString());
				inputs.add(input);
			}
		}
	}
}
