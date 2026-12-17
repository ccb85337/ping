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
//                String ret = "<?xml version=\"1.0\" encoding=\"utf-8\"?><root><retvalue>000</retvalue><plan><planid>13084</planid><planname>2023年终盘点032102</planname><scope>业务类型:印鉴卡，押品分类:null，币种:null</scope><type>1</type><number>269</number><username>yangliangyu525</username><date>2023-12-07</date><pawnids>210104000120230602004_010101_平安银行深圳分行营业&amp;部2023年04月09日第003册#210104000120230604002_010101_585533652118388736#210104000120230602001_010101_584705695665717248#210104000120230604001_010103_平安银行深圳分行营业部2023年06月01日第1册#210104000120230605001_010101_585759842292826112#214504000120220926001_010101_印鉴卡回归测试220926#084404000120220620001_010101_印鉴卡模块入库测试12111测试长度打印显示2022081103#214504000120221115001_010101_20221115印鉴卡回归测试#086504000120221213001_010101_20221213回归#079804000120230604008_010101_0606-ods开户测试11111#210104000120230606001_010101_平安银行深圳分行营业部2023年05月01日第002册#210104000220230608001_010105_福利动漫文化股份有限公司#210104000120230608001_010106_福利动漫文化股份有限公司#079804000120230103001_010101_SHANGHAI LIANTANG HOLDING LIMITED#213804000220191231003_010101_哈三国#213804000220191012001_010101_张诶#079904000120191111003_010101_更改编号生成规则导入测试13#079904000120191111001_010101_更改编号生成规则导入测试15#079904000120191111002_010101_更改编号生成规则导入测试10#079904000120191111004_010101_更改编号生成规则导入测试4#079904000120191111005_010101_更改编号生成规则导入测试5#079904000120191111007_010101_更改编号生成规则导入测试2#079904000120191111008_010101_更改编号生成规则导入测试14#079904000120191111009_010101_更改编号生成规则导入测试3#079904000120191111010_010101_更改编号生成规则导入测试8#079904000120191111011_010101_更改编号生成规则导入测试9#079904000120191111012_010101_更改编号生成规则导入测试11#079904000120191111013_010101_更改编号生成规则导入测试6#079904000120191111014_010101_更改编号生成规则导入测试12#079904000120191111015_010101_更改编号生成规则导入测试7#079904000120191125003_010101_更14#079904000120191125006_010101_更31#079904000120191125009_010101_更19#079904000120191125015_010101_更191#079904000120191125019_010101_更10#079904000120191125021_010101_更132#079904000120191125022_010101_更153#079904000120191125023_010102_更154#079904000120191125025_010101_更184#079904000120191125026_010101_更1#079904000120191125027_010101_更113#079904000120191125028_010101_更146#079904000120191125029_010101_更76#079904000120191125030_010101_更46#079904000120191125031_010101_更41#079904000120191125032_010101_更155#079904000120191125033_010101_更42#079904000120191125034_010101_更45#079904000120191125035_010101_更4#079904000120191125036_010101_更189#079904000120191125037_010101_更117#079904000120191125038_010101_更39#079904000120191125039_010101_更78#079904000120191125040_010101_更53#079904000120191125041_010101_更147#079904000120191125042_010101_更181#079904000120191125043_010101_更3#079904000120191125044_010101_更104#079904000120191125045_010101_更107#079904000120191125046_010101_更70#079904000120191125047_010101_更51#079904000120191125048_010101_更20#079904000120191125049_010101_更164#079904000120191125050_010101_更98#079904000120191125051_010101_更118#079904000120191125052_010101_更140#079904000120191125053_010101_更166#079904000120191125054_010101_更97#079904000120191125055_010101_更158#079904000120191125056_010101_更88#079904000120191125057_010101_更144#079904000120191125058_010101_更21#079904000120191125059_010101_更130#079904000120191125060_010101_更145#079904000120191125061_010101_更112#079904000120191125062_010101_更148#079904000120191125063_010101_更22#079904000120191125064_010101_更123#079904000120191125065_010101_更197#079904000120191125066_010101_更57#079904000120191125067_010101_更83#079904000120191125068_010101_更59#079904000120191125069_010101_更122#079904000120191125070_010101_更55#079904000120191125071_010101_更200#079904000120191125072_010101_更87#079904000120191125073_010101_更62#079904000120191125074_010101_更29#079904000120191125075_010101_更198#079904000120191125076_010101_更119#079904000120191125077_010101_更125#079904000120191125078_010101_更28#079904000120191125079_010101_更115#079904000120191125080_010101_更27#079904000120191125081_010101_更167#079904000120191125082_010101_更105#079904000120191125083_010101_更52#079904000120191125084_010101_更23#079904000120191125085_010101_更24#079904000120191125086_010101_更93#079904000120191125087_010101_更90#079904000120191125088_010101_更161#079904000120191125089_010101_更195#079904000120191125090_010101_更25#079904000120191125091_010101_更110#079904000120191125092_010101_更77#079904000120191125093_010101_更26#079904000120191125094_010101_更162#079904000120191125095_010101_更94#079904000120191125096_010101_更163#079904000120191125097_010101_更143#079904000120191125098_010101_更194#079904000120191125099_010101_更16#079904000120191125100_010101_更190#079904000120191125101_010101_更33#079904000120191125102_010101_更186#079904000120191125103_010101_更193#079904000120191125104_010101_更135#079904000120191125105_010101_更116#079904000120191125106_010101_更111#079904000120191125107_010101_更131#079904000120191125108_010101_更66#079904000120191125109_010101_更58#079904000120191125110_010101_更139#079904000120191125111_010101_更179#079904000120191125112_010101_更199#079904000120191125113_010101_更54#079904000120191125114_010101_更102#079904000120191125115_010101_更80#079904000120191125116_010101_更65#079904000120191125117_010101_更9#079904000120191125118_010101_更176#079904000120191125119_010101_更157#079904000120191125120_010101_更177#079904000120191125121_010101_更64#079904000120191125122_010101_更63#079904000120191125123_010101_更12#079904000120191125124_010101_更82#079904000120191125125_010101_更121#079904000120191125126_010101_更138#079904000120191125127_010101_更169#079904000120191125128_010101_更99#079904000120191125129_010101_更86#079904000120191125130_010101_更137#079904000120191125131_010101_更43#079904000120191125132_010101_更106#079904000120191125133_010101_更141#079904000120191125134_010101_更136#079904000120191125135_010101_更37#079904000120191125136_010101_更196#079904000120191125137_010101_更173#079904000120191125138_010101_更84#079904000120191125139_010101_更114#079904000120191125140_010101_更47#079904000120191125141_010101_更48#079904000120191125142_010101_更160#079904000120191125143_010101_更103#079904000120191125144_010101_更150#079904000120191125145_010101_更61#079904000120191125146_010101_更44#079904000120191125147_010101_更101#079904000120191125148_010101_更183#079904000120191125149_010101_更17#079904000120191125150_010101_更187#079904000120191125151_010101_更192#079904000120191125152_010101_更6#079904000120191125153_010101_更50#079904000120191125154_010101_更34#079904000120191125155_010101_更108#079904000120191125156_010101_更30#079904000120191125157_010101_更15#079904000120191125158_010101_更188#079904000120191125159_010101_更172#079904000120191125160_010101_更127#079904000120191125161_010101_更171#079904000120191125162_010101_更81#079904000120191125163_010101_更168#079904000120191125164_010101_更178#079904000120191125165_010101_更11#079904000120191125166_010101_更129#079904000120191125167_010101_更170#079904000120191125168_010101_更5#079904000120191125169_010101_更134#079904000120191125170_010101_更32#079904000120191125171_010101_更40#079904000120191125172_010101_更128#079904000120191125173_010101_更89#079904000120191125174_010101_更13#079904000120191125175_010101_更151#079904000120191125176_010101_更92#079904000120191125177_010101_更100#079904000120191125178_010101_更165#079904000120191125179_010101_更159#079904000120191125180_010101_更120#079904000120191125181_010101_更8#079904000120191125182_010101_更109#079904000120191125183_010101_更91#079904000120191125184_010101_更38#079904000120191125185_010101_更36#079904000120191125186_010101_更85#079904000120191125187_010101_更124#079904000120191125188_010101_更133#079904000120191125189_010101_更69#079904000120191125190_010101_更7#079904000120191125191_010101_更18#079904000120191125192_010101_更156#079904000120191125193_010101_更60#079904000120191125194_010101_更95#079904000120191125195_010101_更79#079904000120191125196_010101_更174#079904000120191125197_010101_更67#079904000120191125198_010101_更96#079904000120191125199_010101_更75#079904000120191125200_010101_更68#213804000120191012001_010101_张已#079804000120191231001_010101_更改编号生成规则导入测试7#079804000120191231002_010102_更改编号生成规则导入测试4#079804000120191231006_010101_更改编号生成规则导入测试5#079804000120191231009_010101_更改编号生成规则导入测试2#079804000120191231011_010101_更改编号生成规则导入测试21#213804000220191231002_010101_问嗯嗯额#121204000120200614001_010101_广东于先朝乾有限公司#079804000120200902004_010101_自动化批量导入测试2#079804000120200902006_010101_自动化批量导入测试2#210104000120200702003_010101_lisa测试专用888花#210104000120200702004_010101_xyl-变更专用#210104000120200702005_010101_xyl-变更专用#210104000120200702007_010101_xyl-变更专用#079804000120200902002_010101_自动化批量导入测试2#079804000120200917001_010101_自动化批量导入测试2#079904000120160610003_010102_更改编号生成规则导入测试1#079904000120160610004_010102_更改编号生成规则导入测试1#210104000120230626004_010103_平安银行深圳分行2023年06月13日第1册#210104000120230630002_010101_平安银行深圳分行2023年06月01日第008册#079704000120230705001_010107_平安银行深圳分行2023年06月02日第002册#210104000120230705005_010106_福利动漫文化股份有限公司#210104000120230706003_010103_平安银行深圳分行2023年06月13日第007册#210104000120230627002_010101_福利动漫文化股份有限公司#210104000120230706005_010102_平安银行深圳分行2023年06月01日第018册#210104000120230706006_010103_福利动漫文化股份有限公司#210104000120230713001_010102_平安银行深圳分行2023年06月01日第032册#210104000120230705006_010101_福利动漫文化股份有限公司#210104000120230705010_010101_平安银行深圳分行2023年06月01日第010册#210104000120230707001_010101_平安银行深圳分行2023年06月01日第023册#210104000120230707002_010103_福利动漫文化股份有限公司#210104000120230710001_010101_平安银行深圳分行2023年06月01日第025册#210104000120230627001_010101_平安银行深圳分行2023年06月01日第003册#210104000120230711001_010105_平安银行深圳分行2023年06月01日第026册#210104000120230711004_010101_第一套环境的多币种账户账户信息魃魈魁鬾魑魅魍魉其靁虺虺卬卬卬卬卬蹀躞耄耋饕餮龙行龘龘#210104000120230711006_010105_平安银行深圳分行2023年06月01日第029册#210104000120230719001_010103_第一套环境的多币种账户账户信息魃魈魁鬾魑魅魍魉其靁虺虺卬卬卬卬卬蹀躞耄耋饕餮龙行龘龘#210104000120230615005_010101_平安银行深圳分行营业部2023年05月01日第006册#210104000120230630003_010101_福利动漫文化股份有限公司#210104000120230705004_010102_平安银行深圳分行2023年06月01日第009册#210104000120230801001_010101_平安银行深圳分行营业部2023年06月01日第006册#210104000120230824002_010101_平安银行深圳分行营业部2023年04月01日第005册#210104000120230804002_010101_平安银行深圳分行营业部2023年06月01日第008册#210104000120230823001_010101_平安银行深圳分行营业部2023年06月01日第003册#210104000120230804001_010101_平安银行深圳分行营业部2023年06月01日第007册#210104000120230719004_010101_第一套环境的多币种账户账户信息魃魈魁鬾魑魅魍魉其靁虺虺卬卬卬卬卬蹀躞耄耋饕餮龙行龘龘#210104000120230814001_010101_平安银行深圳分行营业部2023年06月13日第1册#210104000120230814002_010101_平安银行深圳分行营业部2023年06月13日第002册#210104000120230719002_010102_平安银行深圳分行营业部2023年06月01日第004册#210104000120230719003_010101_平安银行深圳分行营业部2023年06月01日第005册#210104000120230824001_010101_平安银行深圳分行营业部2023年04月01日第003册#210104000120230914001_010101_平安银行深圳分行营业部2023年06月01日第010册#210104000120230915001_010101_平安银行深圳分行营业部2023年06月01日第011册#210104000120231017001_010101_平安银行深圳分行2023年10月11日第001册#210104000120231031001_010101_平安银行深圳分行营业部2023年10月01日第001册</pawnids></plan></root>2023-12-08 09:43:22.166【返回版本信息】<update>\n" +
//                        "\t<version>50</version>\n" +
//                        "\t<name>智能物管3_2_9</name>\n" +
//                        "</update> ";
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
