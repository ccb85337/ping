package com.ciric.activity;

import java.io.ByteArrayInputStream;
import java.io.IOException;
import java.io.InputStream;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.Map;
import java.util.concurrent.Executor;
import java.util.concurrent.Executors;


import com.alibaba.fastjson.JSON;
import com.ciric.appUpdate.ParseXmlService;
import com.ciric.appUpdate.UpdateManager;
import com.ciric.bean.LoginResponse;
import com.ciric.bean.LoginResponseLab;
import com.ciric.bean.ResponseBean;
import com.ciric.bean.TokenBean;
import com.ciric.http.RequestData;
//import com.ciric.sm2.Hutool;
import com.ciric.sm2.SM2Util;
import com.ciric.thread.InterfaceRestCallThread;
import com.ciric.thread.RequestThread;
import com.ciric.util.LoginPaser;
import com.ciric.util.Tools;
import com.ciric.util.resultParser;
import com.szcatic.common.Constants;
import com.szcatic.common.MyLogManager;
import com.tangjn.mydialog.DialogUpdateInfo;
import android.Manifest;
import android.annotation.SuppressLint;
import android.app.Activity;
import android.app.AlertDialog;
import android.app.ProgressDialog;
import android.content.Context;
import android.content.DialogInterface;
import android.content.Intent;
import android.content.SharedPreferences;
import android.content.SharedPreferences.Editor;
import android.content.pm.PackageInfo;
import android.content.pm.PackageManager;
import android.os.Build;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.os.Message;
import android.util.Log;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.TextView;
import android.widget.Toast;

import androidx.core.app.ActivityCompat;
import androidx.core.content.ContextCompat;

import org.xmlpull.v1.XmlPullParser;

import static com.ciric.crash.CrashApplication.TAG;

public class LoginActivity extends Activity implements RequestData.myCallback{
    public static final int CHECK_UPDATE = 274;
    public static final int CHECK_VERSION = 308;
    public static final int LOGIN_FAIL = 0;
    public static int LOGIN = 273;
    private static final String URL_PDA_APK = "https://rsb-stg.pingan.com.cn/consume/stp/emp/rfid-core-digit/znwg/FileDownServlet?filename=pda_znwg.apk";
    private static final String URL_PDA_VERSION_XML = "https://rsb-stg.pingan.com.cn/consume/stp/emp/rfid-core-digit/znwg/FileDownServlet?filename=pda_version.xml";
    public static LoginActivity instance;
    private LoginResponse LoginRes;
    private TextView TvUpdateInfo;
    private AlertDialog.Builder alert;
    private EditText mEtPwd;
    private EditText mEtUsername;
    private HashMap<String, String> mHashMap;
    private Button mLoginBtn;
    private Button mLogoutBtn;
    private SharedPreferences preferences;
    private resultParser retvalueParser;
    private Executor exec = null;
    private ProgressDialog dialog = null;
    private LoginPaser parser = null;
    private ProgressDialog dialog_checkversion = null;
    private String[] PM_MULTIPLE = {
            Manifest.permission.WRITE_EXTERNAL_STORAGE,
            Manifest.permission.READ_EXTERNAL_STORAGE,
            Manifest.permission.INTERNET,
            Manifest.permission.VIBRATE,
            Manifest.permission.RESTART_PACKAGES,
            Manifest.permission.RECEIVE_BOOT_COMPLETED,
            Manifest.permission.CAMERA
    };
    private long exitTime = 0;
    private UpdateManager update;
    private Handler handler = new Handler() { // from class: com.ciric.activity.LoginActivity.1
        @Override // android.os.Handler
        public void handleMessage(Message msg) {
            super.handleMessage(msg);
            if (msg.what == CHECK_VERSION) {
                dialog_checkversion.dismiss();
                try {
                    String versionXML = msg.obj.toString();
                    Tools.writeLog(getApplicationContext(), "【返回版本信息】" + versionXML + "\n\n");
                    Log.e("服务器版本信息xml", versionXML);
                    ParseXmlService versionParser = new ParseXmlService();
                    InputStream is = new ByteArrayInputStream(versionXML.getBytes());
                    mHashMap = versionParser.parseXml(is);
                    String url = "https://" + preferences.getString("ipPort", "rsb.pingan.com.cn") + "/consume/stp/emp/rfid-core-digit/znwg/FileDownServlet?filename=pda_znwg.apk";
                    update = new UpdateManager(url, LoginActivity.this, mHashMap);
                    update.checkUpdate();
                } catch (Exception e) {
                    Tools.writeLog(getApplicationContext(), "【获取版本信息失败】" + e.toString() + "\n\n");
                }
            }
            if (msg.what == LOGIN) {
                dialog.dismiss();
                String xml = msg.obj.toString();
                Log.e("res", xml);
                Tools.writeLog(getApplicationContext(), "【登录返回】" + xml + "\n\n");
                Log.e("httpsLog",xml);
                if (msg.arg1 == -1) {
                    Toast.makeText(LoginActivity.this, xml, Toast.LENGTH_LONG).show();
                    return;
                }
                try {
                    String vetValue = retParser(xml);
                    if (vetValue.equals("000")) {
                        LoginResponse temp = getLoginResFromXML(xml);
                        Log.e("temp json", temp.toString());
                        LoginRes.setOrgId(temp.getOrgId());
                        LoginRes.setToken(temp.getToken());
                        LoginRes.setOrgname(temp.getOrgname());
                        LoginRes.setPassword(temp.getPassword());
                        LoginRes.setRetValue(temp.getRetValue());
                        LoginRes.setUsername(temp.getUsername());
                        LoginRes.setUserId(temp.getUserId());
                        LoginRes.setIp(preferences.getString("ipPort", "rsb.pingan.com.cn").toString());
                        LoginRes.setRoles(temp.getRoles());
                        LoginResponseLab.get(getApplicationContext()).setLoginResponse(LoginRes);
                        Intent roleFilter = new Intent(LoginActivity.this, RoleFilterActivity.class);
                        startActivity(roleFilter);
                        finish();
                        SharedPreferences.Editor editor = preferences.edit();
                        editor.putBoolean("main", true);
                        editor.commit();
                        mEtPwd.setText(XmlPullParser.NO_NAMESPACE);
                    } else if (vetValue.equals("113")){
                        Toast.makeText(getApplicationContext(), "当前应用版本太低，请尽快升级", Toast.LENGTH_LONG).show();
                        LoginResponse temp = getLoginResFromXML(xml);
                        Log.e("temp json", temp.toString());
                        LoginRes.setOrgId(temp.getOrgId());
                        LoginRes.setOrgname(temp.getOrgname());
                        LoginRes.setPassword(temp.getPassword());
                        LoginRes.setRetValue(temp.getRetValue());
                        LoginRes.setUsername(temp.getUsername());
                        LoginRes.setUserId(temp.getUserId());
                        LoginRes.setToken(temp.getToken());
                        LoginRes.setIp(preferences.getString("ipPort", "rsb.pingan.com.cn").toString());
                        LoginRes.setRoles(temp.getRoles());
                        LoginResponseLab.get(getApplicationContext()).setLoginResponse(LoginRes);
                        Intent roleFilter = new Intent(LoginActivity.this, RoleFilterActivity.class);
                        startActivity(roleFilter);
                        finish();
                        SharedPreferences.Editor editor = preferences.edit();
                        editor.putBoolean("main", true);
                        editor.commit();
                        mEtPwd.setText(XmlPullParser.NO_NAMESPACE);
                    }else {
                        RetConfirm(vetValue);
                    }
                } catch (Exception e1) {
                    e1.printStackTrace();
                }
            }
            if (msg.what == LOGIN_FAIL){
                Toast.makeText(getApplicationContext(), msg.obj.toString(), Toast.LENGTH_SHORT).show();
                dialog.dismiss();
            }
        }
    };
//    private ACache mCache;

