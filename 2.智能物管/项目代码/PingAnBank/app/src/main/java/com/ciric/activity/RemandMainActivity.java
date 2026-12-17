package com.ciric.activity;

import android.app.Activity;
import android.content.Intent;
import android.os.Bundle;
import android.view.View;

public class RemandMainActivity extends BaseActivity{
	@Override
    public void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_partinmain);
	}
	//顶部返回按钮
	public void partInMainReturnBtnOnclick(View v){
		RemandMainActivity.this.finish();
	}
	//全部归还按钮
	public void partInMainAllReturnBtnOnclick(View v){
		Intent intent=new Intent(RemandMainActivity.this, InputLibActivity.class);
		intent.putExtra("type", "3");
		startActivity(intent);
	}
	//全部归还按钮
	public void partInMainPartReturnBtnOnclick(View v){
		Intent intent=new Intent(RemandMainActivity.this, PartInLibActivity.class);
		intent.putExtra("type", "3");
		startActivity(intent);
	}
}
