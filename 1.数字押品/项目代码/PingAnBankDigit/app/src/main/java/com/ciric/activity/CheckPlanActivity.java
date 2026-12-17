package com.ciric.activity;

import java.io.ByteArrayInputStream;
import java.io.InputStream;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.Iterator;
import java.util.List;
import java.util.Map.Entry;

import rfid.lib.client.RfidClient;

import com.ciric.adapter.CheckPlanSelectAdapter;
import com.ciric.adapter.CheckPlanTagsAdapter;
import com.ciric.adapter.InputPlanAdapter;
import com.ciric.adapter.MySimpleAdapterForReader;
//import com.ciric.adapter.SelectPlanAdapter;
import com.ciric.adapter.CheckPlanSelectAdapter.ViewHolder;
import com.ciric.bean.CheckPlanBean;
import com.ciric.bean.CheckPlanTaskBean;
import com.ciric.bean.CheckPlanUpload;
import com.ciric.bean.CheckPlanUploadBean;
import com.ciric.bean.InfoDetailBean;
import com.ciric.bean.InputPlan;
import com.ciric.bean.LoginResponse;
import com.ciric.bean.LoginResponseLab;
import com.ciric.bean.PlanOverView;
import com.ciric.db.DBFactory;
import com.ciric.thread.CheckPlanGetReadNumberThread;
import com.ciric.thread.CheckPlanScanUpdateThread;
import com.ciric.thread.GetDetailInfo;
import com.ciric.thread.RequestThreads;
import com.ciric.util.CheckParser;
import com.ciric.util.InventoryUtil;
import com.ciric.util.RfidReader;
import com.ciric.util.StaticUtil;
import com.ciric.util.ThreadMessageHandler;
import com.ciric.util.Tools;
import com.ciric.util.resultParser;
import android.app.Activity;
import android.app.AlertDialog;
import android.app.ProgressDialog;
import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;
import android.content.IntentFilter;
import android.graphics.Color;
import android.graphics.drawable.AnimationDrawable;
import android.os.Bundle;
import android.os.Handler;
import android.os.Message;
import android.util.Log;
import android.view.Display;
import android.view.LayoutInflater;
import android.view.View;
import android.view.WindowManager;
import android.widget.AdapterView;
import android.widget.Button;
import android.widget.CheckBox;
import android.widget.CompoundButton;
import android.widget.EditText;
import android.widget.ImageButton;
import android.widget.LinearLayout;
import android.widget.ListView;
import android.widget.RelativeLayout;
import android.widget.TextView;
import android.widget.Toast;
import android.widget.AdapterView.OnItemClickListener;

public class CheckPlanActivity extends BaseActivity{
	private ProgressDialog dialog;
	private ListView listView;//标签显示列表
	private ListView taskListView;//任务计划显示列表
	//private Button BtnConnect;
	private Button BtnRead;//读标签
	private Button BtnStop;//停止读标签
	private Button BtnSubmit;//完成提交
	//private Button BtnDisconnect;
	//明细相关
	private View myview;//明细对话框布局
	private InfoDetailBean infodetail = new InfoDetailBean("","","","","","");
	private String click_tag_id;
	private String click_tag_posi;
	private TextView TvReaded;//已读
	private TextView TvTotal;//总数
	private Handler handler;//读写器操作handler
	private Handler InputPlanhandler;//主线程的handler
	private InputPlanAdapter inAdapter;//标签适配器
//	private SelectPlanAdapter selectAdapter;//选择适配器
	private ArrayList<InputPlan> choosePlan_list = new ArrayList<InputPlan>();//保存的是你选择的计划任务的入库信息
	private ArrayList<PlanOverView> planOverView_list = new ArrayList<PlanOverView>();
	//--------------
	private ArrayList<CheckPlanTaskBean> checkPlanTask_list = new ArrayList<CheckPlanTaskBean>();
	private CheckPlanSelectAdapter checkSelectAdapter;
	
	private CheckPlanTagsAdapter checkTagsAdapter;
	//----------------
	private ArrayList<String> taskList = new ArrayList<String>();
	private int checkNum;
	String[] tag = null;//存放标签
	//String [] planTag = {"300B","AD4C","0299","D27A","7695","CD8A","EDC8"};
	private ArrayList<String> tag_in_plan = new ArrayList<String>();//盘询到在计划内的标签集合
	private ArrayList<String> tag_out_plan =  new ArrayList<String>();
	private Button BtnSetting;
	private DBFactory dbfactory;
	private ArrayList<CheckPlanBean> matchSelectedTaskIdTagsList = new ArrayList<CheckPlanBean>();	
	private Button BtnReaderResult;
	private Button BtnReaderResultBack;
	private RelativeLayout readerResultCon;
	private ListView listReaderResult;
	private RelativeLayout loadingCon;
	private AnimationDrawable loadingAnimation;
	private View DirectInitLoading;	
	private LoginResponse LoginRes;
	//private InputParser parser;
	private String TYPE;
	//private resultParser resParser;
	//private CheckParser checkParser;	
	private RelativeLayout detail_con;
	private Button BtnCloseDetail;
	private TextView TvTagId;
	private TextView TvTagSysPosi;
	private String position_id=null;
	private Button BtnStartSearch;
	private String checkReqResult;	
	private int parserFinish=0x105;
	private LinearLayout tagsCon;
	private LinearLayout taskCon;
	private Button BtnCloseTagsList;	
	private TextView TvPlanNumber;	
	private TextView TvCurrentTaskName;	
	private TextView TvShowPosi;
	private EditText EtInputPosi;
	private Button BtnConfirmPosi;
	public static String positions = null;	
	private Button BtnSearchPosi;
	private boolean isSearchGoods=true;	
	private CheckBox CBonlyException;	
	private boolean onlyException=false;
	/*****************服务相关******************/
	/* 发送的服务*/
	private static final String action="android.intent.action.UpLoadService";
	private static final int STOP=0x001;//数据
	private static final int UPLOAD=0x002;//数据	
	/* 接收的服务*/
	public static final String UPLOADING="com.ciric.action.UPLOADING";//正在更新不接受
	public static final String UPLOAD_ERRO="com.ciric.action.UPLOAD_ERRO";//更新失败
	public static final String UPLOAD_FINISHED="com.ciric.action.UPLOAD_FINISHED";//更新完成
	public static final String UPLOAD_NO_DATA="com.ciric.action.UPLOAD_NO_DATA";
	private Intent startServiceIntent;
	private UpLoadReceiver myBroad;
	/******************************************/
	/*手持机相关*/
	private RfidClient rfid;
//	private ScanBase scan;
	private static int SCAN=0x02;
	private ArrayList<String> scanList500ms = new ArrayList<String>();
	//
	private LinearLayout BtnCon; 
	public AlertDialog alert;
	private LinearLayout btn_confirm_posi_mother;
	//定义
	CheckPlanScanUpdateThread checkPlanScan;
	CheckPlanGetReadNumberThread checkPlanUpdateReadNumber;
	//类型
	private String type;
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

