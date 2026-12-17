package com.ciric.activity;
import com.ciric.module.piaoju.BillAllocateActivity;
import com.ciric.module.piaoju.BillInventoryDetailActivity;
import com.ciric.module.piaoju.BillInventoryTaskActivity;
import com.ciric.util.StaticUtil;

import android.app.Activity;
import android.content.Intent;
import android.os.Bundle;
import android.view.KeyEvent;
import android.view.View;
import android.view.View.OnClickListener;
import android.widget.Button;
import android.widget.RelativeLayout;
import android.widget.TextView;
import android.widget.Toast;
public class BillMenuActivity extends BaseActivity implements OnClickListener{
	private RelativeLayout BtnIn;
	private RelativeLayout BtnOut;
	private RelativeLayout BtnAdd;
	private RelativeLayout BtnInventory;
	private RelativeLayout BtnQuery;
	private RelativeLayout BtnDiaobo;
	private TextView TvMenuTitle;
	//返回按键
	private Button BtnBack;
	private String type;
	public void onCreate(Bundle savedInstanceState) {
		super.onCreate(savedInstanceState);
		setContentView(R.layout.activity_bill_menu);		
		type	=	getIntent().getStringExtra("type");//从上一个activity传回的数据
		initView();
	}
	public void initView(){
		BtnIn           = 	(RelativeLayout)findViewById(R.id.BtnIn);
		BtnOut  		= 	(RelativeLayout)findViewById(R.id.BtnOut);
		BtnAdd           = 	(RelativeLayout)findViewById(R.id.BtnAdd);
		BtnBack 		=	(Button)findViewById(R.id.BtnBack);
		BtnInventory = (RelativeLayout)findViewById(R.id.BtnInventory);
		BtnQuery = (RelativeLayout)findViewById(R.id.BtnQuery);
		BtnDiaobo = (RelativeLayout)findViewById(R.id.diaobo);
		
		BtnIn.setOnClickListener(this);
		BtnOut.setOnClickListener(this);
		BtnAdd.setOnClickListener(this);
		BtnBack.setOnClickListener(this);	
		BtnInventory.setOnClickListener(this);	
		BtnQuery.setOnClickListener(this);	
		BtnDiaobo.setOnClickListener(this);
	}
	
	public void onClick(View v) {
		switch(v.getId()){
		case R.id.BtnIn:
//			Toast.makeText(getApplicationContext(), "入库", Toast.LENGTH_SHORT).show();
			Intent intent1 = new Intent(BillMenuActivity.this,BillApplyListActivity.class);
			intent1.putExtra("optype","01");
			intent1.putExtra("type",StaticUtil.ACCOUNTTYPE_PJ);
			startActivity(intent1);
			break;
		case R.id.BtnOut:
//			Toast.makeText(getApplicationContext(), "出库", Toast.LENGTH_SHORT).show();
			Intent intent2 = new Intent(BillMenuActivity.this,BillApplyListActivity.class);
			intent2.putExtra("optype","02");
			intent2.putExtra("type",StaticUtil.ACCOUNTTYPE_PJ);
			startActivity(intent2);
			break;
		case R.id.BtnAdd:
//			Toast.makeText(getApplicationContext(), "资料补充", Toast.LENGTH_SHORT).show();
			Intent intent3 = new Intent(BillMenuActivity.this,BillApplyListActivity.class);
			intent3.putExtra("optype","03");
			intent3.putExtra("type",StaticUtil.ACCOUNTTYPE_PJ);
			startActivity(intent3);
			break;
		case R.id.BtnBack:
//			Toast.makeText(getApplicationContext(), "返回", Toast.LENGTH_SHORT).show();
			BillMenuActivity.this.finish();
			break;
			
		case R.id.BtnInventory:
//			Toast.makeText(getApplicationContext(), "盘点", Toast.LENGTH_SHORT).show();
			Intent intent = new Intent(BillMenuActivity.this,BillInventoryTaskActivity.class);
			intent.putExtra("type","票据");
			startActivity(intent);
			break;
			
		case R.id.BtnQuery:
//			Toast.makeText(getApplicationContext(), "查询", Toast.LENGTH_SHORT).show();
			Intent in = new Intent(BillMenuActivity.this,BillDetailActivity.class);
			startActivity(in);
			break;
		case R.id.diaobo:
			Intent db = new Intent(BillMenuActivity.this,BillAllocateActivity.class);
			startActivity(db);
			break;
		}
	}
	
	@Override
	protected void onResume() {
		super.onResume();
	}
	
	@Override
	protected void onDestroy() {
		super.onDestroy();
	}
	
	@Override
	public boolean onKeyDown(int keyCode, KeyEvent event) {
		// TODO Auto-generated method stub
		
		if(keyCode==KeyEvent.KEYCODE_BACK){
			BillMenuActivity.this.finish();
		}
		return super.onKeyDown(keyCode, event);
	}
	
	
}
