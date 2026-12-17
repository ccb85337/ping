package com.ciric.util;

import android.os.Handler;
import android.os.Message;

import com.alibaba.fastjson.JSON;
import com.ciric.bean.ResponseBean;
import com.ciric.http.StreamTool;

import org.xmlpull.v1.XmlPullParserException;

import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStreamWriter;
import java.net.HttpURLConnection;
import java.net.URL;
import java.util.concurrent.TimeUnit;

import okhttp3.Call;
import okhttp3.Callback;
import okhttp3.FormBody;
import okhttp3.OkHttpClient;
import okhttp3.Request;
import okhttp3.Response;

public class TokenService {
    private Handler mHandler;
    private String result;
    private String url;
    private int what;

    public TokenService(Handler mHandler, String url,int what) {
        this.mHandler = mHandler;
        this.url = url;
        this.what = what;
    }

    public void CallWebServiceLogin() {
        Message msg = new Message();
        msg.what = what;
        msg.arg1 = 0;

        try {
            OkHttpClient client = new OkHttpClient.Builder()
                    //连接超时
                    .connectTimeout(1000, TimeUnit.SECONDS)
                    //写入超时
                    .writeTimeout(20, TimeUnit.SECONDS)
                    //读取超时
                    .readTimeout(20, TimeUnit.SECONDS)
                    .build();
            //打包表单数据
            FormBody.Builder formBodyBuild = new FormBody.Builder();
            //key值根据需要自己定义
            formBodyBuild.add("param", "");
            //设置请求头
            Request request = new Request.Builder()
                    .url(url)
                    .post(formBodyBuild.build())
                    .build();
            Call call = client.newCall(request);
            request.url();
            call.enqueue(new Callback() {
                @Override
                public void onFailure(Call call, IOException e) {
                    //失败做的一些处理，比如连接失败
//                    if (null != mcallback)
//                        mcallback.onFail(e);
                    result = e.toString();
                    msg.arg1 = -1;
                }

                @Override
                public void onResponse(Call call, Response response) throws IOException {
                    //获得返回数据
                    String res = response.body().string();
                    result = res;
//                    if (null != mcallback)
//                        mcallback.onSuccess(res);
                }
            });



//            String html;
//            String urldizhi="https://" + url + "/consume/stp/emp/rfid-core-digit/znwg/service/MobileService/" + method; //请求地址
//            URL url=new URL(urldizhi);
//            HttpURLConnection conn = (HttpURLConnection) url.openConnection();
//            conn.setConnectTimeout(50000);//超时时间
//            conn.setRequestMethod("POST");
//            conn.setDoOutput(true);
//            conn.setRequestProperty("Content-Type", "application/json");
//            OutputStreamWriter out = new OutputStreamWriter(conn.getOutputStream());
//            out.write(loginInfo);
//            out.flush();
//            out.close();
//
//            InputStream inputStream=conn.getInputStream();
//            byte[] data= StreamTool.read(inputStream);
//            html = new String(data, "utf-8");
//
//            ResponseBean responseBean = JSON.parseObject(html, ResponseBean.class);
//            if (!responseBean.getCode().equals("200")) {
//                result = responseBean.getMsg();
//                msg.arg1 = -1;
//            } else {
//                result = responseBean.getData();
//            }
            msg.obj = result;
        } catch (Exception e) {
            msg.arg1 = -1;
            e.printStackTrace();
            msg.obj = e;
        }
        mHandler.sendMessage(msg);
    }
}