package com.ciric.activity;
import com.ciric.db.DBFactory;
import com.ciric.util.RfidReader;
import com.ciric.util.Tools;
import com.szcatic.common.Constants;
import com.szcatic.common.MyLogManager;

import android.app.Activity;
import android.app.AlertDialog;
import android.content.Context;
import android.content.DialogInterface;
import android.content.Intent;
import android.content.SharedPreferences;
import android.content.SharedPreferences.Editor;
import android.graphics.Color;
import android.graphics.drawable.AnimationDrawable;
import android.os.Bundle;
import android.os.Handler;
import android.os.Message;
import android.util.Log;
import android.view.KeyEvent;
import android.view.View;
import android.view.View.OnClickListener;
import android.view.WindowManager;
import android.widget.AdapterView;
import android.widget.AdapterView.OnItemClickListener;
import android.widget.AdapterView.OnItemSelectedListener;
import android.widget.Button;
import android.widget.RelativeLayout;
import android.widget.Spinner;
import android.widget.TextView;
import android.widget.Toast;

public class SettingAdvance extends Activity {
	private SharedPreferences.Editor Aeditor;
	private SharedPreferences Asp;
	private View DirectInitLoading;
	private AlertDialog.Builder alert_delete;
	private DBFactory dbfactory;
	private SettingAdvance instance;
	private boolean isNoteMusic;
	private boolean isNoteVibrate;
	private AnimationDrawable loadingAnimation;
	private RelativeLayout loadingCon;
	private Button saveBtn;
	private Spinner spPower;
	private RfidReader reader;
	private Handler handler = new Handler() {
		public void handleMessage(Message msg) {
			super.handleMessage(msg);
		}
	};

	@Override // android.app.Activity
	public void onCreate(Bundle savedInstanceState) {
		super.onCreate(savedInstanceState);
		setContentView(R.layout.setting_advance);
		getWindow().setSoftInputMode(3);
		instance = this;
		loadingCon = (RelativeLayout) findViewById(R.id.loading_con);
		dbfactory = new DBFactory(getApplicationContext());
		initData();
		reader = new RfidReader(getApplicationContext(),handler,spPower.getSelectedItemPosition() + 5,10);
	}

	public void initData() {
		SharedPreferences spmysetting = getSharedPreferences("mySetting", 0);
		Aeditor = spmysetting.edit();
		String ip = spmysetting.getString("ipPort", "rsb.pingan.com.cn");
		String domainName = spmysetting.getString("domainName", "bfiles.pingan.com.cn");
		SharedPreferences sp = getSharedPreferences("SP", 0);
		isNoteMusic = sp.getBoolean("isNoteMusic", true);
		isNoteVibrate = sp.getBoolean("isNoteVibrate", true);
		if (isNoteMusic) {
			findViewById(R.id.switch_note_music).setBackgroundResource(R.drawable.icon_on);
		} else {
			findViewById(R.id.switch_note_music).setBackgroundResource(R.drawable.icon_off);
		}
		if (isNoteVibrate) {
			findViewById(R.id.switch_note_vibrate).setBackgroundResource(R.drawable.icon_on);
		} else {
			findViewById(R.id.switch_note_vibrate).setBackgroundResource(R.drawable.icon_off);
		}
		TextView tvIP = (TextView) findViewById(R.id.tvIP);
		TextView tvDomainName = (TextView)findViewById(R.id.tv_domain_name);
		tvIP.setText(ip);
		tvDomainName.setText(domainName);

		spPower = (Spinner) findViewById(R.id.spPower);
		saveBtn = (Button) findViewById(R.id.saveBtn);
		saveBtn.setOnClickListener(new View.OnClickListener() { // from class: com.ciric.activity.SettingAdvance.1
			@Override // android.view.View.OnClickListener
			public void onClick(View arg0) {
				Aeditor.putInt("power", spPower.getSelectedItemPosition() + 5);
				Aeditor.apply();
				reader.setPower(spPower.getSelectedItemPosition() + 5, 0);
				Toast.makeText(SettingAdvance.this, "保存成功", Toast.LENGTH_SHORT).show();
			}
		});
		spPower.setSelection(spmysetting.getInt("power", 19) -5);
	}

	public void finish_advance_setting(View v) {
		startLoadingAnimate();
		finish();
		overridePendingTransition(17432578, 17432579);
	}

	public void setIP(View v) {
		Intent intent = new Intent();
		intent.setClass(this, IpPortActivity.class);
		startActivity(intent);
	}

	public void setDomainName(View v) {
		Intent intent = new Intent();
		intent.setClass(this, DomainNameActivity.class);
		startActivity(intent);
	}

