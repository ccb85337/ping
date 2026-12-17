package com.ciric.util;

import java.io.IOException;
import java.io.UnsupportedEncodingException;
import java.util.List;

import org.apache.http.HttpEntity;
import org.apache.http.HttpResponse;
import org.apache.http.NameValuePair;
import org.apache.http.client.ClientProtocolException;
import org.apache.http.client.HttpClient;
import org.apache.http.client.entity.UrlEncodedFormEntity;
import org.apache.http.client.methods.HttpGet;
import org.apache.http.client.methods.HttpPost;
import org.apache.http.impl.client.DefaultHttpClient;
import org.apache.http.params.BasicHttpParams;
import org.apache.http.params.CoreConnectionPNames;
import org.apache.http.params.HttpConnectionParams;
import org.apache.http.protocol.HTTP;
import org.apache.http.util.EntityUtils;

import android.util.Log;
/**
 * Http访问网络方法
 * @author shark
 *
 */
public class HttpUtil {
	// 基本url
	public static  String BASE_URL="http://192.168.6.124:8080/";
	public static final int REQUEST_TIMEOUT = 10*1000;//设置请求超时10秒钟  
    public static final int SO_TIMEOUT = 30*1000;  //设置等待数据超时时间30秒钟  
	/**
	 * 
	 * @param 网络路径
	 * @return 返回Get类型请求
	 */
	private static HttpGet getHttpGet(String url){
		HttpGet request = new HttpGet(url);
		 return request;
	}
	/**
	 * 
	 * @param url网络路径
	 * @return 返回Post类型请求
	 */
	public static HttpPost getHttpPost(String url){
		 HttpPost request = new HttpPost(url);
		 return request;
	}
	/**
	 * 
	 * @param request httpGet请求
	 * @return response 请求响应 
	 * @throws ClientProtocolException 解析响应返回异常
	 * @throws IOException io异常
	 */
	public static HttpResponse getHttpResponse(HttpGet request) throws ClientProtocolException, IOException{
//		MultiThreadedHttpConnectionManager manager = new MultiThreadedHttpConnectionManager
		 BasicHttpParams httpParams = new BasicHttpParams(); 
		    HttpConnectionParams.setConnectionTimeout(httpParams, REQUEST_TIMEOUT);  
		    HttpConnectionParams.setSoTimeout(httpParams, SO_TIMEOUT);  
		    HttpClient client=new DefaultHttpClient(httpParams);
		HttpResponse response = client.execute(request);
		return response;
	}
	/**
	 * 
	 * @param request HttpPose参数
	 * @return response HttpPose类型参数
	 * @throws ClientProtocolException解析响应返回异常
	 * @throws IOException解析响应返回异常
	 */
	public static HttpResponse getHttpResponse(HttpPost request) throws ClientProtocolException, IOException{
		HttpResponse response = new DefaultHttpClient().execute(request);
		return response;
	}
	
	/**
	 * 
	 * @param url 网路路径
	 * @return result post类型访问网络，返回得到String类型参数
	 */
	public static String queryStringForPost(String url){
		// 请求对象request
		HttpPost request = HttpUtil.getHttpPost(url);
		String result = null;
		try {
			// 执行请求，返回response
			HttpResponse response = HttpUtil.getHttpResponse(request);
			// 判断请求响应结果类型
			if(response.getStatusLine().getStatusCode()==200){
				// 正常响应
				result = EntityUtils.toString(response.getEntity());
				return result;
			}
		} catch (ClientProtocolException e) {
			e.printStackTrace();
			result = "0";//响应异常
			return result;
		} catch (IOException e) {
			e.printStackTrace();
			result = "-1";//网络异常
			return result;
		}
        return null;
    }
	/**
	 * 
	 * @param request http请求
	 * @return 网络请求返回的结果String类型
	 */
	public static String queryStringForPost(HttpPost request){
		String result = null;
		try {
			//http响应
			HttpResponse response = HttpUtil.getHttpResponse(request);
			// 响应参数
			if(response.getStatusLine().getStatusCode()==200){
				//获取结果
				result = EntityUtils.toString(response.getEntity());
				return result;
			}
		} catch (ClientProtocolException e) {
			e.printStackTrace();
			result = "0";
			return result;
		} catch (IOException e) {
			e.printStackTrace();
			result = "-1";
			return result;
		}
        return null;
    }
	/**
	 * 
	 * @param url 网络路径
	 * @return 返回String类型结果
	 */
	public static  String queryStringForGet(String url){
		// HttpGet 请求
		HttpGet request = HttpUtil.getHttpGet(url);
		String result = null;
		try {
			// Http请求响应
			HttpResponse response = HttpUtil.getHttpResponse(request);
			// 正常响应
			if(response.getStatusLine().getStatusCode()==200){
				// 结果
				result = EntityUtils.toString(response.getEntity());
				return result;
			}
		} catch (ClientProtocolException e) {
			e.printStackTrace();
			result = "0";
			return result;
		} catch (IOException e) {
			e.printStackTrace();
			result = "-1";
			return result;
		}
        return null;
    }
	 

/**
      * 访问数据库并返回JSON数据字符串
 * @param <NamePairValue>
      * 
      * @param params 向服务器端传的参数
      * @param url
      * @return
      * @throws Exception
      */

/**
      * 访问数据库并返回JSON数据字符串
      * 
      * @param params 向服务器端传的参数
      * @param url
      * @return
      * @throws Exception
      */
     public static String queryStringForPost(List<NameValuePair> params, String url)
             throws Exception {
         String result = null;
         // 获取HttpClient对象
         HttpClient httpClient = new DefaultHttpClient();
         // 新建HttpPost对象
         HttpPost httpPost = new HttpPost(url);
         if (params != null) {
             // 设置字符集
             HttpEntity entity = new UrlEncodedFormEntity(params, HTTP.UTF_8);
             // 设置参数实体
             httpPost.setEntity(entity);
         }

         // 连接超时
         httpClient.getParams().setParameter(
                 CoreConnectionPNames.CONNECTION_TIMEOUT, 10000);
         // 请求超时
         httpClient.getParams().setParameter(CoreConnectionPNames.SO_TIMEOUT,
                 20000);
         // 获取HttpResponse实例
         HttpResponse httpResp = httpClient.execute(httpPost);
         // 判断是够请求成功
         if (httpResp.getStatusLine().getStatusCode() == 200) {
             // 获取返回的数据
             result = EntityUtils.toString(httpResp.getEntity(), "UTF-8");
         } else {
             Log.i("HttpPost", "HttpPost方式请求失败");
         }
         return result;
     }

}
