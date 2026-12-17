package com.ciric.activity;

//import rfid.lib.client.Power;
import rfid.lib.client.RfidClient;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.RelativeLayout;

import com.ciric.bean.LoginResponse;
import com.ciric.bean.LoginResponseLab;
import com.ciric.module.publicloan.PLInventoryLossTaskActivity;
import com.ciric.module.publicloan.PLInventoryTaskActivity;
import com.ciric.module.publicloan.PLTaskListActivity;
import com.ciric.util.CommonUtil;
import com.ciric.util.StaticUtil;
import com.szcatic.common.Constants;

import java.util.ArrayList;
import java.util.Iterator;
import java.util.Map;

public class MainActivity extends BaseActivity{
	private RfidClient rfid;
	private String type;
	private RelativeLayout rlPhysicalSampling;
	public void onCreate(Bundle savedInstanceState) {
		super.onCreate(savedInstanceState);
		setContentView(R.layout.main_layout);
//		rfid = RfidClient.getInstance(this);
		type	=	getIntent().getStringExtra("type");//从上一个activity传回的数据
		rlPhysicalSampling = (RelativeLayout)findViewById(R.id.rl_physicalSampling);
		LoginResponse login = LoginResponseLab.get(getApplicationContext())
				.getLoginResponse();
		if (login.getRoles().get("common") == null){
			rlPhysicalSampling.setVisibility(View.INVISIBLE);
		}
	}

	//按钮监听事件
	public void inLibImBtnOnClick(View v){//入库InputLibActivity
		System.out.println("点击    入库按钮");
		Intent intent=new Intent(MainActivity.this, PLTaskListActivity.class);
		intent.putExtra("type", Constants.IN_FIRST);
		intent.putExtra("moduleType", Constants.Retail);
		startActivity(intent);
	}

	public void PLInBatchBtnOnClick(View v){
		System.out.println("点击    批量入库按钮");
		Intent intent=new Intent(MainActivity.this, PLBatchTaskListActivity.class);
		intent.putExtra("type", Constants.IN_FIRST);
		intent.putExtra("moduleType", Constants.Retail);
		startActivity(intent);
	}

	public void outImBtnOnClick(View v){//出库OutPutLibActivity
		System.out.println("点击    出库按钮");
		Intent intent=new Intent(MainActivity.this, PLTaskListActivity.class);
		intent.putExtra("type", Constants.OUT_LAST);
		intent.putExtra("moduleType", Constants.Retail);
		startActivity(intent);
	}

	public void PLOutBatchBtnOnClick(View v){
		System.out.println("点击    批量出库按钮");
		Intent intent = new Intent(MainActivity.this, PLCKActivity.class);
		intent.putExtra("type", Constants.OUT_LAST);
		intent.putExtra("moduleType",Constants.Retail);
		startActivity(intent);
	}

	public void lendImBtnOnClick(View v){//借出OutPutLibActivity
		System.out.println("点击    借出按钮");
		Intent intent=new Intent(MainActivity.this, PLTaskListActivity.class);
		intent.putExtra("type", Constants.OUT_BORROW);
		intent.putExtra("moduleType", Constants.Retail);
		startActivity(intent);
	}

	public void PLBorrowBatchBtnOnClick(View v){
		System.out.println("点击    批量借出按钮");
		Intent intent = new Intent(MainActivity.this, PLJCActivity.class);
		intent.putExtra("type", Constants.OUT_BORROW);
		intent.putExtra("moduleType",Constants.Retail);
		startActivity(intent);
	}

	public void returnImBtnOnClick(View v){//归还RemandMainActivity
		System.out.println("点击    归还按钮");
		Intent intent=new Intent(MainActivity.this, PLTaskListActivity.class);
		intent.putExtra("type", Constants.IN_RETURN);
		intent.putExtra("moduleType", Constants.Retail);
		startActivity(intent);
	}

	public void PLReturnBatchBtnOnClick(View v){
		Intent intent = new Intent(MainActivity.this, PLGHActivity.class);
		intent.putExtra("type", Constants.IN_RETURN);
		intent.putExtra("moduleType",Constants.Retail);
		startActivity(intent);
	}

