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
//
//import com.ciric.bean.CheckPlanUpload;
import com.ciric.bean.CheckPlanUpload;
import com.ciric.bean.InputUpLoadRequest;
import com.ciric.bean.LoginResponseLab;
import com.ciric.db.BigDBFactory;
import com.ciric.db.DBFactory;

import android.annotation.SuppressLint;
import android.content.ContentValues;
import android.content.Context;
import android.util.Log;
import android.widget.Toast;
//
//import com.ciric.bean.CheckBean;
//import com.ciric.bean.InputBean;
//import com.ciric.bean.InputDownLoadRequest;
//import com.ciric.bean.InputUpLoadRequest;
//import com.ciric.db.DBFactory;

public class CheckParser  {
	//private DBFactory dbFactory=null;
	private Context context;
	private DBFactory dbfactory=null;
	
	public CheckParser(Context context)
	{
		this.context=context;
		dbfactory=new DBFactory(context);
	//	dbFactory=new DBFactory(context);
	}
	public void parse(InputStream is) throws Exception {
		SAXParserFactory factory = SAXParserFactory.newInstance();	//取得SAXParserFactory实例
		SAXParser parser = factory.newSAXParser();					//从factory获取SAXParser实例
		MyHandler handler = new MyHandler();						//实例化自定义Handler
		parser.parse(is, handler);	
	}
	
	//上传请求xml格式数据请求
	public String serialize_up_check_plan(List<CheckPlanUpload> checkPlans) throws Exception {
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
	    
	    handler.startElement(uri, localName, "userid", null);
    	char[] ch_userid = LoginResponseLab.get(context).getLoginResponse().getUserId().toCharArray();
    	handler.characters(ch_userid, 0, ch_userid.length);	
    	handler.endElement(uri, localName, "userid");
    	
    	handler.startElement(uri, localName, "orgId", null);
		char[] ch_orgId=String.valueOf(LoginResponseLab.get(context).getLoginResponse().getOrgId()).toCharArray();
		handler.characters(ch_orgId, 0, ch_orgId.length);
		handler.endElement(uri, localName, "orgId");
    	
    	handler.startElement(uri, localName, "ip", null);	
    	IpMacManager ipMac=new IpMacManager(context);
		String IP = ipMac.getLocalHostIp();
    	char[] ch_ip = String.valueOf(IP).toCharArray();
    	handler.characters(ch_ip, 0, ch_ip.length);	
    	handler.endElement(uri, localName, "ip");
	    
	    char[] ch = null;
	    for (CheckPlanUpload check : checkPlans) {
	     	handler.startElement(uri, localName, "planid", null);	
	    	ch = String.valueOf(check.getPlan_id()).toCharArray();
	    	handler.characters(ch, 0, ch.length);	
	    	handler.endElement(uri, localName, "planid");
	    	
	    	handler.startElement(uri, localName, "pawnids", null);
	    	ch=String.valueOf(check.getPwinds()).toCharArray();
	    	handler.characters(ch, 0, ch.length);	
	    	handler.endElement(uri, localName, "pawnids");
	    }
	    handler.endElement(uri, localName, "root");
	    handler.endDocument();
		return writer.toString();
	}
	
	//上传请求xml格式数据请求
		public String serialize_req_check_plan() throws Exception {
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
	
		    handler.startElement(uri, localName, "umcode", null);	
		    char[] ch_uid = String.valueOf(LoginResponseLab.get(context).getLoginResponse().getUserId()).toCharArray();
		    handler.characters(ch_uid, 0, ch_uid.length);	
		    handler.endElement(uri, localName, "umcode");
		    	
		    handler.startElement(uri, localName, "orgId", null);
		    char[] ch_orgId=String.valueOf(LoginResponseLab.get(context).getLoginResponse().getOrgId()).toCharArray();
		    handler.characters(ch_orgId, 0, ch_orgId.length);
		    handler.endElement(uri, localName, "orgId");
		    
		    handler.startElement(uri, localName, "userid", null);
	    	char[] ch_userid = LoginResponseLab.get(context).getLoginResponse().getUserId().toCharArray();
	    	handler.characters(ch_userid, 0, ch_userid.length);	
	    	handler.endElement(uri, localName, "userid");

			handler.startElement(uri, localName, "token", null);
			char[] ch_token = LoginResponseLab.get(context).getLoginResponse().getToken().toCharArray();
			handler.characters(ch_token, 0, ch_token.length);
			handler.endElement(uri, localName, "token");
	    	
	    	handler.startElement(uri, localName, "ip", null);	
	    	IpMacManager ipMac=new IpMacManager(context);
			String IP = ipMac.getLocalHostIp();
	    	char[] ch_ip = String.valueOf(IP).toCharArray();
	    	handler.characters(ch_ip, 0, ch_ip.length);	
	    	handler.endElement(uri, localName, "ip");
		    	
		    handler.endElement(uri, localName, "root");
		    handler.endDocument();
			return writer.toString();
		}
	//需要重写DefaultHandler的方法
	private class MyHandler extends DefaultHandler {

