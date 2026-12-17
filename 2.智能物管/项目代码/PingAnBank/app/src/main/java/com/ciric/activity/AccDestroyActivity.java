package com.ciric.activity;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.HashMap;
import java.util.Iterator;
import java.util.Map;
import java.util.Map.Entry;
import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;
import com.alibaba.fastjson.JSON;
import com.ciric.adapter.AccDestroyAdapter;
import com.ciric.adapter.AccDestroyAdapter;
import com.ciric.adapter.AccDestroyChildAdapter;
import com.ciric.bean.AccApplyForTest;
import com.ciric.bean.AccDownloadForTest;
import com.ciric.bean.AccPawnsForTest;
import com.ciric.bean.AccTaskRequest;
import com.ciric.bean.Account;
import com.ciric.bean.AccountApply;
import com.ciric.bean.AccountPosition;
import com.ciric.bean.AccountPositionConfirm;
import com.ciric.bean.AccountUploadConfirm;
import com.ciric.bean.LoginResponse;
import com.ciric.bean.LoginResponseLab;
import com.ciric.db.DBFactory;
import com.ciric.thread.RequestThreadTwo;
import com.ciric.util.Barcode2D;
import com.ciric.util.CommonUtil;
import com.ciric.util.IBarcodeResult;
import com.ciric.util.InventoryUtil;
import com.ciric.util.RfidReader;
import com.ciric.util.Sound;
import com.ciric.util.StaticUtil;
import com.ciric.util.TestUtil;
import com.ciric.util.Tools;
import rfid.lib.client.RfidClient;
import android.app.Activity;
import android.app.AlertDialog;
import android.app.ProgressDialog;
import android.content.Context;
import android.content.DialogInterface;
import android.content.Intent;
import android.content.SharedPreferences;
import android.graphics.Color;
import android.graphics.drawable.AnimationDrawable;
import android.media.AudioManager;
import android.media.SoundPool;
import android.os.AsyncTask;
import android.os.Bundle;
import android.os.Handler;
import android.os.Message;
import android.util.Log;
import android.view.KeyEvent;
import android.view.View;
import android.widget.AdapterView;
import android.widget.Button;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.ListView;
import android.widget.RadioButton;
import android.widget.RadioGroup;
import android.widget.AdapterView.OnItemClickListener;
import android.widget.RadioGroup.OnCheckedChangeListener;
import android.widget.RelativeLayout;
import android.widget.TextView;
import android.widget.Toast;
public class AccDestroyActivity extends BaseActivity implements IBarcodeResult {
//	private ScanBase scan;
//	private RfidClient rfid;//rfid模块
	private Button inShPosScanBtn;//货架位扫描按钮
	private Button inShTagScanBtn;//实物扫描按钮
	private Button inShBindBtn;//绑定按钮
	private Button inShSubmitBtn;//提交按钮
	private Button inShReturnBtn;//顶部的返回按钮
	private TextView TvApplyInfo;
	private Button BtnPointer;
	private LinearLayout llBtnBlock;
	private LinearLayout llEtBlock;
	private LinearLayout llTvBlock1;
	private LinearLayout llTvBlock2;
	private EditText sheclvePosTV;//货架位TextView
	private TextView tagsSizeTV;//扫描到的标签总数TextView
	private TextView unDealTagsSizeTV;//未处理的标签总数
	private TextView inputTitleTV;
	private RadioGroup taskRG;//单选框
	private RadioButton finishRB;//查看完成的单选按钮
	private RadioButton unfinishRB;//查看未完成的单选按钮
	private ListView accList = null;
	//主线程处理标记
	private static int TASKDOWNLOAD = 0x2201;
	private static int TASKTODB = 0x2202;
	private static int TASKFROMDB = 0x2203;
	private static int SCAN = 0x02;
	private static int UPLOADTASK = 0x2205;
	private static int UPLOADPOSITION = 0x2206;
	private static int CLOSESINGNAL = 0x2207;
	//
	private static Context mContext = null;
	private static String SHELVEFALG = "F";//货架位标签的标志
	private boolean tagFlag = false;//确定扫描的是实物标签
	private boolean shelveFlag = false;//确定扫描的是货架标签
	private boolean inShPosScanState = false;//货架位按钮状态，是扫描中还是不在扫描
	private boolean inShTagScanState = false;//实物按钮状态，是扫描中还是不在扫描
	//
	private String HTTPIP = "10.14.22.211:80";
	private SharedPreferences preferences;
	private String OPTYPE="";
	private String PAWNTYPE="";
	private String APPLYID="";
	private AccDestroyAdapter accAdapter =null;//ListView适配器
	private ArrayList<Account> accounts = new ArrayList<Account>();
	private ArrayList<Account> accountsFinish = new ArrayList<Account>();
	//
	private Map<String,String> applyidMap = new HashMap<String,String>();
	private ArrayList<Account> bindingObject = new ArrayList<Account>();
	private ArrayList<AccountPosition> bindingPosiTags = new ArrayList<AccountPosition>();
	private ArrayList<AccountApply> bindingApplyidTags = new ArrayList<AccountApply>();
	private Map<String,String> applyMap = new HashMap<String,String>();
	private DBFactory dbFactory;	
	private AlertDialog.Builder alert;
	//等待动画相关
//	private RelativeLayout loadingCon;
//	private AnimationDrawable loadingAnimation;
//	private View DirectInitLoading;	
	//
	private SoundPool soundPool;
	//
	private boolean notevibrate;
	private boolean notemusic;
	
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
	private Barcode2D barcode2D;
	//主线程的handler
	private Handler accHandler = new Handler(){
		@Override
		public void handleMessage(Message msg) {
			// TODO Auto-generated method stub
			super.handleMessage(msg);
			/*****
			 * 处理下载的任务数据
			 */
			if(msg.what == TASKDOWNLOAD){				
				String ret = msg.obj.toString();
				Log.e("ret",ret);				
				if(msg.arg1==-1){
					//-1是发生异常的情况
					Log.e("exp",ret);
					//单机测试使用
//					ret = applysJSON();
					
//					if(PAWNTYPE.equals(StaticUtil.ACCOUNTTYPE_ZHZL)){
//						if(OPTYPE.equals(StaticUtil.ACCOUNTINPUT)){
//							ret = TestUtil.applysJSON(mContext, TestUtil.tags_in_zhzl, "账户资料入库编号401","账户资料入库编号402", "01", "账户资料", "1001110324", "覃瑞敢");
//						}else if(OPTYPE.equals(StaticUtil.ACCOUNTRETURN)){
//							ret = TestUtil.applysJSON(mContext, TestUtil.tags_return_zhzl, "账户资料归还编号411","账户资料归还编号412", "04", "账户资料", "1001110325", "唐唐");
//						}
//					}else if(PAWNTYPE.equals(StaticUtil.ACCOUNTTYPE_YJK)){
//						if(OPTYPE.equals(StaticUtil.ACCOUNTINPUT)){
//							ret = TestUtil.applysJSON(mContext, TestUtil.tags_in_yjk, "印鉴卡入库编号501","印鉴卡入库编号501", "01", "印鉴卡", "1001110326", "某荣海");
//						}else if(OPTYPE.equals(StaticUtil.ACCOUNTRETURN)){
//							ret = TestUtil.applysJSON(mContext, TestUtil.tags_return_yjk, "印鉴卡归还编号511","印鉴卡归还编号512", "04", "印鉴卡", "1001110327", "杨杰");
//						}
//					}
					
//					if(OPTYPE.equals(StaticUtil.ACCDESTROY)){
//						ret = TestUtil.applysJSONDes(mContext, TestUtil.des, TestUtil.des_target_1,TestUtil.des_target_2,"销户001","销户002", StaticUtil.ACCDESTROY, "账户资料", "1001110101", "尹玉红");
//					}
//					
//					Message mymsg = new Message();
//					mymsg.what = TASKTODB;
//					mymsg.obj = ret;
//					accHandler.sendMessage(mymsg);
				}else{
					JSONObject obj;
					String retvalue=null;
					String warnmsg=null;
					Tools.writeLog(mContext,"【销户归档下载数据】"+msg.obj.toString());
					//获取返回信息
					try {
						obj = new JSONObject(ret);
						retvalue 	= 	obj.getString("retvalue");
						warnmsg 	= 	obj.getString("msg");
					} catch (JSONException e) {
						// TODO Auto-generated catch block
						e.printStackTrace();
					}
					//返回000是正常，其他是异常信息
					if(retvalue.equals("000")){
						//正常情况
						Message mymsg = new Message();
						mymsg.what = TASKTODB;
						mymsg.obj = ret;
						accHandler.sendMessage(mymsg);
					}else{
						Toast.makeText(mContext, warnmsg, Toast.LENGTH_LONG).show();
					}
				}
				
			}
			/****
			 * 将数据进行处理并将数据保存到数据库中
			 */
			else if(msg.what == TASKTODB){
				Log.e("任务完毕","任务完毕");
				String ret = msg.obj.toString();
				Log.e("tasktodb ret", ret);
				ApplysToThread applysToDBThread = new ApplysToThread(accHandler,TASKFROMDB,dbFactory,ret);
				applysToDBThread.start();
			}
			/****
			 * 从数据库中获取所需要的数据并进行数据展示
			 */
			else if(msg.what == TASKFROMDB){
				getDownDataFromDB();
//				stopLoadingAnimate();
				InventoryUtil.stopLoadingAnimate(ANIMATION_loadingCon, ANIMATION_loadingAnimation, ANIMATION_loadingView);
			}
			/*******
			 * 扫描
			 */
			else if(msg.what == SCAN){
				
				String ret = (String) msg.obj;
				Log.e("ret",ret);
				String data="";
				String[] datas = ret.split("--BB--");
				if (datas != null && datas.length == 3) {					
					data = datas[1];
				}else{
					data = ret;
				}
//				String data=msg.obj.toString();//获得扫描数据
//				Log.e("data",data);
//				System.out.println("扫描到数据: " + data);
				if(shelveFlag){//扫描货架位标签
					String temp = data.substring(0,1);
					if(SHELVEFALG.equals(temp)){//读到的标签是以	SHELVEFALG 开头
						if(data.length() >= 7){
							if(notemusic)
							soundPool.play(1,1, 1, 0, 0, 1);
//							Sound.callAlarm(mContext);//声音提醒
							//1、截取标签前6位得到实物标签
				       		String posId = data.substring(1, 7);//货架位标签截取六位
				       		//2、把货架位标签显示在sheclvePosTV上面
				       		sheclvePosTV.setText(posId);
						}else{
							Toast.makeText(mContext, "货架位标签出错!", Toast.LENGTH_SHORT).show();
						}
					}else{
						//do nothing
					}
				}else if(tagFlag){//扫描实物标签
					String temp = data.substring(0,1);
					if(SHELVEFALG.equals(temp)){//读到的是货架位标签
						//do nothing
					}else{//实物标签
						if(data.length() == 24){
//							Sound.callAlarm(getApplicationContext());//声音提醒
							//1、截取标签后21位得到实物标签
				       		String tagId = data.substring(3, 24);//货架位标签截取前六位
				       		System.out.println("新的标签：" + tagId);
				       		//2、改变界面的标签状态位已经扫描,但是不改变数据库里的状态
				       		updateNowListTags(tagId);
				       		//3、更新界面上已扫描的标签的总数
				       		updateScanTagsSize();
				       		//4、更新界面上待处理标签总数
				       		updateUndealTagsSize();
				       		Log.e("mytag",tagId);
						}else{
//							Toast.makeText(InputAndShelveActivity.this, "实物标签出错!", 1000).show();
							Log.e("??",data);
						}
					}
				}
				
			}
			
			
			/****
			else if(msg.what == UPLOADTASK){
				String ret = msg.obj.toString();
				Log.e("上传返回：",ret);
				if(msg.arg1==-1){
					Toast.makeText(mContext, "上传发生异常", Toast.LENGTH_LONG).show();
					//以下内容用于测试
					
					HTTPIP = preferences.getString("ipPort", "0").toString();
					Tools.writeLog(mContext, "【账户入库舱位绑定】"+accountPositionUpload(OPTYPE)+"\r\n");
					requestTask(HTTPIP,accountPositionUpload(OPTYPE),"positionBinding",UPLOADPOSITION);
				}else{
					JSONObject obj;
					try {
						obj = new JSONObject(ret);
						String retvalue = obj.getString("retvalue");
						String ms = obj.getString("msg");
						String tran_time = obj.getString("trantime");
						if(retvalue.equals("000")){
							//上传成功，提示给用户
							Toast.makeText(mContext, ms, Toast.LENGTH_SHORT).show();
							
							HTTPIP = preferences.getString("ipPort", "0").toString();
							Tools.writeLog(mContext, "【账户入库舱位绑定】"+accountPositionUpload(OPTYPE)+"\r\n");
							requestTask(HTTPIP,accountPositionUpload(OPTYPE),"positionBinding",UPLOADPOSITION);
							
						}else{
							//失败，系统发生错误
							Toast.makeText(mContext, ms, Toast.LENGTH_LONG).show();
						}
					} catch (JSONException e) {
						// TODO Auto-generated catch block
						e.printStackTrace();
					}
				}
			}
			
			
			
			else if(msg.what == UPLOADPOSITION){
				String ret = msg.obj.toString();
				Toast.makeText(mContext, ret, 1000).show();
				if(msg.arg1==-1){
					//发生异常，提示用户
					if(notemusic)
					Sound.failure(mContext);
					//以下测试使用
					updateDBAndList();
					whenClose();
				}else{
					//未发生异常
					JSONObject obj;
					try {
						obj = new JSONObject(ret);
						String retvalue = obj.getString("retvalue");
						String ms = obj.getString("msg");
						String tran_time = obj.getString("trantime");
						if(retvalue.equals("000")){
							//成功的声音
							if(notemusic)
							Sound.success(mContext);
							//确认成功
							Toast.makeText(getApplicationContext(), ms, Toast.LENGTH_LONG).show();
							//修改数据库
							updateDBAndList();
							//
							whenClose();
						}else{
							//确认失败
							//失败的震动
							if(notevibrate)
							Sound.vibrate_ms(mContext, 1000);
							if(notemusic)
							Sound.failure(mContext);
						}
					} catch (JSONException e) {
						// TODO Auto-generated catch block
						e.printStackTrace();
					}
				}
			}
			***/
			/****
			 * 提交到服务器后服务器返回的信息
			 */
			else if(msg.what == UPLOADPOSITION){
				String ret = msg.obj.toString();
				Log.e("上传返回：",ret);
				Tools.writeLog(mContext, "[货架位确认返回]"+ret+"\r\n");
				if(msg.arg1==-1){
					Toast.makeText(mContext, "上传发生异常", Toast.LENGTH_LONG).show();
					//以下内容用于测试
					
//					HTTPIP = preferences.getString("ipPort", "0").toString();
//					Tools.writeLog(mContext, "【账户入库舱位绑定】"+accountPositionUpload(OPTYPE)+"\r\n");
//					requestTask(HTTPIP,accountPositionUpload(OPTYPE),"positionBinding",UPLOADPOSITION);
//					submitUpLoadConfirm();
				}else{
					JSONObject obj;
					try {
						obj = new JSONObject(ret);
						String retvalue = obj.getString("retvalue");
						String ms = obj.getString("msg");
						String tran_time = obj.getString("trantime");
						if(retvalue.equals("000")){
							//上传成功，提示给用户
//							Toast.makeText(mContext, ms, Toast.LENGTH_SHORT).show();
							
//							submitBindingPositionConfirm();
							submitUpLoadConfirm();
							
						}else{
							//失败，系统发生错误
							Toast.makeText(mContext, ms, Toast.LENGTH_LONG).show();
						}
					} catch (JSONException e) {
						// TODO Auto-generated catch block
						e.printStackTrace();
					}
				}
				
			}
			
			/*****
			 * 获取需要上传的任务数据
			 */
			else if(msg.what == UPLOADTASK){
				String ret = msg.obj.toString();
				//Toast.makeText(mContext, ret, 1000).show();
				Log.e("上传确认接口返回",ret);
				Tools.writeLog(getApplicationContext(), "[上传确认返回]"+ret+"\r\n");
				if(msg.arg1==-1){
					//发生异常，提示用户
					if(notemusic)
					Sound.failure(mContext);
					//以下测试使用
//					updateDBAndList();
//					whenClose();
				}else{
					//未发生异常
					JSONObject obj;
					try {
						obj = new JSONObject(ret);
						String retvalue = obj.getString("retvalue");
						String ms = obj.getString("msg");
						String tran_time = obj.getString("trantime");
						//显示返回信息
						Toast.makeText(getApplicationContext(), ms, Toast.LENGTH_LONG).show();
						if(retvalue.equals("000")){
							//成功的声音
							if(notemusic)
							Sound.success(mContext);							
							//修改数据库
							updateDBAndList();
							//接着退出到任务清单界面
							whenClose();
						}else{
							//确认失败
							//失败的震动
							if(notevibrate)
							Sound.vibrate_ms(mContext, 1000);
							if(notemusic)
							Sound.failure(mContext);
						}
					} catch (JSONException e) {
						// TODO Auto-generated catch block
						e.printStackTrace();
					}
				}				
			}
			else if(msg.what == CLOSESINGNAL){
				Log.e("singnal","stop");
				//stopAnimateLoadingData();
				AccDestroyActivity.this.finish();
			}else if(msg.what == EXIT){
				AccDestroyActivity.this.finish();
			}

		}
	};
	@Override
	protected void onCreate(Bundle savedInstanceState) {
		// TODO Auto-generated method stub
		super.onCreate(savedInstanceState);
		preferences = getSharedPreferences("mySetting",Context.MODE_PRIVATE);
		setContentView(R.layout.activity_inaccount);
		barcode2D = new Barcode2D(this);
//		rfid = RfidClient.getInstance(this);
		inputTitleTV = (TextView)findViewById(R.id.inputTitle);
		OPTYPE=getIntent().getStringExtra("optype");//从上一个activity传回的数据
		APPLYID = getIntent().getStringExtra("applyid");//从上一个activity传回的数据
		Log.e("申请类型",OPTYPE);
//		PAWNTYPE=getIntent().getStringExtra("type");//从上一个activity传回的数据
//		if(PAWNTYPE.equals(StaticUtil.ACCOUNTTYPE_ZHZL)){
//			if(OPTYPE.equals(StaticUtil.ACCOUNTINPUT)){
//				inputTitleTV.setText("账户资料入库");
//			}else if(OPTYPE.equals(StaticUtil.ACCOUNTRETURN)){
//				inputTitleTV.setText("账户资料归还");
//			}
//		}else if(PAWNTYPE.equals(StaticUtil.ACCOUNTTYPE_YJK)){
//			if(OPTYPE.equals(StaticUtil.ACCOUNTINPUT)){
//				inputTitleTV.setText("印鉴卡入库");
//			}else if(OPTYPE.equals(StaticUtil.ACCOUNTRETURN)){
//				inputTitleTV.setText("印鉴卡归还");
//			}
//		}
		inputTitleTV.setText("销户归档");
		
		initView();
		initData();
		initReader();
		new InitTask().execute();// open();
	}

