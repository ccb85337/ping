package com.ciric.activity;

import android.app.Activity;
import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;

public class TransferTypeChooseActivity extends BaseActivity{
	private Button BtnCloseActivity;
	@Override
    public void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_transfer_type_choose);
        BtnCloseActivity  = (Button)findViewById(R.id.btn_activity_back);
		BtnCloseActivity.setOnClickListener(new View.OnClickListener() {
			public void onClick(View v) {
				// TODO 自动生成的方法存根
				TransferTypeChooseActivity.this.finish();
			}
		});
	}
	//顶部返回按钮
	public void partInMainReturnBtnOnclick(View v){
		TransferTypeChooseActivity.this.finish();
	}
	
	//全部归还按钮
	public void partInMainAllReturnBtnOnclick(View v){
		Intent intent=new Intent(TransferTypeChooseActivity.this, TransferActivity.class);
		intent.putExtra("type", "0");//全部
		startActivity(intent);
	}
	//全部归还按钮
	public void partInMainPartReturnBtnOnclick(View v){
		Intent intent=new Intent(TransferTypeChooseActivity.this, TransferActivity.class);
		intent.putExtra("type", "1");//部分
		startActivity(intent);
	}
}
