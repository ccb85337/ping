package com.ciric.activity;

//import rfid.lib.client.Power;
import rfid.lib.client.RfidClient;
import android.app.Activity;
import android.app.AlertDialog;
import android.app.AlertDialog.Builder;
import android.content.DialogInterface;
import android.content.Intent;
import android.graphics.drawable.AnimationDrawable;
import android.os.Bundle;
import android.view.KeyEvent;
import android.view.View;
import android.widget.RelativeLayout;

public class MainActivity extends BaseActivity{
	private RfidClient rfid;
	private String type;
	private View DirectInitLoading;
	private AnimationDrawable loadingAnimation;
	private RelativeLayout loadingCon;
	public void onCreate(Bundle savedInstanceState) {
		super.onCreate(savedInstanceState);
		setContentView(R.layout.main_layout);
		// 动画加载框
		loadingCon = (RelativeLayout) findViewById(R.id.loading_con);
//		rfid = RfidClient.getInstance(this);
		type	=	getIntent().getStringExtra("type");//从上一个activity传回的数据
	}
	//按钮监听事件
	public void inLibImBtnOnClick(View v){//入库InputLibActivity
		startLoadingAnimate();
		System.out.println("点击    入库按钮");
		Intent intent=new Intent(MainActivity.this, InputLibActivity.class);
		intent.putExtra("type", "4");
		startActivity(intent);
	}
	public void returnImBtnOnClick(View v){//归还RemandMainActivity
		startLoadingAnimate();
		System.out.println("点击    归还按钮");
		Intent intent=new Intent(MainActivity.this, RemandMainActivity.class);
		startActivity(intent);
	}
	public void outImBtnOnClick(View v){//出库OutPutLibActivity
		startLoadingAnimate();
		System.out.println("点击    出库按钮");
		Intent intent=new Intent(MainActivity.this, OutPutLibActivity.class);
		intent.putExtra("type", "1");
		startActivity(intent);
	}
	public void lendImBtnOnClick(View v){//借出OutPutLibActivity
		startLoadingAnimate();
		System.out.println("点击    借出按钮");
		Intent intent=new Intent(MainActivity.this, OutPutLibActivity.class);
		intent.putExtra("type", "2");
		startActivity(intent);
	}
	public void positionImBtnOnClick(View v){//定位SearchTagActivity
		startLoadingAnimate();
		System.out.println("点击    定位按钮");
		Intent intent=new Intent(MainActivity.this, SearchTagActivity.class);
		startActivity(intent);
	}
	public void adjustImBtnOnClick(View v){//调拨TransferActivity
		startLoadingAnimate();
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
		startLoadingAnimate();
	    Intent inven=new Intent(MainActivity.this, InventoryTaskActivity.class);
		inven.putExtra("type", type);
		startActivity(inven);	
	}
	public void shelveImBtnOnClick(View v){//上架
		startLoadingAnimate();
		System.out.println("点击    仓位绑定按钮");
		Intent intent=new Intent(MainActivity.this, ShelveActivity.class);
		startActivity(intent);
	}
	
//	public void openAdvanceSetting(View v){
//		Intent setad=new Intent(MainActivity.this, SettingAdvance.class);
//		startActivity(setad);
//	}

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

	@Override
	protected void onResume() {
		super.onResume();
		stopLoadingAnimate();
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
