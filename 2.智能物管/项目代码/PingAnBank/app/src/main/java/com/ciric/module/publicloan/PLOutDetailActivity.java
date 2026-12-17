package com.ciric.module.publicloan;

import android.app.Activity;
import android.content.Context;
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
import com.alibaba.fastjson.JSON;
import com.ciric.activity.BaseActivity;
import com.ciric.activity.R;
import com.ciric.bean.LoginResponse;
import com.ciric.bean.LoginResponseLab;
import com.ciric.db.DBFactory;
import com.ciric.thread.RequestThreadSix;
import com.ciric.util.InventoryUtil;
import com.ciric.util.RfidReader;
import com.ciric.util.Tools;
import com.szcatic.common.ExitManager;
import com.szcatic.common.LoadingAnimationManager;
import java.io.InputStream;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.Iterator;
import java.util.Map;
import org.json.JSONException;
import org.json.JSONObject;

/* loaded from: classes.dex */
public class PLOutDetailActivity extends BaseActivity implements View.OnClickListener {
	private static String API_INOUTTASK_UPLOAD = "taskUpLoad";
	private static String API_TASKDETAIL_DOWNLOAD = "taskDetilDownLoad";
	private static final int DOWNLOAD_RETURN = 802;
	private static final int DOWNLOAD_SIGNAL = 801;
	private static final int EXIT = 513;
	private static final int LOADDATAALL = 804;
	private static final int LOADDATAREADY = 803;
	private static final int RFID = 2;
	private static final int UPDATE_UI = 818;
	private static final int UPLOAD_TASK_RETURN = 1042;
	private Button BtnBack;
	private Button BtnRefresh;
	private Button BtnScan;
	private Button BtnSubmit;
	private TextView TvPlanId;
	private TextView TvScanedNumber;
	private TextView TvTitle;
	private TextView TvUnHandlerNumber;
	private AnimationDrawable animater;
	private Context context;
	DBFactory db;
	private ExitManager em;
	private String ip;
	private LoadingAnimationManager lam;
	private RelativeLayout layout;
	private PLAddInAdapter myAdapter;
	private ListView myList;
	private String orgid;
	private String planid;
	private RfidReader reader;
	private SharedPreferences sp;
	private TextView textView;
	private String type;
	private String userid;
	private String username;
	private View view;
	private boolean isScanning = false;
	private Map<String, String> scanMap = new HashMap();
	private Map<String, CommenBean> basicMap = new HashMap();
	private ArrayList<CommenBean> dataList = new ArrayList<>();
	private Map<String, CommenBean> matchMap = new HashMap();
	private Map<String, CommenBean> uploadMap = new HashMap();
	private PLAPITaskConfirm acf = new PLAPITaskConfirm();
	private Handler handler = new Handler() { // from class: com.ciric.module.publicloan.PLOutDetailActivity.1
		@Override // android.os.Handler
		public void handleMessage(Message msg) {
			String value;
			super.handleMessage(msg);
			switch (msg.what) {
				case 2:
					String data = (String) msg.obj;
					Log.e("value", data);
					String[] datas = data.split("--BB--");
					if (datas == null || datas.length != 3) {
						value = data;
					} else {
						value = datas[1];
					}
					Log.e("Tag", "2-----  " + value);
					if (isScanning && value.length() == 24) {
						scanMap.put(value, value);
						onDataUpdate();
						showNumbers();
						CommenSort.sortByScanStatus(context, myList, myAdapter, dataList, true);
						refreshListView(dataList);
						return;
					}
					return;
				case PLOutDetailActivity.EXIT /* 513 */:
					lam.stopLoading();
					finish();
					return;
				case PLOutDetailActivity.DOWNLOAD_SIGNAL /* 801 */:
					if (!lam.isLoadingShowing()) {
						lam.startLoading("load data,please wait!");
					}
					download(type);
					return;
				case PLOutDetailActivity.DOWNLOAD_RETURN /* 802 */:
					if (lam.isLoadingShowing()) {
						lam.stopLoading();
					}
					if (msg.obj != null) {
						Tools.writeLog(context, "[公贷][出库任务请求][返回][" + type + "][1入库2出库3借出4归还5移库]\r\n" + ((String) msg.obj) + "\r\n");
					}
					if (msg.arg1 != -1) {
						analyzeJson((String) msg.obj);
						return;
					} else {
						testAJ();
						return;
					}
				case PLOutDetailActivity.LOADDATAREADY /* 803 */:
					basicMap = msg.obj != null ? (Map) msg.obj : null;
					handler.sendEmptyMessage(PLOutDetailActivity.LOADDATAALL);
					return;
				case PLOutDetailActivity.LOADDATAALL /* 804 */:
					clearCache();
					onDataInit();
					showNumbers();
					return;
				case PLOutDetailActivity.UPLOAD_TASK_RETURN /* 1042 */:
					if (lam.isLoadingShowing()) {
						lam.stopLoading();
					}
					if (msg.obj != null) {
						Tools.writeLog(context, "[公贷][入库确认上传][返回][" + type + "][1入库2出库3借出4归还5移库]" + ((String) msg.obj) + "\r\n");
					}
					if (ifServerReturnOK((msg.arg1 <= -1 || msg.obj == null) ? null : (String) msg.obj)) {
						lam.startLoading("返回中，请稍等~");
						em.closeReaderBeforeExit();
						return;
					}
					Toast.makeText(context, "数据提交：入库确认失败！", Toast.LENGTH_LONG).show();
					return;
				default:
					return;
			}
		}
	};

