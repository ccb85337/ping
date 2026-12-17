/**
 *
 */
package com.ciric.activity;

import com.ciric.util.StaticUtil;
//import rfid.lib.client.Power;
import rfid.lib.client.RfidClient;

import android.annotation.SuppressLint;
import android.app.Activity;
import android.app.AlertDialog;
import android.content.DialogInterface;
import android.content.Intent;
import android.graphics.drawable.AnimationDrawable;
import android.os.Bundle;
import android.view.KeyEvent;
import android.view.View;
import android.view.View.OnClickListener;
import android.widget.Button;
import android.widget.RelativeLayout;
import android.widget.TextView;

public class YjkMenuActivity extends BaseActivity implements OnClickListener {
    private RfidClient rfid;
    // 等待动画相关
    private RelativeLayout loadingCon;
    private AnimationDrawable loadingAnimation;
    private View DirectInitLoading;
    // 按键
    private RelativeLayout BtnIn;
    private RelativeLayout BtnOut;
    private RelativeLayout ReturnBack;
    private RelativeLayout BtnBorrowOut;
    private RelativeLayout BtnFiling;
    private RelativeLayout BtnInventory;
    private RelativeLayout BtnSearch;
    private RelativeLayout BtnBinding;
    //
    private Button btnIn;
    private Button btnOut;
    private Button btnReturnBack;
    private Button btnBorrowOut;
    private Button btnFiling;
    private Button btnInventory;
    private Button btnSearch;
    private Button btnBinding;
    // private Button BtnTransfer;
    private RelativeLayout BtnSettingAdvance;
    // private Button BtnEmpty;
    //
    private TextView TvMenuTitle;
    // 返回按键
    private Button BtnBack;
    private String type;
    //
    private AlertDialog.Builder alert;

