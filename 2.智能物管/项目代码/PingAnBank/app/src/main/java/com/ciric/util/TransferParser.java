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

import com.ciric.bean.CheckPlanUpload;
import com.ciric.bean.InputUpLoadRequest;
import com.ciric.bean.LoginResponseLab;
import com.ciric.bean.TransferUploadBean;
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

public class TransferParser  {
	//private DBFactory dbFactory=null;
	private Context context;
	private DBFactory dbfactory=null;
	
	public TransferParser(Context context)
	{
		this.context=context;
		this.dbfactory=new DBFactory(context);
	//	dbFactory=new DBFactory(context);
	}
	public void parse(InputStream is) throws Exception {
		SAXParserFactory factory = SAXParserFactory.newInstance();	//取得SAXParserFactory实例
		SAXParser parser = factory.newSAXParser();					//从factory获取SAXParser实例
		MyHandler handler = new MyHandler();						//实例化自定义Handler
		parser.parse(is, handler);	
	}
	
	//上传请求xml格式数据请求
	public String serialize_up_transfer_plan(List<TransferUploadBean> TranferList,String transferid) throws Exception {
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
    	char[] ch_type = String.valueOf(2).toCharArray();
    	handler.characters(ch_type, 0, ch_type.length);	
    	handler.endElement(uri, localName, "type");
    	//机构编号 
    	handler.startElement(uri, localName, "orgid", null);	
    	char[] ch_orgid = String.valueOf(LoginResponseLab.get(context).getLoginResponse().getOrgid()).toCharArray();
    	handler.characters(ch_orgid, 0, ch_orgid.length);	
    	handler.endElement(uri, localName, "orgid");
        	
    	handler.startElement(uri, localName, "taskid", null);	
    	char[] ch_taskid = String.valueOf(transferid).toCharArray();
    	handler.characters(ch_taskid, 0, ch_taskid.length);	
    	handler.endElement(uri, localName, "taskid");
    	
    	handler.startElement(uri, localName, "ip", null);	
    	IpMacManager ipMac=new IpMacManager(context);
		String IP = ipMac.getLocalHostIp();
    	char[] ch_ip = String.valueOf(IP).toCharArray();
    	handler.characters(ch_ip, 0, ch_ip.length);	
    	handler.endElement(uri, localName, "ip");
    	
    	handler.startElement(uri, localName, "positions", null);
    	
	    char[] ch = null;
	    for (TransferUploadBean transfer : TranferList) {
	    	handler.startElement(uri, localName, "position", null);	

	    	
	     	handler.startElement(uri, localName, "posnumber", null);	
	    	ch = String.valueOf(transfer.getPosition_id()).toCharArray();
	    	handler.characters(ch, 0, ch.length);	
	    	handler.endElement(uri, localName, "posnumber");
	    	
	    	handler.startElement(uri, localName, "pawnids", null);
	    	ch=String.valueOf(transfer.getTagsStr()).toCharArray();
	    	handler.characters(ch, 0, ch.length);	
	    	handler.endElement(uri, localName, "pawnids");
	    	
	    	handler.endElement(uri, localName, "position");
	    }
	    
	    handler.endElement(uri, localName, "positions");
	    
	    handler.startElement(uri, localName, "userid", null);
    	char[] ch_userid = LoginResponseLab.get(context).getLoginResponse().getUserid().toCharArray();
    	handler.characters(ch_userid, 0, ch_userid.length);	
    	handler.endElement(uri, localName, "userid");
    	
    	handler.startElement(uri, localName, "username", null);
    	char[] ch_username = LoginResponseLab.get(context).getLoginResponse().getUsername().toCharArray();
    	handler.characters(ch_username, 0, ch_username.length);	
    	handler.endElement(uri, localName, "username");
    	
	    handler.endElement(uri, localName, "root");
	    handler.endDocument();
		return writer.toString();
	}
	
