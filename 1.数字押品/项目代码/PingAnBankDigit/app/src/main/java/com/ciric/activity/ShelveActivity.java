package com.ciric.activity;

import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

import rfid.lib.client.RfidClient;

import com.alibaba.fastjson.JSON;
import com.ciric.adapter.ShelveAdapter;
import com.ciric.bean.AccountPosition;
import com.ciric.bean.AccountPositionConfirm;
import com.ciric.bean.BindPosTagsBean;
import com.ciric.bean.LoginResponse;
import com.ciric.bean.LoginResponseLab;
import com.ciric.bean.PubInOutBean;
import com.ciric.bean.ShelveRespose;
import com.ciric.thread.RequestThread;
import com.ciric.thread.RequestThreadSix;
import com.ciric.util.Barcode2D;
import com.ciric.util.IBarcodeResult;
import com.ciric.util.InventoryUtil;
import com.ciric.util.RfidReader;
import com.ciric.util.ShelveParser;
import com.ciric.util.Sound;
import com.ciric.util.Tools;
import com.ciric.util.resultParser;
import com.ciric.util.shelveSubmitPaser;
import com.szcatic.common.ExitManager;
import com.szcatic.common.LoadingAnimationManager;

import android.app.Activity;
import android.app.AlertDialog;
import android.app.ProgressDialog;
import android.content.Context;
import android.content.DialogInterface;
import android.content.Intent;
import android.content.SharedPreferences;
import android.graphics.drawable.AnimationDrawable;
import android.media.AudioManager;
import android.media.SoundPool;
import android.os.AsyncTask;
import android.os.Bundle;
import android.os.Handler;
import android.os.Message;
import android.util.Log;
import android.view.View;
import android.view.WindowManager;
import android.view.View.OnClickListener;
import android.widget.AdapterView;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ListView;
import android.widget.RadioButton;
import android.widget.RadioGroup;
import android.widget.RelativeLayout;
import android.widget.Spinner;
import android.widget.TextView;
import android.widget.Toast;

import org.json.JSONException;
import org.json.JSONObject;

public class ShelveActivity extends BaseActivity implements OnClickListener, IBarcodeResult {
	//界面有关
	private Button shelvePosScanBtn;//货架位扫描按钮
	private Button shelveTagScanBtn;//实物扫描按钮
	private Button shelveBindBtn;//绑定按钮
	private Button shelveSubmitBtn;//提交按钮
	private Button shelveReturnBtn;//顶部的返回按钮
	private RadioGroup taskRG;//单选框
	private RadioButton finishRB;//查看完成的单选按钮
	private RadioButton unfinishRB;//查看未完成的单选按钮
	private EditText shelvePosET;//货架位
	private EditText etSpaceBetweenColumns;//隔栏位
	private TextView sanTagsSizeTV;//已扫描总数显示
	private TextView finishSieTV;//上架成功的总数
	private TextView shelveTitle;
	private ListView scanTagsLV;//标签列表
	private ShelveAdapter tagsLVAdapter =null;//ListView适配器
	private List<PubInOutBean> tagsLVScanTagsList;//扫描到数据列表
	private List<PubInOutBean> tagsLVFinishTagsList;//已完成数据列表
	//标签扫描相关
	private RfidClient rfid;
//	private ScanBase scan;
	private boolean inShPosScanState = false;//货架位按钮状态，是扫描中还是不在扫描
	private boolean shelveFlag = false;//确定扫描的是货架标签
	private boolean inShTagScanState = false;//实物按钮状态，是扫描中还是不在扫描
	private boolean tagFlag = false;//确定扫描的是实物标签
	private static String SHELVEFALG = "F";//货架位标签的标志
	private static int SCAN=0x02;
	private static int SHELVE = 0x023;
	//数据处理
	private Map<String,Integer> scan_map;//扫描到的数据存放map
	private List<BindPosTagsBean> bindPosTags;//绑定货架位和标签
	private shelveSubmitPaser retvalueParser;
	private String[] noFinishTags;
	private int allTags = 0;
	//等待界面相关
	private ProgressDialog dialog;
	private LoginResponse LoginRes=null;
	//线程池
	private ExecutorService exec=null;
	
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
	
	private RfidReader reader;
	/**
	 * exit
	 */
	private static int EXIT = 0x1021;
	
	//声音震动相关
	private SoundPool soundPool;
	private boolean notevibrate;
	private boolean notemusic;
	
	// applicationcontext
    private Context context;
    // var
    private SharedPreferences sp;
    // exit manager
    private ExitManager em;
    // animate manager
    private LoadingAnimationManager lam;

	private Barcode2D barcode2D;

	private SharedPreferences preferences;

	private String moduleType;
	private String[] businessTypeData;
	private Spinner spBusinessType;
	private String businessType;
	