		private StringBuilder builder;
		
		 String planid="";//计划ID
		 String planname="";
		 String scope="";//描述
		 String type="";//类型
		 String number="";//计划包含标签数量
		 String plan_creater="";//用户名
		 String create_date="";//计划日期
		 String tag_id="";//标签ID
		 String sys_position_id="";//仓位ID
		 String state="0";//状态  
		 String finish_date="";//完成时
		 String pawnids="";//
		 private int mark;
		 private List<ContentValues> cvs=null;//存放解析到的数据，写入数据库，这里满500就插入
		 private int size=500;
		 private boolean isFull500=false;//满500条
		 
		@Override
		public void startDocument() throws SAXException {
			super.startDocument();
			builder = new StringBuilder();
		}

		@Override
		public void startElement(String uri, String localName, String qName, Attributes attributes) throws SAXException {
			super.startElement(uri, localName, qName, attributes);
			builder.setLength(0);	//将字符长度设置为0 以便重新开始读取元素内的字符节点
			if(localName.equals("plan"))
			{
				cvs=new ArrayList<ContentValues>();
				mark=0;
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
			
			 if(localName.equals("planid"))
			{
				 planid=builder.toString();
				 
			}else if(localName.equals("planname")){
				planname=builder.toString();
			}
			else if(localName.equals("scope"))
			{
				scope=builder.toString();
			}else if(localName.equals("type"))
			{
				type=builder.toString();
			}
			else if(localName.equals("number"))
			{
				number=builder.toString();
			}
			else if(localName.equals("username"))
			{
				plan_creater=builder.toString();
			}
			else if(localName.equals("date"))
			{
				create_date=builder.toString();
				
			}
			else if(localName.equals("pawnids"))
			{
				pawnids=builder.toString();
			}
			else if(localName.equals("plan"))
			{
				if(!new BigDBFactory(context).existPlan(planid))
				{
					new BigDBFactory(context).savePlanInfo(planid,planname, "0", type,number,create_date, scope);
					int local_size=pawnids.split("#").length;
				for(String temp:pawnids.split("#"))
				{
					String[] temp2=temp.split("_");
					if(temp2.length<2)
					{
						continue;
					}
					tag_id=temp2[0];
					sys_position_id=temp2[1];
					/**
					 * 在这里插入数据到数据库！！
					 */
					if(mark!=size-1)
					{
					    isFull500=false;
						ContentValues cv=new ContentValues();
						 cv.put("planid",planid);//计划ID
						 cv.put("scope",scope);//描述
						 cv.put("type",type);//类型
						 cv.put("number",number);//计划包含标签数量
						 cv.put("plan_creater",plan_creater);//用户名
						 cv.put("create_date",create_date);//计划日期
						 cv.put("tag_id",tag_id);//标签ID
						 cv.put("sys_position_id",sys_position_id);//仓位ID
						 cv.put("state",state) ;
						 cv.put("finish_date",finish_date);//完成时
						 cvs.add(cv);
						 mark++;
						}
					else
					{
						
						 ContentValues cv=new ContentValues();
						 cv.put("planid",planid);//计划ID
						 cv.put("scope",scope);//描述
						 cv.put("type",type);//类型
						 cv.put("number",number);//计划包含标签数量
						 cv.put("plan_creater",plan_creater);//用户名
						 cv.put("create_date",create_date);//计划日期
						 cv.put("tag_id",tag_id);//标签ID
						 cv.put("sys_position_id",sys_position_id);//仓位ID
						 cv.put("state",state) ;
						 cv.put("finish_date",finish_date);//完成时
						 cvs.add(cv);
						 new BigDBFactory(context).saveCheckAll(cvs);
						 cvs=new ArrayList<ContentValues>();
						 mark=0;
						 isFull500=true;
						 
					}
				}
				if(!isFull500)
				{
					new BigDBFactory(context).saveCheckAll(cvs);
				}
				      
				}
			//	Toast.makeText(context,""+planid+" "+scope+" "+type+" "+number+" "+plan_creater+" "+create_date+" "+pawnids,Toast.LENGTH_LONG).show();
			//	System.out.println(planid+"/"+scope+"/"+type+"/"+number+"/"+plan_creater+"/"+create_date+"/"+pawnids+"/");
			}
			
		}
	}
}
