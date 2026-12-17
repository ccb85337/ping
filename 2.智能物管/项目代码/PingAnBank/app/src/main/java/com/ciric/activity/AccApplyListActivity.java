package com.ciric.activity;
import java.io.InputStream;
import java.util.ArrayList;
import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;
import org.xmlpull.v1.XmlPullParser;

import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.serializer.SerializerFeature;
import com.ciric.adapter.AccApplyListAdapter;
import com.ciric.bean.AccTaskRequest;
import com.ciric.bean.Account;
import com.ciric.bean.Apply;
import com.ciric.bean.LoginResponse;
import com.ciric.bean.LoginResponseLab;
import com.ciric.db.DBFactory;
import com.ciric.thread.RequestThreadTwo;
import com.ciric.util.CommonUtil;
import com.ciric.util.InventoryUtil;
import com.ciric.util.StaticUtil;
import com.ciric.util.TestUtil;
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
import android.widget.ListAdapter;
import android.widget.ListView;
import android.widget.RelativeLayout;
import android.widget.TextView;
import android.widget.Toast;
import android.widget.AdapterView.OnItemClickListener;
public class AccApplyListActivity extends BaseActivity {
	private Button BtnBack;
	private View DirectInitLoading;
	private ListView LvApplyList;
	private TextView TvInfo;
	private TextView TvTitle;
	private AccApplyListAdapter aaAdapter;
	private String applyid;
	private DBFactory dbFactory;
	private AnimationDrawable loadingAnimation;
	private RelativeLayout loadingCon;
	private Context mContext;
	private SharedPreferences preferences;
	private static int TASKDOWNLOAD = 8705;
	private static int TASKTODB = 8706;
	private static int TASKFROMDB = 8707;
	private static int CLOSESINGNAL = 8711;
	private String PAWNTYPE = XmlPullParser.NO_NAMESPACE;
	private String OPTYPE = XmlPullParser.NO_NAMESPACE;
	private String HTTPIP = "10.14.22.211:80";
	private ArrayList<Apply> applylist = new ArrayList<>();
	private Handler mHandler = new Handler() { // from class: com.ciric.activity.AccApplyListActivity.1
		@Override // android.os.Handler
		public void handleMessage(Message msg) {
			super.handleMessage(msg);
			if (msg.what == TASKDOWNLOAD) {
				String ret = msg.obj.toString();
				Log.e("ret", ret);
				Tools.writeLog(mContext, "[optype:" + OPTYPE + "][pawntype:" + PAWNTYPE + "]手持机下载数据:" + ret + "\r\n");
				if (msg.arg1 == -1) {
					Log.e("exp", ret);
					stopLoadingAnimate();
					Toast.makeText(getApplicationContext(), "请求超时，请检查网络！\r\n加载本地数据中...", Toast.LENGTH_LONG).show();
					mHandler.sendEmptyMessage(TASKFROMDB);
					return;
				}
				String retvalue = null;
				String warnmsg = null;
				try {
					JSONObject obj = new JSONObject(ret);
					retvalue = obj.getString("retvalue");
					warnmsg = obj.getString("msg");
				} catch (JSONException e) {
					e.printStackTrace();
				}
				if (retvalue.equals("000")) {
					Message mymsg = new Message();
					mymsg.what = TASKTODB;
					mymsg.obj = ret;
					mHandler.sendMessage(mymsg);
					return;
				}
				Toast.makeText(mContext, warnmsg, Toast.LENGTH_LONG).show();
			} else if (msg.what == TASKTODB) {
				Log.e("任务完毕", "任务完毕");
				String ret2 = msg.obj.toString();
				Log.e("tasktodb ret", ret2);
				if (OPTYPE.equals(StaticUtil.ACCDESTROY)) {
					DesApplysToThread des = new DesApplysToThread(mHandler, TASKFROMDB, dbFactory, ret2);
					des.start();
					return;
				}
				ApplysToThread applysToDBThread = new ApplysToThread(mHandler, TASKFROMDB, dbFactory, ret2);
				applysToDBThread.start();
			} else if (msg.what == TASKFROMDB) {
				getDownDataFromDB();
				stopLoadingAnimate();
			} else if (msg.what == CLOSESINGNAL) {
				finish();
			}
		}
	};