	private Handler handler=new Handler(){
		public void handleMessage(Message msg) { 
			super.handleMessage(msg);
			if(msg.what==SCAN){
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
//				System.out.println("扫描到数据: " + data);
				
				if(shelveFlag){//扫描货架位标签
					String temp = data.substring(0,1);
					if(SHELVEFALG.equals(temp)){//读到的标签是以	SHELVEFALG 开头
						if(data.length() >= 7){
//							Sound.callAlarm(getApplicationContext());//声音提醒
							//
							if(notevibrate)
								Sound.vibrate_ms(getApplicationContext(), 10);						
							if(notemusic)
//								soundPool.play(1,1, 1, 0, 0, 1);
								soundPool.play(1,(float)0.05, (float)0.05, 0, 0, 1);
							//1、截取标签前6位得到实物标签
				       		String posId = data.substring(1, 7);//货架位标签截取六位
				       		//2、把货架位标签显示在sheclvePosTV上面
				       		shelvePosET.setText(posId);
						}else{
//							Toast.makeText(ShelveActivity.this, "货架位标签出错!", 1000).show();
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
							if(notemusic)
								soundPool.play(1,(float)0.05, (float)0.05, 0, 0, 1);
							//1、截取标签后21位得到实物标签
				       		String tagId = data.substring(3, 24);//货架位标签截取后21位
				       		Object value=scan_map.get(tagId);//验证这个数据是否找到，value=null就是曾经没扫描到过
				       		if(value==null){//map里面不存在
//				       			Sound.callAlarm(getApplicationContext());//声音提醒
				       			//1、添加到扫描的数据map里面
				       			scan_map.put(tagId, 1);//扫描到的的数据存放在map中
				       			//2、更改已扫描的总数
				       			sanTagsSizeTV.setText((Integer.parseInt(sanTagsSizeTV.getText().toString()) + 1) + "");
				       			addToList(tagId);
				       		}else{//map里面存在
				       			//do nothing
				       		}
						}else{
//							Toast.makeText(InputAndShelveActivity.this, "实物标签出错!", 1000).show();
						}
					}
				}
			}else if(msg.what==SHELVE){
//				String shelveReStr=msg.obj.toString();//获得扫描数据
//				Tools.writeLog(getApplicationContext(),"【单独上架提交返回】"+shelveReStr+"\n\n");
//				if(msg.arg1 == -1){
//					System.out.println("SHELVE返回:" + shelveReStr);
//					Toast.makeText(ShelveActivity.this, shelveReStr, Toast.LENGTH_LONG).show();
//				}else{
//					try {
//						ShelveRespose shelveRes = retParser(shelveReStr);
//						String vetValue = shelveRes.getRetvalue();
//						if(vetValue.equals("000")){
//							sanTagsSizeTV.setText("0");
//							noFinishTags = shelveRes.getRfidcodes().split(",");
////							System.out.println("列表标签总数："+tagsLVScanTagsList.size());
////							System.out.println("未完成总数："+noFinishTags.length);
//							if(shelveRes.getRfidcodes().length() == 0){//全部成功
//								Toast.makeText(ShelveActivity.this, "操作成功!", Toast.LENGTH_LONG).show();
//								//更改数据库里的标签状态和界面的标签状态
//								updateList();
//								sortList();//排序显示List
//								ErrorWindow("上架成功总数: " + allTags);
//								finishSieTV.setText("" + tagsLVFinishTagsList.size());
//								bindPosTags.clear();
//								allTags = 0;
//							}else{
////								finishSieTV.setText("" + (tagsLVScanTagsList.size()-noFinishTags.length));
//								//更改数据库里的标签状态和界面的标签状态
//								updateListNoFinish();
//								sortList();//排序显示List
//								String doneTags = shelveRes.getRfidcodes().replaceAll(",", "\n");
//								ErrorWindow("上架成功总数: " + (allTags - noFinishTags.length) + "\n已存在货架位的总数:" + noFinishTags.length +"\n" + doneTags);
//								finishSieTV.setText("" + tagsLVFinishTagsList.size());
//								bindPosTags.clear();
//								allTags = 0;
//							}
//						}else if(vetValue.equals("106")){
//							ErrorWindow("货架位不存在,请重新操作!");
//						}else if(vetValue.equals("107")){
//							ErrorWindow("原仓位信息为空,不能使用此交易!");
//						}else if(vetValue.equals("108")){
//							ErrorWindow("以下标签已存在货架位:\n" + shelveRes.getRfidcodes());
//						}else{
//							RetConfirm(vetValue);
//						}
//					} catch (Exception e) {
//						// TODO Auto-generated catch block
//						e.printStackTrace();
//					}
//				}
//				dialog.dismiss();//结束等待页面

				String ret = msg.obj.toString();
				Log.e("上传返回：",ret);
				Tools.writeLog(getApplicationContext(),"【单独上架提交返回】"+ret+"\n\n");
				if(msg.arg1==-1){
					//上传发生异常
					Toast.makeText(getApplicationContext(), msg.obj.toString(), Toast.LENGTH_LONG).show();
				}else{
					JSONObject obj;
					try {
						obj = new JSONObject(ret);
						String retvalue = obj.getString("retvalue");
						String ms = obj.getString("msg");
						String tran_time = obj.getString("trantime");
						if(retvalue.equals("000")){
							sanTagsSizeTV.setText("0");
							//更改数据库里的标签状态和界面的标签状态
							updateList();
							sortList();//排序显示List
							ErrorWindow("上架成功总数: " + allTags);
							finishSieTV.setText("" + tagsLVFinishTagsList.size());
							bindPosTags.clear();
							allTags = 0;

						}else{
							//失败，系统发生错误
							Toast.makeText(getApplicationContext(), ms, Toast.LENGTH_LONG).show();
//							updateListNoFinish();
							sortList();//排序显示List
							finishSieTV.setText("" + tagsLVFinishTagsList.size());
							bindPosTags.clear();
							allTags = 0;
						}
					} catch (JSONException e) {
						// TODO Auto-generated catch block
						e.printStackTrace();
					}
				}
				dialog.dismiss();//结束等待页面
			}else if(msg.what == EXIT){
				ShelveActivity.this.finish();
			}
		}
	};
	protected void onCreate(Bundle savedInstanceState) {
		super.onCreate(savedInstanceState);
		getWindow().setFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON, WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON);
		setContentView(R.layout.activity_shelve);
		barcode2D = new Barcode2D(this);
		//禁止输入法自动弹出
        getWindow().setSoftInputMode(WindowManager.LayoutParams.SOFT_INPUT_STATE_ALWAYS_HIDDEN);
        
