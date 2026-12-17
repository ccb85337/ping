/**
 * 
 */
package com.ciric.module.publicloan;
import org.json.JSONException;
import org.json.JSONObject;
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
import com.alibaba.fastjson.JSON;
import com.ciric.activity.BaseActivity;
import com.ciric.activity.R;
import com.ciric.bean.LoginResponse;
import com.ciric.bean.LoginResponseLab;
import com.ciric.thread.RequestThreadSix;
import com.szcatic.common.LoadingAnimationManager;
/**
 * <p>@author tangjn</p>
 * <p>@date 2017-6-29</p>
 */
public class PLSearchActivity extends BaseActivity
{
	private String RFIDCODE = "";
	private Context mContext;
	// loading animate:background
	private RelativeLayout layout;
	// loading animate:drawable
	private AnimationDrawable animater;
	// loading animate:view
	private View view;
	// loading animate:textview
	private TextView textView;
	//
	private LoadingAnimationManager lam;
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
	private String moduleType;
	private Handler mHandler = new Handler()
	{
		@Override
		public void handleMessage(Message msg)
		{
			// TODO Auto-generated method stub
			super.handleMessage(msg);
			if (msg.what == DOWNLOAD)
			{
				if(lam.isLoadingShowing())
				{
					lam.stopLoading();
				}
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
					PLDetailBean ad = null;
					showDetail(ad);
				} else if (msg.arg1 == 0)
				{
					PLDetailBean detail = getBean(msg.obj.toString());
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
		setContentView(R.layout.activity_publicloan_detail);
		preferences = getSharedPreferences("mySetting", Context.MODE_PRIVATE);
		RFIDCODE = getIntent().getStringExtra("rfidcode");// 从上一个activity传回的数据
		moduleType = getIntent().getStringExtra("moduleType");
		mContext = getApplicationContext();
		HTTPIP = preferences.getString("ipPort", "0").toString();
		initView();
		initLoadinAnimte();
		Et_rfidcode.setText(RFIDCODE);
		initData();
	}

	public void initLoadinAnimte()
	{
		layout = (RelativeLayout) findViewById(R.id.loading_con);
		view = (View) findViewById(R.id.directsend_loading_view);
		animater = (AnimationDrawable) view.getBackground();
		textView = (TextView) findViewById(R.id.msg);
	}
	@Override
	protected void onDestroy()
	{
		// TODO Auto-generated method stub
		super.onDestroy();
		if(lam.isLoadingShowing())
		{
			lam.stopLoading();
		}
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
		inShReturnBtn = (Button) findViewById(R.id.inShReturnBtn);// 顶部的返回按钮
		BtnSearch = (Button) findViewById(R.id.BtnSearch);// 顶部的返回按钮
		TvInfo = (TextView) findViewById(R.id.info);
		Et_rfidcode = (EditText) findViewById(R.id.EtRfidCode);
		inShReturnBtn.setOnClickListener(new View.OnClickListener()
		{
			public void onClick(View arg0)
			{
				// TODO Auto-generated method stub
				lam.startLoading("请稍等");
				PLSearchActivity.this.finish();
			}
		});

		BtnSearch.setOnClickListener(new View.OnClickListener()
		{
			public void onClick(View arg0)
			{
				// TODO Auto-generated method stub
				search();
			}
		});
	}

	public void search(){
		RFIDCODE = Et_rfidcode.getText().toString();
		if (RFIDCODE.length() > 0)
		{
			if(lam.isLoadingShowing())
			{
				lam.stopLoading();
			}
			searchPawns(getSearchReqJson(RFIDCODE),
					"queryTicketInfoByRFIDCode", HTTPIP, mHandler,
					DOWNLOAD);
		}
	}
	
	public void initData()
	{
		lam = new LoadingAnimationManager(layout, animater, view, textView);
	}

	public String getSearchReqJson(String rfidcode)
	{
		PLDetailRequestBean req = new PLDetailRequestBean();
		LoginResponse login = LoginResponseLab.get(getApplicationContext())
				.getLoginResponse();
		req.setRfidCode(rfidcode);
		req.setUserId(login.getUserId());
		req.setToken(login.getToken());
		req.setUserName(login.getUsername());
		req.setModuleType(moduleType);
		return JSON.toJSONString(req);
	}

	public void searchPawns(String data, String method, String ip,
			Handler mHandler, int what)
	{
		RequestThreadSix rtf = new RequestThreadSix("inXml", data,
				"http://com/znwg/server/mobile/MobileService/", method, ip,
				mHandler, what);
		rtf.start();
	}

	public PLDetailBean getBean(String json)
	{
		PLDetailBean ad = new PLDetailBean();
		JSONObject obj;
		try
		{
			obj = new JSONObject(json);
			String retvalue = obj.getString("retvalue");
			String msg = obj.getString("msg");
			Toast.makeText(mContext, msg, Toast.LENGTH_SHORT).show();
			if (retvalue.equals("000"))
			{
//				if (!obj.isNull("rfidCode"))
//				{
//					ad.setRfidCode(obj.getString("rfidCode"));
//				}
				ad.setRfidCode(Et_rfidcode.getText().toString());
				if (!obj.isNull("mortgageType"))
				{
					ad.setMortgageType(obj.getString("mortgageType"));
				}
				//权证数量
				if (!obj.isNull("proveNum"))
				{
					ad.setProveNum(obj.getString("proveNum"));
				}
				//权证编号
				if (!obj.isNull("proveNo"))
				{
					ad.setProveNo(obj.getString("proveNo"));
				}
				//权证封包编号
				if (!obj.isNull("closeBagId"))
				{
					ad.setCloseBagId(obj.getString("closeBagId"));
				}
				//抵押/出质人名称
				if (!obj.isNull("ownerName"))
				{
					ad.setOwnerName(obj.getString("ownerName"));
				}
				//押品编号
				if (!obj.isNull("mortgageCode"))
				{
					ad.setMortgageCode(obj.getString("mortgageCode"));
				}
				//权证类型
				if (!obj.isNull("proveType"))
				{
					ad.setProveType(obj.getString("proveType"));
				}
				//隔栏位
				if (!obj.isNull("partsition"))
				{
					ad.setPartsition(obj.getString("partsition"));
				}
				if (!obj.isNull("contractCode"))
				{
					ad.setContractCode(obj.getString("contractCode"));
				}
				if (!obj.isNull("contractMoney"))
				{
					ad.setContractMoney(obj.getString("contractMoney"));
				}

				if (!obj.isNull("certId"))
				{
					ad.setCertId(obj.getString("certId"));
				}
				if (!obj.isNull("guarantyCurrency"))
				{
					ad.setGuarantycurrency(obj.getString("guarantyCurrency"));
				}
				if (!obj.isNull("confirmValue"))
				{
					ad.setConfirmValue(obj.getString("confirmValue"));
				}
				if (!obj.isNull("storeCode"))
				{
					ad.setStoreCode(obj.getString("storeCode"));
				}
				if (!obj.isNull("imageNo"))
				{
					ad.setImageNo(obj.getString("imageNo"));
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

	public void showDetail(PLDetailBean db)
	{
		if (db == null)
		{
			String msg = "null";
			TvInfo.setText(msg);
		} else
		{
			String msg;
			if (db.getProveNum() != null){
				if (db.getProveNum().equals("1")){
					if (moduleType.equals("2") || moduleType.equals("3")){
						msg =
								"实物编号："+db.getRfidCode()+"\r\n"+
										"权证数量："+db.getProveNum()+"\r\n"+
										"权证编号："+db.getProveNo()+"\r\n"+
										"统一押品编号："+db.getMortgageCode()+"\r\n"+
										"封包编号："+db.getCloseBagId()+"\r\n"+
										"权证类型："+db.getProveType()+"\r\n"+
										"权属人："+db.getOwnerName()+"\r\n"+"";
					}else {
						msg =
								"实物编号："+db.getRfidCode()+"\r\n"+
										"权证数量："+db.getProveNum()+"\r\n"+
										"权证编号："+db.getProveNo()+"\r\n"+
										"统一押品编号："+db.getMortgageCode()+"\r\n"+
										"封包编号："+db.getCloseBagId()+"\r\n"+
										"权证类型："+db.getProveType()+"\r\n"+
										"抵押/出质人名称："+db.getOwnerName()+"\r\n"+"";
					}

				}else {
					if (moduleType.equals("2") || moduleType.equals("3")){
						msg =
								"实物编号："+db.getRfidCode()+"\r\n"+
										"权证数量："+db.getProveNum()+"\r\n"+
										"权证编号："+db.getProveNo()+"\r\n"+
										"统一押品编号："+db.getMortgageCode()+"\r\n"+
										"封包编号："+db.getCloseBagId()+"\r\n"+
										"权属人："+db.getOwnerName()+"\r\n"+"";
					}else {
						msg =
								"实物编号："+db.getRfidCode()+"\r\n"+
										"权证数量："+db.getProveNum()+"\r\n"+
										"权证编号："+db.getProveNo()+"\r\n"+
										"统一押品编号："+db.getMortgageCode()+"\r\n"+
										"封包编号："+db.getCloseBagId()+"\r\n"+
										"抵押/出质人名称："+db.getOwnerName()+"\r\n"+"";
					}

				}
				TvInfo.setText(msg);
			}else {
				Toast.makeText(mContext, "查不到此实物RFID编号", Toast.LENGTH_LONG).show();
			}

//			String msg =
//					"实物编号："+db.getRfidCode()+"\r\n"+
//					"押品类型："+db.getMortgageType()+"\r\n"+
//					"押品编号："+db.getMortgageCode()+"\r\n"+
//					"合同编号："+db.getContractCode()+"\r\n"+
//					"合同金额："+db.getContractMoney()+"\r\n"+
//					"抵押/出质人名称："+db.getOwnerName()+"\r\n"+
//					"抵押/出质人证件号码："+db.getCertId()+"\r\n"+
//					"币种："+db.getGuarantycurrency()+"\r\n"+
//					"我行认定价值："+db.getConfirmValue()+"\r\n"+
//					"仓位编号："+db.getStoreCode()+"\r\n"+
//					"影像编号："+db.getImageNo()+"\r\n"+"";
		}
	}
}
