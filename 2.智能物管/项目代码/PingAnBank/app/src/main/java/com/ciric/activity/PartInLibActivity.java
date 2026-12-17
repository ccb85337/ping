package com.ciric.activity;

import java.io.ByteArrayInputStream;
import java.io.InputStream;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.Date;
import java.util.HashMap;
import java.util.Iterator;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

import rfid.lib.client.RfidClient;

import com.ciric.adapter.InShAdapter;
import com.ciric.adapter.PartInAdapter;
import com.ciric.bean.InfoDetailBean;
import com.ciric.bean.InputDownLoadRequest;
import com.ciric.bean.InputUpLoadRequest;
import com.ciric.bean.LoginResponse;
import com.ciric.bean.LoginResponseLab;
import com.ciric.bean.PubInOutBean;
import com.ciric.db.DBFactory;
import com.ciric.thread.GetDetailInfo;
import com.ciric.thread.RequestThread;
import com.ciric.util.Barcode2D;
import com.ciric.util.IBarcodeResult;
import com.ciric.util.InputParser;
import com.ciric.util.InventoryUtil;
import com.ciric.util.RfidReader;
import com.ciric.util.Sound;
import com.ciric.util.Tools;
import com.ciric.util.resultParser;
import com.szcatic.common.ExitManager;
import com.szcatic.common.LoadingAnimationManager;

import android.annotation.SuppressLint;
import android.app.Activity;
import android.app.AlertDialog;
import android.app.ProgressDialog;
import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.graphics.drawable.AnimationDrawable;
import android.os.AsyncTask;
import android.os.Bundle;
import android.os.Handler;
import android.os.Message;
import android.util.Log;
import android.view.Display;
import android.view.LayoutInflater;
import android.view.View;
import android.view.WindowManager;
import android.view.View.OnClickListener;
import android.widget.AdapterView;
import android.widget.Button;
import android.widget.ImageButton;
import android.widget.LinearLayout;
import android.widget.ListView;
import android.widget.RadioButton;
import android.widget.RadioGroup;
import android.widget.RelativeLayout;
import android.widget.TextView;
import android.widget.Toast;
import android.widget.AdapterView.OnItemClickListener;

@SuppressLint({ "HandlerLeak", "ShowToast" })
public class PartInLibActivity extends BaseActivity implements OnClickListener {
	//界面有关
	private Button partInTagScanBtn;//实物扫描按钮
	private Button partInSubmitBtn;//提交按钮
	private Button partInReturnBtn;//顶部的返回按钮
	private RadioGroup taskRG;//单选框
	private RadioButton finishRB;//查看完成的单选按钮
	private RadioButton unfinishRB;//查看未完成的单选按钮
	private TextView tagsSizeTV;//扫描到的标签总数TextView
	private TextView unDealTagsSizeTV;//未处理的标签总数
	private ListView tagsLV;//扫描到实物列表
	private PartInAdapter tagsLVAdapter =null;//ListView适配器
	//明细相关
	private View myview;
	private InfoDetailBean infodetail = new InfoDetailBean("","","","","","");
	private String click_tag_id;
	private String click_tag_posi;
	public AlertDialog alert;
	//等待界面相关
	private ProgressDialog dialog;
	//任务下载和上传相关
	private String TYPE="";//出入库判断
	private LoginResponse LoginRes=null;
	private resultParser retvalueParser;
	//数据共享
	private SharedPreferences preferences;
	private DBFactory dbFactory=null;
	private List<PubInOutBean> tagsLVNoFinishList;//未完成数据列表
	private List<PubInOutBean> tagsLVFinishList;//已经完成数据列表
	//标签扫描相关
	private RfidClient rfid;
//	private ScanBase scan;
	private boolean inShTagScanState = false;//实物按钮状态，是扫描中还是不在扫描
	private boolean tagFlag = false;//确定扫描的是实物标签
	//线程池
	private ExecutorService exec=null;
	//handler相关数据
	private static int DOWNLOAD = 0x1111;//传进去的标志what
	private static int SCAN=0x02;
	private static int UPLOAD=0x2222;//部分入库上传

	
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
	//handler
	private Handler handlersb = null;
	