        //1、初始化        
        initView();
        initData();
      //3、监听单选框事件
      taskRG.setOnCheckedChangeListener(mradiogroup);
      unfinishRB.setChecked(true);
      
      //4、监听货架位框的焦点
      shelvePosET.setOnFocusChangeListener(new View.OnFocusChangeListener() {
		public void onFocusChange(View v, boolean hasFocus) {
			// TODO 自动生成的方法存根
			if(hasFocus){
//				shelvePosScanBtn.setBackgroundResource(R.drawable.btn_back_yellow_normal);
//				shelveTagScanBtn.setBackgroundResource(R.drawable.btn_style_one_normal);
//				shelveSubmitBtn.setBackgroundResource(R.drawable.btn_back_yellow_normal);
//				Toast.makeText(getApplicationContext(), "获得焦点", 1000).show();
			}else{
//				Toast.makeText(getApplicationContext(), "失去焦点", 1000).show();
			}
		}
	});
		new InitTask().execute();// open();
	}
	//按钮监听
	public void onClick(View v) {
		int id = v.getId();
		if(R.id.shelvePosScanBtn == id){//货架位扫描按钮
			//扫描货架位
			System.out.println("点击了	货架位扫描按钮");
			start();
			if(tagFlag){
				Toast.makeText(this, "请先停止扫描实物标签,再扫描货架位标签!", Toast.LENGTH_LONG).show();
			}else{
				if(!inShPosScanState){
//					Toast.makeText(this, "开始扫描货架标签!", 1000).show();
					try{
//						reader.startRead();
					}catch(Exception e){
						e.printStackTrace();
						return;
					}
//					shelvePosScanBtn.setText("停止");
//					scan.startScan();
//					reader.startRead();
//					shelveFlag = true;
				}else{
//					Toast.makeText(this, "停止扫描货架标签!", 1000).show();
					shelvePosScanBtn.setText("扫描货架位");
					//停止扫描
//					scan.stopScan();
					reader.stopRead();
					shelveFlag = false;
//					shelvePosScanBtn.setBackgroundResource(R.drawable.btn_back_yellow_normal);
//					shelveTagScanBtn.setBackgroundResource(R.drawable.btn_style_one_normal);
//					shelveSubmitBtn.setBackgroundResource(R.drawable.btn_back_yellow_normal);
				}
				inShPosScanState = !inShPosScanState;
			}
		
		}else if(R.id.shelveTagScanBtn == id){//实物扫描按钮
			//扫描实物
			System.out.println("点击了	实物扫描按钮");
			if(shelveFlag){
				Toast.makeText(this, "请先停止扫描货架位标签,再扫描实物标签!", Toast.LENGTH_LONG).show();
			}else{
				if(shelvePosET.getText().toString().equals("")){
					Toast.makeText(this, "请先扫描货架位标签!", Toast.LENGTH_LONG).show();
				}else{
					if (etSpaceBetweenColumns.getText().toString().equals("")){
						Toast.makeText(this, "请先输入隔栏位!", Toast.LENGTH_LONG).show();
					}else {
						if(!inShTagScanState){
							try{
								reader.startRead();
							}catch(Exception e){
								e.printStackTrace();
							}
							shelveTagScanBtn.setText("停止");
							//开始扫描
//						scan.startScan();
//						reader.startRead();
							tagFlag = true;
						}else{
							shelveTagScanBtn.setText("扫描实物");
							//停止扫描
//						scan.stopScan();
							reader.stopRead();
							tagFlag = false;
							updateListAfterScan();
//						shelveTagScanBtn.setBackgroundResource(R.drawable.btn_back_yellow_normal);
//						shelveBindBtn.setBackgroundResource(R.drawable.btn_style_one_normal);
						}
						inShTagScanState = !inShTagScanState;
					}
				}
			}
		}else if(R.id.shelveBindBtn == id){//绑定按钮
			if(tagFlag || shelveFlag){
				Toast.makeText(ShelveActivity.this, "请先停止扫描货架位标签或实物标签,再进行绑定!", Toast.LENGTH_LONG).show();
			}else{
				//绑定货架位和标签
				saveBindPosAndTags();
				//标签列表排序
				sortList();
//				shelveBindBtn.setBackgroundResource(R.drawable.btn_back_yellow_normal);
//				shelveSubmitBtn.setBackgroundResource(R.drawable.btn_style_one_normal);
//				shelvePosScanBtn.setBackgroundResource(R.drawable.btn_style_one_normal);
				shelvePosET.setFocusable(false);
				shelvePosET.setFocusableInTouchMode(true);
			}
		}else if(R.id.shelveSubmitBtn == id){//提交按钮
			if (businessType.equals("")){
				Toast.makeText(ShelveActivity.this, "请选项业务类型", Toast.LENGTH_LONG).show();
			}else {
				if (tagsLVScanTagsList.size() > 0){
					//提交按钮弹出框
					new AlertDialog.Builder(this)
							.setTitle("温馨提示")
							.setMessage("确定提交吗?")
							.setPositiveButton("确定", new DialogInterface.OnClickListener() {
								public void onClick(DialogInterface dialog, int whichButton) {
									try{
										setResult(RESULT_OK);//确定按钮事件
										if(tagFlag || shelveFlag){
											Toast.makeText(ShelveActivity.this, "请先停止扫描货架位标签或实物标签,再进行提交!", Toast.LENGTH_LONG).show();
										}else{
											//提交数据
											shelveTask();
//	        				shelveSubmitBtn.setBackgroundResource(R.drawable.btn_back_yellow_normal);
//	        				shelvePosScanBtn.setBackgroundResource(R.drawable.btn_style_one_normal);
										}
									}catch(Exception e){
										//do nothing
									}
								}
							})
							.setNegativeButton("取消", new DialogInterface.OnClickListener() {
								public void onClick(DialogInterface dialog, int whichButton) {
									//取消按钮事件
								}
							})
							.show();
				}else {
					Toast.makeText(ShelveActivity.this, "请先扫描实物", Toast.LENGTH_LONG).show();
				}

			}

		}else if(R.id.shelveReturnBtn == id){//返回按钮
//			ShelveActivity.this.finish();
			checkExit();
		}
	}
	//单选框按钮监听事件
	private RadioGroup.OnCheckedChangeListener mradiogroup = new RadioGroup.OnCheckedChangeListener() {  
		public void onCheckedChanged(RadioGroup group, int checkedId) {  
		// TODO Auto-generated method stub  
			if(checkedId==unfinishRB.getId()){ //未完成单选框,显示未完成的数据
				if(tagsLVScanTagsList == null){
					//选择已完成的单选按钮，其他按钮有效
					shelvePosScanBtn.setEnabled(true);
					shelveTagScanBtn.setEnabled(true);
					shelveBindBtn.setEnabled(true);
					shelveSubmitBtn.setEnabled(true);
					shelvePosET.setEnabled(true);
				}else{
					tagsLVAdapter=new ShelveAdapter(getApplicationContext(), tagsLVScanTagsList);
					scanTagsLV.setAdapter(tagsLVAdapter);
					tagsLVAdapter.notifyDataSetChanged();
					//选择已完成的单选按钮，其他按钮有效
					shelvePosScanBtn.setEnabled(true);
					shelveTagScanBtn.setEnabled(true);
					shelveBindBtn.setEnabled(true);
					shelveSubmitBtn.setEnabled(true);
					shelvePosET.setEnabled(true);					
				}

			}else if(checkedId==finishRB.getId()){//已完成单选框,显示已完成的数据
				if(shelveFlag || tagFlag){
					Toast.makeText(ShelveActivity.this, "请先停止扫描货架位或实物标签!", Toast.LENGTH_LONG).show();
					unfinishRB.setChecked(true);
				}else{
//					shelvePosScanBtn.setBackgroundResource(R.drawable.btn_bg_green_click);
//					shelveTagScanBtn.setBackgroundResource(R.drawable.btn_bg_green_click);
//					shelveBindBtn.setBackgroundResource(R.drawable.btn_bg_green_click);
//					shelveSubmitBtn.setBackgroundResource(R.drawable.btn_bg_green_click);
					if(tagsLVFinishTagsList == null){
						//选择已完成的单选按钮，其他按钮失效
						shelvePosScanBtn.setEnabled(false);
						shelveTagScanBtn.setEnabled(false);
						shelveBindBtn.setEnabled(false);
						shelveSubmitBtn.setEnabled(false);
						shelvePosET.setEnabled(false);
					}else{
						tagsLVAdapter=new ShelveAdapter(getApplicationContext(), tagsLVFinishTagsList);
						scanTagsLV.setAdapter(tagsLVAdapter);
						tagsLVAdapter.notifyDataSetChanged();
						
						//选择已完成的单选按钮，其他按钮失效
						shelvePosScanBtn.setEnabled(false);
						shelveTagScanBtn.setEnabled(false);
						shelveBindBtn.setEnabled(false);
						shelveSubmitBtn.setEnabled(false);
						shelvePosET.setEnabled(false);						
					}

				}
			}  
		}  
	}; 
	//界面初始化
	public void initView(){
		moduleType = getIntent().getStringExtra("moduleType");
		if (moduleType.equals("3")){
			businessTypeData = new String[]{"请选择业务类型","小微企业", "公积金","其他"};
		}else if (moduleType.equals("2")){
			businessTypeData = new String[]{"请选择业务类型","个贷", "小企业"};
		}else if (moduleType.equals("1")){
			businessTypeData = new String[]{"请选择业务类型","对公押品", "普惠押品"};
		}

		spBusinessType = (Spinner)findViewById(R.id.sp_businessType);
		ArrayAdapter<String> adapter = new ArrayAdapter<>(getBaseContext(),R.layout.spinner_item,businessTypeData);
		spBusinessType.setAdapter(adapter);
		spBusinessType.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener() {
			@Override
			public void onItemSelected(AdapterView<?> parent, View view, int position, long id) {


				if (moduleType.equals("3")){
					if (position == 0){
						businessType = "";
					}else if (position == 1){
						businessType = "551";
					}else if (position == 2){
						businessType = "958";
					}else if (position == 3){
						businessType = "959";
					}
				}else if (moduleType.equals("2")){
					if (position == 0){
						businessType = "";
					}else if (position == 1){
						businessType = "3";
					}else if (position == 2){
						businessType = "551";
					}
				}else if (moduleType.equals("1")){
					if (position == 0){
						businessType = "";
					}else if (position == 1){
						businessType = "1403";
					}else if (position == 2){
						businessType = "960";
					}
				}

			}

			@Override
			public void onNothingSelected(AdapterView<?> parent) {

			}
		});
		preferences = getSharedPreferences("mySetting", Context.MODE_PRIVATE);
		shelvePosScanBtn = (Button)findViewById(R.id.shelvePosScanBtn);//扫描货架位按钮
		shelvePosScanBtn.setOnClickListener(this);
		shelveTagScanBtn = (Button)findViewById(R.id.shelveTagScanBtn);//实物扫描按钮
		shelveTagScanBtn.setOnClickListener(this);
		shelveBindBtn = (Button)findViewById(R.id.shelveBindBtn);//绑定按钮
		shelveBindBtn.setOnClickListener(this);
		shelveSubmitBtn = (Button)findViewById(R.id.shelveSubmitBtn);//提交按钮
		shelveSubmitBtn.setOnClickListener(this);
		shelveReturnBtn = (Button)findViewById(R.id.shelveReturnBtn);//顶部的返回按钮
		shelveReturnBtn.setOnClickListener(this);
		//RadioGroup，RadioButton绑定
		taskRG = (RadioGroup)findViewById(R.id.shelve_rel1_rel1_ll1_rg);//单选框
		finishRB = (RadioButton)findViewById(R.id.shelve_rel1_rel1_ll1_rb2);//查看完成的单选按钮
		unfinishRB = (RadioButton)findViewById(R.id.shelve_rel1_rel1_ll1_rb1);//查看未完成的单选按钮
		
		shelvePosET = (EditText)findViewById(R.id.shelve_rel1_rel1_ll2_tv2);//货架位显示
		etSpaceBetweenColumns = (EditText)findViewById(R.id.et_space_between_columns);//隔栏位
		sanTagsSizeTV = (TextView)findViewById(R.id.shelve_rel1_rel1_ll3_tv2);//已扫描标签总数显示
		sanTagsSizeTV.setText("0");
		finishSieTV = (TextView)findViewById(R.id.shelve_rel1_rel1_ll4_tv2);//已提交成功标签总数显示
		finishSieTV.setTag("0");
		shelveTitle = (TextView)findViewById(R.id.shelveTitle);
		if (moduleType.equals("2")){
			shelveTitle.setText("仓位绑定（个贷）");
		}else if (moduleType.equals("3")){
			shelveTitle.setText("仓位绑定（押品台账）");
		}
		scanTagsLV = (ListView)findViewById(R.id.shelve_rl5_lv);//标签的ListView
		scan_map=new LinkedHashMap<String,Integer>();
		bindPosTags = new ArrayList<BindPosTagsBean>();//实例化
		//等待界面初始化
		dialog=new ProgressDialog(this);
		dialog.setMessage("处理中请稍后...");
		LoginRes=LoginResponseLab.get(getApplicationContext()).getLoginResponse();//登陆信息获取
		//线程池的初始化
		exec=Executors.newCachedThreadPool();//线程池
		retvalueParser = new shelveSubmitPaser(getApplicationContext());
		tagsLVScanTagsList = new ArrayList<PubInOutBean>();//未完成
		tagsLVFinishTagsList = new ArrayList<PubInOutBean>();//已完成
		//扫描初始化
