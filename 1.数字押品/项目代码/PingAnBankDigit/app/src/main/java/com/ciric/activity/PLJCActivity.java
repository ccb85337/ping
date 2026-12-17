package com.ciric.activity;

import android.app.AlertDialog;
import android.app.ProgressDialog;
import android.content.Context;
import android.content.DialogInterface;
import android.content.Intent;
import android.content.SharedPreferences;
import android.graphics.drawable.AnimationDrawable;
import android.os.AsyncTask;
import android.os.Bundle;
import android.os.Handler;
import android.os.Message;
import android.util.Log;
import android.view.Display;
import android.view.LayoutInflater;
import android.view.View;
import android.view.WindowManager;
import android.widget.AdapterView;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ImageButton;
import android.widget.LinearLayout;
import android.widget.ListView;
import android.widget.RadioButton;
import android.widget.RadioGroup;
import android.widget.RelativeLayout;
import android.widget.Spinner;
import android.widget.TextView;
import android.widget.Toast;

import com.alibaba.fastjson.JSON;
import com.ciric.adapter.InDetailAdapter;
import com.ciric.adapter.PLBatchTaskListAdapter;
import com.ciric.bean.BindPosTagsBean;
import com.ciric.bean.InputDownLoadRequest;
import com.ciric.bean.InputUpLoadRequest;
import com.ciric.bean.LoginResponse;
import com.ciric.bean.LoginResponseLab;
import com.ciric.db.DBFactory;
import com.ciric.module.publicloan.CommenBean;
import com.ciric.module.publicloan.PLAPIPositionConfirm;
import com.ciric.module.publicloan.PLAPITaskConfirm;
import com.ciric.module.publicloan.PLApplyBean;
import com.ciric.module.publicloan.PLJsonFactory;
import com.ciric.module.publicloan.PLPositionBean;
import com.ciric.thread.RequestThread;
import com.ciric.thread.RequestThreadSix;
import com.ciric.util.ActivityManager;
import com.ciric.util.Barcode2D;
import com.ciric.util.IBarcodeResult;
import com.ciric.util.InputParser;
import com.ciric.util.RfidReader;
import com.ciric.util.ShelveParser;
import com.ciric.util.Sound;
import com.ciric.util.Tools;
import com.ciric.util.resultParser;
import com.szcatic.common.Constants;
import com.szcatic.common.ExitManager;
import com.szcatic.common.LoadingAnimationManager;

import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

import java.io.ByteArrayInputStream;
import java.io.InputStream;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.Date;
import java.util.HashMap;
import java.util.Iterator;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

import rfid.lib.client.RfidClient;

public class PLJCActivity extends BaseActivity implements View.OnClickListener, IBarcodeResult {
    //界面有关
    private Button inShPosScanBtn;//货架位扫描按钮
    private Button inShTagScanBtn;//实物扫描按钮
    private Button inShBindBtn;//绑定按钮
    private Button checkBtn;//查询按钮
    private Button inShSubmitBtn;//提交按钮
    private Button inShReturnBtn;//顶部的返回按钮
    private EditText sheclvePosTV;//货架位TextView
    private EditText etSpaceBetweenColumns;//隔栏位
    private TextView tagsSizeTV;//扫描到的标签总数TextView
    private TextView unDealTagsSizeTV;//未处理的标签总数
    private TextView inputTitleTV;
    private RadioGroup taskRG;//单选框
    private RadioButton finishRB;//查看完成的单选按钮
    private RadioButton unfinishRB;//查看未完成的单选按钮
    private ListView tagsLV;//扫描到实物列表
    //    private InShAdapter tagsLVAdapter = null;//ListView适配器
    private InDetailAdapter tagsLVAdapter = null;//ListView适配器
    //    private PLTaskListAdapter myAdapter;
    private PLBatchTaskListAdapter myAdapter;
    private List<CommenBean> tagsLVNoFinishList;//未完成数据列表
    private List<CommenBean> tagsLVFinishList;//已经完成数据列表
    //任务下载和上传相关
    private String TYPE = "";//出入库判断
    private LoginResponse LoginRes = null;
    private resultParser retvalueParser;
    //标签扫描相关
    private RfidClient rfid;
    //	private ScanBase scan;
    private boolean inShPosScanState = false;//货架位按钮状态，是扫描中还是不在扫描
    private boolean shelveFlag = false;//确定扫描的是货架标签
    private boolean inShTagScanState = false;//实物按钮状态，是扫描中还是不在扫描
    private boolean tagFlag = false;//确定扫描的是实物标签
    private static String SHELVEFALG = "F";//货架位标签的标志
    private String poses = "";//货架位字符串
    //等待界面相关
    private ProgressDialog dialog;
    //绑定按钮操作相关
    private List<BindPosTagsBean> bindPosTags;
    //数据共享
    private SharedPreferences preferences;
    private DBFactory dbFactory = null;
    //线程池
    private ExecutorService exec = null;
    //明细相关
    private View myview;
    private CommenBean infodetail = new CommenBean(false, false, false, "", "", "", "", "", "", "", "", "", "", "", "", "","");
    private String click_tag_id;
    private String epcCode;
    public AlertDialog alert;
    //handler相关数据
    private static int DOWNLOAD = 0x111;//传进去的标志what
    private static int SHELVE = 0x023;
    private static int UPLOAD = 0x001;
    private static int SCAN = 0x02;
    private static final int DOWNLOAD_RETURN = 0x322;
    private static final int DOWNLOAD_DETAIL_RETURN = 0x324;
    private static final int LOADDATAREADY = 0x323;
    private static final int DOWNLOAD_SIGNAL = 0x321;
    private static final int UPLOAD_POSITION_RETURN = 0x411;
    private static final int UPLOAD_TASK_RETURN = 0x412;

    private static String API_INOUTTASK_DOWNLOAD = "taskDownLoad";
    private static String API_TASKDETAIL_DOWNLOAD = "taskDetilDownLoad";
    private static String API_QUERY_TICKET_INFO_BY_RFID_CODE = "queryTicketInfoByRFIDCode";
    private static String API_POSITION_CONFIRM = "storeBinding";
    private static String API_INOUTTASK_UPLOAD = "taskUpLoad";
    private Map<String, CommenBean> basicMap;
    private Map<String, CommenBean> detailMap;
    private ArrayList<CommenBean> dataList;
    //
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

    // applicationcontext
    private Context context;
    // var
    private SharedPreferences sps;
    // exit manager
    private ExitManager em;
    // animate manager
    private Barcode2D barcode2D;
    // User
    private String orgId;
    private String userid;
    private String token;
    private String username;
    private String ip;
    private SharedPreferences sp;
    private String type;

    private String moduleType;
    private String businessType;
    private String[] businessTypeData;
    private Spinner spBusinessType;
    private LinearLayout llBusinessType;

    // loading animate:background
    private RelativeLayout layout;
    // loading animate:drawable
    private AnimationDrawable animater;
    // loading animate:view
    private View view;
    // loading animate:textview
    private TextView textView;
    private LoadingAnimationManager lam;

    private Map<String, String> bindEpcMap = new HashMap<String, String>();

    private HashMap<String, ArrayList> bindTaskMap = new HashMap<>();

    private Map<String, CommenBean> uploadMap = new HashMap<String, CommenBean>();
    private PLAPITaskConfirm acf = new PLAPITaskConfirm();
    private PLAPIPositionConfirm apc = new PLAPIPositionConfirm();
    private Map<String, ArrayList<String>> positionMap = new HashMap<String, ArrayList<String>>();

    private boolean selectEpc = false;

