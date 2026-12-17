package com.ciric.activity;

import android.app.AlertDialog;
import android.content.Context;
import android.content.DialogInterface;
import android.content.Intent;
import android.graphics.Color;
import android.graphics.drawable.AnimationDrawable;
import android.os.Bundle;
import android.os.Handler;
import android.os.Message;
import android.os.PowerManager;
import android.util.Log;
import android.view.KeyEvent;
import android.view.View;
import android.view.Window;
import android.widget.AdapterView;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ImageButton;
import android.widget.LinearLayout;
import android.widget.ListView;
import android.widget.RelativeLayout;
import android.widget.TextView;
import android.widget.Toast;

import com.alibaba.fastjson.JSON;
import com.ciric.adapter.PhysicalSamplingDetailAdapter;
import com.ciric.bean.CheckPlanBean;
import com.ciric.bean.CheckPlanUpload;
import com.ciric.bean.InventoryPosition;
import com.ciric.bean.LoginResponse;
import com.ciric.bean.LoginResponseLab;
import com.ciric.module.piaoju.extend.Bill2UploadBean;
import com.ciric.module.publicloan.PLBigDBFactory;
import com.ciric.module.publicloan.PLSearchActivity;
import com.ciric.thread.RequestThreadSix;
import com.ciric.util.ActivityManager;
import com.ciric.util.InventoryUtil;
import com.ciric.util.IpMacManager;
import com.ciric.util.RfidReader;
import com.ciric.util.StaticUtil;
import com.ciric.util.Tools;
import com.szcatic.common.Constants;
import com.tangjn.mydialog.DialogHelper;
import com.tangjn.mydialog.DialogInventoryScanning;
import com.tangjn.mydialog.DialogInventorySetting;

import org.json.JSONObject;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.Iterator;
import java.util.List;
import java.util.Map;

import zutil.android.Messager;

public class PhysicalSamplingDetailActivity extends BaseActivity implements ActivityCommen, View.OnClickListener {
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
     * **this special,for setting dialog listview
     */
    static final int GETPOSITIONSINFOFROMDB_RETURN = 0x4357;
    /**
     * handler reader return
     */
    static final int READER_RETURN = 0x02;
    /**
     *
     */
    static final int UPDATE_UI_SCANNINGDIALOG = 0x4358;

    /**
     * when update tags state return.
     */
    static final int STOPREADING_UPDATETASKOBJSTATE_RETURN = 0x4359;

    static final int EXIT = 0x4400;
    /**
     * return button
     */
    private Button BtnBack;
    /**
     * title
     */
    private TextView TvInfo;
    private TextView title;
    /**
     * inventory task listview
     */
    private ListView LvList;

    /**
     *
     */
    private ImageButton ImgBtn;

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
    private String INFO_uploading = "正在上传，请稍候...";
    /**
     * inventory type,such as "个贷"、"账户资料"
     */
    private String id;
    private String name;
    private String planstate;
    private String moduleType;
    private String checkType;
    /**
     * the download data from server
     */
    private String download_data = null;
    /**
     * database factory
     */
    private PLBigDBFactory dbfactory;
    /**
     * task list
     */
    private ArrayList<CheckPlanBean> tags_list = new ArrayList<CheckPlanBean>();
    /**
     * list view adapter
     */
    private PhysicalSamplingDetailAdapter tagsAdapter;
    /**
     * select condition
     */
//	private String select_conditon = "";
//	private String select_number_condition = "";
//	private String list_info ="";
    private String tTotalSql = "";
    private String tInventoriedSql = "";
    private String aSql = " and 1=1 ";
    private String cTotalSql = "";
    private String cInventoriedSql = "";
    private String cPosition = "";
    private String cState = "";

    private boolean isSelectAll = true;
    private String settingPosition = "";
    private boolean isShowAll = true;
    private String settingState = "";
    private int position_index = 0;
    /**
     *
     */
    private RelativeLayout RLInfo;
    private TextView TvListInfo;
    private TextView TvSelectConditionNumber;
    private TextView TvSelectAllNumber;

    private EditText EtPosition;
    private Button BtnScanPosition;
    private Button BtnScanObj;
    private Button BtnHelper;
    private Button BtnSubmit;
    private TextView TvScanNumber;
    private TextView TvTotalNumber;
    private LinearLayout llBottom;

