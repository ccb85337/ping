package com.ciric.activity;

import java.io.ByteArrayInputStream;
import java.io.InputStream;
import java.util.ArrayList;

import zutil.android.Messager;

import com.ciric.adapter.InventoryTaskAdapter;
import com.ciric.bean.CheckPlanTaskBean;
import com.ciric.bean.LoginResponse;
import com.ciric.bean.LoginResponseLab;
import com.ciric.db.DBFactory;
import com.ciric.thread.RequestThreads;
import com.ciric.util.CheckParser;
import com.ciric.util.CommonUtil;
import com.ciric.util.InventoryUtil;
import com.ciric.util.StaticUtil;
import com.ciric.util.Tools;

import android.app.Activity;
import android.content.Intent;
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
import android.widget.ListView;
import android.widget.RelativeLayout;
import android.widget.TextView;
import android.widget.Toast;

public class InventoryTaskActivity extends BaseActivity implements ActivityCommen, OnClickListener {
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
    /**
     * the download data from server
     */
    private String download_data = null;
    /**
     * database factory
     */
    private DBFactory dbfactory;
    /**
     * task list
     */
    private ArrayList<CheckPlanTaskBean> task_list = new ArrayList<CheckPlanTaskBean>();
    /**
     * list view adapter
     */
    private InventoryTaskAdapter checkSelectAdapter;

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
                int state = msg.arg1;
                String ret = msg.obj.toString();
                Log.e("state", String.valueOf(state));
                Log.e("ret", ret);
                Tools.writeLog(getApplicationContext(), "盘点任务下载：" + ret);
                /**
                 * When arg1==-1 ,it means some exception happened,download thread return error.
                 * You should stop the loading animation in this case
                 */
                if (state == -1) {
                    Toast.makeText(getApplicationContext(), ret, Toast.LENGTH_SHORT).show();
                    handler.sendEmptyMessage(WRITEDATATODB_RETURN);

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
                checkSelectAdapter = new InventoryTaskAdapter(getApplication(), task_list);
                LvList.setAdapter(checkSelectAdapter);
                checkSelectAdapter.notifyDataSetChanged();
                TvInfo.setText("我的盘点任务 " + type + " 共" + String.valueOf(task_list.size()) + "个");
                InventoryUtil.stopLoadingAnimate(ANIMATION_loadingCon, ANIMATION_loadingAnimation,
                        ANIMATION_loadingView);
                CommonUtil.sortInventoryTaskList(getApplicationContext(), LvList, checkSelectAdapter, task_list, false);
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
        type = getIntent().getStringExtra("type");
        if (type.equals(StaticUtil.ACCOUNTTYPE_GDYP)) {
            type = "个贷";
        }
        setContentView(R.layout.activity_inventory_task);
        initView();
        InventoryUtil.startLoadingAnimate(ANIMATION_loadingCon, ANIMATION_loadingAnimation,
                ANIMATION_loadingView, ANIMATION_loadingInfo, INFO_downloading);
        initData();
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
            getDataFromDataBase();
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
    }

    public void initData() {
        // TODO Auto-generated method stub
        dbfactory = new DBFactory(getApplicationContext());
        checkSelectAdapter = new InventoryTaskAdapter(getApplication(), task_list);
        LvList.setAdapter(checkSelectAdapter);
        try {
            download();
        } catch (Exception e) {
            // TODO Auto-generated catch block
            e.printStackTrace();
            handler.sendEmptyMessage(UPDATE_UI);
        }


    }


    public void initReader() {
        // TODO Auto-generated method stub

    }

    public void download() throws Exception {
        // TODO Auto-generated method stub
        LoginResponse LoginRes = LoginResponseLab.get(getApplicationContext()).getLoginResponse();//登陆信息获取
        CheckParser checkParser = new CheckParser(getApplicationContext());
        String checkPlanReqXml;
        try {
            checkPlanReqXml = checkParser.serialize_req_check_plan();
            Tools.writeLog(getApplicationContext(), "盘点任务请求xml参数:" + checkPlanReqXml + "\n\n");
            Log.e("checkReqXml", checkPlanReqXml);
            RequestThreads reqcheckplanThread = new RequestThreads(
                    "inXml",
                    checkPlanReqXml,
                    "http://com/znwg/server/mobile/MobileService/",
                    "checkPlanDownLoad",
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
                //if download_data==null,you should return
                if (download_data == null)
                    return;
                Log.e("Data before parser:", download_data);
                CheckParser parser = new CheckParser(getApplicationContext());

                try {
                    InputStream is = new ByteArrayInputStream(download_data.getBytes());
                    parser.parse(is);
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
            InventoryTaskActivity.this.finish();
        }
    }

    public void startAnotherActivity(String arg1, String arg2) throws Exception {
        // TODO Auto-generated method stub
//		InventoryUtil.startLoadingAnimate(ANIMATION_loadingCon,ANIMATION_loadingAnimation,
//				ANIMATION_loadingView,ANIMATION_loadingInfo,INFO_downloading);
        Intent in = new Intent(InventoryTaskActivity.this, InventoryDetailActivity.class);
        in.putExtra("id", arg1);
        in.putExtra("name", arg2);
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
