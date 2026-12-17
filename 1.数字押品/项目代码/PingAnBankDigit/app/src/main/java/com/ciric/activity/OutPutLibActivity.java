package com.ciric.activity;

import java.io.ByteArrayInputStream;
import java.io.InputStream;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.HashMap;
import java.util.Iterator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

import rfid.lib.client.RfidClient;
import android.annotation.SuppressLint;
import android.app.Activity;
import android.app.AlertDialog;
import android.app.ProgressDialog;
import android.app.AlertDialog.Builder;
import android.content.Context;
import android.content.DialogInterface;
import android.content.Intent;
import android.content.SharedPreferences;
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
import android.view.View.OnClickListener;
import android.widget.Adapter;
import android.widget.AdapterView;
import android.widget.Button;
import android.widget.ImageButton;
import android.widget.LinearLayout;
import android.widget.ListView;
import android.widget.RadioButton;
import android.widget.RadioGroup;
import android.widget.AdapterView.OnItemClickListener;
import android.widget.RadioGroup.OnCheckedChangeListener;
import android.widget.RelativeLayout;
import android.widget.TextView;
import android.widget.Toast;

import com.ciric.adapter.OutputAdapter;
import com.ciric.adapter.ScanAdapter;
import com.ciric.bean.InfoDetailBean;
import com.ciric.bean.InputBean;
import com.ciric.bean.InputDownLoadRequest;
import com.ciric.bean.InputTaskBean;
import com.ciric.bean.InputUpLoadRequest;
import com.ciric.bean.LoginResponse;
import com.ciric.bean.LoginResponseLab;
import com.ciric.bean.PubInOutBean;
import com.ciric.db.DBFactory;
import com.ciric.thread.GetDetailInfo;
import com.ciric.thread.RequestThread;
import com.ciric.util.ActivityManager;
import com.ciric.util.InputParser;
import com.ciric.util.InventoryUtil;
import com.ciric.util.RetValueParser;
import com.ciric.util.RfidReader;
import com.ciric.util.Sound;
import com.ciric.util.Tools;
import com.szcatic.common.ExitManager;
import com.szcatic.common.LoadingAnimationManager;

@SuppressLint("HandlerLeak")
public class OutPutLibActivity extends BaseActivity{
	private ProgressDialog dialog;
	private static int UPLOAD=0x01;
	private static int SCAN=0x02;
	private static int DOWNLOAD=0x03;
	private static int ANALYSIS=0x04;
	private ExecutorService exec=null;
	//明细相关
	private View myview;
	private InfoDetailBean infodetail = new InfoDetailBean("","","","","","");
	private String click_tag_id;
	private String click_tag_posi;
	private Handler handlersb = null;
	public AlertDialog alert;
	//标记
	private boolean scan_state=false;//扫描按钮显示控制
	private boolean initTab=false;//初始化标记 下载了数据标记
	private Button button_scan=null;
	private Button button_submit=null;
	private TextView text_scan_total=null;//已经扫描总数
	private TextView output_title;//头标题
	private int scan_total;//扫描到的总数
	private int in_plan=0;//有效数据
	private TextView text_undeal_total=null;//未处理
	private int undeal_total=0;//未处理总数
	private OutputAdapter undealAdapter=null;
	private OutputAdapter finishedAdapter=null;
	private OutputAdapter inplanAdapter=null;
	private ListView undeal_listView=null;//未处理对应undeal_map 
	private ListView finished_listView=null;//已完成 对应finished_list
	private ListView inplan_listView=null;//扫描分析道的数据
	private List<PubInOutBean> undeal_list=new ArrayList<PubInOutBean>();//未处理的出库借出数据
	private List<PubInOutBean> temp_undeal_list = new ArrayList<PubInOutBean>();//未处理的出库借出数据
	private List<PubInOutBean> in_plans=new ArrayList<PubInOutBean>();//扫描分析过后的数据
	private List<PubInOutBean> finished=new ArrayList<PubInOutBean>();//已完成
	private RadioGroup radioGroup_tab_filter;//未完成、已完成分类按钮
	private DBFactory dbFactory=null;
	private InputParser paser=null;
	private String TYPE="";//出入库的类型参数
	private LoginResponse LoginRes;
	private SharedPreferences preferences;
	//扫描的数据
	private RfidClient rfid;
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
//	private ScanBase scan;
	private Map<String,Integer> scan_map;//扫描到的数据存放map。。。。
	