	@Override
	protected void onResume() {
		// TODO Auto-generated method stub
		super.onResume();
//		if (rfid != null) {
//			rfid.startBindService();
//			rfid.openDevice();
//		}
//		stopLoadingAnimate();
		
	}
	
	@Override
	protected void onPause() {
		// TODO Auto-generated method stub
		super.onPause();
//		if (rfid != null) {			
//			rfid.closeDevice();
//			rfid.stopBindService();
//		}
	}
	
	@Override
	protected void onDestroy() {
		// TODO Auto-generated method stub
		super.onDestroy();
//		if (rfid != null) {			
//			rfid.closeDevice();
//			rfid.stopBindService();
//		}
		close();
		Log.e("onDestroy","onDestroy");
		//停止等待动画
//		stopLoadingAnimate();
		InventoryUtil.stopLoadingAnimate(ANIMATION_loadingCon, ANIMATION_loadingAnimation, ANIMATION_loadingView);
	}

	@Override
	protected void onStart() {
		// TODO Auto-generated method stub
		super.onStart();
	}

	@Override
	protected void onStop() {
		// TODO Auto-generated method stub
		super.onStop();
	}
	
	public void initView(){
		//按钮绑定
		inShPosScanBtn = (Button)findViewById(R.id.inShPosScanBtn);//货架位扫描按钮
		inShTagScanBtn = (Button)findViewById(R.id.inShTagScanBtn);//实物扫描按钮
		inShBindBtn = (Button)findViewById(R.id.inShBindBtn);//绑定按钮
		inShSubmitBtn = (Button)findViewById(R.id.inShSubmitBtn);//提交按钮
		inShReturnBtn = (Button)findViewById(R.id.inShReturnBtn);//顶部的返回按钮
		TvApplyInfo = (TextView)findViewById(R.id.TvApplyIdInfo);
		
		BtnPointer =(Button)findViewById(R.id.BtnPointer);
		
		llBtnBlock = (LinearLayout)findViewById(R.id.insh_rel1_rel2);
		llEtBlock = (LinearLayout)findViewById(R.id.insh_rel1_rel1_ll2);
		llTvBlock1 = (LinearLayout)findViewById(R.id.insh_rel1_rel1_ll3);
		llTvBlock2 = (LinearLayout)findViewById(R.id.insh_rel1_rel1_ll4);
		//TextView绑定
		sheclvePosTV = (EditText)findViewById(R.id.insh_rel1_rel1_ll2_tv2);//货架位TextView
		tagsSizeTV = (TextView)findViewById(R.id.insh_rel1_rel1_ll3_tv2);//扫描到的标签总数TextView
		unDealTagsSizeTV = (TextView)findViewById(R.id.insh_rel1_rel1_ll4_tv2);//待处理的标签总数TextView		
		//RadioGroup，RadioButton绑定
		taskRG = (RadioGroup)findViewById(R.id.insh_rel1_rel1_ll1_rg);//单选框
		finishRB = (RadioButton)findViewById(R.id.insh_rel1_rel1_ll1_rb2);//查看完成的单选按钮
		unfinishRB = (RadioButton)findViewById(R.id.insh_rel1_rel1_ll1_rb1);//查看未完成的单选按钮
		//listview
		accList = (ListView)findViewById(R.id.lvAccount);
		//动画相关
//		loadingCon = (RelativeLayout)findViewById(R.id.loading_con);
//		startLoadingAnimate();
		//设置显示单号
		TvApplyInfo.setText("申请流水号："+APPLYID);
		
		ANIMATION_loadingCon 		= (RelativeLayout)findViewById(R.id.loading_con);
		ANIMATION_loadingView 		= (View)findViewById(R.id.directsend_loading_view);
		ANIMATION_loadingAnimation 	= (AnimationDrawable)ANIMATION_loadingView.getBackground();
		ANIMATION_loadingInfo		= (TextView)findViewById(R.id.loading_info);
		InventoryUtil.startLoadingAnimate(ANIMATION_loadingCon, ANIMATION_loadingAnimation, ANIMATION_loadingView, ANIMATION_loadingInfo, INFO_loadingdata);
		/****
		 * 监听扫描货架位按钮
		 */
		inShPosScanBtn.setOnClickListener(new View.OnClickListener() {
			
			public void onClick(View arg0) {
				// TODO Auto-generated method stub
				System.out.println("点击了	货架位扫描按钮");
				start();
				if(tagFlag){
					Toast.makeText(mContext, "请先停止扫描实物标签,再扫描货架位标签!", Toast.LENGTH_SHORT).show();
				}else{
					if(!inShPosScanState){
						try{
//							reader.startRead();
						}catch(Exception e){
							e.printStackTrace();
							return;
						}
//						inShPosScanBtn.setText("停止");
//						scan.startScan();
//						shelveFlag = true;
					}else{
//						try{
//							reader.stopRead();
//						}catch(Exception e){
//							e.printStackTrace();
//							return;
//						}
						inShPosScanBtn.setText("扫描\n货架");
//						scan.stopScan();
						reader.stopRead();
						shelveFlag = false;
						inShPosScanBtn.setBackgroundResource(R.drawable.btn_acc_op_normal);
						inShPosScanBtn.setTextColor(Color.rgb(0,171,243));
						
						inShTagScanBtn.setBackgroundResource(R.drawable.btn_acc_op_pressed);
						inShTagScanBtn.setTextColor(Color.WHITE);
						BtnPointer.setBackgroundResource(R.drawable.btn_acc_pointer_top);
						
						inShSubmitBtn.setBackgroundResource(R.drawable.btn_acc_op_normal);
						inShSubmitBtn.setTextColor(Color.rgb(0,171,243));
					}
					inShPosScanState = !inShPosScanState;
				}
			}
		});
		
		/*****
		 * 监听扫描实物按钮
		 */
		inShTagScanBtn.setOnClickListener(new View.OnClickListener() {			
			public void onClick(View arg0) {
				// TODO Auto-generated method stub
				System.out.println("点击了	实物扫描按钮");
				if(shelveFlag){
					Toast.makeText(mContext, "请先停止扫描货架位标签,再扫描实物标签!", Toast.LENGTH_SHORT).show();
				}else{
					if(sheclvePosTV.getText().toString().equals("")){
						Toast.makeText(mContext, "请先扫描货架位标签!", Toast.LENGTH_SHORT).show();
					}else{
						if(!inShTagScanState){
							try{
								reader.startRead();
							}catch(Exception e){
								e.printStackTrace();
								return;
							}
							inShTagScanBtn.setText("停止");
//							scan.startScan();
							tagFlag = true;
							
						}else{
							try{
								reader.stopRead();
							}catch(Exception e){
								e.printStackTrace();
								return;
							}
							inShTagScanBtn.setText("扫描\n实物");
//							scan.stopScan();
							tagFlag = false;
							//sortList();//排序显示List
							inShTagScanBtn.setBackgroundResource(R.drawable.btn_acc_op_normal);
							inShTagScanBtn.setTextColor(Color.rgb(0,171,243));
							
							inShBindBtn.setBackgroundResource(R.drawable.btn_acc_op_pressed);
							inShBindBtn.setTextColor(Color.WHITE);
							BtnPointer.setBackgroundResource(R.drawable.btn_acc_pointer_right);
							
						}
						inShTagScanState = !inShTagScanState;
					}
				}
			}
		});
		
		/******
		 * 监听绑定按钮
		 */
		inShBindBtn.setOnClickListener(new View.OnClickListener() {
			
			public void onClick(View arg0) {
				// TODO Auto-generated method stub
				
				if(tagFlag || shelveFlag){
					Toast.makeText(mContext, "请先停止扫描货架位标签或实物标签,再进行绑定!", Toast.LENGTH_SHORT).show();
				}else{
					//获取已经扫描的标签并存储到一个list里面
					saveBindPosAndTags();
					//sortList();//排序显示List
					
					
					inShBindBtn.setBackgroundResource(R.drawable.btn_acc_op_normal);
					inShBindBtn.setTextColor(Color.rgb(0,171,243));
					
					
					inShSubmitBtn.setBackgroundResource(R.drawable.btn_acc_op_pressed);
					inShSubmitBtn.setTextColor(Color.WHITE);
					BtnPointer.setBackgroundResource(R.drawable.btn_acc_pointer_bottom);
					
					inShPosScanBtn.setBackgroundResource(R.drawable.btn_acc_op_pressed);
					inShPosScanBtn.setTextColor(Color.WHITE);
					sheclvePosTV.setFocusable(false);
					sheclvePosTV.setFocusableInTouchMode(true);
				}
			}
		});
		
		
		/******
		 * 监听提交按钮
		 */
		inShSubmitBtn.setOnClickListener(new View.OnClickListener() {
			
			public void onClick(View arg0) {
				// TODO Auto-generated method stub
				boolean isCheckImportCommit =  AccDestroyActivity.this.getSharedPreferences("SP", MODE_PRIVATE)
						.getBoolean("isCheckImportCommit", true);
				if(isCheckImportCommit){
					if(tagFlag || shelveFlag){
	        			Toast.makeText(mContext, "请先停止扫描货架位标签或实物标签,再进行提交!", Toast.LENGTH_SHORT).show();
	        		}else{
	        			if(!CommonUtil.checkIfBindedAll(accounts)){
	        				CommonUtil.showConfirmDialog(AccDestroyActivity.this,
	        						"该申请单下所有实物必须全部被绑定才能提交！\r\n" 
	        						+"\r\n温馨提示：" +
	        						"\r\n同一申请单下的实物可以分开绑定到不同货架，具体操作请参看操作手册！"
	        						);
	        			}else{
	        				commit();
	        			}
	        		}
				}
				else{
					alert.show();
				}			
			}
		});
		
		inShReturnBtn.setOnClickListener(new View.OnClickListener() {
			public void onClick(View arg0) {
				// TODO Auto-generated method stub
				if(tagFlag || shelveFlag){
					Toast.makeText(mContext, "请先停止扫描再退出!", Toast.LENGTH_SHORT).show();
				}else{
					whenClose();
				}
				
			}
		});
		
		/************
		 * 待处理和已完成的选择
		 */
		taskRG.setOnCheckedChangeListener(new OnCheckedChangeListener() {        
             public void onCheckedChanged(RadioGroup arg0, int arg1) {
                 // TODO Auto-generated method stub
                 //获取变更后的选中项的ID
                 int radioButtonId = arg0.getCheckedRadioButtonId();
                 //根据ID获取RadioButton的实例
                 RadioButton rb = (RadioButton)findViewById(radioButtonId);
                 if(rb.getText().toString().equals("待处理")){
                	 getDownDataFromDB();  
                	 //显示操作按钮
                	 llBtnBlock.setVisibility(View.VISIBLE);
                	 llEtBlock.setVisibility(View.VISIBLE);
                	 llTvBlock1.setVisibility(View.VISIBLE);
                	 llTvBlock2.setVisibility(View.VISIBLE);
                	 
                 }else if(rb.getText().toString().equals("已完成")){
                	 Log.e("radio","已完成");
                	 getFinishListFromDB();
                	 //隐藏操作按钮
                	 llBtnBlock.setVisibility(View.GONE);
                	 llEtBlock.setVisibility(View.GONE);
                	 llTvBlock1.setVisibility(View.GONE);
                	 llTvBlock2.setVisibility(View.GONE);
                 }
             }
        });
		
		//初始化提示框
		alert = new AlertDialog.Builder(this)
		.setTitle("上传提示")
		.setMessage("您确定要上传吗？")		
		.setPositiveButton("确定", new DialogInterface.OnClickListener() {
			public void onClick(DialogInterface dialog, int which) {
				try{
	        		if(tagFlag || shelveFlag){
	        			Toast.makeText(mContext, "请先停止扫描货架位标签或实物标签,再进行提交!", Toast.LENGTH_LONG).show();
	        		}else{
	        			commit();
	        		}
	        	}catch(Exception e){
		    	   //do nothing
	        	} 
		}})
		.setNegativeButton("取消",null);
		
		//初始化读写器
		initRfid();
		
		accList.setClickable(true);
		accList.setOnItemClickListener(new OnItemClickListener(){
			public void onItemClick(AdapterView<?> arg0, View arg1, int arg2,
					long arg3) {
				Log.e("clicked","clicked");
//				startLoadingAnimate();
//				Account acc = (Account)accList.getItemAtPosition(arg2);
//				Toast.makeText(mContext,acc.getRfid_code(),1000).show();
//				Intent in = new Intent(AccDestroyActivity.this,AccDetailActivity.class);
//				in.putExtra("rfidcode", acc.getRfid_code());
//				startActivity(in);
			}
		});
		
		
		//监听货架位框的焦点
		sheclvePosTV.setOnFocusChangeListener(new View.OnFocusChangeListener() {
			public void onFocusChange(View v, boolean hasFocus) {
				// TODO 自动生成的方法存根
				if(hasFocus){							
					inShTagScanBtn.setBackgroundResource(R.drawable.btn_acc_op_pressed);
					inShTagScanBtn.setTextColor(Color.WHITE);
					BtnPointer.setBackgroundResource(R.drawable.btn_acc_pointer_top);
							
					inShPosScanBtn.setBackgroundResource(R.drawable.btn_acc_op_normal);
					inShPosScanBtn.setTextColor(Color.rgb(0,171,243));
							
				}else{

				}
			}
		});
	}
	/*****
	 * 初始化数据
	 */
	public void initData(){
		//获取上下文对象
		mContext = getApplicationContext();
		//获取IP地址
		HTTPIP = preferences.getString("ipPort", "0").toString();
		/*****
		 * 因为在申请单中进行了下载，此处不需要重复进行,直接从数据库获取数据
		 */
//		requestTask(HTTPIP,getRequestData(OPTYPE),"applyInfoDownLoad",TASKDOWNLOAD);
		accHandler.sendEmptyMessage(TASKFROMDB);
		
		accAdapter=new AccDestroyAdapter(getApplicationContext(), accounts);
		accList.setAdapter(accAdapter);//绑定适配器
		accAdapter.notifyDataSetChanged();
		
		dbFactory=new DBFactory(mContext);
		//
		soundPool= new SoundPool(10,AudioManager.STREAM_SYSTEM,5);
		soundPool.load(this,R.raw.duka3,1);
		//
		SharedPreferences sp = getSharedPreferences("SP",Context.MODE_PRIVATE);
		notevibrate = sp.getBoolean("isNoteVibrate", false);
		notemusic = sp.getBoolean("isNoteMusic", false);
		Log.e("music",String.valueOf(notemusic));
		Log.e("vibrate",String.valueOf(notevibrate));
		
	}
	