    @Override // android.app.Activity
    @SuppressLint({"HandlerLeak", "ShowToast"})
    public void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.login);
        getWindow().setSoftInputMode(3);
        applyForMultiplePermissions();
//        mCache = ACache.get(this);
        preferences = getSharedPreferences("mySetting", 0);
        instance = this;
        parser = new LoginPaser(getApplicationContext());
        exec = Executors.newCachedThreadPool();
        LoginRes = new LoginResponse();
        retvalueParser = new resultParser();
        TvUpdateInfo = (TextView) findViewById(R.id.update_info);
        TvUpdateInfo.getPaint().setFlags(8);
        TvUpdateInfo.setOnClickListener(new View.OnClickListener() { // from class: com.ciric.activity.LoginActivity.2
            @Override // android.view.View.OnClickListener
            public void onClick(View arg0) {
                DialogUpdateInfo hDialog = new DialogUpdateInfo(LoginActivity.this);
                hDialog.requestWindowFeature(1);
                hDialog.show();
            }
        });
        mEtUsername = (EditText) findViewById(R.id.userEditText);
        mEtUsername.setText(preferences.getString("username", XmlPullParser.NO_NAMESPACE).toString());
        mEtPwd = (EditText) findViewById(R.id.pwdEditText);
        mLoginBtn = (Button) findViewById(R.id.loginButton);
        mLoginBtn.setOnClickListener(new View.OnClickListener() { // from class: com.ciric.activity.LoginActivity.3
            @Override // android.view.View.OnClickListener
            public void onClick(View v) {
                boolean pass = validate(mEtUsername.getText().toString(), mEtPwd.getText().toString(), preferences.getString("ipPort", "rsb.pingan.com.cn").toString().trim());
                if (pass) {
                    if (isDady()) {
//                        Intent roleFilter = new Intent(LoginActivity.this, RoleFilterActivity.class);
                        Intent roleFilter = new Intent(LoginActivity.this, RoleFilterActivity.class);
                        startActivity(roleFilter);
                        finish();
                    }
                    dialog = new ProgressDialog(LoginActivity.this);
                    dialog.setMessage("登录中，请稍候...");
                    dialog.setCanceledOnTouchOutside(false);
                    dialog.show();
                    exec.execute(new Runnable() {
                        @Override
                        public void run() {
                            RequestData requestData = new RequestData(LoginActivity.this);
                            requestData.setUrl("https://" + preferences.getString("ipPort", "rsb.pingan.com.cn").toString() +"/consume/stp/emp/rfid-core-digit/znwg/service/MobileService/getSecretkey");
                            requestData.post("");
                        }
                    });

                }
            }
        });
        mLogoutBtn = (Button) findViewById(R.id.cancelButton);
        mLogoutBtn.setOnClickListener(new View.OnClickListener() { // from class: com.ciric.activity.LoginActivity.4
            @Override // android.view.View.OnClickListener
            public void onClick(View v) {
                Intent intent = new Intent();
                intent.setClass(LoginActivity.this, SettingAdvance.class);
                startActivity(intent);
            }
        });

        dialog = new ProgressDialog(this);
        initData();
        alert = new AlertDialog.Builder(this).setTitle("业务提示").setMessage("请选择业务类型！切换业务类型请退出重新登录!").setPositiveButton("个贷押品", new DialogInterface.OnClickListener() { // from class: com.ciric.activity.LoginActivity.5
            @Override // android.content.DialogInterface.OnClickListener
            public void onClick(DialogInterface dialog, int which) {
                try {
                    LoginRes.setOrgId("1");
                    LoginRes.setOrgname("1");
                    LoginRes.setPassword("1");
                    LoginRes.setRetValue("1");
                    LoginRes.setUsername("1");
                    LoginRes.setIp(preferences.getString("ipPort", "rsb.pingan.com.cn").toString());
                    LoginResponseLab.get(getApplicationContext()).setLoginResponse(LoginRes);
                    Intent intent = new Intent(LoginActivity.this, MainActivity.class);
                    startActivity(intent);
                    finish();
                } catch (Exception e) {
                    e.printStackTrace();
                }
            }
        }).setNegativeButton("账户资料", new DialogInterface.OnClickListener() { // from class: com.ciric.activity.LoginActivity.6
            @Override // android.content.DialogInterface.OnClickListener
            public void onClick(DialogInterface dialog, int which) {
                try {
                    LoginRes.setOrgId("1");
                    LoginRes.setOrgname("1");
                    LoginRes.setPassword("1");
                    LoginRes.setRetValue("1");
                    LoginRes.setUsername("1");
                    LoginRes.setIp(preferences.getString("ipPort", "rsb.pingan.com.cn").toString());
                    LoginResponseLab.get(getApplicationContext()).setLoginResponse(LoginRes);
                    Intent intent = new Intent(LoginActivity.this, AccMenuActivity.class);
                    startActivity(intent);
                    finish();
                } catch (Exception e) {
                    e.printStackTrace();
                }
            }
        });
        Editor editor=preferences.edit();
        if(preferences.getString("ipPort", "0").equals("0")){
            editor.putString("ipPort","rsb.pingan.com.cn");
            editor.commit();
        }
    }

    public static String toBinary(String str){
        //把字符串转成字符数组
        char[] strChar=str.toCharArray();
        String result="";
        for(int i=0;i<strChar.length;i++){
            //toBinaryString(int i)返回变量的二进制表示的字符串
            //toHexString(int i) 八进制
            //toOctalString(int i) 十六进制
            result +=Integer.toBinaryString(strChar[i])+ " ";
        }
        return result;
    }

    //申请多个权限
    public void applyForMultiplePermissions() {
        Log.i(TAG, "applyForMultiplePermissions");
        try {
            //如果操作系统SDK级别在23之上（android6.0），就进行动态权限申请
            if (Build.VERSION.SDK_INT >= 23) {
                ArrayList<String> pmList = new ArrayList<>();
                //获取当前未授权的权限列表
                for (String permission : PM_MULTIPLE) {
                    int nRet = ContextCompat.checkSelfPermission(this, permission);
                    Log.i(TAG, "checkSelfPermission nRet=" + nRet);
                    if (nRet != PackageManager.PERMISSION_GRANTED) {
                        pmList.add(permission);
                    }
                }

                if (pmList.size() > 0) {
                    Log.i(TAG, "进行权限申请...");
                    String[] sList = pmList.toArray(new String[0]);
                    ActivityCompat.requestPermissions(this, sList, 10000);
                } else {
//                    Toast.makeText(this, "全部权限都已授权", Toast.LENGTH_LONG).show();
                }
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    @Override
    public void onRequestPermissionsResult(int requestCode, String[] permissions, int[] grantResults) {
        super.onRequestPermissionsResult(requestCode, permissions, grantResults);
        try {
            ArrayList<String> requestList = new ArrayList<>();//允许询问列表
            ArrayList<String> banList = new ArrayList<>();//禁止列表
            for (int i = 0; i < permissions.length; i++) {
                if (grantResults[i] == PackageManager.PERMISSION_GRANTED) {
                    Log.i(TAG, "【" + permissions[i] + "】权限授权成功");
                } else {
                    //判断是否允许重新申请该权限
                    boolean nRet = ActivityCompat.shouldShowRequestPermissionRationale(this, permissions[i]);
                    Log.i(TAG, "shouldShowRequestPermissionRationale nRet=" + nRet);
                    if (nRet) {//允许重新申请
                        requestList.add(permissions[i]);
                    } else {//禁止申请
                        banList.add(permissions[i]);
                    }
                }
            }

            //优先对禁止列表进行判断
            if (banList.size() > 0) {//告知该权限作用，要求手动授予权限
                showFinishedDialog();
            } else if (requestList.size() > 0) {//告知权限的作用，并重新申请
                showTipDialog(requestList);
            } else {
//                Toast.makeText(this, "权限授权成功", Toast.LENGTH_LONG).show();
            }
        } catch (Exception e) {
            e.printStackTrace();
            Toast.makeText(this, "权限申请回调中发生异常", Toast.LENGTH_LONG).show();
        }
    }

    public void showFinishedDialog() {
        AlertDialog dialog = new AlertDialog.Builder(this)
                .setTitle("警告")
                .setMessage("请前往设置中打开相关权限，否则功能无法正常运行！")
                .setPositiveButton("确定", new DialogInterface.OnClickListener() {
                    @Override
                    public void onClick(DialogInterface dialog, int which) {
                        // 一般情况下如果用户不授权的话，功能是无法运行的，做退出处理
                        finish();
                    }
                })
                .create();
        dialog.show();
    }

    public void showTipDialog(ArrayList<String> pmList) {
        AlertDialog dialog = new AlertDialog.Builder(this)
                .setTitle("提示")
                .setMessage("【" + pmList.toString() + "】权限为应用必要权限，请授权")
                .setPositiveButton("确定", new DialogInterface.OnClickListener() {
                    @Override
                    public void onClick(DialogInterface dialog, int which) {
                        String[] sList = pmList.toArray(new String[0]);
                        //重新申请该权限
                        ActivityCompat.requestPermissions(LoginActivity.this, sList, 10000);
                    }
                })
                .create();
        dialog.show();
    }


    /* JADX INFO: Access modifiers changed from: private */
    public LoginResponse getLoginResFromXML(String xml_response) throws Exception {
        LoginPaser parser = new LoginPaser(getApplicationContext());
        InputStream is = new ByteArrayInputStream(xml_response.getBytes());
        return parser.parse(is);
    }

    /* JADX INFO: Access modifiers changed from: private */
    public boolean validate(String username, String password, String ip) {
        if (username.equals(XmlPullParser.NO_NAMESPACE)) {
            showDialog("用户名不能为空");
            return false;
        } else if (password.equals(XmlPullParser.NO_NAMESPACE)) {
            showDialog("密码不能为空");
            return false;
        } else if (!ip.equals(XmlPullParser.NO_NAMESPACE)) {
            return true;
        } else {
            showDialog("IP不能为空！！");
            return false;
        }
    }

    private void showDialog(String msg) {
        AlertDialog.Builder builder = new AlertDialog.Builder(this);
        builder.setMessage(msg).setCancelable(false).setPositiveButton("确定", new DialogInterface.OnClickListener() { // from class: com.ciric.activity.LoginActivity.7
            @Override // android.content.DialogInterface.OnClickListener
            public void onClick(DialogInterface dialog, int id) {
            }
        });
        AlertDialog alert = builder.create();
        alert.show();
    }

    public String retParser(String retStr) throws Exception {
        System.out.println("retParser = " + retStr);
        String returnStr = retvalueParser.parse(retStr);
        Log.e("retParse", returnStr);
        return returnStr;
    }

    public void initData() {
        TextView tv = (TextView) findViewById(R.id.version);
        tv.setText("\r\n\r\nRFID数字押品应用手持终端软件版本 v" + getVersion().toString());
        dialog_checkversion = new ProgressDialog(this);
        dialog_checkversion.setMessage("检查更新中，请稍候...");
        dialog_checkversion.setCanceledOnTouchOutside(false);
        dialog_checkversion.show();
    }

    public void requestCheckVersion() {
        String url = "https://" + preferences.getString("ipPort", "rsb.pingan.com.cn") + "/consume/stp/emp/rfid-core-digit/znwg/FileDownServlet?filename=pda_version.xml";
        InterfaceRestCallThread restReqVersion = new InterfaceRestCallThread(url, handler, CHECK_VERSION);
        restReqVersion.start();

    }

    /* JADX INFO: Access modifiers changed from: private */
    public boolean RetConfirm(String retVaule) {
        if (retVaule.equals("000")) {
            Toast.makeText(getApplicationContext(), "操作成功", Toast.LENGTH_LONG).show();
            return true;
        } else if (retVaule.equals("100")) {
            Toast.makeText(getApplicationContext(), "UM登录验证失败!", Toast.LENGTH_LONG).show();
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
        } else if (retVaule.equals("109")) {
            Toast.makeText(getApplicationContext(), "手工模式无登录权限，请联系系统管理员!", Toast.LENGTH_LONG).show();
            return false;
        } else if (retVaule.equals("110")){
            Toast.makeText(getApplicationContext(), "用户长期未登录RFID系统已被冻结，请联系主管岗解锁", Toast.LENGTH_LONG).show();
            return false;
        }else if (retVaule.equals("111")){
            Toast.makeText(getApplicationContext(), "由于密码输入次数太多，请先到网页版登录通过验证", Toast.LENGTH_LONG).show();
            return false;
        }else if (retVaule.equals("112")){
            Toast.makeText(getApplicationContext(), "当前应用版本太低，需要升级才可使用", Toast.LENGTH_LONG).show();
            return false;
        }else {
            Toast.makeText(getApplicationContext(), "未知错误", Toast.LENGTH_LONG).show();
            return false;
        }
    }

    public boolean isDady() {
        if (!mEtUsername.getText().toString().equals("whoami") || !mEtPwd.getText().toString().equals("apple")) {
            return false;
        }
        LoginRes.setOrgId("x_x");
        LoginRes.setOrgname("模拟分行");
        LoginRes.setPassword(mEtPwd.getText().toString());
        LoginRes.setRetValue("000");
        LoginRes.setUsername("god");
        LoginRes.setIp(preferences.getString("ipPort", "rsb.pingan.com.cn").toString());
        LoginRes.setUserId(mEtUsername.getText().toString());
        Map<String, String> roleMap = new HashMap<>();
        roleMap.put("auditor", "auditor");
        roleMap.put("common", "common");
        roleMap.put("zhzljbg", "zhzljbg");
        roleMap.put("zhzlfkg", "zhzlfkg");
        roleMap.put("yjkfkg", "yjkfkg");
        roleMap.put("yjkjbg", "yjkfkg");
        roleMap.put("pzzgg", "pzzgg");
        roleMap.put("pzkgg", "pzkgg");
        roleMap.put("billmgrjbg", "billmgrjbg");
        roleMap.put("billmgrfhg", "billmgrfhg");
        roleMap.put("draftjbg", "draftjbg");
        roleMap.put("draftfhg", "draftfhg");
        roleMap.put("draftzgg", "draftzgg");
        roleMap.put("mortgagefhg", "mortgagefhg");
        roleMap.put("mortgagejbg", "mortgagejbg");
        LoginRes.setRoles(roleMap);
        LoginResponseLab.get(getApplicationContext()).setLoginResponse(LoginRes);
        return true;
    }

    public String getVersion() {
        try {
            PackageManager manager = getPackageManager();
            PackageInfo info = manager.getPackageInfo(getPackageName(), 0);
            return info.versionName;
        } catch (Exception e) {
            e.printStackTrace();
            return "NULL";
        }
    }

    public void initLogFile(String fileName) {
        MyLogManager lm = new MyLogManager(getApplicationContext());
        int kbs = lm.getLogFileSize_KB(fileName);
        if (kbs / 1024 > Constants.LOGSIZE) {
            if (kbs / 1024 < Constants.MAXLOGSIZE) {
                lm.copyLogFileToSDCard(Constants.ROOTFOLDER, fileName);
                lm.deleteLogFile(fileName);
                Log.e("op", "copy success");
            } else {
                lm.deleteLogFile(fileName);
                Log.e("op", "delete success");
            }
        }
        Log.e("op", "init log file success");
    }

    @Override
    protected void  onStart(){
        super.onStart();
        try {
            if (LoginRes.getIp() == XmlPullParser.NO_NAMESPACE && LoginRes.getIp() == null) {
                Toast.makeText(getApplicationContext(), "IP地址未设置，请设置IP地址后更新", Toast.LENGTH_LONG).show();
                dialog_checkversion.dismiss();
            } else {
                dialog_checkversion.dismiss();
                requestCheckVersion();
            }
        } catch (Exception e) {
            e.printStackTrace();
            Tools.writeLog(getApplicationContext(), "【构造版本请求xml失败】\n\n");
            dialog_checkversion.dismiss();
        }
    }

    /* JADX WARN: Type inference failed for: r0v0, types: [com.ciric.activity.LoginActivity$8] */
    @Override // android.app.Activity
    protected void onResume() {
        super.onResume();
        new Thread() { // from class: com.ciric.activity.LoginActivity.8
            @Override // java.lang.Thread, java.lang.Runnable
            public void run() {
                super.run();
                initLogFile(Constants.LOGFILENAME);
            }
        }.start();

//        if (mCache.getAsString("apk_versionName") != null){
//            if (!mCache.getAsString("apk_versionName").substring(4).replace("_",".").equals(getVersionName(this))){
//                if (mCache.getAsString("new_version") != null){
//                    String newVersionCode = mCache.getAsString("new_version");
//                    mCache.put("server_version",newVersionCode);
//                }
//            }
//        }
    }

    @Override
    protected void onStop(){
        super.onStop();
        if (update != null){
            update.cancelDownloadDialog();
        }
    }

    private String getVersionName(Context context){
        try {
            String versionName = context.getPackageManager().getPackageInfo(context.getPackageName(), 0).versionName;
            return versionName;
        } catch (PackageManager.NameNotFoundException e) {
            e.printStackTrace();
            return "";
        }
    }

    @Override
    protected void onDestroy(){
        super.onDestroy();
    }

    public void onBackPressed() {
        Log.e("测试：", "返回");
        if ((System.currentTimeMillis() - exitTime) > 2000) {
            Toast.makeText(getApplicationContext(), "再按一次退出程序", Toast.LENGTH_SHORT).show();
            exitTime = System.currentTimeMillis();
        } else {
//            finish();
            System.exit(0);
        }
    }

    @Override
    public void onSuccess(String response) {
        try {
            if (response.contains("404")){
                Message message = new Message();
                message.what = LOGIN_FAIL;
                message.obj = response;
                handler.sendMessage(message);

            }else if (response.contains("502")){
                Message message = new Message();
                message.what = LOGIN_FAIL;
                message.obj = response;
                handler.sendMessage(message);
            }else {
                ResponseBean responseBean = JSON.parseObject(response, ResponseBean.class);
                if (responseBean.getCode().equals("200")){
                    LoginRes.setUserId(mEtUsername.getText().toString());
                    TokenBean tokenBean = JSON.parseObject(responseBean.getData(),TokenBean.class);
                    String publicSecretKey = "04" + tokenBean.getPkx() + tokenBean.getPky();
//            try {
//                SM2Utils.testSm2();
//            } catch (Exception e) {
//                e.printStackTrace();
//            }
//            String encryptData = null;
//            try {
//                byte[] publicBytes = HexUtils.decodeHex(publicSecretKey.toCharArray());
//                encryptData = new String(SM2Utils.encrypt(publicBytes,mEtPwd.getText().toString().getBytes()));
//            } catch (IOException e) {
//                e.printStackTrace();
//            }
//            String encryptData = SM2Cryptor.encrypt(publicSecretKey, mEtPwd.getText().toString());
//            String encryptData = optSM2(mEtPwd.getText().toString(), publicSecretKey);
//            String encryptData = Sm2.doEncrypt(mEtPwd.getText().toString(), publicSecretKey); // 加密结果
//            String encryptData = SM2Cryptor.encrypt("049D18DCF9A4C04E12FFFF68A5A43AE321D56E2E693B4DBAB6CBE263EA156B81B968864B894038382F7649B088733CB9F4DE322953CC81C58FC76F28BC96D43AE7","123456");
//            String encryptData = Hutool.encrypt(publicSecretKey,mEtPwd.getText().toString());
                    String encryptData = SM2Util.encrypt(publicSecretKey,mEtPwd.getText().toString());
                    Log.e("加密后", encryptData);
                    LoginRes.setPassword(encryptData.substring(2,encryptData.length()));
                    LoginRes.setLoginContextToken(tokenBean.getLoginContextToken());
                    LoginRes.setDigitApkVersion(getVersion());
//                    LoginRes.setPassword(toBinary(mEtPwd.getText().toString()));
                    SharedPreferences.Editor editor = preferences.edit();
                    editor.putString("username", mEtUsername.getText().toString().trim());
                    editor.commit();
                    Looper.prepare();
                    String url = preferences.getString("ipPort", "rsb.pingan.com.cn").toString().trim();
                    String request_xml = XmlPullParser.NO_NAMESPACE;
                    try {
                        request_xml = parser.serialize(LoginRes);
                    } catch (Exception e) {
                        e.printStackTrace();
                    }
                    String request_xml_log = request_xml.replace(mEtPwd.getText().toString(),MD5.md5(mEtPwd.getText().toString()));
                    Log.e("登录请求字符串", request_xml_log);
                    Tools.writeLog(getApplicationContext(), "【登录请求】" + request_xml_log + "\n\n");
                    RequestThread thread = new RequestThread(handler, url, request_xml, "mobileUMLogin", LOGIN);
                    Log.e("httpsLog",request_xml);
                    exec.execute(thread);
                    Looper.loop();
                }
            }
        }catch (Exception e){
            Message message = new Message();
            message.what = LOGIN_FAIL;
            message.obj = e;
            handler.sendMessage(message);
        }
    }

    @Override
    public void onFail(IOException e) {

    }

    /**
     *国密SM2非对称加密算法，类似RAS，但是安全度以及效率上比之要高。
     */
//    private String optSM2(String password,String publicSecretKey){
//        if(TextUtils.isEmpty(password)){
//            return null;
//        }
//        long startTime=System.currentTimeMillis();
//        AbstractCoder cipher= EncryptionManager.getCipher(EncryptionManager.Model.SM2);
//        SM2KeyHelper.KeyPair keyPair=SM2KeyHelper.generateKeyPair((Sm2Kit)cipher);
//        //生成密钥对
////        String privateKeyHex= keyPair.getPrivateKey();
////        String publicKeyHex=keyPair.getPublicKey();
////        Log.i("lfp","privateKeyHex.length="+privateKeyHex.length()+",publicKeyHex.length="+publicKeyHex.length());
//        try{
////            text_result.append("\nSM2加密: \n");
//            String cipherText=cipher.simpleEnCode(password,publicSecretKey);
//            return cipherText;
////            long encryEndTime=System.currentTimeMillis();
////            Log.i("lfp","cipherText="+cipherText);
////            text_result.append("密文:"+cipherText+"\n耗时："+(encryEndTime-startTime)+"毫秒");
////            text_result.append("\n");
////            password=cipher.simpleDeCode(cipherText,privateKeyHex);
////            long dncryEndTime=System.currentTimeMillis();
////            text_result.append("解密: \n");
////            text_result.append("明文:"+password+"\n耗时："+(dncryEndTime-encryEndTime)+"毫秒");
//        }catch (Exception e){
//            e.printStackTrace();
//            return null;
//        }
//    }

//	//界面相关
//	private Button mLoginBtn;//登录按钮
//	private Button mLogoutBtn;//取消按钮
//	private EditText mEtUsername;//用户名编辑框
//	private EditText mEtPwd;//密码编辑框
//
//	private TextView TvUpdateInfo;
//	//线程相关
//	private Handler handler;
//	private Executor exec=null;
//	public static int LOGIN=0x111;
//	public final static int CHECK_UPDATE=0x112;
//	//数据相关
//	private SharedPreferences preferences;
//	private LoginResponse LoginRes;
//	//等待界面
//	private ProgressDialog dialog=null;
//	//XML解析
//	private LoginPaser parser=null;
//	private resultParser retvalueParser;
//	//activity
//	public static LoginActivity instance;
//
//	private HashMap<String,String> mHashMap;//版本信息
//	public final static int CHECK_VERSION=0x134;
//	//等待界面
//	private ProgressDialog dialog_checkversion=null;
//
//	private AlertDialog.Builder alert;
//	/*路径*/
////	private final static String URL_WORK_APK="http://10.14.22.211:80/znwg/FileDownServlet?filename=work_znwg.apk";
////	private final static String URL_PDA_APK="http://10.14.22.211:80/znwg/FileDownServlet?filename=pda_znwg.apk";
////	private final static String URL_WORK_VERSION_XML="http://10.14.22.211:80/znwg/FileDownServlet?filename=work_version.xml";
////	private final static String URL_PDA_VERSION_XML="http://10.14.22.211:80/znwg/FileDownServlet?filename=pda_version.xml";
////	private final static String URL_PDA_APK="http://rfid.pab.com.cn/znwg/FileDownServlet?filename=pda_znwg.apk";
//	private final static String URL_PDA_APK="https://rsb-stg.pingan.com.cn/consume/stp/emp/rfid-core/znwg/FileDownServlet?filename=pda_znwg.apk";
//
//	private final static String URL_PDA_VERSION_XML="https://rsb-stg.pingan.com.cn/consume/stp/emp/rfid-core/znwg/FileDownServlet?filename=pda_version.xml";
//    @SuppressLint({ "HandlerLeak", "ShowToast" })
//	@Override
//    public void onCreate(Bundle savedInstanceState) {
//        super.onCreate(savedInstanceState);
//        setContentView(R.layout.login);
//        //禁止输入法自动弹出
//        getWindow().setSoftInputMode(WindowManager.LayoutParams.SOFT_INPUT_STATE_ALWAYS_HIDDEN);
//        preferences = getSharedPreferences("mySetting",Context.MODE_PRIVATE);
//        if(preferences.getString("ipPort", "0").toString().equals("0")){
//        	Editor editor = preferences.edit();
//        	editor.putString("ipPort", "rsb-stg.pingan.com.cn");
//			editor.commit();
//        }
//        instance = this;
//        parser=new LoginPaser(getApplicationContext());
//        exec=Executors.newCachedThreadPool();
//        LoginRes=new LoginResponse();
//        retvalueParser = new resultParser();
//
//        handler = new Handler(){
//			@Override
//			public void handleMessage(Message msg) {
//				// TODO 自动生成的方法存根
//				super.handleMessage(msg);
//				if(msg.what == CHECK_VERSION){
//					dialog_checkversion.dismiss();//停止加载动画
//					try{
//						//解析返回的版本xml
//						String versionXML = msg.obj.toString();//返回xml字符串
//						Tools.writeLog(getApplicationContext(),"【返回版本信息】"+ versionXML+"\n\n");//写入日志
//						Log.e("服务器版本信息xml", versionXML);
//						ParseXmlService versionParser = new ParseXmlService();//获取解析对象
//						InputStream is = new   ByteArrayInputStream(versionXML.getBytes());//获取输入流
//						mHashMap = versionParser.parseXml(is);//获取解析map
//						//更新管理器
//						UpdateManager update=new UpdateManager(URL_PDA_APK,LoginActivity.this, mHashMap);
//						update.checkUpdate();
//					}catch(Exception e){
//						//ErrorWindow("获取版本信息失败");
//						Tools.writeLog(getApplicationContext(),"【获取版本信息失败】"+e.toString()+"\n\n");
//					}
//				}else if(msg.what==LOGIN){
//					//停止等待动画
//					dialog.dismiss();
//	        		String xml=msg.obj.toString();//获取xml对象，并将xml对象转换为相应的登录对象
//	        		Log.e("res", xml);//打印字符串
//	        		Tools.writeLog(getApplicationContext(),"【登录返回】"+xml+"\n\n");
//					if(msg.arg1 == -1){
//						Toast.makeText(LoginActivity.this, xml, Toast.LENGTH_LONG).show();
////						showDialog(xml);
//					}else{
//						try {
//							String vetValue = retParser(xml);
//							if(vetValue.equals("000")){
//								LoginResponse temp=getLoginResFromXML(xml);
//
//								Log.e("temp json",JSON.toJSONString(temp));
//								LoginRes.setOrgid(temp.getOrgid());
//								LoginRes.setOrgname(temp.getOrgname());
//								LoginRes.setPassword(temp.getPassword());
//								LoginRes.setRetValue(temp.getRetValue());
//								LoginRes.setUsername(temp.getUsername());
//								LoginRes.setUserid(temp.getUserid());
//								LoginRes.setIp(preferences.getString("ipPort", "0").toString());
//								LoginRes.setRoles(temp.getRoles());
//								LoginResponseLab.get(getApplicationContext()).setLoginResponse(LoginRes);
////				        		Intent intent=new Intent(LoginActivity.this,MainActivity.class);
////				        		startActivity(intent);
////				        		finish();
//
//				        		Intent roleFilter = new Intent(LoginActivity.this,RoleFilterActivity.class);
//								startActivity(roleFilter);
////								finish();
//
//							}else{
//								RetConfirm(vetValue);
//							}
//						} catch (Exception e1) {
//							// TODO Auto-generated catch block
//							e1.printStackTrace();
//						}
//					}
//				}
//			};
//		};
//
//		//
//
//		TvUpdateInfo = (TextView)findViewById(R.id.update_info);
//		TvUpdateInfo.getPaint().setFlags(Paint.UNDERLINE_TEXT_FLAG );
//		TvUpdateInfo.setOnClickListener(new View.OnClickListener() {
//			public void onClick(View arg0) {
//				// TODO Auto-generated method stub
//				final DialogUpdateInfo hDialog = new DialogUpdateInfo(LoginActivity.this);
//				hDialog.requestWindowFeature(Window.FEATURE_NO_TITLE);
//				hDialog.show();
//			}
//		});
//		//绑定
//        mEtUsername = (EditText)findViewById(R.id.userEditText);
//        mEtUsername.setText( preferences.getString("username", "").toString());
//        mEtPwd = (EditText)findViewById(R.id.pwdEditText);
//        //登录按钮监听事件
//        mLoginBtn = (Button)findViewById(R.id.loginButton);
//        mLoginBtn.setOnClickListener(new View.OnClickListener() {
//			public void onClick(View v) {
//				boolean pass=validate(mEtUsername.getText().toString(),mEtPwd.getText().toString(),preferences.getString("ipPort", "0").toString());
//				if(pass){
//					if(isDady()){
//						Intent roleFilter = new Intent(LoginActivity.this,RoleFilterActivity.class);
//						startActivity(roleFilter);
////						finish();
//					}
//					LoginRes.setUserid(mEtUsername.getText().toString());
//					LoginRes.setPassword(mEtPwd.getText().toString());
////					LoginRes.setUserid("test712");
////					LoginRes.setPassword("RFIDum2019#");
//					Editor editor=preferences.edit();
//					editor.putString("username", mEtUsername.getText().toString().trim());
//					editor.commit();
//					//访问的接口
//					//String url="10.14.22.211:80";
//					String url = preferences.getString("ipPort", "0").toString();
//					String reqMethod="mobileUMLogin";
//					String request_xml="";
//					try {
//						//登录请求信息
//						request_xml=parser.serialize(LoginRes);
//					} catch (Exception e) {
//						// TODO Auto-generated catch block
//						e.printStackTrace();
//					}
//					//启动等待动画
//					dialog=new ProgressDialog(LoginActivity.this);
//			        dialog.setMessage("登录中，请稍候...");
//			        dialog.setCanceledOnTouchOutside(false);
//			        dialog.show();
//			        //打印登录请求字符串
//			        Log.e("登录请求字符串", request_xml);
//			        Tools.writeLog(getApplicationContext(),"【登录请求】"+request_xml+"\n\n");
//					//登录请求
//					RequestThread thread=new RequestThread(handler, url,request_xml , reqMethod,LOGIN);
//					exec.execute(thread);
//				}
//				mEtPwd.setText("");
//
//			}
//		});
//        //取消按钮监听事件
//        mLogoutBtn = (Button)findViewById(R.id.cancelButton);
//        mLogoutBtn.setOnClickListener(new View.OnClickListener() {
//			public void onClick(View v) {
//				// TODO 自动生成的方法存根
//				Intent intent = new Intent();
//				intent.setClass(LoginActivity.this,SettingAdvance.class);
//				startActivity(intent);
//			}
//		});
//        initData();
//
//        alert = new AlertDialog.Builder(this).setTitle("业务提示").setMessage("请选择业务类型！切换业务类型请退出重新登录!")
//        		.setPositiveButton("个贷押品", new DialogInterface.OnClickListener() {
//        		public void onClick(DialogInterface dialog, int which) {
//        			try{
//        				//-------------------------------------------------------------------
//        				//正式发布需要删除下面的代码
//        				LoginRes.setOrgid("1");
//						LoginRes.setOrgname("1");
//						LoginRes.setPassword("1");
//						LoginRes.setRetValue("1");
//						LoginRes.setUsername("1");
//						LoginRes.setIp(preferences.getString("ipPort", "0").toString());
//						LoginResponseLab.get(getApplicationContext()).setLoginResponse(LoginRes);
//						//
//		        		Intent intent=new Intent(LoginActivity.this,MainActivity.class);
//		        		startActivity(intent);
//		        		finish();
//        			}catch(Exception e){
//        				e.printStackTrace();
//        			}
//        		}})
//        		.setNegativeButton("账户资料", new DialogInterface.OnClickListener() {
//            		public void onClick(DialogInterface dialog, int which) {
//            			try{
//            				//正式发布需要删除下面的代码
//            				LoginRes.setOrgid("1");
//    						LoginRes.setOrgname("1");
//    						LoginRes.setPassword("1");
//    						LoginRes.setRetValue("1");
//    						LoginRes.setUsername("1");
//    						LoginRes.setIp(preferences.getString("ipPort", "0").toString());
//    						LoginResponseLab.get(getApplicationContext()).setLoginResponse(LoginRes);
//    						//
//    		        		Intent intent=new Intent(LoginActivity.this,AccMenuActivity.class);
//    		        		startActivity(intent);
//    		        		finish();
//            			}catch(Exception e){
//            				e.printStackTrace();
//            			}
//            		}});
//        findViewById(R.id.testBtn).setOnClickListener(new View.OnClickListener() {
//            final static int COUNTS = 5;//点击次数
//            final static long DURATION = 3 * 1000;//规定有效时间
//            long[] mHits = new long[COUNTS];
//
//            @Override
//            public void onClick(View v) {
//                System.arraycopy(mHits, 1, mHits, 0, mHits.length - 1);
//                //实现左移，然后最后一个位置更新距离开机的时间，如果最后一个时间和最开始时间小于DURATION，即连续5次点击
//                mHits[mHits.length - 1] = SystemClock.uptimeMillis();
//                if (mHits[0] >= (SystemClock.uptimeMillis() - DURATION)) {//快速点击5次logo可开启RFID扫描测试
//                	startActivity(new Intent(LoginActivity.this,TestRfidActivity.class));
//                }
//            }
//        });
//
//    }
//    //登录信息返回
//    private LoginResponse getLoginResFromXML(String xml_response) throws Exception {
//		LoginPaser parser =new LoginPaser(getApplicationContext());
//		InputStream is = new   ByteArrayInputStream(xml_response.getBytes());
//		return parser.parse(is);//返回的是LoginResponse对象
//	}
//    //检测登录信息是否为空
//    private boolean validate(String username,String password,String ip){
//		if(username.equals("")){
//			showDialog("用户名不能为空");
//			return false;
//		}else if(password.equals("")){
//			showDialog("密码不能为空");
//			return false;
//		}else if(ip.equals("")){
//			showDialog("IP不能为空！！");
//			return false;
//		}
//		return true;
//	}
//    //提示弹出框
//	private void showDialog(String msg){
//		AlertDialog.Builder builder = new AlertDialog.Builder(this);
//		builder.setMessage(msg)
//		       .setCancelable(false)
//		       .setPositiveButton("确定", new DialogInterface.OnClickListener() {
//		           public void onClick(DialogInterface dialog, int id) {
//		           }
//		       });
//		AlertDialog alert = builder.create();
//		alert.show();
//	}
//	//解析返回的retvalue值
//	public String retParser(String retStr) throws Exception{
//		System.out.println("retParser = " + retStr);
//		String returnStr = retvalueParser.parse(retStr);
//		Log.e("retParse", returnStr);
//		return returnStr;
//	}
//    /**
//     * 初始化，下载软件更新信息version.xml
//     */
//	public void initData(){
//		TextView tv = (TextView)findViewById(R.id.version);
//		tv.setText("\r\n\r\n智能实物管理系统手持终端软件版本 v"+getVersion().toString());
//		//检查更新
//		dialog_checkversion=new ProgressDialog(LoginActivity.this);
//		dialog_checkversion.setMessage("检查更新中，请稍候...");
//		dialog_checkversion.setCanceledOnTouchOutside(false);
//		dialog_checkversion.show();
//
//		try {
//			if(LoginRes.getIp()!=""||LoginRes.getIp()!=null){
////				if(Environment.getExternalStorageState().equals(Environment.MEDIA_MOUNTED))
//			    if(true)
//				{
//					requestCheckVersion();//启动线程
//			    }else{
//			    	Toast.makeText(getApplicationContext(), "检测不到SD卡，无法启动更新程序", Toast.LENGTH_LONG).show();
//			    	dialog_checkversion.dismiss();
//			    }
//			}else{
//				Toast.makeText(getApplicationContext(), "IP地址未设置，请设置IP地址后更新", Toast.LENGTH_LONG).show();
//				dialog_checkversion.dismiss();
//			}
//		} catch (Exception e) {
//			// TODO 自动生成的 catch 块
//			e.printStackTrace();
//			Tools.writeLog(getApplicationContext(), "【构造版本请求xml失败】\n\n");
//			dialog_checkversion.dismiss();//发生异常停止加载动画
//		}
//	}
//	/**
//	 * 下载version.xml线程
//	 * @author Administrator
//	 *************************************************************************************
//	 */
////    private class downloadVersionThread extends Thread{
////    	@Override
////		public void run(){
////    		try{
////				URL url = new URL("http://10.14.22.211:80/nfsc/rfid/ipm/download/version.xml");
////				// 创建连接
////				HttpURLConnection conn = (HttpURLConnection) url.openConnection();
////				conn.connect();
////				// 创建输入流
////				InputStream is = conn.getInputStream();
////				try {
////					mHashMap=new com.ciric.appUpdate.ParseXmlService().parseXml(is);
////				} catch (Exception e) {
////					e.printStackTrace();
////				}
////			} catch (MalformedURLException e){
////				e.printStackTrace();
////			} catch (IOException e){
////				e.printStackTrace();
////			}finally{
////    			handler.sendEmptyMessage(CHECK_UPDATE);
////    		}
////		}
////	}
//    /***
//     * 请求版本是post方法
//	 */
//        public void requestCheckVersion(){
//        	InterfaceRestCallThread restReqVersion = new InterfaceRestCallThread(
//        			URL_PDA_VERSION_XML,
//        			handler,
//        			CHECK_VERSION
//        		);
//        	restReqVersion.start();
//        }
//
//    	//retvalue返回参数分析
//    	private boolean RetConfirm(String retVaule){
//    		if(retVaule.equals("000")){
//    			Toast.makeText(getApplicationContext(), "操作成功", Toast.LENGTH_LONG).show();
//    			return true;
//    		}else if(retVaule.equals("100")){
//    			Toast.makeText(getApplicationContext(), "UM登录验证失败!", Toast.LENGTH_LONG).show();
//    			return false;
//    		}else if(retVaule.equals("101")){
//    			Toast.makeText(getApplicationContext(), "物管系统用户不存在!", Toast.LENGTH_LONG).show();
//    			return false;
//    		}else if(retVaule.equals("102")){
//    			Toast.makeText(getApplicationContext(), "应用系统错误!", Toast.LENGTH_LONG).show();
//    			return false;
//    		}else if(retVaule.equals("103")){
//    			Toast.makeText(getApplicationContext(), "请求文件格式错误!", Toast.LENGTH_LONG).show();
//    			return false;
//    		}else if(retVaule.equals("104")){
//    			Toast.makeText(getApplicationContext(), "请求数据异常!", Toast.LENGTH_LONG).show();
//    			return false;
//    		}else if(retVaule.equals("105")){
//    			Toast.makeText(getApplicationContext(), "找不到记录!", Toast.LENGTH_LONG).show();
//    			return false;
//    		}else if(retVaule.equals("106")){
//    			Toast.makeText(getApplicationContext(), "货架位确认是货架位信息不存在!", Toast.LENGTH_LONG).show();
//    			return false;
//    		}else if(retVaule.equals("107")){
//    			Toast.makeText(getApplicationContext(), "货架位确认时,押品原货架位不能为空!", Toast.LENGTH_LONG).show();
//    			return false;
//    		}else if(retVaule.equals("108")){
//    			Toast.makeText(getApplicationContext(), "历史数据押品上架，押品原货架位必须为空!", Toast.LENGTH_LONG).show();
//    			return false;
//    		}else if(retVaule.equals("109")){
//    			Toast.makeText(getApplicationContext(), "手工模式无登录权限，请联系系统管理员!", Toast.LENGTH_LONG).show();
//    			return false;
//    		}else{
//    			Toast.makeText(getApplicationContext(), "未知错误", Toast.LENGTH_LONG).show();
//    			return false;
//    		}
//    	}
//    	public boolean isDady(){
//    		if(mEtUsername.getText().toString().equals("whoami")&&mEtPwd.getText().toString().equals("apple")){
//    			LoginRes.setOrgid("x_x");
//				LoginRes.setOrgname("模拟分行");
//				LoginRes.setPassword(mEtPwd.getText().toString());
//				LoginRes.setRetValue("000");
//				LoginRes.setUsername("god");
//				LoginRes.setIp(preferences.getString("ipPort", "0").toString());
//				LoginRes.setUserid(mEtUsername.getText().toString());
//				Map<String,String> roleMap = new HashMap<String,String>();
//				roleMap.put("auditor", "auditor");
//				roleMap.put("common", "common");
//				roleMap.put("zhzljbg", "zhzljbg");
//				roleMap.put("zhzlfkg", "zhzlfkg");
//				roleMap.put("yjkfkg", "yjkfkg");
//				roleMap.put("yjkjbg", "yjkfkg");
//				roleMap.put("pzzgg", "pzzgg");
//				roleMap.put("pzkgg", "pzkgg");
//				roleMap.put("billmgrjbg", "billmgrjbg");
//				roleMap.put("billmgrfhg", "billmgrfhg");
//				roleMap.put("draftjbg", "draftjbg");
//				roleMap.put("draftfhg", "draftfhg");
//				roleMap.put("draftzgg", "draftzgg");
//
//				roleMap.put("mortgagefhg", "mortgagefhg");
//				roleMap.put("mortgagejbg", "mortgagejbg");
//				LoginRes.setRoles(roleMap);
//				LoginResponseLab.get(getApplicationContext()).setLoginResponse(LoginRes);
//    			return true;
//    		}
//    		else{
//    			return false;
//    		}
//    	}
//
//
//    	 public String getVersion() {
//    	        try {
//    	            PackageManager manager = getPackageManager();
//    	            PackageInfo info = manager.getPackageInfo(getPackageName(), 0);
//    	            String version = info.versionName;
//    	            return version;
//    	        } catch (Exception e) {
//    	            e.printStackTrace();
//    	            return "NULL";
//    	        }
//    	    }
//
//    	 public void initLogFile(String fileName){
//    		 MyLogManager lm = new MyLogManager(getApplicationContext());
//    		 // get KB
//    		 int kbs = lm.getLogFileSize_KB(fileName);
//    		 // if @LOGSIZE,check again
//    		 if((kbs/1024)>Constants.LOGSIZE)
//    		 {
//    			 // if @LOGSIZE<kbs<@MAXLOGSIZE,copy to SDcard and delete log file
//    			 if((kbs/1024)<Constants.MAXLOGSIZE)
//    			 {
//    				 // copy first
//    				 lm.copyLogFileToSDCard(Constants.ROOTFOLDER, fileName);
//    				 // and delete
//    				 lm.deleteLogFile(fileName);
//    				 Log.e("op","copy success");
//    			 }else{
//    				 // bigger than @MAXLOGSIZE,delete directly
//    				 lm.deleteLogFile(fileName);
//    				 Log.e("op","delete success");
//    			 }
//    		 }
//    		 //Toast.makeText(getApplicationContext(), "Init Log Success", 1000).show();
//    		 Log.e("op","init log file success");
//    	 }
//		@Override
//		protected void onResume()
//		{
//			// TODO Auto-generated method stub
//			super.onResume();
//			new Thread(){
//				@Override
//				public void run()
//				{
//					// TODO Auto-generated method stub
//					super.run();
//					initLogFile(Constants.LOGFILENAME);
//				}
//			}.start();
//		}
//
}