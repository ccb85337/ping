/**
 * 
 */
package com.ciric.module.piaoju.extend;

import java.io.InputStream;
import java.util.ArrayList;
import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;
import com.alibaba.fastjson.JSON;
import com.ciric.activity.BaseActivity;
import com.ciric.activity.BillFinishActivity;
import com.ciric.activity.R;
import com.ciric.adapter.AccApplyListAdapter;
import com.ciric.bean.AccTaskRequest;
import com.ciric.bean.Account;
import com.ciric.bean.Apply;
import com.ciric.bean.LoginResponse;
import com.ciric.bean.LoginResponseLab;
import com.ciric.db.DBFactory;
import com.ciric.thread.RequestThreadFive;
import com.ciric.util.CommonUtil;
import com.ciric.util.InventoryUtil;
import com.ciric.util.StaticUtil;
import com.ciric.util.Tools;
import android.app.Activity;
import android.app.AlertDialog;
import android.content.Context;
import android.content.DialogInterface;
import android.content.Intent;
import android.content.SharedPreferences;
import android.graphics.drawable.AnimationDrawable;
import android.os.Bundle;
import android.os.Handler;
import android.os.Message;
import android.util.Log;
import android.view.KeyEvent;
import android.view.View;
import android.widget.AdapterView;
import android.widget.Button;
import android.widget.ListView;
import android.widget.RelativeLayout;
import android.widget.TextView;
import android.widget.Toast;
import android.widget.AdapterView.OnItemClickListener;

public class Bill2ApplyListActivity extends BaseActivity {
	private TextView TvTitle;
	private TextView TvInfo;
	private ListView LvApplyList;
	private Button BtnBack;
	/***
	 * 资料类型
	 */
	private String PAWNTYPE = "";
	/****
	 * 操作类型（出库、入库...）
	 */
	private String OPTYPE = "";
	/***
	 * 申请单编号
	 */
	private String applyid;
	private String HTTPIP = "10.14.22.211:80";
	private SharedPreferences preferences;
	private Context mContext;
	private static int TASKDOWNLOAD = 0x2201;
	private static int TASKTODB = 0x2202;
	private static int TASKFROMDB = 0x2203;
	private static int CLOSESINGNAL = 0x2207;
	private AccApplyListAdapter aaAdapter;
	private ArrayList<Apply> applylist = new ArrayList<Apply>();
	private DBFactory dbFactory;

	// 等待动画相关
	private RelativeLayout loadingCon;
	private AnimationDrawable loadingAnimation;
	private View DirectInitLoading;
	private Handler mHandler = new Handler() {
		@Override
		public void handleMessage(Message msg) {
			// TODO Auto-generated method stub
			super.handleMessage(msg);
			/*****
			 * 处理下载的任务数据
			 */
			if (msg.what == TASKDOWNLOAD) {
				String ret = msg.obj.toString();
				Log.e("ret", ret);
				Tools.writeLog(mContext, "[optype:" + OPTYPE + "][pawntype:"
						+ PAWNTYPE + "]手持机下载数据:" + ret + "\r\n");
				if (msg.arg1 == -1) {
					stopLoadingAnimate();
					mHandler.sendEmptyMessage(TASKFROMDB);
					// if(OPTYPE.equals("01")){
					// InputStream inputStream =
					// getResources().openRawResource(R.raw.bill2intest);
					// String test_xml = InventoryUtil.getString(inputStream);
					// ret = test_xml;
					// }else if(OPTYPE.equals("02")){
					// InputStream inputStream =
					// getResources().openRawResource(R.raw.bill2outtest);
					// String test_xml = InventoryUtil.getString(inputStream);
					// ret = test_xml;
					// }
					// Message mymsg = new Message();
					// mymsg.what = TASKTODB;
					// mymsg.obj = ret;
					// mHandler.sendMessage(mymsg);
				} else {
					JSONObject obj;
					String retvalue = null;
					String warnmsg = null;
					// 获取返回信息
					try {
						obj = new JSONObject(ret);
						retvalue = obj.getString("retvalue");
						warnmsg = obj.getString("msg");
					} catch (JSONException e) {
						// TODO Auto-generated catch block
						e.printStackTrace();
					}
					// 返回000是正常，其他是异常信息
					if (retvalue.equals("000")) {
						// 正常情况
						Message mymsg = new Message();
						mymsg.what = TASKTODB;
						mymsg.obj = ret;
						mHandler.sendMessage(mymsg);
					} else {
						stopLoadingAnimate();
						Toast.makeText(mContext, warnmsg, Toast.LENGTH_LONG)
								.show();
					}
				}

			}
			/****
			 * 将数据进行处理并将数据保存到数据库中
			 */
			else if (msg.what == TASKTODB) {
				Log.e("任务完毕", "任务完毕");
				String ret = msg.obj.toString();
				Log.e("tasktodb ret", ret);
				if (OPTYPE.equals(StaticUtil.ACCDESTROY)) {
					// DesApplysToThread des = new
					// DesApplysToThread(mHandler,TASKFROMDB,dbFactory,ret);
					// des.start();
				} else {
					ApplysToThread applysToDBThread = new ApplysToThread(
							mHandler, TASKFROMDB, dbFactory, ret);
					applysToDBThread.start();
				}
			}
			/*****
			 * 从数据库中获取数据
			 */
			else if (msg.what == TASKFROMDB) {
				getDownDataFromDB();
				stopLoadingAnimate();
			}
			/****
			 * 关闭信号
			 */
			else if (msg.what == CLOSESINGNAL) {
				Bill2ApplyListActivity.this.finish();
			}
		}
	};

