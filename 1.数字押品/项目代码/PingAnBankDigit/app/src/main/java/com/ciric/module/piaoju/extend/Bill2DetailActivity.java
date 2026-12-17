package com.ciric.module.piaoju.extend;

import org.json.JSONException;
import org.json.JSONObject;
import com.alibaba.fastjson.JSON;
import com.ciric.activity.BaseActivity;
import com.ciric.activity.R;
import com.ciric.bean.AccDetailRequest;
import com.ciric.bean.AccountDetail;
import com.ciric.bean.LoginResponse;
import com.ciric.bean.LoginResponseLab;
import com.ciric.thread.RequestThreadFive;
//import com.rscja.team.qcom.deviceapi.L;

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

public class Bill2DetailActivity extends BaseActivity
{
	private String RFIDCODE = "";
	private Context mContext;
	// 等待动画相关
	private RelativeLayout loadingCon;
	private AnimationDrawable loadingAnimation;
	private View DirectInitLoading;
	//
	private String HTTPIP = "10.14.22.211:80";
	private SharedPreferences preferences;
	//
	private EditText Et_rfidcode;
	private TextView TvInfo;
	//
	private Button inShReturnBtn;// 顶部的返回按钮
	private Button BtnSearch;
	private static int DOWNLOAD = 0x7220;
	private Handler mHandler = new Handler()
	{
		@Override
		public void handleMessage(Message msg)
		{
			// TODO Auto-generated method stub
			super.handleMessage(msg);
			if (msg.what == DOWNLOAD)
			{
				stopLoadingAnimate();
				String ret = msg.obj.toString();
				if (ret != null)
				{
					Log.e("请求明细返回", ret);
				}
				if (msg.arg1 == -1)
				{
					Log.e("请求明细发生异常", "请求明细发生异常");
					Toast.makeText(mContext, "请求发生异常", Toast.LENGTH_LONG).show();
					// 测试使用
					Bill2Detail ad = null;
					showDetail(ad);
				} else if (msg.arg1 == 0)
				{
					Bill2Detail detail = getAccountDetailObj(msg.obj.toString());
					if (detail != null)
					{
						showDetail(detail);
					} else
					{

					}
				}
			}
		}
	};

	@Override
	protected void onCreate(Bundle savedInstanceState)
	{
		// TODO Auto-generated method stub
		super.onCreate(savedInstanceState);
		setContentView(R.layout.activity_bill_detail);
		preferences = getSharedPreferences("mySetting", Context.MODE_PRIVATE);
		RFIDCODE = getIntent().getStringExtra("rfidcode");// 从上一个activity传回的数据
		mContext = getApplicationContext();
		HTTPIP = preferences.getString("ipPort", "0").toString();
		initView();
		Et_rfidcode.setText(RFIDCODE);
		initData();
	}

	@Override
	protected void onDestroy()
	{
		// TODO Auto-generated method stub
		super.onDestroy();
		stopLoadingAnimate();
	}

	@Override
	protected void onPause()
	{
		// TODO Auto-generated method stub
		super.onPause();
	}

	@Override
	protected void onResume()
	{
		// TODO Auto-generated method stub
		super.onResume();
		search();
	}

	@Override
	protected void onStart()
	{
		// TODO Auto-generated method stub
		super.onStart();
	}

	@Override
	protected void onStop()
	{
		// TODO Auto-generated method stub
		super.onStop();
	}

	public void initView()
	{
		// 动画相关
		loadingCon = (RelativeLayout) findViewById(R.id.loading_con);
		DirectInitLoading = (View) findViewById(R.id.directsend_loading_view);
		// info
		inShReturnBtn = (Button) findViewById(R.id.inShReturnBtn);// 顶部的返回按钮
		BtnSearch = (Button) findViewById(R.id.BtnSearch);// 顶部的返回按钮
		//
		TvInfo = (TextView) findViewById(R.id.info);
		Et_rfidcode = (EditText) findViewById(R.id.EtRfidCode);

		inShReturnBtn.setOnClickListener(new View.OnClickListener()
		{
			public void onClick(View arg0)
			{
				// TODO Auto-generated method stub
				startLoadingAnimate();
				Bill2DetailActivity.this.finish();

			}
		});

		BtnSearch.setOnClickListener(new View.OnClickListener()
		{
			public void onClick(View arg0)
			{
				// TODO Auto-generated method stub

//				RFIDCODE = Et_rfidcode.getText().toString();
//				if (RFIDCODE.length() > 0)
//				{
//					startLoadingAnimate();
//					searchPawns(getSearchReqJson(RFIDCODE),
//							"queryTicketInfoByRFIDCode", HTTPIP, mHandler,
//							DOWNLOAD);
//				}
				search();
			}
		});
	}

