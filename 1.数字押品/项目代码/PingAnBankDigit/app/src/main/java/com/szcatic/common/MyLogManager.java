/**
 * 
 */
package com.szcatic.common;

import java.io.ByteArrayOutputStream;
import java.io.FileInputStream;
import java.io.FileNotFoundException;
import java.io.IOException;

import android.content.Context;

import com.ciric.util.FileUtil;
import com.ciric.util.Tools;

/**
 * <p>@author tangjn</p>
 * <p>@date 2016-9-5</p>
 */
public class MyLogManager
{
	private Context context;
	public MyLogManager(Context ctx){
		this.context = ctx;
	}
	public int getLogFileSize_KB(String fileName){
		int kbs = 0;
		try
		{
			FileInputStream inputStream = context.openFileInput(fileName);
			byte[] bytes = new byte[1024];
			while (inputStream.read(bytes) != -1)
			{
				kbs++;
			}
			inputStream.close();
		} catch (FileNotFoundException e)
		{
			e.printStackTrace();
		} catch (IOException e)
		{
			e.printStackTrace();
		}
		return kbs;
	}
	
	public void deleteLogFile(String fileName){
		context.deleteFile(fileName);
	}
	
	public boolean copyLogFileToSDCard(String folder,String fileName){
		try
		{
			FileInputStream inputStream = context.openFileInput(fileName);
			byte[] bytes = new byte[1024];
			ByteArrayOutputStream arrayOutputStream = new ByteArrayOutputStream();
			while (inputStream.read(bytes) != -1)
			{
				arrayOutputStream.write(bytes, 0, bytes.length);
			}
			inputStream.close();
			arrayOutputStream.close();
			String content = new String(arrayOutputStream.toByteArray());
			FileUtil.EXTERNAL_STORAGE_WriteFileToSDCard(content, 
					folder, "znwg_"+Tools.getFormatTimeAs_yyyy_MM_dd_HH_mm()+".txt");
		} catch (FileNotFoundException e)
		{
			e.printStackTrace();
			return false;
		} catch (IOException e)
		{
			e.printStackTrace();
			return false;
		}finally{
			
		}
		return true;
	}

}
