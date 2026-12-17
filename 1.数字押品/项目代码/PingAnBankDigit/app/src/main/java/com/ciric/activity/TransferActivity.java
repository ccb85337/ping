package com.ciric.activity;

import java.io.ByteArrayInputStream;
import java.io.InputStream;
import java.sql.Date;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.HashMap;
import java.util.Iterator;
import java.util.Map;
import java.util.Map.Entry;

import rfid.lib.client.RfidClient;
import com.ciric.adapter.MySimpleAdapterForReader;
//import com.ciric.adapter.SelectPlanAdapter;
import com.ciric.adapter.TransferPlanSelectAdapter;
import com.ciric.adapter.TransferPlanTagsAdapter;
//import com.ciric.adapter.SelectPlanAdapter;
import com.ciric.adapter.TransferPlanSelectAdapter.ViewHolder;
import com.ciric.adapter.TransferPlanTagsAdapter.ViewHolderTags;
import com.ciric.bean.CheckPlanBean;
import com.ciric.bean.InfoDetailBean;
import com.ciric.bean.InputPlan;
import com.ciric.bean.LoginResponse;
import com.ciric.bean.LoginResponseLab;
import com.ciric.bean.PlanOverView;
import com.ciric.bean.TransferPlanTaskBean;
import com.ciric.bean.TransferTaskBean;
import com.ciric.bean.TransferUploadBean;
import com.ciric.db.DBFactory;
import com.ciric.thread.GetDetailInfo;
import com.ciric.thread.RequestThreads;
import com.ciric.thread.TransferDownloadHandlerThread;
import com.ciric.thread.TransferHandlerSelectTaskThread;
import com.ciric.thread.TransferSetPosiThread;
import com.ciric.thread.TransferTagsCompareThread;
import com.ciric.util.InventoryUtil;
import com.ciric.util.RfidReader;
import com.ciric.util.Sound;
import com.ciric.util.Tools;
import com.ciric.util.TransferParser;
import com.ciric.util.resultParser;
//import com.rscja.team.qcom.deviceapi.L;
//import com.uhf.api.cls.Reader;
//import com.uhf.api.cls.Reader.AntPower;
//import com.uhf.api.cls.Reader.AntPowerConf;
//import com.uhf.api.cls.Reader.Inv_Potl;
//import com.uhf.api.cls.Reader.Inv_Potls_ST;
//import com.uhf.api.cls.Reader.Mtr_Param;
//import com.uhf.api.cls.Reader.READER_ERR;
//import com.uhf.api.cls.Reader.SL_TagProtocol;

import android.annotation.SuppressLint;
import android.app.Activity;
import android.app.AlertDialog;
import android.app.ProgressDialog;
import android.content.Context;
import android.content.DialogInterface;
import android.content.Intent;
import android.content.DialogInterface.OnClickListener;
import android.graphics.Color;
import android.graphics.drawable.AnimationDrawable;
import android.os.Bundle;
import android.os.Handler;
import android.os.Message;
import android.util.Log;
import android.view.Display;
import android.view.KeyEvent;
import android.view.LayoutInflater;
import android.view.View;
import android.view.WindowManager;
import android.view.inputmethod.InputMethodManager;
import android.widget.AdapterView;
import android.widget.Button;
import android.widget.CheckBox;
import android.widget.CompoundButton;
import android.widget.EditText;
import android.widget.ImageButton;
import android.widget.LinearLayout;
import android.widget.ListView;
import android.widget.RelativeLayout;
import android.widget.TextView;
import android.widget.Toast;
import android.widget.AdapterView.OnItemClickListener;

@SuppressLint("NewApi")
public class TransferActivity extends BaseActivity
{
	// 等待界面相关
	private ProgressDialog dialog;
	private ListView listView;// 标签显示列表
	private ListView taskListView;// 任务计划显示列表
	private Button BtnRead;// 读标签
	private TextView readerState;// 读写器状态
	private Button BtnSubmit;// 完成提交
//	private Reader Jreader;// 读写器
	private Handler handler;// 读写器操作handler
	private ArrayList<InputPlan> choosePlan_list = new ArrayList<InputPlan>();// 保存的是你选择的计划任务的入库信息
	private ArrayList<PlanOverView> planOverView_list = new ArrayList<PlanOverView>();
	private ArrayList<TransferPlanTaskBean> transferTaskPlan_list = new ArrayList<TransferPlanTaskBean>();
	private TransferPlanSelectAdapter transferSelectAdapter;
	private TransferPlanTagsAdapter transferTagApdater;
	private ArrayList<String> taskList = new ArrayList<String>();
	private int checkNum;
	String[] tag = null;// 存放标签
	private ArrayList<String> tag_in_plan = new ArrayList<String>();// 盘询到在计划内的标签集合
	private ArrayList<String> tag_out_plan = new ArrayList<String>();
	private Button BtnSetting;
	private DBFactory dbfactory;
	private ArrayList<TransferTaskBean> matchSelectedTaskIdTagsList = new ArrayList<TransferTaskBean>();
	private ArrayList<String> position_list = new ArrayList<String>();
	private Button BtnReaderResult;
	private Button BtnReaderResultBack;
	private RelativeLayout readerResultCon;
	private ListView listReaderResult;
	private LoginResponse LoginRes = null;
	private RelativeLayout loadingCon;
	private AnimationDrawable loadingAnimation;
	private View DirectInitLoading;

	private RelativeLayout detail_con;
	private Button BtnCloseDetail;
	private String position_id = null;

	private CheckBox CB_undo;
	private CheckBox CB_done;
	static String sql_condition = "where state<>'2'";

	private TextView TvShowSelectCnt;

	private Button BtnSearchPosi;// 扫描模式切换按钮
	private boolean isSearchGoods = true;// 是否是扫描押品

	// private TextView TvSearchState;//扫描状态提示：货架 /押品

	// private RelativeLayout confirmDialog;// 上传确认框的明细容器

	// private LinearLayout confirmDataCon;
	private Button confirm_ok;
	private Button confirm_cancle;

	private boolean isUpload = false;
	private View myview;// 明细对话框布局
	public static TransferActivity instance = null;
	private String click_tag_id;
	private String click_tag_posi;
	public AlertDialog alert;
	// private Handler handlersb;
	private InfoDetailBean infodetail = new InfoDetailBean("", "", "", "", "",
			"");
	// private Button BtnHandler;

	private Button BtnSwitchPlan;
	private Button BtnSwitchTags;
	private LinearLayout plan_con;
	private LinearLayout tags_con;
	private ArrayList<String> finishTaskList = new ArrayList<String>();

	private RfidClient rfid;
	// private ScanBase scan;
	static final int READ = 0x02;
	private ArrayList<String> scanList500ms = new ArrayList<String>();

	private EditText EtInputPosi;
	private Button BtnConfirmSetPosi;
	private LinearLayout confirmInputPosi_mother;
	// private TransferSetPosiThread transferSetPosiThread;
	// ArrayList<TransferTaskBean> selectBeanList;

	/**********************************/
	private TransferTagsCompareThread transferTagsCompareThread;
	private Map<String, String> matchMap = new HashMap<String, String>();
	private Map<String, Integer> tagsListMap = new HashMap<String, Integer>();
	private TextView TvReadNumber;
	private TextView TvTotalNumber;
	private String oldPosi;
	private String TYPE;
	private TextView transfer_title;
	private LinearLayout transfer_btn_con;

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
	//
	private boolean inShPosScanState = false;// 货架位按钮状态，是扫描中还是不在扫描
	private boolean shelveFlag = false;// 确定扫描的是货架标签
	private boolean inShTagScanState = false;// 实物按钮状态，是扫描中还是不在扫描
	private boolean tagFlag = false;// 确定扫描的是实物标签

	private static int SCANPOSITION = 0x4344;
	private static int CONFIRMLIST = 0x4345;

