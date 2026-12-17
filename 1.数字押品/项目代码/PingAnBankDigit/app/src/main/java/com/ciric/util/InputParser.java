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
import android.annotation.SuppressLint;
import android.content.Context;
import android.widget.Toast;

import com.ciric.bean.InputBean;
import com.ciric.bean.InputDownLoadRequest;
import com.ciric.bean.InputUpLoadRequest;
import com.ciric.bean.LoginResponseLab;
import com.ciric.db.DBFactory;

public class InputParser  {
	private DBFactory dbFactory=null;
	private Context context;
	private String type;//类型 1出库 2借出 3归还 4入库 5货架确认
	public InputParser(Context context,String type)
	{
		this.context=context;
		dbFactory=new DBFactory(context);
		this.type=type;
	}
	public void parse(InputStream is) throws Exception {
		SAXParserFactory factory = SAXParserFactory.newInstance();	//取得SAXParserFactory实例
		SAXParser parser = factory.newSAXParser();					//从factory获取SAXParser实例
		MyHandler handler = new MyHandler();						//实例化自定义Handler
		parser.parse(is, handler);	
	}
	
	//下载请求的xml个是你数据生成
	public String serialize_down(List<InputDownLoadRequest> inputs) throws Exception {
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
//		private String optype;
//		private String orgid;
//		private String userid;
//		private String username;
	    handler.startElement(uri, localName, "root", null);
	    char[] ch = null;
	    for (InputDownLoadRequest input : inputs) {
	    	handler.startElement(uri, localName, "optype", null);	//开始一个name元素 没有属性
	    	ch = String.valueOf(input.getOptype()).toCharArray();
	    	handler.characters(ch, 0, ch.length);	//设置name元素的文本节点
	    	handler.endElement(uri, localName, "optype");
	    	
	    	handler.startElement(uri, localName, "orgId", null);
	    	ch=String.valueOf(input.getOrgId()).toCharArray();
	    	handler.characters(ch, 0, ch.length);	//设置name元素的文本节点
	    	handler.endElement(uri, localName, "orgId");
	    	
	    	handler.startElement(uri, localName, "userid", null);
	    	ch=String.valueOf(input.getUserId()).toCharArray();
	    	handler.characters(ch, 0, ch.length);	//设置name元素的文本节点
	    	handler.endElement(uri, localName, "userid");
	    	
	    	handler.startElement(uri, localName, "username", null);
	    	ch=String.valueOf(input.getUsername()).toCharArray();
	    	handler.characters(ch, 0, ch.length);	//设置name元素的文本节点
	    	handler.endElement(uri, localName, "username");	    
	    	}
	    handler.endElement(uri, localName, "root");
	    handler.endDocument();
		return writer.toString();
	}
	//上传请求xml格式数据请求
	public String serialize_up(List<InputUpLoadRequest> inputs,String poses) throws Exception {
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
	    for (InputUpLoadRequest input : inputs) {
	     	handler.startElement(uri, localName, "optype", null);	
	    	ch = String.valueOf(input.getOptype()).toCharArray();
	    	handler.characters(ch, 0, ch.length);	
	    	handler.endElement(uri, localName, "optype");
	    	
	    	handler.startElement(uri, localName, "positions", null);	
	    	ch = String.valueOf(poses).toCharArray();
	    	handler.characters(ch, 0, ch.length);	
	    	handler.endElement(uri, localName, "positions");
	    	
	    	handler.startElement(uri, localName, "pawnids", null);
	    	ch=String.valueOf(input.getPawnids()).toCharArray();
	    	handler.characters(ch, 0, ch.length);	
	    	handler.endElement(uri, localName, "pawnids");
	    	
	    	handler.startElement(uri, localName, "orgId", null);
	    	ch=String.valueOf(input.getOrgId()).toCharArray();
	    	handler.characters(ch, 0, ch.length);	
	    	handler.endElement(uri, localName, "orgId");
	    	
	    	handler.startElement(uri, localName, "userid", null);
	    	ch=String.valueOf(input.getUserId()).toCharArray();
	    	handler.characters(ch, 0, ch.length);	
	    	handler.endElement(uri, localName, "userid");
	    	
	    	handler.startElement(uri, localName, "username", null);
	    	ch=String.valueOf(input.getUsername()).toCharArray();
	    	handler.characters(ch, 0, ch.length);
	    	handler.endElement(uri, localName, "username");	
	    }
	    handler.endElement(uri, localName, "root");
	    handler.endDocument();
		return writer.toString();
	}
	
	//需要重写DefaultHandler的方法
	private class MyHandler extends DefaultHandler {

		private StringBuilder builder;
		@Override
		public void startDocument() throws SAXException {
			super.startDocument();
			///inputs = new ArrayList<InputBean>();
			builder = new StringBuilder();
		}

