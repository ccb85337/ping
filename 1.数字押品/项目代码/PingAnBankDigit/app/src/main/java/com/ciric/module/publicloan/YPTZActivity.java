package com.ciric.module.publicloan;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;

import com.ciric.activity.AllocateActivity;
import com.ciric.activity.BaseActivity;
import com.ciric.activity.MainActivity;
import com.ciric.activity.PLBatchTaskListActivity;
import com.ciric.activity.PLCKActivity;
import com.ciric.activity.PLGHActivity;
import com.ciric.activity.PLJCActivity;
import com.ciric.activity.R;
import com.ciric.activity.SearchTagActivity;
import com.ciric.activity.ShelveActivity;
import com.szcatic.common.Constants;

import rfid.lib.client.RfidClient;

public class YPTZActivity extends BaseActivity {
    private String type;
    public void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_yptz);
        type = getIntent().getStringExtra("type");//从上一个activity传回的数据
    }

    public void PLInBatchBtnOnClick(View v){
        System.out.println("点击    批量入库按钮");
        Intent intent=new Intent(YPTZActivity.this, PLBatchTaskListActivity.class);
        intent.putExtra("type", Constants.IN_FIRST);
        intent.putExtra("moduleType", Constants.Yptz);
        startActivity(intent);
    }

    public void PLOutBatchBtnOnClick(View v){
        System.out.println("点击    批量出库按钮");
        Intent intent = new Intent(YPTZActivity.this, PLCKActivity.class);
        intent.putExtra("type", Constants.OUT_LAST);
        intent.putExtra("moduleType",Constants.Yptz);
        startActivity(intent);
    }

    public void PLBorrowBatchBtnOnClick(View v){
        System.out.println("点击    批量借出按钮");
        Intent intent = new Intent(YPTZActivity.this, PLJCActivity.class);
        intent.putExtra("type", Constants.OUT_BORROW);
        intent.putExtra("moduleType",Constants.Yptz);
        startActivity(intent);
    }

    public void PLReturnBatchBtnOnClick(View v){
        Intent intent = new Intent(YPTZActivity.this, PLGHActivity.class);
        intent.putExtra("type", Constants.IN_RETURN);
        intent.putExtra("moduleType",Constants.Yptz);
        startActivity(intent);
    }

    public void positionImBtnOnClick(View v){//定位SearchTagActivity
        System.out.println("点击    定位按钮");
        Intent intent=new Intent(YPTZActivity.this, PLSearchActivity.class);
        intent.putExtra("moduleType",Constants.Yptz);
        startActivity(intent);
    }

    public void inventoryImBtnOnClick(View v){//盘点
        Intent invent=new Intent(YPTZActivity.this, PLInventoryTaskActivity.class);
        invent.putExtra("type", type);
        invent.putExtra("moduleType",Constants.Yptz);
        startActivity(invent);
    }
    public void inventoryLossImBtnOnClick(View v){//盘点
        Intent invent=new Intent(YPTZActivity.this, PLInventoryLossTaskActivity.class);
        invent.putExtra("type", type);
        invent.putExtra("moduleType",Constants.Yptz);
        startActivity(invent);
    }
    public void shelveImBtnOnClick(View v){//上架
        System.out.println("点击    仓位绑定按钮");
        Intent intent=new Intent(YPTZActivity.this, ShelveActivity.class);
        intent.putExtra("moduleType",Constants.Yptz);
        startActivity(intent);
    }

    @Override
    protected void onResume() {
        super.onResume();

    }
    @Override
    protected void onDestroy() {
        super.onDestroy();

    }

    //顶部退出按钮监听事件
    public void mainExitOnClick(View v){
        finish();
    }
}
