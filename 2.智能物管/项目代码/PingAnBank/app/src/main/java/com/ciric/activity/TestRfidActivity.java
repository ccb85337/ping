package com.ciric.activity;

import java.util.ArrayList;
import java.util.HashMap;

import com.ciric.util.RfidNewReader;
import com.rscja.deviceapi.RFIDWithUHFUART;
import com.rscja.deviceapi.entity.UHFTAGInfo;
//import com.rscja.deviceapi.RFIDWithUHF;

import android.app.Activity;
import android.graphics.drawable.BitmapDrawable;
import android.os.Bundle;
import android.os.Handler;
import android.os.Message;
import android.text.TextUtils;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.view.WindowManager;
import android.view.View.OnClickListener;
import android.widget.AdapterView;
import android.widget.Button;
import android.widget.CheckBox;
import android.widget.CompoundButton;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.ListView;
import android.widget.PopupWindow;
import android.widget.RadioButton;
import android.widget.RadioGroup;
import android.widget.SimpleAdapter;
import android.widget.Spinner;
import android.widget.TextView;
import android.widget.AdapterView.OnItemSelectedListener;
import android.widget.RadioGroup.OnCheckedChangeListener;
import android.widget.Toast;

public class TestRfidActivity extends BaseActivity {

//    private boolean loopFlag = false;
//    private int inventoryFlag = 2;
//    private LinearLayout llQValue;
//    Handler handler;
//    private ArrayList<HashMap<String, String>> tagList;
//    SimpleAdapter adapter;
//
//    Button BtClear;
//    TextView tv_count;
//    RadioGroup RgInventory;
//    RadioButton RbInventorySingle;
//    RadioButton RbInventoryAnti;
//    Button BtInventory;
//    ListView LvTags;
//    Button setFilter;
//    byte initQ;
//    PopupWindow popFilter;
//    private EditText et_between;
//    private LinearLayout llContinuous;
//    private HashMap<String, String> map;
//    private RfidNewReader reader;
//    //	private RFIDWithUHF mReader;
//    private RFIDWithUHFUART mReader;
//
//    public void onCreate(Bundle savedInstanceState) {
//        super.onCreate(savedInstanceState);
//        setContentView(R.layout.activity_testrfid);
//
//        initViewAndData();
//    }
//
//    private void initViewAndData() {
//        reader = new RfidNewReader(this, handler, 28, 10);
//        mReader = reader.getReader();
//        tagList = new ArrayList<HashMap<String, String>>();
//        setFilter = (Button) findViewById(R.id.btnSetFilter);
//        BtClear = (Button) findViewById(R.id.BtClear);
//        tv_count = (TextView) findViewById(R.id.tv_count);
//        RgInventory = (RadioGroup) findViewById(R.id.RgInventory);
//        RbInventorySingle = (RadioButton) findViewById(R.id.RbInventorySingle);
//        RbInventoryAnti = (RadioButton) findViewById(R.id.RbInventoryAnti);
//        BtInventory = (Button) findViewById(R.id.BtInventory);
//        LvTags = (ListView) findViewById(R.id.LvTags);
//        et_between = (EditText) findViewById(R.id.et_between);
//        llContinuous = (LinearLayout) findViewById(R.id.llContinuous);
//
//        adapter = new SimpleAdapter(this, tagList, R.layout.listtag_items,
//                new String[]{"tagUii", "tagLen", "tagCount", "tagRssi"},
//                new int[]{R.id.TvTagUii, R.id.TvTagLen, R.id.TvTagCount,
//                        R.id.TvTagRssi});
//
//        setFilter.setOnClickListener(new btnfilterClicklistener());
//        BtClear.setOnClickListener(new BtClearClickListener());
//        RgInventory
//                .setOnCheckedChangeListener(new RgInventoryCheckedListener());
//
//        BtInventory.setOnClickListener(new BtInventoryClickListener());
//
//        llQValue = (LinearLayout) findViewById(R.id.llQValue);
//
//        LvTags.setAdapter(adapter);
//        clearData();
//
//        Log.i("MY", "UHFReadTagFragment.EtCountOfTags=" + tv_count.getText());
//
//        handler = new Handler() {
//
//            @Override
//            public void handleMessage(Message msg) {
//                String result = msg.obj + "";
//                String[] strs = result.split("@");
//                addEPCToList(strs[0], strs[1]);
//            }
//        };
//    }
//
//    /**
//     * 添加EPC到列表中
//     *
//     * @param epc
//     */
//    private void addEPCToList(String epc, String rssi) {
//        if (!TextUtils.isEmpty(epc)) {
//            int index = checkIsExist(epc);
//            map = new HashMap<String, String>();
//            map.put("tagUii", epc);
//            map.put("tagCount", String.valueOf(1));
//            map.put("tagRssi", rssi);
//            if (index == -1) {
//                tagList.add(map);
//                LvTags.setAdapter(adapter);
//                tv_count.setText("" + adapter.getCount());
//            } else {
//                int tagcount = Integer.parseInt(
//                        tagList.get(index).get("tagCount"), 10) + 1;
//                map.put("tagCount", String.valueOf(tagcount));
//                tagList.set(index, map);
//            }
//            adapter.notifyDataSetChanged();
//        }
//    }
//
//    public class BtClearClickListener implements OnClickListener {
//
//        @Override
//        public void onClick(View v) {
//            clearData();
//        }
//    }
//
//    private void clearData() {
//        tv_count.setText("0");
//        tagList.clear();
//        Log.i("MY", "tagList.size " + tagList.size());
//        adapter.notifyDataSetChanged();
//    }
//
//    public class RgInventoryCheckedListener implements OnCheckedChangeListener {
//
//        @Override
//        public void onCheckedChanged(RadioGroup group, int checkedId) {
//            llQValue.setVisibility(View.GONE);
//            llContinuous.setVisibility(View.GONE);
//            if (checkedId == RbInventorySingle.getId()) {
//                // 单步识别
//                inventoryFlag = 0;
//            } else {
//                // 防碰撞识别
//                inventoryFlag = 2;
//                llContinuous.setVisibility(View.VISIBLE);
//                llQValue.setVisibility(View.VISIBLE);
//            }
//        }
//    }
//
//    public class QItemSelectedListener implements OnItemSelectedListener {
//
//        @Override
//        public void onItemSelected(AdapterView<?> parent, View view,
//                                   int position, long id) {
//
//        }
//
//        @Override
//        public void onNothingSelected(AdapterView<?> parent) {
//
//        }
//    }
//
//    public class btnfilterClicklistener implements OnClickListener {
//
//        @Override
//        public void onClick(View v) {
//
//            if (popFilter == null) {
//                View viewPop = LayoutInflater.from(TestRfidActivity.this)
//                        .inflate(R.layout.popwindow_filter, null);
//                popFilter = new PopupWindow(viewPop,
//                        WindowManager.LayoutParams.MATCH_PARENT,
//                        WindowManager.LayoutParams.WRAP_CONTENT, true);
//
//                popFilter.setTouchable(true);
//                popFilter.setOutsideTouchable(true);
//                popFilter
//                        .setSoftInputMode(WindowManager.LayoutParams.SOFT_INPUT_ADJUST_RESIZE);
//                popFilter.setBackgroundDrawable(new BitmapDrawable());
//
//                final EditText etLen = (EditText) viewPop
//                        .findViewById(R.id.etLen);
//                final EditText etPtr = (EditText) viewPop
//                        .findViewById(R.id.etPtr);
//                final EditText etData = (EditText) viewPop
//                        .findViewById(R.id.etData);
//                final RadioButton rbEPC = (RadioButton) viewPop
//                        .findViewById(R.id.rbEPC);
//                final RadioButton rbTID = (RadioButton) viewPop
//                        .findViewById(R.id.rbTID);
//                final RadioButton rbUser = (RadioButton) viewPop
//                        .findViewById(R.id.rbUser);
//                final Button btSet = (Button) viewPop.findViewById(R.id.btSet);
//
//                btSet.setOnClickListener(new OnClickListener() {
//                    @Override
//                    public void onClick(View view) {
//                        String filterBank = "UII";
//                        if (rbEPC.isChecked()) {
//                            filterBank = "UII";
//                        } else if (rbTID.isChecked()) {
//                            filterBank = "TID";
//                        } else if (rbUser.isChecked()) {
//                            filterBank = "USER";
//                        }
//                        if (etLen.getText().toString() == null
//                                || etLen.getText().toString().isEmpty()) {
//                            Toast.makeText(TestRfidActivity.this, "数据长度不能为空",
//                                    Toast.LENGTH_SHORT).show();
//                            return;
//                        }
//                        if (etPtr.getText().toString() == null
//                                || etPtr.getText().toString().isEmpty()) {
//                            Toast.makeText(TestRfidActivity.this, "起始地址不能为空",
//                                    Toast.LENGTH_SHORT).show();
//                            return;
//                        }
//                        int ptr = toInt(etPtr.getText().toString(), 0);
//                        int len = toInt(etLen.getText().toString(), 0);
//                        String data = etData.getText().toString().trim();
//                        if (len > 0) {
//                            String rex = "[\\da-fA-F]*"; // 匹配正则表达式，数据为十六进制格式
//                            if (data == null || data.isEmpty()
//                                    || !data.matches(rex)) {
//                                Toast.makeText(TestRfidActivity.this,
//                                        "过滤的数据必须是十六进制数据", Toast.LENGTH_SHORT)
//                                        .show();
//                                // mContext.playSound(2);
//                                return;
//                            }
//
////                            if (mReader.setFilter(RFIDWithUHF.BankEnum.valueOf(filterBank), ptr, len, data, false)) {
////                            } else {
////                                Toast.makeText(TestRfidActivity.this, "失败",
////                                        Toast.LENGTH_SHORT).show();
////                                // mContext.playSound(2);
////                            }
//                            if (mReader.setFilter(RFIDWithUHFUART.Bank_RESERVED, ptr, len, data)) {
//
//                            } else {
//                                Toast.makeText(TestRfidActivity.this, "失败",
//                                        Toast.LENGTH_SHORT).show();
//                                // mContext.playSound(2);
//                            }
//                        } else {
//                            // 禁用过滤
//                            String dataStr = "";
////                            if (mReader.setFilter(RFIDWithUHF.BankEnum.valueOf("UII"), 0, 0, dataStr, false) && mReader.setFilter(RFIDWithUHF.BankEnum.valueOf("TID"), 0, 0, dataStr, false) && mReader.setFilter(RFIDWithUHF.BankEnum.valueOf("USER"), 0, 0, dataStr, false)) {
////
////                            } else {
////
////                                Toast.makeText(TestRfidActivity.this, "失败",Toast.LENGTH_SHORT).show();
////                            }
//
//							if (mReader.setFilter(RFIDWithUHFUART.Bank_EPC, 0, 0, dataStr) && mReader.setFilter(RFIDWithUHFUART.Bank_TID, 0, 0, dataStr) && mReader.setFilter(RFIDWithUHFUART.Bank_USER, 0, 0, dataStr)) {
//
//							} else {
//
//								Toast.makeText(TestRfidActivity.this, "失败",Toast.LENGTH_SHORT).show();
//							}
//                        }
//                    }
//                });
//                CheckBox cb_filter = (CheckBox) viewPop
//                        .findViewById(R.id.cb_filter);
//                rbEPC.setOnClickListener(new OnClickListener() {
//                    @Override
//                    public void onClick(View view) {
//                        if (rbEPC.isChecked()) {
//                            etPtr.setText("32");
//                        }
//                    }
//                });
//                rbTID.setOnClickListener(new OnClickListener() {
//                    @Override
//                    public void onClick(View view) {
//                        if (rbTID.isChecked()) {
//                            etPtr.setText("0");
//                        }
//                    }
//                });
//                rbUser.setOnClickListener(new OnClickListener() {
//                    @Override
//                    public void onClick(View view) {
//                        if (rbUser.isChecked()) {
//                            etPtr.setText("0");
//                        }
//                    }
//                });
//
//                cb_filter
//                        .setOnCheckedChangeListener(new CompoundButton.OnCheckedChangeListener() {
//
//                            @Override
//                            public void onCheckedChanged(
//                                    CompoundButton buttonView, boolean isChecked) {
//                                // TODO Auto-generated method stub
//                                if (isChecked) { // 启用过滤
//
//                                } else { // 禁用过滤
//
//                                }
//                                popFilter.dismiss();
//                            }
//                        });
//
//            }
//            if (popFilter.isShowing()) {
//                popFilter.dismiss();
//                popFilter = null;
//            } else {
//                popFilter.showAsDropDown(v);
//            }
//
//        }
//    }
//
//    public class BtInventoryClickListener implements OnClickListener {
//
//        @Override
//        public void onClick(View v) {
//            readTag();
//        }
//    }
//
//    private void readTag() {
//        if (!CrashApplication.isNewDevice) {
//            return;
//        }
//        if (BtInventory.getText().equals("Start"))// 识别标签
//        {
//            // 开启同时寻EPC和TID
//            switch (inventoryFlag) {
//                case 0:// 单步
//                {
//
////                    String strUII = mReader.inventorySingleTag();
//                    UHFTAGInfo res = mReader.inventorySingleTag();
////                    if (!TextUtils.isEmpty(strUII)) {
////                        String strEPC = mReader.convertUiiToEPC(strUII);
////                        addEPCToList(strEPC, "N/A");
////
////                        tv_count.setText("" + adapter.getCount());
////                    } else {
////                        Toast.makeText(this, "失败", Toast.LENGTH_SHORT).show();
////
////                    }
//
//					if (!TextUtils.isEmpty(res.toString())) {
//						String strEPC = res.getEPC();
//						addEPCToList(strEPC, "N/A");
//
//						tv_count.setText("" + adapter.getCount());
//					} else {
//						Toast.makeText(this, "失败", Toast.LENGTH_SHORT).show();
//
//					}
//
//                }
//                break;
//                case 2:// 防碰撞
//                {
////                    if (mReader.startInventoryTag((byte) 0, (byte) 0)) {
////                        BtInventory.setText("Stop");
////                        loopFlag = true;
////                        setViewEnabled(false);
////                        new TagThread(0).start();
////                    } else {
////                        mReader.stopInventory();
////                        Toast.makeText(this, "开启失败", Toast.LENGTH_SHORT).show();
////                    }
//					if (mReader.startInventoryTag()) {
//						BtInventory.setText("Stop");
//						loopFlag = true;
//						setViewEnabled(false);
//						new TagThread(0).start();
//					} else {
//						mReader.stopInventory();
//						Toast.makeText(this, "开启失败", Toast.LENGTH_SHORT).show();
//					}
//                }
//                break;
//
//                default:
//                    break;
//            }
//        } else {// 停止识别
//            stopInventory();
//        }
//    }
//
//    private void setViewEnabled(boolean enabled) {
//        RbInventorySingle.setEnabled(enabled);
//        RbInventoryAnti.setEnabled(enabled);
//        et_between.setEnabled(enabled);
//
//    }
//
//    /**
//     * 停止识别
//     */
//    private void stopInventory() {
//        if (loopFlag) {
//            loopFlag = false;
//            setViewEnabled(true);
//            if (mReader.stopInventory()) {
//                BtInventory.setText("Start");
//            } else {
//                Toast.makeText(this, "停止失败", Toast.LENGTH_SHORT).show();
//            }
//        }
//    }
//
//    /**
//     * 判断EPC是否在列表中
//     *
//     * @param strEPC 索引
//     * @return
//     */
//    public int checkIsExist(String strEPC) {
//        int existFlag = -1;
//        if (strEPC == null || strEPC.equals("")) {
//            return existFlag;
//        }
//
//        String tempStr = "";
//        for (int i = 0; i < tagList.size(); i++) {
//            HashMap<String, String> temp = new HashMap<String, String>();
//            temp = tagList.get(i);
//
//            tempStr = temp.get("tagUii");
//
//            if (strEPC.equals(tempStr)) {
//                existFlag = i;
//                break;
//            }
//        }
//
//        return existFlag;
//    }
//
//    class TagThread extends Thread {
//
//        private int mBetween = 80;
//        HashMap<String, String> map;
//
//        public TagThread(int iBetween) {
//            mBetween = iBetween;
//        }
//
//        public void run() {
//            String strTid;
//            String strResult;
////            String[] res = null;
//            while (loopFlag) {
////                res = mReader.readTagFromBuffer();// .readTagFormBuffer();
//				UHFTAGInfo res = mReader.readTagFromBuffer();// .readTagFormBuffer();
//                if (res != null) {
////                    strTid = res[0];
//					strTid = res.getTid();
//                    if (!strTid.equals("")
//                            && !strTid.equals("0000000000000000")
//                            && !strTid.equals("000000000000000000000000")) {
//                        strResult = "TID:" + strTid + "\n";
//                    } else {
//                        strResult = "";
//                    }
//                    Message msg = handler.obtainMessage();
////                    msg.obj = strResult + "EPC:"
////                            + mReader.convertUiiToEPC(res[1]) + "@" + res[2];
////                    Log.i("msg", strResult + "EPC:"
////                            + mReader.convertUiiToEPC(res[1]) + "@"
////                            + res[2]);
//                    msg.obj = strResult + "EPC:"
//                            + res.getEPC() + "@" + res.getRssi();
//                    Log.i("msg", strResult + "EPC:"
//                            + res.getEPC() + "@"
//                            + res.getRssi());
//                    handler.sendMessage(msg);
//                }
//                try {
//                    sleep(mBetween);
//                } catch (InterruptedException e) {
//                    e.printStackTrace();
//                }
//
//            }
//        }
//    }
//
//    public static int toInt(String str, int defValue) {
//        try {
//            return Integer.parseInt(str);
//        } catch (Exception e) {
//        }
//        return defValue;
//    }

}
