package com.ciric.activity;

import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

import com.alibaba.fastjson.JSON;
import com.ciric.bean.AccDetailRequest;
import com.ciric.bean.AccountDetail;
import com.ciric.bean.LoginResponse;
import com.ciric.bean.LoginResponseLab;
import com.ciric.thread.RequestThreadTwo;
import com.ciric.util.StaticUtil;

import android.app.Activity;
import android.content.Context;
import android.content.SharedPreferences;
import android.graphics.drawable.AnimationDrawable;
import android.os.Bundle;
import android.os.Handler;
import android.os.Message;
import android.util.Log;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.RelativeLayout;
import android.widget.TextView;
import android.widget.Toast;

public class AccDetailActivity extends BaseActivity{
	private String RFIDCODE="";
	private Context mContext;
	//等待动画相关
	private RelativeLayout loadingCon;
	private AnimationDrawable loadingAnimation;
	private View DirectInitLoading;	
	//
	private String HTTPIP = "10.14.22.211:80";
	private SharedPreferences preferences;
	//
	private TextView Tv_rfidcode;
	private TextView Tv_clientcode;
	private TextView Tv_acctype;
	private TextView Tv_accno;
	private TextView Tv_natrue;
	private TextView Tv_name;
	private TextView Tv_site;
	private TextView Tv_yjkno;
	private TextView Tv_state;
	private TextView Tv_number;
	private TextView Tv_indate;
	private TextView Tv_position;
	private EditText Et_rfidcode;
	//
	private Button inShReturnBtn;//顶部的返回按钮
	private Button BtnSearch;
	private static int DOWNLOAD=0x7220;
	private Handler mHandler=new Handler(){
		@Override
		public void handleMessage(Message msg) {
			// TODO Auto-generated method stub
			super.handleMessage(msg);
			if(msg.what==DOWNLOAD){
				stopLoadingAnimate();
				String ret = msg.obj.toString();
				if(ret!=null){
					Log.e("请求明细返回", ret);
				}
				if(msg.arg1==-1){
					Log.e("请求明细发生异常", "请求明细发生异常");
					Toast.makeText(mContext, "请求发生异常", Toast.LENGTH_LONG).show();
					//测试使用
					AccountDetail ad = new AccountDetail();
					ad.setAcc_name("李飞恒");
					ad.setAcc_nature("一般");
					ad.setAcc_no("1001110328");
					ad.setAcc_type("对公账户");
					ad.setAccept_site("桂庙网点");
					ad.setClient_code("09112");
					ad.setData_num("4");
					ad.setIn_date("2014-09-09 12:32:23");
					ad.setPosition("090101");
					ad.setRfid_code("30294827562859302919294");
					ad.setSeal_card_no("249102940920102040201020");
					ad.setState("在库");
					showDetail(ad);
				}else if(msg.arg1==0){
					AccountDetail detail = getAccountDetailObj(msg.obj.toString());
					if(detail!=null){
						showDetail(detail);
					}else{
						
					}
				}
			}
		}	
	};
	@Override
	protected void onCreate(Bundle savedInstanceState) {
		// TODO Auto-generated method stub
		super.onCreate(savedInstanceState);
		setContentView(R.layout.activity_account_detail);
		preferences 	= 	getSharedPreferences("mySetting",Context.MODE_PRIVATE);
		RFIDCODE		=	getIntent().getStringExtra("rfidcode");//从上一个activity传回的数据
		initView();
		initData();
	}

	@Override
	protected void onDestroy() {
		// TODO Auto-generated method stub
		super.onDestroy();
		stopLoadingAnimate();
	}

	@Override
	protected void onPause() {
		// TODO Auto-generated method stub
		super.onPause();
	}

	@Override
	protected void onResume() {
		// TODO Auto-generated method stub
		super.onResume();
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
		//动画相关
		loadingCon 			= 	(RelativeLayout)findViewById(R.id.loading_con);
		DirectInitLoading 	= 	(View)findViewById(R.id.directsend_loading_view);
		//info
		Tv_rfidcode			=	(TextView)findViewById(R.id.TvRfidCode);
		Tv_clientcode		=	(TextView)findViewById(R.id.TvClientCode);
		Tv_acctype			=	(TextView)findViewById(R.id.TvAccType);
		Tv_accno			=	(TextView)findViewById(R.id.TvAccountNo);
		Tv_natrue			=	(TextView)findViewById(R.id.TvNatrue);
		Tv_name				=	(TextView)findViewById(R.id.TvAccName);
		Tv_site				=	(TextView)findViewById(R.id.TvSite);
		Tv_yjkno			=	(TextView)findViewById(R.id.TvYJKNo);
		Tv_state			=	(TextView)findViewById(R.id.TvState);
		Tv_number			=	(TextView)findViewById(R.id.TvNumber);
		Tv_indate			=	(TextView)findViewById(R.id.TvInDate);
		Tv_position			=	(TextView)findViewById(R.id.TvPosition);
		//
		inShReturnBtn = (Button)findViewById(R.id.inShReturnBtn);//顶部的返回按钮
		BtnSearch = (Button)findViewById(R.id.BtnSearch);//顶部的返回按钮
		//
		Et_rfidcode = (EditText)findViewById(R.id.EtRfidCode);
		
		inShReturnBtn.setOnClickListener(new View.OnClickListener() {
			public void onClick(View arg0) {
				// TODO Auto-generated method stub
				startLoadingAnimate();
				AccDetailActivity.this.finish();
				
			}
		});
		
		BtnSearch.setOnClickListener(new View.OnClickListener() {
			public void onClick(View arg0) {
				// TODO Auto-generated method stub
				
				RFIDCODE=Et_rfidcode.getText().toString();
				if(RFIDCODE.length()>0){
					startLoadingAnimate();
					searchPawns(getSearchReqJson(RFIDCODE),"getGoodsInfoByRFIDCode",HTTPIP,mHandler,DOWNLOAD);
				}
			}
		});
	}
	public void initData(){
		mContext = getApplicationContext();
		HTTPIP = preferences.getString("ipPort", "0").toString();
		if(RFIDCODE!=null){
			Et_rfidcode.setText(RFIDCODE);
			if(RFIDCODE.length()>0){
				startLoadingAnimate();
				searchPawns(getSearchReqJson(RFIDCODE),"getGoodsInfoByRFIDCode",HTTPIP,mHandler,DOWNLOAD);
			}
		}
	}
	