    private Handler handler = new Handler() {
        public void handleMessage(Message msg) {
            super.handleMessage(msg);
            if (msg.what == DOWNLOAD_RETURN) {
                if (lam.isLoadingShowing()) {
                    lam.stopLoading();
                }
                dialog.dismiss();
                if (msg.obj != null) {
//					Log.e("httpsLog",(String)msg.obj);
                    Tools.writeLog(context, "[公贷][借出申请单列表请求][返回][" + type
                            + "][1入库2出库3借出4归还5移库]\r\n" + (String) msg.obj
                            + "\r\n");
                }
                if (msg.arg1 != -1 && msg.arg1 != -2) {
                    analyzeJson((String) msg.obj);
                }
                // -- this branch for test,delete it when released version
                else {
                    if (msg.arg1 == -2) {
                        Toast.makeText(context, "三十分钟内未操作，操作超时", Toast.LENGTH_SHORT).show();
                        Intent intent = new Intent(PLJCActivity.this, LoginActivity.class);
                        startActivity(intent);
                        ActivityManager.getInstance().finishActivitys();
                    } else {
                        Toast.makeText(context, (String) msg.obj, Toast.LENGTH_SHORT).show();
                        if (msg.obj.toString().contains("30分钟内未操作")){
                            Intent intent = new Intent(PLJCActivity.this, LoginActivity.class);
                            startActivity(intent);
                            ActivityManager.getInstance().finishActivitys();
                        }
                        Log.i("12111",(String)msg.obj + msg.arg1);
//                        Intent intent = new Intent(PLJCActivity.this, LoginActivity.class);
//                        startActivity(intent);
//                        ActivityManager.getInstance().finishActivitys();
                    }

//					testAJ();
                }
            }

            if (msg.what == DOWNLOAD_DETAIL_RETURN) {
                if (lam.isLoadingShowing()) {
                    lam.stopLoading();
                }
                dialog.dismiss();
                if (msg.obj != null) {
//					Log.e("httpsLog",(String)msg.obj);
                    Tools.writeLog(context, "[公贷][借出申请单列表请求][返回][" + type
                            + "][1入库2出库3借出4归还5移库]\r\n" + (String) msg.obj
                            + "\r\n");
                }
                if (msg.arg1 != -1 && msg.arg1 != -2) {
                    analyzeDetailJson((String) msg.obj,epcCode);
                }
                // -- this branch for test,delete it when released version
                else {
                    if (msg.arg1 == -2) {
                        Toast.makeText(context, "三十分钟内未操作，操作超时", Toast.LENGTH_SHORT).show();
                        Intent intent = new Intent(PLJCActivity.this, LoginActivity.class);
                        startActivity(intent);
                        ActivityManager.getInstance().finishActivitys();
                    } else {
                        Toast.makeText(context, (String) msg.obj, Toast.LENGTH_SHORT).show();
                        if (msg.obj.toString().contains("30分钟内未操作")){
                            Intent intent = new Intent(PLJCActivity.this, LoginActivity.class);
                            startActivity(intent);
                            ActivityManager.getInstance().finishActivitys();
                        }
                        Log.i("12111",(String)msg.obj + msg.arg1);
//                        Intent intent = new Intent(PLJCActivity.this, LoginActivity.class);
//                        startActivity(intent);
//                        ActivityManager.getInstance().finishActivitys();
                    }

//					testAJ();
                }
            }

            if (msg.what == 0x113) {//请求详情
                detailMap = msg.obj != null ? (Map<String, CommenBean>) msg.obj
                        : null;
//                clearCache();
                Iterator it = detailMap.entrySet().iterator();
                while (it.hasNext()) {
                    Map.Entry<String, Object> entry = (Map.Entry) it.next();
                    Object oj = entry.getValue();
                    CommenBean cb = (CommenBean) oj;
                    infodetail = cb;
                }

                Log.e("返回数据", "数据");


//                Log.e("返回码", infodetail.getRetvalue());
                //获取自定义布局文件
                LayoutInflater inflater = getLayoutInflater();
                myview = inflater.inflate(R.layout.view_detail_layout, null);
                //显示详情对话框
//                if (infodetail.getRetvalue().equals("105")) {
//                    ErrorWindow("错误代码：105，该标签不存在");
//                } else if (infodetail.getRetvalue().equals("000")) {//返回000，有数据
//                    showDetailDialog(myview, infodetail, click_tag_id);
//                } else {
//                    ErrorWindow("网络连接不畅!");
//                }
                showDetailDialog(myview, infodetail, infodetail.getEpccode());
                dialog.dismiss();
                //监听详情对话框按钮事件
                Button BtnStartSearchTags = (Button) myview.findViewById(R.id.btn_detail_view_start_search);
                BtnStartSearchTags.setOnClickListener(new View.OnClickListener() {
                    public void onClick(View v) {
                        // TODO 自动生成的方法存根
                        Toast.makeText(getApplicationContext(), "start", Toast.LENGTH_LONG).show();
                        String tag_id = click_tag_id;//TvTagId.getText().toString();
                        String sys_posi = infodetail.getPosition();//TvTagSysPosi.getText().toString();
                        System.out.println("标签的位置......" + sys_posi);
                        Intent in = new Intent(PLJCActivity.this, SearchTagActivity.class);
                        in.putExtra("tag_id", tag_id);
                        in.putExtra("sysposi", sys_posi);
                        startActivityForResult(in, 100);
                    }
                });
                //详情关闭按钮(那个X)
                ImageButton BtnCloseDetail = (ImageButton) myview.findViewById(R.id.btn_close_detail);
                BtnCloseDetail.setOnClickListener(new View.OnClickListener() {
                    public void onClick(View v) {
                        // TODO 自动生成的方法存根
//						alert.cancel();
                        alert.dismiss();
                    }
                });
            }

            if (msg.what == LOADDATAREADY) {
                basicMap = msg.obj != null ? (Map<String, CommenBean>) msg.obj
                        : null;
                clearCache();
                if (basicMap != null) {
                    onDataInit();
                }
                refreshListView(dataList);
                tagsLVNoFinishList = dataList;
                unfinishRB.setChecked(true);
                tagsLVAdapter = new InDetailAdapter(getApplicationContext(), tagsLVNoFinishList,2);
                tagsLV.setAdapter(tagsLVAdapter);//绑定适配器
                tagsLVAdapter.notifyDataSetChanged();
            }

            if (msg.what == UPLOAD_POSITION_RETURN) {

                if (lam.isLoadingShowing()) {
                    lam.stopLoading();
                }
                if (msg.obj != null) {
                    Tools.writeLog(context, "[公贷][借出货架位确认][返回][" + type + "][1入库2出库3借出4归还5移库]\r\n" + (String) msg.obj + "\r\n");
                }
                if (ifServerReturnOK((msg.arg1 > -1 && msg.obj != null) ? (String) msg.obj : null)) {
//                    Log.e("入库确认请求", JSON.toJSONString(acf));
//                    Tools.writeLog(context, "[公贷][入库确认上传][请求][" + type + "][1入库2出库3借出4归还5移库]\r\n" + JSON.toJSONString(acf) + "\r\n");
//                    sender(JSON.toJSONString(acf), API_INOUTTASK_UPLOAD,
//                            UPLOAD_TASK_RETURN);
//                    lam.startLoading("加载数据中");

                    try {
                        if (bindTaskMap.size() > 0) {
                            JSONObject jsonObject = new JSONObject();
                            JSONArray applysArray = new JSONArray();
                            Iterator it = bindTaskMap.entrySet().iterator();
                            while (it.hasNext()) {
                                JSONObject applysObject = new JSONObject();
                                Map.Entry<String, Object> entry = (Map.Entry) it.next();
                                Object oj = entry.getValue();
                                applysObject.put("rfidCode", ((ArrayList) oj).get(1).toString());
                                applysObject.put("taskId", ((ArrayList) oj).get(0).toString());
                                applysArray.put(applysObject);
                                jsonObject.put("applys", applysArray);
                            }
                            jsonObject.put("opType",type);
                            jsonObject.put("moduleType",moduleType);
                            jsonObject.put("userId", userid);
                            jsonObject.put("username", username);
                            jsonObject.put("token",token);

                            Log.e("借出确认请求", jsonObject.toString());
                            Tools.writeLog(context, "[公贷][借出确认上传][请求][" + type + "][1入库2出库3借出4归还5移库]\r\n" + jsonObject.toString() + "\r\n");

                            handler.sendEmptyMessage(DOWNLOAD_SIGNAL);
                            sender(jsonObject.toString(), API_INOUTTASK_UPLOAD,
                                    UPLOAD_TASK_RETURN);
                            lam.startLoading("加载数据中");
                        } else {
                            Toast.makeText(context, "请先绑定实物", Toast.LENGTH_SHORT).show();
                        }
                    } catch (JSONException e) {
                        e.printStackTrace();
                    }
                } else {
                    Toast.makeText(context, "数据提交：货架位校验失败！", Toast.LENGTH_LONG).show();
                }
            }

            if (msg.what == UPLOAD_TASK_RETURN) {
                if (lam.isLoadingShowing()) {
                    lam.stopLoading();
                }
                if (msg.obj != null) {
                    Log.e("借出确认返回", (String) msg.obj);
                    Tools.writeLog(context, "[公贷][借出确认上传][返回][" + type + "][1入库2出库3借出4归还5移库]\r\n" + (String) msg.obj + "\r\n");
                }
                if (ifServerReturnOK((msg.arg1 > -1 && msg.obj != null) ? (String) msg.obj : null)) {
//					handler.sendEmptyMessage(DOWNLOAD_SIGNAL);
                    handler.sendEmptyMessage(DOWNLOAD_SIGNAL);
                    bindTaskMap.clear();
                    tagsSizeTV.setText("0");
                    lam.startLoading("返回中，请稍等~");
                    em.closeReaderBeforeExit();
                    Toast.makeText(context, "提交成功", Toast.LENGTH_LONG).show();
                } else {
                    Toast.makeText(context, "数据提交：借出确认失败！", Toast.LENGTH_LONG).show();
                }
            }


            if (msg.what == DOWNLOAD_SIGNAL) {
                if (!lam.isLoadingShowing()) {
                    lam.startLoading(Constants.LOADING_DATA);
                }
                download(type,moduleType,businessType);
            }

            if (msg.what == SCAN) {
                String ret = (String) msg.obj;
                Log.e("ret", ret);
                String data = "";
                String[] datas = ret.split("--BB--");
                if (datas != null && datas.length == 3) {
                    data = datas[1];
                } else {
                    data = ret;
                }

//				String data=msg.obj.toString();//获得扫描数据
//				System.out.println("扫描到数据: " + data);
//				Sound.callAlarm(getApplicationContext());//声音提醒
                if (shelveFlag) {//扫描货架位标签
                    String temp = data.substring(0, 1);
                    if (SHELVEFALG.equals(temp)) {//读到的标签是以	SHELVEFALG 开头
                        if (data.length() >= 7) {
                            Sound.callAlarm(getApplicationContext());//声音提醒
                            //1、截取标签前6位得到实物标签
                            String posId = data.substring(1, 7);//货架位标签截取六位
                            //2、把货架位标签显示在sheclvePosTV上面
                            sheclvePosTV.setText(posId);
                        } else {
                            Toast.makeText(PLJCActivity.this, "货架位标签出错!", Toast.LENGTH_LONG).show();
                        }
                    } else {
                        //do nothing
                    }
                } else if (tagFlag) {//扫描实物标签
                    String temp = data.substring(0, 1);
                    if (SHELVEFALG.equals(temp)) {//读到的是货架位标签
                        //do nothing
                    } else {//实物标签
                        if (data.length() == 24) {
//							Sound.callAlarm(getApplicationContext());//声音提醒
                            //1、截取标签后21位得到实物标签
                            String tagId;
                            if (moduleType.equals("2") || moduleType.equals("3")){
                                tagId = data.substring(3,24);
                            }else{
                                tagId = data.substring(4,24);
                            }
                            System.out.println("新的标签：" + tagId);
                            //2、改变界面的标签状态位已经扫描,但是不改变数据库里的状态
                            updateNowListTags(tagId);
                            //3、更新界面上已扫描的标签的总数
                            updateScanTagsSize();
                            //4、更新界面上待处理标签总数
                            updateUndealTagsSize();
                        } else {
//							Toast.makeText(InputAndShelveActivity.this, "实物标签出错!", 1000).show();
                        }
                    }
                }
            }
            if (msg.what == UPLOAD) {//调用入库确认接口
                String uploadReStr = msg.obj.toString();//获得扫描数据
                Tools.writeLog(getApplicationContext(), "【调用借出确认接口返回】" + uploadReStr + "\n\n");
                if (msg.arg1 == -1) {
                    System.out.println("借出返回:" + uploadReStr);
                    dialog.dismiss();//结束等待页面
                } else {
                    System.out.println("借出返回:" + uploadReStr);
                    try {
                        String vetValue = retParser(uploadReStr);
                        if (vetValue.equals("000")) {
                            updateDBAndList();
                            sortList();//排序显示List
                            Toast.makeText(getApplicationContext(), "操作成功", Toast.LENGTH_LONG).show();
                        } else if (vetValue.equals("106")) {
                            ErrorWindow("货架位不存在,请重新操作!");
                        } else if (vetValue.equals("107")) {
                            ErrorWindow("原仓位信息为空,不能使用此交易!");
                        } else {
                            RetConfirm(vetValue);
                        }
                        dialog.dismiss();//结束等待页面
                    } catch (Exception e) {
                        // TODO Auto-generated catch block
                        e.printStackTrace();
                    }
                }
            }
            if (msg.what == SHELVE) {//调用上架接口返回
                String shelveReStr = msg.obj.toString();//获得扫描数据
                Tools.writeLog(getApplicationContext(), "【调用货架位确认接口返回】" + shelveReStr + "\n\n");
                if (msg.arg1 == -1) {
                    System.out.println("上架返回:" + shelveReStr);
                    dialog.dismiss();
                } else {
                    try {
                        String vetValue = retParser(shelveReStr);
                        Log.e("上架返回标志:", vetValue);
                        if (vetValue.equals("000")) {
                            submitUpLoad();
                        } else if (vetValue.equals("106")) {
                            ErrorWindow("货架位不存在,请重新操作!");
                        } else if (vetValue.equals("107")) {
                            ErrorWindow("原仓位信息为空,不能使用此交易!");
                        } else {
                            RetConfirm(vetValue);
                        }
                        dialog.dismiss();//结束等待页面
                    } catch (Exception e) {
                        // TODO Auto-generated catch block
                        e.printStackTrace();
                    }
                }
            } else if (msg.what == EXIT) {
//                PLJCActivity.this.finish();
            }
        }
    };