	/****
	 * 初始化RFID读写器
	 */
	private void initRfid() {
//		rfid = RfidClient.getInstance(this);
//		scan=new ScanBase(getApplicationContext(), rfid, accHandler);
	}
	
	/*************
	 * 该方法启动一个线程下载入库任务数据
	 * @param ip
	 * @param data
	 * @param what
	 */
	public void requestTask(String ip,String data,String method,int what){
		RequestThreadTwo reqcheckplanThread = new RequestThreadTwo(
				"inXml",
				data,
				"http://com/znwg/server/mobile/MobileService/",
				method,
				ip,
				accHandler,
				what);
		reqcheckplanThread.start();
	}
	/****
	 * 通过该方法获取请求的数据
	 * @param type
	 * @return
	 */
	public String getRequestData(String type){
		String data = null;
		if(type.equals(StaticUtil.ACCOUNTINPUT)){//入库操作	01
			AccTaskRequest  req = new AccTaskRequest();	
			LoginResponse login = LoginResponseLab.get(getApplicationContext()).getLoginResponse();
			req.setOptype(StaticUtil.ACCOUNTINPUT);
			req.setOrgid(login.getOrgid());
			req.setUserid(login.getUserid());
			req.setUsername(login.getUsername());
			data = JSON.toJSONStringWithDateFormat(req, "yyyy-MM-dd HH:mm:ss");	
			
		}else if(type.equals(StaticUtil.ACCOUNTRETURN)){
			AccTaskRequest  req = new AccTaskRequest();	
			LoginResponse login = LoginResponseLab.get(getApplicationContext()).getLoginResponse();
			req.setOptype(StaticUtil.ACCOUNTRETURN);
			req.setOrgid(login.getOrgid());
			req.setUserid(login.getUserid());
			req.setUsername(login.getUsername());
			data = JSON.toJSONStringWithDateFormat(req, "yyyy-MM-dd HH:mm:ss");	
			
		}else if(type.equals(StaticUtil.ACCDESTROY)){
			AccTaskRequest  req = new AccTaskRequest();	
			LoginResponse login = LoginResponseLab.get(getApplicationContext()).getLoginResponse();
			req.setOptype(StaticUtil.ACCDESTROY);
			req.setOrgid(login.getOrgid());
			req.setUserid(login.getUserid());
			req.setUsername(login.getUsername());
			data = JSON.toJSONStringWithDateFormat(req, "yyyy-MM-dd HH:mm:ss");	
		}else if(type.equals("4")){
			
		}
		Log.e("json",data);
		return data;
	}
	