    public void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_yjk_menu);

        type = getIntent().getStringExtra("type");// 从上一个activity传回的数据

        // rfid = RfidClient.getInstance(this);
        initView();
    }

    @SuppressLint("NewApi")
    public void initView() {
        // 动画加载框
        loadingCon = (RelativeLayout) findViewById(R.id.loading_con);
        // 功能
        BtnIn = (RelativeLayout) findViewById(R.id.inLibImBtn);
        BtnOut = (RelativeLayout) findViewById(R.id.outImBtn);
        ReturnBack = (RelativeLayout) findViewById(R.id.returnImBtn);
        BtnBorrowOut = (RelativeLayout) findViewById(R.id.lendImBtn);
        BtnFiling = (RelativeLayout) findViewById(R.id.destroyBtn);
        BtnInventory = (RelativeLayout) findViewById(R.id.inventoryImBtn);
        BtnSearch = (RelativeLayout) findViewById(R.id.BtnSearch);
        BtnBinding = (RelativeLayout) findViewById(R.id.BtnBinding);
        //
        btnIn = (Button) findViewById(R.id.btn_in);
        btnOut = (Button) findViewById(R.id.btn_out);
        btnReturnBack = (Button) findViewById(R.id.btn_return);
        btnBorrowOut = (Button) findViewById(R.id.btn_lend);
        btnFiling = (Button) findViewById(R.id.btn_des);
        btnInventory = (Button) findViewById(R.id.btn_inventory);
        btnSearch = (Button) findViewById(R.id.btn_search);
        btnBinding = (Button) findViewById(R.id.btn_binding);
        // BtnEmpty = (Button)findViewById(R.id.BtnEmpty);
        // BtnTransfer = (Button)findViewById(R.id.BtnTransfer);
        // 返回键
        BtnBack = (Button) findViewById(R.id.fuckingbackmenu);
        // 高级设置
        BtnSettingAdvance = (RelativeLayout) findViewById(R.id.BtnSettingAdvance);
        // 监听
        BtnIn.setOnClickListener(this);
        BtnOut.setOnClickListener(this);
        ReturnBack.setOnClickListener(this);
        BtnBorrowOut.setOnClickListener(this);
        BtnFiling.setOnClickListener(this);
        BtnInventory.setOnClickListener(this);
        BtnSearch.setOnClickListener(this);
        BtnBinding.setOnClickListener(this);
        // BtnTransfer.setOnClickListener(this);
        BtnBack.setOnClickListener(this);
        BtnSettingAdvance.setOnClickListener(this);

        TvMenuTitle = (TextView) findViewById(R.id.TvMenuTitle);
        if (type.equals(StaticUtil.ACCOUNTTYPE_ZHZL)) {
            TvMenuTitle.setText("账户资料管理");
            btnIn.setText("入库");
            btnOut.setText("移交出库");
            btnReturnBack.setText("调阅归还");
            btnBorrowOut.setText("调阅借出");
            btnFiling.setText("销户归档");
            btnInventory.setText("盘点①");
            btnSearch.setText("查询");
            btnBinding.setText("仓位绑定");
            // BtnTransfer.setText("调拨");
        } else if (type.equals(StaticUtil.ACCOUNTTYPE_YJK)) {
            TvMenuTitle.setText("印鉴卡管理");
            btnIn.setText("入库");
            btnOut.setText("移交出库");
            BtnOut.setClickable(false);
            BtnOut.setEnabled(false);
            btnOut.setVisibility(View.GONE);
            btnReturnBack.setText("调阅归还");
            btnBorrowOut.setText("调阅借出");
            btnFiling.setText("销户归档");
            BtnFiling.setClickable(false);
            BtnFiling.setEnabled(false);
            btnFiling.setVisibility(View.GONE);
            // BtnEmpty.setVisibility(View.GONE);
            btnInventory.setText("盘点①");
            btnSearch.setText("查询");
            btnBinding.setText("仓位绑定");
            // BtnTransfer.setText("调拨");
        }

        // 初始化提示框
        alert = new AlertDialog.Builder(this)
                .setTitle("提示")
                .setMessage("请选择入库类型")
                .setPositiveButton("开户入库",
                        new DialogInterface.OnClickListener() {
                            public void onClick(DialogInterface dialog,
                                                int which) {
                                // Intent intent=new
                                // Intent(AccMenuActivity.this,
                                // AccInActivity.class);
                                Intent intent = new Intent(
                                        YjkMenuActivity.this,
                                        AccApplyListActivity.class);
                                intent.putExtra("optype",
                                        StaticUtil.ACCOUNTINPUT);
                                intent.putExtra("type", type);
                                startActivity(intent);

                            }
                        })
                .setNegativeButton("变更入库",
                        new DialogInterface.OnClickListener() {
                            public void onClick(DialogInterface dialog,
                                                int which) {
                                // Intent intent=new
                                // Intent(AccMenuActivity.this,
                                // AccInActivity.class);
                                Intent intent = new Intent(
                                        YjkMenuActivity.this,
                                        AccApplyListActivity.class);
                                intent.putExtra("optype",
                                        StaticUtil.ACCOUNTINPUTCHANGE);
                                intent.putExtra("type", type);
                                startActivity(intent);
                            }
                        })
                .setOnDismissListener(new DialogInterface.OnDismissListener() {
                    @Override
                    public void onDismiss(DialogInterface dialog) {
                        stopLoadingAnimate();
                    }
                });
    }

    public void onClick(View v) {
        int id = v.getId();
        // 加载等待动画
        startLoadingAnimate();
        switch (id) {
            case R.id.inLibImBtn:// 入库
                alert.show();
                break;
            case R.id.outImBtn:// 出库
                // Intent out=new Intent(AccMenuActivity.this,
                // AccOutActivity.class);
                Intent out = new Intent(YjkMenuActivity.this,
                        AccApplyListActivity.class);
                out.putExtra("optype", StaticUtil.ACCOUNTOUTPUT);
                out.putExtra("type", type);
                startActivity(out);
                break;
            case R.id.returnImBtn:// 归还
                // Intent ret=new Intent(AccMenuActivity.this, AccInActivity.class);
                Intent ret = new Intent(YjkMenuActivity.this,
                        AccApplyListActivity.class);
                ret.putExtra("optype", StaticUtil.ACCOUNTRETURN);
                ret.putExtra("type", type);
                startActivity(ret);
                break;
            case R.id.lendImBtn:// 借出
                // Intent borrow=new Intent(AccMenuActivity.this,
                // AccOutActivity.class);
                Intent borrow = new Intent(YjkMenuActivity.this,
                        AccApplyListActivity.class);
                borrow.putExtra("optype", StaticUtil.ACCOUNTBORROW);
                borrow.putExtra("type", type);
                startActivity(borrow);
                break;
            case R.id.destroyBtn:// 销户归档
                // Intent des=new Intent(AccMenuActivity.this,
                // AccDestroyActivity.class);
                Intent des = new Intent(YjkMenuActivity.this,
                        AccApplyListActivity.class);
                des.putExtra("optype", StaticUtil.ACCDESTROY);
                des.putExtra("type", "账户资料");
                startActivity(des);
                break;
            case R.id.inventoryImBtn:
                Intent inven = new Intent(YjkMenuActivity.this,
                        InventoryTaskActivity.class);
                inven.putExtra("type", type);
                startActivity(inven);

                // AlertDialog.Builder builder = new Builder(AccMenuActivity.this);
                // builder.setMessage("请选择您需要使用的盘点模块，新盘点经过优化");
                // builder.setTitle("盘点选择");
                // builder.setPositiveButton("旧盘点", new
                // DialogInterface.OnClickListener() {
                // public void onClick(DialogInterface arg0, int arg1) {
                // // TODO Auto-generated method stub
                // Intent inven=new Intent(AccMenuActivity.this,
                // CheckPlanActivity.class);
                // inven.putExtra("type", type);
                // startActivity(inven);
                // }
                // });
                // builder.setNegativeButton("新盘点", new
                // DialogInterface.OnClickListener() {
                //
                // public void onClick(DialogInterface arg0, int arg1) {
                // // TODO Auto-generated method stub
                // Intent inven=new Intent(AccMenuActivity.this,
                // InventoryTaskActivity.class);
                // inven.putExtra("type", type);
                // startActivity(inven);
                // }
                // });
                // builder.create().show();

                // Intent inven=new Intent(AccMenuActivity.this,
                // CheckPlanActivity.class);
                // inven.putExtra("type", type);
                // startActivity(inven);
                break;
            case R.id.BtnSearch:
                Intent search = new Intent(YjkMenuActivity.this,
                        AccDetailActivity.class);
                startActivity(search);
                break;
            case R.id.BtnBinding:
                System.out.println("点击    仓位绑定按钮");
                Intent bind = new Intent(YjkMenuActivity.this,
                        BindPositionActivity.class);
                startActivity(bind);
                break;
            // case R.id.BtnTransfer:
            //
            // break;
            case R.id.fuckingbackmenu:
                YjkMenuActivity.this.finish();
                break;
            case R.id.BtnSettingAdvance:
                // Intent setad=new Intent(AccMenuActivity.this,
                // SettingAdvance.class);
                // startActivity(setad);
                Intent intent = new Intent(YjkMenuActivity.this,
                        AllocateActivity.class);
                if (type.equals(StaticUtil.ACCOUNTTYPE_ZHZL)) {
                    intent.putExtra("pawntype", "545");
                } else {
                    intent.putExtra("pawntype", "546");
                }
                intent.putExtra("type", "2");
                startActivity(intent);
                break;
            default:
                break;
        }
    }

    /*******
     * 加载等待动画
     */
    public void startLoadingAnimate() {
        DirectInitLoading = (View) findViewById(R.id.directsend_loading_view);
        if (loadingCon.getVisibility() == View.GONE) {
            loadingCon.setVisibility(View.VISIBLE);
            if (DirectInitLoading.getVisibility() == View.GONE) {
                DirectInitLoading.setVisibility(View.VISIBLE);
                loadingAnimation = (AnimationDrawable) DirectInitLoading
                        .getBackground();
                loadingAnimation.start();
            } else {
                if (loadingAnimation != null) {
                    loadingAnimation.stop();
                    DirectInitLoading.setVisibility(View.GONE);
                }
            }
        } else {
            loadingCon.setVisibility(View.GONE);
        }
    }

    /*****
     * 停止动画
     */
    public void stopLoadingAnimate() {
        if (loadingAnimation != null) {
            loadingAnimation.stop();// 数据返回就停止动画
            DirectInitLoading.setVisibility(View.GONE);// 数据返回停止动画后将动画容器隐藏
            loadingCon.setVisibility(View.GONE);// 隐藏动画容器
        }
    }

    /***
     * //按钮监听事件 public void gotoInAccount(View v){//入库InputLibActivity
     * startLoadingAnimate(); System.out.println("点击    入库按钮"); Log.e("click",
     * "点击入库按钮"); Intent intent=new Intent(AccMenuActivity.this,
     * AccInActivity.class); intent.putExtra("type", StaticUtil.ACCOUNTINPUT);
     * startActivity(intent); } public void returnImBtnOnClick(View
     * v){//归还RemandMainActivity System.out.println("点击    归还按钮"); Intent
     * intent=new Intent(AccMenuActivity.this, RemandMainActivity.class);
     * startActivity(intent); } public void outImBtnOnClick(View
     * v){//出库OutPutLibActivity System.out.println("点击    出库按钮"); Intent
     * intent=new Intent(AccMenuActivity.this, OutPutLibActivity.class);
     * intent.putExtra("type", "1"); startActivity(intent); } public void
     * lendImBtnOnClick(View v){//借出OutPutLibActivity
     * System.out.println("点击    借出按钮"); Intent intent=new
     * Intent(AccMenuActivity.this, OutPutLibActivity.class);
     * intent.putExtra("type", "2"); startActivity(intent); } public void
     * positionImBtnOnClick(View v){//定位SearchTagActivity
     * System.out.println("点击    定位按钮"); Intent intent=new
     * Intent(AccMenuActivity.this, SearchTagActivity.class);
     * startActivity(intent); } public void adjustImBtnOnClick(View
     * v){//调拨TransferActivity System.out.println("点击    调拨按钮"); Intent
     * intent=new Intent(AccMenuActivity.this,
     * TransferTypeChooseActivity.class); startActivity(intent); } public void
     * inventoryImBtnOnClick(View v){//盘点 System.out.println("点击    盘点按钮");
     * Intent intent=new Intent(AccMenuActivity.this, CheckPlanActivity.class);
     * startActivity(intent); } public void shelveImBtnOnClick(View v){//上架
     * System.out.println("点击    仓位绑定按钮"); Intent intent=new
     * Intent(AccMenuActivity.this, ShelveActivity.class);
     * startActivity(intent); }
     **/
    @Override
    protected void onResume() {
        super.onResume();
        // Power.on();
        // rfid.startBindService();
        // 停止动画
        stopLoadingAnimate();
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        // rfid.stopBindService();
        // Power.off();
    }

    // 顶部退出按钮监听事件
    public void mainExitOnClick(View v) {
        YjkMenuActivity.this.finish();
    }

    @Override
    public boolean onKeyDown(int keyCode, KeyEvent event) {
        // TODO Auto-generated method stub

        if (keyCode == KeyEvent.KEYCODE_BACK) {
            stopLoadingAnimate();
            // AccMenuActivity.this.finish();
        }
        return super.onKeyDown(keyCode, event);
    }

}