    public boolean ifServerReturnOK(String json) {
        if (json == null)
            return false;
        try {
            JSONObject obj = new JSONObject(json);
            String retvalue = obj.getString("retvalue");
            String msg = obj.getString("msg");
            String tran_time = obj.getString("trantime");
            return retvalue.trim().equals("000") ? true : false;
        } catch (JSONException e) {
            // TODO Auto-generated catch block
            e.printStackTrace();
        }
        return false;
    }

    public void analyzeJson(String json) {
        if (null != json) {
            PLJsonFactory pjf = new PLJsonFactory(context, handler,
                    LOADDATAREADY);
            pjf.callBack_getAddInList(json);
        }
    }


    public void analyzeDetailJson(String json,String epcCode) {
        if (null != json) {
            PLJsonFactory pjf = new PLJsonFactory(context, handler,
                    0x113);
            pjf.callBack_getAddInTask(json,epcCode);
        }
    }

    public void clearCache() {
        dataList.clear();
    }

    public void onDataInit() {
        dataList = new ArrayList<CommenBean>();
        Iterator it = basicMap.entrySet().iterator();
        while (it.hasNext()) {
            Map.Entry<String, Object> entry = (Map.Entry) it.next();
            Object oj = entry.getValue();
            CommenBean cb = (CommenBean) oj;
            cb.setStatus("0");
            dataList.add(cb);
        }
    }

    public void refreshListView(ArrayList<CommenBean> list) {
        myAdapter = new PLBatchTaskListAdapter(context, list);
        tagsLV.setAdapter(myAdapter);
        myAdapter.notifyDataSetChanged();
    }

    public void download(String type,String moduleType,String businessType) {
        String data = "{\"userName\":\"" + username + "\",\"userId\":\""
                + userid + "\",\"token\":\""
                + token + "\",\"moduleType\":\"" + moduleType + "\",\"businessType\":\"" + businessType + "\",\"orgId\":\"" + orgId + "\",\"opType\":\""
                + type + "\"}";
        Tools.writeLog(context, "[公贷][借出申请单列表请求][发送][" + type
                + "][1入库2出库3借出4归还5移库]\r\n" + data + "\r\n");
//        Log.e("httpsLog", data);

        //测试
//		testAJ();
//		lam.stopLoading();

        sender(data, API_INOUTTASK_DOWNLOAD, DOWNLOAD_RETURN);
    }


    //onCreate
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        getWindow().setFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON, WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON);
        setContentView(R.layout.activity_pl_jc);
        initLoadinAnimte();
        basicMap = new HashMap<String, CommenBean>();
        dataList = new ArrayList<CommenBean>();
        type = getIntent().getStringExtra("type");

        llBusinessType = (LinearLayout)findViewById(R.id.ll_businessType);
        moduleType = getIntent().getStringExtra("moduleType");
        if (moduleType.equals("3")){
            businessTypeData = new String[]{"请选择业务类型","小微企业", "公积金","其他"};
        }else if (moduleType.equals("2")){
            businessTypeData = new String[]{"请选择业务类型","个贷", "小企业"};
        }else if (moduleType.equals("1")){
            businessTypeData = new String[]{"请选择业务类型","对公押品", "普惠押品"};
        }
        if (moduleType.equals("1")){
            businessType = "";
            llBusinessType.setVisibility(View.VISIBLE);
        }else if (moduleType.equals("2")){
//            businessType = "3";
            businessType = "";
            llBusinessType.setVisibility(View.VISIBLE);
        }else if (moduleType.equals("3")){
//            businessType = "551";
            businessType = "";
            llBusinessType.setVisibility(View.VISIBLE);
        }

        // 获取登录信息
        LoginResponse login = LoginResponseLab.get(getApplicationContext())
                .getLoginResponse();
        orgId = login.getOrgId();
        userid = login.getUserId();
        token = login.getToken();
        username = login.getUsername();
        sp = getSharedPreferences("mySetting", Context.MODE_PRIVATE);
        ip = sp.getString("ipPort", "rsb.pingan.com.cn").toString();
        //禁止输入法自动弹出
//        getWindow().setSoftInputMode(WindowManager.LayoutParams.SOFT_INPUT_STATE_ALWAYS_HIDDEN);
        barcode2D = new Barcode2D(this);
        //等待界面初始化
        dialog = new ProgressDialog(this);