	//更新当前ListView里的标签状态
	public void updateNowListTags(String tagId){
		if(accounts == null){ 
				//do nothing
		}
		for(int i = 0; i < accounts.size(); i++){
			Account acc = accounts.get(i);
			if(tagId.equals(acc.getRfid_code()) && (!"已扫描".equals(acc.getState()))&&(!"已绑定".equals(acc.getState()))){
//				Sound.callAlarm(getApplicationContext());//声音提醒
				if(notemusic)
				soundPool.play(1,1, 1, 0, 0, 1);
				acc.setState("已扫描");//改变状态
				//默认选中绑定
				AccDestroyAdapter.isSelected.put(i, true);
			}else{
				
//				for(int j = 0;j<acc.getTarget().size();j++){
//					Account cacc = acc.getTarget().get(j);
//					String ccode = cacc.getRfid_code();
//					String cstate = cacc.getState();
//					if(tagId.equals(ccode) && (!"已扫描".equals(cstate))&&(!"已绑定".equals(cstate))){
////						Sound.callAlarm(getApplicationContext());//声音提醒
//						cacc.setState("已扫描");//改变状态
//						//默认选中绑定
//						AccDestroyChildAdapter.isSelected.put(i, true);
//					}
//				}
			}
			
		}
		//刷新
		accAdapter=new AccDestroyAdapter(getApplicationContext(), accounts);
		accList.setAdapter(accAdapter);//绑定适配器
		accAdapter.notifyDataSetChanged();
		//每次都需要刷新可能会影响效率，性能上出现问题时可以将该段代码注释掉
		//sortList();
		CommonUtil.sortDesAccountList(getApplicationContext(), accList, accAdapter, accounts, false);//排序显示List
	} 
	