	// applicationcontext
    private Context context;
    // var
    private SharedPreferences sps;
    // exit manager
    private ExitManager em;
    // animate manager
    private LoadingAnimationManager lam;
	private Handler handler=new Handler(){
		public void handleMessage(Message msg) {
			super.handleMessage(msg);
			if(msg.what==DOWNLOAD){
				String downLoadResStr=msg.obj.toString();
				System.out.println("任务请求返回的字符串" + downLoadResStr);//测试点
				Tools.writeLog(getApplicationContext(),"【部分归还任务请求返回】"+downLoadResStr+"\n\n");
				if(msg.arg1 == -1){//请求出现错误
//					PartInLibActivity.this.finish();//没有请求到数据,退出该界面
					Toast.makeText(PartInLibActivity.this, downLoadResStr, Toast.LENGTH_LONG).show();
				}else{//请求正确
					//1、进行xml解析,并写入数据库
					parseXMLdb(downLoadResStr);
					//2、从数据库里获取未完成数据并显示在列表
					getDownDataFromDB();
					//3、默认选中未完成单选框
					unfinishRB.setChecked(true);
					//4、显示已处理标签总数和待处理标签总数
					updateUndealTagsSize();//待处理标签总数
					updateScanTagsSize();//已处理标签总数
					//5、初始化完成提示
					Toast.makeText(PartInLibActivity.this, "初始化已完成!", Toast.LENGTH_LONG).show();
				}
				dialog.dismiss();//结束等待页面
			}else if(msg.what==SCAN){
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
//				Sound.callAlarm(getApplicationContext());//声音提醒
				if(data.length() == 24){
//					Sound.callAlarm(getApplicationContext());//声音提醒
					//1、截取标签前21位得到实物标签
			       	String tagId = data.substring(3, 24);//货架位标签截取前六位
			       	System.out.println("新的标签ID:" + tagId);
			       	
			       	//2、改变界面的标签状态位已经扫描,但是不改变数据库里的状态
			       	updateNowListTags(tagId);
			       	//更新界面上已扫描的标签的总数
			       	updateScanTagsSize();
			       	//更新界面上待处理标签总数
			       	updateUndealTagsSize();
				}else{
//					Toast.makeText(PartInLibActivity.this, "实物标签出错!", 1000).show();
				}
			}else if(msg.what == UPLOAD){//入库
				String uploadReStr=msg.obj.toString();//获得扫描数据
				Tools.writeLog(getApplicationContext(),"【部分归还提交返回】"+uploadReStr+"\n\n");
				if(msg.arg1 == -1){
					System.out.println("UPLOAD返回:" + uploadReStr);
				}else{
					System.out.println("UPLOAD返回:" + uploadReStr);
					try {
						String vetValue = retParser(uploadReStr);
						if(vetValue.equals("000")){
							System.out.println("入库成功!");
							//更改数据库里的标签状态和界面的标签状态
							updateDBAndList();
						}else{
							RetConfirm(vetValue);
						}
					} catch (Exception e) {
						// TODO Auto-generated catch block
						e.printStackTrace();
					}
				}
			}
			else if(msg.what == EXIT){
				PartInLibActivity.this.finish();
			}
			dialog.dismiss();//结束等待页面
		}
	};
	//onCreate
	protected void onCreate(Bundle savedInstanceState) {
		super.onCreate(savedInstanceState);
		getWindow().setFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON, WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON);
		setContentView(R.layout.activity_partinlib);