	@Override // android.app.Activity
	protected void onCreate(Bundle savedInstanceState) {
		super.onCreate(savedInstanceState);
		setContentView(R.layout.activity_account_applylist);
		PAWNTYPE = getIntent().getStringExtra("type");
		OPTYPE = getIntent().getStringExtra("optype");
		Log.e("PAWNTYPE", PAWNTYPE);
		Log.e("OPTYPE", OPTYPE);
		preferences = getSharedPreferences("mySetting", 0);
		initView();
		initData();
	}

	@Override // android.app.Activity
	protected void onDestroy() {
		super.onDestroy();
		stopLoadingAnimate();
	}

	@Override // android.app.Activity
	protected void onPause() {
		super.onPause();
	}

	@Override // android.app.Activity
	protected void onStop() {
		super.onStop();
		stopLoadingAnimate();
	}

	@Override // android.app.Activity
	protected void onResume() {
		super.onResume();
		getDownDataFromDB();
	}

	@Override // android.app.Activity
	protected void onStart() {
		super.onStart();
	}

	public void initView() {
		TvTitle = (TextView) findViewById(R.id.inputTitle);
		TvInfo = (TextView) findViewById(R.id.TVApplyInfo);
		LvApplyList = (ListView) findViewById(R.id.LvApplyList);
		BtnBack = (Button) findViewById(R.id.inShReturnBtn);
		LvApplyList.setClickable(true);
		LvApplyList.setOnItemClickListener(new AdapterView.OnItemClickListener() { // from class: com.ciric.activity.AccApplyListActivity.2
			@Override // android.widget.AdapterView.OnItemClickListener
			public void onItemClick(AdapterView<?> arg0, View arg1, int arg2, long arg3) {
				Log.e("clicked", "clicked");
				Apply apply = (Apply) LvApplyList.getItemAtPosition(arg2);
				Log.e("applyid", apply.getApplyId());
				Log.e("optype", OPTYPE);
				Log.e("type", PAWNTYPE);
				if (apply.getApplyState().equals("1")) {
					Intent fi = new Intent(AccApplyListActivity.this, AccFinishActivity.class);
					fi.putExtra("applyid", apply.getApplyId());
					fi.putExtra("optype", OPTYPE);
					fi.putExtra("type", PAWNTYPE);
					startActivity(fi);
					return;
				}
				startLoadingAnimate();
				Intent in = new Intent(AccApplyListActivity.this, AccInActivity.class);
				in.putExtra("applyid", apply.getApplyId());
				in.putExtra("optype", OPTYPE);
				in.putExtra("type", PAWNTYPE);
				Intent out = new Intent(AccApplyListActivity.this, AccOutActivity.class);
				out.putExtra("applyid", apply.getApplyId());
				out.putExtra("optype", OPTYPE);
				out.putExtra("type", PAWNTYPE);
				if (OPTYPE.equals(StaticUtil.ACCOUNTINPUT)) {
					startActivity(in);
				} else if (OPTYPE.equals(StaticUtil.ACCOUNTINPUTCHANGE)) {
					startActivity(in);
				} else if (OPTYPE.equals(StaticUtil.ACCOUNTRETURN)) {
					startActivity(in);
				} else if (OPTYPE.equals(StaticUtil.ACCOUNTOUTPUT)) {
					startActivity(out);
				} else if (OPTYPE.equals(StaticUtil.ACCOUNTBORROW)) {
					startActivity(out);
				} else if (OPTYPE.equals(StaticUtil.ACCDESTROY)) {
					Intent des = new Intent(AccApplyListActivity.this, AccDestroyActivity.class);
					des.putExtra("applyid", apply.getApplyId());
					des.putExtra("optype", OPTYPE);
					des.putExtra("type", PAWNTYPE);
					startActivity(des);
				}
			}
		});
		BtnBack.setOnClickListener(new View.OnClickListener() { // from class: com.ciric.activity.AccApplyListActivity.3
			@Override // android.view.View.OnClickListener
			public void onClick(View arg0) {
				finish();
			}
		});
	}

