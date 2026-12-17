package com.ciric.activity;

import java.util.regex.Matcher;
import java.util.regex.Pattern;

import android.app.Activity;
import android.content.Context;
import android.content.SharedPreferences;
import android.content.SharedPreferences.Editor;
import android.os.Bundle;
import android.view.MotionEvent;
import android.view.View;
import android.view.View.OnClickListener;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.Toast;

public class IpPortActivity extends Activity {

	private LinearLayout layout;
	private EditText ipPort;
	protected void onCreate(Bundle savedInstanceState) {
		super.onCreate(savedInstanceState);
		setContentView(R.layout.ip_port_dialog);
		ipPort = (EditText)findViewById(R.id.ip_port_edittext);
		layout=(LinearLayout)findViewById(R.id.ip_port_layout);
		SharedPreferences preferences=getSharedPreferences("mySetting", Context.MODE_PRIVATE);
		ipPort.setText(preferences.getString("ipPort", "rsb.pingan.com.cn").toString());
		layout.setOnClickListener(new OnClickListener() {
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
		Editor editor=shareData.edit();
		if(!ipPort.getText().toString().equals("")){
			editor.putString("ipPort", ipPort.getText().toString().trim());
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
	public void IpPortExitBtnOnClick(View view){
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