	//更新扫描到标签的总数
	public void updateScanTagsSize(){
		if(accounts == null){
				//do nothing
		}else{
			int size = 0;
			for(int i = 0; i < accounts.size(); i++){
				Account acc = accounts.get(i);
				if("已扫描".equals(acc.getState()) || "已绑定".equals(acc.getState())){
					size++;
				}
			}
			String tagsScansize = Integer.toString(size);
			tagsSizeTV.setText(tagsScansize);
		}
	}
	//更新待处理到标签的总数
	public void updateUndealTagsSize(){
		if(accounts == null){
			//do nothing
		}else{
			int size = 0;
			for(int i = 0; i < accounts.size(); i++){
				Account acc = accounts.get(i);
				if("待处理".equals(acc.getState())){
					size++;
				}
			}
			String undealTagsSize = Integer.toString(size);
			unDealTagsSizeTV.setText(undealTagsSize);
		}
	}
	/*****
	 * 绑定当前扫描到的标签与货架位
	 */
	public void saveBindPosAndTags(){
    	String posi = null;
    	AccountPosition accPosi = new AccountPosition();
    	if(sheclvePosTV.getText().toString().length()==6 || sheclvePosTV.getText().toString().length()==7){
    		System.out.println("if货架位 ==" + sheclvePosTV.getText());
    		posi = sheclvePosTV.getText().toString();
    		//poses = poses + pos + "_";
    		ArrayList<String> tagsids = new ArrayList<String>();
    		for(int i = 0; i < accounts.size(); i++){
        		Account acc = accounts.get(i);
        		if(AccDestroyAdapter.isSelected.get(i) && acc.getState().equals("已扫描")){//选中了绑定状态
//        			if(ifChildAllScan(acc.getTarget())){
        				Log.e("children scan","yes");
        				acc.setState("已绑定");//已绑定状态
        				acc.setPosition(posi);
        				tagsids.add(acc.getRfid_code());
        				applyMap.put(acc.getApply_id(), acc.getApply_id());
//        			}else{
//        				Log.e("children scan","no");
//        			}
        		}
        	}
    		//避免空操作时造成插入空数据
    		if(tagsids.size()>0){
    			accPosi.setPosition(posi);
    			accPosi.setPawnids(tagsids);
    			bindingPosiTags.add(accPosi);
    		}
    		
    	}else{
    		System.out.println("else货架位 ==" + sheclvePosTV.getText());
    		Toast.makeText(this, "货架位标签不正确,请先扫描货架位标签!", Toast.LENGTH_LONG).show();
    		return;
    	}
    	if(bindingPosiTags.size()>0){
        	//刷新
        	accAdapter=new AccDestroyAdapter(getApplicationContext(), accounts);
			accList.setAdapter(accAdapter);//绑定适配器
			accAdapter.notifyDataSetChanged();
        	//清除货架位标签号
        	sheclvePosTV.setText("");
    	}else{
//    		Toast.makeText(this, "没有可以绑定的数据,请选择要绑定的数据!", Toast.LENGTH_LONG).show();
    		Toast.makeText(this, "请扫描完该任务下的所有任务再绑定!", Toast.LENGTH_LONG).show();
    	}
    	Tools.writeLog(mContext, "绑定位置"+JSON.toJSONString(bindingPosiTags)+"\r\n");
    	Log.e("position",JSON.toJSONString(bindingPosiTags));
    	
    	updateScanTagsSize();
		updateUndealTagsSize();
    }
	public boolean ifChildAllScan(ArrayList<Account> accList){
		Log.e("child list",JSON.toJSONString(accList));
		for(int i=0;i<accList.size();i++){
			if(accList.get(i).getState().equals("已扫描")){
				//暂时不处理
			}else{
				return false;
			}			
		}
		return true;
	}
	