	public void search(){
		RFIDCODE = Et_rfidcode.getText().toString();
		if (RFIDCODE.length() > 0)
		{
			startLoadingAnimate();
			searchPawns(getSearchReqJson(RFIDCODE),
					"queryTicketInfoByRFIDCode", HTTPIP, mHandler,
					DOWNLOAD);
		}
	}
	
	public void initData()
	{
//		if (RFIDCODE != null)
//		{
//			Et_rfidcode.setText(RFIDCODE);
//			if (RFIDCODE.length() > 0)
//			{
//				startLoadingAnimate();
//				searchPawns(getSearchReqJson(RFIDCODE),
//						"queryBillInfoByRFIDCode", HTTPIP, mHandler, DOWNLOAD);
//			}
//		}
	}

	/*******
	 * 加载等待动画
	 */
	public void startLoadingAnimate()
	{
		DirectInitLoading = (View) findViewById(R.id.directsend_loading_view);
		if (loadingCon.getVisibility() == View.GONE)
		{
			loadingCon.setVisibility(View.VISIBLE);
			if (DirectInitLoading.getVisibility() == View.GONE)
			{
				DirectInitLoading.setVisibility(View.VISIBLE);
				loadingAnimation = (AnimationDrawable) DirectInitLoading
						.getBackground();
				loadingAnimation.start();
			} else
			{
				if (loadingAnimation != null)
				{
					loadingAnimation.stop();
					DirectInitLoading.setVisibility(View.GONE);
				}
			}
		} else
		{
			loadingCon.setVisibility(View.GONE);
		}
	}

	/*****
	 * 停止动画
	 */
	public void stopLoadingAnimate()
	{
		if (loadingAnimation != null)
		{
			loadingAnimation.stop();// 数据返回就停止动画
			DirectInitLoading.setVisibility(View.GONE);// 数据返回停止动画后将动画容器隐藏
			loadingCon.setVisibility(View.GONE);// 隐藏动画容器
		}
	}

	public String getSearchReqJson(String rfidcode)
	{
		AccDetailRequest req = new AccDetailRequest();
		LoginResponse login = LoginResponseLab.get(getApplicationContext())
				.getLoginResponse();
		req.setRfidcode(rfidcode);
		req.setUserId(login.getUserId());
		req.setToken(login.getToken());
		req.setUsername(login.getUsername());
		return JSON.toJSONString(req);
	}

	public void searchPawns(String data, String method, String ip,
			Handler mHandler, int what)
	{
		RequestThreadFive rtf = new RequestThreadFive("inXml", data,
				"http://com/znwg/server/mobile/MobileService/", method, ip,
				mHandler, what);
		rtf.start();
	}