    boolean isScanningPosition = false;
    boolean isScanningObj = false;
    private Map<String, String> dataMap = new HashMap<String, String>();
    private Map<String, String> outTaskDataMap = new HashMap<String, String>();
    //	private ReaderUtil reader;
    private RfidReader reader;
    private Thread timer1;
    private String taskStatus = "unFinish";
    /**
     * All of tags in this map.
     */
    private Map<String, String> allDataMap = new HashMap<String, String>();
    /**
     * Scaned and update to the database tags in this map.
     */
    private Map<String, String> scanedDataMap = new HashMap<String, String>();
    int scanButtonId;
    /***
     * define F1 and F2 function key clickable
     */
    private boolean isFunctionKeyClickable = true;
    /**
     * screen wakelock
     */
    private PowerManager.WakeLock wakeLock;
    private AlertDialog.Builder alert;
    private int saNumber;
    private boolean scan;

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
                //do nothing
            }
            /**
             * When wrote the data to database,write thread will send the Message to main thread.
             * The Message can be empty,it just tell main thread that "Hey!I finish my job,it is your turn now"
             * Main thread get the Message and will start next step.
             */
            else if (msg.what == WRITEDATATODB_RETURN) {

            }
            /**
             * When got the data from database,the get thread will send a Message to the main thread.
             * The Message contain the data you need.
             * Main thread get Message and should parser it to the correct type.
             * Then you can call some method to update the list and UI.
             *
             */
            else if (msg.what == GETDATAFROMDB_RETURN) {
                // update selected data(part or total) state
                showSelectInfo();
                // update task scan state
                showTaskScanState();
                // get the data
                tags_list = (ArrayList<CheckPlanBean>) msg.obj;
                String str = "";
                for (int i = 0;i < tags_list.size();i++){
                    str = str + tags_list.get(i).getState();
                }
                if (!str.contains("1") && !scan){
                    llBottom.setVisibility(View.GONE);
                    taskStatus = "finish";
                }else {
                    taskStatus = "unFinish";
                }

                // tell main thread to update UI
                handler.sendEmptyMessage(UPDATE_UI);
            }
            /**
             * you should update the ListView and and refresh other UI component here.
             * Actually,two things is important
             * [update UI] and [stop loading animation]
             */
            else if (msg.what == UPDATE_UI) {
                tagsAdapter = new PhysicalSamplingDetailAdapter(getApplication(), tags_list,taskStatus);
                tagsAdapter.setonClickCallback(onClickCallback);
                LvList.setAdapter(tagsAdapter);
                tagsAdapter.notifyDataSetChanged();
                InventoryUtil.stopLoadingAnimate(ANIMATION_loadingCon, ANIMATION_loadingAnimation,
                        ANIMATION_loadingView);

            }
            /**
             * Setting dialog use it.
             * Setting dialog need to load data of position scan state.
             * The data structure is different from that main thread listview loaded.
             * So you need this case to handler data return and show the dialog.
             */
            else if (msg.what == GETPOSITIONSINFOFROMDB_RETURN) {
                //stop animation
                InventoryUtil.stopLoadingAnimate(ANIMATION_loadingCon, ANIMATION_loadingAnimation,
                        ANIMATION_loadingView);
                //show setting dialog
                showSettingDialog((ArrayList<InventoryPosition>) msg.obj);

            }
            /***
             * handler reader return.
             * In this case ,you just only need to add tag to a Map.
             * You don't need to do any thing else;
             */
            else if (msg.what == READER_RETURN) {
                String data = (String) msg.obj;
                Log.e("value", data);
                String value = "";
                String[] datas = data.split("--BB--");
                if (datas != null && datas.length == 3) {
                    value = datas[1];
                } else {
                    value = data;
                }
//				if(!(value.length()==24))
//					return;

                Log.e("Tag", "1-----  " + value);
                if (isScanningPosition) {
                    if (value.indexOf("F") != -1 && value.length() == 24) {
                        String posi = value.substring(1, 7);
                        EtPosition.setText(posi);
                        scan(scanButtonId);
                    }
                } else if (isScanningObj && (value.length() == 20) || (value.length() == 24)) {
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
                    dataMap.put(epc, epc);
                }
            }

            /**
             * a timer thread will tell dialog-scanning to update it's showing data
             * from main thread every 1 second.
             */
            else if (msg.what == UPDATE_UI_SCANNINGDIALOG) {

                //set time counter
                String time_count = msg.obj.toString();
                DialogInventoryScanning.setTimeCount("计时：" + time_count);

                //set number counter
                int count = compareDataMaps();
                count += Integer.parseInt(TvScanNumber.getText().toString());
                DialogInventoryScanning.setTagsCount("盘点实物：" + String.valueOf(count));
            }
            /**
             * when update tags state return.
             * (Stop reading,and start a thread to call a method to update db.)
             * When the method finished,tell main thread to do next.
             */
            else if (msg.what == STOPREADING_UPDATETASKOBJSTATE_RETURN) {
                try {
                    tTotalSql = InventoryUtil.getSelectScanSQLCondition(id, isSelectAll, settingPosition, isShowAll, settingState);
                    getDataFromDataBase(tTotalSql);
                } catch (Exception e) {
                    // TODO Auto-generated catch block
                    e.printStackTrace();
                    handler.sendEmptyMessage(UPDATE_UI);
                }
            } else if (msg.what == EXIT) {
                Intent intent = new Intent(PhysicalSamplingDetailActivity.this, PhysicalSamplingActivity.class);
                if (moduleType.equals("1")) {
                    intent.putExtra("type", StaticUtil.ACCOUNTTYPE_PL);
                    intent.putExtra("moduleType", Constants.PublicLoan);
                    startActivity(intent);
                    finish();
                } else if (moduleType.equals("2")) {
                    intent.putExtra("type", StaticUtil.ACCOUNTTYPE_GDYP);
                    intent.putExtra("moduleType", Constants.Retail);
                    startActivity(intent);
                    finish();
                } else if (moduleType.equals("3")) {
                    intent.putExtra("type", StaticUtil.YPTZ);
                    intent.putExtra("moduleType", Constants.Yptz);
                    startActivity(intent);
                    finish();
                }


            }
            /**
             * when upload return inventory task return.
             * you should handler the return message.
             * if success,you should update database and exit to inventory task activity.
             * if failure,you should show the message to user.
             */
            else if (msg.what == UPLOAD_RETURN) {
                InventoryUtil.stopLoadingAnimate(ANIMATION_loadingCon, ANIMATION_loadingAnimation,
                        ANIMATION_loadingView);
                //update UI,stop animation
                //handler.sendEmptyMessage(UPDATE_UI);
                //net work failure
                //show the failure message to users.
                if (msg.arg1 == -1) {
                    Toast.makeText(getApplicationContext(), "网络失败！",
                            Toast.LENGTH_SHORT).show();
                    Intent intent = new Intent(PhysicalSamplingDetailActivity.this, LoginActivity.class);
                    startActivity(intent);
                    ActivityManager.getInstance().finishActivitys();
                    /**************************************************
                     //this for test
                     try{

                     dbfactory.updateInventoryTaskState(id,"1","2");
                     //dbfactory.updateInventoryTagsState(id,"1","2");
                     }catch(Exception e){
                     e.printStackTrace();
                     }
                     Toast.makeText(getApplicationContext(),
                     "上传成功！", Toast.LENGTH_SHORT).show();
                     //if upload success and update local data success
                     //you should check exit to inventory list activity
                     checkExit();
                     ***************************************************/
                } else {

                    try {
                        String retJson = msg.obj.toString();
                        JSONObject obj = new JSONObject(retJson);
                        String result = "";
                        if (!obj.isNull("retvalue")) {
                            result = obj.getString("retvalue");
                        }
                        //log the message
                        //write log to log file
                        Log.e("return", msg.obj.toString());
                        Tools.writeLog(getApplicationContext(),
                                "[上传返回][盘点任务：" + id + "]" + msg.obj.toString() + "\n\n");
                        //if return 000.it means upload success.
                        if (result.equals("000")) {
                            Log.e("result", msg.obj.toString());
                            try {

                                dbfactory.updateSpotInventoryTaskState(id, "2", "2");
                                //dbfactory.updateInventoryTagsState(id,"1","2");
                            } catch (Exception e) {
                                e.printStackTrace();
                            }
                            Toast.makeText(getApplicationContext(),
                                    "上传成功！", Toast.LENGTH_SHORT).show();
                            //if upload success and update local data success
                            //you should check exit to inventory list activity
                            checkExit();
                        } else {
                            Toast.makeText(getApplicationContext(),
                                    "上传失败！", Toast.LENGTH_SHORT).show();
                        }
                    } catch (Exception e) {
                        // TODO Auto-generated catch block
                        e.printStackTrace();
                    }
                }
            }
        }

    };

    @Override
    public boolean onKeyDown(int keyCode, KeyEvent event) {
        // TODO Auto-generated method stub
        Log.e("keycode", String.valueOf(keyCode));
        if (keyCode == KeyEvent.KEYCODE_BACK) {
            checkExit();
        } else if (keyCode == 131) {
//			if(!isFunctionKeyClickable)
//				return false;
//			//F1
//			scan(R.id.scan_posi);
        } else if (keyCode == 132) {
            if (!isFunctionKeyClickable)
                return false;
            //F2
            scan(R.id.scan_obj);
        } else if (keyCode == 158) {
            //F3
            if ((!isScanningPosition) && (!isScanningObj)) {
                showHelperDialog();
            }
        }
        return false;
    }

    public void onClick(View v) {
        // TODO Auto-generated method stub
        switch (v.getId()) {
            case R.id.back:
                checkExit();
                break;
            case R.id.setting_menu:
                InventoryUtil.startLoadingAnimate(ANIMATION_loadingCon, ANIMATION_loadingAnimation, ANIMATION_loadingView, ANIMATION_loadingInfo, INFO_loadingdata);
                try {
                    getPositionScanInfoFromDataBase();
                } catch (Exception e) {
                    e.printStackTrace();
                    handler.sendEmptyMessage(UPDATE_UI);
                }
                break;
            case R.id.scan_posi:
                scan(R.id.scan_posi);
                break;

            case R.id.scan_obj:
                scan(R.id.scan_obj);
                break;

            case R.id.helper:
                if ((!isScanningPosition) && (!isScanningObj)) {
                    showHelperDialog();
                }
                break;

            case R.id.submit_task:
                try {
                    if (Integer.valueOf(TvScanNumber.getText().toString()) == saNumber) {
                        upload();
                    } else if (Integer.valueOf(TvScanNumber.getText().toString()) == 0) {
                        alert = new AlertDialog.Builder(this).setTitle("提交提示")
                                .setMessage("没有扫描到标签，不能提交")
                                .setPositiveButton("确定", new DialogInterface.OnClickListener() {
                                    public void onClick(DialogInterface dialog, int which) {

                                    }
                                });
                    } else {
                        // 初始化提交提示框
                        alert = new AlertDialog.Builder(this).setTitle("提交提示")
                                .setMessage("有盘亏，是否需要提交？")
                                .setPositiveButton("确定", new DialogInterface.OnClickListener() {
                                    public void onClick(DialogInterface dialog, int which) {
                                        try {
                                            upload();
                                        } catch (Exception e) {
                                            // do nothing
                                        }
                                    }
                                }).setNegativeButton("取消", null);
                    }
                    alert.show();
                } catch (Exception e) {
                    // TODO Auto-generated catch block
                    e.printStackTrace();
                }
                break;

            default:
                break;
        }
    }

    public void scan(int buttonid) {
        scanButtonId = buttonid;
        if (buttonid == R.id.scan_posi) {
            if (isScanningObj) {
                Toast.makeText(getApplicationContext(), "请先停止扫描实物！", Toast.LENGTH_SHORT).show();
                return;
            }
            if (!isScanningPosition) {
                //开始扫描货架
                try {
//					reader.startScan();
                    reader.startRead();
                } catch (Exception e) {
                    e.printStackTrace();
                    return;
                }
                setButtonState(BtnScanPosition, true, "再按停止(F1)");
                setButtonState(BtnScanObj, false, null);
                setButtonState(BtnHelper, false, null);
                setButtonState(BtnSubmit, false, null);
                isScanningPosition = true;

//				showScanningDialog();
            } else if (isScanningPosition) {
                //停止扫描货架
                setButtonState(BtnScanPosition, true, "扫描货架(F1)");
                setButtonState(BtnScanObj, true, null);
                setButtonState(BtnHelper, true, null);
                setButtonState(BtnSubmit, true, null);
                isScanningPosition = false;
//				reader.stopScan();
                reader.stopRead();
            }
        } else if (buttonid == R.id.scan_obj) {
            if (isScanningPosition) {
                Toast.makeText(getApplicationContext(), "请先停止扫描货架！", Toast.LENGTH_SHORT).show();
                return;
            }
            if (!isScanningObj) {
//				if(EtPosition.getText().toString().length()==0){
//					Toast.makeText(getApplicationContext(), "货架位为空，请先扫描货架位！", Toast.LENGTH_SHORT).show();
//					return;
//				}
                //开始扫描实物
                try {
//					reader.startScan();
                    scan = true;
                    reader.startRead();
                } catch (Exception e) {
                    e.printStackTrace();
                    return;
                }
                setButtonState(BtnScanObj, true, "再按停止(F2)");
                setButtonState(BtnScanPosition, false, null);
                setButtonState(BtnHelper, false, null);
                setButtonState(BtnSubmit, false, null);
                isScanningObj = true;

                showScanningDialog();
            } else {
                //停止扫描实物
                setButtonState(BtnScanObj, true, "扫描实物(F2)");
                setButtonState(BtnScanPosition, true, null);
                setButtonState(BtnHelper, true, null);
                setButtonState(BtnSubmit, true, null);
                isScanningObj = false;
//				reader.stopScan();
                reader.stopRead();
            }
        }
    }

    public void setButtonState(Button btn, boolean enable, String text) {
        btn.setEnabled(enable);
        if (text != null) {
            btn.setText(text);
        }

    }

    /**
     *
     */