//		initRfid();
		ANIMATION_loadingCon 		= (RelativeLayout)findViewById(R.id.loading_con);
		ANIMATION_loadingView 		= (View)findViewById(R.id.directsend_loading_view);
		ANIMATION_loadingAnimation 	= (AnimationDrawable)ANIMATION_loadingView.getBackground();
		ANIMATION_loadingInfo		= (TextView)findViewById(R.id.loading_info);
		
		//声音播放
		soundPool= new SoundPool(10,AudioManager.STREAM_SYSTEM,5);
		soundPool.load(this,R.raw.duka3,1);
		//
		SharedPreferences sp = getSharedPreferences("SP",Context.MODE_PRIVATE);
		notevibrate = sp.getBoolean("isNoteVibrate", false);
		notemusic = sp.getBoolean("isNoteMusic", false);
	}
	
	public void initData(){
		context = getApplicationContext();
        sp = getSharedPreferences("var", Context.MODE_PRIVATE);
        em = new ExitManager(context, reader, handler, EXIT);
        lam = new LoadingAnimationManager(ANIMATION_loadingCon, ANIMATION_loadingAnimation, ANIMATION_loadingView, ANIMATION_loadingInfo);
	}
	//扫描到的标签添加到列表里面和map里面
	public void addToList(String tagValue){
		int tagsSize = 0;
		tagsSize = tagsLVScanTagsList.size() + 1;
		PubInOutBean tagBean = new PubInOutBean(tagsSize,null,null,null,tagValue,null,null,null,null,null,"3");
		tagsLVScanTagsList.add(tagBean);
		//刷新显示
		tagsLVAdapter=new ShelveAdapter(getApplicationContext(), tagsLVScanTagsList);
		scanTagsLV.setAdapter(tagsLVAdapter);//绑定适配器
		tagsLVAdapter.notifyDataSetChanged();
	}
	
	//刷新列表
	public void updateListAfterScan(){
		tagsLVAdapter=new ShelveAdapter(getApplicationContext(), tagsLVScanTagsList);
		scanTagsLV.setAdapter(tagsLVAdapter);//绑定适配器
		tagsLVAdapter.notifyDataSetChanged();
	}
	
	//存储绑定的货架位和标签号
    public void saveBindPosAndTags(){
    	
    	System.out.println("List标签个数:" + tagsLVScanTagsList.size());
    	
    	BindPosTagsBean bindPosAndTags = new BindPosTagsBean();
    	String pos = null;
		String par = null;
    	String tags = "";
    	System.out.println("货架位的标签的长度" + shelvePosET.getText().toString().length());
    	if(shelvePosET.getText().toString().length()==6 || shelvePosET.getText().toString().length()==7){
			//隔栏位
//			if (etSpaceBetweenColumns.getText().toString().length() == 2){
				System.out.println("if货架位 ==" + shelvePosET.getText());
				System.out.println("if隔栏位 ==" + etSpaceBetweenColumns.getText());
				pos = shelvePosET.getText().toString();
				par = etSpaceBetweenColumns.getText().toString();
				for(int i = 0; i < tagsLVScanTagsList.size(); i++){

					System.out.println("List标签顺序数:    " + i);

					PubInOutBean pioBean = tagsLVScanTagsList.get(i);
					if(ShelveAdapter.isSelected.get(i) && pioBean.getTab_state().equals("3")){//选中了绑定状态
						System.out.println("标签是否选中绑定 ： " + ShelveAdapter.isSelected.get(i));
						tags = tags + pioBean.getTab_no() + "_";
						pioBean.setTab_state("4");//已绑定状态
						//提交标签的总数
						allTags++;
					}
				}
//			}else {
//				System.out.println("else隔栏位 ==" + etSpaceBetweenColumns.getText());
//				Toast.makeText(this, "隔栏位不正确,请输入两位数字的隔栏位!", Toast.LENGTH_LONG).show();
//				return;
//			}
    	}else{
    		System.out.println("else货架位 ==" + shelvePosET.getText());
    		Toast.makeText(this, "货架位标签不正确,请先扫描货架位标签!", Toast.LENGTH_LONG).show();
    		return;
    	}
    	if(!tags.equals("")){
//    		bindPosTags = new ArrayList<BindPosTagsBean>();//实例化
        	String tagStr = tags.substring(0, tags.length()-1);
        	System.out.println("绑定货架位、隔栏位和实物标签2 ： " + tagStr);
        	String[] tagsList = tagStr.split("_");
        	bindPosAndTags.setPos(pos);
			bindPosAndTags.setPartsition(par);
        	bindPosAndTags.setTag_nos(tagsList);
        	bindPosTags.add(bindPosAndTags);
        	//刷新
        	tagsLVAdapter=new ShelveAdapter(getApplicationContext(), tagsLVScanTagsList);
        	scanTagsLV.setAdapter(tagsLVAdapter);//绑定适配器
        	tagsLVAdapter.notifyDataSetChanged();
        	//清除货架位标签号
        	shelvePosET.setText("");
        	etSpaceBetweenColumns.setText("");
    	}else{
    		Toast.makeText(this, "没有可以绑定的数据,请选择要绑定的数据!", Toast.LENGTH_LONG).show();
    	}
    }
	//对标签排序刷新显示
	public void sortList(){
		//对tagsLVNoFinishList里面的标签进行排序
		Collections.sort(tagsLVScanTagsList, new Comparator<PubInOutBean>() {
			public int compare(PubInOutBean arg0, PubInOutBean arg1) {
				return arg0.getTab_state().compareTo(arg1.getTab_state());
			}
		});
		//刷新
		tagsLVAdapter=new ShelveAdapter(getApplicationContext(), tagsLVScanTagsList);
		scanTagsLV.setAdapter(tagsLVAdapter);//绑定适配器
		tagsLVAdapter.notifyDataSetChanged();
	}
    //上架提交
	public void shelveTask() throws Exception{
		dialog.show();
		dialog.setCanceledOnTouchOutside(false);
//		String requestInfo = shelveStrCreate();
//		if(!requestInfo.equals("")){
//			String url = LoginRes.getIp();
//			String method = "positionConfirm";
//			System.out.println("上架字符串" + requestInfo);
//			Tools.writeLog(getApplicationContext(),"【单独上架提交】"+requestInfo+"\n\n");
//			exec.execute(new RequestThread(handler,url,requestInfo,method,SHELVE));
//		}

		if (!(shelveStrCreate().equals("")))
		{
			System.out.println("上架字符串" + shelveStrCreate());
			Tools.writeLog(getApplicationContext(), "[公贷][仓位绑定请求]"
					+ shelveStrCreate() + "\n\n");
			String HTTPIP = preferences.getString("ipPort", "0").toString();
			requestTask(HTTPIP, shelveStrCreate(), "storeBinding", SHELVE);
		}
	}