	public void switch_note_music(View v) {
		SharedPreferences sp = getSharedPreferences("SP", 0);
		SharedPreferences.Editor editor = sp.edit();
		Boolean isNoteMusic = Boolean.valueOf(sp.getBoolean("isNoteMusic", false));
		if (isNoteMusic.booleanValue()) {
			editor.putBoolean("isNoteMusic", false);
			editor.commit();
			findViewById(R.id.switch_note_music).setBackgroundResource(R.drawable.icon_off);
			return;
		}
		editor.putBoolean("isNoteMusic", true);
		editor.commit();
		findViewById(R.id.switch_note_music).setBackgroundResource(R.drawable.icon_on);
	}

	public void switch_note_vibrate(View v) {
		SharedPreferences sp = getSharedPreferences("SP", 0);
		SharedPreferences.Editor editor = sp.edit();
		Boolean isNoteVibrate = Boolean.valueOf(sp.getBoolean("isNoteVibrate", false));
		if (isNoteVibrate.booleanValue()) {
			editor.putBoolean("isNoteVibrate", false);
			editor.commit();
			findViewById(R.id.switch_note_vibrate).setBackgroundResource(R.drawable.icon_off);
			return;
		}
		editor.putBoolean("isNoteVibrate", true);
		editor.commit();
		findViewById(R.id.switch_note_vibrate).setBackgroundResource(R.drawable.icon_on);
	}

	public void clearAllData(View v) {
		alert("清除全部数据", "all");
	}

	public void clearFinishedData(View v) {
		alert("清除完成数据", "done");
	}

	public void clearAll() {
		dbfactory.delete("delete from check_plan");
		dbfactory.delete("delete from plan_info");
		dbfactory.delete("delete from loss_check_plan");
		dbfactory.delete("delete from loss_plan_info");
		dbfactory.delete("delete from transfer");
		dbfactory.delete("delete from pubInOut");
		dbfactory.delete("delete from check_more");
		dbfactory.delete("delete from transfer_plan_info");
		dbfactory.delete("delete from pabaccount");
	}

	public void clearDone() {
		dbfactory.delete("delete from check_plan \t\t\twhere state='1'");
		dbfactory.delete("delete from plan_info \t\t\twhere plan_state='1'");
		dbfactory.delete("delete from loss_check_plan \t\t\twhere state='1'");
		dbfactory.delete("delete from loss_plan_info \t\t\twhere plan_state='1'");
		dbfactory.delete("delete from transfer \t\t\t\twhere state='1'");
		dbfactory.delete("delete from pubInOut \t\t\t\twhere tab_state='1'");
		dbfactory.delete("delete from check_more \t\t\twhere state='2'");
		dbfactory.delete("delete from transfer_plan_info \twhere plan_state='1'");
		dbfactory.delete("delete from pabaccount where \t\tapply_state='1'");
	}

	public void alert(String op, String otype) {
		if (otype.equals("all")) {
			alert_delete = new AlertDialog.Builder(this).setTitle("警告").setMessage("您要进行如下操作[" + op + "]，确定吗?").setPositiveButton("确定", new DialogInterface.OnClickListener() { // from class: com.ciric.activity.SettingAdvance.1
				@Override // android.content.DialogInterface.OnClickListener
				public void onClick(DialogInterface dialog, int which) {
					clearAll();
					Toast.makeText(getApplicationContext(), "清除全部数据成功", Toast.LENGTH_LONG).show();
				}
			}).setNegativeButton("取消", (DialogInterface.OnClickListener) null);
			alert_delete.show();
		} else if (otype.equals("done")) {
			alert_delete = new AlertDialog.Builder(this).setTitle("警告").setMessage("您要进行如下操作[" + op + "]，确定吗?").setPositiveButton("确定", new DialogInterface.OnClickListener() { // from class: com.ciric.activity.SettingAdvance.2
				@Override // android.content.DialogInterface.OnClickListener
				public void onClick(DialogInterface dialog, int which) {
					clearDone();
					Toast.makeText(getApplicationContext(), "清除成功", Toast.LENGTH_LONG).show();
				}
			}).setNegativeButton("取消", (DialogInterface.OnClickListener) null);
			alert_delete.show();
		}
	}

	public void startLoadingAnimate() {
		DirectInitLoading = findViewById(R.id.directsend_loading_view);
		if (loadingCon.getVisibility() == View.GONE) {
			loadingCon.setVisibility(View.VISIBLE);
			if (DirectInitLoading.getVisibility() == View.GONE) {
				DirectInitLoading.setVisibility(View.VISIBLE);
				loadingAnimation = (AnimationDrawable) DirectInitLoading.getBackground();
				loadingAnimation.start();
			} else if (loadingAnimation != null) {
				loadingAnimation.stop();
				DirectInitLoading.setVisibility(View.GONE);
			}
		} else {
			loadingCon.setVisibility(View.GONE);
		}
	}