	public String req_transfer_plan_xml() throws Exception{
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
    	char[] ch_type = String.valueOf(LoginResponseLab.get(context).getLoginResponse().getUserid()).toCharArray();
    	handler.characters(ch_type, 0, ch_type.length);	
    	handler.endElement(uri, localName, "umcode");
    	
    	
    	
    	handler.startElement(uri, localName, "orgid", null);
    	char[] ch_username = LoginResponseLab.get(context).getLoginResponse().getOrgid().toCharArray();
    	handler.characters(ch_username, 0, ch_username.length);	
    	handler.endElement(uri, localName, "orgid");
    	
    	handler.startElement(uri, localName, "userid", null);
    	char[] ch_userid = LoginResponseLab.get(context).getLoginResponse().getUserid().toCharArray();
    	handler.characters(ch_userid, 0, ch_userid.length);	
    	handler.endElement(uri, localName, "userid");
    	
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
		
		 String transfersid="";//计划ID
		 String transfersname="";
		 String scope="";//描述
		 String number="";//计划包含标签数量
		 String username="";//用户名
		 String tag_id="";//标签ID
		 String posi_now="";//历史位置
		 String posi_new="";//目标位置
		 String outuser = "";//借款人
		 String create_date="";//计划日期
		 String finish_date="0";//完成时
		 String state="";//状态
		 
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
			System.out.println("endElement");
			
			 if(localName.equals("transfersid"))
			{
				 transfersid=builder.toString();
				 System.out.println("transfersid:"+transfersid);
			}
			if(localName.equals("transfersname"))
			{
				transfersname=builder.toString();
				
			}
			else if(localName.equals("scope"))
			{
				scope=builder.toString();
			}
			else if(localName.equals("number"))
			{
				number=builder.toString();
			}
			else if(localName.equals("username"))
			{
				username=builder.toString();
			}
			else if(localName.equals("pawnids"))
			{
				pawnids=builder.toString();
			}
			else if(localName.equals("date"))
			{
				create_date=builder.toString();
				
			}
			else if(localName.equals("plan"))
			{	
				if(!new BigDBFactory(context).existTransferPlan(transfersid))
				{
					new BigDBFactory(context).saveTransferPlanInfo(transfersid,transfersname, "0", "0",number,create_date, "0");
					for(String temp:pawnids.split("#"))
					{
						
						String[] temp2=temp.split("_");
						System.out.println("pawnids"+temp2.length);
						tag_id=temp2[0];
						posi_now=temp2[1];
						outuser=temp2[2];
						/**
						 * 在这里插入数据到数据库！！
						 */
						if(mark!=size-1)
						{
						    isFull500=false;
							ContentValues cv=new ContentValues();
							cv.put("transfersid",transfersid);//计划ID
							cv.put("planname",transfersname);//描述
							cv.put("scope",scope);//类型
							cv.put("number",number);//计划包含标签数量
							cv.put("username",username);//用户名
							cv.put("tag_id",tag_id);//计划日期
							cv.put("posi_now",posi_now);//标签ID
							cv.put("posi_new",0);//仓位ID
							cv.put("outuser",outuser) ;
							cv.put("date_create",create_date);//完成时
							cv.put("date_finish",finish_date);//完成时
							cv.put("state",0);//完成时
							cvs.add(cv);
							mark++;
						}
						else
						{
							
							ContentValues cv=new ContentValues();
							cv.put("transfersid",transfersid);//计划ID
							cv.put("planname",transfersname);//描述
							cv.put("scope",scope);//类型
							cv.put("number",number);//计划包含标签数量
							cv.put("username",username);//用户名
							cv.put("tag_id",tag_id);//计划日期
							cv.put("posi_now",posi_now);//标签ID
							cv.put("posi_new",posi_new);//仓位ID
							cv.put("outuser",outuser) ;
							cv.put("date_create",create_date);//完成时
							cv.put("date_finish",finish_date);//完成时
							cv.put("state",0);//完成时
							cvs.add(cv);
							new BigDBFactory(context).saveTransferAll(cvs);
							cvs=new ArrayList<ContentValues>();
							mark=0;
							isFull500=true;						 
						}
					}
					if(!isFull500)
					{
						new BigDBFactory(context).saveTransferAll(cvs);
					}
				      
				}
			}
		}
	}
}
