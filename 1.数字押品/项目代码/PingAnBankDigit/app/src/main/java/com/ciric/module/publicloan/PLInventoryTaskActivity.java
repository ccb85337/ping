/**
 *
 */
package com.ciric.module.publicloan;

import java.io.InputStream;
import java.util.ArrayList;

import zutil.android.Messager;

import android.app.Activity;
import android.content.Intent;
import android.database.DataSetObserver;
import android.graphics.drawable.AnimationDrawable;
import android.os.Bundle;
import android.os.Handler;
import android.os.Message;
import android.util.Log;
import android.view.KeyEvent;
import android.view.View;
import android.view.View.OnClickListener;
import android.widget.AdapterView;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.LinearLayout;
import android.widget.ListView;
import android.widget.RelativeLayout;
import android.widget.Spinner;
import android.widget.TextView;
import android.widget.Toast;

import com.alibaba.fastjson.JSON;
import com.ciric.activity.ActivityCommen;
import com.ciric.activity.BaseActivity;
import com.ciric.activity.LoginActivity;
import com.ciric.activity.PLBatchTaskListActivity;
import com.ciric.activity.PhotoActivity;
import com.ciric.activity.R;
import com.ciric.bean.CheckPlanTaskBean;
import com.ciric.bean.LoginResponse;
import com.ciric.bean.LoginResponseLab;
import com.ciric.thread.RequestThreadSix;
import com.ciric.util.ActivityManager;
import com.ciric.util.CommonUtil;
import com.ciric.util.InventoryUtil;
import com.ciric.util.IpMacManager;
import com.ciric.util.StaticUtil;
import com.ciric.util.Tools;

/**
 * <p>@author tangjn</p>
 * <p>@date 2017-6-19</p>
 */
public class PLInventoryTaskActivity extends BaseActivity implements OnClickListener {
    /**
     * when download thread return
     */
    static final int DOWNLOAD_RETURN = 0x4350;
    /***
     * when write the download data to database return
     */
    static final int WRITEDATATODB_RETURN = 0x4351;
    /**
     * when get data from database return
     */
    static final int GETDATAFROMDB_RETURN = 0x4353;
    /**
     * when compare data thread  return
     */
    static final int COMPARESCANDATA_RETURN = 0x4354;
    /**
     * when upload thread return
     */
    static final int UPLOAD_RETURN = 0x4355;
    /**
     * when receive update command
     */
    static final int UPDATE_UI = 0x4356;
    /**
     * return button
     */
    private Button BtnBack;
    /**
     * title
     */
    private TextView TvInfo;
    /**
     * inventory task listview
     */
    private ListView LvList;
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
    /**
     * inventory type,such as "个贷"、"账户资料"
     */
    private String type;
    private String moduleType;
    /**
     * the download data from server
     */
    private String download_data = null;
    /**
     * database factory
     */
    private PLDBFactory dbfactory;
    /**
     * task list
     */
    private ArrayList<CheckPlanTaskBean> task_list = new ArrayList<CheckPlanTaskBean>();
    /**
     * list view adapter
     */
    private PLInventoryTaskAdapter checkSelectAdapter;
    private int count = 0;

    private LinearLayout llBusinessType;
    private String[] businessTypeData;
    private String businessType;
    private Spinner spBusinessType;
    private Button checkBtn;//查询按钮

