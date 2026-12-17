package com.ciric.thread;
import java.util.ArrayList;
import java.util.List;
import org.apache.http.NameValuePair;
import org.apache.http.message.BasicNameValuePair;
import com.ciric.util.HttpUtil;
import com.ciric.util.Messager;
import android.os.Handler;
import android.util.Log;

public class HttpClientThread implements  Runnable
{

	private String url;
	private Handler mHandler;
	private int what;
	private String data;
	public HttpClientThread(String url,Handler mHandler,String data,int what)
	{
		super();
		this.url=url;
		this.mHandler=mHandler;
		this.what=what;
		this.data=data;
	}
	public void run() {
		int arg1=0;
		Object obj=null;
		try
		{
			Log.e("url", url);
			List<NameValuePair> params=new ArrayList<NameValuePair>();
			params.add(new BasicNameValuePair("requestData", data));
			obj=HttpUtil.queryStringForPost(params,url);
		}catch(Exception e)
		{
			obj = e.toString();
			arg1=-1;
			e.printStackTrace();
		}
		finally
		{
			Messager.send(mHandler, what, arg1, obj);
		}
	}
	protected void callConnection()
	{
		
	}
	private String TAG="HttpClientThread";
}