//	//上架的位置和标签字符串的生成
//	public String shelveStrCreate() throws Exception{
//		ShelveParser shelveParser = new ShelveParser();  //创建ShelveParser实例
//		for(BindPosTagsBean testBean: bindPosTags){
//			System.out.println("货架位 = " + testBean.getPos() + "---" + "隔栏位 = " + testBean.getPartsition() + "---" + testBean.getTag_nos().toString());
//		}
//		return shelveParser.serialize(bindPosTags, "3",LoginRes);
//	}

	// 上架的位置和标签字符串的生成
	public String shelveStrCreate() throws Exception
	{
		ArrayList<AccountPosition> bindingPosiTags = new ArrayList<AccountPosition>();
		for (int i = 0; i < bindPosTags.size(); i++)
		{
			BindPosTagsBean bean = bindPosTags.get(i);
			String posi = bean.getPos();
			String partsi = bean.getPartsition();
			String[] pawns = bean.getTag_nos();
			ArrayList<String> pawn_list = new ArrayList<String>();
			for (int j = 0; j < pawns.length; j++)
			{
				pawn_list.add(pawns[j]);
			}
			AccountPosition accposi = new AccountPosition();
			accposi.setPosition(posi);
			accposi.setPartsition(partsi);
			accposi.setPawnids(pawn_list);
			bindingPosiTags.add(accposi);
		}

		AccountPositionConfirm apc = new AccountPositionConfirm();
		apc.setOptype("01");
		apc.setModuleType(moduleType);
		apc.setBusinessType(businessType);
		LoginResponse login = LoginResponseLab.get(getApplicationContext())
				.getLoginResponse();
		apc.setUserId(login.getUserId());
		apc.setToken(login.getToken());
		apc.setUsername(login.getUsername());
		apc.setOrgId(login.getOrgId());
		apc.setPositions(bindingPosiTags);
		return JSON.toJSONString(apc);
	}
	//解析返回的retvalue值
	public ShelveRespose retParser(String retStr) throws Exception{
		
		System.out.println("retParser = " + retStr);
		ShelveRespose returnStr = retvalueParser.parse(retStr);
//		Log.e("retParse", returnStr);
		return returnStr;
	}
	//添加到完成列表
	public void updateList(){
		for(PubInOutBean pioBean:tagsLVScanTagsList){
			if(pioBean.getTab_state().equals("4")){
				pioBean.setTab_state("1");
				tagsLVFinishTagsList.add(pioBean);
			}
		}
		tagsLVScanTagsList.clear();
		//刷新
		tagsLVAdapter=new ShelveAdapter(getApplicationContext(), tagsLVScanTagsList);
		scanTagsLV.setAdapter(tagsLVAdapter);//绑定适配器
		tagsLVAdapter.notifyDataSetChanged();
	}
	//添加到完成列表,成功一部分
	public void updateListNoFinish(){
		for(String tag:noFinishTags){
			for(PubInOutBean pioBean:tagsLVScanTagsList){
				if(tag.equals(pioBean.getTab_no())){
					pioBean.setTab_state("5");
				}
			}
		}
		for(PubInOutBean pioBean:tagsLVScanTagsList){
			if(pioBean.getTab_state().equals("4")){
				pioBean.setTab_state("1");
				tagsLVFinishTagsList.add(pioBean);
			}
		}
		tagsLVScanTagsList.clear();
		//刷新
		tagsLVAdapter=new ShelveAdapter(getApplicationContext(), tagsLVScanTagsList);
		scanTagsLV.setAdapter(tagsLVAdapter);//绑定适配器
		tagsLVAdapter.notifyDataSetChanged();
	}
	//retvalue返回参数分析
	private boolean RetConfirm(String retVaule){
		if(retVaule.equals("000")){
			Toast.makeText(getApplicationContext(), "操作成功", Toast.LENGTH_LONG).show();
			return true;
		}else if(retVaule.equals("100")){
			Toast.makeText(getApplicationContext(), "UM登陆验证失败!", Toast.LENGTH_LONG).show();
			return false;
		}else if(retVaule.equals("101")){
			Toast.makeText(getApplicationContext(), "物管系统用户不存在!", Toast.LENGTH_LONG).show();
			return false;
		}else if(retVaule.equals("102")){
			Toast.makeText(getApplicationContext(), "应用系统错误!", Toast.LENGTH_LONG).show();
			return false;
		}else if(retVaule.equals("103")){
			Toast.makeText(getApplicationContext(), "请求文件格式错误!", Toast.LENGTH_LONG).show();
			return false;
		}else if(retVaule.equals("104")){
			Toast.makeText(getApplicationContext(), "请求数据异常!", Toast.LENGTH_LONG).show();
			return false;
		}else if(retVaule.equals("105")){
			Toast.makeText(getApplicationContext(), "找不到记录!", Toast.LENGTH_LONG).show();
			return false;
		}else if(retVaule.equals("106")){
			Toast.makeText(getApplicationContext(), "货架位确认是货架位信息不存在!", Toast.LENGTH_LONG).show();
			return false;
		}else if(retVaule.equals("107")){
			Toast.makeText(getApplicationContext(), "货架位确认时,押品原货架位不能为空!", Toast.LENGTH_LONG).show();
			return false;
		}else if(retVaule.equals("108")){
			Toast.makeText(getApplicationContext(), "历史数据押品上架，押品原货架位必须为空!", Toast.LENGTH_LONG).show();
			return false;
		}else{
			Toast.makeText(getApplicationContext(), "未知错误", Toast.LENGTH_LONG).show();
			return false;
		}
	}
	
	//监听硬件返回按钮
	@Override
	public void onBackPressed() {
//		this.finish();
		checkExit();
	}

	public void requestTask(String ip, String data, String method, int what)
	{
		RequestThreadSix reqcheckplanThread = new RequestThreadSix("inXml",
				data, "http://com/znwg/server/mobile/MobileService/", method,
				ip, handler, what);
		reqcheckplanThread.start();
	}
	
	//错误窗口
	public void ErrorWindow(String info){
		Intent in = new Intent(ShelveActivity.this,Alert.class);
		in.putExtra("info",info);
		startActivity(in);
	}
    //扫描初始化
	private void initRfid() {
//		rfid = RfidClient.getInstance(this);
//		scan=new ScanBase(getApplicationContext(), rfid, handler);
	}
	
	 //扫描初始化
