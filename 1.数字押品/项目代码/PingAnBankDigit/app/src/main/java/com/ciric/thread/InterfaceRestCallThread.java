package com.ciric.thread;

import android.os.Handler;
import android.os.Message;
import android.util.Log;
import com.ciric.util.HttpUtil;
import java.io.IOException;
import java.io.InputStream;
import org.apache.http.HttpEntity;
import org.apache.http.HttpResponse;
import org.apache.http.client.methods.HttpPost;
import org.apache.http.impl.client.DefaultHttpClient;
import org.xmlpull.v1.XmlPullParser;

/* loaded from: classes.dex */
public class InterfaceRestCallThread extends Thread {
	private Handler handler;
	private String url;
	private int what;

	public InterfaceRestCallThread(String mhttp, Handler mhandler, int mwhat) {
		this.handler = mhandler;
		this.url = mhttp;
		this.what = mwhat;
	}

	@Override // java.lang.Thread, java.lang.Runnable
	public void run() {
		super.run();
		callRestInterface();
	}

	public void callRestInterface() {
		Message msg = new Message();
		msg.what = this.what;
		try {
			String result = XmlPullParser.NO_NAMESPACE;
			DefaultHttpClient defaultHttpClient = new DefaultHttpClient();
			HttpPost httpPost = new HttpPost(url);
			try {
				defaultHttpClient.getParams().setParameter("http.connection.timeout", Integer.valueOf((int) HttpUtil.REQUEST_TIMEOUT));
				HttpResponse response = defaultHttpClient.execute(httpPost);
				Log.e("œ¬‘ÿ«Î«Û",url);
				if (response.getStatusLine().getStatusCode() == 200) {
					result = XmlPullParser.NO_NAMESPACE;
					HttpEntity entity = response.getEntity();
					InputStream is = entity.getContent();
					byte[] b = new byte[1024];
					while (true) {
						int j = is.read(b);
						if (j == -1) {
							break;
						}
						result = String.valueOf(result) + new String(b, 0, j);
					}
				}
			} catch (IOException e) {
				e.printStackTrace();
			}
			msg.obj = result;
			handler.sendMessage(msg);
		} catch (Throwable e2) {
			new RuntimeException(e2);
			msg.obj = "ERROR";
			handler.sendMessage(msg);
		}
	}
}