		setTitle("部分入库");
		//等待界面初始化
		dialog=new ProgressDialog(this);
		dialog.setMessage("处理中请稍后..."); 
		//1、启动等待界面
		dialog.show();
		dialog.setCanceledOnTouchOutside(false);
		//1、界面初始化
		initView();
		initData();
		//2、下载部分入库申请单
		downTasks();
		//3、监听单选框事件
		taskRG.setOnCheckedChangeListener(mradiogroup);
		//4、明细监听事件
		//4明细监听事件
				tagsLV.setOnItemClickListener(new OnItemClickListener(){
					public void onItemClick(AdapterView<?> arg0, View arg1, int arg2,
							long arg3) {
						dialog.show();
						dialog.setCanceledOnTouchOutside(false);
						PubInOutBean transferBean = (PubInOutBean)tagsLV.getItemAtPosition(arg2);
						click_tag_id = transferBean.getTab_no();
						String url = preferences.getString("ipPort", "rsb.pingan.com.cn").toString();//String url="10.14.22.211:80"
						GetDetailInfo getDetail = new GetDetailInfo(PartInLibActivity.this,handlersb,click_tag_id,url);
						getDetail.getDetailInfo();
						//获取自定义布局文件
						LayoutInflater inflater = getLayoutInflater(); 
						myview = inflater.inflate(R.layout.view_infodetail_layout, null); 
					}
				});
				handlersb = new Handler(){
					@Override
					public void handleMessage(Message msg) {
						// TODO ????????·¨?湹
						super.handleMessage(msg);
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
								ErrorWindow("网络连接不畅!");
							}
							dialog.dismiss();
							//监听详情对话框按钮事件
							Button BtnStartSearchTags = (Button)myview.findViewById(R.id.btn_detail_view_start_search);
							//查找标签按钮
							BtnStartSearchTags.setOnClickListener(new OnClickListener() {
								@SuppressLint("ShowToast")
								public void onClick(View v) {
									// TODO 自动生成的方法存根
									Toast.makeText(getApplicationContext(), "start", Toast.LENGTH_LONG).show();
									String tag_id = click_tag_id;//TvTagId.getText().toString();
									String sys_posi = infodetail.getPosition();//TvTagSysPosi.getText().toString();
									Intent in = new Intent(PartInLibActivity.this,SearchTagActivity.class); 
									in.putExtra("tag_id", tag_id);
									in.putExtra("sysposi", sys_posi);
									startActivityForResult(in, 100);  
								}
							});
							//退出明细界面按钮(那个X)
							ImageButton BtnCloseDetail  = (ImageButton)myview.findViewById(R.id.btn_close_detail);
							BtnCloseDetail.setOnClickListener(new OnClickListener() {
								public void onClick(View v) {
									// TODO 自动生成的方法存根
//									alert.cancel();
									alert.dismiss();
								}
							});
						}
					}
				};

	}
	//按钮监听事件
	public void onClick(View v) {
		int id = v.getId();
		if(R.id.partInTagScanBtn == id){//实物扫描按钮
			System.out.println("点击了	实物扫描按钮");
			if(!inShTagScanState){
				try{
					reader.startRead();
				}catch(Exception e){
					e.printStackTrace();
					return;
				}
				partInTagScanBtn.setText("停止");
				//开始扫描
//				scan.startScan();
				tagFlag = true;
			}else{
				partInTagScanBtn.setText("扫描实物");
				//停止扫描
//				scan.stopScan();
				reader.stopRead();
				tagFlag = false;
				sortList();//排序显示
				partInTagScanBtn.setBackgroundResource(R.drawable.btn_back_yellow_normal);
				partInSubmitBtn.setBackgroundResource(R.drawable.btn_style_one_normal);
			}
			inShTagScanState = !inShTagScanState;
		}else if(R.id.partInSubmitBtn == id){//提交按钮
			System.out.println("点击了	提交按钮");
			if(tagFlag){
				Toast.makeText(this, "请先停止扫描标签,再进行提交!", Toast.LENGTH_LONG).show();
			}else{
				//提交数据
				submitUpLoad();
				partInSubmitBtn.setBackgroundResource(R.drawable.btn_back_yellow_normal);
				partInTagScanBtn.setBackgroundResource(R.drawable.btn_style_one_normal);
			}
		}else if(R.id.partInReturnBtn == id){//顶部的返回按钮
//			System.out.println("点击了	顶部的返回按钮");
//			if(tagFlag){
//				Toast.makeText(this, "请先停止扫描标签,再进行提交!", 1000).show();
//			}else{
//				PartInLibActivity.this.finish();//退出当前界面
//			}
			checkExit();
		}
	}
	//单选框按钮监听事件
	private RadioGroup.OnCheckedChangeListener mradiogroup = new RadioGroup.OnCheckedChangeListener() {  
		public void onCheckedChanged(RadioGroup group, int checkedId) {  
			// TODO Auto-generated method stub  
			if(checkedId==unfinishRB.getId()){ //未完成单选框,显示未完成的数据
				if(tagsLVNoFinishList == null){
					//选择已完成的单选按钮，其他按钮有效
					partInTagScanBtn.setEnabled(true);
					partInSubmitBtn.setEnabled(true);
				}else{
					tagsLVAdapter=new PartInAdapter(getApplicationContext(), tagsLVNoFinishList);
					tagsLV.setAdapter(tagsLVAdapter);
					//选择已完成的单选按钮，其他按钮有效
					partInTagScanBtn.setEnabled(true);
					partInSubmitBtn.setEnabled(true);
				}
				
			}else if(checkedId==finishRB.getId()){//已完成单选框,显示已完成的数据
//				partInTagScanBtn.setBackgroundResource(R.drawable.btn_bg_green_click);
//				partInSubmitBtn.setBackgroundResource(R.drawable.btn_bg_green_click);
				if(tagsLVFinishList == null){
					//选择已完成的单选按钮，其他按钮失效
					partInTagScanBtn.setEnabled(false);
					partInSubmitBtn.setEnabled(false);
				}else{
					tagsLVAdapter=new PartInAdapter(getApplicationContext(), tagsLVFinishList);
					tagsLV.setAdapter(tagsLVAdapter);
					//选择已完成的单选按钮，其他按钮失效
					partInTagScanBtn.setEnabled(false);
					partInSubmitBtn.setEnabled(false);
				}
			}  
		}  
	};
	//界面初始化方法
	public void initView(){
		//按钮绑定
		partInTagScanBtn = (Button)findViewById(R.id.partInTagScanBtn);//实物扫描按钮
		partInTagScanBtn.setOnClickListener(this);
		partInSubmitBtn = (Button)findViewById(R.id.partInSubmitBtn);//提交按钮
		partInSubmitBtn.setOnClickListener(this);
		partInReturnBtn = (Button)findViewById(R.id.partInReturnBtn);//顶部的返回按钮
		partInReturnBtn.setOnClickListener(this);
		//RadioGroup，RadioButton绑定
		taskRG = (RadioGroup)findViewById(R.id.partin_rel1_rel1_ll1_rg);//单选框
		unfinishRB = (RadioButton)findViewById(R.id.partin_rel1_rel1_ll1_rb1);//查看未完成的单选按钮
		finishRB = (RadioButton)findViewById(R.id.partin_rel1_rel1_ll1_rb2);//查看完成的单选按钮
		//TextView绑定
		tagsSizeTV = (TextView)findViewById(R.id.partin_rel1_rel1_ll2_tv2);//扫描到的标签总数TextView
		unDealTagsSizeTV = (TextView)findViewById(R.id.partin_rel1_rel1_ll3_tv2);//待处理的标签总数TextView
		//ListView绑定
		tagsLV = (ListView)findViewById(R.id.partin_rl2_lv);//扫描到实物列表
		dbFactory=new DBFactory(getApplicationContext());
		retvalueParser = new resultParser();
		
		//数据共享，现在是从里面获得登录的IP和端口
		preferences = getSharedPreferences("mySetting",Context.MODE_PRIVATE);
		//
		ANIMATION_loadingCon 		= (RelativeLayout)findViewById(R.id.loading_con);
		ANIMATION_loadingView 		= (View)findViewById(R.id.directsend_loading_view);
		ANIMATION_loadingAnimation 	= (AnimationDrawable)ANIMATION_loadingView.getBackground();
		ANIMATION_loadingInfo		= (TextView)findViewById(R.id.loading_info);
		//扫描初始化
		initRfid();
		//线程池的初始化
		exec=Executors.newCachedThreadPool();//线程池
	}
	public void initData(){
		context = getApplicationContext();
        sps = getSharedPreferences("var", Context.MODE_PRIVATE);
        em = new ExitManager(context, reader, handler, EXIT);
        lam = new LoadingAnimationManager(ANIMATION_loadingCon, ANIMATION_loadingAnimation, ANIMATION_loadingView, ANIMATION_loadingInfo);
	}
	//进入下载部分入库申请单
	public void downTasks(){
		//2、请求信息xml字符串的构造
		List<InputDownLoadRequest> requests=new ArrayList<InputDownLoadRequest>();
		InputDownLoadRequest request=new InputDownLoadRequest();
		TYPE=getIntent().getStringExtra("type");//从上一个activity传回的数据
		LoginRes=LoginResponseLab.get(getApplicationContext()).getLoginResponse();//登陆信息获取
		request.setOptype(TYPE);//出入库,此处是入库应为“3”
		request.setOrgid(LoginRes.getOrgid());//机构号
		request.setUserId(LoginRes.getUserid());//用户id
		request.setUsername(LoginRes.getUsername());//用户名
		requests.add(request);
		//3、线程参数
		String xml_request=xmlRequestCreate(requests);//构造好的请求字符串
		String url = preferences.getString("ipPort", "rsb.pingan.com.cn").toString();//url="10.14.22.211:80"
		String requestMethod="confirmInfoDownLoad";
		//4、启动线程
		Log.e("任务请求字符串URL", url);
		Log.e("任务请求字符串", xml_request);
		Tools.writeLog(getApplicationContext(),"【部分归还任务请求】"+xml_request+"\n\n");
		RequestThread thread=new RequestThread(handler, url, xml_request, requestMethod,DOWNLOAD);
		exec.execute(thread);//启动线程
	}
	//创建访问webservice的请求字符串
	protected String xmlRequestCreate(List<InputDownLoadRequest> requests){
		String xml_request="";
		InputParser parser = new InputParser(getApplicationContext(),TYPE);//xml生成和解析
		try {
			xml_request=parser.serialize_down(requests);
		} catch (Exception e) {
			e.printStackTrace();
		}
			return xml_request;
	}
	//解析xml数据持久化到数据库
    private void parseXMLdb(String xml_response) {
		InputParser parser =new InputParser(getApplicationContext(),TYPE);
		//这个请求暂时没有用   xml_request
		try {
			InputStream is = new ByteArrayInputStream(xml_response.getBytes());
			parser.parse(is);//在这个parse方法里把数据写入数据库
		} catch (Exception e) {
			e.printStackTrace();
		}
	}
	//从数据库读取下载的数据并显示到列表
	public void getDownDataFromDB(){
		//未完成的数据
		String noFinishTagsState="0";
		tagsLVNoFinishList = dbFactory.getPubInOutBeans(TYPE,noFinishTagsState,"0");
		System.out.println("未完成数据个数 = " + tagsLVNoFinishList.size());
		//已完成的数据
		String finishTagsState="1";
		tagsLVFinishList = dbFactory.getPubInOutBeans(TYPE,finishTagsState,"0");
		//默认显示未完成的
		tagsLVAdapter=new PartInAdapter(getApplicationContext(), tagsLVNoFinishList);
		tagsLV.setAdapter(tagsLVAdapter);//绑定适配器
		tagsLVAdapter.notifyDataSetChanged();
	}
	//更新待处理到标签的总数
	public void updateUndealTagsSize(){
		int size = 0;
		for(int i = 0; i < tagsLVNoFinishList.size(); i++){
			PubInOutBean pioBean = tagsLVNoFinishList.get(i);
			if("0".equals(pioBean.getTab_state())){
				size++;
			}
		}
		String undealTagsSize = Integer.toString(size);
		unDealTagsSizeTV.setText(undealTagsSize);
	}
	//更新扫描到标签的总数
	public void updateScanTagsSize(){
		int size = 0;
		for(int i = 0; i < tagsLVNoFinishList.size(); i++){
			PubInOutBean pioBean = tagsLVNoFinishList.get(i);
			if("3".equals(pioBean.getTab_state())){
				size++;
			}
		}
		String tagsScansize = Integer.toString(size);
		tagsSizeTV.setText(tagsScansize);
	}
	//更新当前ListView里的标签状态
	public void updateNowListTags(String tagId){
		for(int i = 0; i < tagsLVNoFinishList.size(); i++){
			PubInOutBean pioBean = tagsLVNoFinishList.get(i);
			if(tagId.equals(pioBean.getTab_no())){
				Sound.callAlarm(getApplicationContext());//声音提醒
				pioBean.setTab_state("3");//改变状态为已扫描
			}
		}
		//刷新
		tagsLVAdapter=new PartInAdapter(getApplicationContext(), tagsLVNoFinishList);
		tagsLV.setAdapter(tagsLVAdapter);//绑定适配器
		tagsLVAdapter.notifyDataSetChanged();
	}
	//对标签排序刷新显示
	public void sortList(){
		//对tagsLVNoFinishList里面的标签进行排序
		Collections.sort(tagsLVNoFinishList, new Comparator<PubInOutBean>() {
			public int compare(PubInOutBean arg0, PubInOutBean arg1) {
				return arg0.getTab_state().compareTo(arg1.getTab_state());
			}

		});
		//刷新
		tagsLVAdapter=new PartInAdapter(getApplicationContext(), tagsLVNoFinishList);
		tagsLV.setAdapter(tagsLVAdapter);//绑定适配器
		tagsLVAdapter.notifyDataSetChanged();
	}
	//提交扫描到的数据到服务器
	public void submitUpLoad(){
		String xml_request="";
		try {
			xml_request = create_UpLoad_xml();
		} catch (Exception e) {
			e.printStackTrace();
		}
		if(!xml_request.equals("")){
			//1、启动等待界面
			dialog.show();
			dialog.setCanceledOnTouchOutside(false);
			//2、入库提交
			String url = preferences.getString("ipPort", "rsb.pingan.com.cn").toString();//String url="10.14.22.211:80"
			String Login="confirmInfoUpLoad";
			System.out.println("提交数据字符串: " + xml_request);
			Tools.writeLog(getApplicationContext(),"【部分归还提交请求】"+xml_request+"\n\n");
			RequestThread thread=new RequestThread(handler, url, xml_request, Login,UPLOAD);
			exec.execute(thread);
		}else{
			Toast.makeText(this, "没有可以提交的数据!", Toast.LENGTH_LONG).show();
		}
		
	}
	//生成上传的xml字符串
	public String create_UpLoad_xml() throws Exception
	{
		InputParser parser =new InputParser(getApplicationContext(),TYPE);
		List<InputUpLoadRequest > requests=new ArrayList<InputUpLoadRequest>();
		InputUpLoadRequest request=new InputUpLoadRequest();
		request.setOptype("1");
		request.setOrgid(LoginRes.getOrgid());
		request.setUserId(LoginRes.getUserid());
		request.setUsername(LoginRes.getUsername());
		String pawnids="";
		Map<String,String> tool=new HashMap<String,String>();//按照任务也就是申请单保存key和值;value为#分割的数据
		  
		 // 申请单编号_实物押品RFID编号_押品主键编号_实物押品RFID编号_押品主键编号#1030302_1023023_02312312</pawnids>
		for(int i=0;i<tagsLVNoFinishList.size();i++){
			PubInOutBean out=tagsLVNoFinishList.get(i);
			if(tagsLVNoFinishList.get(i).getTab_state().equals("3")){//已扫描的信息
				
				String value=tool.get(out.getTask_no());
				if(value==null){
					tool.put(out.getTask_no(),out.getTask_no()+"_"+out.getTab_no()+"_"+out.getYapin_no() );
				}else{
					tool.put(out.getTask_no(), value+"_"+out.getTab_no()+"_"+out.getYapin_no());
				}
			}
		}
		Iterator iter=tool.keySet().iterator();
		while(iter.hasNext()){//在遍历tool凭借所有的任务信息
			String key=iter.next().toString();
			pawnids+="#"+tool.get(key);
		}
		pawnids=pawnids.substring(1, pawnids.length());//去掉首#
		System.out.println("pawnids"+pawnids);
		request.setPawnids(pawnids);
		requests.add(request);
		return parser.serialize_up(requests,"");
	}