//        if (moduleType.equals("1")){
//            dialog.setMessage("处理中请稍后...");
//            //1、启动等待界面
//            dialog.show();
//        }
//        dialog.setCanceledOnTouchOutside(false);
        //1、界面初始化
        initView();
        new PLJCActivity.InitTask().execute();// open();

    }

    public void initLoadinAnimte() {
        layout = (RelativeLayout) findViewById(R.id.loading_con);
        view = (View) findViewById(R.id.directsend_loading_view);
        animater = (AnimationDrawable) view.getBackground();
        textView = (TextView) findViewById(R.id.msg);
        lam = new LoadingAnimationManager(layout, animater, view, textView);
    }

    //按钮监听事件
    public void onClick(View v) {
        int id = v.getId();
        if (R.id.inShPosScanBtn == id) {//货架位扫描按钮
            System.out.println("点击了	货架位扫描按钮");
            start();
            if (tagFlag) {
                Toast.makeText(this, "请先停止扫描实物标签,再扫描货架位标签!", Toast.LENGTH_LONG).show();
            } else {
                if (!inShPosScanState) {
                    try {
//                        start();
//                        reader.startRead();
                    } catch (Exception e) {
                        e.printStackTrace();
                        return;
                    }
//					Toast.makeText(this, "开始扫描货架标签!", 1000).show();
//                    inShPosScanBtn.setText("停止");
//					scan.startScan();
//                    shelveFlag = true;
                } else {
//					Toast.makeText(this, "停止扫描货架标签!", 1000).show();
                    inShPosScanBtn.setText("扫描货架位");
                    //停止扫描
//					scan.stopScan();
                    reader.stopRead();
                    shelveFlag = false;
//					inShPosScanBtn.setBackgroundResource(R.drawable.btn_back_yellow_normal);
//					inShTagScanBtn.setBackgroundResource(R.drawable.btn_style_one_normal);
//					inShSubmitBtn.setBackgroundResource(R.drawable.btn_back_yellow_normal);
                }
                inShPosScanState = !inShPosScanState;
            }
        } else if (R.id.inShTagScanBtn == id) {//实物扫描按钮
            System.out.println("点击了	实物扫描按钮");
            if (shelveFlag) {
                Toast.makeText(this, "请先停止扫描货架位标签,再扫描实物标签!", Toast.LENGTH_LONG).show();
            } else {
//                if (sheclvePosTV.getText().toString().equals("")) {
//                    Toast.makeText(this, "请先扫描货架位标签!", Toast.LENGTH_LONG).show();
//                } else {
//                    if (etSpaceBetweenColumns.getText().toString().equals("")) {
//                        Toast.makeText(this, "请先输入隔栏位!", Toast.LENGTH_LONG).show();
//                    } else {
                        if (!inShTagScanState) {
                            try {
                                reader.startRead();
                            } catch (Exception e) {
                                e.printStackTrace();
                                return;
                            }
                            inShTagScanBtn.setText("停止");
//						boolean re = scan.setPower(30);
                            //开始扫描
//						scan.startScan();
                            tagFlag = true;

                        } else {
                            inShTagScanBtn.setText("扫描实物");
                            //停止扫描
//						scan.stopScan();
                            reader.stopRead();
                            tagFlag = false;
                            sortList();//排序显示List
//						inShTagScanBtn.setBackgroundResource(R.drawable.btn_back_yellow_normal);
//						inShBindBtn.setBackgroundResource(R.drawable.btn_style_one_normal);
                        }
                        inShTagScanState = !inShTagScanState;
//                    }
//                }
            }
        } else if (R.id.inShBindBtn == id) {//绑定按钮
            System.out.println("点击了	绑定按钮");
            if (tagFlag || shelveFlag) {
                Toast.makeText(PLJCActivity.this, "请先停止扫描货架位标签或实物标签,再进行绑定!", Toast.LENGTH_LONG).show();
            } else {
                //获取已经扫描的标签并存储到一个list里面
                saveBindPosAndTags();
                sortList();//排序显示List
//				inShBindBtn.setBackgroundResource(R.drawable.btn_back_yellow_normal);
//				inShSubmitBtn.setBackgroundResource(R.drawable.btn_style_one_normal);
//				inShPosScanBtn.setBackgroundResource(R.drawable.btn_style_one_normal);
                sheclvePosTV.setFocusable(false);
                sheclvePosTV.setFocusableInTouchMode(true);
            }
        } else if(R.id.checkBtn == id){
            if (!businessType.equals("")){
                lam.startLoading("加载数据中");
                download(type,moduleType,businessType);
            }else {
                Toast.makeText(PLJCActivity.this, "请选项业务类型", Toast.LENGTH_LONG).show();
            }

        }else if (R.id.inShSubmitBtn == id) {//提交按钮
            System.out.println("点击了	提交按钮");
            //提交按钮弹出框
            new AlertDialog.Builder(this)
                    .setTitle("温馨提示")
                    .setMessage("确定提交吗?")
                    .setPositiveButton("确定", new DialogInterface.OnClickListener() {
                        public void onClick(DialogInterface dialog, int whichButton) {
                            try {
                                setResult(RESULT_OK);//确定按钮事件
                                if (tagFlag || shelveFlag) {
                                    Toast.makeText(PLJCActivity.this, "请先停止扫描货架位标签或实物标签,再进行提交!", Toast.LENGTH_LONG).show();
                                } else {
                                    //提交数据
//	        				submitUpLoad();//入库+上架
//                                    positionUpload();//先调货架位确认接口，成功再调用上架接口
//	        				inShSubmitBtn.setBackgroundResource(R.drawable.btn_back_yellow_normal);
//	        				inShPosScanBtn.setBackgroundResource(R.drawable.btn_style_one_normal);

                                    try {
                                        if (tagsLVNoFinishList.size() > 0) {
                                            JSONObject jsonObject = new JSONObject();
                                            JSONArray applysArray = new JSONArray();
                                            for (int i = 0;i < tagsLVNoFinishList.size();i++){
                                                if (tagsLVNoFinishList.get(i).getStatus().equals("3") && InDetailAdapter.isSelected.get(i)){
                                                    JSONObject applysObject = new JSONObject();
                                                    applysObject.put("rfidCode",  tagsLVNoFinishList.get(i).getEpccode());
                                                    applysObject.put("taskId", tagsLVNoFinishList.get(i).getPlanid());
                                                    applysArray.put(applysObject);
                                                    jsonObject.put("applys", applysArray);
                                                    selectEpc = true;
                                                }
                                            }
                                            if (selectEpc){
                                                jsonObject.put("opType",type);
                                                jsonObject.put("moduleType",moduleType);
                                                jsonObject.put("userId", userid);
                                                jsonObject.put("token",token);
                                                jsonObject.put("username", username);

                                                Log.e("借出确认请求", jsonObject.toString());
                                                Tools.writeLog(context, "[公贷][借出确认上传][请求][" + type + "][1入库2出库3借出4归还5移库]\r\n" + jsonObject.toString() + "\r\n");

                                                handler.sendEmptyMessage(DOWNLOAD_SIGNAL);
                                                sender(jsonObject.toString(), API_INOUTTASK_UPLOAD,
                                                        UPLOAD_TASK_RETURN);
                                                lam.startLoading("加载数据中");
                                            }else {
                                                Toast.makeText(context, "请选择要提交的已扫描实物", Toast.LENGTH_SHORT).show();
                                            }

                                        } else {
                                            Toast.makeText(context, "请先绑定实物", Toast.LENGTH_SHORT).show();
                                        }
                                    } catch (JSONException e) {
                                        e.printStackTrace();
                                    }
                                }
                            } catch (Exception e) {
                                //do nothing
                            }
                        }
                    })
                    .setNegativeButton("取消", new DialogInterface.OnClickListener() {
                        public void onClick(DialogInterface dialog, int whichButton) {
                            //取消按钮事件
                        }
                    })
                    .show();
        } else if (R.id.inShReturnBtn == id) {//顶部的返回按钮
//			if(tagFlag || shelveFlag){
//				Toast.makeText(this, "请先停止扫描货架位标签或实物标签,再进行退出!", 1000).show();
//			}else{
//				System.out.println("点击了	顶部的返回按钮");
//				PLJCActivity.this.finish();//退出当前界面
//			}
            checkExit();
        }
    }

    //单选框按钮监听事件
    private RadioGroup.OnCheckedChangeListener mradiogroup = new RadioGroup.OnCheckedChangeListener() {
        public void onCheckedChanged(RadioGroup group, int checkedId) {
            // TODO Auto-generated method stub
            if (checkedId == unfinishRB.getId()) { //未完成单选框,显示未完成的数据

                if (tagsLVNoFinishList == null) {
                    //选择已完成的单选按钮，其他按钮有效
                    inShPosScanBtn.setEnabled(true);
                    inShTagScanBtn.setEnabled(true);
                    inShBindBtn.setEnabled(true);
                    inShSubmitBtn.setEnabled(true);
                    sheclvePosTV.setEnabled(true);
                } else {
                    tagsLVAdapter = new InDetailAdapter(getApplicationContext(), tagsLVNoFinishList,2);
                    tagsLV.setAdapter(tagsLVAdapter);
                    tagsLVAdapter.notifyDataSetChanged();
                    //选择已完成的单选按钮,其他按钮有效
                    inShPosScanBtn.setEnabled(true);
                    inShTagScanBtn.setEnabled(true);
                    inShBindBtn.setEnabled(true);
                    inShSubmitBtn.setEnabled(true);
                    sheclvePosTV.setEnabled(true);
                }
            } else if (checkedId == finishRB.getId()) {//已完成单选框,显示已完成的数据

                if (shelveFlag || tagFlag) {
                    Toast.makeText(PLJCActivity.this, "请先停止扫描货架位或实物标签!", Toast.LENGTH_LONG).show();
                    unfinishRB.setChecked(true);
                } else {
//					inShPosScanBtn.setBackgroundResource(R.drawable.btn_bg_green_click);
//					inShTagScanBtn.setBackgroundResource(R.drawable.btn_bg_green_click);
//					inShBindBtn.setBackgroundResource(R.drawable.btn_bg_green_click);
//					inShSubmitBtn.setBackgroundResource(R.drawable.btn_bg_green_click);
                    if (tagsLVFinishList == null) {
                        //选择已完成的单选按钮，其他按钮失效
                        inShPosScanBtn.setEnabled(false);
                        inShTagScanBtn.setEnabled(false);
                        inShBindBtn.setEnabled(false);
                        inShSubmitBtn.setEnabled(false);
                        sheclvePosTV.setEnabled(false);
                    } else {
                        tagsLVAdapter = new InDetailAdapter(getApplicationContext(), tagsLVFinishList,2);
                        tagsLV.setAdapter(tagsLVAdapter);
                        tagsLVAdapter.notifyDataSetChanged();
                        //选择已完成的单选按钮，其他按钮失效
                        inShPosScanBtn.setEnabled(false);
                        inShTagScanBtn.setEnabled(false);
                        inShBindBtn.setEnabled(false);
                        inShSubmitBtn.setEnabled(false);
                        sheclvePosTV.setEnabled(false);
                    }
                }
            }
        }
    };

    //界面初始化按钮
    public void initView() {
        spBusinessType = (Spinner)findViewById(R.id.sp_businessType);
        ArrayAdapter<String> adapter = new ArrayAdapter<>(getBaseContext(),R.layout.spinner_item,businessTypeData);
        spBusinessType.setAdapter(adapter);
        spBusinessType.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener() {
            @Override
            public void onItemSelected(AdapterView<?> parent, View view, int position, long id) {
//                lam.startLoading("加载数据中");
                if(tagsLVFinishList != null){
                    tagsLVFinishList.clear();
                    tagsLVAdapter.notifyDataSetChanged();
                }

                if (tagsLVNoFinishList != null){
                    tagsLVNoFinishList.clear();
                    tagsLVAdapter.notifyDataSetChanged();
                }

                if (moduleType.equals("3")){
//                    if (position == 0){
//                        businessType = "551";
//                        download(type,moduleType,businessType);
//                    }else if (position == 1){
//                        businessType = "958";
//                        download(type,moduleType,businessType);
//                    }

                    if (position == 0){
//                        if (lam.isLoadingShowing()) {
//                            lam.stopLoading();
//                        }
                        businessType = "";
                    }else if (position == 1){
                        businessType = "551";
//                        download(type,moduleType,businessType);
                    }else if (position == 2){
                        businessType = "958";
//                        download(type,moduleType,businessType);
                    }else if (position == 3){
                        businessType = "959";
                    }
                }else if (moduleType.equals("2")){
//                    if (position == 0){
//                        businessType = "3";
//                        download(type,moduleType,businessType);
//                    }else if (position == 1){
//                        businessType = "551";
//                        download(type,moduleType,businessType);
//                    }

                    if (position == 0){
                        businessType = "";
//                        if (lam.isLoadingShowing()) {
//                            lam.stopLoading();
//                        }
                    }else if (position == 1){
                        businessType = "3";
//                        download(type,moduleType,businessType);
                    }else if (position == 2){
                        businessType = "551";
//                        download(type,moduleType,businessType);
                    }
                }else if (moduleType.equals("1")){
                    if (position == 0){
                        businessType = "";
//                        if (lam.isLoadingShowing()) {
//                            lam.stopLoading();
//                        }
                    }else if (position == 1){
                        businessType = "1403";
//                        download(type,moduleType,businessType);
                    }else if (position == 2){
                        businessType = "960";
//                        download(type,moduleType,businessType);
                    }
                }
            }

            @Override
            public void onNothingSelected(AdapterView<?> parent) {

            }
        });
//        if (moduleType.equals("1")){
//            download(type,moduleType,businessType);
//        }
        inputTitleTV = (TextView) findViewById(R.id.inputTitle);
        TYPE = getIntent().getStringExtra("type");//从上一个activity传回的数据