//	private void initReader() {
//		reader = new RfidReader(getApplicationContext(),handler,28,10);
//	}
	
	public void checkExit(){
		if(shelveFlag||tagFlag){
			Toast.makeText(getApplicationContext(),"正在扫描，不能退出",
					Toast.LENGTH_SHORT).show();
			return;
		}
	        
		if (em.pressTwiceBackToExit(sp, context)) {
			reader.closeDevice();
			reader.powerDown();
			finish();
		}
	}
	
//	public void checkExit() {
//		// TODO Auto-generated method stub
//		// TODO Auto-generated method stub
//		if(InventoryUtil.isLoadingShowing(ANIMATION_loadingCon,ANIMATION_loadingAnimation,
//				ANIMATION_loadingView)||shelveFlag||tagFlag){
////			Toast.makeText(getApplicationContext(), INFO_wait, Toast.LENGTH_SHORT).show();
//			if(shelveFlag||tagFlag){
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
//						handler.sendEmptyMessage(EXIT);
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
//					handler.sendEmptyMessage(EXIT);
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
//		if (rfid != null) {
//			rfid.startBindService();
//			rfid.openDevice();
//		}
		reader = new RfidReader(getApplicationContext(),handler,28,10);
		new Thread(){

			@Override
			public void run() {
				// TODO Auto-generated method stub
				super.run();
//				initReader();
				reader.openDevice();
				reader.powerOn();
			}			
		}.start();
	}
	//暂停
	@Override
	protected void onPause() {
		super.onPause();
//		if (rfid != null) {
//			rfid.closeDevice();
//			rfid.stopBindService();
//		}
	}
	//销毁
	@Override
	protected void onDestroy() {
		super.onDestroy();
		close();
//		if (rfid != null) {
//					rfid.closeDevice();
//					rfid.stopBindService();
//		}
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
				shelvePosET.setText(barcode.replace("F","").trim());
			} else {
				Toast.makeText(ShelveActivity.this, "货架位标签出错!", Toast.LENGTH_LONG).show();
			}
		} else {
			//do nothing
		}
		stop();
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
			mypDialog = new ProgressDialog(ShelveActivity.this);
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
}