//	//生成上传的xml字符串
//	public String create_UpLoad_xml() throws Exception{
//		InputParser parser =new InputParser(getApplicationContext(),TYPE);
//		List<InputUpLoadRequest > requests=new ArrayList<InputUpLoadRequest>();
//		InputUpLoadRequest request=new InputUpLoadRequest();
//		String pawnids="";
//		String tasksStr = "";
//		for(int i = 0; i < tagsLVNoFinishList.size(); i++){
//			PubInOutBean pioBean = tagsLVNoFinishList.get(i);
//			if(pioBean.getTab_state().equals("3")){//已经扫描的标签
//				if(tasksStr.equals("")){
//					tasksStr = tasksStr + pioBean.getTask_no() + "#";
//				}else{
//					String[] tasks = tasksStr.split("#");
//					boolean flag = true;
//					for(String task_no:tasks){
//						if(pioBean.getTask_no().equals(task_no)){//如果已经存在
//							flag = false;
//						}
//					}
//					if(flag){//当前任务号不在任务号字符串里
//						tasksStr = tasksStr + pioBean.getTask_no() + "#";
//					}
//				}
//			}
//		}
//		//判断任务字符串是否为空
//		if(!tasksStr.equals("")){
//			System.out.println("任务号字符串00000000	" + tasksStr);
//			String taskStr = tasksStr.substring(0, tasksStr.length()-1);//获取任务号字符串,任务号1#任务号2......
//			System.out.println("任务号字符串	" + taskStr);
//			String[] tasksList = taskStr.split("#");//任务号字符数组
//			String[] taskList = taskStr.split("#");//任务号字符数组,用来组合字符串
//			for(int i = 0; i < tasksList.length; i++){
//				for(int j = 0; j < tagsLVNoFinishList.size();j++){
//					PubInOutBean pioBean = tagsLVNoFinishList.get(j);
//					if(tasksList[i].equals(pioBean.getTask_no()) && "3".equals(pioBean.getTab_state())){
//						System.out.println("已经绑定的标签号		" + pioBean.getTab_no());
//						taskList[i] = taskList[i] + "_" + pioBean.getTab_no() + "_" + pioBean.getYapin_no();
//					}
//				}
//			}
//			//现在的taskList里的每一项都是一个任务,下面构造提交的	pawnids		字符串
//			for(String temp:taskList){
//				pawnids = pawnids + temp + "#";
//			}
//			System.out.println("任务号和标签列表0000	" + pawnids);
//			pawnids = pawnids.substring(0,pawnids.length()-1);
//			System.out.println("任务号和标签列表	" + pawnids);
//			
//			request.setPawnids(pawnids);
//			request.setOptype(TYPE); 
//			request.setOrgid(LoginRes.getOrgid());
//			request.setUserid(LoginRes.getUserid());
//			request.setUsername(LoginRes.getUsername());
//			if(pawnids.equals("")){
//				return "";
//			}else{
//				requests.add(request);
//				return parser.serialize_up(requests);
//			}
//		}else{
//			return "";
//		}
//	}
	//解析返回的retvalue值
	public String retParser(String retStr) throws Exception{
		
		System.out.println("retParser = " + retStr);
		
		String returnStr = retvalueParser.parse(retStr);
		Log.e("retParse", returnStr);
		return returnStr;
	}
	//上架完成后更新数据库和界面的标签状态
	public void updateDBAndList(){
		SimpleDateFormat formatter =new SimpleDateFormat("yyyy-MM-dd HH:mm");       
		Date curDate= new Date(System.currentTimeMillis());//获取当前时间       
		String finish_time=formatter.format(curDate);
		for(int i = 0; i < tagsLVNoFinishList.size(); i++){
			PubInOutBean pioBean = tagsLVNoFinishList.get(i);
			if("3".equals(pioBean.getTab_state())){
//				System.out.println("更新数据库的标签:" + pioBean.getTab_no());
				String sql="update pubInOut set tab_state='1',finish_time='"+finish_time+"' where tab_no='" + pioBean.getTab_no() + "'";
				dbFactory.update(sql);
			}
		}
		//重新从数据库里获得更新过的数据
		getDownDataFromDB();
		//刷新
		tagsLVAdapter=new PartInAdapter(getApplicationContext(), tagsLVNoFinishList);
		tagsLV.setAdapter(tagsLVAdapter);//绑定适配器
		tagsLVAdapter.notifyDataSetChanged();
		//更新扫描到标签的总数
		updateScanTagsSize();
		//更新待处理到标签的总数
		updateUndealTagsSize();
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
	//错误窗口
	public void ErrorWindow(String info){
		Intent in = new Intent(PartInLibActivity.this,Alert.class);
		in.putExtra("info",info);
		startActivity(in);
	}
	//明细显示
	public void showDetailDialog(View myview,InfoDetailBean infoBean,String tag_id){
		InfoDetailBean infobean = infoBean;
		WindowManager manager = getWindowManager();
		Display display = manager.getDefaultDisplay(); 
		int width = display.getWidth(); 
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
		//TextView text = (TextView)view.findViewById(R.id.text); 
		//text.setText("??¨?AlertDialog"); 

		alert = new AlertDialog.Builder(PartInLibActivity.this).create(); 
		alert.show(); 

		alert.getWindow().setLayout(9*width/10, 4*height/5); 
		//alert.setTitle("??"); 
		LinearLayout.LayoutParams p = new LinearLayout.LayoutParams(
				LinearLayout.LayoutParams.MATCH_PARENT,
				LinearLayout.LayoutParams.WRAP_CONTENT
				);
		
		alert.getWindow().addContentView(myview, p);
	}
	//监听硬件返回按钮
	@Override
	public void onBackPressed() {
//		this.finish();
		checkExit();
	}
	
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
	//扫描初始化
	private void initRfid() {
//		rfid = RfidClient.getInstance(this);
//		scan=new ScanBase(getApplicationContext(), rfid, handler);
	}
//	private void initReader() {
//		reader = new RfidReader(getApplicationContext(),handler,28,10);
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
//		if (rfid != null) {
//			rfid.closeDevice();
//			rfid.stopBindService();
//		}
	}

}