	/*******
	 * 加载等待动画
	 */
	public void startLoadingAnimate(){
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
	
	/*****
	 * 停止动画
	 */
	public void stopLoadingAnimate(){
		if(loadingAnimation!=null){
			loadingAnimation.stop();//数据返回就停止动画
			DirectInitLoading.setVisibility(View.GONE);//数据返回停止动画后将动画容器隐藏
			loadingCon.setVisibility(View.GONE);//隐藏动画容器
		}
	}
	
	public String getSearchReqJson(String rfidcode){
		AccDetailRequest req = new AccDetailRequest();
		LoginResponse login = LoginResponseLab.get(getApplicationContext()).getLoginResponse();
		req.setRfidcode(rfidcode);
		req.setUserid(login.getUserid());
		req.setUsername(login.getUsername());
		return JSON.toJSONString(req);
	}
	public void searchPawns(String data,String method,String ip,Handler mHandler,int what){
		RequestThreadTwo reqcheckplanThread = new RequestThreadTwo(
				"inXml",
				data,
				"http://com/znwg/server/mobile/MobileService/",
				method,
				ip,
				mHandler,
				what);
		reqcheckplanThread.start();
	}
	
	public AccountDetail getAccountDetailObj(String json){
		AccountDetail 	ad 			= 	new AccountDetail();
		JSONObject obj;
		try {
			obj 			= 	new JSONObject(json);
			String retvalue = 	obj.getString("retvalue");
			String msg 		= 	obj.getString("msg");
			Toast.makeText(mContext, msg, Toast.LENGTH_LONG).show();
			if(retvalue.equals("000")){
				if(!obj.isNull("acc_name")){
					ad.setAcc_name(obj.getString("acc_name"));
				}
				if(!obj.isNull("acc_natrue")){
					ad.setAcc_nature(obj.getString("acc_natrue"));
				}
				if(!obj.isNull("acc_no")){
					ad.setAcc_no(obj.getString("acc_no"));
				}
				if(!obj.isNull("acc_type")){
					ad.setAcc_type(obj.getString("acc_type"));				
				}
				if(!obj.isNull("accept_site")){
					ad.setAccept_site(obj.getString("accept_site"));
				}
				if(!obj.isNull("client_code")){
					ad.setClient_code(obj.getString("client_code"));
				}
				if(!obj.isNull("data_num")){
					ad.setData_num(obj.getString("data_num"));
				}
				if(!obj.isNull("in_date")){
					ad.setIn_date(obj.getString("in_date"));
				}
				if(!obj.isNull("position")){
					ad.setPosition(obj.getString("position"));
				}				
				if(!obj.isNull("rfid_code")){
					ad.setRfid_code(obj.getString("rfid_code"));
				}				
				if(!obj.isNull("seal_card_no")){
					ad.setSeal_card_no(obj.getString("seal_card_no"));
				}
				if(!obj.isNull("state")){
					ad.setState(obj.getString("state"));
				}
								
			}else{
				
				return null;
			}
		} catch (JSONException e) {
			// TODO Auto-generated catch block
			e.printStackTrace();
		}
		return ad;
	}
	
	public void showDetail(AccountDetail detail){
		Tv_rfidcode			.setText(detail.getRfid_code());	
		Tv_clientcode		.setText(detail.getClient_code());	
		Tv_acctype			.setText(detail.getAcc_type());	
		Tv_accno			.setText(detail.getAcc_no());	
		Tv_natrue			.setText(detail.getAcc_nature());	
		Tv_name				.setText(detail.getAcc_name());	
		Tv_site				.setText(detail.getAccept_site());	
		Tv_yjkno			.setText(detail.getSeal_card_no());	
		Tv_state			.setText(detail.getState());	
		Tv_number			.setText(detail.getData_num());	
		Tv_indate			.setText(detail.getIn_date());	
		Tv_position			.setText(detail.getPosition());
	}
	
}
