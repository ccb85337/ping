package com.tangjn.mydialog;

import java.io.InputStream;

import com.ciric.activity.R;
import com.ciric.util.InventoryUtil;

import android.app.Dialog;
import android.content.Context;
import android.os.Bundle;
import android.text.Html;
import android.util.DisplayMetrics;
import android.util.Log;
import android.view.KeyEvent;
import android.view.LayoutInflater;
import android.view.View;
import android.view.Window;
import android.view.WindowManager;
import android.widget.Button;
import android.widget.TextView;
import android.widget.Toast;

public class DialogUpdateInfo extends Dialog{
	private Context context;
	private static TextView TvInfo;
	public DialogUpdateInfo(Context _context) {
		super(_context);
		// TODO Auto-generated constructor stub
		context = _context;		
	}
	@Override
	protected void onCreate(Bundle savedInstanceState) {
		// TODO Auto-generated method stub
		super.onCreate(savedInstanceState);
		init();
	}


	public interface OnClickListener {	   
    	public void stop();
    }
     
    public void init(){
		LayoutInflater inflater = LayoutInflater.from(context);
		View view = inflater.inflate(R.layout.popwindow_inventory_helper, null);
		setContentView(view);
		initView(view);
		Window dialogWindow = getWindow();
		WindowManager.LayoutParams lp = dialogWindow.getAttributes();
		DisplayMetrics d = context.getResources().getDisplayMetrics(); 
		lp.width 	= (int) (d.widthPixels * 1); 
		lp.height 	= (int) (d.heightPixels * 1); 
		dialogWindow.setAttributes(lp);
    }
    
    public void initView(View v){
    	TvInfo = (TextView)v.findViewById(R.id.help_info);
    	InputStream inputStream = context.getResources().openRawResource(R.raw.updatelog);
		String info = InventoryUtil.getStringGBK(inputStream);
		TvInfo.setText(Html.fromHtml(info.toString()));
    }
	@Override
	public void onBackPressed() {
		// TODO Auto-generated method stub
		super.onBackPressed();
		
	}
}