    private Handler handler = new Handler() {
        @Override
        public void handleMessage(Message msg) {
            // TODO Auto-generated method stub
            super.handleMessage(msg);
            /**
             * When download thread get data from server , it will send the data to main thread via Message.
             * Main thread will handler it on it's Handler.
             */
            if (msg.what == DOWNLOAD_RETURN) {
//				Toast.makeText(getApplicationContext(), msg.obj.toString(),Toast.LENGTH_SHORT).show();
                int state = msg.arg1;
                String ret = msg.obj.toString();
                Log.e("state", String.valueOf(state));
                Log.e("ret", ret);
                Tools.writeLog(getApplicationContext(), "票据盘点任务下载:" + ret);
                /**
                 * When arg1==-1 ,it means some exception happened,download thread return error.
                 * You should stop the loading animation in this case
                 */
                if (state == -1) {
//					/**
//					* NOTE:this use in real action
//					*/
//					//Toast.makeText(getApplicationContext(), ret, Toast.LENGTH_SHORT).show();
//					//startLoadingAnimate(ANIMATION_loadingCon,ANIMATION_loadingAnimation,ANIMATION_loadingView);
//					/**
//					* NOTE:this just use to test,you should delete it when you release a version
//					* ATTENTION!
//					* 			ATTENTION!
//					* 					ATTENTION!			
//					* 							ATTENTION!
//					* 									ATTENTION!
//					* 											ATTENTION!
//					* 													ATTENTION!
//					*/


                    //202333
//					InputStream inputStream = getResources().openRawResource(R.raw.inventory_publicloan);
//					String test_xml = InventoryUtil.getStringGBK(inputStream);
//					download_data = test_xml;
//					try {
//						writeDataToDatabase();
//					} catch (Exception e) {
//						// TODO Auto-generated catch block
//						e.printStackTrace();
//						handler.sendEmptyMessage(UPDATE_UI);
//					}
//
//					Toast.makeText(getApplicationContext(), ret, Toast.LENGTH_SHORT).show();
//					handler.sendEmptyMessage(WRITEDATATODB_RETURN);

                    if (msg.obj.toString().contains("任务不存在或者任务未发布或者任务已下载")){
                        Toast.makeText(PLInventoryTaskActivity.this, (String) msg.obj, Toast.LENGTH_SHORT).show();
                        InventoryUtil.stopLoadingAnimate(ANIMATION_loadingCon, ANIMATION_loadingAnimation,
                                ANIMATION_loadingView);
                    }else {
                        Toast.makeText(PLInventoryTaskActivity.this, (String) msg.obj, Toast.LENGTH_SHORT).show();
                        InventoryUtil.stopLoadingAnimate(ANIMATION_loadingCon, ANIMATION_loadingAnimation,
                                ANIMATION_loadingView);
                        Intent intent = new Intent(PLInventoryTaskActivity.this, LoginActivity.class);
                        startActivity(intent);
                        ActivityManager.getInstance().finishActivitys();
                    }


                } else if (state == -2) {
                    Toast.makeText(PLInventoryTaskActivity.this, "三十分钟内未操作，操作超时", Toast.LENGTH_SHORT).show();
                    Intent intent = new Intent(PLInventoryTaskActivity.this, LoginActivity.class);
                    startActivity(intent);
                    ActivityManager.getInstance().finishActivitys();
                } else {
                    download_data = ret;
                    try {
                        writeDataToDatabase();
                    } catch (Exception e) {
                        // TODO Auto-generated catch block
                        e.printStackTrace();
                        handler.sendEmptyMessage(UPDATE_UI);
                    }
                }


            }
            /**
             * When wrote the data to database,write thread will send the Message to main thread.
             * The Message can be empty,it just tell main thread that "Hey!I finish my job,it is your turn now"
             * Main thread get the Message and will start next step.
             */
            else if (msg.what == WRITEDATATODB_RETURN) {
//				Toast.makeText(getApplicationContext(), "数据下载完毕", Toast.LENGTH_SHORT).show();				
                try {
                    getDataFromDataBase();
                } catch (Exception e) {
                    // TODO Auto-generated catch block
                    e.printStackTrace();
                    handler.sendEmptyMessage(UPDATE_UI);
                }
                //handler.sendEmptyMessage(GETDATAFROMDB_RETURN);

            }
            /**
             * When got the data from database,the get thread will send a Message to the main thread.
             * The Message contain the data you need.
             * Main thread get Message and should parser it to the correct type.
             * Then you can call some method to update the list and UI.
             *
             */
            else if (msg.what == GETDATAFROMDB_RETURN) {
                task_list = (ArrayList<CheckPlanTaskBean>) msg.obj;
                handler.sendEmptyMessage(UPDATE_UI);
            }
            /**
             * you should update the ListView and and refresh other UI component here.
             * Actually,two things is important
             * [update UI] and [stop loading animation]
             */
            else if (msg.what == UPDATE_UI) {
                checkSelectAdapter = new PLInventoryTaskAdapter(getApplication(), task_list);
                checkSelectAdapter.registerDataSetObserver(dataSetObserver);
                LvList.setAdapter(checkSelectAdapter);
                checkSelectAdapter.notifyDataSetChanged();
                TvInfo.setText("我的盘点任务 " + type + " 共" + String.valueOf(task_list.size()) + "个");
                InventoryUtil.stopLoadingAnimate(ANIMATION_loadingCon, ANIMATION_loadingAnimation,
                        ANIMATION_loadingView);
                CommonUtil.sortInventoryTaskListPL(getApplicationContext(), LvList, checkSelectAdapter, task_list, false);
            }
        }

    };