	public void positionImBtnOnClick(View v){//定位SearchTagActivity
		System.out.println("点击    定位按钮");
		Intent intent=new Intent(MainActivity.this, SearchTagActivity.class);
		startActivity(intent);
	}
	public void adjustImBtnOnClick(View v){//调拨TransferActivity
		System.out.println("点击    调拨按钮");
//		Intent intent=new Intent(MainActivity.this, TransferTypeChooseActivity.class);
//		startActivity(intent);
		Intent intent=new Intent(MainActivity.this, AllocateActivity.class);
		intent.putExtra("pawntype", "3");
		intent.putExtra("type", "2");
		startActivity(intent);
	}
	public void inventoryImBtnOnClick(View v){//盘点
//		System.out.println("点击    盘点按钮");
//		Intent intent=new Intent(MainActivity.this, CheckPlanActivity.class);
//		intent.putExtra("type", type);
//		startActivity(intent);
		
//		AlertDialog.Builder builder = new Builder(MainActivity.this);
//	    builder.setMessage("请选择您需要使用的盘点模块，新盘点经过优化");
//	    builder.setTitle("盘点选择");
//	    builder.setPositiveButton("旧盘点", new DialogInterface.OnClickListener() {
//			public void onClick(DialogInterface arg0, int arg1) {
//				// TODO Auto-generated method stub
//				Intent inven=new Intent(MainActivity.this, CheckPlanActivity.class);
//				inven.putExtra("type", type);
//				startActivity(inven);	
//			}
//		});
//	    builder.setNegativeButton("新盘点", new DialogInterface.OnClickListener() {
//
//			public void onClick(DialogInterface arg0, int arg1) {
//				// TODO Auto-generated method stub
//				Intent inven=new Intent(MainActivity.this, InventoryTaskActivity.class);
//				inven.putExtra("type", type);
//				startActivity(inven);	
//			}
//		});
//	    builder.create().show();
	    
	    Intent invent=new Intent(MainActivity.this, PLInventoryTaskActivity.class);
		invent.putExtra("type", type);
		invent.putExtra("moduleType",Constants.Retail);
		startActivity(invent);
	}
	public void inventoryLossImBtnOnClick(View v){//盘点
//		System.out.println("点击    盘点按钮");
//		Intent intent=new Intent(MainActivity.this, CheckPlanActivity.class);
//		intent.putExtra("type", type);
//		startActivity(intent);

//		AlertDialog.Builder builder = new Builder(MainActivity.this);
//	    builder.setMessage("请选择您需要使用的盘点模块，新盘点经过优化");
//	    builder.setTitle("盘点选择");
//	    builder.setPositiveButton("旧盘点", new DialogInterface.OnClickListener() {
//			public void onClick(DialogInterface arg0, int arg1) {
//				// TODO Auto-generated method stub
//				Intent inven=new Intent(MainActivity.this, CheckPlanActivity.class);
//				inven.putExtra("type", type);
//				startActivity(inven);
//			}
//		});
//	    builder.setNegativeButton("新盘点", new DialogInterface.OnClickListener() {
//
//			public void onClick(DialogInterface arg0, int arg1) {
//				// TODO Auto-generated method stub
//				Intent inven=new Intent(MainActivity.this, InventoryTaskActivity.class);
//				inven.putExtra("type", type);
//				startActivity(inven);
//			}
//		});
//	    builder.create().show();

		Intent invent=new Intent(MainActivity.this, PLInventoryLossTaskActivity.class);
		invent.putExtra("type", type);
		invent.putExtra("moduleType",Constants.Retail);
		startActivity(invent);
	}
	public void shelveImBtnOnClick(View v){//上架
		System.out.println("点击    仓位绑定按钮");
		Intent intent=new Intent(MainActivity.this, ShelveActivity.class);
		intent.putExtra("moduleType",Constants.Retail);
		startActivity(intent);
	}

	public void physicalSamplingBtnOnClick(View v){//上架
		System.out.println("点击    实物抽检按钮");
		Intent invent=new Intent(MainActivity.this, PhysicalSamplingActivity.class);
		invent.putExtra("type", type);
		invent.putExtra("moduleType",Constants.Retail);
		startActivity(invent);
	}
	
//	public void openAdvanceSetting(View v){
//		Intent setad=new Intent(MainActivity.this, SettingAdvance.class);
//		startActivity(setad);
//	}
	@Override
	protected void onResume() {
		super.onResume();
//		Power.on();
//		rfid.startBindService();
	}
	@Override
	protected void onDestroy() {
		super.onDestroy();
//		rfid.stopBindService();
//		Power.off();
	}
	
	//顶部退出按钮监听事件
	public void mainExitOnClick(View v){
		finish();
	}
}