	@Override // android.app.Activity
	protected void onCreate(Bundle savedInstanceState) {
		super.onCreate(savedInstanceState);
		setContentView(R.layout.activity_publicloan_outdetail);
		this.type = getIntent().getStringExtra("type");
		this.planid = getIntent().getStringExtra("planid");
		initReader();
		initLoadinAnimte();
		initView();
		initData();
		this.handler.sendEmptyMessage(DOWNLOAD_SIGNAL);
	}

	@Override // android.app.Activity
	protected void onStop() {
		super.onStop();
	}

	@Override // android.app.Activity
	protected void onDestroy() {
		super.onDestroy();
		if (this.reader != null) {
			this.reader.closeDevice();
		}
	}

	/* JADX WARN: Type inference failed for: r0v0, types: [com.ciric.module.publicloan.PLOutDetailActivity$2] */
	@Override // android.app.Activity
	protected void onResume() {
		super.onResume();
		new Thread() { // from class: com.ciric.module.publicloan.PLOutDetailActivity.2
			@Override // java.lang.Thread, java.lang.Runnable
			public void run() {
				super.run();
				reader.openDevice();
			}
		}.start();
	}

	public void initReader() {
		this.reader = new RfidReader(getApplicationContext(), this.handler, 28, 20);
	}

	public void initLoadinAnimte() {
		this.layout = (RelativeLayout) findViewById(R.id.loading_con);
		this.view = findViewById(R.id.directsend_loading_view);
		this.animater = (AnimationDrawable) this.view.getBackground();
		this.textView = (TextView) findViewById(R.id.msg);
	}

	public void initView() {
		this.TvTitle = (TextView) findViewById(R.id.inputTitle);
		this.TvScanedNumber = (TextView) findViewById(R.id.TvScaned);
		this.TvUnHandlerNumber = (TextView) findViewById(R.id.TvUnhandle);
		this.TvPlanId = (TextView) findViewById(R.id.TvPlanId);
		this.BtnBack = (Button) findViewById(R.id.BtnBack);
		this.BtnScan = (Button) findViewById(R.id.BtnScan);
		this.BtnSubmit = (Button) findViewById(R.id.BtnSubmit);
		this.BtnRefresh = (Button) findViewById(R.id.BtnRefresh);
		this.TvScanedNumber.setOnClickListener(this);
		this.TvUnHandlerNumber.setOnClickListener(this);
		this.BtnBack.setOnClickListener(this);
		this.BtnScan.setOnClickListener(this);
		this.BtnSubmit.setOnClickListener(this);
		this.BtnRefresh.setOnClickListener(this);
		this.myList = (ListView) findViewById(R.id.LvLoan);
		this.myList.setOnItemClickListener(new AdapterView.OnItemClickListener() { // from class: com.ciric.module.publicloan.PLOutDetailActivity.3
			@Override // android.widget.AdapterView.OnItemClickListener
			public void onItemClick(AdapterView<?> parent, View view, int position, long id) {
				if (dataList.size() > 0) {
					CommenBean cb = (CommenBean) dataList.get(position);
					if (cb.isScaned() && !cb.isBind()) {
						if (cb.isSelect()) {
							cb.setSelect(false);
						} else {
							cb.setSelect(true);
						}
					}
					myAdapter.notifyDataSetChanged();
				}
			}
		});
	}

