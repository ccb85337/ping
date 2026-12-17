package com.ciric.activity;

import java.util.ArrayList;
import java.util.Iterator;
import java.util.Map;
import java.util.Map.Entry;

import com.ciric.activity.AccApplyListActivity.ExitThread;
import com.ciric.bean.LoginResponse;
import com.ciric.bean.LoginResponseLab;
import com.ciric.module.piaoju.extend.Bill2MenuActivity;
import com.ciric.module.publicloan.PLMenuActivity;
import com.ciric.module.publicloan.YPTZActivity;
import com.ciric.util.AnimateUtil;
import com.ciric.util.CommonUtil;
import com.ciric.util.StaticUtil;

import android.app.Activity;
import android.app.AlertDialog;
import android.content.DialogInterface;
import android.content.Intent;
import android.graphics.drawable.AnimationDrawable;
import android.os.Bundle;
import android.view.KeyEvent;
import android.view.View;
import android.view.View.OnClickListener;
import android.widget.Button;
import android.widget.RelativeLayout;
import android.widget.TextView;
import android.widget.Toast;

public class RoleFilterActivity extends BaseActivity implements OnClickListener
{

	private Button BtnGD;
	private Button BtnZHZL;
	private Button BtnYJK;
	private Button BtnPZ;
	private Button BtnPJ;
	private Button BtnPJ2;
	private TextView roleInfo;
	private Button BtnBack;
	private Button BtnPublicLoan;
	private Button BtnYptz;

	// 等待动画相关
	private RelativeLayout loadingCon;
	private AnimationDrawable loadingAnimation;
	private View DirectInitLoading;

	private AlertDialog.Builder alert_exit;

	@Override
	protected void onCreate(Bundle savedInstanceState)
	{
		// TODO Auto-generated method stub
		super.onCreate(savedInstanceState);
		setContentView(R.layout.activity_rolefilter);
		initView();
		initData();
	}

	public void initView()
	{
		BtnGD = (Button) findViewById(R.id.BtnGeDai);
		BtnZHZL = (Button) findViewById(R.id.BtnZhangHuZiLiao);
		BtnYJK = (Button) findViewById(R.id.BtnYinJianKa);
		BtnPZ = (Button) findViewById(R.id.BtnPingZheng);
		BtnPJ = (Button)findViewById(R.id.BtnPiaoJu);
		BtnPJ2 = (Button)findViewById(R.id.BtnPiaoJu2);
		roleInfo = (TextView) findViewById(R.id.roleInfo);
		BtnBack = (Button) findViewById(R.id.BtnBackToFront);
		BtnPublicLoan = (Button)findViewById(R.id.BtnPublicLoan);
		BtnYptz = (Button)findViewById(R.id.BtnYptz);
		// 动画相关
		loadingCon = (RelativeLayout) findViewById(R.id.loading_con);
		// DirectInitLoading = (View)findViewById(R.id.directsend_loading_view);

		BtnGD.setOnClickListener(this);
		BtnZHZL.setOnClickListener(this);
		BtnYJK.setOnClickListener(this);
		BtnBack.setOnClickListener(this);
		BtnPZ.setOnClickListener(this);
		BtnPJ.setOnClickListener(this);
		BtnPJ2.setOnClickListener(this);
		BtnPublicLoan.setOnClickListener(this);
		BtnYptz.setOnClickListener(this);
		BtnGD.setVisibility(View.GONE);
		BtnZHZL.setVisibility(View.GONE);
		BtnYJK.setVisibility(View.GONE);
		BtnPZ.setVisibility(View.GONE);
		BtnPJ.setVisibility(View.GONE);
		BtnPJ2.setVisibility(View.GONE);
		BtnPublicLoan.setVisibility(View.GONE);
		BtnYptz.setVisibility(View.GONE);

		// 初始化退出提醒框
		alert_exit = new AlertDialog.Builder(this).setTitle("提示")
				.setMessage("您确定要退出登录吗？")
				.setPositiveButton("确定", new DialogInterface.OnClickListener()
				{
					public void onClick(DialogInterface dialog, int which)
					{
						finish();
					}
				}).setNegativeButton("取消", null);

	}

	public void initData()
	{
		LoginResponse login = LoginResponseLab.get(getApplicationContext())
				.getLoginResponse();
		ArrayList<String> rolelist = getRoles(login.getRoles());
		if (rolelist.size()!=0&&rolelist != null)
		{
			// 显示角色权限信息
			roleInfo.setText(rolelist.toString());
			roleInfo.setVisibility(View.GONE);
			// 根据权限显示相应 的按键
			showMenuByRoles(rolelist);
		} else
		{
			roleInfo.setText("无权限，请联系管理员");
		}
		// 根据权限显示相应 的按键
		// showMenuByRoles(rolelist);
	}