	public Bill2Detail getAccountDetailObj(String json)
	{
		Bill2Detail ad = new Bill2Detail();
		JSONObject obj;
		try
		{
			obj = new JSONObject(json);
			String retvalue = obj.getString("retvalue");
			String msg = obj.getString("msg");
			Toast.makeText(mContext, msg, Toast.LENGTH_LONG).show();
			if (retvalue.equals("000"))
			{
				if (!obj.isNull("rfid_code"))
				{
					ad.setRfid_code(obj.getString("rfid_code"));
				}
				if (!obj.isNull("busi_type"))
				{
					ad.setBusi_type(obj.getString("busi_type"));
				}
				if (!obj.isNull("detail_id"))
				{
					ad.setDetail_id(obj.getString("detail_id"));
				}
				if (!obj.isNull("batch_no"))
				{
					ad.setBatch_no(obj.getString("batch_no"));
				}
				
				
				if (!obj.isNull("old_consumer_seq_no"))
				{
					ad.setOld_consumer_seq_no(obj.getString("old_consumer_seq_no"));
				}
				if (!obj.isNull("now_consumer_seq_no"))
				{
					ad.setNow_consumer_seq_no(obj.getString("now_consumer_seq_no"));
				}
				if (!obj.isNull("rgctid"))
				{
					ad.setBill_no(obj.getString("rgctid"));
				}
				if (!obj.isNull("bill_no"))
				{
					ad.setBill_no(obj.getString("bill_no"));
				}

				if (!obj.isNull("bill_type"))
				{
					ad.setBill_type(obj.getString("bill_type"));
				}
				if (!obj.isNull("bill_amount"))
				{
					ad.setBill_amount(obj.getString("bill_amount"));
				}
				if (!obj.isNull("remi_dt"))
				{
					ad.setDue_dt(obj.getString("remi_dt"));
				}
				if (!obj.isNull("due_dt"))
				{
					ad.setDue_dt(obj.getString("due_dt"));
				}
				if (!obj.isNull("acpt_dt"))
				{
					ad.setAcpt_dt(obj.getString("acpt_dt"));
				}
				if (!obj.isNull("remi_name"))
				{
					ad.setRemi_name(obj.getString("remi_name"));
				}
				if (!obj.isNull("remi_acct_no"))
				{
					ad.setRemi_acct_no(obj.getString("remi_acct_no"));
				}
				if (!obj.isNull("remi_bank_no"))
				{
					ad.setRemi_bank_no(obj.getString("remi_bank_no"));
				}
				if (!obj.isNull("remi_bank_name"))
				{
					ad.setRemi_bank_name(obj.getString("remi_bank_name"));
				}
				if (!obj.isNull("payee_name"))
				{
					ad.setPayee_name(obj.getString("payee_name"));
				}
				if (!obj.isNull("payee_acct_no"))
				{
					ad.setPayee_acct_no(obj.getString("payee_acct_no"));
				}
				if (!obj.isNull("payee_bank_no"))
				{
					ad.setPayee_bank_no(obj.getString("payee_bank_no"));
				}
				if (!obj.isNull("payee_bank_name"))
				{
					ad.setPayee_bank_name(obj.getString("payee_bank_name"));
				}
				if (!obj.isNull("acpt_name"))
				{
					ad.setAcpt_name(obj.getString("acpt_name"));
				}
				if (!obj.isNull("acpt_acct_no"))
				{
					ad.setAcpt_acct_no(obj.getString("acpt_acct_no"));
				}
				if (!obj.isNull("deal_user_no"))
				{
					ad.setDeal_user_no(obj.getString("deal_user_no"));
				}
				if (!obj.isNull("auth_user_no"))
				{
					ad.setAuth_user_no(obj.getString("auth_user_no"));
				}
				if (!obj.isNull("acpt_bank_no"))
				{
					ad.setAcpt_bank_no(obj.getString("acpt_bank_no"));
				}
				if (!obj.isNull("acpt_bank_name"))
				{
					ad.setAcpt_bank_name(obj.getString("acpt_bank_name"));
				}
				if (!obj.isNull("chargeup_process"))
				{
					ad.setChargeup_process(obj.getString("chargeup_process"));
				}
				if (!obj.isNull("chargeup_check"))
				{
					ad.setChargeup_check(obj.getString("chargeup_check"));
				}
				if (!obj.isNull("image_no"))
				{
					ad.setImage_no(obj.getString("image_no"));
				}
			} else
			{

				return null;
			}
		} catch (JSONException e)
		{
			// TODO Auto-generated catch block
			e.printStackTrace();
		}
		return ad;
	}

	public void showDetail(Bill2Detail bill)
	{
		if (bill == null)
		{
			String msg = "null";
			TvInfo.setText(msg);
		} else
		{
			String msg = 
					"实物编号："+bill.getRfid_code()+"\r\n"+
					"业务类型："+bill.getBusi_type()+"\r\n"+
					"票据序列ID："+bill.getDetail_id()+"\r\n"+
					"批次编号："+bill.getBatch_no()+"\r\n"+
					"原流水号："+bill.getOld_consumer_seq_no()+"\r\n"+
					"现流水号："+bill.getNow_consumer_seq_no()+"\r\n"+
					"中心票据ID："+bill.getRgctid()+"\r\n"+
					"票据号码："+bill.getBill_no()+"\r\n"+
					"票据类型："+bill.getBill_type()+"\r\n"+
					"票据金额："+bill.getBill_amount()+"\r\n"+
					"出票日期："+bill.getRemi_dt()+"\r\n"+
					"汇票到期日："+bill.getDue_dt()+"\r\n"+
					"承兑日期："+bill.getAcpt_dt()+"\r\n"+
					"出票人名称："+bill.getRemi_name()+"\r\n"+
					"出票人帐号："+bill.getRemi_acct_no()+"\r\n"+
					"出票人开户行行号："+bill.getRemi_bank_no()+"\r\n"+
					"出票人开户行名称："+bill.getRemi_bank_name()+"\r\n"+
					"收款人名称："+bill.getPayee_name()+"\r\n"+
					"收款人帐号："+bill.getPayee_acct_no()+"\r\n"+
					"收款人开户行行号："+bill.getPayee_bank_no()+"\r\n"+
					"收款人开户行名称："+bill.getPayee_bank_name()+"\r\n"+
					"承兑人名称："+bill.getAcpt_name()+"\r\n"+
					"承兑人帐号："+bill.getAcpt_acct_no()+"\r\n"+
					"经办柜员号："+bill.getDeal_user_no()+"\r\n"+
					"复核柜员号："+bill.getAuth_user_no()+"\r\n"+
					"承兑人开户行行号："+bill.getAcpt_bank_no()+"\r\n"+
					"承兑人开户行名称："+bill.getAcpt_bank_name()+"\r\n"+
					"记账经办人UM号："+bill.getChargeup_process()+"\r\n"+
					"记账复核人UM号："+bill.getChargeup_check()+"\r\n"+
					"影像编号："+bill.getImage_no()+"\r\n";
			TvInfo.setText(msg);
		}
	}

}
