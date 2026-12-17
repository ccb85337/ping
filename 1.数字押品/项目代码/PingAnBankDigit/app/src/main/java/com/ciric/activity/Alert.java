package com.ciric.activity;
import android.app.Activity;
import android.content.Intent;
import android.os.Bundle;
import android.util.Log;
import android.view.KeyEvent;
import android.view.View;
import android.widget.TextView;
import android.widget.Toast;
public class Alert extends BaseActivity {
	private TextView infoView;
	private String info;
	@Override
	protected void onCreate(Bundle savedInstanceState) {
		super.onCreate(savedInstanceState);
		setContentView(R.layout.alert_dialog);
		//getWindow().addFlags(0x80000000);
		infoView  = (TextView)findViewById(R.id.alert_view);
		Bundle extras = getIntent().getExtras(); 
		info = extras.getString("info"); 
		infoView.setText(info);
	}	
	protected void onNewIntent(Intent intent) {
		// TODO 自动生成的方法存根
		super.onNewIntent(intent);
		Log.e("Tag", "---onNewIntent---"); 
	    if (intent.getBooleanExtra("isExit", false)) {  
	       this.finish();
	    }
	}

	public void alertbutton1(View v) {  
    	this.finish();    	
      }  
	@Override
	public boolean onKeyDown(int keyCode, KeyEvent event) {
		// TODO Auto-generated method stub
		Log.e("键值：", keyCode+"");
		
		if( keyCode == KeyEvent.KEYCODE_HOME){//条码扫描
			Toast.makeText(getApplicationContext(),"home",Toast.LENGTH_LONG).show();
			return true;
		}
		
		if(keyCode  == KeyEvent.KEYCODE_BACK){
			finish();
		}
		return super.onKeyDown(keyCode, event);
		
		
	}
}