		@Override
		public void startElement(String uri, String localName, String qName, Attributes attributes) throws SAXException {
			super.startElement(uri, localName, qName, attributes);
			if (localName.equals("task")) {
			///	input = new InputBean();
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
			System.out.println("innerType"+type);
			if (localName.equals("task")) {
				System.out.println("解析开始.........");
				SimpleDateFormat formatter =new SimpleDateFormat("yyyy-MM-dd HH:mm");       
				Date curDate= new Date(System.currentTimeMillis());//获取当前时间       
				String task=builder.toString();
				String task_no="";//任务编号
			   // String type = "";//类型 1出库 2借出 3归还 4入库 5货架确认
				String isPartial="";//是否为全部处理1为全部0部分
				String tab_no="";//实物标签编号
				String yapin_no="";//押品编号
				String borrower="";//借款人
				String creater=LoginResponseLab.get(context).getLoginResponse().getUsername();//默认当前登陆者为创建这个数据的人
				String create_time = formatter.format(curDate);//创建时间
				String finish_time="";//完成时间
				String tab_state = "0";//标签状态 0初始1完成
				String field1 ;//货架位
				String field2;//备用
				String field3;//备用
				
				System.out.println("TASK:+"+task);
				//任务字符串
				//Task1_1_22222222222222222221001_押品编号1_姓名1_货架位标签1$22222222222222222221002_押品2_姓名2_货架位标签2#Task2_0_22222222222222222221003_押品编号3_姓名3_货架位标签3
				for(String step1:task.split("#"))
				{
					String[] step2=step1.split("\\$");
					
					for(int i=0;i<step2.length;i++)//按$符号分割第一个数包含任务号
					{
						
						if(i==0)
						{
							String []step3=step2[i].split("_");//如果是五项，则是传回了 是否全部处理标示；
							if(step3.length==5)
							{
								task_no=step3[0];
								isPartial=step3[1];
								tab_no=step3[2];
								yapin_no=step3[3];
								borrower=step3[4];
								if(!dbFactory.isExistPubInOut(tab_no, task_no, type))
								{
								dbFactory.savePubInOut(task_no, type, isPartial, tab_no, yapin_no, borrower, creater, create_time, finish_time, tab_state);
								}
							}
							else if(step3.length==4)//
							{
								task_no=step3[0];
								isPartial="1";
								tab_no=step3[1];
								yapin_no=step3[2];
								borrower=step3[3];
								if(!dbFactory.isExistPubInOut(tab_no, task_no, type))
								{
								dbFactory.savePubInOut(task_no, type, isPartial, tab_no, yapin_no, borrower, creater, create_time, finish_time, tab_state);
								}
							}
						 }else
						 {
							//Task1_1_标签001_押品编号1_姓名1$标签2_押品2_姓名2#Task2_0_标签003_押品编号3_姓名3
							 String []step3=step2[i].split("_");//如果是五项，则是传回了 是否全部处理标示；
							 System.out.println("ddd"+step2[i]);
							  if(step3.length==3)//
								{
								 System.out.println("dddd");
									tab_no=step3[0];
									yapin_no=step3[1];
									borrower=step3[2];
									if(!dbFactory.isExistPubInOut(tab_no, task_no, type))
									{
									dbFactory.savePubInOut(task_no, type, isPartial, tab_no, yapin_no, borrower, creater, create_time, finish_time, tab_state);
									}
								}
						 }
					}
				}
				
//				for(String step1:task.split("#"))
//				{
//					String[] step2=step1.split("\\$");
//					
//					for(int i=0;i<step2.length;i++)//按$符号分割第一个数包含任务号
//					{
//						
//						if(i==0)
//						{
//							String []step3=step2[i].split("_");//如果是五项，则是传回了 是否全部处理标示；
//							if(step3.length==6){
//								task_no=step3[0];
//								isPartial=step3[1];
//								tab_no=step3[2];
//								yapin_no=step3[3];
//								borrower=step3[4];
//								field1 = step3[5];//货架位
//								if(!dbFactory.isExistPubInOut(tab_no, task_no, type))
//								{
//								dbFactory.savePubInOut(task_no, type, isPartial, tab_no, yapin_no, borrower, creater, create_time, finish_time, tab_state,field1);
//								}
//							}else if(step3.length==5)
//							{
//								task_no=step3[0];
//								isPartial=step3[1];
//								tab_no=step3[2];
//								yapin_no=step3[3];
//								borrower=step3[4];
//								if(!dbFactory.isExistPubInOut(tab_no, task_no, type))
//								{
//								dbFactory.savePubInOut(task_no, type, isPartial, tab_no, yapin_no, borrower, creater, create_time, finish_time, tab_state,"");
//								}
//							}
//							else if(step3.length==4)//
//							{
//								task_no=step3[0];
//								isPartial="1";
//								tab_no=step3[1];
//								yapin_no=step3[2];
//								borrower=step3[3];
//								if(!dbFactory.isExistPubInOut(tab_no, task_no, type))
//								{
//								dbFactory.savePubInOut(task_no, type, isPartial, tab_no, yapin_no, borrower, creater, create_time, finish_time, tab_state,"");
//								}
//							}
//						 }else
//						 {
//							//Task1_1_标签001_押品编号1_姓名1_货架位1$标签2_押品2_姓名2_货架位2#Task2_0_标签003_押品编号3_姓名3_货架位3
//							 String []step3=step2[i].split("_");//如果是五项，则是传回了 是否全部处理标示；
//							 System.out.println("ddd"+step2[i]);
//							  if(step3.length==4)//
//								{
//								 System.out.println("dddd");
//									tab_no=step3[0];
//									yapin_no=step3[1];
//									borrower=step3[2];
//									field1 = step3[3];//货架位
//									if(!dbFactory.isExistPubInOut(tab_no, task_no, type))
//									{
//									dbFactory.savePubInOut(task_no, type, isPartial, tab_no, yapin_no, borrower, creater, create_time, finish_time, tab_state, field1);
//									}
//								}
//						 }
//					}
//				}
			}
		}
	}
}