	// applicationcontext
    private Context context;
    // var
    private SharedPreferences sps;
    // exit manager
    private ExitManager em;
    // animate manager
    private LoadingAnimationManager lam;
	private Handler handler=new Handler(){
	@SuppressLint("SimpleDateFormat")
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
				
//				Sound.callAlarm(getApplicationContext());
//				String data=msg.obj.toString();
				//1、截取标签后21位得到实物标签
//				data=data.substring(0, data.length()-3);
				if(data.length() == 24){
					data=data.substring(3, 24);
					System.out.println("新的标签ID--" + data);
					Object value=scan_map.get(data);//验证这个数据是否找到，value=null就是曾经没扫描到过
//					Sound.callAlarm(getApplicationContext());
					if(value==null){
						for(int i=0;i<undeal_list.size();i++){
							String tab_no=undeal_list.get(i).getTab_no();
							if(tab_no.equals(data)){//标签存在于未处理列表中
//								Sound.callAlarm(getApplicationContext());//声音提醒
								scan_map.put(data, 1);//扫描到的的数据存放在map中
//								System.out.println("扫描有用数据"+data);
								updateList(data);
								scan_total+=1;
								text_scan_total.setText(scan_total+"");
								text_undeal_total.setText(""+(Integer.valueOf(text_undeal_total.getText().toString()).intValue()-1));
							}
						}
					}else{
						scan_map.put(data, (Integer)value+1);
//						System.out.println("扫描有用数据"+data);
					}
				}else{
					//do nothing
				}
			}else if(msg.what==DOWNLOAD){
				//System.out.println("downLoadResponse");
				dialog.dismiss();
				String xml=msg.obj.toString();
				Tools.writeLog(getApplicationContext(),"【出库任务请求返回】"+xml+"\n\n");
				parseXMLdb(xml);
				updateViewByRecreate();
				initTab=true;
			}else if(msg.what==ANALYSIS){//暂时
//				updateView();
//				button_scan.setText("扫描实物");
//				button_scan.setClickable(true);
				
			}else if(msg.what==UPLOAD){
				dialog.dismiss();
				String xml_ret=msg.obj.toString();
				Tools.writeLog(getApplicationContext(),"【出库任务提交返回】"+xml_ret+"\n\n");
				String retValue="";
				InputStream is = new   ByteArrayInputStream(xml_ret.getBytes());
				try {
					retValue=new RetValueParser(getApplicationContext()).parse(is);
				} catch (Exception e) {
					e.printStackTrace();
				}
				if(RetConfirm(retValue)){
					SimpleDateFormat formatter =new SimpleDateFormat("yyyy-MM-dd HH:mm");       
					Date curDate= new Date(System.currentTimeMillis());//获取当前时间       
					String finish_time=formatter.format(curDate);
					if(!in_plans.isEmpty()){
						for(int i=0;i<in_plans.size();i++)
						{
							dbFactory.updatePubInOutState("1", in_plans.get(i).getTab_no(),  in_plans.get(i).getTask_no(), TYPE,finish_time);
						}
						updateViewByRecreate();
					}
					System.out.println("数据提交完成");
				}
			}
			else if(msg.what == EXIT){
				OutPutLibActivity.this.finish();
			}
		}
	};
	protected void onCreate(Bundle savedInstanceState) {
		super.onCreate(savedInstanceState);
		getWindow().setFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON, WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON);
		setContentView(R.layout.activity_outputlib);
		setTitle("出库");
		initRfid();
		Intent intent=getIntent();
		TYPE=intent.getStringExtra("type");//入库类型
		output_title = (TextView)findViewById(R.id.outputTitle);
		if(TYPE.equals("1")){
			output_title.setText("出库");
		}else if(TYPE.equals("2")){
			output_title.setText("借出");
		}
		preferences = getSharedPreferences("mySetting",Context.MODE_PRIVATE);
		dbFactory=new DBFactory(getApplicationContext());
		exec=Executors.newCachedThreadPool();
		dialog=new ProgressDialog(this);
		dialog.setMessage("处理中请稍后...");
	    initData(); 
	    dialog.show();
		dialog.setCanceledOnTouchOutside(false);
	    downLoadRequest();
	  //4明细监听事件 undeal_listView finished_listView inplan_listView
	    undeal_listView.setOnItemClickListener(new OnItemClickListener(){
	  			public void onItemClick(AdapterView<?> arg0, View arg1, int arg2,
	  					long arg3) {
	  				dialog.show();
					dialog.setCanceledOnTouchOutside(false);
	  				PubInOutBean transferBean = (PubInOutBean)undeal_listView.getItemAtPosition(arg2);
	  				click_tag_id = transferBean.getTab_no();
	  				String url = preferences.getString("ipPort", "rsb.pingan.com.cn").toString();//String url="10.14.22.211:80"
	  				GetDetailInfo getDetail = new GetDetailInfo(OutPutLibActivity.this,handlersb,click_tag_id,url);
	  				getDetail.getDetailInfo();
	  				//获取自定义布局文件
	  				LayoutInflater inflater = getLayoutInflater(); 
	  				myview = inflater.inflate(R.layout.view_infodetail_layout, null); 
	  			}
	  		});
	    finished_listView.setOnItemClickListener(new OnItemClickListener(){
  			public void onItemClick(AdapterView<?> arg0, View arg1, int arg2,
  					long arg3) {
  				dialog.show();
				dialog.setCanceledOnTouchOutside(false);
  				PubInOutBean transferBean = (PubInOutBean)finished_listView.getItemAtPosition(arg2);
  				click_tag_id = transferBean.getTab_no();
  				String url = preferences.getString("ipPort", "rsb.pingan.com.cn").toString();//String url="10.14.22.211:80"
  				GetDetailInfo getDetail = new GetDetailInfo(OutPutLibActivity.this,handlersb,click_tag_id,url);
  				getDetail.getDetailInfo();
  				//获取自定义布局文件
  				LayoutInflater inflater = getLayoutInflater(); 
  				myview = inflater.inflate(R.layout.view_infodetail_layout, null); 
  			}
  		});
	    inplan_listView.setOnItemClickListener(new OnItemClickListener(){
  			public void onItemClick(AdapterView<?> arg0, View arg1, int arg2,
  					long arg3) {
  				dialog.show();
				dialog.setCanceledOnTouchOutside(false);
  				PubInOutBean transferBean = (PubInOutBean)inplan_listView.getItemAtPosition(arg2);
  				click_tag_id = transferBean.getTab_no();
  				String url = preferences.getString("ipPort", "rsb.pingan.com.cn").toString();//String url="10.14.22.211:80"
  				GetDetailInfo getDetail = new GetDetailInfo(OutPutLibActivity.this,handlersb,click_tag_id,url);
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
	  				BtnStartSearchTags.setOnClickListener(new OnClickListener() {
	  					public void onClick(View v) {
	  						// TODO 自动生成的方法存根
	  						Toast.makeText(getApplicationContext(), "start", Toast.LENGTH_LONG).show();
	  						String tag_id = click_tag_id;//TvTagId.getText().toString();
	  						String sys_posi = infodetail.getPosition();//TvTagSysPosi.getText().toString();
	  						Intent in = new Intent(OutPutLibActivity.this,SearchTagActivity.class); 
	  						in.putExtra("tag_id", tag_id);
	  						in.putExtra("sysposi", sys_posi);
	  						startActivityForResult(in, 100);  
	  					}
	  				});
	  				
	  				ImageButton BtnCloseDetail  = (ImageButton)myview.findViewById(R.id.btn_close_detail);
					BtnCloseDetail.setOnClickListener(new OnClickListener() {
						public void onClick(View v) {
							// TODO 自动生成的方法存根
//							alert.cancel();
							alert.dismiss();
						}
					});
	  			}
	  		}
	  	};    
	}
	//初始化
	public void initData(){
		ButtonClickListenner listenner=new ButtonClickListenner();
		LoginRes=LoginResponseLab.get(getApplicationContext()).getLoginResponse();
		scan_map=new LinkedHashMap<String,Integer>();
		paser=new InputParser(getApplicationContext(),TYPE);
		button_scan=(Button)this.findViewById(R.id.button_scan);
		button_submit=(Button)this.findViewById(R.id.button_scan_submit);
		button_scan.setOnClickListener(listenner);
		button_submit.setOnClickListener(listenner );
		text_undeal_total=(TextView)this.findViewById(R.id.text_undeal_total);
		text_scan_total=(TextView)this.findViewById(R.id.text_scan_total);
		undeal_listView=(ListView)this.findViewById(R.id.list_undeal_result);
		finished_listView=(ListView)this.findViewById(R.id.list_finished_result);
		inplan_listView=(ListView)this.findViewById(R.id.list_inplan_result);//
		inplanAdapter=new OutputAdapter(getApplicationContext(), in_plans);
		inplan_listView.setAdapter(inplanAdapter);
		radioGroup_tab_filter=(RadioGroup)this.findViewById(R.id.radioGroup_state_filter);
		((RadioButton)radioGroup_tab_filter.getChildAt(0)).setChecked(true);
		finished_listView.setVisibility(View.GONE);
		radioGroup_tab_filter.setOnCheckedChangeListener(new RadioGroupChangeListener());
		
		ANIMATION_loadingCon 		= (RelativeLayout)findViewById(R.id.loading_con);
		ANIMATION_loadingView 		= (View)findViewById(R.id.directsend_loading_view);
		ANIMATION_loadingAnimation 	= (AnimationDrawable)ANIMATION_loadingView.getBackground();
		ANIMATION_loadingInfo		= (TextView)findViewById(R.id.loading_info);
		
		context = getApplicationContext();
	    sps = getSharedPreferences("var", Context.MODE_PRIVATE);
	    em = new ExitManager(context, reader, handler, EXIT);
	    lam = new LoadingAnimationManager(ANIMATION_loadingCon, ANIMATION_loadingAnimation, ANIMATION_loadingView, ANIMATION_loadingInfo);
	}
	//刷新界面
	public void updateViewByRecreate(){
    	List<PubInOutBean> outputs_undeal=dbFactory.getPubInOutBeans(TYPE, "0");//总数
    	temp_undeal_list = dbFactory.getPubInOutBeans(TYPE, "0");//总数
	    undeal_list=outputs_undeal;
    	scan_total=0;
		text_scan_total.setText(""+scan_total);
		undeal_total=outputs_undeal.size();
		text_undeal_total.setText(""+undeal_total);
		undealAdapter=new OutputAdapter(getApplicationContext(), outputs_undeal);
		undeal_listView.setAdapter(undealAdapter);
		in_plans.clear();
		updateView();
		in_plan=0;
    }
	//界面更新
	public void updateView(){
		undealAdapter.notifyDataSetChanged();
		inplanAdapter.notifyDataSetChanged();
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
		}else if(retVaule.equals("300")){
			Toast.makeText(context, "三十分钟内未操作，操作超时", Toast.LENGTH_SHORT).show();
			Intent intent = new Intent(OutPutLibActivity.this, LoginActivity.class);
			startActivity(intent);
			ActivityManager.getInstance().finishActivitys();
			return false;
		}else{
			Toast.makeText(getApplicationContext(), "未知错误", Toast.LENGTH_LONG).show();
			return false;
		}
	}
	//任务下载
	public void downLoadRequest(){
		    List<InputDownLoadRequest> requests=new ArrayList<InputDownLoadRequest>();
		  	InputDownLoadRequest request=new InputDownLoadRequest();
			request.setOptype(TYPE);
			request.setOrgId(LoginRes.getOrgId());
			request.setUserId(LoginRes.getUserId());
			request.setUsername(LoginRes.getUsername());
			requests.add(request);
			String xml_request=xmlRequestCreate(requests);
			//出库信息请求
			Log.e("reqInput", xml_request);
			String url = preferences.getString("ipPort", "rsb.pingan.com.cn").toString();
			String Login="confirmInfoDownLoad";
			int what=DOWNLOAD;
			Tools.writeLog(getApplicationContext(),"【出库任务请求】"+xml_request+"\n\n");
			RequestThread thread=new RequestThread(handler, url, xml_request, Login,what);
			exec.execute(thread);
	}
	//提交扫描到的数据到服务器
	public void submitUpLoad(){
		String xml_request="";
		try {
			xml_request = create_UpLoad_xml();
		} catch (Exception e) {
			e.printStackTrace();
		}
		String url=preferences.getString("ipPort", "rsb.pingan.com.cn").toString();
		String Login="confirmInfoUpLoad";
		int what=UPLOAD;
		dialog.show();
		dialog.setCanceledOnTouchOutside(false);
		Tools.writeLog(getApplicationContext(),"【出库任务提交】"+xml_request+"\n\n");
		RequestThread thread=new RequestThread(handler, url, xml_request, Login,what);
		exec.execute(thread);
	}
	//顶部返回按钮监听事件
	public void outputReturnBtnOnClick(View v){
//		if(scan_state){//如果正在扫描
//			Toast.makeText(OutPutLibActivity.this, "请先停止扫描实物标签!", 1000).show();
//		}else{
//			OutPutLibActivity.this.finish();
//		}
		checkExit();
	}
	//单选框监听
	private final class RadioGroupChangeListener implements OnCheckedChangeListener{
		public void onCheckedChanged(RadioGroup group, int index) {
			RadioButton radioButton=(RadioButton) group.getChildAt(0);
			if(radioButton.isChecked()){
				if(initTab){
					button_scan.setEnabled(true);//扫描标签生效
					button_submit.setEnabled(true);//提交标签生效
					inplan_listView.setVisibility(View.VISIBLE);
					undeal_listView.setVisibility(View.VISIBLE);
					finished_listView.setVisibility(View.GONE);
				}
			}else{
				if(scan_state){//如果正在扫描
					Toast.makeText(OutPutLibActivity.this, "请先停止扫描实物标签!", Toast.LENGTH_LONG).show();
					radioButton.setChecked(true);//选中待处理列表
				}else{
//					button_scan.setBackgroundResource(R.drawable.btn_bg_green_click);
//					button_submit.setBackgroundResource(R.drawable.btn_bg_green_click);
					button_scan.setEnabled(false);//扫描标签失效
					button_submit.setEnabled(false);//提交标签失效
					undeal_listView.setVisibility(View.GONE);
					inplan_listView.setVisibility(View.GONE);
					finished_listView.setVisibility(View.VISIBLE);
					List<PubInOutBean> beans=dbFactory.getPubInOutBeans(TYPE, "1");
					finished=beans;
					finishedAdapter=new OutputAdapter(getApplicationContext(), finished);
					finished_listView.setAdapter(finishedAdapter);
				}
			}
		}
	}
	//按钮的监听
	private final class ButtonClickListenner implements OnClickListener{
		public void onClick(View view) {
			switch (view.getId()) {
			case R.id.button_scan://扫描按钮
				if(!scan_state){//false
					try{
						reader.startRead();
					}catch(Exception e){
						e.printStackTrace();
						return;
					}
					//开始扫描
					button_scan.setText("停止");
					//开始扫描
//					scan.startScan();
				}else{
					//停止扫描
//					scan.stopScan();
//					button_scan.setText("扫描分析");
//					button_scan.setClickable(false);
					reader.stopRead();
					button_scan.setText("扫描实物");
					button_scan.setClickable(true);
					
//					AnalysisData analysis=new AnalysisData();
//					exec.execute(analysis);
//					button_scan.setBackgroundResource(R.drawable.btn_back_yellow_normal);
//					button_submit.setBackgroundResource(R.drawable.btn_style_one_normal);
				}
				scan_state=!scan_state;
				break;
			case R.id.button_scan_submit://提交按钮
				if(scan_state){//真这是扫描中
					msg_alert_show("扫描中不能提交，否则数据不可提交");
				}else{
					if(in_plan<1){
					msg_alert_show("无可用数据，请扫描");
					}else{
						sub_alert_show(new String[]{"数量："+in_plan});
//						button_submit.setBackgroundResource(R.drawable.btn_back_yellow_normal);
//						button_scan.setBackgroundResource(R.drawable.btn_style_one_normal);
					}
				}
				break;
			}
		}
	}
	//提交入口
	public void sub_alert_show(String[] items){
		Builder dialog =new Builder(OutPutLibActivity.this);
		dialog.setTitle("提示");
		dialog.setItems(items, null);
		dialog.setPositiveButton("确认",  new DialogInterface.OnClickListener(){
		public void onClick(DialogInterface arg0, int arg1) {
			submitUpLoad();
		}});
		dialog.setNegativeButton("取消", new  DialogInterface.OnClickListener(){
			public void onClick(DialogInterface arg0, int arg1) {
				arg0.cancel();
			}});
		dialog.show();
	}
	//消息提示
	public void msg_alert_show(String msg){
		Builder dialog =new Builder(OutPutLibActivity.this);
		dialog.setTitle("提示");
		dialog.setMessage(msg);
		dialog.setPositiveButton("确定",new DialogInterface.OnClickListener() {
			public void onClick(DialogInterface arg0, int arg1) {
				arg0.cancel();
			}
		});
		dialog.show();
	}
	//停止扫描后批量分析