    @Override
    public boolean onKeyDown(int keyCode, KeyEvent event) {
        // TODO Auto-generated method stub
        if (keyCode == KeyEvent.KEYCODE_BACK) {
            checkExit();
        }
        return false;
    }

    public void onClick(View v) {
        // TODO Auto-generated method stub
        switch (v.getId()) {
            case R.id.back:
                checkExit();
                break;
            default:
                break;
        }

    }

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        // TODO Auto-generated method stub
        super.onCreate(savedInstanceState);
		setContentView(R.layout.activity_inventory_task);
        type = getIntent().getStringExtra("type");
        moduleType = getIntent().getStringExtra("moduleType");
        if (type.equals(StaticUtil.ACCOUNTTYPE_GDYP)) {
            type = "个贷押品";
        }else if (type.equals(StaticUtil.ACCOUNTTYPE_PL)){
            type = "公贷";
        }else if (type.equals(StaticUtil.YPTZ)){
            type = "押品台账";
        }

        initView();

        if (moduleType.equals("3")){
            businessTypeData = new String[]{"请选择业务类型","小微企业", "公积金","其他"};
        }else if (moduleType.equals("2")){
            businessTypeData = new String[]{"请选择业务类型","个贷", "小企业"};
        }else if (moduleType.equals("1")){
            businessTypeData = new String[]{"请选择业务类型","对公押品", "普惠押品"};
        }

