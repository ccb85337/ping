package com.ciric.http;

import java.io.IOException;
import java.util.concurrent.TimeUnit;

import okhttp3.Call;
import okhttp3.Callback;
import okhttp3.FormBody;
import okhttp3.MediaType;
import okhttp3.OkHttpClient;
import okhttp3.Request;
import okhttp3.RequestBody;
import okhttp3.Response;

public class RequestData {
    myCallback mcallback;//回调接口
    String url = "";//接口路径
    private static final String contentType = "application/json";

    public RequestData(myCallback listener) {
        this.mcallback = listener;
    }

    public void setUrl(String url1) {
        url = url1;
    }
    //定义回调接口
    public interface myCallback {
        void onSuccess(String response);

        void onFail(IOException e);
    }

    //使用GET方法
    public void get() {
        //连接网络要使用线程
        new Thread(new Runnable() {
            @Override
            public void run() {
                //GET方法要在路径上写好数据
                Request request = new Request.Builder()
                        .url(url)
                        .build();
                OkHttpClient client = new OkHttpClient.Builder()
                        //连接超时
                        .connectTimeout(1000, TimeUnit.SECONDS)
                        //写入超时
                        .writeTimeout(20, TimeUnit.SECONDS)
                        //读取超时
                        .readTimeout(20, TimeUnit.SECONDS)
                        .build();
                Call call = client.newCall(request);
                call.enqueue(new Callback() {
                    @Override
                    public void onFailure(Call call, IOException e) {
                        //失败做的一些处理
                        if (null != mcallback)
                            mcallback.onFail(e);
                    }

                    @Override
                    public void onResponse(Call call, Response response) throws IOException {
                        //获得返回数据
                        String res = response.body().string();
                        if (null != mcallback)
                            mcallback.onSuccess(res);
                    }
                });
            }
        }).start();
    }

    //使用POST方法
    public void post(final String param) {
        //连接网络要使用线程
        new Thread(new Runnable() {
            @Override
            public void run() {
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
                formBodyBuild.add("param", param);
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
                        if (null != mcallback)
                            mcallback.onFail(e);
                    }

                    @Override
                    public void onResponse(Call call, Response response) throws IOException {
                        //获得返回数据
                        String res = response.body().string();
                        if (null != mcallback)
                            mcallback.onSuccess(res);
                    }
                });
            }
        }).start();
    }

    //POST
    public void post(String url, String param) {
        new Thread(new Runnable() {
            @Override
            public void run() {
                OkHttpClient client = new OkHttpClient.Builder()
                        .connectTimeout(1000, TimeUnit.SECONDS)
                        .writeTimeout(20, TimeUnit.SECONDS)
                        .readTimeout(20, TimeUnit.SECONDS)
                        .build();
                FormBody.Builder formBodyBuild = new FormBody.Builder();
                formBodyBuild.add("param", param);
                Request request = new Request.Builder()
                        .url(url)
                        .post(formBodyBuild.build())
                        .addHeader("Content-Type", contentType)
                        .build();
                Call call = client.newCall(request);
                request.url();
                call.enqueue(new Callback() {
                    @Override
                    public void onFailure(Call call, IOException e) {
                        if (null != mcallback)
                            mcallback.onFail(e);
                    }

                    @Override
                    public void onResponse(Call call, Response response) throws IOException {
                        String res = response.body().string();
                        if (null != mcallback)
                            mcallback.onSuccess(res);
                    }
                });
            }
        }).start();
    }

    /**
     * HTTP接口-POST方式，请求参数形式为body-json形式
     *
     * @param url
     * @param jsonString
     * @return String
     */
    public void sendPostWithJson(String url, String jsonString) throws IOException {
        OkHttpClient client = new OkHttpClient().newBuilder().build();
        RequestBody body = RequestBody.create(MediaType.parse("application/json; charset=utf-8"), jsonString);
        Request request = new Request.Builder()
                .post(body)
                .url(url)
                .build();
        Call call = client.newCall(request);
        request.url();
        call.enqueue(new Callback() {
            @Override
            public void onFailure(Call call, IOException e) {
                if (null != mcallback)
                    mcallback.onFail(e);
            }

            @Override
            public void onResponse(Call call, Response response) throws IOException {
                String res = response.body().string();

                if (null != mcallback)
                    mcallback.onSuccess(res);
            }

        });
    }
}
