/**
 * 
 */
package com.ciric.activity;

import com.ciric.module.pingzheng.ApplyListActivity;

import android.app.Activity;
import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.RelativeLayout;
import android.widget.TextView;

/**
 * <p>@author tangjn</p>
 * <p>@date 2016-4-20</p>
 */
public class VoucherMenuActivity extends BaseActivity
{
	private static TextView TvTitle;
	private RelativeLayout btnInventory;
	private RelativeLayout btnSearch;
	private Button BtnBack;
	private String type = null;
	@Override
	protected void onCreate(Bundle savedInstanceState)
	{
		// TODO Auto-generated method stub
		super.onCreate(savedInstanceState);
		setContentView(R.layout.activity_voucher_menu);
		type	=	getIntent().getStringExtra("type");
		initView();
//		initData();
	}
	
	public void initView(){
		TvTitle = (TextView)findViewById(R.id.TvMenuTitle);
		btnInventory = (RelativeLayout)findViewById(R.id.btnInventory);
		btnSearch = (RelativeLayout)findViewById(R.id.btnSearch);
		BtnBack	  = (Button)findViewById(R.id.fuckingbackmenu);
		btnInventory.setOnClickListener(new View.OnClickListener()
		{
			
			public void onClick(View arg0)
			{
				// TODO Auto-generated method stub
				Intent in = new Intent(VoucherMenuActivity.this,ApplyListActivity.class);
				in.putExtra("type", type);
				startActivity(in);	
			}
		});
		
		btnSearch.setOnClickListener(new View.OnClickListener()
		{
			
			public void onClick(View arg0)
			{
				// TODO Auto-generated method stub
				Intent in = new Intent(VoucherMenuActivity.this,VoucherDetailActivity.class);
				in.putExtra("type", type);
				startActivity(in);	
			}
		});
		
		BtnBack.setOnClickListener(new View.OnClickListener()
		{
			
			public void onClick(View v)
			{
				// TODO Auto-generated method stub
				VoucherMenuActivity.this.finish();
			}
		});
	}
	
//	public void initData(){
//		TvTitle.setText(type);		
//	}
	
}