	@Override
	protected void onDestroy()
	{
		// TODO Auto-generated method stub
		super.onDestroy();
	}

	@Override
	protected void onPause()
	{
		// TODO Auto-generated method stub
		super.onPause();
	}

	@Override
	protected void onResume()
	{
		// TODO Auto-generated method stub
		super.onResume();
//		stopLoadingAnimate();
		// AnimateUtil.stopLoadingAnimate(loadingCon,
		// loadingAnimation,DirectInitLoading);
	}

	@Override
	protected void onStart()
	{
		// TODO Auto-generated method stub
		super.onStart();
	}

	@Override
	protected void onStop()
	{
		// TODO Auto-generated method stub
		super.onStop();
	}

	public void onClick(View arg0)
	{
		// TODO Auto-generated method stub
		int id = arg0.getId();
//		startLoadingAnimate();
		// AnimateUtil.startLoadingAnimate(loadingCon,
		// loadingAnimation,DirectInitLoading);
		switch (id)
		{
		case R.id.BtnGeDai:
			// 个贷
			Intent intent = new Intent(RoleFilterActivity.this,
					MainActivity.class);
			intent.putExtra("type", StaticUtil.ACCOUNTTYPE_GDYP);
			startActivity(intent);
			// RoleFilterActivity.this.finish();
			break;

		case R.id.BtnZhangHuZiLiao:
			// 账户资料
			Intent zhzl = new Intent(RoleFilterActivity.this,
					AccMenuActivity.class);
			zhzl.putExtra("type", StaticUtil.ACCOUNTTYPE_ZHZL);
			startActivity(zhzl);
			// RoleFilterActivity.this.finish();
			break;

		case R.id.BtnYinJianKa:
			// 账户资料
			Intent yjk = new Intent(RoleFilterActivity.this,
					YjkMenuActivity.class);
			yjk.putExtra("type", StaticUtil.ACCOUNTTYPE_YJK);
			startActivity(yjk);
			// RoleFilterActivity.this.finish();
			break;
		case R.id.BtnBackToFront:
			// Toast.makeText(getApplicationContext(), "back", 1000).show();
//			RoleFilterActivity.this.finish();
			alert_exit.show();
			break;
		case R.id.BtnPingZheng:
			// 凭证
			Intent pz = new Intent(RoleFilterActivity.this,
					VoucherMenuActivity.class);
			pz.putExtra("type", StaticUtil.ACCOUNTTYPE_PZ);
			startActivity(pz);
			break;
		case R.id.BtnPiaoJu:
			// 票据
			Intent pj = new Intent(RoleFilterActivity.this,
					BillMenuActivity.class);
			pj.putExtra("type", StaticUtil.ACCOUNTTYPE_PJ);
			startActivity(pj);
			break;
			
		case R.id.BtnPiaoJu2:
			// 票据
			Intent pj2 = new Intent(RoleFilterActivity.this,
					Bill2MenuActivity.class);
			pj2.putExtra("type", StaticUtil.ACCOUNTTYPE_PJ2);
			startActivity(pj2);
			break;
		case R.id.BtnPublicLoan:
			// 票据
			Intent pl = new Intent(RoleFilterActivity.this,
					PLMenuActivity.class);
//			pl.putExtra("type", StaticUtil.ACCOUNTTYPE_PJ2);
			startActivity(pl);
			finish();
			break;
			case R.id.BtnYptz:
				Intent yptz = new Intent(RoleFilterActivity.this, YPTZActivity.class);
				yptz.putExtra("type",StaticUtil.YPTZ);
				startActivity(yptz);
				break;
		default:

			break;
		}
	}

