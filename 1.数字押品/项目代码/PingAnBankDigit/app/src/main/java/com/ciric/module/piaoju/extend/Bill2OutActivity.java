package com.ciric.module.piaoju.extend;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.Iterator;
import java.util.Map;
import java.util.Map.Entry;
import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;
import com.alibaba.fastjson.JSON;
import com.ciric.activity.BaseActivity;
import com.ciric.activity.R;
//import com.ciric.adapter.BillAdapter;
import com.ciric.bean.AccTaskRequest;
import com.ciric.bean.Account;
import com.ciric.bean.AccountApply;
import com.ciric.bean.AccountUploadConfirm;
import com.ciric.bean.LoginResponse;
import com.ciric.bean.LoginResponseLab;
import com.ciric.bean.bill.BillApply;
import com.ciric.bean.bill.BillUploadConfirm;
import com.ciric.thread.RequestThreadFive;
import com.ciric.thread.RequestThreadFour;
import com.ciric.thread.RequestThreadTwo;
import com.ciric.util.CommonUtil;
import com.ciric.util.InventoryUtil;
import com.ciric.util.RfidReader;
import com.ciric.util.Sound;
import com.ciric.util.StaticUtil;
import com.ciric.util.Tools;
import rfid.lib.client.RfidClient;
import android.app.Activity;
import android.app.AlertDialog;
import android.content.Context;
import android.content.DialogInterface;
import android.content.Intent;
import android.content.SharedPreferences;
import android.graphics.Color;
import android.graphics.drawable.AnimationDrawable;
import android.media.AudioManager;
import android.media.SoundPool;
import android.os.Bundle;
import android.os.Handler;
import android.os.Message;
import android.util.Log;
import android.view.KeyEvent;
import android.view.View;
import android.widget.AdapterView;
import android.widget.AdapterView.OnItemLongClickListener;
import android.widget.Button;
import android.widget.LinearLayout;
import android.widget.ListView;
import android.widget.RadioButton;
import android.widget.RadioGroup;
import android.widget.RelativeLayout;
import android.widget.TextView;
import android.widget.Toast;
import android.widget.AdapterView.OnItemClickListener;
import android.widget.RadioGroup.OnCheckedChangeListener;

public class Bill2OutActivity extends BaseActivity
{
	private Button inShTagScanBtn;// 实物扫描按钮
	private Button inShSubmitBtn;// 提交按钮
	private Button inShReturnBtn;// 顶部的返回按钮
	private TextView TvApplyInfo;
	private LinearLayout llBtnBlock;
	private LinearLayout llEtBlock;
	private LinearLayout llTvBlock1;
	private LinearLayout llTvBlock2;
	private TextView tagsSizeTV;// 扫描到的标签总数TextView
	private TextView unDealTagsSizeTV;// 未处理的标签总数
	private TextView inputTitleTV;
	private RadioGroup taskRG;// 单选框
	private RadioButton finishRB;// 查看完成的单选按钮
	private RadioButton unfinishRB;// 查看未完成的单选按钮
	//
	private ListView accList = null;
	private String HTTPIP = "10.14.22.211:80";
	private SharedPreferences preferences;
	private String OPTYPE = "";
	private String PAWNTYPE = "";
//	private String APPLYID = "";
	private Bill2Adapter accAdapter = null;// ListView适配器
	private ArrayList<Account> accounts = new ArrayList<Account>();
	private ArrayList<Account> accountsFinish = new ArrayList<Account>();
//	private ArrayList<AccountApply> bindingApplyidTags = new ArrayList<AccountApply>();
	private ArrayList<Bill2Apply> bindingApplyidTags = new ArrayList<Bill2Apply>();
	private Map<String, String> applyMap = new HashMap<String, String>();
	// 扫描的数据
	private RfidClient rfid;
	// private ScanBase scan;
	private Map<String, Integer> scan_map;
	// 主线程处理标记
	private static int TASKDOWNLOAD = 0x3301;
	private static int TASKTODB = 0x3302;
	private static int TASKFROMDB = 0x3303;
	private static int SCAN = 0x02;
	private static int UPLOADTASK = 0x3305;
	private static int UPLOADPOSITION = 0x3306;
	private static int CLOSESINGNAL = 0x3307;
	private static int UPLOADTASKCANCEL = 0x3311;
	// 等待动画相关
	// private RelativeLayout loadingCon;
	// private AnimationDrawable loadingAnimation;
	// private View DirectInitLoading;
	//
	private Bill2DBFactory dbFactory;
	private Context mContext;
	private boolean tagFlag = false;// 确定扫描的是实物标签
	private static String SHELVEFALG = "F";// 货架位标签的标志
	private boolean inShTagScanState = false;// 实物按钮状态，是扫描中还是不在扫描
	private AlertDialog.Builder alert;
	//
	private SoundPool soundPool;
	//
	private boolean notevibrate;
	private boolean notemusic;