            spBusinessType = (Spinner)findViewById(R.id.sp_businessType);
            ArrayAdapter<String> adapter = new ArrayAdapter<>(getBaseContext(),R.layout.spinner_item,businessTypeData);
            spBusinessType.setAdapter(adapter);
            spBusinessType.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener() {
                @Override
                public void onItemSelected(AdapterView<?> parent, View view, int position, long id) {
//                lam.startLoading("加载数据中");
                    TextView tv=(TextView)view;
                    tv.setTextColor(PLInventoryTaskActivity.this.getResources().getColor(R.color.white));

                    if(task_list != null){
                        task_list.clear();
                        TvInfo.setText("我的盘点任务 " + type + " 共0个");
                        checkSelectAdapter = new PLInventoryTaskAdapter(getApplication(), task_list);
                        checkSelectAdapter.registerDataSetObserver(dataSetObserver);
                        LvList.setAdapter(checkSelectAdapter);
                        checkSelectAdapter.notifyDataSetChanged();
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
//        }

//        else {
//            llBusinessType.setVisibility(View.GONE);
//            InventoryUtil.startLoadingAnimate(ANIMATION_loadingCon, ANIMATION_loadingAnimation,
//                    ANIMATION_loadingView, ANIMATION_loadingInfo, INFO_downloading);
//            initData();
//        }

    }

    @Override
    protected void onDestroy() {
        // TODO Auto-generated method stub
        super.onDestroy();
        InventoryUtil.stopLoadingAnimate(ANIMATION_loadingCon, ANIMATION_loadingAnimation,
                ANIMATION_loadingView);
    }

    @Override
    protected void onPause() {
        // TODO Auto-generated method stub
        super.onPause();

    }

    @Override
    protected void onResume() {
        // TODO Auto-generated method stub
        super.onResume();
        try {
//            getDataFromDataBase();
            if (moduleType.equals("3")){
                if(task_list != null){
                    if (!businessType.equals("")){
                        initData();
                    }
                    TvInfo.setText("我的盘点任务 " + type + " 共0个");
                    task_list.clear();
                    checkSelectAdapter = new PLInventoryTaskAdapter(getApplication(), task_list);
                    checkSelectAdapter.registerDataSetObserver(dataSetObserver);
                    LvList.setAdapter(checkSelectAdapter);
                    checkSelectAdapter.notifyDataSetChanged();
                }
            }

        } catch (Exception e) {
            // TODO Auto-generated catch block
            e.printStackTrace();
        }
    }

    @Override
    protected void onStart() {
        // TODO Auto-generated method stub
        super.onStart();
    }

    @Override
    protected void onStop() {
        // TODO Auto-generated method stub
        super.onStop();
    }

    public void initView() {
        // TODO Auto-generated method stub
        ANIMATION_loadingCon = (RelativeLayout) findViewById(R.id.loading_con);
        ANIMATION_loadingView = (View) findViewById(R.id.directsend_loading_view);
        ANIMATION_loadingAnimation = (AnimationDrawable) ANIMATION_loadingView.getBackground();
        ANIMATION_loadingInfo = (TextView) findViewById(R.id.loading_info);
        LvList = (ListView) findViewById(R.id.list);
        BtnBack = (Button) findViewById(R.id.back);
        BtnBack.setOnClickListener(this);
        TvInfo = (TextView) findViewById(R.id.info);
        llBusinessType = (LinearLayout)findViewById(R.id.ll_businessType);
        checkBtn = (Button)findViewById(R.id.checkBtn);

        LvList.setOnItemClickListener(new AdapterView.OnItemClickListener() {

            public void onItemClick(AdapterView<?> arg0, View arg1, int position,
                                    long arg3) {
                // TODO Auto-generated method stub
                CheckPlanTaskBean task = task_list.get(position);
                String taskid = task.getTask_id();
                String taskname = task.getPlanname();
                try {
                    startAnotherActivity(taskid, taskname);
                } catch (Exception e) {
                    // TODO Auto-generated catch block
                    e.printStackTrace();
                    handler.sendEmptyMessage(UPDATE_UI);
                }

            }
        });

        checkBtn.setOnClickListener(new OnClickListener() {
            @Override
            public void onClick(View v) {
                if (!businessType.equals("")){
                    InventoryUtil.startLoadingAnimate(ANIMATION_loadingCon, ANIMATION_loadingAnimation,
                            ANIMATION_loadingView, ANIMATION_loadingInfo, INFO_downloading);
                    initData();
                }else {
                    Toast.makeText(PLInventoryTaskActivity.this, "请选项业务类型", Toast.LENGTH_LONG).show();
                }
            }
        });
    }

    public void initData() {
        // TODO Auto-generated method stub
        dbfactory = new PLDBFactory(getApplicationContext());
        checkSelectAdapter = new PLInventoryTaskAdapter(getApplication(), task_list);
        checkSelectAdapter.registerDataSetObserver(dataSetObserver);
        LvList.setAdapter(checkSelectAdapter);
        try {
//            if (moduleType.equals("3")){
                dbfactory.delete("delete from plan_info");
                dbfactory.delete("delete from check_plan");
//            }

            download(moduleType,businessType);
        } catch (Exception e) {
            // TODO Auto-generated catch block
            e.printStackTrace();
            handler.sendEmptyMessage(UPDATE_UI);
        }


    }

    DataSetObserver dataSetObserver = new DataSetObserver() {
        @Override
        public void onChanged() {
            super.onChanged();
            // like the following line
            Log.i("12355","数量：" + checkSelectAdapter.getCount());
            if (count == 1){
                InventoryUtil.stopLoadingAnimate(ANIMATION_loadingCon, ANIMATION_loadingAnimation,
                        ANIMATION_loadingView);
            }
            count++;
        }
    };


    public void initReader() {
        // TODO Auto-generated method stub

    }

    public void download(String moduleType,String businessType) throws Exception {
        // TODO Auto-generated method stub
        LoginResponse LoginRes = LoginResponseLab.get(getApplicationContext()).getLoginResponse();//登陆信息获取
        String checkPlanReqXml;
        try {
            PLDownloadRequestBean bdb = new PLDownloadRequestBean();
            bdb.setOrgId(LoginResponseLab.get(getApplicationContext()).getLoginResponse().getOrgId());
            bdb.setUserId(LoginResponseLab.get(getApplicationContext()).getLoginResponse().getUserId());
            bdb.setToken(LoginResponseLab.get(getApplicationContext()).getLoginResponse().getToken());
            bdb.setUserName(LoginResponseLab.get(getApplicationContext()).getLoginResponse().getUsername());
            bdb.setModuleType(moduleType);
            bdb.setBusinessType(businessType);


//			bdb.setUmcode(LoginResponseLab.get(getApplicationContext()).getLoginResponse().getUserid());
//			bdb.setOrgid(LoginResponseLab.get(getApplicationContext()).getLoginResponse().getOrgid());
//			IpMacManager im = new IpMacManager(getApplicationContext());
//			bdb.setIpAddr(im.getLocalHostIp());
            checkPlanReqXml = JSON.toJSONString(bdb);
            Tools.writeLog(getApplicationContext(), "盘点任务请求xml参数:" + checkPlanReqXml + "\n\n");
            Log.e("checkReqXml", checkPlanReqXml);
            RequestThreadSix reqcheckplanThread = new RequestThreadSix(
                    "inXml",
                    checkPlanReqXml,
                    "http://com/znwg/server/mobile/MobileService/",
                    "checkplanDownload",
                    LoginRes.getIp(),
                    handler,
                    DOWNLOAD_RETURN);
            reqcheckplanThread.start();
        } catch (Exception e) {
            // TODO 自动生成的 catch 块
            e.printStackTrace();
            InventoryUtil.stopLoadingAnimate(ANIMATION_loadingCon, ANIMATION_loadingAnimation, ANIMATION_loadingView);
            Log.e("error", "盘点请求xml构造发生异常，详细请查看日志");
            Tools.writeLog(getApplicationContext(), "异常-盘点参数不正确" + e.toString() + "\n\n");
        }


    }

    public void writeDataToDatabase() throws Exception {
        // TODO Auto-generated method stub
        new Thread() {

            @Override
            public void run() {
                // TODO Auto-generated method stub
                super.run();
                if (download_data == null)
                    return;
                try {
                    Log.e("what json", download_data);
                    ArrayList<String> jsons = new ArrayList<String>();
                    jsons.add(download_data);
                    PLJsonFactory jf = new PLJsonFactory();
                    ArrayList<PLDownloadReturnBean> list = jf.json2Bean_ID(jsons);
                    Log.e("list size", String.valueOf(list.size()));
                    Log.e("to json", JSON.toJSONString(list));
                    dbfactory.saveCheckPlans(list,moduleType);
                    //Tell main thread writeDataToDatabase() had finished it's job
                    handler.sendEmptyMessage(WRITEDATATODB_RETURN);
                } catch (Exception e) {
                    e.printStackTrace();
                }
            }


        }.start();


    }

    public void getDataFromDataBase() throws Exception {
        // TODO Auto-generated method stub
        new Thread() {
            @Override
            public void run() {
                // TODO Auto-generated method stub
                super.run();
                //Get the task list
                task_list = dbfactory.getCheckPlanTaskList(type);
                //Send data to main thread
                Messager.send(handler, GETDATAFROMDB_RETURN, task_list);
            }

        }.start();

    }

    public void compareData() throws Exception {
        // TODO Auto-generated method stub

    }

    public void upload() throws Exception {
        // TODO Auto-generated method stub

    }

    public void checkExit() {
        // TODO Auto-generated method stub
        if (InventoryUtil.isLoadingShowing(ANIMATION_loadingCon, ANIMATION_loadingAnimation,
                ANIMATION_loadingView)) {
            Toast.makeText(getApplicationContext(), INFO_wait, Toast.LENGTH_LONG).show();
        } else {
            InventoryUtil.startLoadingAnimate(ANIMATION_loadingCon, ANIMATION_loadingAnimation,
                    ANIMATION_loadingView, ANIMATION_loadingInfo, INFO_exitting);
            finish();
        }
    }

    public void startAnotherActivity(String arg1, String arg2) throws Exception {
        // TODO Auto-generated method stub
//		InventoryUtil.startLoadingAnimate(ANIMATION_loadingCon,ANIMATION_loadingAnimation,
//				ANIMATION_loadingView,ANIMATION_loadingInfo,INFO_downloading);

//        Intent in = new Intent(PLInventoryTaskActivity.this, PhotoActivity.class);
        Intent in = new Intent(PLInventoryTaskActivity.this, PLInventoryDetailActivity.class);
        in.putExtra("id", arg1);
        in.putExtra("name", arg2);
        in.putExtra("moduleType",moduleType);
        if (moduleType.equals("3")){
            in.putExtra("businessType",businessType);
        }

        startActivity(in);
    }

    public int getNumberFromDataBase() throws Exception {
        // TODO Auto-generated method stub
        return 0;
    }

    public void getDataFromDataBase(String sql) throws Exception {
        // TODO Auto-generated method stub

    }

    public int getNumberFromDataBase(String sql) throws Exception {
        // TODO Auto-generated method stub
        return 0;
    }


}