//        if (TYPE.equals("3")) {
//            inputTitleTV.setText("全部归还");
//        } else if (TYPE.equals("4")) {
//            inputTitleTV.setText("入库");
//        }
        //按钮绑定
        inShPosScanBtn = (Button) findViewById(R.id.inShPosScanBtn);//货架位扫描按钮
        inShPosScanBtn.setOnClickListener(this);
        inShTagScanBtn = (Button) findViewById(R.id.inShTagScanBtn);//实物扫描按钮
        inShTagScanBtn.setOnClickListener(this);
        inShBindBtn = (Button) findViewById(R.id.inShBindBtn);//绑定按钮
        inShBindBtn.setOnClickListener(this);
        checkBtn = (Button)findViewById(R.id.checkBtn);
        checkBtn.setOnClickListener(this);
        inShSubmitBtn = (Button) findViewById(R.id.inShSubmitBtn);//提交按钮
        inShSubmitBtn.setOnClickListener(this);
        inShReturnBtn = (Button) findViewById(R.id.inShReturnBtn);//顶部的返回按钮
        inShReturnBtn.setOnClickListener(this);
        //TextView绑定
        sheclvePosTV = (EditText) findViewById(R.id.insh_rel1_rel1_ll2_tv2);//货架位TextView
        etSpaceBetweenColumns = (EditText) findViewById(R.id.et_space_between_columns);//隔栏位

        tagsSizeTV = (TextView) findViewById(R.id.insh_rel1_rel1_ll3_tv2);//扫描到的标签总数TextView
        unDealTagsSizeTV = (TextView) findViewById(R.id.insh_rel1_rel1_ll4_tv2);//待处理的标签总数TextView
        //RadioGroup，RadioButton绑定
        taskRG = (RadioGroup) findViewById(R.id.insh_rel1_rel1_ll1_rg);//单选框ListView绑定
        finishRB = (RadioButton) findViewById(R.id.insh_rel1_rel1_ll1_rb2);//查看完成的单选按钮
        unfinishRB = (RadioButton) findViewById(R.id.insh_rel1_rel1_ll1_rb1);//查看未完成的单选按钮
        //
        tagsLV = (ListView) findViewById(R.id.insh_rl5_lv);//扫描到实物列表
        dbFactory = new DBFactory(getApplicationContext());
        retvalueParser = new resultParser();
        //数据共享，现在是从里面获得登录的IP和端口
        preferences = getSharedPreferences("mySetting", Context.MODE_PRIVATE);
        bindPosTags = new ArrayList<BindPosTagsBean>();//实例化
        //
        ANIMATION_loadingCon = (RelativeLayout) findViewById(R.id.loading_con);
        ANIMATION_loadingView = (View) findViewById(R.id.directsend_loading_view);
        ANIMATION_loadingAnimation = (AnimationDrawable) ANIMATION_loadingView.getBackground();
        ANIMATION_loadingInfo = (TextView) findViewById(R.id.loading_info);
        //扫描初始化
        initRfid();
        //线程池的初始化
        exec = Executors.newCachedThreadPool();//线程池

        //3、监听单选框事件
        taskRG.setOnCheckedChangeListener(mradiogroup);
        //4明细监听事件
        tagsLV.setOnItemClickListener(new AdapterView.OnItemClickListener() {
            public void onItemClick(AdapterView<?> arg0, View arg1, int arg2,
                                    long arg3) {
                dialog.show();
                dialog.setCanceledOnTouchOutside(false);

                CommenBean cb = (CommenBean) tagsLV.getItemAtPosition(arg2);
                click_tag_id = cb.getPlanid();
                epcCode = cb.getEpccode();
                String url = preferences.getString("ipPort", "0").toString();//String url="10.14.22.211:80"
//                GetDetailInfo getDetail = new GetDetailInfo(PLJCActivity.this, handler, click_tag_id, url);
//                getDetail.getDetailInfo();
//                String data = "{\"userName\":\"" + username + "\",\"userId\":\""
//                        + userid + "\",\"orgId\":\"" + orgId + "\",\"opType\":\""
//                        + type + "\"," + "\"taskId\":\"" + click_tag_id + "\"}";

                String data = "{\"userName\":\"" + username + "\",\"userId\":\""
                        + userid + "\",\"token\":\""
                        + token + "\",\"opType\":\"" + type + "\",\"moduleType\":\"" + moduleType + "\",\"rfidCode\":\""+epcCode+"\"}";
                Tools.writeLog(context, "[公贷][借出下载请求][" + type + "][1入库2出库3借出4归还5移库]\r\n" + data + "\r\n");
                Log.e("借出下载请求", data);

                //测试
//		lam.stopLoading();
//		testAJ();
//                Log.e("httpsLog", data);
                sender(data, API_QUERY_TICKET_INFO_BY_RFID_CODE, DOWNLOAD_DETAIL_RETURN);
                //获取自定义布局文件
                LayoutInflater inflater = getLayoutInflater();
                myview = inflater.inflate(R.layout.view_infodetail_layout, null);
            }
        });

        //5、监听货架位框的焦点
        sheclvePosTV.setOnFocusChangeListener(new View.OnFocusChangeListener() {
            public void onFocusChange(View v, boolean hasFocus) {
                // TODO 自动生成的方法存根
                if (hasFocus) {
//							inShPosScanBtn.setBackgroundResource(R.drawable.btn_back_yellow_normal);
//							inShTagScanBtn.setBackgroundResource(R.drawable.btn_style_one_normal);
//							inShSubmitBtn.setBackgroundResource(R.drawable.btn_back_yellow_normal);
//							Toast.makeText(getApplicationContext(), "获得焦点", 1000).show();
                } else {
//							Toast.makeText(getApplicationContext(), "失去焦点", 1000).show();
                }
            }
        });
    }

    public void initData() {
        context = getApplicationContext();
        sps = getSharedPreferences("var", Context.MODE_PRIVATE);
        em = new ExitManager(context, reader, handler, EXIT);
//        lam = new LoadingAnimationManager(ANIMATION_loadingCon, AN.IMATION_loa.dingAnimation, ANIMATION_loadingView, ANIMATION_loadingInfo);
    }

    //生成上传的xml字符串
