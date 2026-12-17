package com.ciric.activity;

import android.app.Activity;
import android.content.Context;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.view.MotionEvent;
import android.view.View;
import android.widget.EditText;
import android.widget.LinearLayout;

import java.util.regex.Matcher;
import java.util.regex.Pattern;

public class DomainNameActivity extends Activity {

    private LinearLayout layout;
    private EditText etDomainName;
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.domain_name_dialog);
        etDomainName = (EditText)findViewById(R.id.domain_name_edittext);
        layout=(LinearLayout)findViewById(R.id.domain_name_layout);
        SharedPreferences preferences=getSharedPreferences("mySetting", Context.MODE_PRIVATE);
        etDomainName.setText(preferences.getString("domainName", "bfiles.pingan.com.cn").toString());
        layout.setOnClickListener(new View.OnClickListener() {
            public void onClick(View v) {
                // TODO Auto-generated method stub
//				Toast.makeText(getApplicationContext(), "提示：点击窗口外部关闭窗口！",
//						Toast.LENGTH_SHORT).show();
            }
        });
    }
    @Override
    public boolean onTouchEvent(MotionEvent event){
        finish();
        return true;
    }
    //确定按钮监听
    public void IpPortSureBtnOnClick(View view){
        SharedPreferences shareData=getSharedPreferences("mySetting",Context.MODE_PRIVATE);
        SharedPreferences.Editor editor=shareData.edit();
        if(!etDomainName.getText().toString().equals("")){
            editor.putString("domainName", etDomainName.getText().toString().trim());
            editor.commit();
            this.finish();
//			if(isboolIp(ipPort.getText().toString()))
//			{
//				editor.putString("ipPort", ipPort.getText().toString());
//				editor.commit();
//				Toast.makeText(this, "IP设定成功!", Toast.LENGTH_SHORT).show();
//				this.finish();
//			}
//			else
//			{
//				Toast.makeText(this, "IP格式不正确!", Toast.LENGTH_SHORT).show();
//			}
        }
    }
    //取消按钮监听
    public void DomainNameExitBtnOnClick(View view){
        this.finish();
    }
    //ip和端口格式检查,(正确格式:192.168.100.100:80)
    public boolean isboolIp(String ipAddress){
        String ip =  "^(1\\d{2}|2[0-4]\\d|25[0-5]|[1-9]\\d|[1-9])\\."
                + "(1\\d{2}|2[0-4]\\d|25[0-5]|[1-9]\\d|\\d)\\."
                + "(1\\d{2}|2[0-4]\\d|25[0-5]|[1-9]\\d|\\d)\\."
                + "(1\\d{2}|2[0-4]\\d|25[0-5]|[1-9]\\d|\\d)\\:\\d{1,5}$";
        Pattern pattern = Pattern.compile(ip);
        Matcher matcher = pattern.matcher(ipAddress);
        return matcher.matches();
    }
}