	@Override
	protected void onCreate(Bundle savedInstanceState) {
		// TODO Auto-generated method stub
		super.onCreate(savedInstanceState);
		setContentView(R.layout.activity_bill2_applylist);
		PAWNTYPE = getIntent().getStringExtra("type");
		OPTYPE = getIntent().getStringExtra("optype");
		Log.e("PAWNTYPE", PAWNTYPE);
		Log.e("OPTYPE", OPTYPE);
		preferences = getSharedPreferences("mySetting", Context.MODE_PRIVATE);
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
	protected void onStop() {
		// TODO Auto-generated method stub
		super.onStop();
		stopLoadingAnimate();
	}

	@Override
	protected void onResume() {
		// TODO Auto-generated method stub
		super.onResume();
		// initData();
		getDownDataFromDB();

	}

	@Override
	protected void onStart() {
		// TODO Auto-generated method stub
		super.onStart();
	}

	public void initView() {
		TvTitle = (TextView) findViewById(R.id.inputTitle);
		TvInfo = (TextView) findViewById(R.id.TVApplyInfo);
		LvApplyList = (ListView) findViewById(R.id.LvApplyList);
		BtnBack = (Button) findViewById(R.id.inShReturnBtn);

		LvApplyList.setClickable(true);
		LvApplyList.setOnItemClickListener(new OnItemClickListener() {
			public void onItemClick(AdapterView<?> arg0, View arg1, int arg2,
					long arg3) {
				Log.e("clicked", "clicked");

				Apply apply = (Apply) LvApplyList.getItemAtPosition(arg2);
				// Toast.makeText(mContext,apply.getApplyId(),1000).show();

				Log.e("applyid", apply.getApplyId());
				Log.e("optype", OPTYPE);
				Log.e("type", PAWNTYPE);
				/****
				 * 如果已经提交成功，将跳转到完成明细界面
				 * 
				 */
				if (apply.getApplyState().equals("1")) {
					Intent fi = new Intent(Bill2ApplyListActivity.this,
							BillFinishActivity.class);
					fi.putExtra("applyid", apply.getApplyId());
					fi.putExtra("optype", OPTYPE);
					fi.putExtra("type", PAWNTYPE);
					startActivity(fi);
					return;
				}

				startLoadingAnimate();

				if (OPTYPE.equals(StaticUtil.OPTYPEBILLINPUT)
						|| OPTYPE.equals(StaticUtil.OPTYPEBILLADD)) {
					Intent in = new Intent(Bill2ApplyListActivity.this,
							Bill2InActivity.class);
					in.putExtra("applyid", apply.getApplyId());
					in.putExtra("optype", OPTYPE);
					in.putExtra("type", PAWNTYPE);
					startActivity(in);
				} else if (OPTYPE.equals(StaticUtil.OPTYPEBILLOUT)) {
					Intent out = new Intent(Bill2ApplyListActivity.this,
							Bill2OutActivity.class);
					out.putExtra("applyid", apply.getApplyId());
					out.putExtra("optype", OPTYPE);
					out.putExtra("type", PAWNTYPE);
					startActivity(out);
				}
			}
		});

		BtnBack.setOnClickListener(new View.OnClickListener() {
			public void onClick(View arg0) {
				startLoadingAnimate();
				ExitThread et = new ExitThread(mHandler, CLOSESINGNAL);
				et.start();
			}
		});

	}

	public void initData() {
		loadingCon = (RelativeLayout) findViewById(R.id.loading_con);
		startLoadingAnimate();
		// 获取上下文对象
		mContext = getApplicationContext();
		// 获取IP地址
		HTTPIP = preferences.getString("ipPort", "rsb.pingan.com.cn").toString();
		// 任务
		requestTask(HTTPIP, getRequestData(OPTYPE), "ticketTaskDownLoad",
				TASKDOWNLOAD);
		// 绑定数据
		aaAdapter = new AccApplyListAdapter(getApplicationContext(), applylist);
		LvApplyList.setAdapter(aaAdapter);// 绑定适配器
		aaAdapter.notifyDataSetChanged();
		// 数据库
		dbFactory = new DBFactory(mContext);
		//
		setTitle(OPTYPE, PAWNTYPE);

	}

	public void requestTask(String ip, String data, String method, int what) {
		RequestThreadFive reqcheckplanThread = new RequestThreadFive("inXml",
				data, "http://com/znwg/server/mobile/MobileService/", method,
				ip, mHandler, what);
		reqcheckplanThread.start();
	}

	/***
	 * 从数据库中获取数据
	 */
	public void getDownDataFromDB() {
		applylist = dbFactory.getApplyList(OPTYPE, PAWNTYPE);
		Log.e("LIST", JSON.toJSONString(applylist));
		Tools.writeLog(mContext, "[optype:" + OPTYPE + "][pawntype:" + PAWNTYPE
				+ "]申请单列表数据库获取数据:" + JSON.toJSONString(applylist) + "\r\n");
		// 默认显示未完成的
		aaAdapter = new AccApplyListAdapter(getApplicationContext(), applylist);
		LvApplyList.setAdapter(aaAdapter);// 绑定适配器
		aaAdapter.notifyDataSetChanged();

		CommonUtil.sortApplyList(getApplicationContext(), LvApplyList,
				aaAdapter, applylist, true);
	}

	/*******
	 * 加载等待动画
	 */
	public void startLoadingAnimate() {
		DirectInitLoading = (View) findViewById(R.id.directsend_loading_view);
		if (loadingCon.getVisibility() == View.GONE) {
			loadingCon.setVisibility(View.VISIBLE);
			if (DirectInitLoading.getVisibility() == View.GONE) {
				DirectInitLoading.setVisibility(View.VISIBLE);
				loadingAnimation = (AnimationDrawable) DirectInitLoading
						.getBackground();
				loadingAnimation.start();
			} else {
				if (loadingAnimation != null) {
					loadingAnimation.stop();
					DirectInitLoading.setVisibility(View.GONE);
				}
			}
		} else {
			loadingCon.setVisibility(View.GONE);
		}
	}

	/*****
	 * 停止动画
	 */
	public void stopLoadingAnimate() {
		if (loadingAnimation != null) {
			loadingAnimation.stop();// 数据返回就停止动画
			DirectInitLoading.setVisibility(View.GONE);// 数据返回停止动画后将动画容器隐藏
			loadingCon.setVisibility(View.GONE);// 隐藏动画容器
		}
	}

	/********
	 * 组织请求数据
	 * 
	 * @param type
	 * @return
	 */
	public String getRequestData(String type) {
		String data = null;
		AccTaskRequest req = new AccTaskRequest();
		LoginResponse login = LoginResponseLab.get(getApplicationContext())
				.getLoginResponse();
		req.setOrgId(login.getOrgId());
		req.setUserId(login.getUserId());
		req.setUsername(login.getUsername());
		req.setOptype(type);
		data = JSON.toJSONStringWithDateFormat(req, "yyyy-MM-dd HH:mm:ss");
		if (data != null) {
			Log.e("json", data);
			Tools.writeLog(mContext, "[optype:" + OPTYPE + "][pawntype:"
					+ PAWNTYPE + "]请求下载数据:" + JSON.toJSONString(data) + "\r\n");
		}
		return data;
	}

	public void setTitle(String optype, String pawntype) {
		String title_type = "";
		if (optype.equals(StaticUtil.OPTYPEBILLADD)) {
			title_type = StaticUtil.OPTYPEBILLADD_NAME;
		} else if (optype.equals(StaticUtil.OPTYPEBILLINPUT)) {
			title_type = StaticUtil.OPTYPEBILLINPUT_NAME;
		} else if (optype.equals(StaticUtil.OPTYPEBILLOUT)) {
			title_type = StaticUtil.OPTYPEBILLOUT_NAME;
		}
		TvInfo.setText(pawntype + " > " + title_type);
	}

	/*****
	 * 解析数据并保存数据到数据库中
	 * 
	 * @author Administrator
	 * 
	 */
	class ApplysToThread extends Thread {
		private Handler mHandler = null;
		private DBFactory dbFactory = null;
		private int what = 0;
		private String json;

		public ApplysToThread(Handler mHandler, int what, DBFactory dbFactory,
				String json) {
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
			ArrayList<Account> acc_list = new ArrayList<Account>();
			try {
				JSONObject obj = new JSONObject(json);
				String retvalue = obj.getString("retvalue");
				String msg = obj.getString("msg");
				String tran_time = obj.getString("trantime");
				JSONArray applys = obj.getJSONArray("applys");
				if (applys.length() > 0) {
					for (int i = 0; i < applys.length(); i++) {
						JSONObject objApply = applys.getJSONObject(i);
						String apply_id = objApply.getString("apply_id");
						String apply_type = objApply.getString("apply_type");
						String rfid_code = objApply.getString("rfid_code");
						String bill_no = objApply.getString("bill_no");// 票据号
						String bill_type = objApply.getString("bill_type");// 票据类型
						String money = objApply.getString("money");// 票面金额
						String type = StaticUtil.ACCOUNTTYPE_PJ2;
						if (!dbFactory.isExistAccountTask(apply_id, rfid_code,
								apply_type)) {
							dbFactory.downloadAccountToDB(apply_id, apply_type,
									rfid_code, money, bill_no, bill_type,
									tran_time, "待处理", type, "0");
						}

					}
				} else {
					Log.e("error", "集合为空");
				}

				Log.e("retvalue", retvalue);
				Log.e("msg", msg);
				Log.e("tran_time", tran_time);
				Log.e("applys", applys.toString());
				// dbFactory.downloadAccountToDB();
				mHandler.sendEmptyMessage(what);
			} catch (Exception e) {
				e.printStackTrace();
				mHandler.sendEmptyMessage(what);
			}
		}

	}

	//
	@Override
	public boolean onKeyDown(int keyCode, KeyEvent event) {
		// TODO Auto-generated method stub
		if (keyCode == KeyEvent.KEYCODE_BACK) {
			startLoadingAnimate();
			ExitThread et = new ExitThread(mHandler, CLOSESINGNAL);
			et.start();
		}
		if (keyCode == KeyEvent.KEYCODE_MENU) {
			Toast.makeText(mContext, "menu disable!", Toast.LENGTH_LONG).show();
		}
		return false;
	}

	class ExitThread extends Thread {
		Handler eHandler;
		int eWhat;

		public ExitThread(Handler handler, int what) {
			eHandler = handler;
			eWhat = what;
		}

		@Override
		public void run() {
			// TODO Auto-generated method stub
			super.run();
			// 休眠500ms
			try {
				ExitThread.sleep(200);
			} catch (InterruptedException e) {
				// TODO Auto-generated catch block
				e.printStackTrace();
			}
			eHandler.sendEmptyMessage(eWhat);
		}

	}

	public void UnFinished(View v) {
		if (OPTYPE.equals(StaticUtil.OPTYPEBILLINPUT)
				|| OPTYPE.equals(StaticUtil.OPTYPEBILLADD)) {
			Intent in = new Intent(Bill2ApplyListActivity.this,
					Bill2InActivity.class);
			in.putExtra("optype", OPTYPE);
			in.putExtra("type", PAWNTYPE);
			startActivity(in);
		} else if (OPTYPE.equals(StaticUtil.OPTYPEBILLOUT)) {
			Intent out = new Intent(Bill2ApplyListActivity.this,
					Bill2OutActivity.class);
			out.putExtra("optype", OPTYPE);
			out.putExtra("type", PAWNTYPE);
			startActivity(out);
		}
	}

	public void Finished(View v) {
		Intent fi = new Intent(Bill2ApplyListActivity.this,
				Bill2FinishActivity.class);
		fi.putExtra("optype", OPTYPE);
		fi.putExtra("type", PAWNTYPE);
		startActivity(fi);
	}

}
