package com.ciric.module.publicloan;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import org.json.JSONException;
import org.json.JSONObject;
import com.alibaba.fastjson.JSON;
import com.ciric.activity.Alert;
import com.ciric.activity.BaseActivity;
import com.ciric.activity.LoginActivity;
import com.ciric.activity.R;
import com.ciric.adapter.ShelveAdapter;
import com.ciric.bean.AccountPosition;
import com.ciric.bean.AccountPositionConfirm;
import com.ciric.bean.BindPosTagsBean;
import com.ciric.bean.LoginResponse;
import com.ciric.bean.LoginResponseLab;
import com.ciric.bean.PubInOutBean;
import com.ciric.bean.ShelveRespose;
import com.ciric.thread.RequestThreadSix;
import com.ciric.thread.RequestThreadTwo;
import com.ciric.util.ActivityManager;
import com.ciric.util.Barcode2D;
import com.ciric.util.IBarcodeResult;
import com.ciric.util.RfidReader;
import com.ciric.util.Sound;
import com.ciric.util.Tools;
import com.ciric.util.shelveSubmitPaser;
import com.szcatic.common.ExitManager;
import com.szcatic.common.LoadingAnimationManager;
import android.app.Activity;
import android.app.AlertDialog;
import android.app.ProgressDialog;
import android.content.Context;
import android.content.DialogInterface;
import android.content.Intent;
import android.content.SharedPreferences;
import android.graphics.Color;
import android.graphics.drawable.AnimationDrawable;
import android.os.AsyncTask;
import android.os.Bundle;
import android.os.Handler;
import android.os.Message;
import android.util.Log;
import android.view.View;
import android.view.WindowManager;
import android.view.View.OnClickListener;
import android.widget.AdapterView;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ListView;
import android.widget.RadioButton;
import android.widget.RadioGroup;
import android.widget.RelativeLayout;
import android.widget.Spinner;
import android.widget.TextView;
import android.widget.Toast;
/*******
 * 这个activity基本上是通用的，在保证其他模块稳定的情况下，复制粘贴是最方便的了。
 * 觉得代码重复不爽就整合起来呗。
 * 不一样的地方
 * 1：返回值解析，6期参数驼峰命名
 * 2：写日志
 * 3：api接口请求参数
 * <p>@author tangjn</p>
 * <p>@date 2017-6-29</p>
 */
public class PLBindPositionActivity extends BaseActivity implements OnClickListener, IBarcodeResult
{
	// 界面有关
	private Button shelvePosScanBtn;// 货架位扫描按钮
	private Button shelveTagScanBtn;// 实物扫描按钮
	private Button shelveBindBtn;// 绑定按钮
	private Button shelveSubmitBtn;// 提交按钮
	private Button shelveReturnBtn;// 顶部的返回按钮
	private RadioGroup taskRG;// 单选框
	private RadioButton finishRB;// 查看完成的单选按钮
	private RadioButton unfinishRB;// 查看未完成的单选按钮
	private EditText shelvePosET;// 货架位
	private EditText etSpaceBetweenColumns;//隔栏位
	private TextView sanTagsSizeTV;// 已扫描总数显示
	private TextView finishSieTV;// 上架成功的总数
	private ListView scanTagsLV;// 标签列表
	private ShelveAdapter tagsLVAdapter = null;// ListView适配器
	private List<PubInOutBean> tagsLVScanTagsList;// 扫描到数据列表
	private List<PubInOutBean> tagsLVFinishTagsList;// 已完成数据列表
	// 标签扫描相关
	private RfidReader reader;
	private boolean inShPosScanState = false;// 货架位按钮状态，是扫描中还是不在扫描
	private boolean shelveFlag = false;// 确定扫描的是货架标签
	private boolean inShTagScanState = false;// 实物按钮状态，是扫描中还是不在扫描
	private boolean tagFlag = false;// 确定扫描的是实物标签
	private static String SHELVEFALG = "F";// 货架位标签的标志
	private static int SCAN = 0x02;
	private static int SHELVE = 0x023;
	// 数据处理
	private Map<String, Integer> scan_map;// 扫描到的数据存放map
	private List<BindPosTagsBean> bindPosTags;// 绑定货架位和标签
	private shelveSubmitPaser retvalueParser;
	private String[] noFinishTags;
	private int allTags = 0;
	// 等待界面相关
	private ProgressDialog dialog;
	// 线程池
	private SharedPreferences preferences;
	private Button BtnPointer;
	/**
	 * ANIMATIOIN_* use for loading animation
	 */
	private RelativeLayout ANIMATION_loadingCon;
	private AnimationDrawable ANIMATION_loadingAnimation;
	private View ANIMATION_loadingView;
	private TextView ANIMATION_loadingInfo;
	/**
	 * exit
	 */
	private static int EXIT = 0x1021;