	@Override
	protected void onCreate(Bundle savedInstanceState)
	{
		// TODO 自动生成的方法存根
		super.onCreate(savedInstanceState);
		getWindow().setFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON,
				WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON);
		instance = TransferActivity.this;
		setContentView(R.layout.activity_transfer);
		TYPE = getIntent().getStringExtra("type");// 从上一个activity传回的数据
		// 等待界面初始化
		dialog = new ProgressDialog(this);
		dialog.setMessage("处理中请稍后...");
		// handler = new Handler();
		handler = new Handler()
		{
			@Override
			public void handleMessage(Message msg)
			{
				// TODO 自动生成的方法存根
				super.handleMessage(msg);
				if (msg.what == 0x113)
				{// 请求详情
					Log.e("返回数据", "数据");
					infodetail = (InfoDetailBean) msg.obj;
					Log.e("返回码", infodetail.getRetvalue());
					// 获取自定义布局文件
					LayoutInflater inflater = getLayoutInflater();
					myview = inflater.inflate(R.layout.view_infodetail_layout,
							null);
					// 显示详情对话框
					if (infodetail.getRetvalue().equals("105"))
					{
						ErrorWindow("错误代码：105，该标签不存在");
					} else if (infodetail.getRetvalue().equals("000"))
					{// 返回000，有数据
						showDetailDialog(myview, infodetail, click_tag_id);
					} else
					{
						ErrorWindow("网络连接不畅!");
					}
					// dialog.dismiss();
					stopAnimateLoadingData();
					// 监听详情对话框按钮事件
					Button BtnStartSearchTags = (Button) myview
							.findViewById(R.id.btn_detail_view_start_search);
					BtnStartSearchTags
							.setOnClickListener(new View.OnClickListener()
							{
								public void onClick(View v)
								{
									// TODO 自动生成的方法存根
									Toast.makeText(getApplicationContext(),
											"start", Toast.LENGTH_LONG).show();
									String tag_id = click_tag_id;// TvTagId.getText().toString();
									String sys_posi = infodetail.getPosition();// TvTagSysPosi.getText().toString();
									Intent in = new Intent(
											TransferActivity.this,
											SearchTagActivity.class);
									in.putExtra("tag_id", tag_id);
									in.putExtra("sysposi", sys_posi);
									startActivityForResult(in, 100);
								}
							});
					ImageButton BtnCloseDetail = (ImageButton) myview
							.findViewById(R.id.btn_close_detail);
					BtnCloseDetail
							.setOnClickListener(new View.OnClickListener()
							{
								public void onClick(View v)
								{
									// TODO 自动生成的方法存根
									// alert.cancel();
									alert.dismiss();
								}
							});
				} else if (msg.what == 0x112)
				{// 上传转移结果返回
					loadingAnimation.stop();// 数据返回就停止动画
					DirectInitLoading.setVisibility(View.GONE);// 数据返回停止动画后将动画容器隐藏
					loadingCon.setVisibility(View.GONE);// 隐藏动画容器
					String res = msg.obj.toString();// 返回的结果代码
					Tools.writeLog(getApplicationContext(), "【调拨上传返回】" + res
							+ "\n\n");
					if (msg.arg1 == -1)
					{
						ErrorWindow("上传发生异常！请检查网络");
					} else
					{
						if (msg.obj.toString().length() > 38)
						{// 只有大于38才是从服务器返回的结果
							String res_xml = msg.obj.toString();
							String res_xml_root = res_xml.substring(38,
									res_xml.length());
							// 返回处理代码
							Log.e("resCode", res_xml_root);
							InputStream is = new ByteArrayInputStream(
									res_xml_root.getBytes());

							try
							{
								resultParser result_parser = new resultParser();
								result_parser = new resultParser();
								res = result_parser.parse(res_xml_root);
								if (res.equals("000"))
								{// 返回成功代码
									Toast.makeText(getApplicationContext(),
											"服务器提示：提交成功", Toast.LENGTH_LONG).show();
									// updateTagStateAfterSubmit();
									updateFinishTaskState(finishTaskList);// 更新被提交任务的状态
									// 跳转到任务界面
									showTaskListAfterSubmit();
									// 更新
									handler.postDelayed(runUpdateTaskList, 0);
									//
									hideButton();
								} else
								{
									Toast.makeText(getApplicationContext(),
											"错误代码：" + res, Toast.LENGTH_LONG).show();
								}
							} catch (Exception e)
							{
								// TODO 自动生成的 catch 块
								e.printStackTrace();
							}
						} else
						{
							Log.e("上传返回结果_ERROR", msg.obj.toString());
							// updateTagStateAfterSubmit();//仅用于调试------------------------------
						}
					}
				} else if (msg.what == 0x111)
				{// 请求调拨任务,机器返回
					String response_transfer_task_xml = msg.obj.toString();
					//
					if (msg.arg1 == -1)
					{
						InputStream inputStream = getResources()
								.openRawResource(R.raw.transfertest1);
						String test_xml = InventoryUtil.getStringGBK(inputStream);
						response_transfer_task_xml = test_xml;
					}
					// try {
					// writeDataToDatabase();
					// } catch (Exception e) {
					// // TODO Auto-generated catch block
					// e.printStackTrace();
					// handler.sendEmptyMessage(UPDATE_UI);
					// }
					//

					Tools.writeLog(getApplicationContext(), "【请求调拨任务返回】"
							+ response_transfer_task_xml + "\n\n");
					handlerDownloadTask(response_transfer_task_xml);
					if (response_transfer_task_xml.length() > 38)
					{// 请求有结果,但不一定是正确的数据

					} else
					{// 超时等等原因
						Log.e("请求调拨任务的结果_ERROR:", response_transfer_task_xml);
						ErrorWindow("未能请求到数据，请检查网络，如果不是网络问题请联系系统管理员");
						stopAnimateLoadingData();
					}
				} else if (msg.what == READ)
				{// 扫描返回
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

					String temp = data;// 获得扫描数据

					if (temp.length() < 8)
						return;
					// System.out.println("扫描到数据: " + temp);
					String mydata;
					String shelveHead = temp.substring(0, 1);
					Log.e("头", shelveHead);
					if (shelveHead.equals("F"))
					{// 读到的是货架位标签
						// Sound.callAlarm(getApplicationContext());//声音提醒
						position_id = temp.substring(1, 7);
						Log.e("货架位 ：", position_id);
						mydata = temp;
					} else
					{
						if (temp.length() == 24)
						{
							// Sound.callAlarm(getApplicationContext());//声音提醒
							mydata = temp.substring(3, 24);
						} else
						{
							mydata = temp;
						}
					}
					scanList500ms.add(mydata);
				} else if (msg.what == 0x114)
				{// 解析完毕，并返回数据
					// Toast.makeText(getApplicationContext(), "解析完毕",
					// 1000).show();
					transferTaskPlan_list = (ArrayList<TransferPlanTaskBean>) msg.obj;
					initTaskList_taskMain();
					stopAnimateLoadingData();
				} else if (msg.what == 0x115)
				{// 返回某个任务下的押品明细
					// Toast.makeText(getApplicationContext(), "成功获取任务详情",
					// 1000).show();
					matchSelectedTaskIdTagsList.clear();
					matchSelectedTaskIdTagsList
							.addAll((ArrayList<TransferTaskBean>) msg.obj);
					ArrayList<TransferTaskBean> tempTagsList = (ArrayList<TransferTaskBean>) msg.obj;
					if (tempTagsList.size() > 0)
					{
						oldPosi = tempTagsList.get(0).getPosi_now();
					}
					TvTotalNumber.setText(String.valueOf(tempTagsList.size()));
					sortList();
					tagsListMap.clear();
					for (int i = 0; i < tempTagsList.size(); i++)
					{
						tagsListMap.put(tempTagsList.get(i).getTag_id(), i);
					}
					Log.e("tagsListMap长度", String.valueOf(tagsListMap.size()));
					transferTagApdater.notifyDataSetChanged();
					chooseResultButtonColorMethod();
					showButton();
					showTabTags();
					stopAnimateLoadingData();
				} else if (msg.what == 0x123)
				{// 扫描的的匹配数据
					matchMap.putAll((Map<String, String>) msg.obj);
					TvReadNumber.setText(String.valueOf(matchMap.size()));
					// Log.e("匹配map的长度:",String.valueOf(matchMap.size()));
					// ////////////////////////////////////////
					// 迭代符合的标签map，获取符合map的键与值，
					// 再对比所有数据map，获取该标签所在的index，设置为true;
					// ////////////////////////////////////////
					int index;
					Iterator it = matchMap.entrySet().iterator();
					while (it.hasNext())
					{
						Entry<String, Object> entry = (Entry) it.next();
						Object oj = entry.getKey();
						if (tagsListMap.containsKey(oj.toString()))
						{// 如果包含该键（标签id）
							index = tagsListMap.get(oj.toString());// 获取该标签所在的列表中的index
							TransferPlanTagsAdapter.getIsSelected().put(index,
									true);// 设置选中
						}
					}
					transferTagApdater.notifyDataSetChanged();// 刷新
				} else if (msg.what == 0x116)
				{// 设置调拨位置
					stopAnimateLoadingData();
					int updateResult = Integer.parseInt(msg.obj.toString());

					if (updateResult > 0)
					{
						int index;
						Iterator it = TransferPlanTagsAdapter.getIsSelected()
								.entrySet().iterator();
						while (it.hasNext())
						{
							Entry<String, Object> entry = (Entry) it.next();
							Object oj = entry.getKey();
							Log.e("选中的index", oj.toString());
							matchSelectedTaskIdTagsList.get(
									Integer.parseInt(oj.toString()))
									.setPosi_new(position_id);
						}
						transferTagApdater.notifyDataSetChanged();
					} else
					{

					}
					/***********************************************
					 * 下面这段代码对工作台非常重要，如果不清理这些变量，会导致 前面扫到的标签也会被选中。但是手持机可以不需要这段代码，
					 * 经过测试手持机是正常的。难道又是mips的线程搞的鬼吗？
					 **********************************************/
					// 将scanList500ms扫描到的标签转换存放于此变量，重新初始化（清空）
					tag = new String[] {};
					// 每500ms扫描到的标签存放于该map中，清空
					scanList500ms.clear();
					// 任务中被扫描的标签存放于该map，重新初始化
					matchMap = new HashMap<String, String>();
					// 清空
					matchMap.clear();

					// 清空选择
					if (TYPE.equals("1"))
					{
						emptyMySetBound();
					}

					// 重排序
					sortList();
				} else if (msg.what == EXIT)
				{
					TransferActivity.this.finish();
				}
				/*******
				 * 扫描到货架位后执行的一系列动作，最重要就是把线程停止
				 */
				else if (msg.what == SCANPOSITION)
				{
					// show position
					// EtInputPosi.setText(position_id);
					// load animation
					InventoryUtil.startLoadingAnimate(ANIMATION_loadingCon,
							ANIMATION_loadingAnimation, ANIMATION_loadingView,
							ANIMATION_loadingInfo, INFO_loadingdata);
					//
					isSearchGoods = true;
					// start reader
					reader.stopRead();
					// stop thread
					handler.removeCallbacks(runable);
					// change button text
					BtnSearchPosi.setText("扫描新货架位");
					inShPosScanState = !inShPosScanState;
					// update data
					searchPosiToChangeNewPosition(position_id);
				}
				/*****
				 * 提交确认单
				 */
				else if (msg.what == CONFIRMLIST)
				{
					chooseResultButtonColorMethod();
					new Thread()
					{
						@Override
						public void run()
						{
							// TODO Auto-generated method stub
							super.run();
							try
							{
								// confirmDataCon.removeAllViews();
								ArrayList<String> transferId_list = new ArrayList<String>();
								transferId_list = getTransferPlanSelectedTaskIdList();
								for (int i = 0; i < transferId_list.size(); i++)
								{
									String transferId = transferId_list.get(i);
									dbfactory.updatePartTransferTagList(
											transferId, oldPosi);
									position_list.clear();// 清空位置列表
									position_list = getPositionListByTransfersID(transferId);
									Log.e("GET:TransfersID", transferId);// 打印位置列表
									Log.e("GET:position_list",
											String.valueOf(position_list));// 打印位置列表
									// String aTaskTagsCnt = dbfactory
									// .getATaskTagsCnt(transferId);
									// String aTaskName = dbfactory
									// .getATaskName(transferId);
									// // getATaskUploadBeanList(transferId);
									// newConfirmToUpload(
									// getATaskUploadBeanList(transferId),
									// aTaskName, String.valueOf(aTaskTagsCnt),
									// isHandlerAll(transferId));
									uploadTransferInfo();
								}
							} catch (Exception e)
							{
								// TODO 自动生成的 catch 块
								e.printStackTrace();
							}
						}
					}.start();

				}
			}

		};
		initRfid();
		initView();
		initData();
	}

	private Runnable runable = new Runnable()
	{
		public void run()
		{
			// TODO Auto-generated method stub
			int leng = scanList500ms.size();
			tag = new String[leng];
			for (int i = 0; i < leng; i++)
			{
				tag[i] = scanList500ms.get(i);
				Log.e("tag", scanList500ms.get(i));
			}
			scanList500ms.clear();
			Log.e("tag长度", String.valueOf(tag.length));
			getRfidTag();
			handler.postDelayed(runable, 500);
		}
	};

	public void getRfidTag()
	{
		if (isSearchGoods)
		{// 扫描押品
			handler.postDelayed(compareTagRunnable, 0);
		} else
		{// 扫描货架
			if (position_id == null)
			{
				// do nothing
			} else
			{
				if (position_id.length() == 6)
				{// 扫到货架位后才能进行更新
					Log.e("当前货架位", position_id);
					handler.sendEmptyMessage(SCANPOSITION);
					// //show position
					// EtInputPosi.setText(position_id);
					// //load animation
					// InventoryUtil.startLoadingAnimate(ANIMATION_loadingCon,ANIMATION_loadingAnimation,
					// ANIMATION_loadingView,ANIMATION_loadingInfo,INFO_exitting);
					// //
					// isSearchGoods = true;
					// //start reader
					// reader.stopRead();
					// //stop thread
					// handler.removeCallbacks(runable);
					// //change button text
					// BtnSearchPosi.setText("扫描新货架位");
					// inShPosScanState = !inShPosScanState;
					// searchPosiToChangeNewPosition(position_id);
				}
			}
		}
	}

	private Runnable compareTagRunnable = new Runnable()
	{
		public void run()
		{
			// TODO 自动生成的方法存根
			compareTags(tag);
		}
	};

	public void compareTags(String[] tags)
	{
		transferTagsCompareThread
				.setPlan_id(getTransferPlanSelectedTaskIdList().get(0));
		Message msgCompare = new Message();
		msgCompare.what = 0x122;
		msgCompare.obj = tags;
		transferTagsCompareThread.mHandler.sendMessage(msgCompare);
	}

	// 对标签排序刷新显示
	public void sortList()
	{
		if (matchSelectedTaskIdTagsList == null)
		{
			// do nothing
		} else
		{
			// 对tagsLVNoFinishList里面的标签进行排序
			Collections.sort(matchSelectedTaskIdTagsList,
					new Comparator<TransferTaskBean>()
					{
						public int compare(TransferTaskBean arg0,
								TransferTaskBean arg1)
						{
							return arg0.getPosi_new().compareTo(
									arg1.getPosi_new());
						}
					});
			// 刷新
			transferTagApdater = new TransferPlanTagsAdapter(getApplication(),
					matchSelectedTaskIdTagsList);
			listView.setAdapter(transferTagApdater);// 绑定适配器
			transferTagApdater.notifyDataSetChanged();

			// 重新把排列的数据添加到到map列表中
			tagsListMap.clear();
			for (int i = 0; i < matchSelectedTaskIdTagsList.size(); i++)
			{
				tagsListMap.put(matchSelectedTaskIdTagsList.get(i).getTag_id(),
						i);
			}
		}

	}

	public void uploadTransferInfo()
	{
		// TODO 自动生成的方法存根
		isUpload = true;
		String up_xml = "NULL";
		ArrayList<String> transferId_list = new ArrayList<String>();
		// transferId_list = getTransferIdList();
		transferId_list = getTransferPlanSelectedTaskIdList();
		finishTaskList.clear();
		for (int i = 0; i < transferId_list.size(); i++)
		{
			String transferId = transferId_list.get(i);
			String transfersname = dbfactory.getATaskName(transferId);
			// 全部完成的任务才能获取相关数据组装成xml并提交
			if (isHandlerAll(transferId))
			{
				if (!isSubmit(transferId))
				{
					try
					{
						up_xml = create_UpLoad_xml(
								getATaskUploadBeanList(transferId), transferId);
						Tools.writeLog(getApplicationContext(), "【调拨任务完成上传】"
								+ up_xml + "\n\n");
						uploadTransferResult(up_xml);// 启动线程上传数据
						finishTaskList.add(transferId);
						Toast.makeText(getApplicationContext(),
								"正在提交【任务" + transfersname + "】", Toast.LENGTH_LONG).show();
					} catch (Exception e)
					{
						// TODO 自动生成的 catch 块
						e.printStackTrace();
					}
					Log.e("div",
							"******************************************************************************");
					Log.e("上传的XML_转移", up_xml);// 打印上传的XML格式数据
				} else
				{
					Toast.makeText(getApplicationContext(),
							"任务【" + transfersname + "】已完成，本次不提交", Toast.LENGTH_LONG).show();
					stopAnimateLoadingData();// 停止动画
				}
			} else
			{
				Toast.makeText(getApplicationContext(),
						"任务【" + transfersname + "】没有全部完成，未被提交", Toast.LENGTH_LONG).show();
				stopAnimateLoadingData();// 停止动画
			}
		}
	}

	@SuppressLint("NewApi")
	protected void ConfirmDialog()
	{

		AlertDialog.Builder builder = new AlertDialog.Builder(
				TransferActivity.this);
		builder.setTitle("您确定要提交吗？")
				.setNegativeButton("取消", new OnClickListener()
				{
					public void onClick(DialogInterface dialog, int which)
					{

					}
				})
				.setPositiveButton("确定", new OnClickListener()
				{
					public void onClick(DialogInterface dialog, int which)
					{
						loadingData();
						handler.sendEmptyMessage(CONFIRMLIST);

					}
				});
		AlertDialog ad = builder.create();
		ad.show();

	}

	@Override
	protected void onStart()
	{
		// TODO 自动生成的方法存根
		super.onStart();
		sql_condition = "where state<>'2'";
	}

	@Override
	protected void onStop()
	{
		// TODO 自动生成的方法存根
		super.onStop();
	}

	// 监听顶部的返回按钮
	public void transferTopReturnBtnOnClick(View v)
	{
		// if(stopReadingFlag()){
		// TransferActivity.this.finish();
		// }
		checkExit();
	}

	/************************************************************************
	 * \ 将扫描的的数据更新数据区 这里有个问题就是在扫描过程中标签在数组中是无序的，所以更新的时候会导致列表数据位置有波动。
	 * 如果客户有特殊要求，我可以牺牲性能，从数据库中读取数据，这样就不会造成数据波动。 \
	 ************************************************************************/
	public void changeTagList()
	{
		transferTagApdater.notifyDataSetChanged();
	}

	/************************************************************************
	 * \ 获取需要上传的数据，该数据是根据位置来分类的，存放在一个bean类中
	 * 这个获取的过程有些复杂，如果需要调整的数据很多，那么会导致性能下降很快，但是实际情况是不能可有那么 多押品需要调整 \
	 ************************************************************************/
	// public ArrayList<TransferUploadBean> getUploadBeanList(){
	// String this_position;
	// String this_tag;
	// String this_planid;
	// String sql ="";
	// String pawnids="";
	//
	// ArrayList<TransferUploadBean> transfer_upload_list = new
	// ArrayList<TransferUploadBean>();
	// ArrayList<String> tags_list = new ArrayList<String>();
	// Log.e("position_list长度:", String.valueOf(position_list.size()));
	// Log.e("matchSelectedTaskIdTagsList长度:",
	// String.valueOf(matchSelectedTaskIdTagsList.size()));
	// for(int i=0;i<position_list.size();i++){
	// this_position = position_list.get(i);
	// pawnids="";
	// tags_list.clear();
	// TransferUploadBean transfer_upload_bean = new TransferUploadBean();
	// transfer_upload_bean.setPosition_id(this_position);
	// for(int j=0;j<matchSelectedTaskIdTagsList.size();j++){
	// this_tag = matchSelectedTaskIdTagsList.get(j).getTag_id();//标签id
	// this_planid = matchSelectedTaskIdTagsList.get(j).getTransferid(); //计划Id
	// sql =
	// "select tag_id from transfer where transfersid='"+this_planid+"' and tag_id ='"+this_tag+"' and posi_new ='"+this_position+"' and state='0';";
	// tags_list = dbfactory.getPositionTags(sql);//赋值，需要清空
	//
	// for(int k=0;k<tags_list.size();k++){
	// pawnids +=tags_list.get(k)+"_";
	// }
	// }
	// Log.e("pawnids-out:", pawnids);
	// //注意：这里设定已经提交的（完成的不能再重复提交）,这样，可能对应位置下没有标签，那么必须判断标签数据的长度，否则会抛出StringIndexOutOfBoundsException的错误
	// if(pawnids.length()>0){
	// pawnids = pawnids.substring(0,pawnids.length()-1);
	// transfer_upload_bean.setTagsStr(pawnids);
	// transfer_upload_list.add(transfer_upload_bean);
	// }
	// }
	// Log.e("提交的长度",String.valueOf(transfer_upload_list.size()));
	// return transfer_upload_list;
	// }

	public ArrayList<TransferUploadBean> getUploadBeanList()
	{
		String this_position;
		String this_tag;
		String this_planid;
		String sql = "";
		String pawnids = "";

		ArrayList<TransferUploadBean> transfer_upload_list = new ArrayList<TransferUploadBean>();
		ArrayList<String> tags_list = new ArrayList<String>();
		Log.e("position_list长度:", String.valueOf(position_list.size()));
		Log.e("matchSelected长度:", String.valueOf(matchSelectedTaskIdTagsList.size()));
		for (int i = 0; i < position_list.size(); i++)
		{
			this_position = position_list.get(i);
			pawnids = "";
			tags_list.clear();
			TransferUploadBean transfer_upload_bean = new TransferUploadBean();
			transfer_upload_bean.setPosition_id(this_position);
			for (int j = 0; j < matchSelectedTaskIdTagsList.size(); j++)
			{
				this_tag = matchSelectedTaskIdTagsList.get(j).getTag_id();// 标签id
				this_planid = matchSelectedTaskIdTagsList.get(j)
						.getTransferid(); // 计划Id
				sql = "select tag_id from transfer where transfersid='"
						+ this_planid + "' and tag_id ='" + this_tag
						+ "' and posi_new ='" + this_position
						+ "' and state='0';";
				tags_list = dbfactory.getPositionTags(sql);// 赋值，需要清空

				for (int k = 0; k < tags_list.size(); k++)
				{
					pawnids += tags_list.get(k) + "_";
				}
			}
			Log.e("pawnids-out:", pawnids);
			// 注意：这里设定已经提交的（完成的不能再重复提交）,这样，可能对应位置下没有标签，那么必须判断标签数据的长度，否则会抛出StringIndexOutOfBoundsException的错误
			if (pawnids.length() > 0)
			{
				pawnids = pawnids.substring(0, pawnids.length() - 1);
				transfer_upload_bean.setTagsStr(pawnids);
				transfer_upload_list.add(transfer_upload_bean);
			}
		}
		Log.e("提交的长度", String.valueOf(transfer_upload_list.size()));
		return transfer_upload_list;
	}

	/************************************************************************
	 * \ 初始化View \
	 ************************************************************************/
	public void initView()
	{
		BtnRead = (Button) findViewById(R.id.btn_read);
		readerState = (TextView) findViewById(R.id.readerState);
		BtnSubmit = (Button) findViewById(R.id.btn_submit);
		listView = (ListView) findViewById(R.id.check_list);
		taskListView = (ListView) findViewById(R.id.task_list);
		BtnSetting = (Button) findViewById(R.id.btn_setting);
		BtnReaderResult = (Button) findViewById(R.id.btn_viewReaderResult);
		readerResultCon = (RelativeLayout) findViewById(R.id.readerResultLayout);
		listReaderResult = (ListView) findViewById(R.id.list_readerResult);
		BtnReaderResultBack = (Button) findViewById(R.id.btn_readerResultBack);

		loadingCon = (RelativeLayout) findViewById(R.id.loading_con);
		// ---------------------------------------------------------------明细
		detail_con = (RelativeLayout) findViewById(R.id.tag_info_detail_con);
		BtnCloseDetail = (Button) findViewById(R.id.close_detail);

		// ----------------------------------------------------------------
		CB_undo = (CheckBox) findViewById(R.id.cb_undo);
		CB_done = (CheckBox) findViewById(R.id.cb_done);
		TvShowSelectCnt = (TextView) findViewById(R.id.tv_show_select_cnt);

		BtnSearchPosi = (Button) findViewById(R.id.btn_search_posi);

		// ----------------------------
		// confirmDialog = (RelativeLayout) findViewById(R.id.confirmDialog);
		// confirmDataCon = (LinearLayout) findViewById(R.id.confirmDataCon);

		confirm_ok = (Button) findViewById(R.id.confirm_OK);
		confirm_cancle = (Button) findViewById(R.id.confirm_cancle);
		// ------------------------------
		LoginRes = LoginResponseLab.get(getApplicationContext())
				.getLoginResponse();// 登陆信息获取
		//

		BtnSwitchPlan = (Button) findViewById(R.id.switch_plan);
		BtnSwitchTags = (Button) findViewById(R.id.switch_scan);
		BtnSwitchTags.setBackgroundResource(R.drawable.bg_list_item);
		plan_con = (LinearLayout) findViewById(R.id.btn_con);
		tags_con = (LinearLayout) findViewById(R.id.li_view_con);

		//
		EtInputPosi = (EditText) findViewById(R.id.input_posi);
		BtnConfirmSetPosi = (Button) findViewById(R.id.confirmInputPosi);

		confirmInputPosi_mother = (LinearLayout) findViewById(R.id.confirmInputPosi_mother);

		TvReadNumber = (TextView) findViewById(R.id.scan_number);
		TvTotalNumber = (TextView) findViewById(R.id.total_number);
		transfer_title = (TextView) findViewById(R.id.transfer_title);
		transfer_btn_con = (LinearLayout) findViewById(R.id.transfer_btn_con);

		ANIMATION_loadingCon = (RelativeLayout) findViewById(R.id.loading_con);
		ANIMATION_loadingView = (View) findViewById(R.id.directsend_loading_view);
		ANIMATION_loadingAnimation = (AnimationDrawable) ANIMATION_loadingView
				.getBackground();
		ANIMATION_loadingInfo = (TextView) findViewById(R.id.loading_info);

		// 任务列表项点击监听，改变任务相中状态，其中checkBox选中状态主要存放在一个hashmap中，键:item的index/值：true|false
		CB_undo.setOnCheckedChangeListener(new CompoundButton.OnCheckedChangeListener()
		{

			public void onCheckedChanged(CompoundButton buttonView,
					boolean isChecked)
			{
				// TODO 自动生成的方法存根
				String sql = "";
				if (isChecked)
				{
					// Toast.makeText(getApplicationContext(),
					// "cb_undo selected", 1000).show();
					if (CB_done.isChecked())
					{
						sql = "";
					} else
					{
						sql = "where state<>'2'";
					}
				} else
				{
					// Toast.makeText(getApplicationContext(),
					// "cb_undo no select", 1000).show();
					if (CB_done.isChecked())
					{
						sql = "where state = '2'";
					} else
					{
						sql = "null";
					}
				}
				sql_condition = sql;
				transferTaskPlan_list.clear();
				// transferTaskPlan_list.addAll(dbfactory.getTransferTaskClass(sql_condition));
				transferSelectAdapter.notifyDataSetChanged();
				TvShowSelectCnt.setText("调拨任务列表，共有"
						+ String.valueOf(transferTaskPlan_list.size()) + "条任务");
			}
		});

		CB_done.setOnCheckedChangeListener(new CompoundButton.OnCheckedChangeListener()
		{

			public void onCheckedChanged(CompoundButton buttonView,
					boolean isChecked)
			{
				// TODO 自动生成的方法存根
				String sql = "";
				if (isChecked)
				{
					// Toast.makeText(getApplicationContext(),
					// "cb_done selected", 1000).show();
					if (CB_undo.isChecked())
					{
						sql = "";
					} else
					{
						sql = "where state = '2'";
					}
				} else
				{
					// Toast.makeText(getApplicationContext(),
					// "cb_done no select", 1000).show();
					// CB_undo.setChecked(true);
					if (CB_undo.isChecked())
					{
						sql = "where state<>'2'";
					} else
					{
						sql = "null";
					}
				}
				sql_condition = sql;
				transferTaskPlan_list.clear();
				// transferTaskPlan_list.addAll(dbfactory.getTransferTaskClass(sql_condition));
				transferSelectAdapter.notifyDataSetChanged();
				TvShowSelectCnt.setText("调拨任务列表，共有"
						+ String.valueOf(transferTaskPlan_list.size()) + "条");
			}
		});

		BtnRead.setOnClickListener(new View.OnClickListener()
		{
			public void onClick(View v)
			{
				// TODO 自动生成的方法存根
				if (BtnRead.getText().toString().equals("扫描实物"))
				{
					if (BtnSearchPosi.getText().equals("扫描新货架位"))
					{
						try
						{
							reader.startRead();
						} catch (Exception e)
						{
							e.printStackTrace();
							return;
						}
						isSearchGoods = true;
						BtnRead.setText("停止");
						// matchSelectedTaskIdTagsList.clear();//重新扫描时清空数据
						// 开始扫描
						// scan.startScan();//开始实物标签扫描
						showTabTags();// 显示扫描结果
						handler.postDelayed(runable, 500);
					} else
					{
						Toast.makeText(getApplicationContext(), "请先停止扫描新货架位",
								Toast.LENGTH_LONG).show();
					}
				} else if (BtnRead.getText().toString().equals("停止"))
				{
					// scan.stopScan();
					reader.stopRead();
					handler.removeCallbacks(runable);
					BtnRead.setText("扫描实物");
					// BtnSearchPosi.setBackgroundResource(R.drawable.btn_style_one_normal);
					// BtnRead.setBackgroundResource(R.drawable.btn_back_yellow_normal);
				}
				inShTagScanState = !inShTagScanState;
			}
		});

		BtnSetting.setOnClickListener(new View.OnClickListener()
		{
			public void onClick(View v)
			{
				// TODO 自动生成的方法存根
				// ErrorWindow("hello");
				// getInputtableCount();
			}
		});
		BtnReaderResult.setOnClickListener(new View.OnClickListener()
		{
			public void onClick(View v)
			{
				// TODO 自动生成的方法存根
				if (tag == null)
				{
					ErrorWindow("NULL");
				} else
				{
					readerResultCon.setVisibility(View.VISIBLE);
					// listReaderResult.setAdapter(new
					// ArrayAdapter<String>(CheckPlanActiviy.this,
					// android.R.layout.simple_expandable_list_item_1,tag));
					MySimpleAdapterForReader manAdapter = new MySimpleAdapterForReader(
							getApplicationContext(), tag);
					listReaderResult.setAdapter(manAdapter);
				}

			}
		});
		BtnReaderResultBack.setOnClickListener(new View.OnClickListener()
		{
			public void onClick(View v)
			{
				// TODO 自动生成的方法存根
				readerResultCon.setVisibility(View.GONE);
			}
		});
		BtnCloseDetail.setOnClickListener(new View.OnClickListener()
		{
			public void onClick(View v)
			{
				// TODO 自动生成的方法存根
				detail_con.setVisibility(View.GONE);
			}
		});
		// listView.setOnItemClickListener(new OnItemClickListener(){
		// public void onItemClick(AdapterView<?> arg0, View arg1, int arg2,
		// long arg3) {
		// // 取得ViewHolder对象，这样就省去了通过层层的findViewById去实例化我们需要的cb实例的步骤
		// ViewHolder holder = (ViewHolder) arg1.getTag();
		// // 改变CheckBox的状态
		// holder.cb.toggle();
		// // 将CheckBox的选中状况记录下来
		// // 调整选定条目
		// if (holder.cb.isChecked() == true) {
		// Log.e("arg2", String.valueOf(arg2));
		// Log.e("arg3", String.valueOf(arg3));
		// TransferPlanTagsAdapter.getIsSelected().put(arg2,
		// holder.cb.isChecked());
		// } else {
		//
		// TransferPlanTagsAdapter.getIsSelected().remove(arg2);
		// }
		// Log.e("选中长度",String.valueOf(getSelectedTaskIdList()));
		// }
		// });

		BtnSearchPosi.setOnClickListener(new View.OnClickListener()
		{
			public void onClick(View v)
			{
				// TODO 自动生成的方法存根

				if (BtnSearchPosi.getText().toString().equals("扫描新货架位"))
				{
					if (BtnRead.getText().equals("扫描实物"))
					{
						try
						{
							reader.startRead();
						} catch (Exception e)
						{
							e.printStackTrace();
							return;
						}
						isSearchGoods = false;
						BtnSearchPosi.setText("停止");
						// scan.startScan();
						handler.postDelayed(runable, 500);
						/******************* 自动提示提示相关 *****************/
						confirmInputPosi_mother.requestFocus();
						// EtInputPosi.setText("");
						// BtnConfirmSetPosi.setBackgroundResource(R.drawable.btn_back_yellow_normal);
						// BtnSearchPosi.setBackgroundResource(R.drawable.btn_style_one_normal);
					} else
					{
						Toast.makeText(getApplicationContext(), "请先停止扫描押品",
								Toast.LENGTH_LONG).show();
					}

				} else if (BtnSearchPosi.getText().toString().equals("停止"))
				{
					isSearchGoods = true;
					reader.stopRead();
					// scan.stopScan();
					handler.removeCallbacks(runable);
					BtnSearchPosi.setText("扫描新货架位");
					// BtnSubmit.setBackgroundResource(R.drawable.btn_style_one_normal);
					// BtnSearchPosi.setBackgroundResource(R.drawable.btn_back_yellow_normal);
					// BtnRead.setBackgroundResource(R.drawable.btn_style_one_normal);
				}
				inShPosScanState = !inShPosScanState;
			}
		});

		BtnSubmit.setOnClickListener(new View.OnClickListener()
		{
			public void onClick(View v)
			{
				// TODO 自动生成的方法存根
				// 组装XML
				// 启动网络线程传输
				// 在此打开网络线程,将数据传输给服务器
				if (BtnRead.getText().toString().equals("停止")
						|| BtnSearchPosi.toString().equals("停止"))
				{
					Toast.makeText(getApplicationContext(), "请停止扫描", Toast.LENGTH_LONG)
							.show();
					return;
				} else
				{
					ConfirmDialog();
					// load animation
					
					/********************************** 自动提示相关 *********************************/
					// resetButtonColor();
					// chooseResultButtonColorMethod();
					// try {
					// confirmDataCon.removeAllViews();
					// ArrayList<String> transferId_list = new
					// ArrayList<String>();
					// transferId_list = getTransferPlanSelectedTaskIdList();
					// for(int i=0;i<transferId_list.size();i++){
					// String transferId = transferId_list.get(i);
					// dbfactory.updatePartTransferTagList(transferId,oldPosi);
					// position_list.clear();//清空位置列表
					// position_list = getPositionListByTransfersID(transferId);
					// Log.e("GET:TransfersID", transferId);//打印位置列表
					// Log.e("GET:position_list",
					// String.valueOf(position_list));//打印位置列表
					// String aTaskTagsCnt =
					// dbfactory.getATaskTagsCnt(transferId);
					// String aTaskName = dbfactory.getATaskName(transferId);
					// //getATaskUploadBeanList(transferId);
					// newConfirmToUpload(getATaskUploadBeanList(transferId),aTaskName,String.valueOf(aTaskTagsCnt),isHandlerAll(transferId));
					// }
					// } catch (Exception e) {
					// // TODO 自动生成的 catch 块
					// e.printStackTrace();
					// }

				}
			}
		});
		confirm_ok.setOnClickListener(new View.OnClickListener()
		{
			public void onClick(View v)
			{
				// TODO 自动生成的方法存根
				isUpload = true;
				// if (confirmDialog.getVisibility() == View.VISIBLE)
				// {
				// confirmDialog.setVisibility(View.GONE);
				// }
				loadingData();
				String up_xml = "NULL";
				ArrayList<String> transferId_list = new ArrayList<String>();
				// transferId_list = getTransferIdList();
				transferId_list = getTransferPlanSelectedTaskIdList();
				finishTaskList.clear();
				for (int i = 0; i < transferId_list.size(); i++)
				{
					String transferId = transferId_list.get(i);
					String transfersname = dbfactory.getATaskName(transferId);
					// 全部完成的任务才能获取相关数据组装成xml并提交
					if (isHandlerAll(transferId))
					{
						if (!isSubmit(transferId))
						{
							try
							{
								up_xml = create_UpLoad_xml(
										getATaskUploadBeanList(transferId),
										transferId);
								Tools.writeLog(getApplicationContext(),
										"【调拨任务完成上传】" + up_xml + "\n\n");
								uploadTransferResult(up_xml);// 启动线程上传数据
								finishTaskList.add(transferId);
								Toast.makeText(getApplicationContext(),
										"正在提交【任务" + transfersname + "】", Toast.LENGTH_LONG)
										.show();
							} catch (Exception e)
							{
								// TODO 自动生成的 catch 块
								e.printStackTrace();
							}
							Log.e("div",
									"******************************************************************************");
							Log.e("上传的XML_转移", up_xml);// 打印上传的XML格式数据
						} else
						{
							Toast.makeText(getApplicationContext(),
									"任务【" + transfersname + "】已完成，本次不提交", Toast.LENGTH_LONG)
									.show();
							stopAnimateLoadingData();// 停止动画
						}
					} else
					{
						Toast.makeText(getApplicationContext(),
								"任务【" + transfersname + "】没有全部完成，未被提交", Toast.LENGTH_LONG)
								.show();
						stopAnimateLoadingData();// 停止动画
					}
				}
			}
		});
		confirm_cancle.setOnClickListener(new View.OnClickListener()
		{
			public void onClick(View v)
			{
				// TODO 自动生成的方法存根
				isUpload = false;
				// if (confirmDialog.getVisibility() == View.VISIBLE)
				// {
				// confirmDialog.setVisibility(View.GONE);
				// }
			}
		});

		// 使用长按取代短按
		listView.setOnItemClickListener(new OnItemClickListener()
		{
			public void onItemClick(AdapterView<?> arg0, View arg1, int arg2,
					long arg3)
			{
				// TODO 自动生成的方法存根
				loadingData();
				TransferTaskBean transferBean = (TransferTaskBean) listView
						.getItemAtPosition(arg2);
				click_tag_id = transferBean.getTag_id();
				click_tag_posi = transferBean.getPosi_now();
				GetDetailInfo getDetail = new GetDetailInfo(
						TransferActivity.this, handler, click_tag_id, LoginRes
								.getIp());
				getDetail.getDetailInfo();
				// 获取自定义布局文件
				LayoutInflater inflater = getLayoutInflater();
				myview = inflater
						.inflate(R.layout.view_infodetail_layout, null);
			}
		});

		taskListView.setOnItemClickListener(new OnItemClickListener()
		{
			public void onItemClick(AdapterView<?> arg0, View arg1, int arg2,
					long arg3)
			{
				loadingData();
				// 清空一些全局map对象，这些对象保存了一些状态
				// emptyMySet();
				// 取得ViewHolder对象，这样就省去了通过层层的findViewById去实例化我们需要的cb实例的步骤
				ViewHolder holder = (ViewHolder) arg1.getTag();
				// 改变CheckBox的状态
				holder.cb.toggle();
				// 将CheckBox的选中状况记录下来
				// 调整选定条目
				if (holder.cb.isChecked() == true)
				{
					emptyMySet();
					TransferPlanSelectAdapter.getIsSelected().clear();
					TransferPlanSelectAdapter.getIsSelected().put(arg2,
							holder.cb.isChecked());
					for (int i = 0; i < transferTaskPlan_list.size(); i++)
					{
						TransferPlanTaskBean pov = transferTaskPlan_list.get(i);
						pov.setMycheck(false);
					}
					Log.e("arg2", String.valueOf(arg2));
					TransferPlanTaskBean selectItem = transferTaskPlan_list
							.get(arg2);
					selectItem.setMycheck(true);

					Log.e("planid", selectItem.getTask_id());
					Log.e("plan_check", String.valueOf(selectItem.isMycheck()));
					// ArrayList<String> planid_lsit = getSelectedTaskIdList();
					// Log.e("选中计划长度", String.valueOf(planid_lsit.size()));
					// Log.e("选中的任务ID", planid_lsit.get(0));
				} else
				{
					TransferPlanSelectAdapter.getIsSelected().remove(arg2);
					TransferPlanTaskBean selectItem = transferTaskPlan_list
							.get(arg2);
					selectItem.setMycheck(false);
				}

				dataChanged();
				conditionSelectLoadData();
			}

		});

		BtnSwitchPlan.setOnClickListener(new View.OnClickListener()
		{
			public void onClick(View arg0)
			{
				// TODO Auto-generated method stub
				if (stopReadingFlag())
				{
					if (tags_con.getVisibility() == View.VISIBLE)
					{
						tags_con.setVisibility(View.GONE);
						plan_con.setVisibility(View.VISIBLE);
					}
					BtnSwitchPlan.setClickable(false);
					BtnSwitchTags.setClickable(true);
					BtnSwitchPlan
							.setBackgroundResource(R.drawable.bg_list_item_press);
					BtnSwitchTags
							.setBackgroundResource(R.drawable.bg_list_item);

					hideButton();
				} else
				{
					Toast.makeText(getApplicationContext(), "请停止扫描", Toast.LENGTH_LONG)
							.show();
				}
			}
		});
		BtnSwitchTags.setOnClickListener(new View.OnClickListener()
		{
			public void onClick(View arg0)
			{
				// TODO Auto-generated method stub
				if (plan_con.getVisibility() == View.VISIBLE)
				{
					plan_con.setVisibility(View.GONE);
					tags_con.setVisibility(View.VISIBLE);
				}
				BtnSwitchPlan.setClickable(true);
				BtnSwitchTags.setClickable(false);
				BtnSwitchTags
						.setBackgroundResource(R.drawable.bg_list_item_press);
				BtnSwitchPlan.setBackgroundResource(R.drawable.bg_list_item);
				showButton();
			}
		});

		BtnConfirmSetPosi.setOnClickListener(new View.OnClickListener()
		{
			public void onClick(View arg0)
			{
				// TODO Auto-generated method stub
				if (stopReadingFlag())
				{
					position_id = EtInputPosi.getText().toString();
					if (position_id.equals(""))
					{
						ErrorWindow("货架位不能为空!");
					} else if (position_id.length() != 6)
					{
						ErrorWindow("货架位长度不正确!");
					} else
					{
						/**********************************************************/
						confirmInputPosi_mother.requestFocus();
						// EtInputPosi.setText("");
						// BtnConfirmSetPosi.setBackgroundResource(R.drawable.btn_back_yellow_normal);
						// BtnSubmit.setBackgroundResource(R.drawable.btn_style_one_normal);
						// BtnSearchPosi.setBackgroundResource(R.drawable.btn_back_yellow_normal);
						// BtnRead.setBackgroundResource(R.drawable.btn_style_one_normal);
						/**********************************************************/
						// searchPosiToChangeNewPosition(position_id);
						handler.sendEmptyMessage(SCANPOSITION);
					}
				} else
				{
					Toast.makeText(getApplicationContext(), "请停止扫描", Toast.LENGTH_LONG)
							.show();
				}
			}
		});

		EtInputPosi.setOnFocusChangeListener(new View.OnFocusChangeListener()
		{

			public void onFocusChange(View arg0, boolean arg1)
			{
				// TODO Auto-generated method stub
				if (arg1)
				{
					// BtnConfirmSetPosi.setBackgroundResource(R.drawable.btn_style_one_normal);
					// BtnSearchPosi.setBackgroundResource(R.drawable.btn_back_yellow_normal);
				} else
				{

				}
			}
		});

	};

	@Override
	protected void onActivityResult(int requestCode, int resultCode, Intent data)
	{
		// TODO Auto-generated method stub
		super.onActivityResult(requestCode, resultCode, data);
		if (data == null || "".equals(data))
		{
			return;
		} else
		{
			Toast.makeText(this, data.getStringExtra("issuccess"), Toast.LENGTH_LONG).show();// 得到返回结果
			Toast.makeText(this, data.getStringExtra("position"), Toast.LENGTH_LONG).show();// 得到返回结果
		}

	}

	public void requestTransferPlan(String req_xml)
	{
		RequestThreads reqTransferplanThread = new RequestThreads("inXml",
				req_xml, "http://com/znwg/server/mobile/MobileService/",
				"transfersTaskDownLoad", LoginRes.getIp(), handler, 0x111);
		reqTransferplanThread.start();
	}

	public void uploadTransferResult(String result_xml)
	{
		RequestThreads uploadresultThread = new RequestThreads("inXml",
				result_xml, "http://com/znwg/server/mobile/MobileService/",
				"positionConfirm", LoginRes.getIp(), handler, 0x112);
		uploadresultThread.start();
	}

	/************************************************************************************
	 * \ 初始化数据 在初始化view后初始化数据 \
	 ************************************************************************************/
	public void initData()
	{
		loadingData();
		createDB();
		handlerCompareTag();
		chooseResultButtonColorMethod();
		try
		{
			TransferParser parser = new TransferParser(TransferActivity.this);
			String req_xml = parser.req_transfer_plan_xml();
			Tools.writeLog(getApplicationContext(), "【调拨任务请求xml】" + req_xml
					+ "\n\n");
			Log.e("req_xml", req_xml);
			// 请求调拨任务,0x111
			requestTransferPlan(req_xml);
		} catch (Exception e)
		{
			e.printStackTrace();
			stopAnimateLoadingData();
			ErrorWindow("盘点请求xml构造发生异常，详细请查看日志");
			Tools.writeLog(getApplicationContext(),
					"【异常-盘点请求xml构造异常】" + e.toString() + "\n\n");
		}

		transferTagApdater = new TransferPlanTagsAdapter(getApplication(),
				matchSelectedTaskIdTagsList);
		if (TYPE.equals("0"))
		{
			TransferPlanTagsAdapter.setAllTransfer(true);
			transfer_title.setText("全部调拨");
			BtnRead.setVisibility(View.GONE);
		} else
		{
			TransferPlanTagsAdapter.setAllTransfer(false);
			transfer_title.setText("部分调拨");
		}
		listView.setAdapter(transferTagApdater);
		// transferTagApdater = new
		// TransferPlanTagsAdapter(getApplication(),matchSelectedTaskIdTagsList);
		// listView.setAdapter(transferTagApdater);
		// handlerSetPosi();
		// loadingData();
	}

	/************************************************************************************
	 * \ 动画加载方法
	 * 
	 * \
	 ************************************************************************************/
	public void loadingData()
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

	/************************************************************************************
	 * \ 计划选择列表 刷新
	 * 
	 * \
	 ************************************************************************************/
	private void dataChanged()
	{
		// 通知listView刷新
		transferSelectAdapter.notifyDataSetChanged();
	}

	public void conditionSelectLoadData()
	{
		// 获取选择的任务ID列表
		ArrayList<String> taskID_list = getTransferPlanSelectedTaskIdList();
		if (taskID_list.size() > 0)
		{
			Log.e("选择的任务号", taskID_list.get(0));
			// Toast.makeText(getApplicationContext(), taskID_list.get(0),
			// 1000).show();
			handlerSelectTask(taskID_list);
		} else
		{
			Toast.makeText(getApplicationContext(), "请选择一个任务", Toast.LENGTH_LONG).show();
		}
		stopAnimateLoadingData();
	}

	/************************************************************************************
	 * \ 获取选中任务的ID 返回：任务ID列表ArrayList<String> \
	 ************************************************************************************/
	public ArrayList<String> getSelectedTaskIdList()
	{
		// 获取选中状态表
		HashMap<Integer, Boolean> selectMap = TransferPlanTagsAdapter
				.getIsSelected();
		// listView item的index集合
		ArrayList<String> selectedIndexSet = new ArrayList<String>();
		// 选中任务ID的集合
		ArrayList<String> selectedTaskSet = new ArrayList<String>();
		// ////////////////////////////////////////
		// 迭代获取item的index
		// ////////////////////////////////////////
		Iterator it = selectMap.entrySet().iterator();
		while (it.hasNext())
		{
			// Object o = it.next();
			// String key = o.toString();
			// selectedIndexSet.add(key);//获取的是键值对
			Entry<String, Object> entry = (Entry) it.next();
			Object oj = entry.getKey();
			selectedIndexSet.add(oj.toString());// 获取的是键，键是item的index
		}
		// /////////////////////////////////////////
		// 获取任务ID集合,根据任务ID集合检索数据库
		// /////////////////////////////////////////
		for (int i = 0; i < selectedIndexSet.size(); i++)
		{
			String index = selectedIndexSet.get(i);
			int position = Integer.parseInt(index);
			TransferTaskBean task = (TransferTaskBean) transferTagApdater
					.getItem(position);
			// Toast.makeText(getApplicationContext(),
			// "选中任务ID："+task.getPlan_id(), 1000).show();
			selectedTaskSet.add(task.getTag_id());
		}
		return selectedTaskSet;
	}

	/*****
	 * 本方法获取的是任务列表被选中的任务ID,与上面方法是有区别的
	 * 
	 * @return
	 */
	public ArrayList<String> getTransferPlanSelectedTaskIdList()
	{
		// 获取选中状态表
		HashMap<Integer, Boolean> selectMap = TransferPlanSelectAdapter
				.getIsSelected();
		// listView item的index集合
		ArrayList<String> selectedIndexSet = new ArrayList<String>();
		// 选中任务ID的集合
		ArrayList<String> selectedTaskSet = new ArrayList<String>();
		// ////////////////////////////////////////
		// 迭代获取item的index
		// ////////////////////////////////////////
		Iterator it = selectMap.entrySet().iterator();
		while (it.hasNext())
		{
			// Object o = it.next();
			// String key = o.toString();
			// selectedIndexSet.add(key);//获取的是键值对
			Entry<String, Object> entry = (Entry) it.next();
			Object oj = entry.getKey();
			selectedIndexSet.add(oj.toString());// 获取的是键，键是item的index
		}
		// /////////////////////////////////////////
		// 获取任务ID集合,根据任务ID集合检索数据库
		// /////////////////////////////////////////
		for (int i = 0; i < selectedIndexSet.size(); i++)
		{
			String index = selectedIndexSet.get(i);
			int position = Integer.parseInt(index);
			TransferPlanTaskBean task = (TransferPlanTaskBean) transferSelectAdapter
					.getItem(position);
			// Toast.makeText(getApplicationContext(),
			// "选中任务ID："+task.getPlan_id(), 1000).show();
			selectedTaskSet.add(task.getTask_id());
		}
		return selectedTaskSet;
	}

	/************************************************************************************
	 * \ 根据选择的任务更新数据显示区域的数据 返回：任务ID列表ArrayList<String> \
	 ************************************************************************************/

	/*
	 * public void searchPosiToChangeNewPosition(String posi){ ArrayList<String>
	 * tagid_list = new ArrayList<String>(); tagid_list =
	 * getSelectedTaskIdList(); Log.e("已选中标签长度",
	 * String.valueOf(tagid_list.size())); // for(int
	 * i=0;i<tagid_list.size();i++){ // String sql =
	 * "update transfer set posi_new='"
	 * +posi+"',state ='"+1+"' where tag_id='"+tagid_list
	 * .get(i)+"' and state<>'2' "; // dbfactory.update(sql); // } long
	 * startTime=System.currentTimeMillis(); //获取开始时间
	 * dbfactory.boundPosi(tagid_list,posi); long
	 * endTime=System.currentTimeMillis(); //获取开始时间 Log.e("绑定插入数据库耗时:",
	 * String.valueOf(endTime-startTime)); //
	 * changeListItemDataWhenUpdate();//更新数据列表 // updateTaskList();//更新任务列表
	 * Message setPosiMsg = new Message(); setPosiMsg.what=0x119;
	 * setPosiMsg.obj=tag_in_plan;
	 * transferSetPosiThread.mHandler.sendMessage(setPosiMsg); }
	 */

	/************************************************************************************
	 * \ 根据选择的任务更新数据显示区域的数据 返回：任务ID列表ArrayList<String> \
	 ************************************************************************************/
	public void searchPosiToChangeNewPosition(String posi)
	{
		// loadingData();
		ArrayList<String> tagid_list = new ArrayList<String>();
		tagid_list = getSelectedTaskIdList();
		if (tagid_list.size() > 0)
		{
			handlerSetPosi(tagid_list, posi,
					getTransferPlanSelectedTaskIdList().get(0));
		} else
		{
			stopAnimateLoadingData();
			// Toast.makeText(getApplicationContext(), "请选择需要调拨的押品",
			// 1000).show();
		}
	}

	/****
	 * 更新任务列表
	 */
	public void updateTaskList()
	{
		transferTaskPlan_list.clear();
		Log.e("sql_condition", sql_condition);
		transferSelectAdapter.notifyDataSetChanged();
		TvShowSelectCnt.setText("调拨任务列表，共有"
				+ String.valueOf(transferTaskPlan_list.size()) + "条");
	}

	/**
	 * 更新扫描到的数据列表
	 */
	// public void changeListItemDataWhenUpdate(){
	// //获取选择的任务ID列表
	// //ArrayList<String> taskID_list = getSelectedTaskIdList();
	// //更新标签细节ListView的数据
	// matchSelectedTaskIdTagsList.clear();
	// matchSelectedTaskIdTagsList.addAll(getTagBeanListThatRFIDget());
	// for(int i=0;i<matchSelectedTaskIdTagsList.size();i++){
	// String tag_id = matchSelectedTaskIdTagsList.get(i).getTag_id();
	// for(int j=0;j<getSelectedTaskIdList().size();j++){
	// String select_tag_id = getSelectedTaskIdList().get(j);
	// if(tag_id.equals(select_tag_id)){
	// TransferTaskBean ttb = matchSelectedTaskIdTagsList.get(i);
	// ttb.setMycheck(true);
	// }
	// }
	// }
	// transferTagApdater.notifyDataSetChanged();
	// }
	/**
	 * 更新扫描到的数据列表
	 */
	public void changeListItemDataWhenUpdate()
	{
		// 获取选择的任务ID列表
		// ArrayList<String> taskID_list = getSelectedTaskIdList();
		// 更新标签细节ListView的数据
		// 获取选择的任务ID列表
		matchSelectedTaskIdTagsList.clear();
		matchSelectedTaskIdTagsList.addAll(getTagBeanListThatRFIDget());
		for (int i = 0; i < matchSelectedTaskIdTagsList.size(); i++)
		{
			String tag_id = matchSelectedTaskIdTagsList.get(i).getTag_id();
			for (int j = 0; j < getSelectedTaskIdList().size(); j++)
			{
				String select_tag_id = getSelectedTaskIdList().get(j);
				if (tag_id.equals(select_tag_id))
				{
					TransferTaskBean ttb = matchSelectedTaskIdTagsList.get(i);
					ttb.setMycheck(true);
				}
			}
		}
		transferTagApdater.notifyDataSetChanged();
	}

	/***
	 * 获取RFID识别的标签实体列表
	 * 
	 * @return
	 */
	// public ArrayList<TransferTaskBean> getTagBeanListThatRFIDget(){
	// ArrayList<TransferTaskBean> searchGetTagsList = new
	// ArrayList<TransferTaskBean>();
	// for(int i=0;i<tag_in_plan.size();i++){
	// String sql =
	// "select transfersid,planname,outuser,tag_id,posi_now,posi_new,state,date_finish from transfer where tag_id='"+tag_in_plan.get(i)+"';";
	// TransferTaskBean tagBean = dbfactory.getMatckTagsBean(sql);
	// searchGetTagsList.add(tagBean);
	// }
	// return searchGetTagsList;
	// }
	public ArrayList<TransferTaskBean> getTagBeanListThatRFIDget()
	{
		return dbfactory.getScanTagObjectList(tag_in_plan);
	}

	/*
	 * !现在被弃用 获取位置列表!现在被弃用
	 */
	public ArrayList<String> getPositionListInSearchResult()
	{
		ArrayList<String> positionList = new ArrayList<String>();
		for (int i = 0; i < tag_in_plan.size(); i++)
		{
			String sql = "select posi_new from transfer where tag_id='"
					+ tag_in_plan.get(i) + "';";
			String position_new = dbfactory.getPositionNewByTagID(sql);
			if (!(position_new.equals("0"))
					&& !(positionList.contains(position_new)))
			{
				positionList.add(position_new);
			}
		}
		return positionList;
	}

	/***
	 * !现在被弃用 确认上传，现在被弃用 !现在被弃用
	 * 
	 * @param uploadDataList
	 */
	public void confirmToUpload(ArrayList<TransferUploadBean> uploadDataList)
	{
		// if (confirmDialog.getVisibility() == View.GONE)
		// {
		// confirmDialog.setVisibility(View.VISIBLE);
		// confirmDataCon.removeAllViews();
		// }
		Log.e("hello", "hi");

		for (int i = 0; i < uploadDataList.size(); i++)
		{
			String posi = uploadDataList.get(i).getPosition_id();
			String tags = uploadDataList.get(i).getTagsStr();

			TextView Tvposi = new TextView(this);
			LinearLayout.LayoutParams p = new LinearLayout.LayoutParams(
					LinearLayout.LayoutParams.MATCH_PARENT,
					LinearLayout.LayoutParams.WRAP_CONTENT);
			p.setMargins(0, 5, 0, 0);
			Tvposi.setText(posi);
			Tvposi.setTextColor(Color.BLACK);
			Tvposi.setTextSize(20);
			// confirmDataCon.addView(Tvposi, p);

			TextView Tvtag = new TextView(this);
			LinearLayout.LayoutParams ptag = new LinearLayout.LayoutParams(
					LinearLayout.LayoutParams.MATCH_PARENT,
					LinearLayout.LayoutParams.WRAP_CONTENT);
			ptag.setMargins(10, 0, 0, 5);
			Tvtag.setText(tags);
			Tvtag.setTextColor(Color.GRAY);
			Tvtag.setTextSize(14);
			// confirmDataCon.addView(Tvtag, ptag);
		}

	}

	/**
	 * 上传后更新被提交任务的状态，设置完成时间
	 * 
	 * @param finishTaskList
	 */
	// public void updateFinishTaskState(ArrayList<String> finishTaskList){
	// int length = finishTaskList.size();
	// SimpleDateFormat formatter =new SimpleDateFormat("yyyy-MM-dd HH:mm");
	// Date curDate= new Date(System.currentTimeMillis());//获取当前时间
	// String finish_time=formatter.format(curDate);
	// for(int i=0;i<length;i++){
	// String transfersid = finishTaskList.get(i);
	// String sql =
	// "update transfer set state='2' ,date_finish='"+finish_time+"',posi_now='' where transfersid='"+transfersid+"' and posi_new<>'0'";
	// dbfactory.update(sql);
	// }
	// updateTaskList();//更新任务列表
	// changeListItemDataWhenUpdate();//更新数据列表
	// }
	public void updateFinishTaskState(ArrayList<String> finishTaskList)
	{
		int length = finishTaskList.size();
		SimpleDateFormat formatter = new SimpleDateFormat("yyyy-MM-dd HH:mm");
		Date curDate = new Date(System.currentTimeMillis());// 获取当前时间
		String finish_time = formatter.format(curDate);
		for (int i = 0; i < length; i++)
		{
			String transfersid = finishTaskList.get(i);
			String sql = "update transfer set state='2' ,date_finish='"
					+ finish_time + "' where transfersid='" + transfersid
					+ "' and posi_new<>'0'";
			dbfactory.update(sql);
			String sql2 = "update transfer_plan_info set plan_state='2' where planid='"
					+ transfersid + "' and plan_state='0'";
			dbfactory.update(sql2);
		}
		updateTaskList();// 更新任务列表
		changeListItemDataWhenUpdate();// 更新数据列表
	}

	/***
	 * !现在被弃用 提交后更改标签状态，现在被弃用 !现在被弃用
	 */
	public void updateTagStateAfterSubmit()
	{
		int length = matchSelectedTaskIdTagsList.size();
		SimpleDateFormat formatter = new SimpleDateFormat("yyyy-MM-dd HH:mm");
		Date curDate = new Date(System.currentTimeMillis());// 获取当前时间
		String finish_time = formatter.format(curDate);
		for (int i = 0; i < length; i++)
		{
			String tag_id = matchSelectedTaskIdTagsList.get(i).getTag_id();
			String transfersid = matchSelectedTaskIdTagsList.get(i)
					.getTransferid();
			String sql = "update transfer set state='2',date_finish='"
					+ finish_time + "' where tag_id='" + tag_id
					+ "' and transfersid='" + transfersid
					+ "' and posi_new<>'0'";
			dbfactory.update(sql);
		}
		changeListItemDataWhenUpdate();
	}

	/************************************************************************************
	 * \ 读写器初始化方法 \
	 ************************************************************************************/
	// public void initReader(){
	// //初始化读写器，参数1：IP地址或者端口号[Linux/Android下是串口文件及其完整路径，例如：/dev/ttySAC0]；参数2：读写器拥有的天线数量
	// READER_ERR er=Jreader.InitReader_Notype("/dev/ttySAC0", 4);//对应扬天平板
	// //READER_ERR er=Jreader.InitReader_Notype("/dev/ttyS0", 4);//
	// readerState.setText(er.toString());//----------------
	// Log.d("debug init:",er.toString());
	// Inv_Potls_ST ipst=Jreader.new Inv_Potls_ST();
	// ipst.potlcnt=1;
	// ipst.potls=new Inv_Potl[1];
	// for(int i=0;i<ipst.potlcnt;i++)
	// {
	// Inv_Potl ipl=Jreader.new Inv_Potl();
	// ipl.weight=30;
	// ipl.potl=SL_TagProtocol.SL_TAG_PROTOCOL_GEN2;
	// ipst.potls[0]=ipl;
	// }
	//
	// er=Jreader.ParamSet(Mtr_Param.MTR_PARAM_TAG_INVPOTL, ipst);
	// readerState.setText(er.toString());//----------------
	// Log.d("debug setpotl:",er.toString());
	//
	// ///*
	// AntPowerConf apcf=Jreader.new AntPowerConf();
	// apcf.antcnt=4;
	// for(int i=0;i<apcf.antcnt;i++)
	// {
	// AntPower jaap=Jreader.new AntPower();
	// jaap.antid=i+1;
	// jaap.readPower=2800;
	// jaap.writePower=2750;
	// apcf.Powers[i]=jaap;
	// }
	// AntPowerConf apcf2=Jreader.new AntPowerConf();
	// er=Jreader.ParamSet( Mtr_Param.MTR_PARAM_RF_ANTPOWER, apcf);
	// //readerState.setText(er.toString());//----------------
	// er=Jreader.ParamGet( Mtr_Param.MTR_PARAM_RF_ANTPOWER, apcf2);
	// //readerState.setText(er.toString());//----------------
	// for(int i=0;i<apcf2.antcnt;i++)
	// {
	// System.out.print("antid:"+apcf2.Powers[i].antid);
	// System.out.print(" rp:"+apcf2.Powers[i].readPower);
	// System.out.print(" wp:"+apcf2.Powers[i].writePower);
	// System.out.println();
	// }
	// int[] val=new int[]{0};
	// er=Jreader.ParamSet(Mtr_Param.MTR_PARAM_READER_IS_CHK_ANT, val);
	// //readerState.setText(er.toString());//----------------
	// //*/
	// }
	/***********************************************************************
	 * \ 停止读写器的方法 \
	 ***********************************************************************/
	public void ErrorWindow(String info)
	{
		Intent in = new Intent(TransferActivity.this, Alert.class);
		in.putExtra("info", info);
		startActivity(in);
	}

	/*********************************************************************
	 * \ 加载数据库操作
	 * 
	 * \
	 *********************************************************************/
	public void createDB()
	{
		dbfactory = new DBFactory(getApplicationContext());
	}

	/*********************************************************************
	 * \ 指定任务ID被选中后获取所有该任务的标签列表 \
	 *********************************************************************/
	public ArrayList<CheckPlanBean> getSelectedTaskTags(
			ArrayList<String> taskId_list)
	{
		String sqlConditon = "";
		Log.e("taskId", String.valueOf(taskId_list.size()));
		ArrayList<CheckPlanBean> tags_list = new ArrayList<CheckPlanBean>();
		if (taskId_list.size() == 1)
		{
			Log.e("hello", "hello");
			sqlConditon = "planid = '" + taskId_list.get(0) + "'";
		} else if (taskId_list.size() > 1)
		{
			for (int i = 0; i < taskId_list.size(); i++)
			{
				if (i < (taskId_list.size() - 1))
				{
					sqlConditon = sqlConditon + "planid='" + taskId_list.get(i)
							+ "' or ";
				}
				if (i == (taskId_list.size() - 1))
				{
					sqlConditon = sqlConditon + "planid='" + taskId_list.get(i)
							+ "'";
				}

			}

		}
		Log.e("sqlCondition", sqlConditon);
		if (taskId_list.size() > 0)
		{
			tags_list = dbfactory.getMatchTaskNoTagsForCheckPlan(sqlConditon);
		} else
		{
			return tags_list;
		}
		// for(int i=0;i<tags_list.size();i++){
		// Log.e("tags:", tags_list.get(i).getTab_no()+"#"+
		// tags_list.get(i).getTask_no()+"#"+ tags_list.get(i).getTab_state());
		// }
		return tags_list;
	}

	/*********************************************************************
	 * \ 解析XML \
	 *********************************************************************/
	private void parseXMLdb(String check_xml)
	{
		Log.e("转换为流之前XML", check_xml);
		TransferParser parser = new TransferParser(getApplicationContext());
		// 这个请求暂时没有用 xml_request
		try
		{
			InputStream is = new ByteArrayInputStream(check_xml.getBytes());// 记得改回root_xml
			parser.parse(is);
		} catch (Exception e)
		{
			e.printStackTrace();
		}
	}

	/**
	 * 创建上传的xml
	 * 
	 * @param upload_list
	 * @param taskid
	 * @return
	 * @throws Exception
	 */
	public String create_UpLoad_xml(ArrayList<TransferUploadBean> upload_list,
			String taskid) throws Exception
	{
		TransferParser parser = new TransferParser(getApplicationContext());
		return parser.serialize_up_transfer_plan(upload_list, taskid);
	}

	/**
	 * 显示详情对话框
	 * 
	 * @param myview
	 * @param infoBean
	 * @param tag_id
	 */
	public void showDetailDialog(View myview, InfoDetailBean infoBean,
			String tag_id)
	{
		InfoDetailBean infobean = infoBean;
		WindowManager manager = getWindowManager();
		Display display = manager.getDefaultDisplay();
		@SuppressWarnings("deprecation")
		int width = display.getWidth();
		@SuppressWarnings("deprecation")
		int height = display.getHeight();

		TextView tagid = (TextView) myview.findViewById(R.id.tag_id);
		TextView typeClasses3 = (TextView) myview
				.findViewById(R.id.typeClasses3);
		TextView position = (TextView) myview.findViewById(R.id.location);
		TextView create_date = (TextView) myview.findViewById(R.id.input_time);
		TextView touser = (TextView) myview.findViewById(R.id.touser);
		TextView czinfo = (TextView) myview.findViewById(R.id.czinfo);

		tagid.setText(tag_id);
		typeClasses3.setText(infobean.getLevel3type());
		Log.e("type", infobean.getLevel3type());

		if (infobean.getPosition().equals("null"))
		{
			position.setText("");
		} else
		{
			position.setText(infobean.getPosition());
		}

		// position.setText(infobean.getPosition());
		create_date.setText(infobean.getCredate());
		touser.setText(infobean.getTouser());
		czinfo.setText(infobean.getCzinfo());
		Log.e("czinfo", infobean.getCzinfo());
		// TextView text = (TextView)view.findViewById(R.id.text);
		// text.setText("自定义AlertDialog");

		alert = new AlertDialog.Builder(TransferActivity.this).create();
		alert.show();

		alert.getWindow().setLayout(9 * width / 10, 4 * height / 5);
		// alert.setTitle("测试");
		LinearLayout.LayoutParams p = new LinearLayout.LayoutParams(
				LinearLayout.LayoutParams.MATCH_PARENT,
				LinearLayout.LayoutParams.WRAP_CONTENT);

		alert.getWindow().addContentView(myview, p);
	}

	/*********************************************************************
	 * \ 开发测试使用，产生盘点XML数据 \
	 *********************************************************************/
	public String dev_debug_genCheckXml()
	{
		String xml = "<?xml version=\"1.0\" encoding=\"UTF-8\"?><root>"
				+ "<plan>"
				+ "<transfersid>111</transfersid>"
				+ "<scope>业务类型：个贷，押品分类：房产证、地产证，货架位：103，币种：全部</scope>"
				+ "<number>3</number>"
				+ "<username>老杜</username>"
				+ "<pawnids>100111032910011103290_207_谢晓飞#100111033010011103300_208_钟文峰#100111033310011103330_208_张家健</pawnids>"
				+ "<date>20141015</date>"
				+ "</plan>"
				+ "<plan>"
				+ "<transfersid>112</transfersid>"
				+ "<scope>业务类型：个贷，押品分类：房产证、地产证，货架位：103，币种：全部</scope>"
				+ "<number>6</number>"
				+ "<username>老杜</username>"
				+ "<pawnids>100111032410011103240_207_覃瑞敢#100111032510011103250_207_唐俊宁#100111032610011103260_207_韦荣海"
				+ "#100111032810011103280_207_杨杰#100111031510011103150_205_李晗#100111030910011103090_204_何海山</pawnids>"
				+ "<date>20141015</date>"
				+ "</plan>"
				+

				"<plan>"
				+ "<transfersid>113</transfersid>"
				+ "<scope>业务类型：个贷，押品分类：房产证、地产证，货架位：103，币种：全部</scope>"
				+ "<number>2</number>"
				+ "<username>老杜</username>"
				+ "<pawnids>100111031310011103130_205_黄光传#100111031010011103100_205_龚名开</pawnids>"
				+ "<date>20141016</date>" + "</plan>" + "</root>";
		return xml;
	}

	public String dev_infoDetail_response_xml()
	{
		String xml = "<?xml version=\"1.0\" encoding=\"UTF-8\"?><root>"
				+ "<level3type>结婚证</level3type>" + "<position>0103</position>"
				+ "<touser>黄大仙</touser>" + "<czinfo>权证信息</czinfo>"
				+ "<credate>20130909</credate>" + "</root>";
		return xml;
	}

	public void dev_init_select_list()
	{
		// 根据数据库分类查询显示全部任务极其明细
		// transferTaskPlan_list =
		// dbfactory.getTransferTaskClass(sql_condition);
		transferSelectAdapter = new TransferPlanSelectAdapter(getApplication(),
				transferTaskPlan_list);
		taskListView.setAdapter(transferSelectAdapter);
		TvShowSelectCnt.setText("调拨任务列表，共有"
				+ String.valueOf(transferTaskPlan_list.size()) + "条");
		// 选择全部任务
		// for(int i=0;i<checkPlanTask_list.size();i++){
		// CheckPlanSelectAdapter.getIsSelected().put(i,true);
		// }
		// 更新数据区域
		// conditionSelectLoadData();
		// 更新完全部数据才停止加载动画
		loadingAnimation.stop();// 数据返回就停止动画
		DirectInitLoading.setVisibility(View.GONE);// 数据返回停止动画后将动画容器隐藏
		loadingCon.setVisibility(View.GONE);// 隐藏动画容器
	}

	/********************
	 * 初始化任务列表
	 */
	public void initTaskList_taskMain()
	{
		transferSelectAdapter = new TransferPlanSelectAdapter(getApplication(),
				transferTaskPlan_list);
		taskListView.setAdapter(transferSelectAdapter);
		TvShowSelectCnt.setText("调拨任务列表，共有"
				+ String.valueOf(transferTaskPlan_list.size()) + "条");
	}

	// public void initTaskList(){
	// transferTaskPlan_list = dbfactory.getTransferTaskClass(sql_condition);
	// transferSelectAdapter = new
	// TransferPlanSelectAdapter(getApplication(),transferTaskPlan_list);
	// taskListView.setAdapter(transferSelectAdapter);
	// TvShowSelectCnt.setText("共:"+String.valueOf(transferTaskPlan_list.size())+"条");
	// if(transferTaskPlan_list.size()==0){
	// ErrorWindow("无数据加载...");
	// }
	// }
	@Override
	public boolean onKeyDown(int keyCode, KeyEvent event)
	{
		Log.e("键值", String.valueOf(keyCode));
		if (keyCode == KeyEvent.KEYCODE_BACK && event.getRepeatCount() == 0)
		{ // 获取
			// instance.finish();
			checkExit();
			sql_condition = "";
			// Toast.makeText(getApplicationContext(),
			// "transfer activity end!!!", 1000).show();
			return true;
		}
		return false;
	}

	public void hideSoftInput()
	{
		InputMethodManager im = (InputMethodManager) getSystemService(Context.INPUT_METHOD_SERVICE);
		im.hideSoftInputFromWindow(getCurrentFocus()
				.getApplicationWindowToken(),
				InputMethodManager.HIDE_NOT_ALWAYS);
	}

	public ArrayList<String> getTransferIdList()
	{
		return dbfactory.getTransferIdList();
	}

	/************************************
	 * 根据任务号，获取该任务下面所有新目标地址列表
	 * 
	 * @param transfersid
	 * @return
	 */
	public ArrayList<String> getPositionListByTransfersID(String transfersid)
	{
		ArrayList<String> positionList = new ArrayList<String>();
		String sql = "select posi_new from transfer where transfersid='"
				+ transfersid
				+ "' and posi_new<>'0' and state<>'0' group by posi_new;";
		Log.e("sql", sql);
		positionList = dbfactory.getPositionList(sql);
		return positionList;
	}

	/***
	 * 获取一个任务下所有标签数据
	 * 
	 * @param transfersid
	 * @return
	 */
	public ArrayList<TransferUploadBean> getATaskUploadBeanList(
			String transfersid)
	{
		String this_position;
		String sql = "";
		String pawnids = "";

		ArrayList<TransferUploadBean> transfer_upload_list = new ArrayList<TransferUploadBean>();
		ArrayList<String> tags_list = new ArrayList<String>();

		Log.e("position_list长度:", String.valueOf(position_list.size()));
		Log.e("matchSelectedT长度:", String.valueOf(matchSelectedTaskIdTagsList.size()));

		for (int i = 0; i < position_list.size(); i++)
		{
			this_position = position_list.get(i);
			pawnids = "";
			tags_list.clear();
			TransferUploadBean transfer_upload_bean = new TransferUploadBean();
			transfer_upload_bean.setPosition_id(this_position);

			sql = "select tag_id from transfer where posi_now<>'0' and posi_new ='"
					+ this_position
					+ "' and transfersid='"
					+ transfersid
					+ "' and state<>'2';";
			tags_list = dbfactory.getPositionTags(sql);// 赋值，需要清空

			for (int k = 0; k < tags_list.size(); k++)
			{
				pawnids += tags_list.get(k) + "_";
			}
			Log.e("pawnids-out:", pawnids);
			// 注意：这里设定已经提交的（完成的不能再重复提交）,这样，可能对应位置下没有标签，那么必须判断标签数据的长度，否则会抛出StringIndexOutOfBoundsException的错误
			if (pawnids.length() > 0)
			{
				pawnids = pawnids.substring(0, pawnids.length() - 1);
				Log.e("pawnids-out-cut:", pawnids);
				transfer_upload_bean.setTagsStr(pawnids);
				transfer_upload_list.add(transfer_upload_bean);
			}
		}
		Log.e("提交的长度", String.valueOf(transfer_upload_list.size()));
		return transfer_upload_list;
	}

	/*
	 * 调拨确认单 确认正确方可提交 需要修改可以返回
	 */
	// public void newConfirmToUpload(ArrayList<TransferUploadBean>
	// uploadDataList,String taskID,String taskLeng,boolean isHandlerAll){
	// if(confirmDialog.getVisibility()==View.GONE){
	// confirmDialog.setVisibility(View.VISIBLE);
	// confirmDataCon.removeAllViews();
	// }
	// Log.e("hello", "hi");
	//
	// LinearLayout aTaskCon = new LinearLayout(this);
	// LinearLayout.LayoutParams a_task_p = new LinearLayout.LayoutParams(
	// LinearLayout.LayoutParams.MATCH_PARENT,
	// LinearLayout.LayoutParams.WRAP_CONTENT
	// );
	// a_task_p.setMargins(10, 10, 10, 10);
	// aTaskCon.setOrientation(1);
	// aTaskCon.setBackgroundColor(Color.rgb(233,233,233));
	// aTaskCon.setBackgroundResource(R.drawable.shape_transfer_checkbox_panel);
	//
	// TextView taskposi = new TextView(this);
	// LinearLayout.LayoutParams task_p = new LinearLayout.LayoutParams(
	// LinearLayout.LayoutParams.MATCH_PARENT,
	// LinearLayout.LayoutParams.WRAP_CONTENT
	// );
	// task_p.setMargins(0, 5, 0, 0);
	// taskposi.setText("任务："+taskID+",共有"+taskLeng+"件押品");
	// taskposi.setTextColor(Color.WHITE);
	// taskposi.setTextSize(14);
	// taskposi.setPadding(5,5,5,5);
	// taskposi.setBackgroundColor(Color.rgb(234,85,5));
	// aTaskCon.addView(taskposi, task_p);
	//
	// if(!isHandlerAll){
	// TextView warn = new TextView(this);
	// LinearLayout.LayoutParams warn_p= new LinearLayout.LayoutParams(
	// LinearLayout.LayoutParams.MATCH_PARENT,
	// LinearLayout.LayoutParams.WRAP_CONTENT
	// );
	// warn_p.setMargins(0, 0, 0, 10);
	// warn.setText("【请注意，该任务下还有未处理的标签】");
	// warn.setTextColor(Color.RED);
	// warn.setTextSize(14);
	// aTaskCon.addView(warn, warn_p);
	// }
	//
	// else if(uploadDataList.size()==0){
	// TextView tvDone = new TextView(this);
	// LinearLayout.LayoutParams done_warn_p= new LinearLayout.LayoutParams(
	// LinearLayout.LayoutParams.MATCH_PARENT,
	// LinearLayout.LayoutParams.WRAP_CONTENT
	// );
	// done_warn_p.setMargins(0, 0, 0, 10);
	// tvDone.setText("【该任务已经完成】");
	// tvDone.setTextColor(Color.BLUE);
	// tvDone.setTextSize(14);
	// aTaskCon.addView(tvDone, done_warn_p);
	// }
	//
	// for(int i=0;i<uploadDataList.size();i++){
	// String posi = uploadDataList.get(i).getPosition_id();
	// String tags = uploadDataList.get(i).getTagsStr();
	//
	// TextView Tvposi = new TextView(this);
	// LinearLayout.LayoutParams p = new LinearLayout.LayoutParams(
	// LinearLayout.LayoutParams.MATCH_PARENT,
	// LinearLayout.LayoutParams.WRAP_CONTENT
	// );
	// p.setMargins(0, 5, 0, 0);
	// Tvposi.setText(posi);
	// Tvposi.setTextColor(Color.BLACK);
	// Tvposi.setTextSize(20);
	// aTaskCon.addView(Tvposi, p);
	//
	// TextView Tvtag = new TextView(this);
	// LinearLayout.LayoutParams ptag = new LinearLayout.LayoutParams(
	// LinearLayout.LayoutParams.MATCH_PARENT,
	// LinearLayout.LayoutParams.WRAP_CONTENT);
	// ptag.setMargins(10,0,0,5);
	// Tvtag.setText(tags);
	// Tvtag.setTextColor(Color.GRAY);
	// Tvtag.setTextSize(14);
	// aTaskCon.addView(Tvtag,ptag);
	// }
	// confirmDataCon.addView(aTaskCon, a_task_p);
	// }

	/*
	 * 调拨确认单 确认正确方可提交 需要修改可以返回
	 */
	/**
	 * public void newConfirmToUpload( ArrayList<TransferUploadBean>
	 * uploadDataList, String taskID, String taskLeng, boolean isHandlerAll) {
	 * if (confirmDialog.getVisibility() == View.GONE) {
	 * confirmDialog.setVisibility(View.VISIBLE);
	 * confirmDataCon.removeAllViews(); } Log.e("hello", "hi");
	 * 
	 * LinearLayout aTaskCon = new LinearLayout(this); LinearLayout.LayoutParams
	 * a_task_p = new LinearLayout.LayoutParams(
	 * LinearLayout.LayoutParams.MATCH_PARENT,
	 * LinearLayout.LayoutParams.WRAP_CONTENT); a_task_p.setMargins(10, 10, 10,
	 * 10); aTaskCon.setOrientation(1);
	 * aTaskCon.setBackgroundColor(Color.rgb(233, 233, 233));
	 * aTaskCon.setBackgroundResource(R.drawable.shape_transfer_checkbox_panel);
	 * 
	 * TextView taskposi = new TextView(this); LinearLayout.LayoutParams task_p
	 * = new LinearLayout.LayoutParams( LinearLayout.LayoutParams.MATCH_PARENT,
	 * LinearLayout.LayoutParams.WRAP_CONTENT); task_p.setMargins(0, 5, 0, 0);
	 * taskposi.setText("任务：" + taskID + ",共有" + taskLeng + "件押品");
	 * taskposi.setTextColor(Color.WHITE); taskposi.setTextSize(14);
	 * taskposi.setPadding(5, 5, 5, 5);
	 * taskposi.setBackgroundColor(Color.rgb(234, 85, 5));
	 * aTaskCon.addView(taskposi, task_p);
	 * 
	 * if (!isHandlerAll) { TextView warn = new TextView(this);
	 * LinearLayout.LayoutParams warn_p = new LinearLayout.LayoutParams(
	 * LinearLayout.LayoutParams.MATCH_PARENT,
	 * LinearLayout.LayoutParams.WRAP_CONTENT); warn_p.setMargins(0, 0, 0, 10);
	 * warn.setText("【请注意，该任务下还有未处理的标签】"); warn.setTextColor(Color.RED);
	 * warn.setTextSize(14); aTaskCon.addView(warn, warn_p); }
	 * 
	 * else if (uploadDataList.size() == 0) { TextView tvDone = new
	 * TextView(this); LinearLayout.LayoutParams done_warn_p = new
	 * LinearLayout.LayoutParams( LinearLayout.LayoutParams.MATCH_PARENT,
	 * LinearLayout.LayoutParams.WRAP_CONTENT); done_warn_p.setMargins(0, 0, 0,
	 * 10); tvDone.setText("【该任务已经完成】"); tvDone.setTextColor(Color.BLUE);
	 * tvDone.setTextSize(14); aTaskCon.addView(tvDone, done_warn_p); }
	 * 
	 * for (int i = 0; i < uploadDataList.size(); i++) { String posi =
	 * uploadDataList.get(i).getPosition_id(); String tags =
	 * uploadDataList.get(i).getTagsStr();
	 * 
	 * TextView Tvposi = new TextView(this); LinearLayout.LayoutParams p = new
	 * LinearLayout.LayoutParams( LinearLayout.LayoutParams.MATCH_PARENT,
	 * LinearLayout.LayoutParams.WRAP_CONTENT); p.setMargins(0, 5, 0, 0);
	 * Tvposi.setText(posi); Tvposi.setTextColor(Color.BLACK);
	 * Tvposi.setTextSize(20); aTaskCon.addView(Tvposi, p);
	 * 
	 * TextView Tvtag = new TextView(this); LinearLayout.LayoutParams ptag = new
	 * LinearLayout.LayoutParams( LinearLayout.LayoutParams.MATCH_PARENT,
	 * LinearLayout.LayoutParams.WRAP_CONTENT); ptag.setMargins(10, 0, 0, 5);
	 * Tvtag.setText(tags); Tvtag.setTextColor(Color.GRAY);
	 * Tvtag.setTextSize(14); aTaskCon.addView(Tvtag, ptag); }
	 * confirmDataCon.addView(aTaskCon, a_task_p); }
	 **/

	/***
	 * 显示扫描到标签的tab
	 */
	public void showTabTags()
	{
		if (plan_con.getVisibility() == View.VISIBLE)
		{
			plan_con.setVisibility(View.GONE);
			tags_con.setVisibility(View.VISIBLE);
		}
		BtnSwitchPlan.setClickable(true);
		BtnSwitchTags.setClickable(false);
		BtnSwitchTags.setBackgroundResource(R.drawable.bg_list_item_press);
		BtnSwitchPlan.setBackgroundResource(R.drawable.bg_list_item);
	}

	/*
	 * 显示任务tab
	 */
	public void showTabTask()
	{
		// TODO Auto-generated method stub
		if (tags_con.getVisibility() == View.VISIBLE)
		{
			tags_con.setVisibility(View.GONE);
			plan_con.setVisibility(View.VISIBLE);
		}
		BtnSwitchPlan.setClickable(false);
		BtnSwitchTags.setClickable(true);
		BtnSwitchPlan.setBackgroundResource(R.drawable.bg_list_item_press);
		BtnSwitchTags.setBackgroundResource(R.drawable.bg_list_item);
	}

	/**
	 * 确定某个任务下的所有标签是否都已经设置目标位置， 全部设置：返回TRUE 非全部设置：返回false
	 * 
	 * @param transfersid
	 * @return
	 */
	public boolean isHandlerAll(String transfersid)
	{
		String allnumber = dbfactory.getATaskTagsCnt(transfersid);
		String handlernumber = dbfactory.isHandlerAllTagsInATask(transfersid);
		if (allnumber.equals(handlernumber))
		{
			return true;
		} else
		{
			return false;
		}
	}

	public boolean isSubmit(String transferid)
	{
		return dbfactory.isSubmit(transferid);
	}

	public void stopAnimateLoadingData()
	{
		if (loadingAnimation != null)
		{
			loadingAnimation.stop();// 数据返回就停止动画
			DirectInitLoading.setVisibility(View.GONE);// 数据返回停止动画后将动画容器隐藏
			loadingCon.setVisibility(View.GONE);// 隐藏动画容器
		}
	}

	// 扫描初始化
	private void initRfid()
	{
		// rfid = RfidClient.getInstance(this);
		// scan=new ScanBase(getApplicationContext(), rfid, handler);
	}

	private void initReader()
	{
		reader = new RfidReader(getApplicationContext(), handler, 28, 10);
	}

	public void checkExit()
	{
		// TODO Auto-generated method stub
		// TODO Auto-generated method stub
		if (tags_con.getVisibility() == View.VISIBLE)
		{
			showTabTask();
			hideButton();
			return;
		}
		if (InventoryUtil.isLoadingShowing(ANIMATION_loadingCon,
				ANIMATION_loadingAnimation, ANIMATION_loadingView)
				|| !stopReadingFlag())
		{
			// Toast.makeText(getApplicationContext(), INFO_wait,
			// Toast.LENGTH_SHORT).show();
			if (!stopReadingFlag())
			{
				Toast.makeText(getApplicationContext(),
						INFO_scanning_cannot_back, Toast.LENGTH_SHORT).show();
			} else
			{
				Toast.makeText(getApplicationContext(), INFO_wait,
						Toast.LENGTH_SHORT).show();
			}
			return;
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
						handler.sendEmptyMessage(EXIT);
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
					handler.sendEmptyMessage(EXIT);
				}

			}.start();

		}
	}

	// 恢复
	@Override
	protected void onResume()
	{
		super.onResume();
		sql_condition = "where state<>'2'";
		// if (rfid != null) {
		// rfid.startBindService();
		// rfid.openDevice();
		// }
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

	}

	// 暂停
	@Override
	protected void onPause()
	{
		super.onPause();
		// if (rfid != null) {
		// rfid.closeDevice();
		// rfid.stopBindService();
		// }
	}

	// 销毁
	@Override
	protected void onDestroy()
	{
		super.onDestroy();
		// if (rfid != null) {
		// rfid.closeDevice();
		// rfid.stopBindService();
		// }
	}

	// 监听硬件返回按钮
	@Override
	public void onBackPressed()
	{
		// this.finish();
		checkExit();
	}

	public void showTaskListAfterSubmit()
	{
		if (tags_con.getVisibility() == View.VISIBLE)
		{
			tags_con.setVisibility(View.GONE);
			plan_con.setVisibility(View.VISIBLE);
		}
		BtnSwitchPlan.setClickable(false);
		BtnSwitchTags.setClickable(true);
		BtnSwitchPlan.setBackgroundResource(R.drawable.bg_list_item_press);
		BtnSwitchTags.setBackgroundResource(R.drawable.bg_list_item);
	}

	// public void handlerDownloadTask(String xml){
	// TransferDownloadHandlerThread transferdownloadhandlerthread= new
	// TransferDownloadHandlerThread(handler,getApplicationContext(),xml,dbfactory,sql_condition);
	// transferdownloadhandlerthread.start();
	// }

	// public void handlerSetPosi(){
	// transferSetPosiThread= new
	// TransferSetPosiThread(getApplicationContext(),handler,dbfactory);
	// transferSetPosiThread.start();
	// }

	public void handlerDownloadTask(String xml)
	{
		TransferDownloadHandlerThread transferdownloadhandlerthread = new TransferDownloadHandlerThread(
				handler, getApplicationContext(), xml, dbfactory, sql_condition);
		transferdownloadhandlerthread.start();
	}

	public void handlerSelectTask(ArrayList<String> task_id_list)
	{
		TransferHandlerSelectTaskThread transferHandlerSelectTaskThread = new TransferHandlerSelectTaskThread(
				handler, getApplicationContext(), dbfactory, task_id_list);
		transferHandlerSelectTaskThread.start();
	}

	public void handlerCompareTag()
	{
		transferTagsCompareThread = new TransferTagsCompareThread(handler,
				getApplicationContext(), dbfactory);
		transferTagsCompareThread.start();
	}

	public void handlerSetPosi(ArrayList<String> tag_id_list, String posi,
			String taskid)
	{
		TransferSetPosiThread transferSetPosiThread = new TransferSetPosiThread(
				handler, getApplicationContext(), dbfactory, tag_id_list, posi,
				taskid);
		transferSetPosiThread.start();
	}

	Runnable runUpdateTaskList = new Runnable()
	{
		public void run()
		{
			// TODO 自动生成的方法存根
			transferTaskPlan_list.clear();
			transferTaskPlan_list.addAll(dbfactory.getTransferPlanTaskList());
			transferSelectAdapter.notifyDataSetChanged();
		}
	};

	public void emptyMySet()
	{
		matchMap.clear();
		tagsListMap.clear();
		if (TYPE.equals("1"))
		{
			TransferPlanTagsAdapter.getIsSelected().clear();
		}
		TvReadNumber.setText("0");
	}

	public void emptyMySetBound()
	{
		matchMap.clear();
		TransferPlanTagsAdapter.getIsSelected().clear();
		TvReadNumber.setText("0");
	}

	public void showButton()
	{
		if (transfer_btn_con.getVisibility() == View.GONE)
		{
			transfer_btn_con.setVisibility(View.VISIBLE);
		}
	}

	public void hideButton()
	{
		if (transfer_btn_con.getVisibility() == View.VISIBLE)
		{
			transfer_btn_con.setVisibility(View.GONE);
		}
	}

	// public void resetButtonColor(){
	// BtnSubmit.setBackgroundResource(R.drawable.btn_back_yellow_normal);
	// BtnRead.setBackgroundResource(R.drawable.btn_style_one_normal);
	// BtnSearchPosi.setBackgroundResource(R.drawable.btn_back_yellow_normal);
	// BtnConfirmSetPosi.setBackgroundResource(R.drawable.btn_back_yellow_normal);
	// }

	// 部分调拨时初始化调拨样式
	public void resetButtonColorTranfserPart()
	{
		// 当点击确认后，前面说有的步骤都应该从0开始，也就是应该和初始化一样
		// BtnSubmit.setBackgroundResource(R.drawable.btn_back_yellow_normal);
		// BtnRead.setBackgroundResource(R.drawable.btn_style_one_normal);
		// BtnSearchPosi.setBackgroundResource(R.drawable.btn_back_yellow_normal);
		// BtnConfirmSetPosi.setBackgroundResource(R.drawable.btn_back_yellow_normal);
	}

	// 全部调拨时初始化按键样式
	public void resetButtonColorTranfserAll()
	{
		// BtnSearchPosi.setBackgroundResource(R.drawable.btn_style_one_normal);
		// BtnSubmit.setBackgroundResource(R.drawable.btn_back_yellow_normal);
		// BtnConfirmSetPosi.setBackgroundResource(R.drawable.btn_back_yellow_normal);
	}

	// 更具调拨类型选择初始化按键提示策略
	public void chooseResultButtonColorMethod()
	{
		if (TYPE.equals("1"))
		{// 部分调拨策略
			resetButtonColorTranfserPart();
		} else if (TYPE.equals("0"))
		{// 全部调拨策略
			resetButtonColorTranfserAll();
		}
	}

	public boolean stopReadingFlag()
	{
		if (BtnRead.getText().toString().equals("扫描实物")
				&& BtnSearchPosi.getText().toString().equals("扫描新货架位"))
		{
			return true;
		} else
		{
			return false;
		}
	}
}