	public void initData() {
		this.context = getApplicationContext();
		this.db = new DBFactory(this.context);
		this.sp = getSharedPreferences("var", 0);
		this.em = new ExitManager(this.context, this.reader, this.handler, EXIT);
		this.lam = new LoadingAnimationManager(this.layout, this.animater, this.view, this.textView);
		this.sp = getSharedPreferences("mySetting", 0);
		this.myAdapter = new PLAddInAdapter(this.context, this.dataList);
		this.myList.setAdapter((ListAdapter) this.myAdapter);
		this.myAdapter.notifyDataSetChanged();
		LoginResponse login = LoginResponseLab.get(getApplicationContext()).getLoginResponse();
		this.orgid = login.getOrgid();
		this.userid = login.getUserid();
		this.username = login.getUsername();
		this.ip = this.sp.getString("ipPort", "rsb.pingan.com.cn").toString();
		this.TvTitle.setText(TitleManager.getTitleNames(this.type));
		this.TvPlanId.setText(this.planid);
	}

	@Override // android.app.Activity, android.view.KeyEvent.Callback
	public boolean onKeyDown(int keyCode, KeyEvent event) {
		if (keyCode == 4) {
			checkExit();
			return true;
		}
		if (keyCode == 131) {
			onButtonPressed(R.id.BtnScan);
		} else if (keyCode == 132) {
			onButtonPressed(R.id.BtnScan);
		}
		return false;
	}

	@Override // android.view.View.OnClickListener
	public void onClick(View v) {
		switch (v.getId()) {
			case R.id.BtnBack /* 2131492891 */:
				onButtonPressed(R.id.BtnBack);
				return;
			case R.id.BtnRefresh /* 2131493071 */:
				onButtonPressed(R.id.BtnRefresh);
				return;
			case R.id.BtnScan /* 2131493078 */:
				onButtonPressed(R.id.BtnScan);
				return;
			case R.id.BtnSubmit /* 2131493080 */:
				onButtonPressed(R.id.BtnSubmit);
				return;
			default:
				return;
		}
	}

	public void onButtonPressed(int btnId) {
		switch (btnId) {
			case R.id.BtnBack /* 2131492891 */:
				checkExit();
				return;
			case R.id.BtnRefresh /* 2131493071 */:
				this.handler.sendEmptyMessage(DOWNLOAD_SIGNAL);
				return;
			case R.id.BtnScan /* 2131493078 */:
				if (!this.isScanning) {
					this.reader.startRead();
					setButton(this.BtnScan, true, "停止");
					setButton(this.BtnSubmit, false, null);
					setButton(this.BtnRefresh, false, null);
					this.isScanning = true;
					return;
				}
				this.reader.stopRead();
				setButton(this.BtnScan, true, "扫描");
				setButton(this.BtnSubmit, true, null);
				setButton(this.BtnRefresh, true, null);
				this.isScanning = false;
				return;
			case R.id.BtnSubmit /* 2131493080 */:
				if (checkSubmit()) {
					if (!this.lam.isLoadingShowing()) {
						this.lam.startLoading("数据上传中");
					}
					onSubmitClick();
					return;
				}
				Toast.makeText(this.context, "还有实物未扫描", Toast.LENGTH_SHORT).show();
				return;
			default:
				return;
		}
	}

	public void checkExit() {
		if (this.isScanning) {
			Toast.makeText(getApplicationContext(), "扫描中不能退出", Toast.LENGTH_SHORT).show();
			return;
		}
		if (this.lam.isLoadingShowing()) {
			Toast.makeText(getApplicationContext(), "请稍候!", Toast.LENGTH_SHORT).show();
		}
		if (this.em.pressTwiceBackToExit(this.sp, this.context)) {
			this.lam.startLoading("请稍候...");
			this.em.closeReaderBeforeExit();
		}
	}

	public void setButton(Button btn, boolean enable, String text) {
		btn.setEnabled(enable);
		if (text != null) {
			btn.setText(text);
		}
	}

	public void onDataInit() {
		this.dataList = new ArrayList<>();
		for (Map.Entry<String, CommenBean> entry : this.basicMap.entrySet()) {
			Object oj = entry.getValue();
			CommenBean cb = (CommenBean) oj;
			cb.setSelect(false);
			cb.setScaned(false);
			cb.setStatus("待处理");
			this.dataList.add(cb);
		}
		refreshListView(this.dataList);
	}