	public void initData() {
		loadingCon = (RelativeLayout) findViewById(R.id.loading_con);
		startLoadingAnimate();
		mContext = getApplicationContext();
		HTTPIP = preferences.getString("ipPort", "0").toString();
		requestTask(HTTPIP, getRequestData(OPTYPE), "applyInfoDownLoad", TASKDOWNLOAD);
		aaAdapter = new AccApplyListAdapter(getApplicationContext(), applylist);
		LvApplyList.setAdapter((ListAdapter) aaAdapter);
		aaAdapter.notifyDataSetChanged();
		dbFactory = new DBFactory(mContext);
		setTitle(OPTYPE, PAWNTYPE);
	}

	public void requestTask(String ip, String data, String method, int what) {
		RequestThreadTwo reqcheckplanThread = new RequestThreadTwo("inXml", data, "http://com/znwg/server/mobile/MobileService/", method, ip, mHandler, what);
		reqcheckplanThread.start();
	}

	public void getDownDataFromDB() {
		applylist = dbFactory.getApplyList(OPTYPE, PAWNTYPE);
		Log.e("LIST", JSON.toJSONString(applylist));
		Tools.writeLog(mContext, "[optype:" + OPTYPE + "][pawntype:" + PAWNTYPE + "]申请单列表数据库获取数据:" + JSON.toJSONString(applylist) + "\r\n");
		aaAdapter = new AccApplyListAdapter(getApplicationContext(), applylist);
		LvApplyList.setAdapter((ListAdapter) aaAdapter);
		aaAdapter.notifyDataSetChanged();
		CommonUtil.sortApplyList(getApplicationContext(), LvApplyList, aaAdapter, applylist, true);
	}

	public void startLoadingAnimate() {
		DirectInitLoading = findViewById(R.id.directsend_loading_view);
		if (loadingCon.getVisibility() == View.GONE) {
			loadingCon.setVisibility(View.VISIBLE);
			if (DirectInitLoading.getVisibility() == View.GONE) {
				DirectInitLoading.setVisibility(View.VISIBLE);
				loadingAnimation = (AnimationDrawable) DirectInitLoading.getBackground();
				loadingAnimation.start();
			} else if (loadingAnimation != null) {
				loadingAnimation.stop();
				DirectInitLoading.setVisibility(View.GONE);
			}
		} else {
			loadingCon.setVisibility(View.GONE);
		}
	}

	public void stopLoadingAnimate() {
		if (loadingAnimation != null) {
			loadingAnimation.stop();
			DirectInitLoading.setVisibility(View.GONE);
			loadingCon.setVisibility(View.GONE);
		}
	}

	public String getRequestData(String type) {
		AccTaskRequest req = new AccTaskRequest();
		LoginResponse login = LoginResponseLab.get(getApplicationContext()).getLoginResponse();
		req.setOrgid(login.getOrgid());
		req.setUserid(login.getUserid());
		req.setUsername(login.getUsername());
		if (type.equals(StaticUtil.ACCOUNTINPUT)) {
			req.setOptype(StaticUtil.ACCOUNTINPUT);
		} else if (type.equals(StaticUtil.ACCOUNTRETURN)) {
			req.setOptype(StaticUtil.ACCOUNTRETURN);
		} else if (type.equals(StaticUtil.ACCOUNTINPUTCHANGE)) {
			req.setOptype(StaticUtil.ACCOUNTINPUTCHANGE);
		} else if (type.equals(StaticUtil.ACCDESTROY)) {
			req.setOptype(StaticUtil.ACCDESTROY);
		} else if (type.equals(StaticUtil.ACCOUNTOUTPUT)) {
			req.setOptype(StaticUtil.ACCOUNTOUTPUT);
		} else if (type.equals(StaticUtil.ACCOUNTBORROW)) {
			req.setOptype(StaticUtil.ACCOUNTBORROW);
		}
		String data = JSON.toJSONStringWithDateFormat(req, "yyyy-MM-dd HH:mm:ss", new SerializerFeature[0]);
		if (data != null) {
			Log.e("json", data);
			Tools.writeLog(mContext, "[optype:" + OPTYPE + "][pawntype:" + PAWNTYPE + "]请求下载数据:" + JSON.toJSONString(data) + "\r\n");
		}
		return data;
	}