	/**
	 * ANIMATIOIN_* use for loading animation
	 */
	private RelativeLayout ANIMATION_loadingCon;
	private AnimationDrawable ANIMATION_loadingAnimation;
	private View ANIMATION_loadingView;
	private TextView ANIMATION_loadingInfo;
	/**
	 * 
	 */
	private String INFO_downloading = "盘点任务下载中...";
	private String INFO_wait = "努力加载中，请稍候...";
	private String INFO_exitting = "退出中，请稍候...";
	private String INFO_loadingdata = "努力加载中...";
	private String INFO_scanning_cannot_back = "正在扫描！退出前请停止扫描!";
	/**
	 * exit
	 */
	private static int EXIT = 0x1021;
	private RfidReader reader;
	
	private RelativeLayout opPanle;
	private Button btnRevokeDo;
	private LinearLayout llRevokePanel;
	private TextView txtRevokeInfo;
	private Button btnRevokeSubmit;
	private boolean isDoRevoke = false;
	private ArrayList<Bill2RevokeApplyId> revokeIds = new ArrayList<Bill2RevokeApplyId>();
	
	private Handler accOutHandler = new Handler()
	{
		@Override
		public void handleMessage(Message msg)
		{
			// TODO Auto-generated method stub
			super.handleMessage(msg);
			/****
			 * 从数据库中获取所需要的数据并进行数据展示
			 */
			if (msg.what == TASKFROMDB)
			{
				getDownDataFromDB();
				InventoryUtil.stopLoadingAnimate(ANIMATION_loadingCon,
						ANIMATION_loadingAnimation, ANIMATION_loadingView);
				// stopLoadingAnimate();
				Log.e("hello", "hello");
				// AnimateUtil.stopLoadingAnimate(loadingCon, loadingAnimation,
				// DirectInitLoading);
			}
			/*******
			 * 扫描
			 */
			else if (msg.what == SCAN)
			{
				String ret = (String) msg.obj;
				Log.e("ret", ret);
				String data = "";
				String[] datas = ret.split("--BB--");
				if (datas != null && datas.length == 3)
				{
					data = datas[1];
				} else
				{
					data = ret;
				}
				// String data=msg.obj.toString();//获得扫描数据
				// Log.e("data",data);
				// System.out.println("扫描到数据: " + data);
				if (tagFlag)
				{// 扫描实物标签
					String temp = data.substring(0, 1);
					if (SHELVEFALG.equals(temp))
					{// 读到的是货架位标签
						// play sound
						// soundPool.play(1,1, 1, 0, 0, 1);
					} else
					{// 实物标签
						if (data.length() == 24)
						{
							// Sound.callAlarm(getApplicationContext());//声音提醒
							// 1、截取标签后21位得到实物标签
							String tagId = data.substring(8, 24);// 货架位标签截取前六位
							System.out.println("新的标签：" + tagId);
							// 2、改变界面的标签状态位已经扫描,但是不改变数据库里的状态
							updateNowListTags(tagId);
							// 3、更新界面上已扫描的标签的总数
							updateScanTagsSize();
							// 4、更新界面上待处理标签总数
							updateUndealTagsSize();
							Log.e("mytag", tagId);
						} else
						{
							// Toast.makeText(InputAndShelveActivity.this,
							// "实物标签出错!", 1000).show();
							Log.e("??", data);
						}
					}
				}

			}
			/*****
			 * 获取需要上传的任务数据
			 */
			else if (msg.what == UPLOADTASK)
			{
				String ret = msg.obj.toString();
				Log.e("上传返回：", ret);
				Tools.writeLog(mContext, "[" + OPTYPE + "][" + PAWNTYPE
						+ "]上传返回:" + ret + "\r\n");
				if (msg.arg1 == -1)
				{
					Toast.makeText(mContext, msg.obj.toString(), Toast.LENGTH_LONG)
							.show();
					// 错误提示音
					if (notemusic)
						Sound.failure(mContext);
					// 以下内容用于测试
					 updateDBAndList();
					 whenClose();
				} else
				{
					// 未发生异常
					JSONObject obj;
					try
					{
						obj = new JSONObject(ret);
						String retvalue = obj.getString("retvalue");
						String ms = obj.getString("msg");
						String tran_time = obj.getString("trantime");
						if (retvalue.equals("000")||retvalue.equals("200"))
						{
							// 成功的声音
							if (notemusic)
								Sound.success(mContext);
							// 确认成功
							Toast.makeText(getApplicationContext(), ms,
									Toast.LENGTH_LONG).show();
							// 修改数据库
							updateDBAndList();
							//
							whenClose();
						} else
						{
							// 确认失败
							// 失败的震动
							if (notevibrate)
								Sound.vibrate_ms(mContext, 1000);
							if (notemusic)
								Sound.failure(mContext);
						}
					} catch (JSONException e)
					{
						// TODO Auto-generated catch block
						e.printStackTrace();
					}
				}
			} else if (msg.what == CLOSESINGNAL)
			{
				Log.e("singnal", "stop");
				// stopAnimateLoadingData();
				Bill2OutActivity.this.finish();
			} else if (msg.what == EXIT)
			{
				Bill2OutActivity.this.finish();
			}else if(msg.what == UPLOADTASKCANCEL){
				String ret = msg.obj.toString();
				Log.e("提交撤销返回：", ret);
				Tools.writeLog(mContext, "[" + OPTYPE + "][" + PAWNTYPE
						+ "]撤销上传返回:" + ret + "\r\n");
				if (msg.arg1 == -1)
				{
					Toast.makeText(mContext, msg.obj.toString(), Toast.LENGTH_LONG)
							.show();
					// 错误提示音
					if (notemusic)
						Sound.failure(mContext);
					// 以下内容用于测试
//					whenCancleOK();
//					clearBuffer();
				} else
				{
					// 未发生异常
					JSONObject obj;
					try
					{
						obj = new JSONObject(ret);
						String retvalue = obj.getString("retvalue");
						String ms = obj.getString("msg");
						String tran_time = obj.getString("trantime");
						if (retvalue.equals("000"))
						{
							// 成功的声音
							if (notemusic)
								Sound.success(mContext);
							// 确认成功
							Toast.makeText(getApplicationContext(), ms,
									Toast.LENGTH_LONG).show();
							// 修改数据库
							whenCancleOK();
							clearBuffer();
						} else
						{
							if (notevibrate)
								Sound.vibrate_ms(mContext, 1000);
							if (notemusic)
								Sound.failure(mContext);
						}
					} catch (JSONException e)
					{
						// TODO Auto-generated catch block
						e.printStackTrace();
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
		setContentView(R.layout.activity_bill2_inout);
		preferences = getSharedPreferences("mySetting", Context.MODE_PRIVATE);
		inputTitleTV = (TextView) findViewById(R.id.inputTitle);
		OPTYPE = getIntent().getStringExtra("optype");// 从上一个activity传回的数据
		PAWNTYPE = getIntent().getStringExtra("type");
//		APPLYID = getIntent().getStringExtra("applyid");
		Log.e("OPTYPE",OPTYPE);
		Log.e("PAWNTYPE",PAWNTYPE);
//		Log.e("APPLYID",APPLYID);
		if(PAWNTYPE.equals(StaticUtil.ACCOUNTTYPE_PJ2)){
			if(OPTYPE.equals(StaticUtil.OPTYPEBILLINPUT)){
				inputTitleTV.setText("商票/银票入库");
			}else if(OPTYPE.equals(StaticUtil.OPTYPEBILLOUT)){
				inputTitleTV.setText("商票/银票出库");
			}else if(OPTYPE.equals(StaticUtil.OPTYPEBILLADD)){
				inputTitleTV.setText("资料补充");
			}
		}
		initView();
		initData();
	}

	// 初始化rfid
	private void initRfid()
	{
		// rfid = RfidClient.getInstance(this);
		// scan = new ScanBase(getApplicationContext(), rfid, accOutHandler);
	}

	public void initView()
	{
		inShTagScanBtn = (Button) findViewById(R.id.inShTagScanBtn);// 实物扫描按钮
		inShSubmitBtn = (Button) findViewById(R.id.inShSubmitBtn);// 提交按钮
		inShReturnBtn = (Button) findViewById(R.id.inShReturnBtn);// 顶部的返回按钮
		TvApplyInfo = (TextView) findViewById(R.id.TvApplyIdInfo);

		llBtnBlock = (LinearLayout) findViewById(R.id.insh_rel1_rel2);
		llEtBlock = (LinearLayout) findViewById(R.id.insh_rel1_rel1_ll2);
		llTvBlock1 = (LinearLayout) findViewById(R.id.insh_rel1_rel1_ll3);
		llTvBlock2 = (LinearLayout) findViewById(R.id.insh_rel1_rel1_ll4);
		// TextView绑定
		tagsSizeTV = (TextView) findViewById(R.id.insh_rel1_rel1_ll3_tv2);// 扫描到的标签总数TextView
		unDealTagsSizeTV = (TextView) findViewById(R.id.insh_rel1_rel1_ll4_tv2);// 待处理的标签总数TextView
		// RadioGroup，RadioButton绑定
		taskRG = (RadioGroup) findViewById(R.id.insh_rel1_rel1_ll1_rg);// 单选框
		finishRB = (RadioButton) findViewById(R.id.insh_rel1_rel1_ll1_rb2);// 查看完成的单选按钮
		unfinishRB = (RadioButton) findViewById(R.id.insh_rel1_rel1_ll1_rb1);// 查看未完成的单选按钮
		// listview
		accList = (ListView) findViewById(R.id.lvAccount);
		// 动画相关
		// loadingCon = (RelativeLayout)findViewById(R.id.loading_con);
		// DirectInitLoading = (View)findViewById(R.id.directsend_loading_view);
		// 设置显示单号
//		TvApplyInfo.setText("申请流水号：" + APPLYID);
		
		btnRevokeDo = (Button)findViewById(R.id.revoke);
		llRevokePanel = (LinearLayout)findViewById(R.id.revokePanel);
		txtRevokeInfo = (TextView)findViewById(R.id.revokeInfo);
		btnRevokeSubmit = (Button)findViewById(R.id.revokeSubmit);
		opPanle = (RelativeLayout)findViewById(R.id.insh_rel1);

		ANIMATION_loadingCon = (RelativeLayout) findViewById(R.id.loading_con);
		ANIMATION_loadingView = (View) findViewById(R.id.directsend_loading_view);
		ANIMATION_loadingAnimation = (AnimationDrawable) ANIMATION_loadingView
				.getBackground();
		ANIMATION_loadingInfo = (TextView) findViewById(R.id.loading_info);
		/*****
		 * 监听扫描实物按钮
		 */
		inShTagScanBtn.setOnClickListener(new View.OnClickListener()
		{
			public void onClick(View arg0)
			{
				// TODO Auto-generated method stub
				if (!inShTagScanState)
				{
					try
					{
						reader.startRead();
					} catch (Exception e)
					{
						e.printStackTrace();
						return;
					}
					inShTagScanBtn.setText("停止");
					// scan.startScan();

					tagFlag = true;
					inShTagScanState = true;

				} else
				{
					try
					{
						reader.stopRead();
					} catch (Exception e)
					{
						e.printStackTrace();
						return;
					}
					inShTagScanBtn.setText("扫描\n实物");
					// scan.stopScan();

					tagFlag = false;
					inShTagScanState = false;
					inShTagScanBtn
							.setBackgroundResource(R.drawable.btn_acc_op_normal);
					inShTagScanBtn.setTextColor(Color.rgb(0, 171, 243));

					inShSubmitBtn
							.setBackgroundResource(R.drawable.btn_acc_op_pressed);
					inShSubmitBtn.setTextColor(Color.WHITE);
				}
			}
		});

		/*********
		 * 监听提交按钮
		 */
		inShSubmitBtn.setOnClickListener(new View.OnClickListener()
		{
			public void onClick(View arg0)
			{
				// TODO Auto-generated method stub
				if (inShTagScanState)
				{
					Toast.makeText(mContext, "提交之前请先停止扫描", Toast.LENGTH_SHORT)
							.show();
				} else
				{
					 alert.show();
//					boolean isCheckExportCommit = Bill2OutActivity.this
//							.getSharedPreferences("SP", MODE_PRIVATE)
//							.getBoolean("isCheckExportCommit", true);
//					if (isCheckExportCommit)
//					{
//						if (!CommonUtil.checkIfScanedAll(accounts))
//						{
//							CommonUtil
//									.showConfirmDialog(
//											Bill2OutActivity.this,
//											"该申请单下所有实物必须全部被扫描才能提交！\r\n" 
//					        				);
//						} else
//						{
//							commit();
//						}
//					} else
//					{
//						alert.show();
//					}
				}
			}
		});

		/****
		 * 监听返回按钮
		 */
		inShReturnBtn.setOnClickListener(new View.OnClickListener()
		{
			public void onClick(View arg0)
			{
				// TODO Auto-generated method stub
				if (inShTagScanState)
				{
					Toast.makeText(mContext, "请先停止扫描再退出", Toast.LENGTH_SHORT)
							.show();

				} else
				{
					whenClose();
				}
			}
		});

		/************
		 * 待处理和已完成的选择
		 */
		taskRG.setOnCheckedChangeListener(new OnCheckedChangeListener()
		{
			public void onCheckedChanged(RadioGroup arg0, int arg1)
			{
				// TODO Auto-generated method stub
				// 获取变更后的选中项的ID
				int radioButtonId = arg0.getCheckedRadioButtonId();
				// 根据ID获取RadioButton的实例
				RadioButton rb = (RadioButton) findViewById(radioButtonId);
				if (rb.getText().toString().equals("待处理"))
				{
					getDownDataFromDB();
					// 显示操作按钮
					llBtnBlock.setVisibility(View.VISIBLE);
					// llEtBlock.setVisibility(View.VISIBLE);
					llTvBlock1.setVisibility(View.VISIBLE);
					llTvBlock2.setVisibility(View.VISIBLE);

				} else if (rb.getText().toString().equals("已完成"))
				{
					Log.e("radio", "已完成");
					getFinishListFromDB();
					// 隐藏操作按钮
					llBtnBlock.setVisibility(View.GONE);
					// llEtBlock.setVisibility(View.GONE);
					llTvBlock1.setVisibility(View.GONE);
					llTvBlock2.setVisibility(View.GONE);
				}
			}
		});

		accList.setClickable(true);
		accList.setOnItemClickListener(new OnItemClickListener()
		{
			public void onItemClick(AdapterView<?> arg0, View arg1, int arg2,
					long arg3)
			{
//				Toast.makeText(mContext, "开发中......", Toast.LENGTH_SHORT).show();
				Log.e("clicked", "clicked");
				if(isDoRevoke)
				{
					Account acc = (Account) accList.getItemAtPosition(arg2);
					// 默认选中绑定
					if(Bill2Adapter.isSelected.get(arg2))
					{
						Bill2Adapter.isSelected.put(arg2, false);
						acc.setState("待处理");
					}else{
						Bill2Adapter.isSelected.put(arg2, true);
						acc.setState("已选择");
					}
					
//					accAdapter = new Bill2Adapter(getApplicationContext(), accounts);
//					accList.setAdapter(accAdapter);// 绑定适配器
					accAdapter.notifyDataSetChanged();
				}else{
					if (inShTagScanState)
					{
						Toast.makeText(getApplicationContext(), "请先停止扫描再查看明细",
								Toast.LENGTH_SHORT).show();
					} else
					{
						// startLoadingAnimate();
						Account acc = (Account) accList.getItemAtPosition(arg2);
						Toast.makeText(mContext, acc.getRfid_code(),
								Toast.LENGTH_SHORT).show();
						Intent in = new Intent(Bill2OutActivity.this,
								Bill2DetailActivity.class);
						in.putExtra("rfidcode", acc.getRfid_code());
						startActivity(in);
					}
				}
			}
		});
		accList.setOnItemLongClickListener(new OnItemLongClickListener()
		{

			public boolean onItemLongClick(AdapterView<?> arg0, View arg1,
					int arg2, long arg3)
			{
				// TODO Auto-generated method stub
				Toast.makeText(mContext, "开发中......", Toast.LENGTH_SHORT).show();
				return false;
			}

		});

		// 初始化提交提示框
		alert = new AlertDialog.Builder(this).setTitle("上传提示")
				.setMessage("您确定要上传吗？")
				.setPositiveButton("确定", new DialogInterface.OnClickListener()
				{
					public void onClick(DialogInterface dialog, int which)
					{
						try
						{
							commit();
						} catch (Exception e)
						{
							// do nothing
						}
					}
				}).setNegativeButton("取消", null);
	}

	public void initData()
	{
		InventoryUtil.startLoadingAnimate(ANIMATION_loadingCon,
				ANIMATION_loadingAnimation, ANIMATION_loadingView,
				ANIMATION_loadingInfo, INFO_loadingdata);
		// startLoadingAnimate();
		// AnimateUtil.startLoadingAnimate(loadingCon, loadingAnimation,
		// DirectInitLoading);
		// 获取上下文对象
		mContext = getApplicationContext();
		// 获取IP地址
		HTTPIP = preferences.getString("ipPort", "rsb.pingan.com.cn").toString();
		// 请求入库任务
		/*****
		 * 因为在申请单中进行了下载，此处不需要重复进行,直接从数据库获取数据
		 */
		accOutHandler.sendEmptyMessage(TASKFROMDB);

		accAdapter = new Bill2Adapter(getApplicationContext(), accounts);
		accList.setAdapter(accAdapter);// 绑定适配器
		accAdapter.notifyDataSetChanged();

		dbFactory = new Bill2DBFactory(mContext);
		initRfid();
		// 初始化声音
		soundPool = new SoundPool(10, AudioManager.STREAM_SYSTEM, 5);
		soundPool.load(this, R.raw.duka3, 1);
		//
		SharedPreferences sp = getSharedPreferences("SP", Context.MODE_PRIVATE);
		notevibrate = sp.getBoolean("isNoteVibrate", false);
		notemusic = sp.getBoolean("isNoteMusic", false);
		Log.e("music", String.valueOf(notemusic));
		Log.e("vibrate", String.valueOf(notevibrate));

	}


	public void getDownDataFromDB()
	{
		// if(OPTYPE.equals(StaticUtil.ACCOUNTOUTPUT)){
		accounts = dbFactory.getInAccountTaskList(OPTYPE, "待处理", PAWNTYPE);
		// }else if(OPTYPE.equals("2")){//入库

		// }
		// 默认显示未完成的
		accAdapter = new Bill2Adapter(getApplicationContext(), accounts);
		accList.setAdapter(accAdapter);// 绑定适配器
		accAdapter.notifyDataSetChanged();
		updateScanTagsSize();
		updateUndealTagsSize();
	}

	public void getFinishListFromDB()
	{
		// if(OPTYPE.equals(StaticUtil.ACCOUNTINPUT)){
		accountsFinish = dbFactory.getInAccountTaskList(OPTYPE, "已完成",
				PAWNTYPE);
		// }else if(OPTYPE.equals("2")){//入库
		//
		// }
		// 默认显示未完成的
		accAdapter = new Bill2Adapter(getApplicationContext(), accountsFinish);
		accList.setAdapter(accAdapter);// 绑定适配器
		accAdapter.notifyDataSetChanged();
		updateScanTagsSize();
		updateUndealTagsSize();
	}

	// 更新扫描到标签的总数
	public void updateScanTagsSize()
	{
		if (accounts == null)
		{
			// do nothing
		} else
		{
			int size = 0;
			for (int i = 0; i < accounts.size(); i++)
			{
				Account acc = accounts.get(i);
				if ("已扫描".equals(acc.getState())
						|| "已绑定".equals(acc.getState()))
				{
					size++;
				}
			}
			String tagsScansize = Integer.toString(size);
			tagsSizeTV.setText(tagsScansize);
		}
	}

	// 更新待处理到标签的总数
	public void updateUndealTagsSize()
	{
		if (accounts == null)
		{
			// do nothing
		} else
		{
			int size = 0;
			for (int i = 0; i < accounts.size(); i++)
			{
				Account acc = accounts.get(i);
				if ("待处理".equals(acc.getState()))
				{
					size++;
				}
			}
			String undealTagsSize = Integer.toString(size);
			unDealTagsSizeTV.setText(undealTagsSize);
		}
	}

	// 更新当前ListView里的标签状态
	public void updateNowListTags(String tagId)
	{
		if (accounts == null)
		{
			// do nothing
		}
		for (int i = 0; i < accounts.size(); i++)
		{
			Account acc = accounts.get(i);
			if (tagId.equals(acc.getRfid_code())
					&& (!"已扫描".equals(acc.getState()))
					&& (!"已绑定".equals(acc.getState())))
			{
				// Sound.callAlarm(getApplicationContext());//声音提醒
				if (notemusic)
					soundPool.play(1, 1, 1, 0, 0, 1);
				acc.setState("已扫描");// 改变状态
				// 默认选中绑定
				Bill2Adapter.isSelected.put(i, true);
				//
				applyMap.put(acc.getApply_id(), acc.getApply_id());
			}
		}
		// 刷新
		accAdapter = new Bill2Adapter(getApplicationContext(), accounts);
		accList.setAdapter(accAdapter);// 绑定适配器
		accAdapter.notifyDataSetChanged();
		// 每次都需要刷新可能会影响效率，性能上出现问题时可以将该段代码注释掉
		CommonUtil.sortBill2List(getApplicationContext(), accList,
				accAdapter, accounts, false);
	}

	// 提交扫描到的数据到服务器
	public void submitUpLoad()
	{
		String uploadJson = "";
		try
		{
			uploadJson = getUploadJson(OPTYPE);
			Log.e("out op upload", uploadJson);
		} catch (Exception e)
		{
			e.printStackTrace();
		}
		if (!uploadJson.equals(""))
		{
			System.out.println("提交数据字符串: " + uploadJson);
			// 2、入库提交
			String url = preferences.getString("ipPort", "rsb.pingan.com.cn").toString();// String
																			// url="10.14.22.211:80"
			String method = "confirmInfoUpLoad";
			Tools.writeLog(getApplicationContext(), "[" + OPTYPE + "]["
					+ PAWNTYPE + "]上传数据:" + uploadJson + "\n\n");
			HTTPIP = preferences.getString("ipPort", "rsb.pingan.com.cn").toString();
			requestTask(HTTPIP, uploadJson, "ticketTaskUpLoad", UPLOADTASK);
		} else
		{
			Toast.makeText(this, "没有可以提交的数据!", Toast.LENGTH_LONG).show();
		}
	}
	
	public void requestTask(String ip,String data,String method,int what){
		RequestThreadFive reqcheckplanThread = new RequestThreadFive(
				"inXml",
				data,
				"http://com/znwg/server/mobile/MobileService/",
				method,
				ip,
				accOutHandler,
				what);
		reqcheckplanThread.start();
	}

	public String getUploadJson(String type)
	{
		Bill2UploadConfirm accUploadConfirm = new Bill2UploadConfirm();
		try
		{
			LoginResponse login = LoginResponseLab.get(getApplicationContext())
					.getLoginResponse();
			accUploadConfirm.setUserId(login.getUserId());
			accUploadConfirm.setUsername(login.getUsername());
			accUploadConfirm.setOptype(type);
			Iterator it = applyMap.entrySet().iterator();
			while (it.hasNext())
			{
				Entry<String, Object> entry = (Entry) it.next();
				Object oj = entry.getKey();
				String apply_id = oj.toString();
				Bill2Apply aa = new Bill2Apply();
				aa.setApplyid(apply_id);
				String rfid_code = "";
				for (int i = 0; i < accounts.size(); i++)
				{
					if (oj.toString().equals(accounts.get(i).getApply_id()))
					{
						if (accounts.get(i).getState().equals("已扫描"))
						{
							rfid_code = accounts.get(i).getRfid_code();
						}
					}
				}
				aa.setRfid_code(rfid_code);
				bindingApplyidTags.add(aa);
			}
			accUploadConfirm.setApplys(bindingApplyidTags);
		} catch (Exception e)
		{
			e.printStackTrace();
		}
		return JSON.toJSONString(accUploadConfirm);
	}

	// 上架完成后更新数据库和界面的标签状态
	public void updateDBAndList()
	{
		// 因为是按申请单提交的，所以应该把扫描提交和未扫描提交的区别出来，提交的状态都改为“已完成”，未提交的当然是“待处理”
		for (int i = 0; i < accounts.size(); i++)
		{
			Account acc = accounts.get(i);
			if ("已扫描".equals(acc.getState()))
			{
//				String sql = "update pabaccount set state='已完成',apply_state='1' where apply_type='"
//						+ OPTYPE
//						+ "' and apply_id='"
//						+ acc.getApply_id()
//						+ "' and rfid_code='" + acc.getRfid_code() + "'";
				String sql = "delete from pabaccount where apply_type='"
						+ OPTYPE
						+ "' and apply_id='"
						+ acc.getApply_id()
						+ "' and rfid_code='" + acc.getRfid_code() + "'";
				dbFactory.update(sql);
			}
		}

		// 按照申请单进行处理，提交成功则该申请单下的所有实物都应该是已完成的状态
//		String sql = "update pabaccount set apply_state='1' where apply_id='"
//				+ APPLYID + "'";
//		dbFactory.update(sql);
		// 重新从数据库里获得更新过的数据
		getDownDataFromDB();
		accAdapter = new Bill2Adapter(getApplicationContext(), accounts);
		accList.setAdapter(accAdapter);// 绑定适配器
		accAdapter.notifyDataSetChanged();
		// 更新扫描到标签的总数
		updateScanTagsSize();
		// 更新待处理到标签的总数
		updateUndealTagsSize();
	}

	@Override
	protected void onDestroy()
	{
		// TODO Auto-generated method stub
		super.onDestroy();
		// if (rfid != null) {
		// rfid.closeDevice();
		// rfid.stopBindService();
		// }
		// stopLoadingAnimate();
		// AnimateUtil.stopLoadingAnimate(loadingCon, loadingAnimation,
		// DirectInitLoading);
		InventoryUtil.stopLoadingAnimate(ANIMATION_loadingCon,
				ANIMATION_loadingAnimation, ANIMATION_loadingView);
	}

	@Override
	protected void onPause()
	{
		// TODO Auto-generated method stub
		super.onPause();
		// if (rfid != null) {
		// rfid.closeDevice();
		// rfid.stopBindService();
		// }
	}

	@Override
	protected void onResume()
	{
		// TODO Auto-generated method stub
		super.onResume();
		new Thread()
		{

			@Override
			public void run()
			{
				// TODO Auto-generated method stub
				super.run();
				initReader();
				reader.openDevice();
				reader.powerOn();
			}
		}.start();
		// stopLoadingAnimate();
	}

	@Override
	protected void onStop()
	{
		// TODO Auto-generated method stub
		super.onStop();
	}

	@Override
	public boolean onKeyDown(int keyCode, KeyEvent event)
	{
		// TODO Auto-generated method stub
		if (keyCode == KeyEvent.KEYCODE_BACK)
		{
			if (tagFlag)
			{
				Toast.makeText(getApplicationContext(), "退出前请先停止扫描!",
						Toast.LENGTH_LONG).show();
			} else
			{
				whenClose();
			}
		}
		return false;
	}

	public void whenClose()
	{
		// startLoadingAnimate();
		// CloseRFIDThread closeThread = new
		// CloseRFIDThread(rfid,accOutHandler,CLOSESINGNAL);
		// closeThread.start();
		checkExit();
	}

	/**
	 * 初始化读写器
	 */
	private void initReader()
	{
		reader = new RfidReader(getApplicationContext(), accOutHandler, 28, 10);
	}

	/**
	 * 退出检测
	 */
	public void checkExit()
	{
		// TODO Auto-generated method stub
		// TODO Auto-generated method stub
		if (InventoryUtil.isLoadingShowing(ANIMATION_loadingCon,
				ANIMATION_loadingAnimation, ANIMATION_loadingView) || tagFlag)
		{
			// Toast.makeText(getApplicationContext(), INFO_wait,
			// Toast.LENGTH_SHORT).show();
			if (tagFlag)
			{
				Toast.makeText(getApplicationContext(),
						INFO_scanning_cannot_back, Toast.LENGTH_SHORT).show();
			} else
			{
				Toast.makeText(getApplicationContext(), INFO_wait,
						Toast.LENGTH_SHORT).show();
			}
		} else
		{
			InventoryUtil.startLoadingAnimate(ANIMATION_loadingCon,
					ANIMATION_loadingAnimation, ANIMATION_loadingView,
					ANIMATION_loadingInfo, INFO_exitting);
			new Thread()
			{

				@Override
				public void run()
				{
					// TODO Auto-generated method stub
					super.run();
					if (reader != null)
					{
						reader.closeDevice();
						reader.powerDown();
					} else
					{
						accOutHandler.sendEmptyMessage(EXIT);
						return;
					}
					int counter = 1;
					while (!Thread.currentThread().isInterrupted()
							&& (0 != counter))
					{
						try
						{
							Thread.sleep(500);
							counter--;
						} catch (InterruptedException e)
						{
							// TODO Auto-generated catch block
							e.printStackTrace();
						}
					}
					accOutHandler.sendEmptyMessage(EXIT);
				}

			}.start();

		}
	}

	public void commit()
	{
		setResult(RESULT_OK);// 确定按钮事件
		if (tagFlag)
		{
			Toast.makeText(mContext, "请先停止扫描再提交!", Toast.LENGTH_SHORT).show();
		} else
		{
			// 清空历史数据
			bindingApplyidTags.clear();
			// 提交数据
			submitUpLoad();// 入库+上架
			inShSubmitBtn.setBackgroundResource(R.drawable.btn_acc_op_normal);
			inShSubmitBtn.setTextColor(Color.rgb(0, 171, 243));
			inShTagScanBtn.setBackgroundResource(R.drawable.btn_acc_op_pressed);
			inShTagScanBtn.setTextColor(Color.WHITE);

		}
	}
	
	public void doRevoke(View v){
		if(inShTagScanState)
		{
			Toast.makeText(mContext, "请先停止扫描", Toast.LENGTH_LONG).show();
			return;
		}
		if(isDoRevoke==false)
		{
			btnRevokeDo.setText("取消");
			isDoRevoke = true;
			llRevokePanel.setVisibility(View.VISIBLE);
			opPanle.setVisibility(View.GONE);
		}
		else{
			btnRevokeDo.setText("撤销");
			isDoRevoke = false;
			llRevokePanel.setVisibility(View.GONE);
			opPanle.setVisibility(View.VISIBLE);
			clearBuffer();
		}
	}
	
	public void clearBuffer(){
		//取消撤销操作的时候需要清空对列表的选择操作。
		for(int i=0;i<accounts.size();i++)
		{
			Bill2Adapter.isSelected.put(i, false);
			accounts.get(i).setState("待处理");
		}
		accAdapter.notifyDataSetChanged();
		//清空
		revokeIds.clear();
	}
	
	public void submitRevoke(View v)
	{
		for(int i=0;i<accounts.size();i++)
		{
			if(Bill2Adapter.isSelected.get(i))
			{
				Account acc = (Account)accList.getItemAtPosition(i);
				Bill2RevokeApplyId appid = new Bill2RevokeApplyId();
				appid.setApplyid(acc.getApply_id());
				revokeIds.add(appid);
			}
		}
		Bill2Revoke revoke = new Bill2Revoke();
		LoginResponse login = LoginResponseLab.get(getApplicationContext())
				.getLoginResponse();
		revoke.setUserId(login.getUserId());
		revoke.setUsername(login.getUsername());
		revoke.setApplyids(revokeIds);
		String json = JSON.toJSONString(revoke);
		Log.e("撤销json",json);
		HTTPIP = preferences.getString("ipPort", "rsb.pingan.com.cn").toString();
		requestTask(HTTPIP, json, "ticketTaskCancel", UPLOADTASKCANCEL);
	}
	
	public void whenCancleOK(){
		for (int i = 0; i < revokeIds.size(); i++)
		{								
			String sql = "delete from pabaccount where apply_type='"
					+ OPTYPE
					+ "' and apply_id='"
					+ revokeIds.get(i).getApplyid()
					+ "'";
			Log.e("delete sql",sql);
			dbFactory.update(sql);
		}
		// 重新从数据库里获得更新过的数据
		getDownDataFromDB();
		accAdapter = new Bill2Adapter(getApplicationContext(), accounts);
		accList.setAdapter(accAdapter);// 绑定适配器
		accAdapter.notifyDataSetChanged();
		// 更新扫描到标签的总数
		updateScanTagsSize();
		// 更新待处理到标签的总数
		updateUndealTagsSize();
	}
}