	private boolean inShPosScanState = false;//货架位按钮状态，是扫描中还是不在扫描
	private boolean shelveFlag = false;//确定扫描的是货架标签
	private boolean inShTagScanState = false;//实物按钮状态，是扫描中还是不在扫描
	private boolean tagFlag = false;//确定扫描的是实物标签
	@Override
	protected void onCreate(Bundle savedInstanceState) {
		// TODO 自动生成的方法存根
		super.onCreate(savedInstanceState);
		getWindow().setFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON, WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON);
		setContentView(R.layout.activity_checkplan);
		type	=	getIntent().getStringExtra("type");//从上一个activity传回的数据
		if(type.equals(StaticUtil.ACCOUNTTYPE_GDYP)){
			type="个贷";
		}
		//等待界面初始化
		dialog=new ProgressDialog(this);
		dialog.setMessage("处理中请稍后...");
		handler = new Handler();	
		
		
		InputPlanhandler = new Handler(){
			@Override
			public void handleMessage(Message msg) {
				// TODO 自动生成的方法存根
				super.handleMessage(msg);
				if(msg.what==0x111){//请求盘点任务返回
					checkReqResult = msg.obj.toString();
					Tools.writeLog(getApplicationContext(), "【请求盘点任务返回】"+checkReqResult+"\n\n");
					Log.e("请求盘点任务返回：", checkReqResult);
					//______________
					//仅用于调试
					//checkReqResult = dev_debug_genCheckXml();
					//______________
					if(checkReqResult.length()>38){//大于38，说明返回的是xml格式的字符串,进行解析
						//parseXMLdb(result);
//						Log.e("返回的数据是XML", checkReqResult);
						handler.postDelayed(handlerParserCheckPlanXML,0);//启动一个线程来解析xml
						Log.e("数据长度",String.valueOf(checkReqResult.length()));
					}else{
						
						initTaskList_taskMain();//超时后初始化任务列表
						loadingAnimation.stop();//数据返回就停止动画
						DirectInitLoading.setVisibility(View.GONE);//数据返回停止动画后将动画容器隐藏
						loadingCon.setVisibility(View.GONE);//隐藏动画容器
					}
					
				}else if(msg.what==0x112){//盘点任务 上传返回
					String result = msg.obj.toString();
					Log.e("盘点任务 上传返回：", result);
					Tools.writeLog(getApplicationContext(), "【盘点任务上传返回】"+checkReqResult+"\n\n");
					if(result.length()>38){//大于38，说明返回的是xml格式的字符串,进行解析
						InputStream is = new   ByteArrayInputStream(result.getBytes());//记得改回root_xml
						resultParser resultparser = new resultParser();
						try {
							String result_code = resultparser.parse(result);
							if(result_code.equals("000")){
								//返回成功，更新本地数据库
							}else{
								ErrorWindow("盘点结果上传失败，错误代码："+result_code);
							}
						} catch (Exception e) {
							// TODO 自动生成的 catch 块
							e.printStackTrace();
						}
					}else{//小于38，返回失败，提示信息
						Log.e("返回失败", "返回失败");
					}
					loadingAnimation.stop();//数据返回就停止动画
					DirectInitLoading.setVisibility(View.GONE);//数据返回停止动画后将动画容器隐藏
					loadingCon.setVisibility(View.GONE);//隐藏动画容器
				}
				if(msg.what==0x113){//请求详情
					Log.e("返回数据","数据");
					infodetail =(InfoDetailBean)msg.obj;
					Log.e("返回码",infodetail.getRetvalue());
					//获取自定义布局文件
					LayoutInflater inflater = getLayoutInflater(); 
					myview = inflater.inflate(R.layout.view_infodetail_layout, null); 
					//显示详情对话框
					if(infodetail.getRetvalue().equals("105")){
						ErrorWindow("错误代码：105，该标签不存在");
					}else if(infodetail.getRetvalue().equals("000")){//返回000，有数据
						showDetailDialog(myview,infodetail,click_tag_id);
					}else{
						ErrorWindow("未知错误");
					}
					dialog.dismiss();
					
					//监听详情对话框按钮事件
					Button BtnStartSearchTags = (Button)myview.findViewById(R.id.btn_detail_view_start_search);
					
					BtnStartSearchTags.setOnClickListener(new View.OnClickListener() {
						public void onClick(View v) {
							// TODO 自动生成的方法存根
							Toast.makeText(getApplicationContext(), "start", Toast.LENGTH_LONG).show();
							String tag_id = click_tag_id;//TvTagId.getText().toString();
							String sys_posi = infodetail.getPosition();//TvTagSysPosi.getText().toString();
							Intent in = new Intent(CheckPlanActivity.this,SearchTagActivity.class); 
							in.putExtra("tag_id", tag_id);
							in.putExtra("sysposi", sys_posi);
							startActivityForResult(in, 100);  
						}
					});
					
					ImageButton BtnCloseDetail  = (ImageButton)myview.findViewById(R.id.btn_close_detail);
					BtnCloseDetail.setOnClickListener(new View.OnClickListener() {
						public void onClick(View v) {
							// TODO 自动生成的方法存根
//							alert.cancel();
							alert.dismiss();
						}
					});
				}
				else if(msg.what==parserFinish){//获取通知：解析结束
					String result = msg.obj.toString();
					Log.e("主线程获取：", result);
					//初始化任务列表 
//					initTaskList();
					initTaskList_taskMain();
					//停止动画
					stopAnimateLoadingData();
				}else if(msg.what==SCAN){//扫描返回
					String ret = (String) msg.obj;
					Log.e("ret",ret);
					String data="";
					String[] datas = ret.split("--BB--");
					if (datas != null && datas.length == 3) {					
							data = datas[1];
					}else{
							data = ret;
					}
					
					String temp=data;//获得扫描数据
					//System.out.println("扫描到数据: " + temp);
					String mydata;
					if(temp.length()>0){
						String shelveHead = temp.substring(0,1);
						if(shelveHead.equals(LoginRes.getShelveFlag())){//读到的是货架位标签
							position_id = temp.substring(1, 7);
							mydata = temp;
						}else{//读到的不是货架位标签
							if(temp.length()==24){
								mydata = temp.substring(3,24);
							}else{
								mydata = temp;
							}
						}
						scanList500ms.add(mydata);
					}else{
						
					}
				}else if(msg.what==ThreadMessageHandler.SEND_TO_UI_THREAD_HANDLER_SCAN_DATA_FINISH){//扫描处理线程提醒可以更新UI
					//Log.e("扫描数据处理线程提示:", "条目有更新");
					//Log.e("扫描数据处理线程提示:", msg.obj.toString());
					Message message = new Message();
					message.what = ThreadMessageHandler.SEND_TO_HANDLER_UPDATA_READNUMBER_THREAD;
					message.obj = getSelectedTaskIdList();
					checkPlanUpdateReadNumber.mHandler.sendMessage(message);
					/*********************************************************/
				}else if(msg.what==ThreadMessageHandler.SEND_TO_UI_THREAD_HANDLER_UPDATA_READNUMBER_FINISH){//更新已读
					TvReaded.setText(String.valueOf(msg.obj.toString()));
					if(TvTotal.getText().equals(TvReaded.getText())&&!(TvTotal.getText().equals("0"))){
					 	TvReaded.setTextColor(Color.BLUE);
					 	TvTotal.setTextColor(Color.BLUE);
					 }else{
					 	TvReaded.setTextColor(Color.rgb(255,85,0));
					 	TvTotal.setTextColor(Color.rgb(255,85,0));
					 }
					/*********************************************************/
				}else if(msg.what==ThreadMessageHandler.SEND_TO_UI_THREAD_HANDLER_SCAN_LISTVIEW_FINISH){//停止后数据更新list色数据	
					matchSelectedTaskIdTagsList.clear();
					matchSelectedTaskIdTagsList.addAll((ArrayList<CheckPlanBean>)msg.obj);
					checkTagsAdapter.notifyDataSetChanged();
					stopAnimateLoadingData();	
				}else if(msg.what == EXIT){
					CheckPlanActivity.this.finish();
				}
			}
			
		};
		initRfid();
		initView();
		initData();
	}
	private Runnable runable = new Runnable(){
		public void run() {
			// TODO Auto-generated method stub
			int leng = scanList500ms.size();
			tag  = new String[leng];
			for(int i=0;i<leng;i++){
				tag[i] = scanList500ms.get(i);
				//Log.e("tag", scanList500ms.get(i));
			}
			//Log.e("tag长度",String.valueOf(tag.length));
			getRfidTag();
			scanList500ms.clear();//清空数据
			handler.postDelayed(runable,1000);
		}
	};
	public void getRfidTag(){
		if(isSearchGoods){//开始盘点
			//handler.postDelayed(updateDBBaseRFID, 0);
			handlerRFID(tag);
		}else{//扫描货架
			if(position_id==null){
				
			}else{
				if(position_id.length()==6){//扫到货架位后才能进行更新
					Log.e("posi_id_2",position_id);
					positions = position_id;
//					TvShowPosi.setText("货架："+positions);
					EtInputPosi.setText(positions);
					
				}
			}
		}
	}
	/*****************服务相关******************/
	class UpLoadReceiver extends BroadcastReceiver{
		@Override
		public void onReceive(Context context, Intent intent) {
			String local_action=intent.getAction();
			if(local_action==UPLOADING){
				System.out.println("正在上传不接受上传信息");
			}else if(local_action==UPLOAD_FINISHED){
				//takesTime.setText(takesTime.getText()+"结束时间："+Long.toString(new Date().getTime()));
				System.out.println("已经完成");
				Toast.makeText(getApplicationContext(), "数据上传完成", Toast.LENGTH_LONG).show();
				changeSelectListData();
				//显示任务列表
				showTagsList();
				//隐藏按键
				BtnCon.setVisibility(View.GONE);
				
			}else if(local_action==UPLOAD_ERRO){
				System.out.println("上传失败");
			}else if(local_action==UPLOAD_NO_DATA){
				Log.e("service提示", local_action);
				ErrorWindow(local_action);
			}
		}
	}
	/*****************服务相关******************/
	public void registerBoradcastReceiver(){
		IntentFilter myIntentFilter = new IntentFilter();
		myIntentFilter.addAction(UPLOADING);
		myIntentFilter.addAction(UPLOAD_ERRO);
		myIntentFilter.addAction(UPLOAD_FINISHED);
		//注册广播      
		myBroad = new UpLoadReceiver();
		registerReceiver(myBroad, myIntentFilter);
	}
	
	public void unregisterBoradcastReceiver(){
		unregisterReceiver(myBroad);
	}

	
	//扫描初始化
	private void initRfid() {
//		rfid = RfidClient.getInstance(this);
//		scan=new ScanBase(getApplicationContext(), rfid, InputPlanhandler);
	}
	
	public void checkExit() {
		// TODO Auto-generated method stub
		// TODO Auto-generated method stub
		if(InventoryUtil.isLoadingShowing(ANIMATION_loadingCon,ANIMATION_loadingAnimation,
				ANIMATION_loadingView)||inShTagScanState||inShPosScanState){
//			Toast.makeText(getApplicationContext(), INFO_wait, Toast.LENGTH_SHORT).show();
			if(inShTagScanState||inShPosScanState){
				Toast.makeText(getApplicationContext(), INFO_scanning_cannot_back, Toast.LENGTH_SHORT).show();
			}else{
				Toast.makeText(getApplicationContext(), INFO_wait, Toast.LENGTH_SHORT).show();
			}
			return;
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
						InputPlanhandler.sendEmptyMessage(EXIT);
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
					InputPlanhandler.sendEmptyMessage(EXIT);
				}
				
			}.start();
			
		}
	}
	
	//恢复
	@Override
	protected void onResume() {
		super.onResume();
//		if (rfid != null) {
//			rfid.startBindService();
//			rfid.openDevice();
//		}

		new Thread(){
			@Override
			public void run() {
				// TODO Auto-generated method stub
				super.run();
				initReader();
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
//		if (rfid != null) {
//			rfid.closeDevice();
//			rfid.stopBindService();
//		}
		unregisterBoradcastReceiver();
		Intent stopUpLoadService = new Intent();
		stopUpLoadService.setAction(action);
		stopUpLoadService.putExtra("cmd", STOP);
		sendBroadcast(stopUpLoadService);  //给服务发

	}
	
	@Override
	protected void onStart() {
		// TODO 自动生成的方法存根
		super.onStart();
	}

	@Override
	protected void onStop() {
		// TODO 自动生成的方法存根
		super.onStop();
	}
private Runnable handlerParserCheckPlanXML = new Runnable(){
	public void run() {
		// TODO 自动生成的方法存根
		parseXMLdb(checkReqResult);
		Log.e("解析结束", "解析结束");
		Message mymsg = new Message();
		mymsg.what=parserFinish;
		mymsg.obj = "finish_parser";
		InputPlanhandler.sendMessage(mymsg);
		Log.e("发送消息","解析线程完毕" );
	}
};

private Runnable animateLoadingThread = new Runnable(){
	public void run() {
		// TODO 自动生成的方法存根
		loadingData();
	}	
};

/***********************************************************************************\
 * 新的处理界面
 * @param tags
\***********************************************************************************/
public void handlerRFID(String[] tags){	
	
	if(positions==null){
		Toast.makeText(getApplicationContext(), "请先设置货架位",Toast.LENGTH_LONG).show();
	}else{
		//Log.e(".......","........");
		//Log.e("posi",positions);
		//需要计算下面这个语句的耗时时间
		long startTime=System.currentTimeMillis();   //获取开始时间		
		String planid = getSelectedTaskIdList().get(0);
		long endtime=System.currentTimeMillis();   //获取开始时间
		Log.e("运行时间",String.valueOf(endtime-startTime));
		/******************************************/
		checkPlanScan.setPlan_id(planid);
		checkPlanScan.setPosition(positions);
		Message msg = new Message();
		msg.what= ThreadMessageHandler.SEND_TO_HANDLER_SCAN_DATA_THREAD;
		msg.obj = tag;
		checkPlanScan.mHandler.sendMessage(msg);
//		dbfactory.updateCheckPlanTagsState(planid,tags,positions, "1");
//		setReadNumber();
	}
}
/***********************************************************************************\
 * 检测扫描到的结果是否存在计划单中,将在计划单中的id存放在对应列表中
 * @param tags
\***********************************************************************************/
public void checkTagPlan(String [] tags){
	//扫到的标签的ArrayList数组
	ArrayList<String> rfid_tags_list = new ArrayList<String>();
	//将扫到的标签存放在ArrayList数组中，但是如果考虑到大数据量，我们可以直接遍历String数组
	for(int i=0;i<tags.length;i++){
	 	rfid_tags_list.add(tags[i]);
	}
	//清空计划内列表
	tag_in_plan.clear();
	//清空计划外列表
	tag_out_plan.clear();
	//循环对比,时间开销很大，【最好放在一个线程中】
	for(int i=0;i<rfid_tags_list.size();i++){
	 	for(int j=0;j<matchSelectedTaskIdTagsList.size();j++)
	 	{	
	 		if((matchSelectedTaskIdTagsList.get(j).getTag_id()).equals(rfid_tags_list.get(i))){
		 		if(!(tag_in_plan.contains(rfid_tags_list.get(i)))){
		 		tag_in_plan.add(rfid_tags_list.get(i));
		 		}
		 		}else{
		 		 	if(!(tag_out_plan.contains(rfid_tags_list.get(i)))){
		 		 		tag_out_plan.add(rfid_tags_list.get(i));
		 		}
		 	}
	 	}
	 }
	 //------------------------------------
	 //改变数据库中数据的状态
	 //------------------------------------
	 changeTagStates(tag_in_plan);
}
/************************************************************************\
 * 根据扫描到的结果更新入库计划单对应条目的状态
 * @param inPlan [该参数是扫描到的且在计划单中的元素的列表]
\************************************************************************/
public void changeTagStates(ArrayList<String>  inPlan){
	Log.e("step", "changeTagsStates begin");
	String planid = getSelectedTaskIdList().get(0);
	for(int i=0;i<inPlan.size();i++){
		dbfactory.updateCheckState(planid,inPlan.get(i),positions, "1");
		Log.e("step", inPlan.get(i));
	}
	matchSelectedTaskIdTagsList.clear();
	matchSelectedTaskIdTagsList.addAll(getSelectedTaskTags(getSelectedTaskIdList()));
	checkTagsAdapter.notifyDataSetChanged();
	TvReaded.setText(String.valueOf(dbfactory.getCheckPlanSelectedTagsReadedNumber(getSelectedTaskIdList(), "1")));
	if(TvTotal.getText().equals(TvReaded.getText())&&!(TvTotal.getText().equals("0"))){
	 	TvReaded.setTextColor(Color.BLUE);
	 	TvTotal.setTextColor(Color.BLUE);
	 }else{
	 	TvReaded.setTextColor(Color.rgb(255,85,0));
	 	TvTotal.setTextColor(Color.rgb(255,85,0));
	 }
}
/************************************************************************\
 * 初始化View
\************************************************************************/
public void initView(){
	LoginRes=LoginResponseLab.get(getApplicationContext()).getLoginResponse();//登陆信息获取
	BtnRead = (Button)findViewById(R.id.btn_read);
	BtnStop = (Button)findViewById(R.id.btn_stop);
	BtnSubmit  = (Button)findViewById(R.id.btn_submit);
	listView = (ListView)findViewById(R.id.check_list);
	taskListView = (ListView)findViewById(R.id.task_list);
	TvTotal = (TextView)findViewById(R.id.tv_total);
	TvReaded = (TextView)findViewById(R.id.tv_readed);	
	BtnSetting = (Button)findViewById(R.id.btn_setting);
	BtnReaderResult =(Button)findViewById(R.id.btn_viewReaderResult);
	readerResultCon =  (RelativeLayout)findViewById(R.id.readerResultLayout);
	listReaderResult = (ListView)findViewById(R.id.list_readerResult);
	BtnReaderResultBack = (Button)findViewById(R.id.btn_readerResultBack);	
	loadingCon = (RelativeLayout)findViewById(R.id.loading_con);
	//---------------------------------------------------------------明细
	detail_con = (RelativeLayout)findViewById(R.id.tag_info_detail_con);
	BtnCloseDetail = (Button)findViewById(R.id.close_detail);
	TvTagId = (TextView)findViewById(R.id.tag_id);
	TvTagSysPosi = (TextView)findViewById(R.id.sysposi);
	//----------------------------------------------------------------	
	BtnStartSearch = (Button)findViewById(R.id.btn_start_search);	
	tagsCon = (LinearLayout)findViewById(R.id.li_view_con);
	taskCon = (LinearLayout)findViewById(R.id.task_list_con);
	BtnCloseTagsList = (Button)findViewById(R.id.btn_closeTagsList);	
	TvPlanNumber =(TextView)findViewById(R.id.tv_plan_number);	
	TvCurrentTaskName = (TextView)findViewById(R.id.tv_taskName);	
	EtInputPosi = (EditText)findViewById(R.id.et_input_posi_dsb);
	BtnConfirmPosi = (Button)findViewById(R.id.btn_confirm_posi);	
	BtnSearchPosi = (Button)findViewById(R.id.btn_read_posi);	
	CBonlyException = (CheckBox)findViewById(R.id.cb_only_exp);	
	BtnCon = (LinearLayout)findViewById(R.id.btn_con);	
	btn_confirm_posi_mother = (LinearLayout)findViewById(R.id.btn_confirm_posi_mother);
	BtnCon.setVisibility(View.GONE);
	
	ANIMATION_loadingCon 		= (RelativeLayout)findViewById(R.id.loading_con);
	ANIMATION_loadingView 		= (View)findViewById(R.id.directsend_loading_view);
	ANIMATION_loadingAnimation 	= (AnimationDrawable)ANIMATION_loadingView.getBackground();
	ANIMATION_loadingInfo		= (TextView)findViewById(R.id.loading_info);
	/*****************服务相关******************/
	startServiceIntent = new Intent();
	startServiceIntent.setAction(action);
	registerBoradcastReceiver();//
	//
	//
	//任务列表项点击监听，改变任务相中状态，其中checkBox选中状态主要存放在一个hashmap中，键:item的index/值：true|false
	//
	//
	taskListView.setOnItemClickListener(new OnItemClickListener(){
		public void onItemClick(AdapterView<?> arg0, View arg1, int arg2,
				long arg3) {
			loadingData();
			 // 取得ViewHolder对象，这样就省去了通过层层的findViewById去实例化我们需要的cb实例的步骤  
			 ViewHolder holder = (ViewHolder) arg1.getTag();  
	         // 改变CheckBox的状态  
	         holder.cb.toggle();  
	         // 将CheckBox的选中状况记录下来  
	         // 调整选定条目  
	         if (holder.cb.isChecked() == true) {  
	        	CheckPlanSelectAdapter.getIsSelected().clear();
	            CheckPlanSelectAdapter.getIsSelected().put(arg2, holder.cb.isChecked());  
				for(int i=0;i<checkPlanTask_list.size();i++){
					CheckPlanTaskBean pov = checkPlanTask_list.get(i);
					pov.setMycheck(false);
				}
				Log.e("arg2", String.valueOf(arg2));
				CheckPlanTaskBean selectItem = checkPlanTask_list.get(arg2);
				selectItem.setMycheck(true);
				
				Log.e("planid", selectItem.getTask_id());
				Log.e("plan_check", String.valueOf(selectItem.isMycheck()));
	             
	             
	            ArrayList<String> planid_lsit = getSelectedTaskIdList();
		        Log.e("选中计划长度", String.valueOf(planid_lsit.size()));
		        Log.e("选中的任务ID", planid_lsit.get(0));
	         } else {  
	            CheckPlanSelectAdapter.getIsSelected().remove(arg2);
	            CheckPlanTaskBean selectItem = checkPlanTask_list.get(arg2);
				selectItem.setMycheck(false);
	         }  
	         
	         dataChanged();
//	         showTagsList();
	         conditionSelectLoadData();
	         stopAnimateLoadingData();
//	         BtnCon.setVisibility(View.VISIBLE);
		}   
		
	});
	
	BtnRead.setOnClickListener(new View.OnClickListener() {
		public void onClick(View v) {
			// TODO 自动生成的方法存根
			if(positions==null){
				Toast.makeText(getApplicationContext(), "请先设置货架位",Toast.LENGTH_LONG).show();
			}else{
				if(BtnRead.getText().toString().equals("开始盘点")){
					if(BtnSearchPosi.getText().equals("扫描货架")){
						try{
							reader.startRead();
						}catch(Exception e){
							e.printStackTrace();
							return;
						}
						//开始扫描
//						scan.startScan();
						handler.postDelayed(runable,0);//启动线程
						BtnRead.setText("停止");
						
					}else{
						Toast.makeText(getApplicationContext(), "请先停止扫描货架位", Toast.LENGTH_LONG).show();
					}
				}else if(BtnRead.getText().toString().equals("停止")){
					BtnRead.setText("开始盘点");
					BtnRead.setBackgroundResource(R.drawable.btn_style_green);
					reader.stopRead();
//					scan.stopScan();
					/******************************更新数据**********************/
//					matchSelectedTaskIdTagsList.clear();
//					matchSelectedTaskIdTagsList.addAll(getSelectedTaskTags(getSelectedTaskIdList()));
//					checkTagsAdapter.notifyDataSetChanged();
					loadingData();
					Message stopmsg = new Message();
					stopmsg.what = ThreadMessageHandler.SEND_TO_HANDLER_UPDATA_LISTVIEW_THREAD;
					stopmsg.obj = getSelectedTaskIdList();
					checkPlanScan.mHandler.sendMessage(stopmsg);
					/*********************************************************/
					/******************************自动提示**********************/
					BtnRead.setBackgroundResource(R.drawable.btn_back_yellow_normal);
					BtnSearchPosi.setBackgroundResource(R.drawable.btn_style_one_normal);
					BtnSubmit.setBackgroundResource(R.drawable.btn_style_one_normal);
					/*********************************************************/
					handler.removeCallbacks(runable); 
				}
				inShTagScanState = !inShTagScanState;
				
			}
		}
	});
	
	BtnSearchPosi.setOnClickListener(new View.OnClickListener() {
		public void onClick(View v) {
			// TODO 自动生成的方法存根			
			if(BtnSearchPosi.getText().toString().equals("扫描货架")){
				if(BtnRead.getText().equals("开始盘点")){
//					scan.startScan();
					try{
						reader.startRead();
					}catch(Exception e){
						e.printStackTrace();
						return;
					}
					handler.postDelayed(runable, 0);
					isSearchGoods=false;
					BtnSearchPosi.setText("停止");
					/*******************自动提示提示相关*****************/
					btn_confirm_posi_mother.requestFocus();
					EtInputPosi.setText("");
					BtnConfirmPosi.setBackgroundResource(R.drawable.btn_back_yellow_normal);
					//BtnSearchPosi.setBackgroundResource(R.drawable.btn_style_one_normal);
				}else{
					Toast.makeText(getApplicationContext(), "请先停止扫描押品", Toast.LENGTH_LONG).show();
				}
				inShPosScanState = !inShPosScanState;
				
			}else if(BtnSearchPosi.getText().toString().equals("停止")){
				isSearchGoods = true;
				reader.stopRead();
//				scan.stopScan();				
				BtnSearchPosi.setText("扫描货架");

				BtnSearchPosi.setBackgroundResource(R.drawable.btn_back_yellow_normal);
				BtnRead.setBackgroundResource(R.drawable.btn_style_one_normal);
				
				handler.removeCallbacks(runable); 
			}
		}
	});
	
	BtnStop.setOnClickListener(new View.OnClickListener() {
		public void onClick(View v) {
			// TODO 自动生成的方法存根
			//stopReader();
		}
	});	
	
	BtnConfirmPosi.setOnClickListener(new View.OnClickListener() {
		public void onClick(View v) {
			// TODO 自动生成的方法存根
			String posi = EtInputPosi.getText().toString();
			if(posi.length()==0){
				Toast.makeText(getApplicationContext(), "请输入货架号", Toast.LENGTH_LONG).show();
				ErrorWindow("请输入货架号");
			}else if(posi.length()!=6){
				Toast.makeText(getApplicationContext(), "货架号必须是6位的", Toast.LENGTH_LONG).show();
				ErrorWindow("货架号必须是6位的");
			}else if(posi.length()==6){
//				TvShowPosi.setText("货架："+posi);
				EtInputPosi.setText(posi);
//				EtInputPosi.setText("");
				positions=posi;
				position_id = posi;
				
				/*******************自动提示提示相关*****************/
				btn_confirm_posi_mother.requestFocus();
				//EtInputPosi.setText("");
				
				BtnConfirmPosi.setBackgroundResource(R.drawable.btn_back_yellow_normal);
				BtnRead.setBackgroundResource(R.drawable.btn_style_one_normal);
				BtnSearchPosi.setBackgroundResource(R.drawable.btn_back_yellow_normal);
			}
		}
	});
	
	EtInputPosi.setOnFocusChangeListener(new View.OnFocusChangeListener() {	
		public void onFocusChange(View arg0, boolean arg1) {
			// TODO Auto-generated method stub
			if(arg1){
				BtnConfirmPosi.setBackgroundResource(R.drawable.btn_style_one_normal);
				BtnSearchPosi.setBackgroundResource(R.drawable.btn_back_yellow_normal);
				BtnRead.setBackgroundResource(R.drawable.btn_back_yellow_normal);
			}else{
				
			}
		}
	});
	
	BtnSubmit.setOnClickListener(new View.OnClickListener() {		
		public void onClick(View v) {
			// TODO 自动生成的方法存根
			//组装XML
			//启动网络线程传输
			//在此打开网络线程,将数据传输给服务器
			if(stopReadingFlag()){
				resetButtonColor();
				//获取选中任务id编号
			 	ArrayList<String> taskId_list = getSelectedTaskIdList();
			 	if(taskId_list.size()>0){
			 		String task_id = taskId_list.get(0);
			 		String planname = dbfactory.getCheckPlanname(task_id);
			 		Toast.makeText(getApplicationContext(), "任务【"+planname+"】即将被提交", Toast.LENGTH_LONG).show();
					//启动服务将相关任务上传
					/*****************服务相关******************/
					//loadingData();//不应该使用这个数据加载等待框
					//dbfactory.save("update plan_info set plan_state='1' where planid='"+task_id+"' and plan_state<>'2'");
			 		int updateNumber = dbfactory.updatePlanInfoState(task_id);//更新状态
				 	if(updateNumber==0){
				 		Toast.makeText(getApplicationContext(), "没有需要提交盘点的数据", Toast.LENGTH_LONG).show();
				 	}
					startServiceIntent.putExtra("cmd", UPLOAD);
					startService(startServiceIntent);
			 	}else{
			 		Toast.makeText(getApplicationContext(), "无任务",Toast.LENGTH_LONG).show();
			 	}
			}
		}
	});
	BtnSetting.setOnClickListener(new View.OnClickListener() {
		public void onClick(View v) {
			// TODO 自动生成的方法存根
			//ErrorWindow("hello");
			//getInputtableCount();
		}
	});
	BtnReaderResult.setOnClickListener(new View.OnClickListener() {			
		public void onClick(View v) {
			// TODO 自动生成的方法存根
			if(tag==null){
				ErrorWindow("NULL");
			}else{
				readerResultCon.setVisibility(View.VISIBLE);
				//listReaderResult.setAdapter(new ArrayAdapter<String>(CheckPlanActiviy.this, android.R.layout.simple_expandable_list_item_1,tag));
				MySimpleAdapterForReader manAdapter = new MySimpleAdapterForReader(getApplicationContext(),tag);
				listReaderResult.setAdapter(manAdapter);
			}
			
		}
	});
	
	BtnReaderResultBack.setOnClickListener(new View.OnClickListener() {
		public void onClick(View v) {
			// TODO 自动生成的方法存根
			readerResultCon.setVisibility(View.GONE);
		}
	});
	
	listView.setOnItemClickListener(new OnItemClickListener(){
		public void onItemClick(AdapterView<?> arg0, View arg1, int arg2,
				long arg3) {
			dialog.show();
			dialog.setCanceledOnTouchOutside(false);
			
			CheckPlanBean checkBean = (CheckPlanBean)listView.getItemAtPosition(arg2);
			
			String tag_id = checkBean.getTag_id();
			String sysPosi = checkBean.getSys_position_id();
			click_tag_id = tag_id;
			click_tag_posi = sysPosi;
			
			GetDetailInfo getDetail = new GetDetailInfo(CheckPlanActivity.this,InputPlanhandler,click_tag_id,LoginRes.getIp());
			getDetail.getDetailInfo();
		}
	});
	
	BtnCloseDetail.setOnClickListener(new View.OnClickListener() {
		public void onClick(View v) {
			// TODO 自动生成的方法存根
			detail_con.setVisibility(View.GONE);
		}
	});
	
	BtnStartSearch.setOnClickListener(new View.OnClickListener() {
		public void onClick(View v) {
			// TODO 自动生成的方法存根
			String tag_id = TvTagId.getText().toString();
			String sys_posi = TvTagSysPosi.getText().toString();
			Intent in = new Intent(CheckPlanActivity.this,SearchTagActivity.class); 
			in.putExtra("tag_id", tag_id);
			in.putExtra("sysposi", sys_posi);
			startActivityForResult(in, 100);  
		}
	});
	
	BtnCloseTagsList.setOnClickListener(new View.OnClickListener() {
		
		public void onClick(View v) {
			// TODO 自动生成的方法存根
			if(stopReadingFlag()){
				showTagsList();
				BtnCon.setVisibility(View.GONE);
				resetButtonColor();
			}
		}
	});
	CBonlyException.setOnCheckedChangeListener(new CompoundButton.OnCheckedChangeListener(){

		public void onCheckedChanged(CompoundButton buttonView,
				boolean isChecked) {
			// TODO 自动生成的方法存根
			if(stopReadingFlag()){
				getSelectedTaskIdList();
				String task_id = getSelectedTaskIdList().get(0);
				if(isChecked){ 
					String sql ="planid='"+task_id+"' and state='0'";
					matchSelectedTaskIdTagsList.clear();
					matchSelectedTaskIdTagsList.addAll(dbfactory.getMatchTaskNoTagsForCheckPlan(sql));
					checkTagsAdapter.notifyDataSetChanged();
					onlyException=true;
					
				}else{
					matchSelectedTaskIdTagsList.clear();
					matchSelectedTaskIdTagsList.addAll(getSelectedTaskTags(getSelectedTaskIdList()));
					checkTagsAdapter.notifyDataSetChanged();
					onlyException = false;
				}	
			}else{
				Toast.makeText(getApplicationContext(), "请停止扫描", Toast.LENGTH_LONG).show();
			}
		}
		
	});
};
public void requestCheckPlan(String req_xml) {
	RequestThreads reqcheckplanThread = new RequestThreads(
			"inXml",
			req_xml,
			"http://com/znwg/server/mobile/MobileService/",
			"checkPlanDownLoad",
			LoginRes.getIp(),
			InputPlanhandler,
			0x111);
	reqcheckplanThread.start();
}

public void uploadCheckResult(String result_xml) {
	RequestThreads uploadresultThread = new RequestThreads(
			"inXml",
			result_xml,
			"http://com/znwg/server/mobile/MobileService/",
			"checkPlanUpLoad",
			LoginRes.getIp(),
			InputPlanhandler,
			0x112);
	uploadresultThread.start();
}

public void requestInfoDetail(String req_xml) {
	RequestThreads reqInfoDetailThread = new RequestThreads(
			"inXml",
			req_xml,
			"http://com/znwg/server/mobile/MobileService/",
			"findPwanInfoByCode",
			LoginRes.getIp(),
			InputPlanhandler,
			0x113);
	reqInfoDetailThread.start();
}
/************************************************************************************\
 * 初始化数据
 * 在初始化view后初始化数据
\************************************************************************************/	
public void initData(){
		Log.e("加载动画", "初始化开始");
		handler.postDelayed(animateLoadingThread, 0);
		//创建数据库
		createDB();
		CheckParser checkParser = new CheckParser(getApplicationContext());
		String checkPlanReqXml;
		try {
			checkPlanReqXml = checkParser.serialize_req_check_plan();
			Tools.writeLog(getApplicationContext(), "【请求盘点任务xml】"+checkPlanReqXml+"\n\n");
			Log.e("checkReqXml", checkPlanReqXml);
			requestCheckPlan(checkPlanReqXml);
		} catch (Exception e) {
			// TODO 自动生成的 catch 块
			e.printStackTrace();
			stopAnimateLoadingData();
			ErrorWindow("盘点请求xml构造发生异常，详细请查看日志");
			Tools.writeLog(getApplicationContext(), "【异常-盘点请求xml构造异常】"+e.toString()+"\n\n");
		}
		//初始化数据列表
		checkTagsAdapter = new CheckPlanTagsAdapter(getApplication(),matchSelectedTaskIdTagsList);
		listView.setAdapter(checkTagsAdapter);
		//启动线程
		handlerScanThread();
		handlerUpdateUIReadNumberThread();
	}
/************************************************************************************\
 * 初始化数据
 * 在初始化view后初始化数据
\************************************************************************************/	
public void getPlanFromServer(){
}	
/************************************************************************************\
 * 动画加载方法
 * 
\************************************************************************************/	
public void loadingData(){
	DirectInitLoading = (View)findViewById(R.id.directsend_loading_view);
	if(loadingCon.getVisibility()==View.GONE){
		loadingCon.setVisibility(View.VISIBLE);
		if(DirectInitLoading.getVisibility() == View.GONE){
			DirectInitLoading.setVisibility(View.VISIBLE);
			loadingAnimation = (AnimationDrawable)DirectInitLoading.getBackground();
			loadingAnimation.start();
		}
		else{
			if(loadingAnimation!=null){  
			    loadingAnimation.stop();
			    DirectInitLoading.setVisibility(View.GONE);
			}
		}
	}
	else{
		loadingCon.setVisibility(View.GONE);
	}
}
/************************************************************************************\
 * 计划选择列表 刷新
 *
\************************************************************************************/	
private void dataChanged() {  
    // 通知listView刷新  
	checkSelectAdapter.notifyDataSetChanged();   
}  
/************************************************************************************\
 * 获取选中任务的ID
 * 返回：任务ID列表ArrayList<String>
\************************************************************************************/
public ArrayList<String> getSelectedTaskIdList(){
		//获取选中状态表
		HashMap<Integer,Boolean> selectMap = CheckPlanSelectAdapter.getIsSelected();
		//listView item的index集合
		ArrayList<String> selectedIndexSet = new ArrayList<String>();
		//选中任务ID的集合
		ArrayList<String> selectedTaskSet = new ArrayList<String>();
		//迭代获取item的index
		Iterator it = selectMap.entrySet().iterator();
		while(it.hasNext()){
			Entry<String,Object> entry = (Entry)it.next();
			Object oj = entry.getKey();
			selectedIndexSet.add(oj.toString());//获取的是键，键是item的index
		}
		//获取任务ID集合,根据任务ID集合检索数据库 
		for(int i=0;i<selectedIndexSet.size();i++){
			String index = selectedIndexSet.get(i);
			int position = Integer.parseInt(index);
			CheckPlanTaskBean task= (CheckPlanTaskBean)checkSelectAdapter.getItem(position);
			selectedTaskSet.add(task.getTask_id());
		}
		return selectedTaskSet;
	}
/************************************************************************************\
 * 根据选择的任务更新数据显示区域的数据
 * 返回：任务ID列表ArrayList<String>
\************************************************************************************/
public void conditionSelectLoadData(){
		//获取选择的任务ID列表
		ArrayList<String> taskID_list = getSelectedTaskIdList();
		Log.e("sdfsadf","gfdsfaefa");
		if(taskID_list.size()>0){
			BtnCon.setVisibility(View.VISIBLE);
			showTagsList();
			TvCurrentTaskName.setText(dbfactory.getCheckPlanname(taskID_list.get(0)));
		}else{
			Toast.makeText(getApplicationContext(), "请选择一个任务", Toast.LENGTH_LONG).show();
		}
		//更新标签细节ListView的数据
		matchSelectedTaskIdTagsList.clear();
		matchSelectedTaskIdTagsList.addAll( getSelectedTaskTags(taskID_list));
		checkTagsAdapter.notifyDataSetChanged();
		//更改标签总数
 		//TvTotalCnt.setText(String.valueOf(matchSelectedTaskIdTagsList.size()));
 		TvTotal.setText(String.valueOf(matchSelectedTaskIdTagsList.size()));
 		
 		setReadNumber();
	}
/***********************************************************************\
 * 停止读写器的方法
\***********************************************************************/
public void ErrorWindow(String info){
	Intent in = new Intent(CheckPlanActivity.this,Alert.class);
	in.putExtra("info",info);
	startActivity(in);
}
/*********************************************************************\
 * 加载数据库操作
 *
\*********************************************************************/
public void createDB(){
	dbfactory = new DBFactory(getApplicationContext());
}
/*********************************************************************\
 * 指定任务ID被选中后获取所有该任务的标签列表
\*********************************************************************/
public ArrayList<CheckPlanBean> getSelectedTaskTags(ArrayList<String> taskId_list){
		String sqlConditon="";
		Log.e("taskId", String.valueOf(taskId_list.size()));
		ArrayList<CheckPlanBean> tags_list = new ArrayList<CheckPlanBean>();
		if(taskId_list.size()==1)
		{
			Log.e("hello", "hello");
			sqlConditon="planid = '"+taskId_list.get(0)+"'";
		}
		else if(taskId_list.size()>1){
			for(int i=0;i<taskId_list.size();i++){
				if(i<(taskId_list.size()-1)){
					sqlConditon=sqlConditon+"planid='"+taskId_list.get(i)+"' or ";
				}
				if(i==(taskId_list.size()-1)){
					sqlConditon=sqlConditon+"planid='"+taskId_list.get(i)+"'";
				}
				
			}
			
		}
		Log.e("sqlCondition", sqlConditon);
		if(taskId_list.size()>0){
			tags_list = dbfactory.getMatchTaskNoTagsForCheckPlan(sqlConditon);
		}else{
			return tags_list;
		}
		return tags_list;
	}
/*********************************************************************\
 * 解析XML
\*********************************************************************/
private void parseXMLdb(String check_xml) {
	Log.e("转换为流之前XML", check_xml);
	CheckParser parser =new CheckParser(getApplicationContext());
	//这个请求暂时没有用   xml_request
	try {
		InputStream is = new   ByteArrayInputStream(check_xml.getBytes());//记得改回root_xml
		parser.parse(is);
	} catch (Exception e) {
		e.printStackTrace();
	}
}

public String create_UpLoad_xml() throws Exception
{
	TYPE="1";
	List<CheckPlanUpload> CheckTasks=new ArrayList<CheckPlanUpload>();
	CheckPlanUpload checkTask=new CheckPlanUpload();
	String planid="";
	String pawnids="";
	//获取本次任务的ID列表
	ArrayList<String> taskId_list = getSelectedTaskIdList();
	//这里应该是获取本次提交的数据
	//参数1：入库计划还是出库计划
	//参数2：‘1’为已扫
	//参数3：任务ID列表
	List<CheckPlanUploadBean> tasks=dbfactory.getCheckPlanTaskBeans("1",taskId_list);//"1"指的是已读状态
	if(tasks.size()==0){
		ErrorWindow("提交的任务为空");
		return "NULL";
	}
	Log.e("upload_task_length", String.valueOf(tasks.size()));
	String tags_no;
	String position;
	String state;
	String temp="";
	for(int i=0;i<tasks.size();i++){
		planid = tasks.get(i).getPlan_id();
		for(int j=0;j<tasks.get(i).getCheck_plan_tags_state_bean().size();j++){
			tags_no = tasks.get(i).getCheck_plan_tags_state_bean().get(j).getTag_id();
			position = tasks.get(i).getCheck_plan_tags_state_bean().get(j).getPosition();
			state = tasks.get(i).getCheck_plan_tags_state_bean().get(j).getCheck_state();
			//yapin_no = dbfactory.getYapinNo(tags_no);
			temp += tags_no+"_"+position+"_"+state+"#";
		}
		pawnids+=temp;
	}
	pawnids=pawnids.substring(0, pawnids.length()-1);
	if(pawnids.length()==0){
		ErrorWindow("提交的条码为空");
		return "NULL";
	}
	Log.e("pawnids", pawnids);
	checkTask.setPlan_id(planid);
	checkTask.setPwinds(pawnids);
	CheckTasks.add(checkTask);
	CheckParser parser =new CheckParser(getApplicationContext());
	return parser.serialize_up_check_plan(CheckTasks);
}

/******
 * 
 */
public void changeSelectListData(){
	checkPlanTask_list.clear();
	checkPlanTask_list.addAll(dbfactory.getCheckPlanTaskList(type));
	checkSelectAdapter.notifyDataSetChanged();
}
/**********
 * 在任务主表中获取任务列表
 */
public void initTaskList_taskMain(){
	//根据数据库分类查询显示全部任务极其明细
	checkPlanTask_list = dbfactory.getCheckPlanTaskList(type);
	checkSelectAdapter = new CheckPlanSelectAdapter(getApplication(),checkPlanTask_list);
	taskListView.setAdapter(checkSelectAdapter);
	//更新完全部数据才停止加载动画
	loadingAnimation.stop();//数据返回就停止动画
	DirectInitLoading.setVisibility(View.GONE);//数据返回停止动画后将动画容器隐藏
	loadingCon.setVisibility(View.GONE);//隐藏动画容器
	setPlanNumberCon(checkPlanTask_list);
}

public void stopAnimateLoadingData(){
	if(loadingAnimation!=null){
		loadingAnimation.stop();//数据返回就停止动画
		DirectInitLoading.setVisibility(View.GONE);//数据返回停止动画后将动画容器隐藏
		loadingCon.setVisibility(View.GONE);//隐藏动画容器
	}
}
//显示任务下所有标签的列表
public void showTagsList(){
	if(tagsCon.getVisibility()==View.GONE){//如果标签列表是隐藏的
		tagsCon.setVisibility(View.VISIBLE);
		taskCon.setVisibility(View.GONE);
		BtnCloseTagsList.setEnabled(true);
	}else{
		tagsCon.setVisibility(View.GONE);
		taskCon.setVisibility(View.VISIBLE);
		BtnCloseTagsList.setEnabled(false);
	}
}
//显示任务数量
public void setPlanNumberCon(ArrayList<CheckPlanTaskBean> task_bean_list){
	if(task_bean_list.size()>0){
		TvPlanNumber.setText("任务总数："+String.valueOf(task_bean_list.size())+"条");
	}else{
		TvPlanNumber.setText("没有任务");
	}
}

public void setReadNumber(){	
	TvReaded.setText(String.valueOf(dbfactory.getCheckPlanSelectedTagsReadedNumber(getSelectedTaskIdList(), "1")));
	Log.e("任务号",String.valueOf(getSelectedTaskIdList()));
	if(TvTotal.getText().equals(TvReaded.getText())&&!(TvTotal.getText().equals("0"))){
	 	TvReaded.setTextColor(Color.BLUE);
	 	TvTotal.setTextColor(Color.BLUE);
	 	//Toast.makeText(getApplicationContext(), "已完成任务内全部标签扫描，请提交", Toast.LENGTH_LONG).show();
	 }else{
	 	TvReaded.setTextColor(Color.rgb(255,85,0));
	 	TvTotal.setTextColor(Color.rgb(255,85,0));
	 }
}
//根据条件，加载标签列表的数据
public void changeTagsListLoadData(){	
	getSelectedTaskIdList();
	String task_id = getSelectedTaskIdList().get(0);
	if(onlyException==true){ 
		String sql ="planid='"+task_id+"' and state='0'";
		matchSelectedTaskIdTagsList.clear();
		matchSelectedTaskIdTagsList.addAll(dbfactory.getMatchTaskNoTagsForCheckPlan(sql));
		checkTagsAdapter.notifyDataSetChanged();
		onlyException=true;
		
	}else{
		matchSelectedTaskIdTagsList.clear();
		matchSelectedTaskIdTagsList.addAll(getSelectedTaskTags(getSelectedTaskIdList()));
		checkTagsAdapter.notifyDataSetChanged();
		onlyException = false;
	}		
}

public void showDetailDialog(View myview,InfoDetailBean infoBean,String tag_id){
	InfoDetailBean infobean = infoBean;
	WindowManager manager = getWindowManager();
	Display display = manager.getDefaultDisplay(); 
	@SuppressWarnings("deprecation")
	int width = display.getWidth(); 
	@SuppressWarnings("deprecation")
	int height = display.getHeight(); 
	
	
	TextView tagid = (TextView)myview.findViewById(R.id.tag_id);
	TextView typeClasses3 = (TextView)myview.findViewById(R.id.typeClasses3);
	TextView position = (TextView)myview.findViewById(R.id.location);
	TextView create_date = (TextView)myview.findViewById(R.id.input_time);
	TextView touser = (TextView)myview.findViewById(R.id.touser);
	TextView czinfo = (TextView)myview.findViewById(R.id.czinfo);

	tagid.setText(tag_id);
	typeClasses3.setText(infobean.getLevel3type());
	Log.e("type",infobean.getLevel3type());
	
	if(infobean.getPosition().equals("null")){
		position.setText("");
	}else{
		position.setText(infobean.getPosition());
	}
	create_date.setText(infobean.getCredate());
	touser.setText(infobean.getTouser());
	czinfo.setText(infobean.getCzinfo());
	Log.e("czinfo", infobean.getCzinfo()); 

	alert = new AlertDialog.Builder(CheckPlanActivity.this).create(); 
	alert.show(); 

	alert.getWindow().setLayout(9*width/10, 4*height/5); 
	LinearLayout.LayoutParams p = new LinearLayout.LayoutParams(
			LinearLayout.LayoutParams.MATCH_PARENT,
			LinearLayout.LayoutParams.WRAP_CONTENT
			);
	
	alert.getWindow().addContentView(myview, p);
	}

	public void checkplanReturnBtnOnClick(View v){
//		if(stopReadingFlag()){
//			CheckPlanActivity.this.finish();
//		}
		checkExit();
	}	
	public void resetButtonColor(){
		BtnSearchPosi.setBackgroundResource(R.drawable.btn_style_one_normal);
		BtnRead.setBackgroundResource(R.drawable.btn_back_yellow_normal);
		BtnSubmit.setBackgroundResource(R.drawable.btn_back_yellow_normal);		
		BtnConfirmPosi.setBackgroundResource(R.drawable.btn_back_yellow_normal);
	}	
	//监听硬件返回按钮
	@Override
	public void onBackPressed() {
//		this.finish();
		checkExit();
	}
	private void initReader() {
		reader = new RfidReader(getApplicationContext(),handler,28,10);
	}
	public void handlerScanThread(){
		checkPlanScan = new CheckPlanScanUpdateThread(getApplicationContext(),InputPlanhandler,dbfactory);
		checkPlanScan.start();
	}
	public void handlerUpdateUIReadNumberThread(){
		checkPlanUpdateReadNumber = new CheckPlanGetReadNumberThread(getApplicationContext(),InputPlanhandler,dbfactory);
		checkPlanUpdateReadNumber.start();
	}
	public boolean stopReadingFlag(){
		if(BtnRead.getText().toString().equals("开始盘点")&&BtnSearchPosi.getText().toString().equals("扫描货架")){
			return true;
		}else{
			return false;
		}
	}
	
}