	public void setTitle(String optype, String pawntype) {
		String title_type = XmlPullParser.NO_NAMESPACE;
		if (optype.equals(StaticUtil.ACCOUNTINPUT)) {
			title_type = StaticUtil.TYPEIN;
		} else if (optype.equals(StaticUtil.ACCOUNTINPUTCHANGE)) {
			title_type = StaticUtil.TYPEINCHANGE;
		} else if (optype.equals(StaticUtil.ACCOUNTRETURN)) {
			title_type = StaticUtil.TYPERETURN;
		} else if (optype.equals(StaticUtil.ACCOUNTBORROW)) {
			title_type = StaticUtil.TYPEBORROW;
		} else if (optype.equals(StaticUtil.ACCOUNTOUTPUT)) {
			title_type = StaticUtil.TYPEOUT;
		} else if (optype.equals(StaticUtil.ACCDESTROY)) {
			title_type = StaticUtil.TYPEDES;
		}
		TvInfo.setText(String.valueOf(pawntype) + " > " + title_type);
	}

	/* loaded from: classes.dex */
	class ApplysToThread extends Thread {
		private DBFactory dbFactory;
		private String json;
		private Handler mHandler;
		private int what;

		public ApplysToThread(Handler mHandler, int what, DBFactory dbFactory, String json) {
			this.mHandler = null;
			this.dbFactory = null;
			this.what = 0;
			this.mHandler = mHandler;
			this.dbFactory = dbFactory;
			this.what = what;
			this.json = json;
		}

		@Override // java.lang.Thread, java.lang.Runnable
		public void run() {
			super.run();
			new ArrayList();
			try {
				JSONObject obj = new JSONObject(json);
				String retvalue = obj.getString("retvalue");
				String msg = obj.getString("msg");
				String tran_time = obj.getString("trantime");
				JSONArray applys = obj.getJSONArray("applys");
				if (applys.length() > View.VISIBLE) {
					for (int i = 0; i < applys.length(); i++) {
						JSONObject objApply = applys.getJSONObject(i);
						String apply_id = objApply.getString("apply_id");
						String apply_type = objApply.getString("apply_type");
						String type = objApply.getString("type");
						JSONArray pawns = objApply.getJSONArray("pawns");
						Log.e("pawns", pawns.toString());
						if (pawns.length() > View.VISIBLE) {
							for (int j = 0; j < pawns.length(); j++) {
								JSONObject objPawn = pawns.getJSONObject(j);
								Log.e("一个资料", objPawn.toString());
								String acc_name = objPawn.getString("acc_name");
								String acc_no = objPawn.getString("acc_no");
								String rfid_code = objPawn.getString("rfid_code");
								String position = XmlPullParser.NO_NAMESPACE;
								if (!objPawn.isNull("position")) {
									position = objPawn.getString("position");
								} else {
									Log.e("position", "不存在");
								}
								JSONArray target = null;
								if (!objPawn.isNull("target_pawn")) {
									Log.e("target_pawn", "存在该字段");
									target = objPawn.getJSONArray("target_pawn");
								} else {
									Log.e("target_pawn", "不存在");
								}
								if (!dbFactory.isExistAccountTask(apply_id, rfid_code, apply_type)) {
									dbFactory.downloadAccountToDB(apply_id, apply_type, rfid_code, acc_name, acc_no, position, tran_time, "待处理", type, "0");
								}
								if (target != null && target.length() > View.VISIBLE) {
									for (int k = 0; k < target.length(); k++) {
										JSONObject objTarget = target.getJSONObject(k);
										Log.e("参考", objTarget.toString());
										String acc_name_t = objTarget.getString("acc_name");
										String acc_no_t = objTarget.getString("acc_no");
										String rfid_code_t = objTarget.getString("rfid_code");
										String position_t = objTarget.getString("position");
										if (!dbFactory.isExistAccountTask(apply_id, rfid_code, "参考")) {
											dbFactory.downloadAccountToDB(apply_id, apply_type, rfid_code_t, acc_name_t, acc_no_t, position_t, tran_time, "参考", type, "0");
										}
									}
								}
							}
						}
					}
				} else {
					Log.e("error", "集合为空");
				}
				Log.e("retvalue", retvalue);
				Log.e("msg", msg);
				Log.e("tran_time", tran_time);
				Log.e("applys", applys.toString());
				mHandler.sendEmptyMessage(what);
			} catch (Exception e) {
				e.printStackTrace();
				mHandler.sendEmptyMessage(what);
			}
		}
	}

	/* loaded from: classes.dex */
	class DesApplysToThread extends Thread {
		private DBFactory dbFactory;
		private String json;
		private Handler mHandler;
		private int what;