//	private final class AnalysisData implements Runnable{
//		public void run() {
////			scan_map LinkedHashMap
//			//scan_map扫描数据
//			for(int i=0;i<temp_undeal_list.size();i++){
//				String tab_no=temp_undeal_list.get(i).getTab_no();
//				if(scan_map.get(tab_no)==null){//数据不存在
//					//donothing
//				}else{
//					for(int j = 0;j < undeal_list.size(); j++){
//						if(tab_no.equals(undeal_list.get(j).getTab_no())){
//							undeal_list.get(j).setTab_state("2");
//							in_plans.add(undeal_list.get(j));
//							undeal_list.remove(j);
//							in_plan+=1;
//						}
//					}
//				}
//			}
//			Message msg=new Message();
//			msg.what=ANALYSIS;
//			handler.sendMessage(msg);
//		}
//	}
	//实时更新
	public void updateList(String tagValue){
		for(int i=0;i<temp_undeal_list.size();i++){
			String tab_no=temp_undeal_list.get(i).getTab_no();
			if(tagValue.equals(tab_no)){
				for(int j = 0;j < undeal_list.size(); j++){
					if(tab_no.equals(undeal_list.get(j).getTab_no())){
						Sound.callAlarm(getApplicationContext());//声音提醒
						undeal_list.get(j).setTab_state("2");
						in_plans.add(undeal_list.get(j));
						undeal_list.remove(j);
						in_plan+=1;
					}
				}
			}else{
				//do nothing
			}
		}
		updateView();
	}
	
	//创建访问webservice的请求数据
    protected String xmlRequestCreate(List<InputDownLoadRequest> requests){
    	String xml_request="";
		InputParser  parser=new InputParser(getApplicationContext(),TYPE);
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
			InputStream is = new   ByteArrayInputStream(xml_response.getBytes());
			parser.parse(is);//在这个parse方法里把数据写入数据库
		} catch (Exception e) {
			e.printStackTrace();
		}
	}
	//生成上传的xml
	public String create_UpLoad_xml() throws Exception{
		List<InputUpLoadRequest > requests=new ArrayList<InputUpLoadRequest>();
		InputUpLoadRequest request=new InputUpLoadRequest();
		request.setOptype("2");
		request.setOrgId(LoginRes.getOrgId());
		request.setUserId(LoginRes.getUserId());
		request.setUsername(LoginRes.getUsername());
		String pawnids="";
		Map<String,String> tool=new HashMap<String,String>();//按照任务也就是申请单保存key和值;value为#分割的数据
		// 申请单编号_实物押品RFID编号_押品主键编号_实物押品RFID编号_押品主键编号#1030302_1023023_02312312</pawnids>
		for(int i=0;i<in_plans.size();i++){
			PubInOutBean out=in_plans.get(i);
			String value=tool.get(out.getTask_no());
			if(value==null){
				tool.put(out.getTask_no(),out.getTask_no()+"_"+out.getTab_no()+"_"+out.getYapin_no() );
			}else{
				tool.put(out.getTask_no(), value+"_"+out.getTab_no()+"_"+out.getYapin_no());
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
		return paser.serialize_up(requests,"");
	}
	//错误窗口
	public void ErrorWindow(String info){
		Intent in = new Intent(OutPutLibActivity.this,Alert.class);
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

		alert = new Builder(OutPutLibActivity.this).create();
		alert.show(); 

		alert.getWindow().setLayout(9*width/10, 4*height/5); 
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
		if(scan_state){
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
//				ANIMATION_loadingView)||scan_state){
////			Toast.makeText(getApplicationContext(), INFO_wait, Toast.LENGTH_SHORT).show();
//			if(scan_state){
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
	//rfid的销毁
	@Override
	protected void onDestroy() {
		super.onDestroy();
//		if (rfid != null) {
//			rfid.closeDevice();
//			rfid.stopBindService();
//		}
	}
	//初始化rfid
	private void initRfid() {
//		rfid = RfidClient.getInstance(this);
//		scan=new ScanBase(getApplicationContext(), rfid, handler);
	}
//	private void initReader() {
//		reader = new RfidReader(getApplicationContext(),handler,28,10);
//	}
	// 恢复方法,打开设备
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
	//暂停方法,关闭设备
	@Override
	protected void onPause() {
		super.onPause();
//		if (rfid != null) {
//			rfid.closeDevice();
//			rfid.stopBindService();
//		}
	}
}
