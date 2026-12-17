package com.tangjn.mydialog;
import com.ciric.activity.R;
import android.annotation.SuppressLint;
import android.app.Dialog;
import android.content.Context;
import android.os.Bundle;
import android.util.DisplayMetrics;
import android.view.LayoutInflater;
import android.view.View;
import android.view.Window;
import android.view.WindowManager;
import android.widget.Button;
import android.widget.TextView;
import android.widget.Toast;

@SuppressLint("NewApi")
public class DialogConfirm extends Dialog{
	    private Context context;
	    private OnClickListener onClickListener;
	    private Button BtnSave;
	    private Button BtnCancle;
	    private TextView TvInfo;	
	    private double wPercent = 1;
	    private double hPercent = 1;
	    public DialogConfirm(Context _context,double widthPercent,double heightPercent) {
			super(_context);
			// TODO Auto-generated constructor stub
			context = _context;
			wPercent =widthPercent;
			hPercent =heightPercent;
		}	    
	    public interface OnClickListener {	   
	    	public void ok();
	    	public void cancle();
	    }
	 
	    public void setOnClicklistener(OnClickListener clickListenerInterface) {
	            this.onClickListener = clickListenerInterface;
	    }
	    
	    @Override
		protected void onCreate(Bundle savedInstanceState) {
			// TODO Auto-generated method stub
			super.onCreate(savedInstanceState);
			init();
		}
		public void init(){
			LayoutInflater inflater = LayoutInflater.from(context);
			View view = inflater.inflate(R.layout.dialog_confirm, null);
			setContentView(view);
			initView(view);
			Window dialogWindow = getWindow();
			WindowManager.LayoutParams lp = dialogWindow.getAttributes();
			DisplayMetrics d = context.getResources().getDisplayMetrics(); // 获取屏幕宽、高用
			lp.width 	= (int) (d.widthPixels * wPercent); // 高度设置为屏幕的0.6
			lp.height 	= (int) (d.heightPixels * hPercent); // 高度设置为屏幕的0.6
			dialogWindow.setAttributes(lp);
	    }
		
		public void initView(View v){
		     
		      BtnSave	= (Button)v.findViewById(R.id.dc_save);
		      BtnCancle	= (Button)v.findViewById(R.id.dc_cancle);
		      TvInfo	= (TextView)v.findViewById(R.id.dc_info);
		      
		      BtnSave.setOnClickListener(new View.OnClickListener() {				
		    	  public void onClick(View arg0) {
					// TODO Auto-generated method stub
					//Toast.makeText(context, "保存", Toast.LENGTH_SHORT).show();
					onClickListener.ok();
		    	  }
		      });
		      
		  
		      BtnCancle.setOnClickListener(new View.OnClickListener() {				
		    	  public void onClick(View arg0) {
		    		  onClickListener.cancle();
		    	  }
		      });		      
		}
		
		public void setInfo(String info){
			TvInfo.setText(info);
		}
}

