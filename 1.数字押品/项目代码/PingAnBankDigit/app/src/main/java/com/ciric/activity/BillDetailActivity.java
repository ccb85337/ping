package com.ciric.activity;

import org.json.JSONException;
import org.json.JSONObject;
import com.alibaba.fastjson.JSON;
import com.ciric.bean.AccDetailRequest;
import com.ciric.bean.AccountDetail;
import com.ciric.bean.LoginResponse;
import com.ciric.bean.LoginResponseLab;
import com.ciric.bean.bill.BillDetail;
import com.ciric.thread.RequestThreadFour;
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

public class BillDetailActivity extends BaseActivity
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
					BillDetail ad = null;
					showDetail(ad);
				} else if (msg.arg1 == 0)
				{
					BillDetail detail = getAccountDetailObj(msg.obj.toString());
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
		initView();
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
				BillDetailActivity.this.finish();

			}
		});

		BtnSearch.setOnClickListener(new View.OnClickListener()
		{
			public void onClick(View arg0)
			{
				// TODO Auto-generated method stub

				RFIDCODE = Et_rfidcode.getText().toString();
				if (RFIDCODE.length() > 0)
				{
					startLoadingAnimate();
					searchPawns(getSearchReqJson(RFIDCODE),
							"queryBillInfoByRFIDCode", HTTPIP, mHandler,
							DOWNLOAD);
				}
			}
		});
	}

	public void initData()
	{
		mContext = getApplicationContext();
		HTTPIP = preferences.getString("ipPort", "0").toString();
		if (RFIDCODE != null)
		{
			Et_rfidcode.setText(RFIDCODE);
			if (RFIDCODE.length() > 0)
			{
				startLoadingAnimate();
				searchPawns(getSearchReqJson(RFIDCODE),
						"queryBillInfoByRFIDCode", HTTPIP, mHandler, DOWNLOAD);
			}
		}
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
		req.setUsername(login.getUsername());
		return JSON.toJSONString(req);
	}

	public void searchPawns(String data, String method, String ip,
			Handler mHandler, int what)
	{
		RequestThreadFour rtf = new RequestThreadFour("inXml", data,
				"http://com/znwg/server/mobile/MobileService/", method, ip,
				mHandler, what);
		rtf.start();
	}

	public BillDetail getAccountDetailObj(String json)
	{
		BillDetail ad = new BillDetail();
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
				if (!obj.isNull("business_no"))
				{
					ad.setBusiness_no(obj.getString("business_no"));
				}
				if (!obj.isNull("bill_type"))
				{
					ad.setBill_type(obj.getString("bill_type"));
				}
				if (!obj.isNull("handler_time"))
				{
					ad.setHandle_time(obj.getString("handler_time"));
				}
				
				
				if (!obj.isNull("in_time"))
				{
					ad.setIn_time(obj.getString("in_time"));
				}
				if (!obj.isNull("manage_orgno"))
				{
					ad.setManage_orgno(obj.getString("manage_orgno"));
				}
				if (!obj.isNull("bill_no"))
				{
					ad.setBill_no(obj.getString("bill_no"));
				}
				if (!obj.isNull("billout_time"))
				{
					ad.setBillout_time(obj.getString("billout_time"));
				}

				if (!obj.isNull("billout_account"))
				{
					ad.setBillout_account(obj.getString("billout_account"));
				}
				if (!obj.isNull("pay_man"))
				{
					ad.setPay_man(obj.getString("pay_man"));
				}
				if (!obj.isNull("pay_account"))
				{
					ad.setPay_account(obj.getString("pay_account"));
				}
				if (!obj.isNull("pay_account_bank"))
				{
					ad.setPay_account_bank(obj.getString("pay_account_bank"));
				}
				if (!obj.isNull("pay_bank_no"))
				{
					ad.setPay_bank_no(obj.getString("pay_bank_no"));
				}
				if (!obj.isNull("pay_bank_adress"))
				{
					ad.setPay_bank_address(obj.getString("pay_bank_adress"));
				}
				if (!obj.isNull("money"))
				{
					ad.setMoney(obj.getString("money"));
				}
				if (!obj.isNull("acceptor"))
				{
					ad.setAcceptor(obj.getString("acceptor"));
				}
				if (!obj.isNull("acc_no"))
				{
					ad.setAcc_no(obj.getString("acc_no"));
				}
				if (!obj.isNull("payee"))
				{
					ad.setPayee(obj.getString("payee"));
				}
				if (!obj.isNull("payee_carid"))
				{
					ad.setPayee_cardid(obj.getString("payee_carid"));
				}
				if (!obj.isNull("payee_account_bank"))
				{
					ad.setPay_account_bank(obj.getString("payee_account_bank"));
				}
				if (!obj.isNull("billout_person"))
				{
					ad.setBillout_person(obj.getString("billout_person"));
				}
				if (!obj.isNull("bill_sw_state"))
				{
					ad.setBill_sw_state(obj.getString("bill_sw_state"));
				}
				if (!obj.isNull("is_video"))
				{
					ad.setIs_video(obj.getString("is_video"));
				}
				if (!obj.isNull("is_flaw"))
				{
					ad.setIs_flaw(obj.getString("is_flaw"));
				}
				if (!obj.isNull("is_print"))
				{
					ad.setIs_print(obj.getString("is_print"));
				}
				if (!obj.isNull("bq_print_time"))
				{
					ad.setBq_print_time(obj.getString("bq_print_time"));
				}
				if (!obj.isNull("bq_print_man"))
				{
					ad.setBq_print_man(obj.getString("bq_print_man"));
				}
				if (!obj.isNull("barcode"))
				{
					ad.setBarcode(obj.getString("barcode"));
				}
				if (!obj.isNull("position"))
				{
					ad.setPosition(obj.getString("position"));
				}
				if (!obj.isNull("bill_info_id"))
				{
					ad.setBill_info_id(obj.getString("bill_info_id"));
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

	public void showDetail(BillDetail bill)
	{
		if (bill == null)
		{
			String msg = "null";
			TvInfo.setText(msg);
		} else
		{
			String msg = 
					"实物编号："+bill.getRfid_code()+"\r\n"+
					"业务编号："+bill.getBusiness_no()+"\r\n"+
					"票据类型："+bill.getBill_type()+"\r\n"+
					"经办日期："+bill.getHandle_time()+"\r\n"+
					"入库日期："+bill.getIn_time()+"\r\n"+
					"托管机构号："+bill.getManage_orgno()+"\r\n"+
					"票据号："+bill.getBill_no()+"\r\n"+
					"出票日期："+bill.getBillout_time()+"\r\n"+
					"出票人帐号："+bill.getBillout_account()+"\r\n"+
					"付款行："+bill.getPay_man()+"\r\n"+
					"付款人帐号："+bill.getPay_account()+"\r\n"+
					"付款人开户行："+bill.getPay_account_bank()+"\r\n"+
					"付款行行号："+bill.getPay_bank_no()+"\r\n"+
					"付款行地址："+bill.getPay_bank_address()+"\r\n"+
					"金额："+bill.getMoney()+"\r\n"+
					"承兑人："+bill.getAcceptor()+"\r\n"+
					"交易合同号："+bill.getAcc_no()+"\r\n"+
					"收款人："+bill.getPayee()+"\r\n"+
					"收款人帐号："+bill.getPayee_cardid()+"\r\n"+
					"收款人开户行："+bill.getPayee_account_bank()+"\r\n"+
					"出票人名称："+bill.getBillout_person()+"\r\n"+
					"票据实物状态："+bill.getBill_sw_state()+"\r\n";
			TvInfo.setText(msg);
		}
	}

}