	public void stopLoadingAnimate() {
		if (loadingAnimation != null) {
			loadingAnimation.stop();
			DirectInitLoading.setVisibility(View.GONE);
			loadingCon.setVisibility(View.GONE);
		}
	}

	@Override // android.app.Activity
	protected void onDestroy() {
		super.onDestroy();
		reader.powerDown();
		stopLoadingAnimate();
	}

	@Override // android.app.Activity
	protected void onResume() {
		super.onResume();
		initData();
	}

	@Override // android.app.Activity, android.view.KeyEvent.Callback
	public boolean onKeyDown(int keyCode, KeyEvent event) {
		if (keyCode == 4) {
			startLoadingAnimate();
			finish();
		}
		return super.onKeyDown(keyCode, event);
	}

	public void cpyLogFileToSD(View v) {
		MyLogManager lm = new MyLogManager(getApplicationContext());
		int kbs = lm.getLogFileSize_KB(Constants.LOGFILENAME);
		if (kbs / 1024 < Constants.MAXLOGSIZE) {
			boolean b = lm.copyLogFileToSDCard(Constants.ROOTFOLDER, Constants.LOGFILENAME);
			if (b) {
				Toast.makeText(getApplicationContext(), "日志导出成功！", Toast.LENGTH_SHORT).show();
			} else {
				Toast.makeText(getApplicationContext(), "日志导出失败！", Toast.LENGTH_SHORT).show();
			}
		} else {
			Toast.makeText(getApplicationContext(), "日志文件过大，请使用其他方法拷贝!", Toast.LENGTH_SHORT).show();
		}
	}