//	public void MyUtil(Map<String,String> datamap){
//		String codes="";
//		Iterator it = datamap.entrySet().iterator();
//		while(it.hasNext()){
//			Entry<String,Object> entry = (Entry)it.next();
//			Object oj = entry.getKey();
//			String value = oj.toString();
//			codes+=value+"_010101_"+"LiLei#";
//		}
//		FileUtil.EXTERNAL_STORAGE_AppendTextToFile(codes, "PAB", "codes.txt");
//	}

    /**
     * this method use to get two type of data.
     * one is the tag had been read in the database.
     * the other is all the tags of a task.
     * both of them will store in a Map
     */
    public void getDataMap() {
        String scanedDataSql = InventoryUtil.getAllSpotScanedSQLCondition(id);
        ArrayList<CheckPlanBean> scaned_list = dbfactory.getMatchTaskNoTagsForSpotCheckPlan(scanedDataSql);
        for (CheckPlanBean obj : scaned_list) {
            scanedDataMap.put(obj.getTag_id(), obj.getTag_id());
        }

        String allDataSql = InventoryUtil.getAllTotalSQLCondition(id);
        ArrayList<CheckPlanBean> all_list = dbfactory.getMatchTaskNoTagsForSpotCheckPlan(allDataSql);
        for (CheckPlanBean obj : all_list) {
            allDataMap.put(obj.getTag_id(), obj.getTag_id());
        }
    }

    public int compareDataMaps() {
        int counter = 0;
//		Iterator it = dataMap.entrySet().iterator();
        Iterator<String> keys = dataMap.keySet().iterator();
        while (keys.hasNext()) {
//			Entry<String,Object> entry = (Entry)it.next();
            String key = keys.next();
//			Object oj = entry.getKey();
//			String value = oj.toString();
            if (allDataMap.containsKey(key) && !(scanedDataMap.containsKey(key))) {
                counter++;
            }
        }
        return counter;
    }

    /**
     * show the scanning dialog.
     * tags counter must be initialized.
     * timer1 send message to main thread that updates the  dialog's time count.
     */
    public void showScanningDialog() {
        final DialogInventoryScanning scanningDialog = new DialogInventoryScanning(this);
        //scanningDialog.requestWindowFeature(Window.FEATURE_NO_TITLE);
        scanningDialog.requestWindowFeature(Window.FEATURE_NO_TITLE);
        scanningDialog.setCancelable(false);
        scanningDialog.show();
        if (dataMap != null) {
            DialogInventoryScanning.setTagsCount("标签数量：" + String.valueOf(dataMap.size()));
        }
        scanningDialog.setOnClicklistener(new DialogInventoryScanning.OnClickListener() {

            public void stop() {
                // TODO Auto-generated method stub
                //stop time counter
                timer1.interrupt();
                //reset the buttons,reset read state and stop reader
                scan(scanButtonId);
                //close the count dialog
                scanningDialog.dismiss();
//				MyUtil(dataMap);
                try {
                    compareData();
                } catch (Exception e) {
                    // TODO Auto-generated catch block
                    e.printStackTrace();
                }
            }

        });
        timer1 = new Thread() {
            int i = 0;

            @Override
            public void run() {
                // TODO Auto-generated method stub
                super.run();

                while (!Thread.currentThread().isInterrupted()) {

                    Messager.send(handler, UPDATE_UI_SCANNINGDIALOG, String.valueOf(i));
                    i++;
                    try {
                        Thread.sleep(1000);
                        //handler.sendEmptyMessage(TIMER_SEND_CMD);
                    } catch (InterruptedException e) {
                        // TODO Auto-generated catch block
                        e.printStackTrace();
                        Log.e("stop1", "timer1 stop!");
                        Thread.currentThread().interrupt();
                    }
                }
            }
        };
        timer1.start();

    }

    public void showSettingDialog(ArrayList<InventoryPosition> positionlist) {
        final DialogInventorySetting confirmDialog = new DialogInventorySetting(this);

        confirmDialog.position_list = positionlist;//dbfactory.getPositionsByTaskId(id);
        confirmDialog.requestWindowFeature(Window.FEATURE_NO_TITLE);
        confirmDialog.show();
        //
//    	confirmDialog.setListViewState(true);
        confirmDialog.isSelectAll = isSelectAll;
        confirmDialog.position = settingPosition;
        confirmDialog.isShowAll = isShowAll;
        confirmDialog.state = settingState;
        confirmDialog.position_index = position_index;
        confirmDialog.initPositionListView();
        confirmDialog.setOnClicklistener(new DialogInventorySetting.OnClickListener() {

            public void save() {
                // TODO Auto-generated method stub
                isSelectAll = confirmDialog.isSelectAll;
                settingPosition = confirmDialog.position;
                isShowAll = confirmDialog.isShowAll;
                settingState = confirmDialog.state;
                position_index = confirmDialog.position_index;

                confirmDialog.dismiss();
                //showSelectInfo(InventoryUtil.getSelectedInfo(isSelectAll, settingPosition, isShowAll, settingState));
                //start the thread to load data from database;
                InventoryUtil.startLoadingAnimate(ANIMATION_loadingCon, ANIMATION_loadingAnimation, ANIMATION_loadingView, ANIMATION_loadingInfo, INFO_loadingdata);
                try {
                    tTotalSql = InventoryUtil.getSelectScanSQLCondition(id, isSelectAll, settingPosition, isShowAll, settingState);
                    getDataFromDataBase(tTotalSql);
                } catch (Exception e) {
                    // TODO Auto-generated catch block
                    e.printStackTrace();
                }
            }


            public void onClickSelectAllPositions() {
                // TODO Auto-generated method stub

            }

            public void onClickSelectOnePosition() {
                // TODO Auto-generated method stub
                Toast.makeText(getApplicationContext(), "right click ", Toast.LENGTH_SHORT).show();

            }
        });
    }


    public void showSelectInfo() {
//		TvListInfo
//		TvSelectConditionNumber
//		TvSelectAllNumber
        TvListInfo.setText(InventoryUtil.getSelectedInfo(isSelectAll, settingPosition, isShowAll, settingState));
        int scNumber = dbfactory.getSpotNumber(InventoryUtil.getSelectScanSQLCondition(id, isSelectAll, settingPosition, isShowAll, settingState));
        saNumber = dbfactory.getSpotNumber(InventoryUtil.getSelectTotalSQLCondition(id, isSelectAll, settingPosition, isShowAll, settingState));
        TvSelectConditionNumber.setText(String.valueOf(scNumber));
        TvSelectAllNumber.setText("个，共" + String.valueOf(saNumber) + "个");
        if (settingState.equals("1") && isShowAll == false) {
            //盘点过的
            RLInfo.setBackgroundColor(Color.rgb(198, 240, 163));
            TvSelectConditionNumber.setTextColor(Color.rgb(97, 158, 5));
        } else if (settingState.equals("0") && isShowAll == false) {
            //未盘点的
//			RLInfo.setBackgroundColor(Color.rgb(250,145,150));
            RLInfo.setBackgroundColor(Color.rgb(244, 204, 204));
            TvSelectConditionNumber.setTextColor(Color.rgb(245, 8, 20));
        } else {
            //其他
            RLInfo.setBackgroundColor(Color.rgb(255, 220, 130));
            TvSelectConditionNumber.setTextColor(Color.BLACK);
        }
    }

    public void showTaskScanState() {
        String taskScanNumber = InventoryUtil.getAllSpotScanedSQLCondition(id);
        String taskTotalNumebr = InventoryUtil.getAllTotalSQLCondition(id);

        TvScanNumber.setText(String.valueOf(dbfactory.getSpotNumber(taskScanNumber)));
        TvTotalNumber.setText(String.valueOf(dbfactory.getSpotNumber(taskTotalNumebr)));
    }


    public void showHelperDialog() {
        final DialogHelper hDialog = new DialogHelper(this);
        hDialog.requestWindowFeature(Window.FEATURE_NO_TITLE);
        hDialog.show();
    }

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        // TODO Auto-generated method stub
        super.onCreate(savedInstanceState);
        id = getIntent().getStringExtra("id");
        name = getIntent().getStringExtra("name");
        planstate = getIntent().getStringExtra("planstate");
        moduleType = getIntent().getStringExtra("moduleType");
        scan = false;
        setContentView(R.layout.activity_physical_samping_detail);
        initView();
        InventoryUtil.startLoadingAnimate(ANIMATION_loadingCon, ANIMATION_loadingAnimation, ANIMATION_loadingView, ANIMATION_loadingInfo, INFO_loadingdata);
        initData();