	//对标签排序刷新显示
	public void sortList(){
		if(accounts == null){
		//do nothing
		}else{
			//对tagsLVNoFinishList里面的标签进行排序
			Collections.sort(accounts, new Comparator<Account>() {
				public int compare(Account arg0, Account arg1) {
					return arg0.getState().compareTo(arg1.getState());
				}
			});
			//刷新
			accAdapter=new AccDestroyAdapter(getApplicationContext(), accounts);
			accList.setAdapter(accAdapter);//绑定适配器
			accAdapter.notifyDataSetChanged();
		}	
	}	
	
	public void getDownDataFromDB(){
//		if(OPTYPE.equals(StaticUtil.ACCOUNTINPUT)){
			accounts = dbFactory.getDestroyTaskList(OPTYPE,"待处理",APPLYID);
			Tools.writeLog(mContext, "【数据库中获取的销户归档数据】"+JSON.toJSONString(accounts)+"\r\n");
//		}else if(OPTYPE.equals("2")){//入库
//			
//		}
		//默认显示未完成的
		accAdapter=new AccDestroyAdapter(getApplicationContext(), accounts);
		accList.setAdapter(accAdapter);//绑定适配器
		accAdapter.notifyDataSetChanged();
		updateScanTagsSize();
		updateUndealTagsSize();
	}
	public void getFinishListFromDB(){
//		if(OPTYPE.equals(StaticUtil.ACCOUNTINPUT)){
			accountsFinish = dbFactory.getDestroyTaskList(OPTYPE,"已完成",APPLYID);
//		}else if(OPTYPE.equals("2")){//入库
//			
//		}
		//默认显示未完成的
		accAdapter=new AccDestroyAdapter(getApplicationContext(), accountsFinish);
		accList.setAdapter(accAdapter);//绑定适配器
		accAdapter.notifyDataSetChanged();
		updateScanTagsSize();
		updateUndealTagsSize();
	}
	
	
	//提交扫描到的数据到服务器
	public void submitUpLoadConfirm()
	{
		String uploadJson="";
		try {
			uploadJson = getUploadJson(OPTYPE);
			Log.e("upload", uploadJson);
		} catch (Exception e) {
			e.printStackTrace();
		}
		if(!uploadJson.equals("")){
			System.out.println("提交数据字符串: " + uploadJson);
			//2、入库提交
			String url = preferences.getString("ipPort", "0").toString();//String url="10.14.22.211:80"
			String method="confirmInfoUpLoad";
			Tools.writeLog(getApplicationContext(),"["+OPTYPE+"]["+PAWNTYPE+"][上传确认接口-上传数据]"+uploadJson+"\n\n");
			HTTPIP = preferences.getString("ipPort", "0").toString();
			
			requestTask(HTTPIP,uploadJson,"applyInfoUpLoad",UPLOADTASK);
		}else{
			Toast.makeText(this, "没有可以提交的数据!", Toast.LENGTH_LONG).show();
		}
	}
	
