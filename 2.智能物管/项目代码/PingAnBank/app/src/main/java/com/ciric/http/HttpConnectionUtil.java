package com.ciric.http;

import android.content.Context;
import android.util.Log;

import org.apache.http.HttpEntity;
import org.apache.http.HttpResponse;
import org.apache.http.client.HttpClient;
import org.apache.http.client.methods.HttpPost;
import org.apache.http.entity.StringEntity;
import org.apache.http.impl.client.DefaultHttpClient;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.io.OutputStreamWriter;
import java.net.HttpURLConnection;
import java.net.URL;

public class HttpConnectionUtil {

//    encryptPwdFun:function(pkx,pky,pwd){
//        let msgData = window.CryptoJS.enc.Utf8.parse(pwd):
//        let xHex = pkx,
//        let yHex = pky;
//        let cipherMode = window.SM2CipherMode.C1C3C2;
//        let SM2Ci = window.SM2Cipher,
//        let cipher new SM2Ci(cipherMode);
//        let userKey cipher.CreatePoint(xHex,yHex);
//        msgData = cipher.GetWords(msgData.toString0):
//        let encryptData = cipher.Encrypt(userKey,msgData);
//        return encryptData.toUpperCase();
//    }

    public String Post(String string, String get)//string POST参数,get 请求的URL地址,context 联系上下文
    {
        String html;
        try {
            String urldizhi=get; //请求地址
            URL url=new URL(urldizhi);
            HttpURLConnection conn = (HttpURLConnection) url.openConnection();
            conn.setConnectTimeout(50000);//超时时间
            conn.setRequestMethod("POST");
            conn.setDoOutput(true);
            conn.setRequestProperty("Content-Type", "application/json");
//      conn.setRequestProperty("User-Agent", Other.getUserAgent(context));
            OutputStreamWriter out = new OutputStreamWriter(conn.getOutputStream());
            out.write(string);
            out.flush();
            out.close();

            InputStream inputStream=conn.getInputStream();
            byte[] data=StreamTool.read(inputStream);
            html = new String(data, "utf-8");

        } catch (Exception e) {
            System.out.println("-----"+e);
            String string2="{\"success\":-1}";
            return string2;
        }
        return html;
    }
}