	public ArrayList<String> getRoles(Map<String, String> roleMap)
	{
		if (roleMap == null)
			return null;
		Iterator it = roleMap.entrySet().iterator();
		ArrayList<String> rolelist = new ArrayList<String>();
		while (it.hasNext())
		{
			Entry<String, Object> entry = (Entry) it.next();
			Object oj = entry.getKey();
			String role = oj.toString();
			if (role.equals("auditor") || role.equals("common"))
			{
				if (!rolelist.contains(StaticUtil.GEDAI))
				{
					rolelist.add(StaticUtil.GEDAI);
				}
			} else if (role.equals("zhzljbg") || role.equals("zhzlfkg"))
			{
				if (!rolelist.contains(StaticUtil.ZHANGHUZILIAO))
				{
					rolelist.add(StaticUtil.ZHANGHUZILIAO);
				}
			} else if (role.equals("yjkjbg") || role.equals("yjkfhg"))
			{
				if (!rolelist.contains(StaticUtil.YINJIANKA))
				{
					rolelist.add(StaticUtil.YINJIANKA);
				}
			} else if (role.indexOf("zhzl") != -1)
			{
				if (!rolelist.contains(StaticUtil.ZHANGHUZILIAO))
				{
					rolelist.add(StaticUtil.ZHANGHUZILIAO);
				}
			} else if (role.equals("pzzgg") || role.equals("pzkgg"))
			{
				if (!rolelist.contains(StaticUtil.PINGZHENG))
				{
					rolelist.add(StaticUtil.PINGZHENG);
				}
			} else if (role.equals("billmgrjbg") || role.equals("billmgrfhg"))
			{
				if (!rolelist.contains(StaticUtil.PIAOJU))
				{
					rolelist.add(StaticUtil.PIAOJU);
				}
			}
			else if (role.equals("draftjbg") || role.equals("draftfhg")||role.equals("draftglg")||role.equals("draftzgg"))
			{
				if (!rolelist.contains(StaticUtil.PIAOJU2))
				{
					rolelist.add(StaticUtil.PIAOJU2);
				}
			}
			else if (role.equals("mortgagefhg") || role.equals("mortgagejbg"))
			{
				if (!rolelist.contains(StaticUtil.PUBLICLOAN))
				{
					rolelist.add(StaticUtil.PUBLICLOAN);
				}
			}
			if(role.equals("bizadmin")){
				if (!rolelist.contains(StaticUtil.GEDAI))
				{
					rolelist.add(StaticUtil.GEDAI);
				}
//				if (!rolelist.contains(StaticUtil.ZHANGHUZILIAO))
//				{
//					rolelist.add(StaticUtil.ZHANGHUZILIAO);
//				}
//				if (!rolelist.contains(StaticUtil.YINJIANKA))
//				{
//					rolelist.add(StaticUtil.YINJIANKA);
//				}
//				if (!rolelist.contains(StaticUtil.PINGZHENG))
//				{
//					rolelist.add(StaticUtil.PINGZHENG);
//				}
//				if (!rolelist.contains(StaticUtil.PIAOJU))
//				{
//					rolelist.add(StaticUtil.PIAOJU);
//				}
//				if (!rolelist.contains(StaticUtil.PIAOJU2))
//				{
//					rolelist.add(StaticUtil.PIAOJU2);
//				}
				if (!rolelist.contains(StaticUtil.PUBLICLOAN))
				{
					rolelist.add(StaticUtil.PUBLICLOAN);
				}

				if (!rolelist.contains(StaticUtil.YPTZ))
				{
					rolelist.add(StaticUtil.YPTZ);
				}
			}

			if (role.equals("standBookOper")){
				if (!rolelist.contains(StaticUtil.YPTZ))
				{
					rolelist.add(StaticUtil.YPTZ);
				}
			}
		}
		return rolelist;
	}

	public void showMenuByRoles(ArrayList<String> roles)
	{
		for (int i = 0; i < roles.size(); i++)
		{
			if (roles.get(i).equals(StaticUtil.GEDAI))
			{
				BtnGD.setVisibility(View.VISIBLE);
			}
			if (roles.get(i).equals(StaticUtil.ZHANGHUZILIAO))
			{
				BtnZHZL.setVisibility(View.VISIBLE);
			}
			if (roles.get(i).equals(StaticUtil.YINJIANKA))
			{
				BtnYJK.setVisibility(View.VISIBLE);
			}
			if (roles.get(i).equals(StaticUtil.PINGZHENG))
			{
				BtnPZ.setVisibility(View.VISIBLE);
			}
			if (roles.get(i).equals(StaticUtil.PIAOJU))
			{
				BtnPJ.setVisibility(View.VISIBLE);
			}
			if (roles.get(i).equals(StaticUtil.PIAOJU2))
			{
				BtnPJ2.setVisibility(View.VISIBLE);
			}
			if (roles.get(i).equals(StaticUtil.PUBLICLOAN))
			{
				BtnPublicLoan.setVisibility(View.VISIBLE);
			}
			if (roles.get(i).equals(StaticUtil.YPTZ))
			{
				BtnYptz.setVisibility(View.VISIBLE);
			}
		}
		if (roles.size() == 0)
		{
			CommonUtil.showConfirmDialog(getApplicationContext(),
					"该账户尚未分配相关权限！");
		}
	}

	@Override
	public boolean onKeyDown(int keyCode, KeyEvent event)
	{
		// TODO Auto-generated method stub
//		return super.onKeyDown(keyCode, event);
		if(keyCode == KeyEvent.KEYCODE_BACK){
			alert_exit.show();
			return true;
		}
		return false;
	}	
}
