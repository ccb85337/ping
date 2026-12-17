package com.ciric.util;

import java.io.ByteArrayOutputStream;
import java.io.File;
import java.io.FileInputStream;
import java.io.FileNotFoundException;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.InputStreamReader;
import java.io.OutputStreamWriter;

import android.content.Context;
import android.os.Environment;
import android.util.Log;

public class FileUtil {
/*********
 * 判断SD卡是否存??
 * @return
 */
	public static boolean sdCardIfExist(){
//		return Environment.getExternalStorageState().equals(Environment.MEDIA_MOUNTED);
		return true;
	}
/**********
 * 写文件到内部存储的方??
 * @param context
 * @param fileName
 * @param writestr
 * @throws IOException
 */
	public static  void INTERNAL_STORAGE_writeFile(Context context,String fileName,String writestr) 
			throws IOException{   
		try{   
			FileOutputStream fout =context.openFileOutput(fileName, context.MODE_PRIVATE);   
			byte [] bytes = writestr.getBytes();   
			fout.write(bytes);   		  
			fout.close();   
		}   
		catch(Exception e){   
			e.printStackTrace();   
		}   
	}
/************
 * 从内部存储读文件的方??
 * @param context
 * @param fileName
 * @return
 * @throws IOException
 */
	public static  String INTERNAL_STORAGE_readFile(Context context,String fileName) 
			throws IOException{   			
		FileInputStream fis = context.openFileInput(fileName);
	    ByteArrayOutputStream baos = new ByteArrayOutputStream();
	    byte[] data = new byte[1024];
	    int len = -1;
	    while ((len = fis.read(data)) != -1) {
	        baos.write(data, 0, len);
	    }
	    return new String(baos.toByteArray());  
	}
/************************************
 * 从SD卡读出文件数据的方法	
 * @return
 */
	public static String  EXTERNAL_STORAGE_ReadFileFromSDCard(String fileName){
		//文件的文??
		String s="";
		//判断SD卡是否存??
		if(FileUtil.sdCardIfExist()){
			//获取SD??
			File sdCard = Environment.getExternalStorageDirectory();
			//文件路径
			File file = new File(sdCard.getAbsolutePath()+"/FB/"+fileName);
			if(file.exists()){
				try {
					//File file = new File(dir,"/");
					FileInputStream fi = new FileInputStream(file);
					InputStreamReader isReader = new InputStreamReader(fi);
					char buffer[] = new char[1024];
					int charReaded = 0;
					while((charReaded=isReader.read(buffer))>0){
						String str = String.copyValueOf(buffer, 0, charReaded);
						s+=str;
						buffer = new char[1024];
					}
					isReader.close();
					fi.close();
					
				} catch (FileNotFoundException e) {
					// TODO Auto-generated catch block
					e.printStackTrace();
				} catch (IOException e) {
					// TODO Auto-generated catch block
					e.printStackTrace();
				}
			}else{
				Log.e("file info:","file卡不存在");
			}
		}else{
			Log.e("SD info:","SD卡不存在");
		}
		return s;
	}
/***********************************************************
 * 把数据写入SD卡文件的方法	
 * @param text
 * @return
 */
	public static String EXTERNAL_STORAGE_WriteFileToSDCard(String text,String folder,String fileName){
		//写文件是否成功的消息
		String msg="";
		//判断SD卡是否存在
		if(FileUtil.sdCardIfExist()){
			//获取SD路径
			File sdCard = Environment.getExternalStorageDirectory();
			//文件路径
			File dir = new File(sdCard.getAbsolutePath()+"/"+folder);
			Log.e("path:", dir.getAbsolutePath());
			Log.e("fileName:",fileName);
			//如果文件不存??
			if(!dir.exists()){
				//创建
				dir.mkdirs();
			}else{
				//what to do
				
			}
			//文件操作
			try {
				File file = new File(dir,"/"+fileName);
				FileOutputStream fo = new FileOutputStream(file);
				OutputStreamWriter oswriter = new OutputStreamWriter(fo);		
				oswriter.write(text);
				oswriter.flush();
				oswriter.close();
				fo.close();
				msg = "SUCCESS";
			} catch (FileNotFoundException e) {
				// TODO Auto-generated catch block
				e.printStackTrace();
				msg = "ERROR";
			} catch (IOException e) {
				// TODO Auto-generated catch block
				e.printStackTrace();
				msg = "ERROR";
			}
		}else{
			Log.e("SD info:","SD卡不存在");
			msg = "ERROR";
		}
		return msg;
	}
	
	/**
	 * 写日志
	 * @param text
	 * @param folder
	 * @param fileName
	 * @return
	 */
	public static String EXTERNAL_STORAGE_AppendTextToFile(String text,String folder,String fileName){
		//写文件是否成功的消息
		String msg="";
		//判断SD卡是否存在
		if(FileUtil.sdCardIfExist()){
			//获取SD路径
			File sdCard = Environment.getExternalStorageDirectory();
			//文件路径
			File dir = new File(sdCard.getAbsolutePath()+"/FB/"+folder);
			Log.e("path:", dir.getAbsolutePath());
			Log.e("fileName:",fileName);
			//如果文件不存在
			if(!dir.exists()){
				//创建
				dir.mkdirs();
			}else{
				//what to do
				
			}
			//文件操作
			try {
				File file = new File(dir,"/"+fileName);
				FileOutputStream fo = new FileOutputStream(file);
				OutputStreamWriter oswriter = new OutputStreamWriter(fo);		
				oswriter.append(text);
				oswriter.flush();
				oswriter.close();
				fo.close();
				msg = "SUCCESS";
			} catch (FileNotFoundException e) {
				// TODO Auto-generated catch block
				e.printStackTrace();
				msg = "ERROR";
			} catch (IOException e) {
				// TODO Auto-generated catch block
				e.printStackTrace();
				msg = "ERROR";
			}
		}else{
			Log.e("SD info:","SD卡不存在");
			msg = "ERROR";
		}
		return msg;
	}
	
/**************************************
 * 获取存储器的状态
 */
	public static void storageState(){
//		Log.e("getExternalStorageState():",Environment.getExternalStorageState().toString());
		Log.e("getDataDirectory():",Environment.getDataDirectory().toString());
		Log.e("getDownloadCacheDirectory():",Environment.getDownloadCacheDirectory().toString());
		Log.e("getExternalStorageDirectory():",Environment.getExternalStorageDirectory().toString());
		Log.e("getRootDirectory():",Environment.getRootDirectory().toString());
		//Log.e("isExternalStorageEmulated():",String.valueOf(Environment.isExternalStorageEmulated()));
		//Log.e("isExternalStorageRemovable():",String.valueOf(Environment.isExternalStorageRemovable()));
//		Log.e("getExternalStorageState:",Environment.getExternalStorageState().toString());
//		Log.e("getExternalStorageState:",Environment.getExternalStorageState().toString());
//		Log.e("getExternalStorageState:",Environment.getExternalStorageState().toString());
	}
}
