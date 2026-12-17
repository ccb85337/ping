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
import com.ciric.util.RfidReader;
import com.ciric.util.Tools;
import com.szcatic.common.ExitManager;
import com.szcatic.common.LoadingAnimationManager;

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
import android.view.View.OnClickListener;
import android.widget.AdapterView;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ListView;
import android.widget.RelativeLayout;
import android.widget.TextView;
import android.widget.Toast;

public class PLInDetailActivity extends BaseActivity implements OnClickListener {
    // loading animate:background
    private RelativeLayout layout;
    // loading animate:drawable
    private AnimationDrawable animater;
    // loading animate:view
    private View view;
    // loading animate:textview
    private TextView textView;
    // rfidreader
    private RfidReader reader;
    // read flag
    private static final int RFID = 0x02;
    private static final int EXIT = 0x0201;
    // handler flag
    private static final int LOADDATAALL = 0x324;
    private static final int LOADDATAREADY = 0x323;
    private static final int DOWNLOAD_RETURN = 0x322;
    private static final int DOWNLOAD_SIGNAL = 0x321;
    private static final int UPLOAD_POSITION_RETURN = 0x411;
    private static final int UPLOAD_TASK_RETURN = 0x412;
    private static final int UPDATE_UI = 0x332;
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
    private String businessType;
    private String planid;
    private String epcCode;
    // view
    private TextView TvTitle;
    private Button BtnBack;
    private Button BtnScan;
    private Button BtnBindPosi;
    private Button BtnSubmit;
    private Button BtnRefresh;
    private EditText EtPosition;
    private EditText EtPartsition;
    private TextView TvScanedNumber;
    private TextView TvUnHandlerNumber;
    private TextView TvBindNumber;
    private TextView TvPlanId;
    // boolean
    private boolean isScanning = false;
    // maps
    private Map<String, String> scanMap = new HashMap<String, String>();
    private Map<String, CommenBean> basicMap = new HashMap<String, CommenBean>();
    private ArrayList<CommenBean> dataList = new ArrayList<CommenBean>();
    private Map<String, String> bindEpcMap = new HashMap<String, String>();
    private Map<String, String> planidMap = new HashMap<String, String>();
    private Map<String, CommenBean> matchMap = new HashMap<String, CommenBean>();
    private Map<String, CommenBean> uploadMap = new HashMap<String, CommenBean>();
    private Map<String, ArrayList<String>> positionMap = new HashMap<String, ArrayList<String>>();
    // Adapter
    private PLAddInAdapter myAdapter;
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
//	private static String API_INOUTTASK_DOWNLOAD = "taskDownLoad";
    private static String API_POSITION_CONFIRM = "storeBinding";
    private static String API_INOUTTASK_UPLOAD = "taskUpLoad";
    private static String API_TASKDETAIL_DOWNLOAD = "taskDetilDownLoad";
    private static String API_QUERY_TICKET_INFO_BY_RFID_CODE = "queryTicketInfoByRFIDCode";
    //
    private PLAPITaskConfirm acf = new PLAPITaskConfirm();
    private PLAPIPositionConfirm apc = new PLAPIPositionConfirm();
    private Handler handler = new Handler() {
        @Override
        public void handleMessage(Message msg) {
            super.handleMessage(msg);
            switch (msg.what) {
                case RFID:
                    String data = (String) msg.obj;
                    Log.e("value", data);
                    String value = "";
                    String[] datas = data.split("--BB--");
                    if (datas != null && datas.length == 3) {
                        value = datas[1];
                    } else {
                        value = data;
                    }
                    Log.e("Tag", "6-----  " + value);
                    if (isScanning)// && (value.length() == 20)
                    {
                        if (value.indexOf("F") == 0) {
                            EtPosition.setText(value.substring(1, 7));
                        } else {
                            String epc = "";
                            if (value.length() == 24) {
                                if (moduleType.equals("2") || moduleType.equals("3")) {
                                    epc = value.substring(3, 24);
                                } else {
                                    epc = value.substring(4, 24);
                                }
                            } else {
                                epc = value;
                            }
                            scanMap.put(epc, epc);
                            onDataUpdate();
                            showNumbers();
                            CommenSort.sortByScanStatus(context, myList, myAdapter,
                                    dataList, true);
                            refreshListView(dataList);
                        }
                    }
                    break;
                case EXIT:
                    lam.stopLoading();
                    // em.exit0();
                    finish();
                    break;
                case DOWNLOAD_SIGNAL: // loading animation start
                    if (!lam.isLoadingShowing()) {
                        lam.startLoading("load data,please wait!");
                    }
                    download(type, moduleType);
                    break;
                case DOWNLOAD_RETURN: // loading animation stop
                    if (lam.isLoadingShowing()) {
                        lam.stopLoading();
                    }
                    if (msg.obj != null) {
//					Log.e("httpsLog",(String)msg.obj);
                        Tools.writeLog(context, "[公贷][入库任务请求][返回][" + type + "][1入库2出库3借出4归还5移库]\r\n" + (String) msg.obj + "\r\n");
                    }
                    if (msg.arg1 != -1 && msg.arg1 != -2) {
                        analyzeJson((String) msg.obj, epcCode);
                    }
                    // -- this branch for test,delete it when released version
                    else {
                        if (msg.arg1 == -2) {
                            Toast.makeText(context, "三十分钟内未操作，操作超时", Toast.LENGTH_SHORT).show();
                            Intent intent = new Intent(PLInDetailActivity.this, LoginActivity.class);
                            startActivity(intent);
                            ActivityManager.getInstance().finishActivitys();
                        } else {
                            Toast.makeText(context, (String) msg.obj, Toast.LENGTH_SHORT).show();
                            if (msg.obj.toString().contains("30分钟内未操作")) {
                                Intent intent = new Intent(PLInDetailActivity.this, LoginActivity.class);
                                startActivity(intent);
                                ActivityManager.getInstance().finishActivitys();
                            }
                            Log.i("12111", (String) msg.obj + msg.arg1);
//						Intent intent = new Intent(PLInDetailActivity.this, LoginActivity.class);
//						startActivity(intent);
//						ActivityManager.getInstance().finishActivitys();
                        }

//					testAJ();
                    }
                    break;
                case LOADDATAREADY: // get data
                    basicMap = msg.obj != null ? (Map<String, CommenBean>) msg.obj
                            : null;
                    handler.sendEmptyMessage(LOADDATAALL);
                    break;
                case LOADDATAALL: // show all original data
                    clearCache();
                    onDataInit();
                    showNumbers();
                    break;
                case UPLOAD_POSITION_RETURN: //
                    if (lam.isLoadingShowing()) {
                        lam.stopLoading();
                    }
                    if (msg.obj != null) {
                        Tools.writeLog(context, "[公贷][入库货架位确认][返回][" + type + "][1入库2出库3借出4归还5移库]\r\n" + (String) msg.obj + "\r\n");
                    }
                    if (ifServerReturnOK((msg.arg1 > -1 && msg.obj != null) ? (String) msg.obj : null)) {
                        Log.e("入库确认请求", JSON.toJSONString(acf));
                        Tools.writeLog(context, "[公贷][入库确认上传][请求][" + type + "][1入库2出库3借出4归还5移库]\r\n" + JSON.toJSONString(acf) + "\r\n");
                        sender(JSON.toJSONString(acf), API_INOUTTASK_UPLOAD,
                                UPLOAD_TASK_RETURN);
                        lam.startLoading("加载数据中");
                    } else {
                        Toast.makeText(context, "数据提交：货架位校验失败！", Toast.LENGTH_LONG).show();
                    }
                    break;
                case UPLOAD_TASK_RETURN: //
                    if (lam.isLoadingShowing()) {
                        lam.stopLoading();
                    }
                    if (msg.obj != null) {
                        Log.e("入库确认返回", (String) msg.obj);
                        Tools.writeLog(context, "[公贷][入库确认上传][返回][" + type + "][1入库2出库3借出4归还5移库]\r\n" + (String) msg.obj + "\r\n");
                    }
                    if (ifServerReturnOK((msg.arg1 > -1 && msg.obj != null) ? (String) msg.obj : null)) {
//					handler.sendEmptyMessage(DOWNLOAD_SIGNAL);
                        lam.startLoading("返回中，请稍等~");
                        em.closeReaderBeforeExit();
                        Toast.makeText(context, "数据提交：入库确认成功！", Toast.LENGTH_LONG).show();
                    } else {
                        Toast.makeText(context, "数据提交：入库确认失败！", Toast.LENGTH_LONG).show();
                    }
                    break;
                case UPDATE_UI:
                    break;
            }
        }
    };

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_publicloan_indetail);
        type = getIntent().getStringExtra("type");
        moduleType = getIntent().getStringExtra("moduleType");
        businessType = getIntent().getStringExtra("businessType");
        planid = getIntent().getStringExtra("planid");
        epcCode = getIntent().getStringExtra("epcCode");
        initReader();
        initLoadinAnimte();
        initView();
        initData();
        handler.sendEmptyMessage(DOWNLOAD_SIGNAL);
    }

    @Override
    protected void onStop() {
        super.onStop();
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        if (reader != null) {
            reader.closeDevice();
        }
    }

    @Override
    protected void onResume() {
        super.onResume();
        new Thread() {
            @Override
            public void run() {
                // TODO Auto-generated method stub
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
        view = (View) findViewById(R.id.directsend_loading_view);
        animater = (AnimationDrawable) view.getBackground();
        textView = (TextView) findViewById(R.id.msg);
    }

    public void initView() {
        TvTitle = (TextView) findViewById(R.id.inputTitle);
        TvScanedNumber = (TextView) findViewById(R.id.TvScaned);
        TvUnHandlerNumber = (TextView) findViewById(R.id.TvUnhandle);
        TvBindNumber = (TextView) findViewById(R.id.TvBinded);
        TvPlanId = (TextView) findViewById(R.id.TvPlanId);
        EtPosition = (EditText) findViewById(R.id.EtPosition);
        EtPartsition = (EditText) findViewById(R.id.et_partsition);
        BtnBack = (Button) findViewById(R.id.BtnBack);
        BtnScan = (Button) findViewById(R.id.BtnScan);
        BtnSubmit = (Button) findViewById(R.id.BtnSubmit);
        BtnBindPosi = (Button) findViewById(R.id.BtnBindPosition);
        BtnRefresh = (Button) findViewById(R.id.BtnRefresh);

        TvScanedNumber.setOnClickListener(this);
        TvUnHandlerNumber.setOnClickListener(this);
        EtPosition.setOnClickListener(this);
        BtnBack.setOnClickListener(this);
        BtnScan.setOnClickListener(this);
        BtnSubmit.setOnClickListener(this);
        BtnBindPosi.setOnClickListener(this);
        BtnRefresh.setOnClickListener(this);

        myList = (ListView) findViewById(R.id.LvLoan);
        myList.setOnItemClickListener(new AdapterView.OnItemClickListener() {
            public void onItemClick(AdapterView<?> parent, View view,
                                    final int position, long id) {
                // set select flag
                if (dataList.size() > 0) {
                    CommenBean cb = dataList.get(position);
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
        sp = getSharedPreferences("var", Context.MODE_PRIVATE);
        em = new ExitManager(context, reader, handler, EXIT);
        lam = new LoadingAnimationManager(layout, animater, view, textView);
        sp = getSharedPreferences("mySetting", Context.MODE_PRIVATE);
        myAdapter = new PLAddInAdapter(context, dataList, moduleType);
        myList.setAdapter(myAdapter);
        myAdapter.notifyDataSetChanged();
        LoginResponse login = LoginResponseLab.get(getApplicationContext())
                .getLoginResponse();
        orgId = login.getOrgId();
        userid = login.getUserId();
        token = login.getToken();
        username = login.getUsername();
        ip = sp.getString("ipPort", "0").toString();
        TvTitle.setText(TitleManager.getTitleNames(type));
        TvPlanId.setText(planid);
    }

    @Override
    public boolean onKeyDown(int keyCode, KeyEvent event) {
        if (keyCode == KeyEvent.KEYCODE_BACK) {
            // KEY_BACK
            checkExit();
            return true;
        } else if (keyCode == 131) {
            // Key F1 scan position
            onButtonPressed(R.id.BtnScan);
        } else if (keyCode == 132) {
            // Key F2 scan obj
            onButtonPressed(R.id.BtnScan);
        }
        return false;
    }

    public void onClick(View v) {
        switch (v.getId()) {
            case R.id.BtnScan:
                onButtonPressed(R.id.BtnScan);
                break;
            case R.id.BtnBindPosition:
                onButtonPressed(R.id.BtnBindPosition);
                break;
            case R.id.BtnSubmit:
                onButtonPressed(R.id.BtnSubmit);
                break;
            case R.id.BtnBack:
                onButtonPressed(R.id.BtnBack);
                break;
            case R.id.BtnRefresh:
                onButtonPressed(R.id.BtnRefresh);
                break;
        }
    }

    public void onButtonPressed(int btnId) {
        switch (btnId) {
            case R.id.BtnScan:
                // switchPanel(LLProcessPanel,LLUnHandlePanel);
                if (!isScanning) {
                    // start scan
                    reader.startRead();
                    setButton(BtnScan, true, "停止");
                    setButton(BtnBindPosi, false, null);
                    setButton(BtnSubmit, false, null);
                    setButton(BtnRefresh, false, null);
                    isScanning = true;
                } else {
                    // stop scan
                    reader.stopRead();
                    setButton(BtnScan, true, "扫描");
                    setButton(BtnBindPosi, true, null);
                    setButton(BtnSubmit, true, null);
                    setButton(BtnRefresh, true, null);
                    isScanning = false;
                }
                break;
            case R.id.BtnBindPosition:
                onBind();
                showNumbers();
                break;
            case R.id.BtnSubmit:
                if (checkSubmit()) {
                    if (!lam.isLoadingShowing()) {
                        lam.startLoading("数据上传中");
                    }
                    onSubmitClick();
                } else {
                    Toast.makeText(context, "请绑定全部实物", Toast.LENGTH_SHORT).show();
                }

                break;
            case R.id.BtnBack:
                checkExit();
                break;
            case R.id.BtnRefresh:
                handler.sendEmptyMessage(DOWNLOAD_SIGNAL);
                break;
        }
    }

    // When exit you should call this method to check.
    // if not scanning,this method will stop the reader and exit.
    public void checkExit() {
        if (isScanning) {
            Toast.makeText(getApplicationContext(), "扫描中不能退出",
                    Toast.LENGTH_SHORT).show();
            return;
        }
        if (lam.isLoadingShowing()) {
            Toast.makeText(getApplicationContext(), "请稍候!", Toast.LENGTH_SHORT)
                    .show();
        }
        if (em.pressTwiceBackToExit(sp, context)) {
            lam.startLoading("请稍候...");
            em.closeReaderBeforeExit();
        }
    }

    // Set button visibility and text.
    public void setButton(Button btn, boolean enable, String text) {
        btn.setEnabled(enable);
        if (text != null) {
            btn.setText(text);
        }
    }

    public void onDataInit() {
        dataList = new ArrayList<CommenBean>();
        Iterator it = basicMap.entrySet().iterator();
        while (it.hasNext()) {
            Map.Entry<String, Object> entry = (Map.Entry) it.next();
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
        Iterator it = scanMap.entrySet().iterator();
        while (it.hasNext()) {
            Map.Entry<String, Object> entry = (Map.Entry) it.next();
            Object oj = entry.getKey();
//			String s = null;
//			Object oj = "079820230227000003";
//			if (oj.toString().length() < 24){
//				s = String.format("%06d", oj.toString());
//			}
            if (basicMap.containsKey(oj)) {
                CommenBean cb = (CommenBean) basicMap.get(oj);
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
        bindEpcMap.clear();
        planidMap.clear();
        matchMap.clear();
    }

    public void showNumbers() {
        TvUnHandlerNumber.setText(dataList != null && matchMap != null
                && bindEpcMap != null ? String.valueOf(dataList.size()
                - matchMap.size() - bindEpcMap.size()) : "0");
        TvScanedNumber.setText(matchMap != null ? String.valueOf(matchMap
                .size()) : "0");
        TvBindNumber.setText(bindEpcMap != null ? String.valueOf(bindEpcMap
                .size()) : "0");
    }

    public void onBind() {
        // Can not save empty data
        if (dataList == null || dataList.size() == 0)
            return;
        String position = EtPosition.getText().toString();
        String partsition = EtPartsition.getText().toString();
        for (int i = 0; i < dataList.size(); i++) {
            CommenBean bean = dataList.get(i);
            String epc = bean.getEpccode();
            if (bean.isSelect() && bean.isScaned() && !bean.isBind()) {
                //(epc.length() == 24) &&
                if ((position.length() == 6) || (position.length() == 7)) {
                    if (!bindEpcMap.containsKey(epc)) {
                        bean.setPosition(position);
                        bean.setPartsition(partsition);
                        bean.setBind(true);
                        bean.setStatus("已绑定");
                        bindEpcMap.put(epc, epc);
                        planidMap.put(bean.getPlanid(), bean.getPlanid());
                        // when epc is ok
                        if (matchMap.containsKey(epc)) {
                            matchMap.remove(epc);
                        }
                    } else {
                        Toast.makeText(context, "不允许重复绑定", Toast.LENGTH_SHORT)
                                .show();
                    }
                } else {
                    Toast.makeText(context, "绑定失败", Toast.LENGTH_SHORT).show();
                }
            }
        }
        refreshListView(dataList);
        CommenSort.sortByBindStatus(context, myList, myAdapter, dataList, true);
    }

    public boolean checkSubmit() {
        for (CommenBean cb : dataList) {
            if (!cb.bind) {
                return false;
            }
        }
        return true;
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
        Tools.writeLog(context, "[公贷][入库货架位确认][请求][" + type + "][1入库2出库3借出4归还5移库]\r\n" + JSON.toJSONString(apc) + "\r\n");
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
            ab.setTaskId(planid);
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
        apc.setModuleType(moduleType);
        apc.setBusinessType(businessType);
//		apc.setOptype(type);
//		apc.setOrgid(orgid);
        //
        acf.setApplys(applyList);
        acf.setOpType(type);
        acf.setModuleType(moduleType);
        acf.setBusinessType(businessType);
        acf.setUserId(userid);
        acf.setToken(token);
        acf.setUserName(username);
    }

    public void sender(String json, String api, int callback) {
        RequestThreadSix t = new RequestThreadSix("inXml", json,
                "http://com/znwg/server/mobile/MobileService/", api, ip,
                handler, callback);
        t.start();
    }

    public void download(String type, String moduleType) {
//		{"rfidCode":"09002306060000000001","userId":"zhenglirong048","userName":"郑丽容"}

//		String data = "{\"userName\":\"" + username + "\",\"userId\":\""
//				+ userid + "\",\"orgId\":\"" + orgId + "\",\"opType\":\""
//				+ type + "\","+"\"taskId\":\""+planid+"\"}";

        String data = "{\"userName\":\"" + username + "\",\"userId\":\""
                + userid + "\",\"token\":\"" + token + "\",\"opType\":\"" + type + "\",\"moduleType\":\"" + moduleType + "\",\"rfidCode\":\"" + epcCode + "\"}";

        Tools.writeLog(context, "[公贷][入库下载请求][" + type + "][1入库2出库3借出4归还5移库]\r\n" + data + "\r\n");
        Log.e("入库下载请求", data);

        //测试
//		lam.stopLoading();
//		testAJ();
        Log.e("httpsLog", data);
        sender(data, API_QUERY_TICKET_INFO_BY_RFID_CODE, DOWNLOAD_RETURN);
    }

    public void analyzeJson(String json, String epcCode) {
        if (null != json) {
            PLJsonFactory pjf = new PLJsonFactory(context, handler,
                    LOADDATAREADY);
            pjf.callBack_getAddInTask(json, epcCode);
        }
    }

    public void testAJ() {
        Log.e("json", "null");
        InputStream inputStream = getResources().openRawResource(
                R.raw.publicloan_in);
        String tJson = InventoryUtil.getStringGBK(inputStream);
        Log.e("data", tJson);
        PLJsonFactory pjf = new PLJsonFactory(context, handler, LOADDATAREADY);
        pjf.callBack_getAddInTask(tJson, epcCode);
    }

    public void refreshListView(ArrayList<CommenBean> list) {
        myAdapter = new PLAddInAdapter(context, list, moduleType);
        myList.setAdapter(myAdapter);
        myAdapter.notifyDataSetChanged();
    }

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
}
