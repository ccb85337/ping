/**
 * <p>@author tangjn</p>
 * <p>@date 2016-4-20</p>
 */
package com.ciric.activity;
import org.json.JSONException;
import org.json.JSONObject;
import com.alibaba.fastjson.JSON;
import com.ciric.bean.AccDetailRequest;
import com.ciric.bean.AccountDetail;
import com.ciric.bean.LoginResponse;
import com.ciric.bean.LoginResponseLab;
import com.ciric.bean.VoucherDetail;
import com.ciric.bean.VoucherDetailRequest;
import com.ciric.thread.RequestThreadThree;
import com.ciric.util.InputUtil;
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

public class VoucherDetailActivity extends BaseActivity{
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
	private TextView Tv_pzCode;
	private TextView Tv_pzType;
	private TextView Tv_pzNumber;
	private TextView Tv_pzInTime;
	private TextView Tv_pzStartNumber;
	private TextView Tv_pzEndNumber;
	private TextView Tv_pzName;
	private TextView Tv_pzBoxSize1;
	private TextView Tv_pzBoxSize2;
	private TextView Tv_pzIsPrint;
	private TextView Tv_pzPrinter;
	private TextView Tv_pzPrintTime;
	private TextView Tv_pzIsDestroy;
	private TextView Tv_pzDestroyer;
	private TextView Tv_pzDestroyTime;
	private EditText Et_rfidcode;
	//
	private Button inShReturnBtn;//顶部的返回按钮
	private Button BtnSearch;
	private static int DOWNLOAD=0x7220;
	private Handler mHandler=new Handler(){
		@Override
		public void handleMessage(Message msg) {
			super.handleMessage(msg);
			if(msg.what==DOWNLOAD){
				stopLoadingAnimate();
				String ret = msg.obj.toString();
//				if(ret!=null){
//					Log.e("请求明细返回", ret);
//				}
				if(msg.arg1==-1){
					Toast.makeText(mContext, ret, Toast.LENGTH_LONG).show();
				}else if(msg.arg1==0){
					VoucherDetail detail = getVoucherDetailObj(msg.obj.toString());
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
		super.onCreate(savedInstanceState);
		setContentView(R.layout.activity_voucher_detail);
		preferences 	= 	getSharedPreferences("mySetting",Context.MODE_PRIVATE);
		RFIDCODE		=	getIntent().getStringExtra("rfidcode");//从上一个activity传回的数据
		initView();
		initData();
	}

	@Override
	protected void onDestroy() {
		super.onDestroy();
		stopLoadingAnimate();
	}

	@Override
	protected void onPause() {
		super.onPause();
	}

	@Override
	protected void onResume() {
		super.onResume();
	}

	@Override
	protected void onStart() {
		super.onStart();
	}

	@Override
	protected void onStop() {
		super.onStop();
	}
	
	public void initView(){
		//动画相关
		loadingCon 			= 	(RelativeLayout)findViewById(R.id.loading_con);
		DirectInitLoading 	= 	(View)findViewById(R.id.directsend_loading_view);
		//info
		Tv_pzCode			=	(TextView)findViewById(R.id.pzCode);
		Tv_pzType			=	(TextView)findViewById(R.id.pzType);
		Tv_pzNumber			=	(TextView)findViewById(R.id.pzNumber);
		Tv_pzInTime			=	(TextView)findViewById(R.id.pzInTime);
		Tv_pzStartNumber	=	(TextView)findViewById(R.id.pzStartNo);
		Tv_pzEndNumber		=	(TextView)findViewById(R.id.pzEndNo);
		Tv_pzName			=	(TextView)findViewById(R.id.pzName);
		Tv_pzBoxSize1		=	(TextView)findViewById(R.id.pzBoxSize1);
		Tv_pzBoxSize2		=	(TextView)findViewById(R.id.pzBoxSize2);
		Tv_pzIsPrint		=	(TextView)findViewById(R.id.pzIsPrintTag);
		Tv_pzPrinter		=	(TextView)findViewById(R.id.pzPrinter);
		Tv_pzPrintTime		=	(TextView)findViewById(R.id.pzPrintTime);
		Tv_pzIsDestroy		=	(TextView)findViewById(R.id.pzIsDesytroy);
		Tv_pzDestroyer		=	(TextView)findViewById(R.id.pzDestroyPerson);
		Tv_pzDestroyTime	=	(TextView)findViewById(R.id.pzDestroyTime);
		//
		inShReturnBtn = (Button)findViewById(R.id.inShReturnBtn);//顶部的返回按钮
		BtnSearch = (Button)findViewById(R.id.BtnSearch);//顶部的返回按钮
		//
		Et_rfidcode = (EditText)findViewById(R.id.EtRfidCode);
		
		inShReturnBtn.setOnClickListener(new View.OnClickListener() {
			public void onClick(View arg0) {
				startLoadingAnimate();
				VoucherDetailActivity.this.finish();
				
			}
		});
		
		BtnSearch.setOnClickListener(new View.OnClickListener() {
			public void onClick(View arg0) {
//				hideSoftInput();
				RFIDCODE=Et_rfidcode.getText().toString();
				if(RFIDCODE.length()>0){
					startLoadingAnimate();
					searchPawns(getSearchReqJson(RFIDCODE),"findVoucherInfoByCode",HTTPIP,mHandler,DOWNLOAD);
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
				searchPawns(getSearchReqJson(RFIDCODE),"findVoucherInfoByCode",HTTPIP,mHandler,DOWNLOAD);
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
		VoucherDetailRequest req = new VoucherDetailRequest();
		LoginResponse login = LoginResponseLab.get(getApplicationContext()).getLoginResponse();
		req.setVoucherId(rfidcode);
		req.setOrgId(login.getOrgid());
		return JSON.toJSONString(req);
	}
	
	/**
	 * Search server
	 * <p>@author tangjn</p>
	 * <p>@date 2016-4-22</p>
	 * @param data
	 * @param method
	 * @param ip
	 * @param mHandler
	 * @param what
	 */
	public void searchPawns(String data,String method,String ip,Handler mHandler,int what){
		RequestThreadThree reqcheckplanThread = new RequestThreadThree(
				"inXml",
				data,
				"http://com/znwg/server/mobile/MobileService/",
				method,
				ip,
				mHandler,
				what);
		reqcheckplanThread.start();
	}
	
	/**
	 * Analyse return data and get a VoucherDetail
	 * <p>@author tangjn</p>
	 * <p>@date 2016-4-22</p>
	 * @param json
	 * @return
	 */
	public VoucherDetail getVoucherDetailObj(String json){
		VoucherDetail 	ad 			= 	new VoucherDetail();
		JSONObject obj;
		try {
			obj 			= 	new JSONObject(json);
			String retvalue = 	obj.getString("retvalue");
			//String msg 		= 	obj.getString("msg");
			Toast.makeText(mContext, "返回码:"+retvalue, Toast.LENGTH_SHORT).show();
			if(retvalue.equals("000")){
				if(!obj.isNull("voucher_no")){
					ad.setVoucher_no(obj.getString("voucher_no"));
				}
				if(!obj.isNull("voucherType")){
					ad.setVoucherType(obj.getString("voucherType"));
				}
				if(!obj.isNull("quantity")){
					ad.setQuantity(obj.getString("quantity"));
				}
				if(!obj.isNull("in_date")){
					ad.setIn_date(obj.getString("in_date"));				
				}
				if(!obj.isNull("s_number")){
					ad.setS_number(obj.getString("s_number"));
				}
				if(!obj.isNull("e_number")){
					ad.setE_number(obj.getString("e_number"));
				}
				if(!obj.isNull("voucher_name")){
					ad.setVoucher_name(obj.getString("voucher_name"));
				}
				if(!obj.isNull("lv1_number")){
					ad.setLv1_number(obj.getString("lv1_number"));
				}
				if(!obj.isNull("lv2_number")){
					ad.setLv2_number(obj.getString("lv2_number"));
				}				
				if(!obj.isNull("is_print")){
					ad.setIs_print(obj.getString("is_print"));
				}				
				if(!obj.isNull("print_pre")){
					ad.setPrint_pre(obj.getString("print_pre"));
				}
				if(!obj.isNull("print_time")){
					ad.setPrint_time(obj.getString("print_time"));
				}
				if(!obj.isNull("is_invalid")){
					ad.setIs_invalid(obj.getString("is_invalid"));
				}				
				if(!obj.isNull("invalid_pre")){
					ad.setInvalid_pre(obj.getString("invalid_pre"));
				}
				if(!obj.isNull("invalid_time")){
					ad.setInvalid_time(obj.getString("invalid_time"));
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
	
	/***
	 * Show Detail Infos 
	 * <p>@author tangjn</p>
	 * <p>@date 2016-4-22</p>
	 * @param detail
	 */
	public void showDetail(VoucherDetail detail){
		Tv_pzCode			.setText(detail.getVoucher_no());
		Tv_pzType			.setText(detail.getVoucherType());
		Tv_pzNumber			.setText(detail.getQuantity());
		Tv_pzInTime			.setText(detail.getIn_date());
		Tv_pzStartNumber	.setText(detail.getS_number());
		Tv_pzEndNumber		.setText(detail.getE_number());
		Tv_pzName			.setText(detail.getVoucher_name());
		Tv_pzBoxSize1		.setText(detail.getLv1_number());
		Tv_pzBoxSize2		.setText(detail.getLv2_number());
		Tv_pzIsPrint		.setText(detail.getIs_print());
		Tv_pzPrinter		.setText(detail.getPrint_pre());
		Tv_pzPrintTime		.setText(detail.getPrint_time());
		Tv_pzIsDestroy		.setText(detail.getIs_invalid());
		Tv_pzDestroyer		.setText(detail.getInvalid_pre());
		Tv_pzDestroyTime	.setText(detail.getInvalid_time());
	}
	
	/***
	 * Hide Soft Input panel
	 * <p>@author tangjn</p>
	 * <p>@date 2016-4-22</p>
	 */
	public void hideSoftInput(){
		InputUtil.hideSoftInput(getApplicationContext(), this);
	}
	
}