//		initReader();
        init();
    }


    public void initView() {
        // TODO Auto-generated method stub
        ANIMATION_loadingCon = (RelativeLayout) findViewById(R.id.loading_con);
        ANIMATION_loadingView = (View) findViewById(R.id.directsend_loading_view);
        ANIMATION_loadingAnimation = (AnimationDrawable) ANIMATION_loadingView.getBackground();
        ANIMATION_loadingInfo = (TextView) findViewById(R.id.loading_info);
        llBottom = (LinearLayout)findViewById(R.id.ll_bottom);
        LvList = (ListView) findViewById(R.id.list);
        BtnBack = (Button) findViewById(R.id.back);
        BtnBack.setOnClickListener(this);
        TvInfo = (TextView) findViewById(R.id.info);
        TvInfo.setText(name);
        title = (TextView) findViewById(R.id.title);
        title.setText("实物抽检明细");
        ImgBtn = (ImageButton) findViewById(R.id.setting_menu);
        ImgBtn.setOnClickListener(this);

        RLInfo = (RelativeLayout) findViewById(R.id.ListInfo);
        TvListInfo = (TextView) findViewById(R.id.list_info);
        TvSelectConditionNumber = (TextView) findViewById(R.id.cnumber);
        TvSelectAllNumber = (TextView) findViewById(R.id.anumber);

        EtPosition = (EditText) findViewById(R.id.position);
        EtPosition.setEnabled(true);
        BtnScanPosition = (Button) findViewById(R.id.scan_posi);
        BtnScanObj = (Button) findViewById(R.id.scan_obj);
        BtnHelper = (Button) findViewById(R.id.helper);
        BtnSubmit = (Button) findViewById(R.id.submit_task);
        TvScanNumber = (TextView) findViewById(R.id.scan_number);
        TvTotalNumber = (TextView) findViewById(R.id.total_number);

        BtnScanPosition.setOnClickListener(this);
        BtnScanObj.setOnClickListener(this);
        BtnHelper.setOnClickListener(this);
        BtnSubmit.setOnClickListener(this);

        LvList.setClickable(true);
        LvList.setOnItemClickListener(new AdapterView.OnItemClickListener() {
            public void onItemClick(AdapterView<?> arg0, View arg1, int arg2,
                                    long arg3) {
                CheckPlanBean acc = (CheckPlanBean) LvList.getItemAtPosition(arg2);
                if (!acc.getState().equals("1")) {
                    //Toast.makeText(getApplicationContext(),acc.getTag_id(),1000).show();
                    Intent in = new Intent(PhysicalSamplingDetailActivity.this, PhotoActivity.class);
                    in.putExtra("taskid", id);
                    in.putExtra("name", name);
                    in.putExtra("rfidcode", acc.getTag_id());
                    in.putExtra("planid", acc.getPlanid());
                    in.putExtra("businessId", acc.getBusinessId());
//                    in.putExtra("checkType",acc.getCheckType());
                    in.putExtra("moduleType", moduleType);
                    startActivity(in);
                    finish();
                }
            }
        });

    }

    public void initData() {
        // TODO Auto-generated method stub
        // TODO Auto-generated method stub
        dbfactory = new PLBigDBFactory(getApplicationContext());
        tagsAdapter = new PhysicalSamplingDetailAdapter(getApplication(), tags_list,taskStatus);
        tagsAdapter.setonClickCallback(onClickCallback);
        LvList.setAdapter(tagsAdapter);
        try {
            tTotalSql = InventoryUtil.getAllTotalSQLCondition(id);
            getDataFromDataBase(tTotalSql);
        } catch (Exception e) {
            // TODO Auto-generated catch block
            e.printStackTrace();
            handler.sendEmptyMessage(UPDATE_UI);
        }
        //check if this task finished.
        //if finished,disable the button panel.
        String iType = new PLBigDBFactory(getApplicationContext()).getSpotInventoryState(id);
        checkType = new PLBigDBFactory(getApplicationContext()).getSpotInventoryCheckType(id);

        if (iType.equals("2")) {
            isFunctionKeyClickable = false;
            BtnScanPosition.setEnabled(false);
            BtnScanObj.setEnabled(false);
            BtnHelper.setEnabled(false);
            BtnSubmit.setEnabled(false);
            EtPosition.setEnabled(false);
            TvInfo.setText(name + "[已完成]");
            TvInfo.setBackgroundColor(Color.rgb(34, 153, 188));
        }
    }

    public void initReader() {
        // TODO Auto-generated method stub
//		reader = new ReaderUtil(getApplicationContext(),handler,28);
        reader = new RfidReader(getApplicationContext(), handler, 28, 10);

    }

    public void download() throws Exception {
        // TODO Auto-generated method stub

    }

    public void writeDataToDatabase() throws Exception {
        // TODO Auto-generated method stub

    }

    public void getDataFromDataBase(String sql) throws Exception {
        // TODO Auto-generated method stub
        final String ssql = sql;
        new Thread() {
            @Override
            public void run() {
                // TODO Auto-generated method stub
                super.run();
                ArrayList<CheckPlanBean> tags_list = dbfactory.getMatchTaskNoTagsForSpotCheckPlan(ssql);
                getDataMap();
                Messager.send(handler, GETDATAFROMDB_RETURN, tags_list);
            }


        }.start();


    }

    public void getPositionScanInfoFromDataBase() {
        new Thread() {
            @Override
            public void run() {
                // TODO Auto-generated method stub
                super.run();
                ArrayList<InventoryPosition> position_scan_info_list = dbfactory.getPositionsBySpotTaskId(id);
                Messager.send(handler, GETPOSITIONSINFOFROMDB_RETURN, position_scan_info_list);
            }


        }.start();
    }

    /**
     * This method use tags-scan to update tags-task.
     * It will be used in two place.
     * one is a timer thread will called it every several seconds.
     * the other is the stop function call it when you stop reading.
     * so,the important thing is how to tell main thread I had finished the job for whom.
     * here i use isScanningObj.
     */
    public void compareData() throws Exception {
        //loading animation
        InventoryUtil.startLoadingAnimate(ANIMATION_loadingCon, ANIMATION_loadingAnimation,
                ANIMATION_loadingView, ANIMATION_loadingInfo, INFO_loadingdata);
        // TODO Auto-generated method stub
        new Thread() {
            @Override
            public void run() {
                // TODO Auto-generated method stub
                super.run();
                Iterator it = dataMap.entrySet().iterator();
                ArrayList<String> mylist = new ArrayList<String>();
                String[] tags = new String[mylist.size()];
                // Map convert to ArrayList
                while (it.hasNext()) {
                    Map.Entry<String, Object> entry = (Map.Entry) it.next();
                    Object oj = entry.getKey();
                    mylist.add(oj.toString());
                }
                // ArrayList convert to String[]
                tags = (String[]) mylist.toArray(tags);

                // run update method in this thread.
                // when finished, told main thread.(case UPDATETASKOBJSTATE_RETURN)
                // when exception happened,also told main thread.(case UPDATE_UI)
                // oh,another thing is important.when you click read button.it means missions started.
                // so you need to set table:plan_info state=1.
                // 1 means inventorying.
                try {
                    dbfactory.updateSpotCheckPlanTagsState(id, tags, EtPosition.getText().toString(), "2");
                    dbfactory.updateSpotInventoryTaskState(id, "0", "1");
                    handler.sendEmptyMessage(STOPREADING_UPDATETASKOBJSTATE_RETURN);
                } catch (Exception e) {
                    Toast.makeText(getApplicationContext(), "更新失败", Toast.LENGTH_SHORT).show();
                    handler.sendEmptyMessage(UPDATE_UI);
                }
            }

        }.start();

    }

    public void upload() throws Exception {
        // TODO Auto-generated method stub
        if ((!isScanningPosition) && (!isScanningObj)) {
            InventoryUtil.startLoadingAnimate(ANIMATION_loadingCon, ANIMATION_loadingAnimation,
                    ANIMATION_loadingView, ANIMATION_loadingInfo, INFO_uploading);
            new Thread() {
                @Override
                public void run() {
                    // TODO Auto-generated method stub
                    super.run();
                    try {
                        Context mContext = getApplicationContext();
                        List<CheckPlanUpload> checkPlans = new PLBigDBFactory(mContext).getSpotInventoryUploads(id);
                        if (checkPlans.size() == 0) {
                            handler.sendEmptyMessage(UPDATE_UI);
                            return;
                        }
//						String upLoad_xml=new CheckParser(mContext).serialize_up_check_plan(checkPlans);
                        IpMacManager im = new IpMacManager(mContext);
                        Bill2UploadBean upload = new Bill2UploadBean();
                        upload.setIpAddr(im.getLocalHostIp());
                        upload.setOrgId(LoginResponseLab.get(getApplicationContext()).getLoginResponse().getOrgId());
                        upload.setUserId(LoginResponseLab.get(getApplicationContext()).getLoginResponse().getUserId());
                        upload.setToken(LoginResponseLab.get(getApplicationContext()).getLoginResponse().getToken());
                        upload.setUsername(LoginResponseLab.get(getApplicationContext()).getLoginResponse().getUsername());
                        upload.setPlanid(checkPlans.get(0).getPlan_id());
                        upload.setCheckType(checkType);
                        ArrayList<String> temp = new ArrayList<String>();
                        temp.add(checkPlans.get(0).getPwinds());
                        upload.setPawnids(temp);
                        String upLoad_xml = JSON.toJSONString(upload);
                        Log.e("盘点任务上传的数据", upLoad_xml);
                        Tools.writeLog(getApplicationContext(), "[上传][盘点任务：" + id + "]" + upLoad_xml + "\n\n");
                        LoginResponse LoginRes = LoginResponseLab.get(getApplicationContext()).getLoginResponse();//登陆信息获取
                        RequestThreadSix reqcheckplan = new RequestThreadSix(
                                "inXml",
                                upLoad_xml,
                                "http://com/znwg/server/mobile/MobileService/",
                                "spotCheckplanUpload",
                                LoginRes.getIp(),
                                handler,
                                UPLOAD_RETURN);
                        reqcheckplan.start();

                    } catch (Exception e) {
                        e.printStackTrace();
                        handler.sendEmptyMessage(UPDATE_UI);
                    }
                }
            }.start();
        }
    }

    public void checkExit() {
        // TODO Auto-generated method stub
        // TODO Auto-generated method stub
        if (InventoryUtil.isLoadingShowing(ANIMATION_loadingCon, ANIMATION_loadingAnimation,
                ANIMATION_loadingView) || isScanningPosition || isScanningObj) {
            if (isScanningPosition || isScanningObj) {
                Toast.makeText(getApplicationContext(), INFO_scanning_cannot_back, Toast.LENGTH_SHORT).show();
            } else {
                Toast.makeText(getApplicationContext(), INFO_wait, Toast.LENGTH_SHORT).show();
            }
        } else {
            InventoryUtil.startLoadingAnimate(ANIMATION_loadingCon, ANIMATION_loadingAnimation,
                    ANIMATION_loadingView, ANIMATION_loadingInfo, INFO_exitting);
            new Thread() {

                @Override
                public void run() {
                    // TODO Auto-generated method stub
                    super.run();
                    if (reader != null) {
                        reader.closeDevice();
                        reader.powerDown();
                    } else {
                        handler.sendEmptyMessage(EXIT);
                        return;
                    }
                    int counter = 1;
                    while (!Thread.currentThread().isInterrupted() && (0 != counter)) {
                        try {
                            Thread.sleep(500);
                            counter--;
                        } catch (InterruptedException e) {
                            // TODO Auto-generated catch block
                            e.printStackTrace();
                        }
                    }
                    handler.sendEmptyMessage(EXIT);
                }

            }.start();

        }
    }

    public void startAnotherActivity(String arg1, String arg2) throws Exception {
        // TODO Auto-generated method stub

    }

    public int getNumberFromDataBase(String sql) throws Exception {
        // TODO Auto-generated method stub
        //return dbfactory.getNumber(select_number_condition);
        return 0;
    }

    @Override
    protected void onDestroy() {
        // TODO Auto-generated method stub
        super.onDestroy();
//		reader.closeDevice();
//		reader.powerDown();

    }

    @Override
    protected void onPause() {
        // TODO Auto-generated method stub
        super.onPause();
        releaseWakeLock();

    }

    @Override
    protected void onResume() {
        // TODO Auto-generated method stub
        super.onResume();
        acquireWakeLock();
    }

    public void init() {
        new Thread() {

            @Override
            public void run() {
                // TODO Auto-generated method stub
                super.run();
                initReader();
                reader.openDevice();
                reader.powerOn();
            }
        }.start();
    }

    private void acquireWakeLock() {
        if (wakeLock == null) {
            //Logger.d("Acquiring wake lock");
            PowerManager pm = (PowerManager) getSystemService(Context.POWER_SERVICE);
            wakeLock = pm.newWakeLock(PowerManager.SCREEN_DIM_WAKE_LOCK, this.getClass().getCanonicalName());
            wakeLock.acquire();
        }

    }

    private void releaseWakeLock() {
        if (wakeLock != null && wakeLock.isHeld()) {
            wakeLock.release();
            wakeLock = null;
        }

    }

    PhysicalSamplingDetailAdapter.OnClickCallback onClickCallback = new PhysicalSamplingDetailAdapter.OnClickCallback() {
        @Override
        public void onCallback(int size) {
            CheckPlanBean acc = (CheckPlanBean) LvList.getItemAtPosition(size);
            if (!acc.getState().equals("1")) {
                //Toast.makeText(getApplicationContext(),acc.getTag_id(),1000).show();
                Intent in = new Intent(PhysicalSamplingDetailActivity.this, PhotoActivity.class);
                in.putExtra("taskid", id);
                in.putExtra("name", name);
                in.putExtra("rfidcode", acc.getTag_id());
                in.putExtra("planid", acc.getPlanid());
                in.putExtra("businessId", acc.getBusinessId());
//                    in.putExtra("checkType",acc.getCheckType());
                in.putExtra("moduleType", moduleType);
                startActivity(in);
                finish();
            }
        }
    };
}