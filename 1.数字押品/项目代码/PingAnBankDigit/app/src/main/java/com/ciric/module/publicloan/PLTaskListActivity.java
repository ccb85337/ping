package com.ciric.module.publicloan;
import java.io.InputStream;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.Iterator;
import java.util.Map;
import org.json.JSONException;
import org.json.JSONObject;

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
import com.ciric.util.Tools;
import com.szcatic.common.Constants;
import com.szcatic.common.ExitManager;
import com.szcatic.common.LoadingAnimationManager;
import com.tangjn.mydialog.DialogConfirm;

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
import android.view.Window;
import android.widget.AdapterView;
import android.widget.Button;
import android.widget.LinearLayout;
import android.widget.ListView;
import android.widget.RelativeLayout;
import android.widget.TextView;
import android.widget.Toast;

/**
 * <p>
 * 
 * @author tangjn
 *         </p>
 *         <p>
 * @date 2017-7-21
 *       </p>
 */
public class PLTaskListActivity extends BaseActivity implements
		View.OnClickListener
{
	// loading animate:background
	private RelativeLayout layout;
	// loading animate:drawable
	private AnimationDrawable animater;
	// loading animate:view
	private View view;
	// loading animate:textview
	private TextView textView;

	private static final int EXIT = 0x111;
	// handler flag
	private static final int LOADDATAREADY = 0x323;
	private static final int DOWNLOAD_RETURN = 0x322;
	private static final int DOWNLOAD_SIGNAL = 0x321;
	private static final int REVOKE_RETURN = 0x444;
	// applicationcontext
	private Context context;
	// var
	private SharedPreferences sp;
	// exit manager
	private ExitManager em;
	// animate manager
	private LoadingAnimationManager lam;
	// type
	private String type;
	private String moduleType;
	private String module;
	// view
	private TextView TvListInfo;
	private Button BtnBack;
	private Button BtnRefresh;

	// maps
	private Map<String, CommenBean> basicMap = new HashMap<String, CommenBean>();
	private ArrayList<CommenBean> dataList = new ArrayList<CommenBean>();
	// Adapter
	private PLTaskListAdapter myAdapter;
	private ListView myList;
	// DB
	DBFactory db;
	// User
	private String orgId;
	private String userid;
	private String token;
	private String username;
	private String ip;

	// API
	private static String API_INOUTTASK_DOWNLOAD = "taskDownLoad";
	private static String API_REVOKE = "ticketTaskCancel";
	//
	DialogConfirm dc;
	//
	private Button BtnRevoke;
	private LinearLayout llRevokePanel;
	private Button BtnRevokeSubmit;
	private static boolean isRevoke = false;
	private TextView inputTitle;

	private Handler handler = new Handler()
	{
		@Override
		public void handleMessage(Message msg)
		{
			super.handleMessage(msg);
			switch (msg.what)
			{
			/****
			 * 退出activity
			 */
			case EXIT:
				if(lam.isLoadingShowing())
				{
					lam.stopLoading();
				}
				finish();
				break;
			/****
			 * 响应下载信号入口
			 */
			case DOWNLOAD_SIGNAL: // loading animation start
				if (!lam.isLoadingShowing())
				{
					lam.startLoading(Constants.LOADING_DATA);
				}
				download(type,moduleType);
				break;
			/****
			 * 解析下载的数据
			 */
			case DOWNLOAD_RETURN: // loading animation stop
				if (lam.isLoadingShowing())
				{
					lam.stopLoading();
				}
				if (msg.obj != null)
				{
//					Log.e("httpsLog",(String)msg.obj);
					Tools.writeLog(context, "[" + module + "][入库申请单列表请求][返回][" + type
							+ "][1入库2出库3借出4归还5移库]\r\n" + (String) msg.obj
							+ "\r\n");
				}
				if (msg.arg1 != -1 && msg.arg1 != -2)
				{
					analyzeJson((String) msg.obj);
				}
				// -- this branch for test,delete it when released version
				else
				{
					if (msg.arg1 == -2){
						Toast.makeText(context, "三十分钟内未操作，操作超时", Toast.LENGTH_SHORT).show();
						Intent intent = new Intent(PLTaskListActivity.this, LoginActivity.class);
						startActivity(intent);
						ActivityManager.getInstance().finishActivitys();
					}else {
						Toast.makeText(context, (String)msg.obj, Toast.LENGTH_SHORT).show();
						if (msg.obj.toString().contains("30分钟内未操作")){
							Intent intent = new Intent(PLTaskListActivity.this, LoginActivity.class);
							startActivity(intent);
							ActivityManager.getInstance().finishActivitys();
						}
						Log.i("12111",(String)msg.obj + msg.arg1);
//						Intent intent = new Intent(PLTaskListActivity.this, LoginActivity.class);
//						startActivity(intent);
//						ActivityManager.getInstance().finishActivitys();
					}

//					testAJ();
				}
				break;
			/****
			 * 将解析到的数据加载到UI中
			 */
			case LOADDATAREADY: // get data
				basicMap = msg.obj != null ? (Map<String, CommenBean>) msg.obj
						: null;
				clearCache();
				if(basicMap!=null)
				{
					onDataInit();
				}
				refreshListView(dataList);
				break;
			/****
			 * 撤销返回结果
			 */
			case REVOKE_RETURN:
				if(msg.obj!=null){
					String revoke = (String)msg.obj;
					Log.e("撤销结果：",revoke);
					try
					{
						JSONObject obj = new JSONObject(revoke);
						Tools.writeLog(context, "[撤销][返回]"+(String)msg.obj);
						if(!obj.isNull("retvalue"))
						{
							String ret = obj.getString("retvalue");
							if(ret.equals("000"))
							{
								Toast.makeText(context, "撤销成功", Toast.LENGTH_SHORT).show();
							}else{
								Toast.makeText(context, "撤销失败", Toast.LENGTH_SHORT).show();
							}
						}
					} catch (JSONException e)
					{
						// TODO Auto-generated catch block
						e.printStackTrace();
					}
				}
				if(lam.isLoadingShowing())
				{
					lam.stopLoading();
				}
				handler.sendEmptyMessage(DOWNLOAD_SIGNAL);
				break;
			}
		}
	};

	public void clearCache()
	{
		dataList.clear();
	}

	public void onDataInit()
	{
		dataList = new ArrayList<CommenBean>();
		Iterator it = basicMap.entrySet().iterator();
		while (it.hasNext())
		{
			Map.Entry<String, Object> entry = (Map.Entry) it.next();
			Object oj = entry.getValue();
			CommenBean cb = (CommenBean) oj;
			cb.setStatus("待处理");
			dataList.add(cb);
		}
	}

	@Override
	protected void onCreate(Bundle savedInstanceState)
	{
		super.onCreate(savedInstanceState);
		setContentView(R.layout.activity_publicloan_tasklist);
		type = getIntent().getStringExtra("type");
		moduleType = getIntent().getStringExtra("moduleType");
		inputTitle = (TextView)findViewById(R.id.inputTitle);
		if (moduleType.equals("1")){
			module = "公贷";
			inputTitle.setText("公贷押品管理");
		}else if (moduleType.equals("2")){
			module = "零售押品";
			inputTitle.setText("零售押品管理");
		}
		initLoadinAnimte();
		initView();
		initData();
	}

	@Override
	protected void onStop()
	{
		super.onStop();
	}

	@Override
	protected void onDestroy()
	{
		super.onDestroy();
	}

	@Override
	protected void onResume()
	{
		super.onResume();
		// 请求下载数据
		handler.sendEmptyMessage(DOWNLOAD_SIGNAL);
	}

	public void initLoadinAnimte()
	{
		layout = (RelativeLayout) findViewById(R.id.loading_con);
		view = (View) findViewById(R.id.directsend_loading_view);
		animater = (AnimationDrawable) view.getBackground();
		textView = (TextView) findViewById(R.id.msg);
	}

	public void initView()
	{
		TvListInfo = (TextView) findViewById(R.id.TvTaskListTitleInfo);
		BtnBack = (Button) findViewById(R.id.BtnBack);
		BtnRefresh = (Button) findViewById(R.id.BtnRefresh);
		BtnRevoke = (Button) findViewById(R.id.BtnShowRevoke);

		BtnRevokeSubmit = (Button) findViewById(R.id.BtnRevokeSubmit);
		llRevokePanel = (LinearLayout) findViewById(R.id.myRevokePanel);

		BtnBack.setOnClickListener(this);
		BtnRefresh.setOnClickListener(this);
		BtnRevoke.setOnClickListener(this);
		BtnRevokeSubmit.setOnClickListener(this);

		myList = (ListView) findViewById(R.id.LvLoan);

		myList.setOnItemClickListener(new AdapterView.OnItemClickListener()
		{
			public void onItemClick(AdapterView<?> parent, View view,
					final int position, long id)
			{
				if(isRevoke)
				{
					dataList.get(position).setSelect(true);
					refreshListView(dataList);
				}else{
					lam.startLoading(Constants.LOADING_DATA);
					
					CommenBean cb = dataList.get(position);
					String planId = cb.getPlanid();
					String epcCode = cb.getEpccode();
					String businessType = cb.getBusinessType();
					switch(Integer.parseInt(type))
					{
					case 1: //入库
						Intent intent1 = new Intent(PLTaskListActivity.this,PLInDetailActivity.class);
						intent1.putExtra("planid", planId);
						intent1.putExtra("epcCode",epcCode);
						intent1.putExtra("type", type);
						intent1.putExtra("moduleType",moduleType);
						intent1.putExtra("businessType",businessType);
						startActivity(intent1);
						break;
					case 2: //出库
						Intent intent2 = new Intent(PLTaskListActivity.this,PLOutDetailActivity.class);
						intent2.putExtra("planid", planId);
						intent2.putExtra("epcCode",epcCode);
						intent2.putExtra("type", type);
						intent2.putExtra("moduleType",moduleType);
						intent2.putExtra("businessType",businessType);
						startActivity(intent2);
						
						break;
					case 3: //借出
						Intent intent3 = new Intent(PLTaskListActivity.this,PLOutDetailActivity.class);
						intent3.putExtra("planid", planId);
						intent3.putExtra("epcCode",epcCode);
						intent3.putExtra("type", type);
						intent3.putExtra("moduleType",moduleType);
						intent3.putExtra("businessType",businessType);
						startActivity(intent3);
						break;
					case 4: //归还
						Intent intent4 = new Intent(PLTaskListActivity.this,PLInDetailActivity.class);
						intent4.putExtra("planid", planId);
						intent4.putExtra("epcCode",epcCode);
						intent4.putExtra("type", type);
						intent4.putExtra("moduleType",moduleType);
						intent4.putExtra("businessType",businessType);
						startActivity(intent4);
						break;
					case 5: //移库 相当于出库
						Intent intent5 = new Intent(PLTaskListActivity.this,PLOutDetailActivity.class);
						intent5.putExtra("planid", planId);
						intent5.putExtra("epcCode",epcCode);
						intent5.putExtra("type", type);
						intent5.putExtra("moduleType",moduleType);
						intent5.putExtra("businessType",businessType);
						startActivity(intent5);
						break;
					}
				}
				
			}
		});
	}

	public void initData()
	{
		context = getApplicationContext();
		db = new DBFactory(context);
		sp = getSharedPreferences("var", Context.MODE_PRIVATE);
		lam = new LoadingAnimationManager(layout, animater, view, textView);
		sp = getSharedPreferences("mySetting", Context.MODE_PRIVATE);
		myAdapter = new PLTaskListAdapter(context, dataList);
		myList.setAdapter(myAdapter);
		myAdapter.notifyDataSetChanged();
		// 获取登录信息
		LoginResponse login = LoginResponseLab.get(getApplicationContext())
				.getLoginResponse();
		orgId = login.getOrgId();
		userid = login.getUserId();
		token = login.getToken();
		username = login.getUsername();
		ip = sp.getString("ipPort", "rsb.pingan.com.cn").toString();
		// 设置副标题
		TvListInfo.setText(TitleManager.getTitleNames(type) + " > 申请单列表");
	}

	@Override
	public boolean onKeyDown(int keyCode, KeyEvent event)
	{
		if (keyCode == KeyEvent.KEYCODE_BACK)
		{
			// KEY_BACK
			if(lam.isLoadingShowing()){
				lam.stopLoading();
			}
			handler.sendEmptyMessage(EXIT);
			return true;
		} else if (keyCode == 131)
		{
			// Key F1 scan position
			onButtonPressed(R.id.BtnScan);
		} else if (keyCode == 132)
		{
			// Key F2 scan obj
			onButtonPressed(R.id.BtnScan);
		}
		return false;
	}

	public void onClick(View v)
	{
		switch (v.getId())
		{
		case R.id.BtnBack:
			onButtonPressed(R.id.BtnBack);
			break;
		case R.id.BtnRefresh:
			onButtonPressed(R.id.BtnRefresh);
			break;
		case R.id.BtnShowRevoke:
			onButtonPressed(R.id.BtnShowRevoke);
			break;
		case R.id.BtnRevokeSubmit:
			onButtonPressed(R.id.BtnRevokeSubmit);
			break;
		}
	}

	public void onButtonPressed(int btnId)
	{
		switch (btnId)
		{
		case R.id.BtnBack:
			handler.sendEmptyMessage(EXIT);
			break;
		case R.id.BtnRefresh:
			handler.sendEmptyMessage(DOWNLOAD_SIGNAL);
			break;
		case R.id.BtnShowRevoke:
			onRevoke();
			break;
		case R.id.BtnRevokeSubmit:
			openRevokeWindow(getRevokeJson());
			break;
		}
	}

	public void sender(String json, String api, int callback)
	{
		RequestThreadSix t = new RequestThreadSix("inXml", json,
				"http://com/znwg/server/mobile/MobileService/", api, ip,
				handler, callback);
		t.start();
	}

	public void download(String type,String moduleType)
	{
		String data = "{\"userName\":\"" + username + "\",\"userId\":\""
				+ userid + "\",\"token\":\""
				+ token + "\",\"orgId\":\"" + orgId + "\",\"moduleType\":\"" + moduleType + "\",\"opType\":\""
				+ type + "\"}";
		Tools.writeLog(context, "[" + module + "][入库申请单列表请求][发送][" + type
				+ "][1入库2出库3借出4归还5移库]\r\n" + data + "\r\n");
		Log.e("httpsLog",data);

		//测试
//		testAJ();
//		lam.stopLoading();

		sender(data, API_INOUTTASK_DOWNLOAD, DOWNLOAD_RETURN);
	}

	public void analyzeJson(String json)
	{
		if (null != json)
		{
			PLJsonFactory pjf = new PLJsonFactory(context, handler,
					LOADDATAREADY);
			pjf.callBack_getAddInList(json);
		}
	}

	public void testAJ()
	{
		Log.e("json", "null");
		InputStream inputStream = getResources().openRawResource(
				R.raw.publicloan_in);
		String tJson = InventoryUtil.getString(inputStream);
		Log.e("data", tJson);
		PLJsonFactory pjf = new PLJsonFactory(context, handler, LOADDATAREADY);
		pjf.callBack_getAddInList(tJson);
	}

	public void refreshListView(ArrayList<CommenBean> list)
	{
		myAdapter = new PLTaskListAdapter(context, list);
		myList.setAdapter(myAdapter);
		myAdapter.notifyDataSetChanged();
	}
	
	
	
	public void onRevoke(){
		if(isRevoke==false)
		{
			BtnRevoke.setText("取消");
			isRevoke = true;
			llRevokePanel.setVisibility(View.VISIBLE);
			refreshListView(dataList);
		}
		else{
			BtnRevoke.setText("撤销");
			isRevoke = false;
			llRevokePanel.setVisibility(View.GONE);
			clearRevokeBuffer();
			refreshListView(dataList);
		}
	}
	
	public void clearRevokeBuffer(){
		for(int i=0;i<dataList.size();i++)
		{
			dataList.get(i).setSelect(false);
		}
	}
	
	public void openRevokeWindow(final String json){
		final DialogConfirm dialogConfirm = new DialogConfirm(PLTaskListActivity.this,0.98,0.8);
		dialogConfirm.requestWindowFeature(Window.FEATURE_NO_TITLE);
		dialogConfirm.setCancelable(false);
		dialogConfirm.show();
		dialogConfirm.setInfo("您确定要撤销所选的任务吗?");
		dialogConfirm.setOnClicklistener(new DialogConfirm.OnClickListener(){
			public void ok() {
				//close dialog
				doRevoke(json);
		    	dialogConfirm.dismiss();  	        	
			}
			
			public void cancle(){
				//close dialog
				dialogConfirm.dismiss();
			}
			
		});
	}
	
	public String getRevokeJson(){
		ArrayList<PLRevokeApplyId> idList = new ArrayList<PLRevokeApplyId>();
		for(int i=0;i<dataList.size();i++)
		{
			CommenBean cb = dataList.get(i);
			if(cb.isSelect())
			{
				PLRevokeApplyId pid = new PLRevokeApplyId();
				pid.setApplyid(cb.getPlanid());
				idList.add(pid);
			}
		}
		PLRevoke  pr = new PLRevoke();
		pr.setUserId(userid);
		pr.setUsername(username);
		pr.setApplyids(idList);
		//转换为json字符串
		return JSON.toJSONString(pr);
	}
	
	public void doRevoke(String json){
		lam.startLoading("请稍候~");
		Tools.writeLog(context, "[撤销][请求]" + json + "\r\n");
		Log.e("revoke",json);
		sender(json, API_REVOKE, REVOKE_RETURN);
	}
}