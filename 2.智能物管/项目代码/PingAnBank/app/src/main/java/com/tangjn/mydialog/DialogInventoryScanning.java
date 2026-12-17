package com.tangjn.mydialog;

import com.ciric.activity.R;

import android.app.Dialog;
import android.content.Context;
import android.os.Bundle;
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

public class DialogInventoryScanning extends Dialog{
	private Context context;
	private OnClickListener onClickListener;
	private static TextView TvTagsCount;
	private static TextView TvTimeCount;
	private Button	BtnStop;

	public DialogInventoryScanning(Context _context) {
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
 
    public void setOnClicklistener(OnClickListener clickListenerInterface) {
            this.onClickListener = clickListenerInterface;
    }
    
    public void init(){
		LayoutInflater inflater = LayoutInflater.from(context);
		View view = inflater.inflate(R.layout.popwindow_inventory_scanning, null);
		setContentView(view);
		initView(view);
		Window dialogWindow = getWindow();
		WindowManager.LayoutParams lp = dialogWindow.getAttributes();
		DisplayMetrics d = context.getResources().getDisplayMetrics(); 
		lp.width 	= (int) (d.widthPixels * 1); 
		lp.height 	= (int) (d.heightPixels * 0.5); 
		dialogWindow.setAttributes(lp);
    }
    
    public void initView(View v){
    	TvTimeCount = (TextView)v.findViewById(R.id.time_count);
    	TvTagsCount = (TextView)v.findViewById(R.id.tags_count);
    	BtnStop	=	(Button)v.findViewById(R.id.stop);
    	BtnStop.setOnClickListener(new View.OnClickListener() {
			
			public void onClick(View arg0) {
				// TODO Auto-generated method stub
				onClickListener.stop();
			}
		});
    }
    
    
    
    @Override
	public boolean onKeyDown(int keyCode, KeyEvent event) {
		// TODO Auto-generated method stub
    	Log.e("dialog key",String.valueOf(keyCode));
    	if(keyCode==132){
    		onClickListener.stop();
    	}
		return super.onKeyDown(keyCode, event);
		
	}


	public static void setTimeCount(String info){
    	TvTimeCount.setText(info);
    }
    
    public static void setTagsCount(String info){
    	TvTagsCount.setText(info);
    }
    

	@Override
	public void onBackPressed() {
		// TODO Auto-generated method stub
		super.onBackPressed();
		Toast.makeText(context, "不能返回，按\"停止\"退出扫描界面!",  Toast.LENGTH_SHORT).show();
	}
}
