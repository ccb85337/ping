package com.ciric.module.publicloan;

import android.app.Activity;
import android.content.Intent;
import android.os.Bundle;
import android.view.KeyEvent;
import android.view.View;
import android.view.View.OnClickListener;
import android.widget.Button;
import android.widget.RelativeLayout;

import com.ciric.activity.BaseActivity;
import com.ciric.activity.R;
import com.ciric.util.StaticUtil;
import com.szcatic.common.Constants;

/**
 * <p>
 * 
 * @author tangjn
 *         </p>
 *         <p>
 * @date 2017-6-19
 *       </p>
 */
public class PLMenuActivity extends BaseActivity implements OnClickListener
{
	// 按键
	private RelativeLayout BtnIn;
	private RelativeLayout BtnOut;
	private RelativeLayout BtnReturnBack;
	private RelativeLayout BtnBorrowOut;
	private RelativeLayout BtnTransfer;
	private RelativeLayout BtnInventory;
	private RelativeLayout BtnSearch;
	private RelativeLayout BtnBinding;
	private Button BtnBack;

	public void onCreate(Bundle savedInstanceState)
	{
		super.onCreate(savedInstanceState);
		setContentView(R.layout.activity_publicloan_menu);
		initView();
	}

	public void initView()
	{
		//
		BtnIn = (RelativeLayout) findViewById(R.id.PLIn);
		BtnOut = (RelativeLayout) findViewById(R.id.PLOut);
		BtnReturnBack = (RelativeLayout) findViewById(R.id.PLReturn);
		BtnBorrowOut = (RelativeLayout) findViewById(R.id.PLBorrow);
		BtnTransfer = (RelativeLayout) findViewById(R.id.PLTransfer);
		BtnInventory = (RelativeLayout) findViewById(R.id.PLInventory);
		BtnSearch = (RelativeLayout) findViewById(R.id.PLSearch);
		BtnBack = (Button) findViewById(R.id.loanMenuBack);
		BtnBinding = (RelativeLayout) findViewById(R.id.PLBinding);
		//
		BtnIn.setOnClickListener(this);
		BtnOut.setOnClickListener(this);
		BtnReturnBack.setOnClickListener(this);
		BtnBorrowOut.setOnClickListener(this);
		BtnTransfer.setOnClickListener(this);
		BtnInventory.setOnClickListener(this);
		BtnSearch.setOnClickListener(this);
		BtnBack.setOnClickListener(this);
		BtnBinding.setOnClickListener(this);
	}

	public void onClick(View v)
	{
		int id = v.getId();
		switch (id)
		{
		case R.id.PLIn://入库
			Intent i1 = new Intent(PLMenuActivity.this,PLTaskListActivity.class);
			i1.putExtra("type", Constants.IN_FIRST);
			startActivity(i1);
			break;
		case R.id.PLOut://出库
			Intent i2 = new Intent(PLMenuActivity.this,PLTaskListActivity.class);
			i2.putExtra("type", Constants.OUT_LAST);
			startActivity(i2);
			break;
		case R.id.PLBorrow://借出
			Intent i4 = new Intent(PLMenuActivity.this,PLTaskListActivity.class);
			i4.putExtra("type", Constants.OUT_BORROW);
			startActivity(i4);
			break;
		case R.id.PLReturn://归还
			Intent i3 = new Intent(PLMenuActivity.this,PLTaskListActivity.class);
			i3.putExtra("type", Constants.IN_RETURN);
			startActivity(i3);
			break;
		case R.id.PLTransfer: //移库
			Intent i5 = new Intent(PLMenuActivity.this,PLTaskListActivity.class);
			i5.putExtra("type", Constants.TRANS);
			startActivity(i5);
			break;
		case R.id.PLInventory:
			Intent i6 = new Intent(PLMenuActivity.this,PLInventoryTaskActivity.class);
			i6.putExtra("type",StaticUtil.ACCOUNTTYPE_PL);
			startActivity(i6);
			break;
		case R.id.PLSearch: 
			Intent i7 = new Intent(PLMenuActivity.this,PLSearchActivity.class);
			startActivity(i7);
			break;
		case R.id.PLBinding: 
			Intent i8 = new Intent(PLMenuActivity.this,PLBindPositionActivity.class);
			startActivity(i8);
			break;
		case R.id.loanMenuBack:
			this.finish();
			break;
		default:
			break;
		}
	}

	@Override
	protected void onResume()
	{
		super.onResume();

	}

	@Override
	protected void onDestroy()
	{
		super.onDestroy();
	}

	@Override
	public boolean onKeyDown(int keyCode, KeyEvent event)
	{
		// TODO Auto-generated method stub
		return super.onKeyDown(keyCode, event);
	}
}