		public DesApplysToThread(Handler mHandler, int what, DBFactory dbFactory, String json) {
			this.mHandler = null;
			this.dbFactory = null;
			this.what = 0;
			this.mHandler = mHandler;
			this.dbFactory = dbFactory;
			this.what = what;
			this.json = json;
		}

		@Override // java.lang.Thread, java.lang.Runnable
		public void run() {
			super.run();
			new ArrayList();
			try {
				JSONObject obj = new JSONObject(json);
				String retvalue = obj.getString("retvalue");
				String msg = obj.getString("msg");
				String tran_time = obj.getString("trantime");
				JSONArray applys = obj.getJSONArray("applys");
				if (applys.length() > View.VISIBLE) {
					for (int i = 0; i < applys.length(); i++) {
						JSONObject objApply = applys.getJSONObject(i);
						String apply_id = objApply.getString("apply_id");
						String apply_type = objApply.getString("apply_type");
						objApply.getString("type");
						JSONArray pawns = objApply.getJSONArray("pawns");
						Log.e("pawns", pawns.toString());
						if (pawns.length() > View.VISIBLE) {
							for (int j = 0; j < pawns.length(); j++) {
								JSONObject objPawn = pawns.getJSONObject(j);
								Log.e("一个资料", objPawn.toString());
								String acc_name = objPawn.getString("acc_name");
								String acc_no = objPawn.getString("acc_no");
								String rfid_code = objPawn.getString("rfid_code");
								String position = XmlPullParser.NO_NAMESPACE;
								if (!objPawn.isNull("position")) {
									position = objPawn.getString("position");
								} else {
									Log.e("position", "不存在");
								}
								JSONArray target = null;
								if (!objPawn.isNull("target_pawn")) {
									Log.e("target_pawn", "存在该字段");
									target = objPawn.getJSONArray("target_pawn");
								} else {
									Log.e("target_pawn", "不存在");
								}
								if (!dbFactory.isExistAccountTask(apply_id, rfid_code, apply_type)) {
									dbFactory.downloadAccountToDB(apply_id, apply_type, rfid_code, acc_name, acc_no, position, tran_time, "待处理", "parent", "0");
								}
								if (target != null && target.length() > View.VISIBLE) {
									for (int k = 0; k < target.length(); k++) {
										JSONObject objTarget = target.getJSONObject(k);
										Log.e("参考", objTarget.toString());
										String acc_name_t = objTarget.getString("acc_name");
										String acc_no_t = objTarget.getString("acc_no");
										String rfid_code_t = objTarget.getString("rfid_code");
										String position_t = XmlPullParser.NO_NAMESPACE;
										if (!objTarget.isNull("position")) {
											position_t = objTarget.getString("position");
										}
										if (!dbFactory.isExistAccountTask(apply_id, rfid_code_t, apply_type)) {
											dbFactory.downloadAccountToDB(apply_id, apply_type, rfid_code_t, acc_name_t, acc_no_t, position_t, tran_time, "待处理", "child", "0");
										}
									}
								}
							}
						}
					}
				} else {
					Log.e("error", "集合为空");
				}
				Log.e("retvalue", retvalue);
				Log.e("msg", msg);
				Log.e("tran_time", tran_time);
				Log.e("applys", applys.toString());
				mHandler.sendEmptyMessage(what);
			} catch (Exception e) {
				e.printStackTrace();
				mHandler.sendEmptyMessage(what);
			}
		}
	}

	@Override // android.app.Activity, android.view.KeyEvent.Callback
	public boolean onKeyDown(int keyCode, KeyEvent event) {
		if (keyCode == 4) {
			finish();
		}
		if (keyCode != 82) {
			return false;
		}
		Toast.makeText(mContext, "menu disable!", Toast.LENGTH_LONG).show();
		return false;
	}

	/* loaded from: classes.dex */
	class ExitThread extends Thread {
		Handler eHandler;
		int eWhat;

		public ExitThread(Handler handler, int what) {
			eHandler = handler;
			eWhat = what;
		}

		@Override // java.lang.Thread, java.lang.Runnable
		public void run() {
			super.run();
			try {
				sleep(200L);
			} catch (InterruptedException e) {
				e.printStackTrace();
			}
			eHandler.sendEmptyMessage(eWhat);
		}
	}
}