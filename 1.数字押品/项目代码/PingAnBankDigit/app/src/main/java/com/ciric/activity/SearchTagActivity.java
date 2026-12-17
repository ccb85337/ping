package com.ciric.activity;
import zutil.android.Alert;
import com.ciric.util.InventoryUtil;
import com.ciric.util.RfidReader;
import com.ciric.util.Sound;
import com.rscja.deviceapi.RFIDWithUHFUART;
import com.szcatic.common.ExitManager;
import com.szcatic.common.LoadingAnimationManager;

import android.app.Activity;
import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.graphics.drawable.AnimationDrawable;
import android.media.AudioManager;
import android.media.SoundPool;
import android.os.Bundle;
import android.os.Handler;
import android.os.Message;
import android.util.Log;
import android.view.KeyEvent;
import android.view.View;
import android.view.WindowManager;
import android.widget.Button;
import android.widget.EditText;
import android.widget.RelativeLayout;
import android.widget.SeekBar;
import android.widget.SeekBar.OnSeekBarChangeListener;
import android.widget.TextView;
import android.widget.Toast;

public class SearchTagActivity extends BaseActivity{
	private EditText EtTagId;
	private TextView TvResult;
	private TextView TvPosition;
	private TextView TvPositionSys;
	private TextView TvSysPosition;
	private TextView TvNowPosition;
	private Button BtnFinishSearch;//完成查找标签
	private Button BtnStartReader;//开始读标签
	private Button BtnStopReader;//停止读标签
	private static int SCAN=0x02;
	private boolean inShTagScanState = false;//实物按钮状态，是扫描中还是不在扫描
	private boolean tagFlag = false;//确定在扫描实物标签
	private boolean inShPosScanState = false;//货架位按钮状态，是扫描中还是不在扫描
	private boolean shelveFlag = false;//确定扫描的是货架标签
	private static String SHELVEFALG = "F";//货架位标签的标志
	//.......
	private String position_id ="error_code_101:请继续搜索";
	private String the_tag_id = "090204000220150716002";
	private String sys_posi;
	public static SearchTagActivity instance=null;
	//
	/**
	 * ANIMATIOIN_* use for loading animation
	 */
	private RelativeLayout 		ANIMATION_loadingCon;
	private AnimationDrawable 	ANIMATION_loadingAnimation;
	private View 				ANIMATION_loadingView;
	private TextView 			ANIMATION_loadingInfo;
	/**
	 *
	 */
	private String INFO_downloading = "盘点任务下载中...";
	private String INFO_wait = "努力加载中，请稍候...";
	private String INFO_exitting = "退出中，请稍候...";
	private String INFO_loadingdata = "努力加载中...";
	private String INFO_scanning_cannot_back = "正在扫描！退出前请停止扫描!";
	/**
	 * exit
	 */
	private static int EXIT = 0x1021;
	private RfidReader reader;
	//
	//声音震动相关
	private SoundPool soundPool;
	private boolean notevibrate;
	private boolean notemusic;

	//
	private SeekBar seekbar;
	private TextView TvPower;

	// applicationcontext
	private Context context;
	// var
	private SharedPreferences sps;
	// exit manager
	private ExitManager em;
	// animate manager
	private LoadingAnimationManager lam;
	private SharedPreferences spmysetting;