//	public String create_UpLoad_xml() throws Exception
//	{
//		InputParser parser =new InputParser(getApplicationContext(),TYPE);
//		List<InputUpLoadRequest > requests=new ArrayList<InputUpLoadRequest>();
//		InputUpLoadRequest request=new InputUpLoadRequest();
//		request.setOptype(TYPE);
//		request.setOrgid(LoginRes.getOrgid());
//		request.setUserid(LoginRes.getUserid());
//		request.setUsername(LoginRes.getUsername());
//		String pawnids="";
//		Map<String,String> tool=new HashMap<String,String>();//按照任务也就是申请单保存key和值;value为#分割的数据
//		  
//		 // 申请单编号_实物押品RFID编号_押品主键编号_实物押品RFID编号_押品主键编号#1030302_1023023_02312312</pawnids>
//		for(int i=0;i<tagsLVNoFinishList.size();i++){
//			PubInOutBean out=tagsLVNoFinishList.get(i);
//			if(tagsLVNoFinishList.get(i).getTab_state().equals("4")){//已绑定的信息
//				String value=tool.get(out.getTask_no());
//				if(value==null){
//					tool.put(out.getTask_no(),out.getTask_no()+"_"+out.getTab_no()+"_"+out.getYapin_no() );
//				}else{
//					tool.put(out.getTask_no(), value+"_"+out.getTab_no()+"_"+out.getYapin_no());
//				}
//			}
//		}
//		Iterator iter=tool.keySet().iterator();
//		while(iter.hasNext()){//在遍历tool凭借所有的任务信息
//			String key=iter.next().toString();
//			pawnids+="#"+tool.get(key);
//		}
//		pawnids=pawnids.substring(1, pawnids.length());//去掉首#
//		System.out.println("pawnids"+pawnids);
//		request.setPawnids(pawnids);
//		requests.add(request);
//		return parser.serialize_up(requests);
//	}
    //生成上传的xml字符串
    public String create_UpLoad_xml() throws Exception {
        InputParser parser = new InputParser(getApplicationContext(), TYPE);
        List<InputUpLoadRequest> requests = new ArrayList<InputUpLoadRequest>();
        InputUpLoadRequest request = new InputUpLoadRequest();
        String pawnids = "";
        String tasksStr = "";
        for (int i = 0; i < tagsLVNoFinishList.size(); i++) {
            CommenBean pioBean = tagsLVNoFinishList.get(i);
            if (pioBean.getStatus().equals("4")) {//已经绑定的标签
                if (tasksStr.equals("")) {
                    tasksStr = tasksStr + pioBean.getEpccode() + "#";
                } else {
                    String[] tasks = tasksStr.split("#");
                    boolean flag = true;
                    for (String task_no : tasks) {
                        if (pioBean.getEpccode().equals(task_no)) {//如果已经存在
                            flag = false;
                        }
                    }
                    if (flag) {//当前任务号不在任务号字符串里
                        tasksStr = tasksStr + pioBean.getEpccode() + "#";
                    }
                }
            }
        }
        //判断任务字符串是否为空
        if (!tasksStr.equals("")) {
            System.out.println("任务号字符串00000000	" + tasksStr);
            String taskStr = tasksStr.substring(0, tasksStr.length() - 1);//获取任务号字符串,任务号1#任务号2......
            System.out.println("任务号字符串	" + taskStr);
            String[] tasksList = taskStr.split("#");//任务号字符数组
            String[] taskList = taskStr.split("#");//任务号字符数组,用来组合字符串
            for (int i = 0; i < tasksList.length; i++) {
                for (int j = 0; j < tagsLVNoFinishList.size(); j++) {
                    CommenBean pioBean = tagsLVNoFinishList.get(j);
                    if (tasksList[i].equals(pioBean.getEpccode()) && "4".equals(pioBean.getStatus())) {
                        System.out.println("已经绑定的标签号		" + pioBean.getEpccode());
                        taskList[i] = taskList[i] + "_" + pioBean.getEpccode() + "_" + pioBean.getFileno();
                    }
                }
            }
            //现在的taskList里的每一项都是一个任务,下面构造提交的	pawnids		字符串
            for (String temp : taskList) {
                pawnids = pawnids + temp + "#";
            }
            System.out.println("任务号和标签列表0000	" + pawnids);
            pawnids = pawnids.substring(0, pawnids.length() - 1);
            System.out.println("任务号和标签列表	" + pawnids);

            request.setPawnids(pawnids);
            request.setOptype("1");
            request.setOrgId(LoginRes.getOrgId());
            request.setUserId(LoginRes.getUserId());
            request.setUsername(LoginRes.getUsername());
            if (pawnids.equals("")) {
                return "";
            } else {
                requests.add(request);
                poses = poses.substring(0, poses.length() - 1);
                return parser.serialize_up(requests, poses);
            }
        } else {
            return "";
        }
    }

    //提交扫描到的数据到服务器
    public void submitUpLoad() {
        String xml_request = "";
        try {
            xml_request = create_UpLoad_xml();
        } catch (Exception e) {
            e.printStackTrace();
        }
        if (!xml_request.equals("")) {
            System.out.println("提交数据字符串: " + xml_request);
            //1、启动等待界面
            dialog.show();
            dialog.setCanceledOnTouchOutside(false);
            //2、入库提交
            String url = preferences.getString("ipPort", "0").toString();//String url="10.14.22.211:80"
            String method = "confirmInfoUpLoad";
            Tools.writeLog(getApplicationContext(), "【借出任务提交】" + xml_request + "\n\n");
            RequestThread thread = new RequestThread(handler, url, xml_request, method, UPLOAD);
            exec.execute(thread);
        } else {
            Toast.makeText(this, "没有可以提交的数据!", Toast.LENGTH_LONG).show();
        }
    }

    //上架提交
    public void positionUpload() throws Exception {
        if (bindTaskMap.size() > 0) {
            JSONObject jsonObject = new JSONObject();
            JSONArray positionsArray = new JSONArray();
            Iterator it = bindTaskMap.entrySet().iterator();
            while (it.hasNext()) {
                JSONObject positionsObject = new JSONObject();
                JSONArray pawnidsArray = new JSONArray();
                Map.Entry<String, Object> entry = (Map.Entry) it.next();
                Object oj = entry.getValue();
                String epc = ((ArrayList) oj).get(1).toString();
                String[] str = new String[]{epc};
                pawnidsArray.put(str[0]);
                positionsObject.put("partsition", ((ArrayList) oj).get(3).toString());
                positionsObject.put("pawnids", pawnidsArray);
                positionsObject.put("position", ((ArrayList) oj).get(2).toString());
                positionsArray.put(positionsObject);
                jsonObject.put("positions", positionsArray);
            }

            jsonObject.put("userId", userid);
            jsonObject.put("token",token);
            jsonObject.put("username", username);
            jsonObject.put("businessType",businessType);
            jsonObject.put("moduleType",moduleType);

            Log.i("=====提交", jsonObject.toString());

            Tools.writeLog(context, "[公贷][借出货架位确认][请求][" + type + "][1入库2出库3借出4归还5移库]\r\n" + jsonObject.toString() + "\r\n");
            sender(jsonObject.toString(), API_POSITION_CONFIRM,
                    UPLOAD_POSITION_RETURN); // call webservice
        } else {
            Toast.makeText(context, "请先绑定实物", Toast.LENGTH_SHORT).show();
        }


//        if(checkSubmit()){
//            if (!lam.isLoadingShowing())
//            {
//                lam.startLoading("数据上传中");
//            }
//            onSubmitClick();
//        }else{
//            Toast.makeText(context, "请绑定全部实物", Toast.LENGTH_SHORT).show();
//        }

//        String requestInfo = shelveStrCreate();
//        if (!requestInfo.equals("")) {
//            String url = preferences.getString("ipPort", "0").toString();
////				String url = "10.14.22.211:80";
//            String method = "positionConfirm";
//            System.out.println("上架字符串" + requestInfo);
//            Tools.writeLog(getApplicationContext(), "【货架位、隔栏位确认接口上传】" + requestInfo + "\n\n");
//            //测试隔栏位：
//            exec.execute(new RequestThread(handler, url, requestInfo, method, SHELVE));
//        }
    }

    public void onSubmitClick() {
        uploadMap.clear();
        Iterator it = bindEpcMap.entrySet().iterator();
        while (it.hasNext()) {
            Map.Entry<String, Object> entry = (Map.Entry) it.next();
            Object oj = entry.getKey();
            String epc = oj.toString();
            if (basicMap.containsKey(epc)) {
                CommenBean cb = (CommenBean) basicMap.get(epc);
                if (dataList.contains(cb)) {
                    uploadMap.put(epc, cb);
                }
            }
        }
        getUplaodData(); // use as name
        Tools.writeLog(context, "[公贷][借出货架位确认][请求][" + type + "][1入库2出库3借出4归还5移库]\r\n" + JSON.toJSONString(apc) + "\r\n");
        sender(JSON.toJSONString(apc), API_POSITION_CONFIRM,
                UPLOAD_POSITION_RETURN); // call webservice
    }

    public void getUplaodData() {
        String position = null;
        String partsition = null;
        ;
        apc = new PLAPIPositionConfirm();
        acf = new PLAPITaskConfirm();
        positionMap = new HashMap<String, ArrayList<String>>();
        Iterator it = uploadMap.entrySet().iterator();
        ArrayList<PLPositionBean> pblist = new ArrayList<PLPositionBean>();
        ArrayList<PLApplyBean> applyList = new ArrayList<PLApplyBean>();
        while (it.hasNext()) {
            Map.Entry<String, Object> entry = (Map.Entry) it.next();
            Object oj = entry.getKey();
            String epc = oj.toString();
            CommenBean cb = (CommenBean) uploadMap.get(epc);
            // 获取 position对应的epc数组
            if (positionMap.containsKey(cb.getPosition())) {
                ArrayList<String> pawnids = positionMap.get(cb.getPosition());
                pawnids.add(cb.getEpccode());
            } else {
                ArrayList<String> pawnids = new ArrayList<String>();
                pawnids.add(cb.getEpccode());
                if (cb.getPartsition().isEmpty()) {
                    positionMap.put(cb.getPosition(), pawnids);
                } else {
                    positionMap.put(cb.getPosition() + "/" + cb.getPartsition(), pawnids);
                }

            }
            Log.e("货架与实物键值对", JSON.toJSONString(positionMap));
            // 获取上传的对象
            PLApplyBean ab = new PLApplyBean();
            ab.setRfidCode(cb.getEpccode());
//            ab.setTaskId(planid);//任务号ID
            applyList.add(ab);
        }
        // 将position-[epc]对遍历出来组装成固定格式
        Iterator pii = positionMap.entrySet().iterator();
        while (pii.hasNext()) {
            Map.Entry<String, Object> pen = (Map.Entry) pii.next();
            Object pobj = pen.getKey();

            ArrayList<String> pawnids = (ArrayList<String>) positionMap.get(pobj.toString());
            PLPositionBean pb = new PLPositionBean();
            if (pobj.toString().contains("/")) {
                String[] poAndpa = pobj.toString().split("/");
                position = poAndpa[0];
                partsition = poAndpa[1];
            } else {
                position = pobj.toString();
                partsition = "";
            }
            pb.setPartsition(partsition);
            pb.setPosition(position);
            pb.setPawnids(pawnids);
            pblist.add(pb);
        }
        apc.setPositions(pblist);
        apc.setUserId(userid);
        apc.setToken(token);
        apc.setUsername(username);
//		apc.setOptype(type);
//		apc.setOrgid(orgid);
        //
        acf.setApplys(applyList);
        acf.setOpType(type);
        acf.setModuleType(moduleType);
        acf.setUserId(userid);
        acf.setUserName(username);
    }

    public boolean checkSubmit() {
        for (CommenBean cb : dataList) {
            if (!cb.bind) {
                return false;
            }
        }
        return true;
    }

    //更新数据库里标签状态
    private synchronized void updateTagState(String tagValue, int tagState) {//已经扫描
        if (tagState == 1) {//状态是从待处理到已扫描
            dbFactory.updateInputState(tagValue, "1");//状态是从待处理到已扫描
        } else if (tagState == 2) {//状态是从已扫描到已完成,所有为1的状态更新
            SimpleDateFormat formatter = new SimpleDateFormat("yyyy-MM-dd HH:mm");
            Date curDate = new Date(System.currentTimeMillis());//获取当前时间
            String finish_time = formatter.format(curDate);
            String sql = "update input set tab_state='2',finish_time='" + finish_time + "' where tab_state='1'";
            dbFactory.update(sql);
        } else {
            Toast.makeText(this, "传入状态错误!", Toast.LENGTH_LONG).show();
        }
    }

    //上架完成后更新数据库和界面的标签状态
    public void updateDBAndList() {
        SimpleDateFormat formatter = new SimpleDateFormat("yyyy-MM-dd HH:mm");
        Date curDate = new Date(System.currentTimeMillis());//获取当前时间
        String finish_time = formatter.format(curDate);
        for (int i = 0; i < tagsLVNoFinishList.size(); i++) {
            CommenBean pioBean = tagsLVNoFinishList.get(i);
            if ("4".equals(pioBean.getStatus())) {
//				System.out.println("更新数据库的标签:" + pioBean.getTab_no());
                String sql = "update pubInOut set tab_state='1',finish_time='" + finish_time + "' where tab_no='" + pioBean.getEpccode() + "'";
                dbFactory.update(sql);
            }
        }
        //重新从数据库里获得更新过的数据
        getDownDataFromDB();
        //刷新
        tagsLVAdapter = new InDetailAdapter(getApplicationContext(), tagsLVNoFinishList,2);
        tagsLV.setAdapter(tagsLVAdapter);//绑定适配器
        tagsLVAdapter.notifyDataSetChanged();
        //更新扫描到标签的总数
        updateScanTagsSize();
        //更新待处理到标签的总数
        updateUndealTagsSize();
    }

    //更新当前ListView里的标签状态
    public void updateNowListTags(String tagId) {
        if (tagsLVNoFinishList == null) {
            //do nothing
        }
        for (int i = 0; i < tagsLVNoFinishList.size(); i++) {
            CommenBean pioBean = tagsLVNoFinishList.get(i);
            if (tagId.equals(pioBean.getEpccode()) && (!"3".equals(pioBean.getStatus())) && (!"4".equals(pioBean.getStatus()))) {
                Sound.callAlarm(getApplicationContext());//声音提醒
                pioBean.setStatus("3");//改变状态
                //默认选中绑定
                InDetailAdapter.isSelected.put(i, true);
            }
        }
        //刷新
        tagsLVAdapter = new InDetailAdapter(getApplicationContext(), tagsLVNoFinishList,2);
        tagsLV.setAdapter(tagsLVAdapter);//绑定适配器
        tagsLVAdapter.notifyDataSetChanged();
    }

    //对标签排序刷新显示
    public void sortList() {
        if (tagsLVNoFinishList == null) {
            //do nothing
        } else {
            //对tagsLVNoFinishList里面的标签进行排序
            Collections.sort(tagsLVNoFinishList, new Comparator<CommenBean>() {
                @Override
                public int compare(CommenBean arg0, CommenBean arg1) {
                    return arg0.getStatus().compareTo(arg1.getStatus());
                }

            });
            //刷新
            tagsLVAdapter = new InDetailAdapter(getApplicationContext(), tagsLVNoFinishList,2);
            tagsLV.setAdapter(tagsLVAdapter);//绑定适配器
            tagsLVAdapter.notifyDataSetChanged();
        }

    }

    //更新扫描到标签的总数
    public void updateScanTagsSize() {
        if (tagsLVNoFinishList == null) {
            //do nothing
        } else {
            int size = 0;
            for (int i = 0; i < tagsLVNoFinishList.size(); i++) {
                CommenBean pioBean = tagsLVNoFinishList.get(i);
                if ("3".equals(pioBean.getStatus()) || "4".equals(pioBean.getStatus())) {
                    size++;
                }
            }
            String tagsScansize = Integer.toString(size);
            tagsSizeTV.setText(tagsScansize);
        }
    }

    //更新待处理到标签的总数
    public void updateUndealTagsSize() {
        if (tagsLVNoFinishList == null) {
            //do nothing
        } else {
            int size = 0;
            for (int i = 0; i < tagsLVNoFinishList.size(); i++) {
                CommenBean pioBean = tagsLVNoFinishList.get(i);
                if ("0".equals(pioBean.getStatus())) {
                    size++;
                }
            }
            String undealTagsSize = Integer.toString(size);
            unDealTagsSizeTV.setText(undealTagsSize);
        }
    }

    //从数据库读取下载的数据并显示到列表
    public void getDownDataFromDB() {
//        if (TYPE.equals("3")) {//全部归还
//            System.out.println("进入了全部归还下载.....");
//            //未完成的数据
//            String noFinishTagsState = "0";
//            tagsLVNoFinishList = dbFactory.getPubInOutBeans(TYPE, noFinishTagsState, "1");
//            System.out.println("未完成数据个数 = " + tagsLVNoFinishList.size());
//            //已完成的数据
//            String finishTagsState = "1";
//            tagsLVFinishList = dbFactory.getPubInOutBeans(TYPE, finishTagsState, "1");
//        } else if (TYPE.equals("4")) {//入库
//            System.out.println("进入了入库下载.....");
//            //未完成的数据
//            String noFinishTagsState = "0";
//            tagsLVNoFinishList = dbFactory.getPubInOutBeans(TYPE, noFinishTagsState);
//            //已完成的数据
//            String finishTagsState = "1";
//            tagsLVFinishList = dbFactory.getPubInOutBeans(TYPE, finishTagsState);
//        }
////		//未完成的数据
////		String noFinishTagsState="0";
////		tagsLVNoFinishList = dbFactory.getPubInOutBeans(TYPE,noFinishTagsState);
////		//已完成的数据
////		String finishTagsState="1";
////		tagsLVFinishList = dbFactory.getPubInOutBeans(TYPE,finishTagsState);
//        //默认显示未完成的
//        tagsLVAdapter = new InShAdapter(getApplicationContext(), tagsLVNoFinishList);
//        tagsLV.setAdapter(tagsLVAdapter);//绑定适配器
//        tagsLVAdapter.notifyDataSetChanged();
    }

    //下载入库申请单(一进入界面就下载)
    public void downTasks(String type) {
        //2、请求信息xml字符串的构造
//        List<InputDownLoadRequest> requests = new ArrayList<InputDownLoadRequest>();
//        InputDownLoadRequest request = new InputDownLoadRequest();
//        LoginRes = LoginResponseLab.get(getApplicationContext()).getLoginResponse();//登陆信息获取
//        request.setOptype(TYPE);//出入库,此处是入库应为“4”
//        request.setOrgId(LoginRes.getOrgId());//机构号
//        request.setUserId(LoginRes.getUserId());//用户id
//        request.setUsername(LoginRes.getUsername());//用户名
//        requests.add(request);
//        //3、线程参数
//        String xml_request = xmlRequestCreate(requests);//构造好的请求字符串
//        String url = preferences.getString("ipPort", "0").toString();//url="10.14.22.211:80"
//        String requestMethod = "confirmInfoDownLoad";
//        //4、启动线程
//        Log.e("任务请求字符串URL", url);
//        Log.e("任务请求字符串", xml_request);
//        Tools.writeLog(getApplicationContext(), "【入库任务请求】" + xml_request + "\n\n");
//        RequestThread thread = new RequestThread(handler, url, xml_request, requestMethod, DOWNLOAD);
//        exec.execute(thread);//启动线程
        String data = "{\"userName\":\"" + username + "\",\"userId\":\""
                + userid + "\",\"token\":\""
                + token + "\",\"orgId\":\"" + orgId + "\",\"opType\":\""
                + type + "\"}";
        Tools.writeLog(context, "[公贷][借出申请单列表请求][发送][" + type
                + "][1入库2出库3借出4归还5移库]\r\n" + data + "\r\n");
//        Log.e("httpsLog", data);

        //测试
//		testAJ();
//		lam.stopLoading();

        sender(data, "taskDownLoad", DOWNLOAD);
    }

    public void sender(String json, String api, int callback) {
        RequestThreadSix t = new RequestThreadSix("inXml", json,
                "http://com/znwg/server/mobile/MobileService/", api, ip,
                handler, callback);
        t.start();
    }

    //创建访问webservice的请求字符串
    protected String xmlRequestCreate(List<InputDownLoadRequest> requests) {
        String xml_request = "";
        InputParser parser = new InputParser(getApplicationContext(), TYPE);//xml生成和解析
        try {
            xml_request = parser.serialize_down(requests);
        } catch (Exception e) {
            e.printStackTrace();
        }
        return xml_request;
    }

    //解析xml数据持久化到数据库
    private void parseXMLdb(String xml_response) {
        System.out.println("是入库还是全部归还：" + TYPE);
        InputParser parser = new InputParser(getApplicationContext(), TYPE);
        //这个请求暂时没有用   xml_request
        try {
            InputStream is = new ByteArrayInputStream(xml_response.getBytes());
            parser.parse(is);//在这个parse方法里把数据写入数据库
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    //存储绑定的货架位和标签号
    public void saveBindPosAndTags() {
        BindPosTagsBean bindPosAndTags = new BindPosTagsBean();
        String pos = null;
        String par = null;
        String tags = "";
        if (sheclvePosTV.getText().toString().length() == 6 || sheclvePosTV.getText().toString().length() == 7) {
            //隔栏位
//            if (etSpaceBetweenColumns.getText().toString().length() == 2){
            System.out.println("if货架位 ==" + sheclvePosTV.getText());
            System.out.println("if隔栏位 ==" + etSpaceBetweenColumns.getText());
            pos = sheclvePosTV.getText().toString();
            par = etSpaceBetweenColumns.getText().toString();
            poses = poses + pos + "_";
            for (int i = 0; i < tagsLVNoFinishList.size(); i++) {
                CommenBean pioBean = tagsLVNoFinishList.get(i);
                if (InDetailAdapter.isSelected.get(i) && pioBean.getStatus().equals("3")) {//选中了绑定状态
                    System.out.println("标签是否选中绑定 ： " + InDetailAdapter.isSelected.get(i));
                    tags = tags + pioBean.getEpccode() + "_";
                    pioBean.setStatus("4");//已绑定状态
                    pioBean.setPosition(sheclvePosTV.getText().toString());
                    pioBean.setPartsition(etSpaceBetweenColumns.getText().toString());
                    bindEpcMap.put(pioBean.getEpccode(), pioBean.getEpccode());

                    ArrayList<String> arrayList = new ArrayList<String>();
                    arrayList.add(pioBean.getPlanid());//任务号
                    arrayList.add(pioBean.getEpccode());//Epc
                    arrayList.add(sheclvePosTV.getText().toString());//货架位
                    arrayList.add(etSpaceBetweenColumns.getText().toString());//隔栏位
                    bindTaskMap.put(pioBean.getPlanid(), arrayList);
                }
            }
//            }else {
//                System.out.println("else隔栏位 ==" + etSpaceBetweenColumns.getText());
//                Toast.makeText(this, "隔栏位不正确,请输入两位数字的隔栏位!", Toast.LENGTH_LONG).show();
//                return;
//            }
        } else {
            System.out.println("else货架位 ==" + sheclvePosTV.getText());
            Toast.makeText(this, "货架位标签不正确,请先扫描货架位标签!", Toast.LENGTH_LONG).show();
            return;
        }
        if (!tags.equals("")) {
//    		bindPosTags = new ArrayList<BindPosTagsBean>();//实例化
            String tagStr = tags.substring(0, tags.length() - 1);
            System.out.println("绑定货架位、隔栏位和实物标签2 ： " + tagStr);
            String[] tagsList = tagStr.split("_");
            bindPosAndTags.setPos(pos);
            bindPosAndTags.setPartsition(par);
            bindPosAndTags.setTag_nos(tagsList);
            bindPosTags.add(bindPosAndTags);
            //刷新
            tagsLVAdapter = new InDetailAdapter(getApplicationContext(), tagsLVNoFinishList,2);
            tagsLV.setAdapter(tagsLVAdapter);//绑定适配器
            tagsLVAdapter.notifyDataSetChanged();
            //清除货架位标签号
            sheclvePosTV.setText("");
            etSpaceBetweenColumns.setText("");
        } else {
            Toast.makeText(this, "没有可以绑定的数据,请选择要绑定的数据!", Toast.LENGTH_LONG).show();
        }
    }

    //解析返回的retvalue值
    public String retParser(String retStr) throws Exception {
        System.out.println("retParser = " + retStr);
        String returnStr = retvalueParser.parse(retStr);
        Log.e("retParse", returnStr);
        return returnStr;
    }

    //上架的位置和标签字符串的生成
    public String shelveStrCreate() throws Exception {
        ShelveParser shelveParser = new ShelveParser();  //创建ShelveParser实例

        for (BindPosTagsBean testBean : bindPosTags) {
            System.out.println("货架位 = " + testBean.getPos() + "---" + "隔栏位 = " + testBean.getPartsition() + "---" + testBean.getTag_nos().toString());
        }
        return shelveParser.serialize(bindPosTags, "1", LoginRes);
    }

    //retvalue返回参数分析
    private boolean RetConfirm(String retVaule) {
        if (retVaule.equals("000")) {
            Toast.makeText(getApplicationContext(), "操作成功", Toast.LENGTH_LONG).show();
            return true;
        } else if (retVaule.equals("100")) {
            Toast.makeText(getApplicationContext(), "UM登陆验证失败!", Toast.LENGTH_LONG).show();
            return false;
        } else if (retVaule.equals("101")) {
            Toast.makeText(getApplicationContext(), "物管系统用户不存在!", Toast.LENGTH_LONG).show();
            return false;
        } else if (retVaule.equals("102")) {
            Toast.makeText(getApplicationContext(), "应用系统错误!", Toast.LENGTH_LONG).show();
            return false;
        } else if (retVaule.equals("103")) {
            Toast.makeText(getApplicationContext(), "请求文件格式错误!", Toast.LENGTH_LONG).show();
            return false;
        } else if (retVaule.equals("104")) {
            Toast.makeText(getApplicationContext(), "请求数据异常!", Toast.LENGTH_LONG).show();
            return false;
        } else if (retVaule.equals("105")) {
            Toast.makeText(getApplicationContext(), "找不到记录!", Toast.LENGTH_LONG).show();
            return false;
        } else if (retVaule.equals("106")) {
            Toast.makeText(getApplicationContext(), "货架位确认是货架位信息不存在!", Toast.LENGTH_LONG).show();
            return false;
        } else if (retVaule.equals("107")) {
            Toast.makeText(getApplicationContext(), "货架位确认时,押品原货架位不能为空!", Toast.LENGTH_LONG).show();
            return false;
        } else if (retVaule.equals("108")) {
            Toast.makeText(getApplicationContext(), "历史数据押品上架，押品原货架位必须为空!", Toast.LENGTH_LONG).show();
            return false;
        } else {
            Toast.makeText(getApplicationContext(), "未知错误", Toast.LENGTH_LONG).show();
            return false;
        }

    }

    //错误窗口
    public void ErrorWindow(String info) {
        Intent in = new Intent(PLJCActivity.this, Alert.class);
        in.putExtra("info", info);
        startActivity(in);
    }

    //明细显示
    public void showDetailDialog(View myview, CommenBean commenBean, String tag_id) {
        CommenBean commenbean = commenBean;
        WindowManager manager = getWindowManager();
        Display display = manager.getDefaultDisplay();
        int width = display.getWidth();
        int height = display.getHeight();
        TextView tagid = (TextView) myview.findViewById(R.id.tag_id);
        TextView typeClasses3 = (TextView) myview.findViewById(R.id.typeClasses3);
        TextView position = (TextView) myview.findViewById(R.id.location);
        TextView create_date = (TextView) myview.findViewById(R.id.input_time);
        TextView touser = (TextView) myview.findViewById(R.id.touser);
        TextView TvProveNum = (TextView) myview.findViewById(R.id.TvProveNum);
        TextView TvProveNo = (TextView) myview.findViewById(R.id.TvProveNo);
        TextView TvYPSN = (TextView) myview.findViewById(R.id.TvYPSN);
        TextView TvcloseBagId = (TextView) myview.findViewById(R.id.TvcloseBagId);
        TextView TvproveType = (TextView) myview.findViewById(R.id.TvproveType);
        TextView TvownerName = (TextView) myview.findViewById(R.id.TvownerName);
        TextView tvOwnerNameTitle = (TextView)myview.findViewById(R.id.tv_owner_name_title);
        if (moduleType.equals("2") || moduleType.equals("3")){
            tvOwnerNameTitle.setText("权属人");
        }
        TextView czinfo = (TextView) myview.findViewById(R.id.czinfo);
        tagid.setText(tag_id);
//        typeClasses3.setText(infobean.getLevel3type());
//        if (infobean.getPosition().equals("null")) {
//            position.setText("");
//        } else {
//            position.setText(infobean.getPosition());
//        }
//
//        create_date.setText(infobean.getCredate());
        touser.setText(commenbean.getBorrower());
        TvProveNum.setText(commenbean.getProveNum());
        TvProveNo.setText(commenbean.getProveNo());
        TvYPSN.setText(commenbean.getFileno());
        TvcloseBagId.setText(commenbean.getCloseBagId());
        TvproveType.setText(commenbean.getProveType());
        TvownerName.setText(commenbean.getOwnerName());
//        czinfo.setText(infobean.getCzinfo());
//        Log.e("czinfo", infobean.getCzinfo());

        alert = new AlertDialog.Builder(PLJCActivity.this).create();
        alert.show();

        alert.getWindow().setLayout(9 * width / 10, 4 * height / 5);
        LinearLayout.LayoutParams p = new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                LinearLayout.LayoutParams.WRAP_CONTENT
        );

        alert.getWindow().addContentView(myview, p);
    }

    //监听硬件返回按钮
    @Override
    public void onBackPressed() {
//		this.finish();
        checkExit();
    }

    //扫描初始化
    private void initRfid() {
//		rfid = RfidClient.getInstance(this);
//		scan=new ScanBase(getApplicationContext(), rfid, handler);
    }

//	private void initReader() {
//		reader = new RfidReader(getApplicationContext(),handler,28,10);
//	}

    public void checkExit() {
        if (shelveFlag || tagFlag) {
            Toast.makeText(getApplicationContext(), "正在扫描，不能退出",
                    Toast.LENGTH_SHORT).show();
            return;
        }

        if (em.pressTwiceBackToExit(sps, context)) {
            if (reader != null){
                reader.closeDevice();
                reader.powerDown();
            }
            finish();
        }
    }

    //	public void checkExit() {
//		// TODO Auto-generated method stub
//		// TODO Auto-generated method stub
//		if(InventoryUtil.isLoadingShowing(ANIMATION_loadingCon,ANIMATION_loadingAnimation,
//				ANIMATION_loadingView)||shelveFlag||tagFlag){
////			Toast.makeText(getApplicationContext(), INFO_wait, Toast.LENGTH_SHORT).show();
//			if(shelveFlag||tagFlag){
//				Toast.makeText(getApplicationContext(), INFO_scanning_cannot_back, Toast.LENGTH_SHORT).show();
//			}else{
//				Toast.makeText(getApplicationContext(), INFO_wait, Toast.LENGTH_SHORT).show();
//			}
//		}else{
//			InventoryUtil.startLoadingAnimate(ANIMATION_loadingCon,ANIMATION_loadingAnimation,
//					ANIMATION_loadingView,ANIMATION_loadingInfo,INFO_exitting);
//			new Thread(){
//
//				@Override
//				public void run() {
//					// TODO Auto-generated method stub
//					super.run();
//					if(reader!=null){
//						reader.closeDevice();
//						reader.powerDown();
//					}else{
//						handler.sendEmptyMessage(EXIT);
//						return;
//					}
//					int counter =1;
//					while(!Thread.currentThread().isInterrupted()&&(0!=counter)){
//						try {
//							Thread.sleep(500);
//							counter--;
//						} catch (InterruptedException e) {
//							// TODO Auto-generated catch block
//							e.printStackTrace();
//						}						
//					}
//					handler.sendEmptyMessage(EXIT);
//				}
//				
//			}.start();
//			
//		}
//	}
    private boolean isFinish = false;

    //恢复
    @Override
    protected void onResume() {
        super.onResume();
        if (!isFinish) {
            initData();
//            downTasks(type);
            new Thread(){
                @Override
                public void run() {
                    super.run();
                    reader = new RfidReader(getApplicationContext(), handler, 28, 10);
//                    download(type,moduleType,businessType);
                }
            }.start();

//			new Thread(){
//				@Override
//				public void run() {
//					super.run();
//					reader.openDevice();
//					reader.powerOn();
//				}
//			}.start();
            isFinish = true;
        }
//        handler.sendEmptyMessage(DOWNLOAD_SIGNAL);
    }

    //暂停
    @Override
    protected void onPause() {
        super.onPause();
//		if (rfid != null) {
//			rfid.closeDevice();
//			rfid.stopBindService();
//		}
    }

    //销毁
    @Override
    protected void onDestroy() {
        close();
        super.onDestroy();
//		if (rfid != null) {
//			rfid.closeDevice();
//			rfid.stopBindService();
//		}
    }

    @Override
    public void getBarcode(String barcode) {
        String temp = barcode.substring(0, 1);
        if (SHELVEFALG.equals(temp)) {//读到的标签是以	SHELVEFALG 开头
            if (barcode.length() >= 7) {
                Sound.callAlarm(getApplicationContext());//声音提醒
                //1、截取标签前6位得到实物标签
//                String posId = barcode.substring(1, 7);//货架位标签截取六位
                //2、把货架位标签显示在sheclvePosTV上面
                sheclvePosTV.setText(barcode.replace("F", "").trim());
            } else {
                Toast.makeText(PLJCActivity.this, "货架位标签出错!", Toast.LENGTH_LONG).show();
            }
        } else {
            //do nothing
        }
        stop();
    }


    public class InitTask extends AsyncTask<String, Integer, Boolean> {
//        ProgressDialog mypDialog;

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
//            mypDialog.cancel();
        }

        @Override
        protected void onPreExecute() {
            // TODO Auto-generated method stub
            super.onPreExecute();
//            mypDialog = new ProgressDialog(PLJCActivity.this);
//            mypDialog.setProgressStyle(ProgressDialog.STYLE_SPINNER);
//            mypDialog.setMessage("加载中...");
//            mypDialog.setCanceledOnTouchOutside(false);
//            mypDialog.setCancelable(false);
//            mypDialog.show();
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