	// applicationcontext
	private Context context;
	// var
	private SharedPreferences sp;
	// exit manager
	private ExitManager em;
	// animate manager
	private LoadingAnimationManager lam;
	private Barcode2D barcode2D;
	private String moduleType;
	private String[] businessTypeData;
	private Spinner spBusinessType;
	private String businessType;
	private Handler handler = new Handler()
	{
		public void handleMessage(Message msg)
		{
			super.handleMessage(msg);
			if (msg.what == SCAN)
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
				if (shelveFlag)
				{// 扫描货架位标签
					String temp = data.substring(0, 1);
					if (SHELVEFALG.equals(temp))
					{// 读到的标签是以 SHELVEFALG 开头
						if (data.length() >= 7)
						{
							// Sound.callAlarm(getApplicationContext());//声音提醒
							// 1、截取标签前6位得到实物标签
							String posId = data.substring(1, 7);// 货架位标签截取六位
							// 2、把货架位标签显示在sheclvePosTV上面
							shelvePosET.setText(posId);
						} else
						{
							// Toast.makeText(ShelveActivity.this, "货架位标签出错!",
							// 1000).show();
						}
					} else
					{
						// do nothing
					}
				} else if (tagFlag)
				{// 扫描实物标签
					String temp = data.substring(0, 1);
					if (SHELVEFALG.equals(temp))
					{// 读到的是货架位标签
						// do nothing
					} else
					{// 实物标签
						if (data.length() == 20 || data.length() == 24)
						{
							String epc = "";
							if (data.length() == 24){
								epc = data.substring(4,24);
							}else {
								epc = data;
							}
//							String tagId = data.substring(0, 20);// 货架位标签截取后21位
							String tagId = epc;
							Object value = scan_map.get(tagId);// 验证这个数据是否找到，value=null就是曾经没扫描到过
							if (value == null)
							{// map里面不存在
								// Sound.callAlarm(getApplicationContext());//声音提醒
								// 1、添加到扫描的数据map里面
								scan_map.put(tagId, 1);// 扫描到的的数据存放在map中
								// 2、更改已扫描的总数
								sanTagsSizeTV.setText((Integer
										.parseInt(sanTagsSizeTV.getText()
												.toString()) + 1)
										+ "");
								addToList(tagId);
							} else
							{// map里面存在
								// do nothing
							}
						} else
						{
						}
					}
				}
			} else if (msg.what == SHELVE)
			{
				String ret = msg.obj.toString();
				Log.e("上传返回：", ret);
				Tools.writeLog(getApplicationContext(), "[公贷][仓位绑定上传返回]"
						+ ret + "\r\n");
				if (msg.arg1 == -1)
				{
					Toast.makeText(getApplicationContext(), msg.obj.toString(),
							Toast.LENGTH_LONG).show();
//					Intent intent = new Intent(PLBindPositionActivity.this, LoginActivity.class);
//					startActivity(intent);
//					ActivityManager.getInstance().finishActivitys();
				}else if (msg.arg1 == -2){
					Toast.makeText(context, "三十分钟内未操作，操作超时", Toast.LENGTH_SHORT).show();
					Intent intent = new Intent(PLBindPositionActivity.this, LoginActivity.class);
					startActivity(intent);
					ActivityManager.getInstance().finishActivitys();
				}else
				{
					JSONObject obj;
					try
					{
						obj = new JSONObject(ret);
						String retvalue = obj.getString("retvalue");
						String ms = obj.getString("msg");
						String tran_time = obj.getString("trantime");
						if (retvalue.equals("000"))
						{
							sanTagsSizeTV.setText("0");
							// 更改数据库里的标签状态和界面的标签状态
							updateList();
							sortList();// 排序显示List
							ErrorWindow("上架成功总数: " + allTags);
							finishSieTV.setText(""
									+ tagsLVFinishTagsList.size());
							bindPosTags.clear();
							allTags = 0;

						} else
						{
							// 失败，系统发生错误
							Toast.makeText(getApplicationContext(), ms,
									Toast.LENGTH_LONG).show();
							sortList();// 排序显示List
							finishSieTV.setText(""
									+ tagsLVFinishTagsList.size());
							bindPosTags.clear();
							allTags = 0;
						}
					} catch (JSONException e)
					{
						// TODO Auto-generated catch block
						e.printStackTrace();
					}
				}
				dialog.dismiss();// 结束等待页面
			} else if (msg.what == EXIT)
			{
				PLBindPositionActivity.this.finish();
			}
		}
	};

	protected void onCreate(Bundle savedInstanceState)
	{
		super.onCreate(savedInstanceState);
		getWindow().setFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON,
				WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON);
		setContentView(R.layout.activity_publicloan_bindposition);
		barcode2D = new Barcode2D(this);
		// 禁止输入法自动弹出
		getWindow().setSoftInputMode(
				WindowManager.LayoutParams.SOFT_INPUT_STATE_ALWAYS_HIDDEN);

		initView();
		initData();

		taskRG.setOnCheckedChangeListener(mradiogroup);
		unfinishRB.setChecked(true);

		shelvePosET.setOnFocusChangeListener(new View.OnFocusChangeListener()
		{
			public void onFocusChange(View v, boolean hasFocus)
			{
				// TODO 自动生成的方法存根
				if (hasFocus)
				{
					shelvePosScanBtn
							.setBackgroundResource(R.drawable.btn_acc_op_normal);
					shelvePosScanBtn.setTextColor(Color.rgb(0, 171, 243));

					shelveTagScanBtn
							.setBackgroundResource(R.drawable.btn_acc_op_pressed);
					shelveTagScanBtn.setTextColor(Color.WHITE);

					BtnPointer
							.setBackgroundResource(R.drawable.btn_acc_pointer_top);

					shelveSubmitBtn
							.setBackgroundResource(R.drawable.btn_acc_op_normal);
					shelveSubmitBtn.setTextColor(Color.rgb(0, 171, 243));
				} else
				{
				}
			}
		});
		new InitTask().execute();// open();
	}

	// 按钮监听
	public void onClick(View v)
	{
		int id = v.getId();
		if (R.id.shelvePosScanBtn == id)
		{// 货架位扫描按钮
			// 扫描货架位
			System.out.println("点击了	货架位扫描按钮");
			start();
			if (tagFlag)
			{
				Toast.makeText(this, "请先停止扫描实物标签,再扫描货架位标签!", Toast.LENGTH_LONG).show();
			} else
			{
				if (!inShPosScanState)
				{
					try
					{
//						reader.startRead();
					} catch (Exception e)
					{
						e.printStackTrace();
						return;
					}
//					shelvePosScanBtn.setText("停止");
//					shelveFlag = true;
				} else
				{
					shelvePosScanBtn.setText("扫描\n货架");
					reader.stopRead();
					shelveFlag = false;
					shelvePosScanBtn
							.setBackgroundResource(R.drawable.btn_acc_op_normal);
					shelvePosScanBtn.setTextColor(Color.rgb(0, 171, 243));
					shelveTagScanBtn
							.setBackgroundResource(R.drawable.btn_acc_op_pressed);
					shelveTagScanBtn.setTextColor(Color.WHITE);
					BtnPointer
							.setBackgroundResource(R.drawable.btn_acc_pointer_top);
					shelveSubmitBtn
							.setBackgroundResource(R.drawable.btn_acc_op_normal);
					shelveSubmitBtn.setTextColor(Color.rgb(0, 171, 243));
				}
				inShPosScanState = !inShPosScanState;
			}

		} else if (R.id.shelveTagScanBtn == id)
		{// 实物扫描按钮
			// 扫描实物
			System.out.println("点击了	实物扫描按钮");
			if (shelveFlag)
			{
				Toast.makeText(this, "请先停止扫描货架位标签,再扫描实物标签!", Toast.LENGTH_LONG).show();
			} else
			{
				if (shelvePosET.getText().toString().equals(""))
				{
					Toast.makeText(this, "请先扫描货架位标签!", Toast.LENGTH_LONG).show();
				} else
				{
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
						shelveTagScanBtn.setText("停止");
						// 开始扫描
						tagFlag = true;
					} else
					{
						shelveTagScanBtn.setText("扫描\n实物");
						// 停止扫描
						reader.stopRead();
						tagFlag = false;
						updateListAfterScan();
						shelveTagScanBtn
								.setBackgroundResource(R.drawable.btn_acc_op_normal);
						shelveTagScanBtn.setTextColor(Color.rgb(0, 171, 243));
						shelveBindBtn
								.setBackgroundResource(R.drawable.btn_acc_op_pressed);
						shelveBindBtn.setTextColor(Color.WHITE);
						BtnPointer
								.setBackgroundResource(R.drawable.btn_acc_pointer_right);
					}
					inShTagScanState = !inShTagScanState;
				}
			}
		} else if (R.id.shelveBindBtn == id)
		{// 绑定按钮
			if (tagFlag || shelveFlag)
			{
				Toast.makeText(PLBindPositionActivity.this,
						"请先停止扫描货架位标签或实物标签,再进行绑定!", Toast.LENGTH_LONG).show();
			} else
			{
				// 绑定货架位和标签
				saveBindPosAndTags();
				// 标签列表排序
				sortList();
				shelveBindBtn
						.setBackgroundResource(R.drawable.btn_acc_op_normal);
				shelveBindBtn.setTextColor(Color.rgb(0, 171, 243));
				shelveSubmitBtn
						.setBackgroundResource(R.drawable.btn_acc_op_pressed);
				shelveSubmitBtn.setTextColor(Color.WHITE);
				BtnPointer
						.setBackgroundResource(R.drawable.btn_acc_pointer_bottom);
				shelvePosScanBtn
						.setBackgroundResource(R.drawable.btn_acc_op_pressed);
				shelvePosScanBtn.setTextColor(Color.WHITE);
				shelvePosET.setFocusable(false);
				shelvePosET.setFocusableInTouchMode(true);
			}
		} else if (R.id.shelveSubmitBtn == id)
		{// 提交按钮
			// 提交按钮弹出框
			new AlertDialog.Builder(this)
					.setTitle("温馨提示")
					.setMessage("确定提交吗?")
					.setPositiveButton("确定",
							new DialogInterface.OnClickListener()
							{
								public void onClick(DialogInterface dialog,
										int whichButton)
								{
									try
									{
										setResult(RESULT_OK);// 确定按钮事件
										if (tagFlag || shelveFlag)
										{
											Toast.makeText(
													PLBindPositionActivity.this,
													"请先停止扫描货架位标签或实物标签,再进行提交!",
													Toast.LENGTH_LONG).show();
										} else
										{
											// 提交数据
											shelveTask();

											shelveSubmitBtn
													.setBackgroundResource(R.drawable.btn_acc_op_normal);
											shelveSubmitBtn.setTextColor(Color
													.rgb(0, 171, 243));

											shelvePosScanBtn
													.setBackgroundResource(R.drawable.btn_acc_op_pressed);
											shelvePosScanBtn
													.setTextColor(Color.WHITE);
											BtnPointer
													.setBackgroundResource(R.drawable.btn_acc_pointer_left);
										}
									} catch (Exception e)
									{
										// do nothing
									}
								}
							})
					.setNegativeButton("取消",
							new DialogInterface.OnClickListener()
							{
								public void onClick(DialogInterface dialog,
										int whichButton)
								{
									// 取消按钮事件
								}
							}).show();
		} else if (R.id.shelveReturnBtn == id)
		{// 返回按钮
			// BindPositionActivity.this.finish();
			checkExit();
		}
	}

	// 单选框按钮监听事件
	private RadioGroup.OnCheckedChangeListener mradiogroup = new RadioGroup.OnCheckedChangeListener()
	{
		public void onCheckedChanged(RadioGroup group, int checkedId)
		{
			// TODO Auto-generated method stub
			if (checkedId == unfinishRB.getId())
			{ // 未完成单选框,显示未完成的数据
				if (tagsLVScanTagsList == null)
				{
					// 选择已完成的单选按钮，其他按钮有效
					shelvePosScanBtn.setEnabled(true);
					shelveTagScanBtn.setEnabled(true);
					shelveBindBtn.setEnabled(true);
					shelveSubmitBtn.setEnabled(true);
					shelvePosET.setEnabled(true);
				} else
				{
					tagsLVAdapter = new ShelveAdapter(getApplicationContext(),
							tagsLVScanTagsList);
					scanTagsLV.setAdapter(tagsLVAdapter);
					tagsLVAdapter.notifyDataSetChanged();
					// 选择已完成的单选按钮，其他按钮有效
					shelvePosScanBtn.setEnabled(true);
					shelveTagScanBtn.setEnabled(true);
					shelveBindBtn.setEnabled(true);
					shelveSubmitBtn.setEnabled(true);
					shelvePosET.setEnabled(true);
				}

			} else if (checkedId == finishRB.getId())
			{// 已完成单选框,显示已完成的数据
				if (shelveFlag || tagFlag)
				{
					Toast.makeText(PLBindPositionActivity.this,
							"请先停止扫描货架位或实物标签!", Toast.LENGTH_LONG).show();
					unfinishRB.setChecked(true);
				} else
				{
					if (tagsLVFinishTagsList == null)
					{
						// 选择已完成的单选按钮，其他按钮失效
						shelvePosScanBtn.setEnabled(false);
						shelveTagScanBtn.setEnabled(false);
						shelveBindBtn.setEnabled(false);
						shelveSubmitBtn.setEnabled(false);
						shelvePosET.setEnabled(false);
					} else
					{
						tagsLVAdapter = new ShelveAdapter(
								getApplicationContext(), tagsLVFinishTagsList);
						scanTagsLV.setAdapter(tagsLVAdapter);
						tagsLVAdapter.notifyDataSetChanged();
						// 选择已完成的单选按钮，其他按钮失效
						shelvePosScanBtn.setEnabled(false);
						shelveTagScanBtn.setEnabled(false);
						shelveBindBtn.setEnabled(false);
						shelveSubmitBtn.setEnabled(false);
						shelvePosET.setEnabled(false);
					}
				}
			}
		}
	};

	// 界面初始化
	public void initView()
	{
		businessTypeData = new String[]{"请选择业务类型","对公押品", "普惠押品"};
		moduleType = getIntent().getStringExtra("moduleType");
		preferences = getSharedPreferences("mySetting", Context.MODE_PRIVATE);
		BtnPointer = (Button) findViewById(R.id.BtnPointer);

		shelvePosScanBtn = (Button) findViewById(R.id.shelvePosScanBtn);// 扫描货架位按钮
		shelvePosScanBtn.setOnClickListener(this);
		shelveTagScanBtn = (Button) findViewById(R.id.shelveTagScanBtn);// 实物扫描按钮
		shelveTagScanBtn.setOnClickListener(this);
		shelveBindBtn = (Button) findViewById(R.id.shelveBindBtn);// 绑定按钮
		shelveBindBtn.setOnClickListener(this);
		shelveSubmitBtn = (Button) findViewById(R.id.shelveSubmitBtn);// 提交按钮
		shelveSubmitBtn.setOnClickListener(this);
		shelveReturnBtn = (Button) findViewById(R.id.shelveReturnBtn);// 顶部的返回按钮
		shelveReturnBtn.setOnClickListener(this);
		// RadioGroup，RadioButton绑定
		taskRG = (RadioGroup) findViewById(R.id.shelve_rel1_rel1_ll1_rg);// 单选框
		finishRB = (RadioButton) findViewById(R.id.shelve_rel1_rel1_ll1_rb2);// 查看完成的单选按钮
		unfinishRB = (RadioButton) findViewById(R.id.shelve_rel1_rel1_ll1_rb1);// 查看未完成的单选按钮

		shelvePosET = (EditText) findViewById(R.id.shelve_rel1_rel1_ll2_tv2);// 货架位显示
		etSpaceBetweenColumns = (EditText)findViewById(R.id.et_space_between_columns);//隔栏位
		sanTagsSizeTV = (TextView) findViewById(R.id.shelve_rel1_rel1_ll3_tv2);// 已扫描标签总数显示
		sanTagsSizeTV.setText("0");
		finishSieTV = (TextView) findViewById(R.id.shelve_rel1_rel1_ll4_tv2);// 已提交成功标签总数显示
		finishSieTV.setText("0");
		scanTagsLV = (ListView) findViewById(R.id.shelve_rl5_lv);// 标签的ListView
		scan_map = new LinkedHashMap<String, Integer>();
		bindPosTags = new ArrayList<BindPosTagsBean>();// 实例化
		// 等待界面初始化
		dialog = new ProgressDialog(this);
		dialog.setMessage("处理中请稍后...");
		retvalueParser = new shelveSubmitPaser(getApplicationContext());
		tagsLVScanTagsList = new ArrayList<PubInOutBean>();// 未完成
		tagsLVFinishTagsList = new ArrayList<PubInOutBean>();// 已完成
		//
		ANIMATION_loadingCon = (RelativeLayout) findViewById(R.id.loading_con);
		ANIMATION_loadingView = (View) findViewById(R.id.directsend_loading_view);
		ANIMATION_loadingAnimation = (AnimationDrawable) ANIMATION_loadingView
				.getBackground();
		ANIMATION_loadingInfo = (TextView) findViewById(R.id.loading_info);

		spBusinessType = (Spinner)findViewById(R.id.sp_businessType);
		ArrayAdapter<String> adapter = new ArrayAdapter<>(getBaseContext(),R.layout.spinner_item,businessTypeData);
		spBusinessType.setAdapter(adapter);
		spBusinessType.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener() {
			@Override
			public void onItemSelected(AdapterView<?> parent, View view, int position, long id) {

					if (position == 0){
						businessType = "";

					}else if (position == 1){
						businessType = "1403";

					}else if (position == 2){
						businessType = "960";

					}
			}

			@Override
			public void onNothingSelected(AdapterView<?> parent) {

			}
		});
	}

	public void initData()
	{
		context = getApplicationContext();
		sp = getSharedPreferences("var", Context.MODE_PRIVATE);
		em = new ExitManager(context, reader, handler, EXIT);
		lam = new LoadingAnimationManager(ANIMATION_loadingCon,
				ANIMATION_loadingAnimation, ANIMATION_loadingView,
				ANIMATION_loadingInfo);
	}

	// 扫描到的标签添加到列表里面和map里面
	public void addToList(String tagValue)
	{
		int tagsSize = 0;
		tagsSize = tagsLVScanTagsList.size() + 1;
		PubInOutBean tagBean = new PubInOutBean(tagsSize, null, null, null,
				tagValue, null, null, null, null, null, "3");
		tagsLVScanTagsList.add(tagBean);
		// 刷新显示
		tagsLVAdapter = new ShelveAdapter(getApplicationContext(),
				tagsLVScanTagsList);
		scanTagsLV.setAdapter(tagsLVAdapter);// 绑定适配器
		tagsLVAdapter.notifyDataSetChanged();
	}

	// 刷新列表
	public void updateListAfterScan()
	{
		tagsLVAdapter = new ShelveAdapter(getApplicationContext(),
				tagsLVScanTagsList);
		scanTagsLV.setAdapter(tagsLVAdapter);// 绑定适配器
		tagsLVAdapter.notifyDataSetChanged();
	}

	// 存储绑定的货架位和标签号
	public void saveBindPosAndTags()
	{
		System.out.println("List标签个数:" + tagsLVScanTagsList.size());
		BindPosTagsBean bindPosAndTags = new BindPosTagsBean();
		String pos = null;
		String par = null;
		String tags = "";
		System.out.println("货架位的标签的长度"
				+ shelvePosET.getText().toString().length());
		if (shelvePosET.getText().toString().length() == 6 || shelvePosET.getText().toString().length()==7)
		{
			System.out.println("if货架位 ==" + shelvePosET.getText());
			System.out.println("if隔栏位 ==" + etSpaceBetweenColumns.getText());
			pos = shelvePosET.getText().toString();
			par = etSpaceBetweenColumns.getText().toString();
			for (int i = 0; i < tagsLVScanTagsList.size(); i++)
			{

				System.out.println("List标签顺序数:    " + i);

				PubInOutBean pioBean = tagsLVScanTagsList.get(i);
				if (ShelveAdapter.isSelected.get(i)
						&& pioBean.getTab_state().equals("3"))
				{// 选中了绑定状态
					System.out.println("标签是否选中绑定 ： "
							+ ShelveAdapter.isSelected.get(i));
					tags = tags + pioBean.getTab_no() + "_";
					pioBean.setTab_state("4");// 已绑定状态
					// 提交标签的总数
					allTags++;
				}
			}
		} else
		{
			System.out.println("else货架位 ==" + shelvePosET.getText());
			Toast.makeText(this, "货架位标签不正确,请先扫描货架位标签!", Toast.LENGTH_LONG).show();
			return;
		}
		if (!tags.equals(""))
		{
			String tagStr = tags.substring(0, tags.length() - 1);
			System.out.println("绑定货架位和实物标签2 ： " + tagStr);
			String[] tagsList = tagStr.split("_");
			bindPosAndTags.setPos(pos);
			bindPosAndTags.setPartsition(par);
			bindPosAndTags.setTag_nos(tagsList);
			bindPosTags.add(bindPosAndTags);
			// 刷新
			tagsLVAdapter = new ShelveAdapter(getApplicationContext(),
					tagsLVScanTagsList);
			scanTagsLV.setAdapter(tagsLVAdapter);// 绑定适配器
			tagsLVAdapter.notifyDataSetChanged();
			// 清除货架位标签号
			shelvePosET.setText("");
			etSpaceBetweenColumns.setText("");
		} else
		{
			Toast.makeText(this, "没有可以绑定的数据,请选择要绑定的数据!", Toast.LENGTH_LONG).show();
		}
	}

	// 对标签排序刷新显示
	public void sortList()
	{
		// 对tagsLVNoFinishList里面的标签进行排序
		Collections.sort(tagsLVScanTagsList, new Comparator<PubInOutBean>()
		{
			public int compare(PubInOutBean arg0, PubInOutBean arg1)
			{
				return arg0.getTab_state().compareTo(arg1.getTab_state());
			}
		});
		// 刷新
		tagsLVAdapter = new ShelveAdapter(getApplicationContext(),
				tagsLVScanTagsList);
		scanTagsLV.setAdapter(tagsLVAdapter);// 绑定适配器
		tagsLVAdapter.notifyDataSetChanged();
	}

	// 上架提交
	public void shelveTask() throws Exception
	{
		dialog.show();
		dialog.setCanceledOnTouchOutside(false);
		if (!(shelveStrCreate().equals("")))
		{
			System.out.println("上架字符串" + shelveStrCreate());
			Tools.writeLog(getApplicationContext(), "[公贷][仓位绑定请求]"
					+ shelveStrCreate() + "\n\n");
			String HTTPIP = preferences.getString("ipPort", "0").toString();
			requestTask(HTTPIP, shelveStrCreate(), "storeBinding", SHELVE);
		}
	}

	public void requestTask(String ip, String data, String method, int what)
	{
		RequestThreadSix reqcheckplanThread = new RequestThreadSix("inXml",
				data, "http://com/znwg/server/mobile/MobileService/", method,
				ip, handler, what);
		reqcheckplanThread.start();
	}

	// 上架的位置和标签字符串的生成
	public String shelveStrCreate() throws Exception
	{
		ArrayList<AccountPosition> bindingPosiTags = new ArrayList<AccountPosition>();
		for (int i = 0; i < bindPosTags.size(); i++)
		{
			BindPosTagsBean bean = bindPosTags.get(i);
			String posi = bean.getPos();
			String partsi = bean.getPartsition();
			String[] pawns = bean.getTag_nos();
			ArrayList<String> pawn_list = new ArrayList<String>();
			for (int j = 0; j < pawns.length; j++)
			{
				pawn_list.add(pawns[j]);
			}
			AccountPosition accposi = new AccountPosition();
			accposi.setPosition(posi);
			accposi.setPartsition(partsi);
			accposi.setPawnids(pawn_list);
			bindingPosiTags.add(accposi);
		}

		AccountPositionConfirm apc = new AccountPositionConfirm();
		apc.setOptype("01");
		apc.setModuleType(moduleType);
		apc.setBusinessType(businessType);
		LoginResponse login = LoginResponseLab.get(getApplicationContext())
				.getLoginResponse();
		apc.setUserId(login.getUserId());
		apc.setToken(login.getToken());
		apc.setUsername(login.getUsername());
		apc.setOrgId(login.getOrgId());
		apc.setPositions(bindingPosiTags);
		return JSON.toJSONString(apc);
	}

	// 解析返回的retvalue值
	public ShelveRespose retParser(String retStr) throws Exception
	{

		System.out.println("retParser = " + retStr);
		ShelveRespose returnStr = retvalueParser.parse(retStr);
		return returnStr;
	}

	// 添加到完成列表
	public void updateList()
	{
		for (PubInOutBean pioBean : tagsLVScanTagsList)
		{
			if (pioBean.getTab_state().equals("4"))
			{
				pioBean.setTab_state("1");
				tagsLVFinishTagsList.add(pioBean);
			}
		}
		tagsLVScanTagsList.clear();
		// 刷新
		tagsLVAdapter = new ShelveAdapter(getApplicationContext(),
				tagsLVScanTagsList);
		scanTagsLV.setAdapter(tagsLVAdapter);// 绑定适配器
		tagsLVAdapter.notifyDataSetChanged();
	}

	// 添加到完成列表,成功一部分
	public void updateListNoFinish()
	{
		for (String tag : noFinishTags)
		{
			for (PubInOutBean pioBean : tagsLVScanTagsList)
			{
				if (tag.equals(pioBean.getTab_no()))
				{
					pioBean.setTab_state("5");
				}
			}
		}
		for (PubInOutBean pioBean : tagsLVScanTagsList)
		{
			if (pioBean.getTab_state().equals("4"))
			{
				pioBean.setTab_state("1");
				tagsLVFinishTagsList.add(pioBean);
			}
		}
		tagsLVScanTagsList.clear();
		// 刷新
		tagsLVAdapter = new ShelveAdapter(getApplicationContext(),
				tagsLVScanTagsList);
		scanTagsLV.setAdapter(tagsLVAdapter);// 绑定适配器
		tagsLVAdapter.notifyDataSetChanged();
	}

	// 监听硬件返回按钮
	@Override
	public void onBackPressed()
	{
		checkExit();
	}

	// 错误窗口
	public void ErrorWindow(String info)
	{
		Intent in = new Intent(PLBindPositionActivity.this, Alert.class);
		in.putExtra("info", info);
		startActivity(in);
	}

	// 扫描初始化
	public void checkExit()
	{
		if (shelveFlag || tagFlag)
		{
			Toast.makeText(getApplicationContext(), "正在扫描，不能退出",
					Toast.LENGTH_SHORT).show();
			return;
		}

		if (em.pressTwiceBackToExit(sp, context))
		{
			reader.closeDevice();
			reader.powerDown();
			finish();
		}
	}

	// 恢复
	@Override
	protected void onResume()
	{
		super.onResume();
		reader = new RfidReader(getApplicationContext(), handler, 28, 10);
		new Thread()
		{

			@Override
			public void run()
			{
				// TODO Auto-generated method stub
				super.run();
				reader.openDevice();
				reader.powerOn();
			}
		}.start();
	}

	@Override
	protected void onPause()
	{
		super.onPause();
	}

	@Override
	protected void onDestroy()
	{
		super.onDestroy();
		close();
	}

	@Override
	public void getBarcode(String barcode) {
		String temp = barcode.substring(0, 1);
		if (SHELVEFALG.equals(temp)) {//读到的标签是以	SHELVEFALG 开头
			if (barcode.length() >= 7) {
				Sound.callAlarm(getApplicationContext());//声音提醒
				//1、截取标签前6位得到实物标签
//				String posId = barcode.substring(1, 7);//货架位标签截取六位
				//2、把货架位标签显示在sheclvePosTV上面
				shelvePosET.setText(barcode.replace("F","").trim());
			} else {
				Toast.makeText(PLBindPositionActivity.this, "货架位标签出错!", Toast.LENGTH_LONG).show();
			}
		} else {
			//do nothing
		}
		stop();
	}


	public class InitTask extends AsyncTask<String, Integer, Boolean> {
		ProgressDialog mypDialog;

		@Override
		protected Boolean doInBackground(String... params) {
			// TODO Auto-generated method stub
			try {
				open();
				Thread.sleep(1000);
			} catch (InterruptedException e) {
				e.printStackTrace();
			}
			return true;
		}

		@Override
		protected void onPostExecute(Boolean result) {
			super.onPostExecute(result);
			mypDialog.cancel();
		}

		@Override
		protected void onPreExecute() {
			// TODO Auto-generated method stub
			super.onPreExecute();
			mypDialog = new ProgressDialog(PLBindPositionActivity.this);
			mypDialog.setProgressStyle(ProgressDialog.STYLE_SPINNER);
			mypDialog.setMessage("加载中...");
			mypDialog.setCanceledOnTouchOutside(false);
			mypDialog.setCancelable(false);
			mypDialog.show();
		}

	}

	private void open() {
		barcode2D.open(this, this);
	}

	private void start() {
		barcode2D.startScan(this);
	}

	private void stop() {
		barcode2D.stopScan(this);
	}

	private void close() {
		barcode2D.stopScan(this);
		barcode2D.close(this);
	}
}