	private Handler searchHandler=new Handler(){
		public void handleMessage(Message msg) {
			super.handleMessage(msg);
			if(msg.what==SCAN){
				String ret = (String) msg.obj;
				Log.e("ret",ret);
				String data="";
				float  signal=-100;
				String[] datas = ret.split("--BB--");
				if (datas != null && datas.length == 3) {
					data = datas[1];
					String signal_str = datas[2];
					signal = Float.parseFloat(signal_str);
//					if(signal>-40){
//						return;
//					}
				}else{
					data = ret;
					return;
				}

//				String data=msg.obj.toString();//获得扫描数据
//				System.out.println("扫描到数据: " + data);
//				Sound.callAlarm(getApplicationContext());//声音提醒
				if(shelveFlag){//扫描货架位标签
					String temp = data.substring(0,1);
					if(SHELVEFALG.equals(temp)){//读到的标签是以	SHELVEFALG 开头
						if(data.length() >= 7){
							if(notemusic){
								soundPool.play(1,(float)0.05, (float)0.05, 0, 0, 1);
							}
							//Sound.callAlarm(getApplicationContext());//声音提醒
							//1、截取标签前6位得到实物标签
							String posId = data.substring(1, 7);//货架位标签截取前六位
							//2、把货架位标签显示在sheclvePosTV上面
							if(posId.equals(sys_posi)){
								TvPosition.setText(posId);
								position_id = posId;//需要回传
								//停止扫描
								BtnStopReader.setText("扫描货架位");
								shelveFlag = false;
								inShTagScanState = !inShTagScanState;
							}else{
								//do nothing
							}
						}else{
//							Toast.makeText(SearchTagActivity.this, "货架位标签出错!", 1000).show();
						}
					}else{
						//do nothing
					}

				}else if(tagFlag){//扫描实物标签
					if(data.length() == 24){
						//1、截取标签后21位得到实物标签
						String tagId = data.substring(3, 24);//货架位标签截取后21位
						if(tagId.equals(EtTagId.getText().toString())){//扫描到需要的标签
							//Sound.callAlarm(getApplicationContext());//声音提醒
							if(notemusic){
								if(signal>-30){
									soundPool.play(1,(float)0.05, (float)0.05, 0, 4, 1);
								}
								else if(signal>-40){
									soundPool.play(1,(float)0.05, (float)0.05, 0, 4, 1);
								}
								else if(signal>-40){
									soundPool.play(1,(float)0.05, (float)0.05, 0, 2, 1);
								}
								else if(signal>-60){
									soundPool.play(1,(float)0.05, (float)0.05, 0, 1, 1);
								}
								else if(signal>-70){
									soundPool.play(1,(float)0.05, (float)0.05, 0, 1, 1);
								}


							}
							Sound.vibrate_ms(getApplicationContext(),100);
							//if(notevibrate){
							//	Sound.vibrate_ms(getApplicationContext(), 100);
							//}
							//1、停止扫描
//				       		BtnStartReader.setText("扫描实物");
//							tagFlag = false;
							TvResult.setText("是");
//							inShTagScanState = !inShTagScanState;

						}
					}else{
//						Toast.makeText(SearchTagActivity.this, "实物标签出错!", 1000).show();
					}
				}
			}
			else if(msg.what == EXIT){
				SearchTagActivity.this.finish();
			}
		}
	};
	@Override
	protected void onCreate(Bundle savedInstanceState) {
		// TODO 自动生成的方法存根
		super.onCreate(savedInstanceState);
		getWindow().setFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON, WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON);
		setContentView(R.layout.activity_search);
		//禁止输入法自动弹出
		getWindow().setSoftInputMode(WindowManager.LayoutParams.SOFT_INPUT_STATE_ALWAYS_HIDDEN);
		instance = SearchTagActivity.this;
//		hideSoftInput();
		Intent intent =this.getIntent();//得到激活她的意图
		the_tag_id =intent.getStringExtra("tag_id");
		sys_posi = intent.getStringExtra("sysposi");
		spmysetting = getSharedPreferences("mySetting", 0);
		initView();
		initData();
		if(the_tag_id==null){
			TvSysPosition.setVisibility(View.GONE);
			TvNowPosition.setVisibility(View.GONE);
			BtnFinishSearch.setVisibility(View.GONE);
			BtnStopReader.setVisibility(View.GONE);
		}
		EtTagId.setText(the_tag_id);
		TvPositionSys.setText(sys_posi);
		initRfid();
	}
	//顶部按钮返回监听
	public void searchReturnBtnOnclick(View v){
//		SearchTagActivity.this.finish();
		checkExit();
	}
	public void initData(){
		ANIMATION_loadingCon 		= (RelativeLayout)findViewById(R.id.loading_con);
		ANIMATION_loadingView 		= (View)findViewById(R.id.directsend_loading_view);
		ANIMATION_loadingAnimation 	= (AnimationDrawable)ANIMATION_loadingView.getBackground();
		ANIMATION_loadingInfo		= (TextView)findViewById(R.id.loading_info);
		//声音播放
		soundPool= new SoundPool(10,AudioManager.STREAM_SYSTEM,5);
		soundPool.load(this,R.raw.duka3,1);
		SharedPreferences sp = getSharedPreferences("SP",Context.MODE_PRIVATE);
		notevibrate = sp.getBoolean("isNoteVibrate", true);
		notemusic = sp.getBoolean("isNoteMusic", true);

		context = getApplicationContext();
		sps = getSharedPreferences("var", Context.MODE_PRIVATE);
		em = new ExitManager(context, reader, searchHandler, EXIT);
		lam = new LoadingAnimationManager(ANIMATION_loadingCon, ANIMATION_loadingAnimation, ANIMATION_loadingView, ANIMATION_loadingInfo);
	}
	public void initView(){
		EtTagId = (EditText)findViewById(R.id.search_tagid);
		TvResult = (TextView)findViewById(R.id.search_result);
		TvPosition = (TextView)findViewById(R.id.search_position);
		TvPositionSys = (TextView)findViewById(R.id.search_position_sys);
		TvSysPosition = (TextView)findViewById(R.id.search01);
		TvNowPosition = (TextView)findViewById(R.id.search02);
		BtnFinishSearch = (Button)findViewById(R.id.btn_finish_search);
		BtnStartReader = (Button)findViewById(R.id.btn_init_reader);
		BtnStopReader = (Button)findViewById(R.id.btn_stop_reader);

		seekbar = (SeekBar)findViewById(R.id.power_bar);
		seekbar.setProgress(spmysetting.getInt("power", 19));
		seekbar.setMax(30);
		seekbar.setOnSeekBarChangeListener(seekListener);

		TvPower = (TextView)findViewById(R.id.powerv);
		TvPower.setText(String.valueOf(spmysetting.getInt("power", 19)));

		BtnStartReader.setOnClickListener(new View.OnClickListener() {//扫描实物标签
			public void onClick(View v) {
				// TODO 自动生成的方法存根
				if(shelveFlag){//正在扫描货架位
					Toast.makeText(SearchTagActivity.this, "请先停止扫描货架位标签!", Toast.LENGTH_SHORT).show();
				}else{
					if(!inShTagScanState){
						try{
							reader.setPower(Integer.parseInt(TvPower.getText().toString()), 0);
							reader.startRead();
						}catch(Exception e){
							e.printStackTrace();
							return;
						}
						seekbar.setEnabled(false);
						BtnStartReader.setText("停止");
						tagFlag = true;
					}else{
						reader.stopRead();
						seekbar.setEnabled(true);
						BtnStartReader.setText("扫描实物");
						tagFlag = false;
					}
					inShTagScanState = !inShTagScanState;
				}
			}
		});


	}


	private OnSeekBarChangeListener seekListener = new OnSeekBarChangeListener(){

		public void onStopTrackingTouch(SeekBar seekBar) {
			//Toast.makeText(getApplicationContext(), "stop", 1000).show();
			BtnStartReader.setEnabled(true);
		}


		public void onStartTrackingTouch(SeekBar seekBar) {
			//Toast.makeText(getApplicationContext(), "start", 1000).show();
			BtnStartReader.setEnabled(false);
		}


		public void onProgressChanged(SeekBar seekBar, int progress,
									  boolean fromUser) {
			//Toast.makeText(getApplicationContext(), "change", 1000).show();
			reader.setPower(progress,0);
			TvPower.setText(String.valueOf(progress));

		}
	};


	//错误提示弹出窗
	public void ErrorWindow(String info){
		Intent in = new Intent(SearchTagActivity.this,Alert.class);
		in.putExtra("info",info);
		startActivity(in);
	}
	@Override
	public boolean onKeyDown(int keyCode, KeyEvent event) {
		Log.e("键值", String.valueOf(keyCode));
		if (keyCode == KeyEvent.KEYCODE_BACK && event.getRepeatCount() == 0) { // 获取
//				instance.finish();
			checkExit();
		}
		return false;
	}



	@Override
	public void onBackPressed() {
		// TODO Auto-generated method stub
		super.onBackPressed();
		checkExit();
	}
	//扫描初始化
	private void initRfid() {
		reader = new RfidReader(getApplicationContext(),searchHandler,28,0);
		new Thread(){
			@Override
			public void run() {
				// TODO Auto-generated method stub
				super.run();
//				initReader();
				reader.openDevice();
				reader.powerOn();
				reader.setPower(spmysetting.getInt("power", 19),0);
			}
		}.start();

	}