	public void emptyLogFile(View v) {
		MyLogManager lm = new MyLogManager(getApplicationContext());
		lm.deleteLogFile(Constants.LOGFILENAME);
		Toast.makeText(getApplicationContext(), "日志已清除", Toast.LENGTH_SHORT).show();
	}

//	private SharedPreferences Asp;
//	private Editor Aeditor;
//	private boolean isNoteMusic;
//	private boolean isNoteVibrate;
//	private RelativeLayout loadingCon;
//	private AnimationDrawable loadingAnimation;
//	private View DirectInitLoading;
//	private SettingAdvance instance;
//	private DBFactory dbfactory;
//	private AlertDialog.Builder alert_delete;
//	private Spinner spPower;
//	private Button saveBtn;
//	public void onCreate(Bundle savedInstanceState){
//		 super.onCreate(savedInstanceState);
//	        setContentView(R.layout.setting_advance);
//	        //启动activity时不自动弹出软键盘
//	        getWindow().setSoftInputMode(WindowManager.LayoutParams.SOFT_INPUT_STATE_ALWAYS_HIDDEN);
//	        //获取保存的IP
//	        //
//	        instance = this;
//
//	        loadingCon = (RelativeLayout)findViewById(R.id.loading_con);
//	        dbfactory = new DBFactory(getApplicationContext());
//
//	        initData();
//
//	}
//
//	public void initData(){
//		Context ctx = SettingAdvance.this;
//        SharedPreferences spmysetting =  ctx.getSharedPreferences("mySetting",Context.MODE_PRIVATE);
//        Aeditor = spmysetting.edit();
//        String ip = spmysetting.getString("ipPort","rsb-stg.pingan.com.cn");
//
//        SharedPreferences sp = ctx.getSharedPreferences("SP", MODE_PRIVATE);
//        isNoteMusic = sp.getBoolean("isNoteMusic", false);
//        isNoteVibrate = sp.getBoolean("isNoteVibrate", false);
//
//        if(isNoteMusic) findViewById(R.id.switch_note_music).setBackgroundResource(R.drawable.icon_on);
//        else findViewById(R.id.switch_note_music).setBackgroundResource(R.drawable.icon_off);
//
//        if(isNoteVibrate) findViewById(R.id.switch_note_vibrate).setBackgroundResource(R.drawable.icon_on);
//        else findViewById(R.id.switch_note_vibrate).setBackgroundResource(R.drawable.icon_off);
//
//        //设置显示的IP
//        TextView tvIP = (TextView)findViewById(R.id.tvIP);
//        tvIP.setText(ip);
//        spPower = (Spinner)findViewById(R.id.spPower);
//        saveBtn = (Button)findViewById(R.id.saveBtn);
//        saveBtn.setOnClickListener(new OnClickListener() {
//
//			@Override
//			public void onClick(View arg0) {
//				Aeditor.putInt("power", spPower.getSelectedItemPosition()-5);
//				Aeditor.apply();
//				Toast.makeText(SettingAdvance.this, "保存成功", Toast.LENGTH_SHORT).show();
//			}
//		});
//        spPower.setSelection(spmysetting.getInt("power", 19)+5);
//	}
//
//	public void finish_advance_setting(View v){
//		startLoadingAnimate();
//		finish();
////		overridePendingTransition(R.anim.push_top_in, R.anim.push_top_out);
//		overridePendingTransition(android.R.anim.slide_in_left,android.R.anim.slide_out_right);
//	}
//
//	public void setIP(View v){
////		Toast.makeText(getApplicationContext(), "you click setting ip", 1000).show();
////		Intent intent = new Intent(SettingAdvance.this,SettingIP.class);
////		startActivity(intent);
////		finish();
////		overridePendingTransition(R.anim.activity_left_out,R.anim.activity_right_in);
////		overridePendingTransition(android.R.anim.slide_in_left,android.R.anim.slide_out_right);
//		Intent intent = new Intent();
//		intent.setClass(SettingAdvance.this, IpPortActivity.class);
//		startActivity(intent);
//	}
//
//
//
//	public void switch_note_music(View v){
//		SharedPreferences sp;
//		Editor editor;
//		Context ctx = SettingAdvance.this;
//        sp = ctx.getSharedPreferences("SP", MODE_PRIVATE);
//        editor = sp.edit();
//        Boolean isNoteMusic = sp.getBoolean("isNoteMusic", false);
//        //保存IP
////        Toast.makeText(getApplicationContext(),
////        		isNiteTitle.toString(),
////                Toast.LENGTH_SHORT).show();
//        if(isNoteMusic)
//        {
//        	editor.putBoolean("isNoteMusic", false);
//        	editor.commit();
//        	findViewById(R.id.switch_note_music).setBackgroundResource(R.drawable.icon_off);
//        }
//        else
//        {
//        	editor.putBoolean("isNoteMusic", true);
//        	editor.commit();
//        	findViewById(R.id.switch_note_music).setBackgroundResource(R.drawable.icon_on);
//        }
//
//	}
//
//	public void switch_note_vibrate(View v){
//		SharedPreferences sp;
//		Editor editor;
//		Context ctx = SettingAdvance.this;
//        sp = ctx.getSharedPreferences("SP", MODE_PRIVATE);
//        editor = sp.edit();
//        Boolean isNoteVibrate = sp.getBoolean("isNoteVibrate", false);
//        //保存IP
////        Toast.makeText(getApplicationContext(),
////        		isNiteTitle.toString(),
////                Toast.LENGTH_SHORT).show();
//        if(isNoteVibrate)
//        {
//        	editor.putBoolean("isNoteVibrate", false);
//        	editor.commit();
//        	findViewById(R.id.switch_note_vibrate).setBackgroundResource(R.drawable.icon_off);
//        }
//        else
//        {
//        	editor.putBoolean("isNoteVibrate", true);
//        	editor.commit();
//        	findViewById(R.id.switch_note_vibrate).setBackgroundResource(R.drawable.icon_on);
//        }
//
//	}
//
//	public void clearAllData(View v){
//		alert("清除全部数据","all");
//	}
//
//	public void clearFinishedData(View v){
//		alert("清除完成数据","done");
//	}
//
//	public void clearAll(){
//		//清空盘点
//		dbfactory.delete("delete from check_plan");
//		dbfactory.delete("delete from plan_info");
//		//清空调拨
//		dbfactory.delete("delete from transfer");
//		//清空入库数据
//		dbfactory.delete("delete from pubInOut");
//		//清空盘盈
//		dbfactory.delete("delete from check_more");
//		//
//		dbfactory.delete("delete from transfer_plan_info");
//		//
//		dbfactory.delete("delete from pabaccount");
//	}
//
//	public void clearDone(){
//		//清空盘点
//		dbfactory.delete("delete from check_plan 			where state='1'");
//		//清空盘点任务单
//		dbfactory.delete("delete from plan_info 			where plan_state='1'");
//		//清空调拨
//		dbfactory.delete("delete from transfer 				where state='1'");
//		//清空入库数据
//		dbfactory.delete("delete from pubInOut 				where tab_state='1'");
//		//清空盘盈
//		dbfactory.delete("delete from check_more 			where state='2'");
//		//清空调拨任务单
//		dbfactory.delete("delete from transfer_plan_info 	where plan_state='1'");
//		//清空账户资料
//		dbfactory.delete("delete from pabaccount where 		apply_state='1'");
//	}
//
//	public void alert(String op,String otype){
//		if(otype.equals("all")){
//			//初始化提示框
//			alert_delete = new AlertDialog.Builder(this)
//			.setTitle("警告")
//			.setMessage("您要进行如下操作["+op+"]，确定吗?")
//			.setPositiveButton("确定", new DialogInterface.OnClickListener() {
//				public void onClick(DialogInterface dialog, int which) {
//					clearAll();
//					Toast.makeText(getApplicationContext(), "清除全部数据成功", 1000).show();
//			}})
//			.setNegativeButton("取消",null);
//			alert_delete.show();
//
//		}else if(otype.equals("done")){
//			//初始化提示框
//			alert_delete = new AlertDialog.Builder(this)
//			.setTitle("警告")
//			.setMessage("您要进行如下操作["+op+"]，确定吗?")
//			.setPositiveButton("确定", new DialogInterface.OnClickListener() {
//				public void onClick(DialogInterface dialog, int which) {
//					clearDone();
//					Toast.makeText(getApplicationContext(), "清除成功", 1000).show();
//			}})
//			.setNegativeButton("取消",null);
//			alert_delete.show();
//		}
//	}
//
//	/*******
//	 * 加载等待动画
//	 */
//	public void startLoadingAnimate(){
//		DirectInitLoading = (View)findViewById(R.id.directsend_loading_view);
//		if(loadingCon.getVisibility()==View.GONE){
//			loadingCon.setVisibility(View.VISIBLE);
//			if(DirectInitLoading.getVisibility() == View.GONE){
//				DirectInitLoading.setVisibility(View.VISIBLE);
//				loadingAnimation = (AnimationDrawable)DirectInitLoading.getBackground();
//				loadingAnimation.start();
//			}
//			else{
//				if(loadingAnimation!=null){
//				    loadingAnimation.stop();
//				    DirectInitLoading.setVisibility(View.GONE);
//				}
//			}
//		}
//		else{
//			loadingCon.setVisibility(View.GONE);
//		}
//	}
//
//	/*****
//	 * 停止动画
//	 */
//	public void stopLoadingAnimate(){
//		if(loadingAnimation!=null){
//			loadingAnimation.stop();//数据返回就停止动画
//			DirectInitLoading.setVisibility(View.GONE);//数据返回停止动画后将动画容器隐藏
//			loadingCon.setVisibility(View.GONE);//隐藏动画容器
//		}
//	}
//	@Override
//	protected void onDestroy() {
//		// TODO Auto-generated method stub
//		super.onDestroy();
//		stopLoadingAnimate();
//	}
//
//
//	@Override
//	protected void onResume() {
//		// TODO Auto-generated method stub
//		super.onResume();
//		initData();
//	}
//
//	@Override
//	public boolean onKeyDown(int keyCode, KeyEvent event) {
//		// TODO Auto-generated method stub
//
//		if(keyCode==KeyEvent.KEYCODE_BACK){
//			startLoadingAnimate();
//			finish();
//		}
//		return super.onKeyDown(keyCode, event);
//	}
//
//
//	public void cpyLogFileToSD(View v){
//		boolean b = false;
//		MyLogManager lm = new MyLogManager(getApplicationContext());
//		// get KB
//		int kbs = lm.getLogFileSize_KB(Constants.LOGFILENAME);
//		// if KB<@MAXLOGSIZE,copy to SDcard and delete log file
//		if((kbs/1024)<Constants.MAXLOGSIZE)
//		{
//			// copy
//			b = lm.copyLogFileToSDCard(Constants.ROOTFOLDER, Constants.LOGFILENAME);
//			if(b){
//				Toast.makeText(getApplicationContext(), "日志导出成功！",Toast.LENGTH_SHORT).show();
//			}
//			else{
//				Toast.makeText(getApplicationContext(), "日志导出失败！",Toast.LENGTH_SHORT).show();
//			}
//		}else{
//			Toast.makeText(getApplicationContext(), "日志文件过大，请使用其他方法拷贝!",Toast.LENGTH_SHORT).show();
//		}
//
//	}
//
//	public void emptyLogFile(View v){
//		MyLogManager lm = new MyLogManager(getApplicationContext());
//		lm.deleteLogFile(Constants.LOGFILENAME);
//		Toast.makeText(getApplicationContext(), "日志已清除",Toast.LENGTH_SHORT).show();
//	}
//
	
}