	public void onDataUpdate() {
		for (Map.Entry<String, String> entry : this.scanMap.entrySet()) {
			Object oj = entry.getKey();
			if (this.basicMap.containsKey(oj.toString())) {
				CommenBean cb = this.basicMap.get(oj.toString());
				if (this.dataList.contains(cb)) {
					CommenBean mycb = this.dataList.get(this.dataList.indexOf(cb));
					if (!mycb.isScaned() && !mycb.isBind()) {
						mycb.setSelect(true);
						mycb.setScaned(true);
						mycb.setStatus("已扫描");
						this.matchMap.put(mycb.getEpccode(), mycb);
					}
				}
			}
		}
		refreshListView(this.dataList);
	}

	public void clearCache() {
		this.dataList.clear();
		this.scanMap.clear();
		this.matchMap.clear();
	}

	public void showNumbers() {
		String str;
		this.TvUnHandlerNumber.setText((this.dataList == null || this.matchMap == null) ? "0" : String.valueOf(this.dataList.size() - this.matchMap.size()));
		TextView textView = this.TvScanedNumber;
		if (this.matchMap != null) {
			str = String.valueOf(this.matchMap.size());
		} else {
			str = "0";
		}
		textView.setText(str);
	}

	public boolean checkSubmit() {
		Iterator<CommenBean> it = this.dataList.iterator();
		while (it.hasNext()) {
			CommenBean cb = it.next();
			if (!cb.scaned) {
				return false;
			}
		}
		return true;
	}

	public void onSubmitClick() {
		this.uploadMap.clear();
		getUplaodData();
		Tools.writeLog(this.context, "[公贷][出库上传确认][请求][" + this.type + "][1入库2出库3借出4归还5移库]" + JSON.toJSONString(this.acf) + "\r\n");
		sender(JSON.toJSONString(this.acf), API_INOUTTASK_UPLOAD, UPLOAD_TASK_RETURN);
	}

	public void getUplaodData() {
		this.acf = new PLAPITaskConfirm();
		ArrayList<PLApplyBean> applyList = new ArrayList<>();
		for (Map.Entry<String, CommenBean> entry : this.matchMap.entrySet()) {
			Object oj = entry.getKey();
			String epc = oj.toString();
			CommenBean cb = this.matchMap.get(epc);
			if (cb.isScaned() && cb.isSelect()) {
				PLApplyBean ab = new PLApplyBean();
				ab.setRfidCode(cb.getEpccode());
				ab.setTaskId(this.planid);
				applyList.add(ab);
			}
		}
		this.acf.setApplys(applyList);
		this.acf.setOpType(this.type);
		this.acf.setUserId(this.userid);
		this.acf.setUserName(this.username);
	}

	public void sender(String json, String api, int callback) {
		RequestThreadSix t = new RequestThreadSix("inXml", json, "http://com/znwg/server/mobile/MobileService/", api, this.ip, this.handler, callback);
		t.start();
	}

	public void download(String type) {
		String data = "{\"userName\":\"" + this.username + "\",\"userId\":\"" + this.userid + "\",\"orgId\":\"" + this.orgid + "\",\"opType\":\"" + type + "\",\"taskId\":\"" + this.planid + "\"}";
		Tools.writeLog(this.context, "[公贷][出库下载请求][" + type + "][1入库2出库3借出4归还5移库]" + data + "\r\n");
		sender(data, API_TASKDETAIL_DOWNLOAD, DOWNLOAD_RETURN);
	}

	public void analyzeJson(String json) {
		if (json != null) {
			PLJsonFactory pjf = new PLJsonFactory(this.context, this.handler, LOADDATAREADY);
			pjf.callBack_getAddInTask(json);
		}
	}

	public void testAJ() {
		Log.e("json", "null");
		InputStream inputStream = getResources().openRawResource(R.raw.publicloan_in);
		String tJson = InventoryUtil.getString(inputStream);
		Log.e("data", tJson);
		PLJsonFactory pjf = new PLJsonFactory(this.context, this.handler, LOADDATAREADY);
		pjf.callBack_getAddInTask(tJson);
	}

	public void refreshListView(ArrayList<CommenBean> list) {
		this.myAdapter = new PLAddInAdapter(this.context, list);
		this.myList.setAdapter((ListAdapter) this.myAdapter);
		this.myAdapter.notifyDataSetChanged();
	}

	public boolean ifServerReturnOK(String json) {
		if (json == null) {
			return false;
		}
		try {
			JSONObject obj = new JSONObject(json);
			String retvalue = obj.getString("retvalue");
			obj.getString("msg");
			obj.getString("trantime");
			return retvalue.trim().equals("000");
		} catch (JSONException e) {
			e.printStackTrace();
			return false;
		}
	}
}