//	private void initReader() {
//		reader = new RfidReader(getApplicationContext(),searchHandler,28,0);
//	}

	public void checkExit(){
		if(tagFlag){
			Toast.makeText(getApplicationContext(),"正在扫描，不能退出",
					Toast.LENGTH_SHORT).show();
			return;
		}

		if (em.pressTwiceBackToExit(sps, context)) {
			reader.closeDevice();
			reader.powerDown();
			finish();
		}
	}

	//	public void checkExit() {
//		// TODO Auto-generated method stub
//		// TODO Auto-generated method stub
//		if(InventoryUtil.isLoadingShowing(ANIMATION_loadingCon,ANIMATION_loadingAnimation,
//				ANIMATION_loadingView)||tagFlag){
////			Toast.makeText(getApplicationContext(), INFO_wait, Toast.LENGTH_SHORT).show();
//			if(tagFlag){
//				Toast.makeText(getApplicationContext(), INFO_scanning_cannot_back, Toast.LENGTH_SHORT).show();
//			}else{
//				Toast.makeText(getApplicationContext(), INFO_wait, Toast.LENGTH_SHORT).show();
//			}
//		}else{
//			InventoryUtil.startLoadingAnimate(ANIMATION_loadingCon,ANIMATION_loadingAnimation,
//					ANIMATION_loadingView,ANIMATION_loadingInfo,INFO_exitting);
//			new Thread(){
//
//				@Override
//				public void run() {
//					// TODO Auto-generated method stub
//					super.run();
//					if(reader!=null){
//						reader.closeDevice();
//						reader.powerDown();
//					}else{
//						searchHandler.sendEmptyMessage(EXIT);
//						return;
//					}
//					int counter =1;
//					while(!Thread.currentThread().isInterrupted()&&(0!=counter)){
//						try {
//							Thread.sleep(500);
//							counter--;
//						} catch (InterruptedException e) {
//							// TODO Auto-generated catch block
//							e.printStackTrace();
//						}
//					}
//					searchHandler.sendEmptyMessage(EXIT);
//				}
//
//			}.start();
//
//		}
//	}
	//恢复
	@Override
	protected void onResume() {
		super.onResume();
	}
	//暂停
	@Override
	protected void onPause() {
		super.onPause();

	}
	//销毁
	@Override
	protected void onDestroy() {
		super.onDestroy();

	}
}