	public void submitBindingPositionConfirm(){
		HTTPIP = preferences.getString("ipPort", "0").toString();
		Tools.writeLog(mContext, "["+OPTYPE+"]["+PAWNTYPE+"][货架位确认接口-上传数据]"+accountPositionUpload(OPTYPE)+"\r\n");
		requestTask(HTTPIP,accountPositionUpload(OPTYPE),"positionBinding",UPLOADPOSITION);
	}
	
	public String getUploadJson(String type){
		AccountUploadConfirm accUploadConfirm = new AccountUploadConfirm();
		try{
			LoginResponse login = LoginResponseLab.get(getApplicationContext()).getLoginResponse();
			accUploadConfirm.setUserid(login.getUserid());
			accUploadConfirm.setUsername(login.getUsername());
			accUploadConfirm.setOptype(type);
			Iterator it = applyMap.entrySet().iterator();
			while(it.hasNext()){
				Entry<String,Object> entry = (Entry)it.next();
				Object oj = entry.getKey();
				String apply_id = oj.toString();
				AccountApply aa = new AccountApply();
				aa.setApplyid(apply_id);
				ArrayList<String> rfid_code = new ArrayList<String>();
				for(int i=0;i<accounts.size();i++){
					if(oj.toString().equals(accounts.get(i).getApply_id())){
						if(accounts.get(i).getState().equals("已绑定")){
							rfid_code.add(accounts.get(i).getRfid_code());
						}						
					}
				}
				aa.setPawnids(rfid_code);
				bindingApplyidTags.add(aa);
			}
			accUploadConfirm.setApplys(bindingApplyidTags);
		}catch(Exception e){
			e.printStackTrace();
		}
		return JSON.toJSONString(accUploadConfirm);
	}
	
	public String accountPositionUpload(String type){
		AccountPositionConfirm  apc = new AccountPositionConfirm();
		apc.setOptype(type);
		//apc.setTask_id("李晗");
		LoginResponse login = LoginResponseLab.get(getApplicationContext()).getLoginResponse();
		apc.setUserid(login.getUserid());
		apc.setUsername(login.getUsername());
		apc.setOrgid(login.getOrgid());
		apc.setPositions(bindingPosiTags);
		return JSON.toJSONString(apc);
	}
	
	//上架完成后更新数据库和界面的标签状态
	public void updateDBAndList(){
		//因为是按申请单提交的，所以应该把扫描提交和未扫描提交的区别出来，提交的状态都改为“已完成”，未提交的当然是“待处理”
		for(int i = 0; i < accounts.size(); i++){
			Account acc = accounts.get(i);
			if("已绑定".equals(acc.getState())){
				String sql="update pabaccount set state='已完成' where apply_id='" + acc.getApply_id()+ "' and rfid_code='"+acc.getRfid_code()+"'";
				dbFactory.update(sql);
			}
		}
		//按照申请单进行处理，提交成功则该申请单下的所有实物都应该是已完成的状态
		String sql="update pabaccount set apply_state='1' where apply_id='" +APPLYID+ "'";
		dbFactory.update(sql);
		//重新从数据库里获得更新过的数据
		getDownDataFromDB();
		accAdapter=new AccDestroyAdapter(getApplicationContext(), accounts);
		accList.setAdapter(accAdapter);//绑定适配器
		accAdapter.notifyDataSetChanged();
		//更新扫描到标签的总数
		updateScanTagsSize();
		//更新待处理到标签的总数
		updateUndealTagsSize();
	}

	@Override
	public void getBarcode(String barcode) {
		String temp = barcode.substring(0, 1);
		if (SHELVEFALG.equals(temp)) {//读到的标签是以	SHELVEFALG 开头
			if (barcode.length() >= 7) {
				Sound.callAlarm(getApplicationContext());//声音提醒
				//1、截取标签前6位得到实物标签
//				String posId = barcode.substring(1, 7);//货架位标签截取六位
				//2、把货架位标签显示在sheclvePosTV上面
				sheclvePosTV.setText(barcode.replace("F","").trim());
			} else {
				Toast.makeText(AccDestroyActivity.this, "货架位标签出错!", Toast.LENGTH_LONG).show();
			}
		} else {
			//do nothing
		}
		stop();
	}
	/*******
	 * 加载等待动画
	 */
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
	
