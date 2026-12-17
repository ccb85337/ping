package com.ciric.activity;

import com.ciric.db.DBFactory;

import android.app.Activity;
import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.view.WindowManager;
import android.widget.Toast;

public class SettingActivity extends Activity {
	private DBFactory dbfactory;
	@Override
    public void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_setting);
        //禁止输入法自动弹出
        getWindow().setSoftInputMode(WindowManager.LayoutParams.SOFT_INPUT_STATE_ALWAYS_HIDDEN);
        dbfactory = new DBFactory(getApplicationContext());
	}
	//设置IP和端口按钮
	public void settingIPOnClick(View v){
		Intent intent = new Intent();
		intent.setClass(SettingActivity.this, IpPortActivity.class);
		startActivity(intent);
		SettingActivity.this.finish();
	}
	//清空数据按钮监听
	public void settingDataOnClick(View v){
		deleteAll();
		SettingActivity.this.finish();
		Toast.makeText(SettingActivity.this, "已清空数据!", Toast.LENGTH_LONG).show();
	}
	//	清空所有数据
	public void deleteAll(){
		//清空盘点
		dbfactory.delete("delete from check_plan");
		dbfactory.delete("delete from plan_info");
		dbfactory.delete("delete from loss_check_plan");
		dbfactory.delete("delete from loss_plan_info");
		dbfactory.delete("delete from spot_check_plan");
		dbfactory.delete("delete from spot_plan_info");

		//清空调拨
		dbfactory.delete("delete from transfer");	
		//清空入库数据
		dbfactory.delete("delete from pubInOut");
		//清空盘盈
		dbfactory.delete("delete from check_more");
		//
		dbfactory.delete("delete from transfer_plan_info");
		//
		dbfactory.delete("delete from pabaccount");
	}
}
