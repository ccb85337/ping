package com.ciric.module.publicloan;

import android.app.Activity;
import android.content.Context;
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
import com.alibaba.fastjson.JSON;
import com.ciric.activity.BaseActivity;
import com.ciric.activity.LoginActivity;
import com.ciric.activity.PLCKActivity;
import com.ciric.activity.R;
import com.ciric.bean.LoginResponse;
import com.ciric.bean.LoginResponseLab;
import com.ciric.db.DBFactory;
import com.ciric.thread.RequestThreadSix;
import com.ciric.util.ActivityManager;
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
	private static String API_QUERY_TICKET_INFO_BY_RFID_CODE = "queryTicketInfoByRFIDCode";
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
	private String orgId;
	private String planid;
	private String epcCode;
	private RfidReader reader;
	private SharedPreferences sp;
	private TextView textView;
	private String type;
	private String moduleType;
	private String userid;
	private String token;
	private String username;
	private View view;
	private boolean isScanning = false;
	private Map<String, String> scanMap = new HashMap();
	private Map<String, CommenBean> basicMap = new HashMap();
	private ArrayList<CommenBean> dataList = new ArrayList<>();
	private Map<String, CommenBean> matchMap = new HashMap();
	private Map<String, CommenBean> uploadMap = new HashMap();
	private PLAPITaskConfirm acf = new PLAPITaskConfirm();
	private Handler handler = new Handler() { // from class: com.ciric.module.publicloan.1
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
					if (isScanning) {//&& value.length() == 20
						String epc = "";
						if (value.length() == 24){
							if (moduleType.equals("2") || moduleType.equals("3")){
								epc = value.substring(3,24);
							}else{
								epc = value.substring(4,24);
							}
						}else {
							epc = value;
						}
						scanMap.put(epc, epc);
						onDataUpdate();
						showNumbers();
						CommenSort.sortByScanStatus(context, myList, myAdapter, dataList, true);
						refreshListView(dataList);
						return;
					}
					return;
				case EXIT /* 513 */:
					lam.stopLoading();
					finish();
					return;
				case DOWNLOAD_SIGNAL /* 801 */:
					if (!lam.isLoadingShowing()) {
						lam.startLoading("load data,please wait!");
					}
					download(type,moduleType);
					return;
				case DOWNLOAD_RETURN /* 802 */:
					if (lam.isLoadingShowing()) {
						lam.stopLoading();
					}
					if (msg.obj != null) {
						Tools.writeLog(context, "[公贷][出库任务请求][返回][" + type + "][1入库2出库3借出4归还5移库]\r\n" + ((String) msg.obj) + "\r\n");
					}
					if (msg.arg1 != -1 && msg.arg1 != -2) {
						analyzeJson((String) msg.obj,epcCode);
						return;
					} else {
						if (msg.arg1 == -2){
							Toast.makeText(context, "三十分钟内未操作，操作超时", Toast.LENGTH_SHORT).show();
							Intent intent = new Intent(PLOutDetailActivity.this, LoginActivity.class);
							startActivity(intent);
							ActivityManager.getInstance().finishActivitys();
						}else {
							Toast.makeText(context, (String)msg.obj, Toast.LENGTH_SHORT).show();
							if (msg.obj.toString().contains("30分钟内未操作")){
								Intent intent = new Intent(PLOutDetailActivity.this, LoginActivity.class);
								startActivity(intent);
								ActivityManager.getInstance().finishActivitys();
							}
							Log.i("12111",(String)msg.obj + msg.arg1);
//							Intent intent = new Intent(PLOutDetailActivity.this, LoginActivity.class);
//							startActivity(intent);
//							ActivityManager.getInstance().finishActivitys();
						}

//					testAJ();
					}
				case LOADDATAREADY /* 803 */:
					basicMap = msg.obj != null ? (Map) msg.obj : null;
					handler.sendEmptyMessage(LOADDATAALL);
					return;
				case LOADDATAALL /* 804 */:
					clearCache();
					onDataInit();
					showNumbers();
					return;
				case UPLOAD_TASK_RETURN /* 1042 */:
					if (lam.isLoadingShowing()) {
						lam.stopLoading();
					}
					if (msg.obj != null) {
						Tools.writeLog(context, "[公贷][出库确认上传][返回][" + type + "][1入库2出库3借出4归还5移库]" + ((String) msg.obj) + "\r\n");
					}
					if (ifServerReturnOK((msg.arg1 <= -1 || msg.obj == null) ? null : (String) msg.obj)) {
						lam.startLoading("返回中，请稍等~");
						em.closeReaderBeforeExit();
						Toast.makeText(context, "数据提交：出库确认成功！", Toast.LENGTH_LONG).show();
						return;
					}
					Toast.makeText(context, "数据提交：出库确认失败！", Toast.LENGTH_LONG).show();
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
		type = getIntent().getStringExtra("type");
		moduleType = getIntent().getStringExtra("moduleType");
		planid = getIntent().getStringExtra("planid");
		epcCode = getIntent().getStringExtra("epcCode");
		initReader();
		initLoadinAnimte();
		initView();
		initData();
		handler.sendEmptyMessage(DOWNLOAD_SIGNAL);
	}

	@Override // android.app.Activity
	protected void onStop() {
		super.onStop();
	}

	@Override // android.app.Activity
	protected void onDestroy() {
		super.onDestroy();
		if (reader != null) {
			reader.closeDevice();
		}
	}

	/* JADX WARN: Type inference failed for: r0v0, types: [com.ciric.module.publicloan.PLOutDetailActivity$2] */
	@Override // android.app.Activity
	protected void onResume() {
		super.onResume();
		new Thread() { // from class: com.ciric.module.publicloan.2
			@Override // java.lang.Thread, java.lang.Runnable
			public void run() {
				super.run();
				reader.openDevice();
			}
		}.start();
	}

	public void initReader() {
		reader = new RfidReader(getApplicationContext(), handler, 28, 20);
	}

	public void initLoadinAnimte() {
		layout = (RelativeLayout) findViewById(R.id.loading_con);
		view = findViewById(R.id.directsend_loading_view);
		animater = (AnimationDrawable) view.getBackground();
		textView = (TextView) findViewById(R.id.msg);
	}

	public void initView() {
		TvTitle = (TextView) findViewById(R.id.inputTitle);
		TvScanedNumber = (TextView) findViewById(R.id.TvScaned);
		TvUnHandlerNumber = (TextView) findViewById(R.id.TvUnhandle);
		TvPlanId = (TextView) findViewById(R.id.TvPlanId);
		BtnBack = (Button) findViewById(R.id.BtnBack);
		BtnScan = (Button) findViewById(R.id.BtnScan);
		BtnSubmit = (Button) findViewById(R.id.BtnSubmit);
		BtnRefresh = (Button) findViewById(R.id.BtnRefresh);
		TvScanedNumber.setOnClickListener(this);
		TvUnHandlerNumber.setOnClickListener(this);
		BtnBack.setOnClickListener(this);
		BtnScan.setOnClickListener(this);
		BtnSubmit.setOnClickListener(this);
		BtnRefresh.setOnClickListener(this);
		myList = (ListView) findViewById(R.id.LvLoan);
		myList.setOnItemClickListener(new AdapterView.OnItemClickListener() { // from class: com.ciric.module.publicloan.3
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
		context = getApplicationContext();
		db = new DBFactory(context);
		sp = getSharedPreferences("var", 0);
		em = new ExitManager(context, reader, handler, EXIT);
		lam = new LoadingAnimationManager(layout, animater, view, textView);
		sp = getSharedPreferences("mySetting", 0);
		myAdapter = new PLAddInAdapter(context, dataList,moduleType);
		myList.setAdapter((ListAdapter) myAdapter);
		myAdapter.notifyDataSetChanged();
		LoginResponse login = LoginResponseLab.get(getApplicationContext()).getLoginResponse();
		orgId = login.getOrgId();
		userid = login.getUserId();
		token = login.getToken();
		username = login.getUsername();
		ip = sp.getString("ipPort", "rsb.pingan.com.cn").toString();
		TvTitle.setText(TitleManager.getTitleNames(type));
		TvPlanId.setText(planid);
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
				handler.sendEmptyMessage(DOWNLOAD_SIGNAL);
				return;
			case R.id.BtnScan /* 2131493078 */:
				if (!isScanning) {
					reader.startRead();
					setButton(BtnScan, true, "停止");
					setButton(BtnSubmit, false, null);
					setButton(BtnRefresh, false, null);
					isScanning = true;
					return;
				}
				reader.stopRead();
				setButton(BtnScan, true, "扫描");
				setButton(BtnSubmit, true, null);
				setButton(BtnRefresh, true, null);
				isScanning = false;
				return;
			case R.id.BtnSubmit /* 2131493080 */:
				if (checkSubmit()) {
					if (!lam.isLoadingShowing()) {
						lam.startLoading("数据上传中");
					}
					onSubmitClick();
					return;
				}
				Toast.makeText(context, "还有实物未扫描", Toast.LENGTH_SHORT).show();
				return;
			default:
				return;
		}
	}

	public void checkExit() {
		if (isScanning) {
			Toast.makeText(getApplicationContext(), "扫描中不能退出", Toast.LENGTH_SHORT).show();
			return;
		}
		if (lam.isLoadingShowing()) {
			Toast.makeText(getApplicationContext(), "请稍候!", Toast.LENGTH_SHORT).show();
		}
		if (em.pressTwiceBackToExit(sp, context)) {
			lam.startLoading("请稍候...");
			em.closeReaderBeforeExit();
		}
	}

	public void setButton(Button btn, boolean enable, String text) {
		btn.setEnabled(enable);
		if (text != null) {
			btn.setText(text);
		}
	}

	public void onDataInit() {
		dataList = new ArrayList<>();
		for (Map.Entry<String, CommenBean> entry : basicMap.entrySet()) {
			Object oj = entry.getValue();
			CommenBean cb = (CommenBean) oj;
			cb.setSelect(false);
			cb.setScaned(false);
			cb.setStatus("待处理");
			dataList.add(cb);
		}
		refreshListView(dataList);
	}

	public void onDataUpdate() {
		for (Map.Entry<String, String> entry : scanMap.entrySet()) {
			Object oj = entry.getKey();
			if (basicMap.containsKey(oj.toString())) {
				CommenBean cb = basicMap.get(oj.toString());
				if (dataList.contains(cb)) {
					CommenBean mycb = dataList.get(dataList.indexOf(cb));
					if (!mycb.isScaned() && !mycb.isBind()) {
						mycb.setSelect(true);
						mycb.setScaned(true);
						mycb.setStatus("已扫描");
						matchMap.put(mycb.getEpccode(), mycb);
					}
				}
			}
		}
		refreshListView(dataList);
	}

	public void clearCache() {
		dataList.clear();
		scanMap.clear();
		matchMap.clear();
	}

	public void showNumbers() {
		String str;
		TvUnHandlerNumber.setText((dataList == null || matchMap == null) ? "0" : String.valueOf(dataList.size() - matchMap.size()));
		TextView textView = TvScanedNumber;
		if (matchMap != null) {
			str = String.valueOf(matchMap.size());
		} else {
			str = "0";
		}
		textView.setText(str);
	}

	public boolean checkSubmit() {
		Iterator<CommenBean> it = dataList.iterator();
		while (it.hasNext()) {
			CommenBean cb = it.next();
			if (!cb.scaned) {
				return false;
			}
		}
		return true;
	}

	public void onSubmitClick() {
		uploadMap.clear();
		getUplaodData();
		Tools.writeLog(context, "[公贷][出库上传确认][请求][" + type + "][1入库2出库3借出4归还5移库]" + JSON.toJSONString(acf) + "\r\n");
		sender(JSON.toJSONString(acf), API_INOUTTASK_UPLOAD, UPLOAD_TASK_RETURN);
	}

	public void getUplaodData() {
		acf = new PLAPITaskConfirm();
		ArrayList<PLApplyBean> applyList = new ArrayList<>();
		for (Map.Entry<String, CommenBean> entry : matchMap.entrySet()) {
			Object oj = entry.getKey();
			String epc = oj.toString();
			CommenBean cb = matchMap.get(epc);
			if (cb.isScaned() && cb.isSelect()) {
				PLApplyBean ab = new PLApplyBean();
				ab.setRfidCode(cb.getEpccode());
				ab.setTaskId(planid);
				applyList.add(ab);
			}
		}
		acf.setApplys(applyList);
		acf.setOpType(type);
		acf.setModuleType(moduleType);
		acf.setUserId(userid);
		acf.setToken(token);
		acf.setUserName(username);
	}

	public void sender(String json, String api, int callback) {
		RequestThreadSix t = new RequestThreadSix("inXml", json, "http://com/znwg/server/mobile/MobileService/", api, ip, handler, callback);
		t.start();
	}

	public void download(String type,String moduleType) {
//		String data = "{\"userName\":\"" + username + "\",\"userId\":\"" + userid + "\",\"orgId\":\"" + orgId + "\",\"opType\":\"" + type + "\",\"taskId\":\"" + planid + "\"}";
		String data = "{\"userName\":\"" + username + "\",\"userId\":\""
				+ userid + "\",\"token\":\"" + token + "\",\"opType\":\"" + type + "\",\"moduleType\":\"" + moduleType + "\",\"rfidCode\":\""+epcCode+"\"}";
		Tools.writeLog(context, "[公贷][出库下载请求][" + type + "][1入库2出库3借出4归还5移库]" + data + "\r\n");
		sender(data, API_QUERY_TICKET_INFO_BY_RFID_CODE, DOWNLOAD_RETURN);
	}

	public void analyzeJson(String json,String epcCode) {
		if (json != null) {
			PLJsonFactory pjf = new PLJsonFactory(context, handler, LOADDATAREADY);
			pjf.callBack_getAddInTask(json,epcCode);
		}
	}

	public void testAJ() {
		Log.e("json", "null");
		InputStream inputStream = getResources().openRawResource(R.raw.publicloan_in);
		String tJson = InventoryUtil.getString(inputStream);
		Log.e("data", tJson);
		PLJsonFactory pjf = new PLJsonFactory(context, handler, LOADDATAREADY);
		pjf.callBack_getAddInTask(tJson,epcCode);
	}

	public void refreshListView(ArrayList<CommenBean> list) {
		myAdapter = new PLAddInAdapter(context, list,moduleType);
		myList.setAdapter((ListAdapter) myAdapter);
		myAdapter.notifyDataSetChanged();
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