	/*****
	 * 停止动画
	 */
//	public void stopLoadingAnimate(){
//		if(loadingAnimation!=null){
//			loadingAnimation.stop();//数据返回就停止动画
//			DirectInitLoading.setVisibility(View.GONE);//数据返回停止动画后将动画容器隐藏
//			loadingCon.setVisibility(View.GONE);//隐藏动画容器
//		}
//	}
	/*****
	 * 解析数据并保存数据到数据库中
	 * @author Administrator
	 *
	 */
	class ApplysToThread extends Thread{
		private Handler mHandler = null;
		private DBFactory dbFactory = null;
		private int what = 0;
		private String json;
		public ApplysToThread(Handler mHandler,int what,DBFactory dbFactory,String json) {
			super();
			this.mHandler = mHandler;
			this.dbFactory = dbFactory;
			this.what = what;
			this.json = json;
		}
		@Override
		public void run() {
			// TODO Auto-generated method stub
			super.run();
			ArrayList<Account> acc_list =  new ArrayList<Account>();
			try{
				JSONObject obj  	=	new JSONObject(json);
				String retvalue 	= 	obj.getString("retvalue");
				String msg 			= 	obj.getString("msg");
				String tran_time 	= 	obj.getString("trantime");
				
				JSONArray applys 	= 	obj.getJSONArray("applys");
				
				if(applys.length()>0){
					for(int i = 0;i<applys.length();i++){
						JSONObject objApply = 	applys.getJSONObject(i);
						String apply_id 	= 	objApply.getString("apply_id");
						String apply_type 	= 	objApply.getString("apply_type");
						String type			=	objApply.getString("type");
						JSONArray pawns= objApply.getJSONArray("pawns");
						Log.e("pawns",pawns.toString());
						if(pawns.length()>0){
							for(int j =0;j<pawns.length();j++){
								JSONObject objPawn = pawns.getJSONObject(j);
								Log.e("一个资料",objPawn.toString());
								String acc_name = objPawn.getString("acc_name");
								String acc_no = objPawn.getString("acc_no");
								String rfid_code = objPawn.getString("rfid_code");
								String position="";
								if(!objPawn.isNull("position")){
									position = objPawn.getString("position");
								}else{
									Log.e("position","不存在");
								}
								JSONArray target = null;// = objPawn.getJSONArray("target_pawn");
								//确定是否存在目标集合字段
								if(!objPawn.isNull("target_pawn")){
									Log.e("target_pawn","存在该字段");
									target = objPawn.getJSONArray("target_pawn");
								}else{
									Log.e("target_pawn","不存在");
								}
								
								if(!dbFactory.isExistAccountTask(apply_id, rfid_code, apply_type))
								{
									dbFactory.downloadAccountToDB(
											apply_id,
											apply_type,
											rfid_code,
											acc_name,
											acc_no,
											position,
											tran_time,
											"待处理",
											"parent",
											"0"
									);
								}
								//目标集合字段不为空
								if(target!=null&&target.length()>0){
									for(int k =0;k<target.length();k++){
										JSONObject objTarget = target.getJSONObject(k);
										Log.e("参考",objTarget.toString());
										String acc_name_t= objTarget.getString("acc_name");
										String acc_no_t = objTarget.getString("acc_no");
										String rfid_code_t = objTarget.getString("rfid_code");
										String position_t="";
										if(!objPawn.isNull("position")){
											position_t = objTarget.getString("position");
										}
										if(!dbFactory.isExistAccountTask(apply_id, rfid_code_t, apply_type)){
											dbFactory.downloadAccountToDB(
													apply_id,
													apply_type,
													rfid_code_t,
													acc_name_t,
													acc_no_t,
													position_t,
													tran_time,
													"待处理",
													"child",
													"0"
											);
										}
									}
								}else{
									
								}
							}
						}
					}
				}else{
					Log.e("error","集合为空");
				}
				
				Log.e("retvalue", retvalue);
				Log.e("msg", msg);
				Log.e("tran_time", tran_time);
				Log.e("applys", applys.toString());
				//dbFactory.downloadAccountToDB();
				mHandler.sendEmptyMessage(what);
			}catch(Exception e){
				e.printStackTrace();
				mHandler.sendEmptyMessage(what);
			}
		}
		
		
		
	}	
	
//	class CloseRFIDThread extends Thread{
//		 private RfidClient mRfid;
//		 private Handler mHandler;
//		 private int mWhat;
//		 public CloseRFIDThread(RfidClient rfidclient,Handler handler,int mwhat){
//			 this.mRfid = rfidclient;
//			 this.mHandler = handler;
//			 this.mWhat = mwhat;
//		 }
//		@Override
//		public void run() {
//			// TODO Auto-generated method stub
//			super.run();
//			
////			if(mRfid!=null){
////				mRfid.closeDevice();
////				mRfid.stopBindService();
////			}else{
////				
////			}
//			mHandler.sendEmptyMessage(mWhat);
//		}
//		 
//	}
	
	
	
	@Override
	public boolean onKeyDown(int keyCode, KeyEvent event) {
		// TODO Auto-generated method stub
		if (keyCode == KeyEvent.KEYCODE_BACK )  
		{  
	        if(tagFlag || shelveFlag){
				Toast.makeText(getApplicationContext(), "退出前请先停止扫描!", Toast.LENGTH_LONG).show();				
			}else{
				whenClose();
			}
		}  
		return false;       	
	}
	
	public void whenClose(){
//		startLoadingAnimate();
//		CloseRFIDThread closeThread = new CloseRFIDThread(rfid,accHandler,CLOSESINGNAL);
//		closeThread.start();
		checkExit();
	}
	
	/**
	 * 初始化读写器
	 */
	private void initReader() {
		reader = new RfidReader(getApplicationContext(),accHandler,28,10);
	}

	/**
	 * 退出检测
	 */
	public void checkExit() {
		// TODO Auto-generated method stub
		// TODO Auto-generated method stub
		if(InventoryUtil.isLoadingShowing(ANIMATION_loadingCon,ANIMATION_loadingAnimation,
				ANIMATION_loadingView)||tagFlag){
//			Toast.makeText(getApplicationContext(), INFO_wait, Toast.LENGTH_SHORT).show();
			if(tagFlag){
				Toast.makeText(getApplicationContext(), INFO_scanning_cannot_back, Toast.LENGTH_SHORT).show();
			}else{
				Toast.makeText(getApplicationContext(), INFO_wait, Toast.LENGTH_SHORT).show();
			}
		}else{
			InventoryUtil.startLoadingAnimate(ANIMATION_loadingCon,ANIMATION_loadingAnimation,
					ANIMATION_loadingView,ANIMATION_loadingInfo,INFO_exitting);
			new Thread(){

				@Override
				public void run() {
					// TODO Auto-generated method stub
					super.run();
					if(reader!=null){
						reader.closeDevice();
						reader.powerDown();
					}else{
						accHandler.sendEmptyMessage(EXIT);
						return;
					}
					int counter =1;
					while(!Thread.currentThread().isInterrupted()&&(0!=counter)){
						try {
							Thread.sleep(500);
							counter--;
						} catch (InterruptedException e) {
							// TODO Auto-generated catch block
							e.printStackTrace();
						}						
					}
					accHandler.sendEmptyMessage(EXIT);
				}
				
			}.start();
			
		}
	}

	public class InitTask extends AsyncTask<String, Integer, Boolean> {
		ProgressDialog mypDialog;

		@Override
		protected Boolean doInBackground(String... params) {
			// TODO Auto-generated method stub
			try {
				open();
				Thread.sleep(1000);
			} catch (InterruptedException e) {
				e.printStackTrace();
			}
			return true;
		}

		@Override
		protected void onPostExecute(Boolean result) {
			super.onPostExecute(result);
			mypDialog.cancel();
		}

		@Override
		protected void onPreExecute() {
			// TODO Auto-generated method stub
			super.onPreExecute();
			mypDialog = new ProgressDialog(AccDestroyActivity.this);
			mypDialog.setProgressStyle(ProgressDialog.STYLE_SPINNER);
			mypDialog.setMessage("加载中...");
			mypDialog.setCanceledOnTouchOutside(false);
			mypDialog.setCancelable(false);
			mypDialog.show();
		}

	}

	private void open() {
		barcode2D.open(this, this);
	}

	private void start() {
		barcode2D.startScan(this);
	}

	private void stop() {
		barcode2D.stopScan(this);
	}

	private void close() {
		barcode2D.stopScan(this);
		barcode2D.close(this);
	}
	
	public void commit(){
		setResult(RESULT_OK);//确定按钮事件
		if(tagFlag || shelveFlag){
			Toast.makeText(mContext, "请先停止扫描货架位标签或实物标签,再进行提交!", Toast.LENGTH_LONG).show();
		}else{
			//清空历史数据
			bindingApplyidTags.clear();
			//提交数据
			submitBindingPositionConfirm();
			inShSubmitBtn.setBackgroundResource(R.drawable.btn_acc_op_normal);
			inShSubmitBtn.setTextColor(Color.rgb(0,171,243));			
			inShPosScanBtn.setBackgroundResource(R.drawable.btn_acc_op_pressed);
			inShPosScanBtn.setTextColor(Color.WHITE);
			BtnPointer.setBackgroundResource(R.drawable.btn_acc_pointer_left);
		}
	}
}
