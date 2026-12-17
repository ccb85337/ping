/**
 * 
 */
package com.ciric.module.piaoju.extend;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.Iterator;
import java.util.Map;
import java.util.Map.Entry;

import com.ciric.activity.BaseActivity;
import com.ciric.activity.BillApplyListActivity;
import com.ciric.activity.BillDetailActivity;
import com.ciric.activity.R;
import com.ciric.bean.LoginResponse;
import com.ciric.bean.LoginResponseLab;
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
/**
 * <p>@author tangjn</p>
 * <p>@date 2017-3-10</p>
 */
public class Bill2MenuActivity extends BaseActivity implements OnClickListener{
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
		//
		private boolean isAdmin = false;
		public void onCreate(Bundle savedInstanceState) {
			super.onCreate(savedInstanceState);
			setContentView(R.layout.activity_bill_menu2);		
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
			
			BtnAdd.setVisibility(View.GONE);
			BtnDiaobo.setVisibility(View.GONE);
			
			LoginResponse login = LoginResponseLab.get(getApplicationContext())
					.getLoginResponse();
			Map roleMap = login.getRoles();
			if(roleMap!=null)
			{
				Iterator it = roleMap.entrySet().iterator();
				while (it.hasNext())
				{
					Entry<String, Object> entry = (Entry) it.next();
					Object oj = entry.getKey();
					String role = oj.toString();
					if(role.equals("bizadmin"))
					{
						isAdmin = true;
					}
				}
			}
			
			if(isAdmin)
			{
				BtnIn.setVisibility(View.GONE);
				BtnOut.setVisibility(View.GONE);
				BtnAdd.setVisibility(View.GONE);
				BtnQuery.setVisibility(View.GONE);
				BtnDiaobo.setVisibility(View.GONE);
			}
		}
		
		public void onClick(View v) {
			switch(v.getId()){
			case R.id.BtnIn:
//				Toast.makeText(getApplicationContext(), "入库", Toast.LENGTH_SHORT).show();
				Intent intent1 = new Intent(Bill2MenuActivity.this,Bill2ApplyListActivity.class);
				intent1.putExtra("optype","01");
				intent1.putExtra("type",StaticUtil.ACCOUNTTYPE_PJ2);
				startActivity(intent1);
				break;
			case R.id.BtnOut:
//				Toast.makeText(getApplicationContext(), "出库", Toast.LENGTH_SHORT).show();
				Intent intent2 = new Intent(Bill2MenuActivity.this,Bill2ApplyListActivity.class);
				intent2.putExtra("optype","02");
				intent2.putExtra("type",StaticUtil.ACCOUNTTYPE_PJ2);
				startActivity(intent2);
				break;
//			case R.id.BtnAdd:
////				Toast.makeText(getApplicationContext(), "资料补充", Toast.LENGTH_SHORT).show();
//				Intent intent3 = new Intent(Bill2MenuActivity.this,BillApplyListActivity.class);
//				intent3.putExtra("optype","03");
//				intent3.putExtra("type",StaticUtil.ACCOUNTTYPE_PJ2);
//				startActivity(intent3);
//				break;
			case R.id.BtnBack:
//				Toast.makeText(getApplicationContext(), "返回", Toast.LENGTH_SHORT).show();
				Bill2MenuActivity.this.finish();
				break;
				
			case R.id.BtnInventory:
//				Toast.makeText(getApplicationContext(), "盘点", Toast.LENGTH_SHORT).show();
				Intent intent = new Intent(Bill2MenuActivity.this,Bill2InventoryTaskActivity.class);
				intent.putExtra("type",StaticUtil.ACCOUNTTYPE_PJ2);
				startActivity(intent);
				break;
				
			case R.id.BtnQuery:
//				Toast.makeText(getApplicationContext(), "查询", Toast.LENGTH_SHORT).show();
				Intent in = new Intent(Bill2MenuActivity.this,Bill2DetailActivity.class);
				startActivity(in);
				break;
//			case R.id.diaobo:
//				Intent db = new Intent(Bill2MenuActivity.this,BillAllocateActivity.class);
//				startActivity(db);
//				break;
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
				Bill2MenuActivity.this.finish();
			}
			return super.onKeyDown(keyCode, event);
		}
		
		
	}

