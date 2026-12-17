package com.ciric.util;

import java.io.BufferedWriter;
import java.io.ByteArrayOutputStream;
import java.io.File;
import java.io.FileInputStream;
import java.io.FileNotFoundException;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.OutputStreamWriter;
import java.sql.Timestamp;
import java.text.SimpleDateFormat;
import java.util.Date;

import android.content.Context;
import android.os.Environment;
import android.provider.ContactsContract.Contacts.Data;
import android.util.Log;

public class Tools
{
	// 写日志到SDCard方法
	public static void writeLogSDCard(String location, String conent)
	{
		Log.e("ss", conent);
		BufferedWriter out = null;
		File sdCard = Environment.getExternalStorageDirectory();
		try
		{
			Log.e("path", sdCard.getAbsolutePath().toString());
			File directory = new File(sdCard.getAbsolutePath() + "/tobaccoLog");
			if (!directory.exists())
			{
				directory.mkdirs();
			}
			out = new BufferedWriter(new OutputStreamWriter(
					new FileOutputStream(sdCard.getAbsolutePath()
							+ "/tobaccoLog/log.txt", true)));
			Date dt = new Date();
			out.write(dt.toLocaleString() + " /" + location + " /" + conent
					+ "\n\n");
		} catch (Exception e)
		{
			e.printStackTrace();
		} finally
		{
			try
			{
				out.close();
			} catch (Exception e)
			{
				e.printStackTrace();
			}
		}
	}

	public static void writeFile(Context context, String fileName,
			String writestr) throws IOException
	{
		try
		{

			FileOutputStream fout = context.openFileOutput(fileName,
					context.MODE_APPEND);

			byte[] bytes = writestr.getBytes();

			fout.write(bytes);

			fout.close();
		}

		catch (Exception e)
		{
			e.printStackTrace();
		}
	}

	public static String datefactory_ZH()
	{
		Date date = new Date();
		String date_str = date.toString();
		// int len = date_str.length();
		int index = date_str.indexOf("-");
		String y = (String) date_str.subSequence(0, index);
		String m = (String) date_str.substring(index + 1, index + 3);
		String d = (String) date_str.substring(index + 4, index + 6);
		int yy = Integer.parseInt(y);
		int mm = Integer.parseInt(m);
		int dd = Integer.parseInt(d);
		y = String.valueOf(yy);
		m = String.valueOf(mm);
		d = String.valueOf(dd);

		int index_t = date_str.indexOf(":");
		String h = (String) date_str.substring(index_t - 2, index_t);
		String M = (String) date_str.substring(index_t + 1, index_t + 3);
		// date_str = y+"年"+m+"月"+d+"日";
		date_str = y + "年" + m + "月" + d + "日" + " " + h + "时" + M + "分";
		return date_str;
	}

	public static void writeLog(Context context, String content)
	{
		Date date = new Date();
		long ms = date.getTime();
		Timestamp ts = new Timestamp(ms);
		String time = ts.toString();
		try
		{
			Tools.writeFile(context, "znwg.log", time + content);
		} catch (IOException e)
		{
			// TODO 自动生成的 catch 块
			e.printStackTrace();
		}
	}
	
	public static String getFormatTimeAs_yyyy_MM_dd_HH_mm() {
		Date date = new Date();
		SimpleDateFormat dateformat = new SimpleDateFormat("yyyy年MM月dd日HH时mm分");
		return dateformat.format(date);
	}

	public static void emptyLog(Context context,String fileName){
		context.deleteFile(fileName);
	}

	public static boolean copyLog(Context context,String folder,String fileName)
	{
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
					folder, "znwg_"+getFormatTimeAs_yyyy_MM_dd_HH_mm()+".txt");
		} catch (FileNotFoundException e)
		{
			e.printStackTrace();
			return false;
		} catch (IOException e)
		{
			e.printStackTrace();
			return false;
		}catch(Exception e)
		{
			e.printStackTrace();
			return false;
		}
		finally{
			
		}
		return true;
	}
}
