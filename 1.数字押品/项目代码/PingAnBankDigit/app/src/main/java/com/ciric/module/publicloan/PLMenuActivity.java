package com.ciric.module.publicloan;

import android.content.Intent;
import android.os.Bundle;
import android.view.KeyEvent;
import android.view.View;
import android.view.View.OnClickListener;
import android.widget.Button;
import android.widget.RelativeLayout;

import com.ciric.activity.BaseActivity;
import com.ciric.activity.MainActivity;
import com.ciric.activity.PLBatchTaskListActivity;
import com.ciric.activity.PLCKActivity;
import com.ciric.activity.PLGHActivity;
import com.ciric.activity.PLJCActivity;
import com.ciric.activity.PhysicalSamplingActivity;
import com.ciric.activity.R;
import com.ciric.activity.RoleFilterActivity;
import com.ciric.bean.LoginResponse;
import com.ciric.bean.LoginResponseLab;
import com.ciric.util.StaticUtil;
import com.szcatic.common.Constants;

/**
 * <p>
 *
 * @author tangjn
 * </p>
 * <p>
 * @date 2017-6-19
 * </p>
 */
public class PLMenuActivity extends BaseActivity implements OnClickListener {
    // 按键
    private RelativeLayout BtnIn;
    private RelativeLayout BtnOut;
    private RelativeLayout BtnReturnBack;
    private RelativeLayout BtnBorrowOut;
    private RelativeLayout BtnTransfer;
    private RelativeLayout BtnInventory;
    private RelativeLayout BtnInventoryLoss;
    private RelativeLayout BtnSearch;
    private RelativeLayout BtnBinding;
    private RelativeLayout BtnInBatch;
    private RelativeLayout BtnOutBatch;
    private RelativeLayout BtnBorrowBatch;
    private RelativeLayout BtnReturnBatch;
    private RelativeLayout rlPhysicalSampling;
    private Button BtnBack;
//    private LoadingAnimationManager lam;
//    // loading animate:background
//    private RelativeLayout layout;
//    // loading animate:drawable
//    private AnimationDrawable animater;
//    // loading animate:view
//    private View view;
//    // loading animate:textview
//    private TextView textView;

    public void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_publicloan_menu);
//        layout = (RelativeLayout) findViewById(R.id.loading_con);
//        view = (View) findViewById(R.id.directsend_loading_view);
//        animater = (AnimationDrawable) view.getBackground();
//        textView = (TextView) findViewById(R.id.msg);
//        lam = new LoadingAnimationManager(layout, animater, view, textView);
        initView();
    }

    public void initView() {
        //
        BtnIn = (RelativeLayout) findViewById(R.id.PLIn);
        BtnInBatch = (RelativeLayout) findViewById(R.id.PLInBatch);
        BtnOut = (RelativeLayout) findViewById(R.id.PLOut);
        BtnOutBatch = (RelativeLayout) findViewById(R.id.PLOutBatch);
        BtnBorrowBatch = (RelativeLayout)findViewById(R.id.PLBorrowBatch);
        BtnBorrowOut = (RelativeLayout) findViewById(R.id.PLBorrow);
        BtnReturnBack = (RelativeLayout) findViewById(R.id.PLReturn);
        BtnReturnBatch = (RelativeLayout)findViewById(R.id.PLReturnBatch);
        BtnTransfer = (RelativeLayout) findViewById(R.id.PLTransfer);
        BtnInventory = (RelativeLayout) findViewById(R.id.PLInventory);
        BtnInventoryLoss = (RelativeLayout) findViewById(R.id.PLInventoryLoss);
        BtnSearch = (RelativeLayout) findViewById(R.id.PLSearch);
        BtnBack = (Button) findViewById(R.id.loanMenuBack);
        BtnBinding = (RelativeLayout) findViewById(R.id.PLBinding);
        rlPhysicalSampling = (RelativeLayout)findViewById(R.id.rl_PhysicalSampling);
        LoginResponse login = LoginResponseLab.get(getApplicationContext())
                .getLoginResponse();
        if (login.getRoles().get("mortgagejbg") == null){
            rlPhysicalSampling.setVisibility(View.INVISIBLE);
        }
        //
        BtnIn.setOnClickListener(this);
        BtnInBatch.setOnClickListener(this);
        BtnOut.setOnClickListener(this);
        BtnOutBatch.setOnClickListener(this);
        BtnBorrowBatch.setOnClickListener(this);
        BtnReturnBack.setOnClickListener(this);
        BtnReturnBatch.setOnClickListener(this);
        BtnBorrowOut.setOnClickListener(this);
        BtnTransfer.setOnClickListener(this);
        BtnInventory.setOnClickListener(this);
        BtnInventoryLoss.setOnClickListener(this);
        BtnSearch.setOnClickListener(this);
        BtnBack.setOnClickListener(this);
        BtnBinding.setOnClickListener(this);
        rlPhysicalSampling.setOnClickListener(this);
    }

    public void onClick(View v) {
        int id = v.getId();
        switch (id) {
            case R.id.PLIn://入库
                Intent i1 = new Intent(PLMenuActivity.this, PLTaskListActivity.class);
                i1.putExtra("type", Constants.IN_FIRST);
                i1.putExtra("moduleType",Constants.PublicLoan);
                startActivity(i1);
                break;
            case R.id.PLInBatch://批量入库
//                lam.startLoading(Constants.LOADING_DATA);
                Intent i0 = new Intent(PLMenuActivity.this, PLBatchTaskListActivity.class);
                i0.putExtra("type", Constants.IN_FIRST);
                i0.putExtra("moduleType",Constants.PublicLoan);
                startActivity(i0);
                break;
            case R.id.PLOut://出库
                Intent i2 = new Intent(PLMenuActivity.this, PLTaskListActivity.class);
                i2.putExtra("type", Constants.OUT_LAST);
                i2.putExtra("moduleType",Constants.PublicLoan);
                startActivity(i2);
                break;
            case R.id.PLOutBatch://批量出库
                Intent i9 = new Intent(PLMenuActivity.this, PLCKActivity.class);
                i9.putExtra("type", Constants.OUT_LAST);
                i9.putExtra("moduleType",Constants.PublicLoan);
                startActivity(i9);
                break;
            case R.id.PLBorrow://借出
                Intent i4 = new Intent(PLMenuActivity.this, PLTaskListActivity.class);
                i4.putExtra("type", Constants.OUT_BORROW);
                i4.putExtra("moduleType",Constants.PublicLoan);
                startActivity(i4);
                break;
            case R.id.PLBorrowBatch://批量借出
                Intent i10 = new Intent(PLMenuActivity.this, PLJCActivity.class);
                i10.putExtra("type", Constants.OUT_BORROW);
                i10.putExtra("moduleType",Constants.PublicLoan);
                startActivity(i10);
                break;
            case R.id.PLReturn://归还
                Intent i3 = new Intent(PLMenuActivity.this, PLTaskListActivity.class);
                i3.putExtra("type", Constants.IN_RETURN);
                i3.putExtra("moduleType",Constants.PublicLoan);
                startActivity(i3);
                break;
            case R.id.PLReturnBatch:
                Intent i11 = new Intent(PLMenuActivity.this, PLGHActivity.class);
                i11.putExtra("type", Constants.IN_RETURN);
                i11.putExtra("moduleType",Constants.PublicLoan);
                startActivity(i11);
                break;
            case R.id.PLTransfer: //移库
                Intent i5 = new Intent(PLMenuActivity.this, PLTaskListActivity.class);
                i5.putExtra("type", Constants.TRANS);
                i5.putExtra("moduleType",Constants.PublicLoan);
                startActivity(i5);
                break;
            case R.id.PLInventory:
                Intent i6 = new Intent(PLMenuActivity.this, PLInventoryTaskActivity.class);
                i6.putExtra("type", StaticUtil.ACCOUNTTYPE_PL);
                i6.putExtra("moduleType",Constants.PublicLoan);
                startActivity(i6);
                break;
            case R.id.PLInventoryLoss:
                Intent i15 = new Intent(PLMenuActivity.this, PLInventoryLossTaskActivity.class);
                i15.putExtra("type", StaticUtil.ACCOUNTTYPE_PL);
                i15.putExtra("moduleType",Constants.PublicLoan);
                startActivity(i15);
                break;
            case R.id.PLSearch:
                Intent i7 = new Intent(PLMenuActivity.this, PLSearchActivity.class);
                i7.putExtra("moduleType",Constants.PublicLoan);
                startActivity(i7);
                break;
            case R.id.PLBinding:
                Intent i8 = new Intent(PLMenuActivity.this, PLBindPositionActivity.class);
                i8.putExtra("moduleType",Constants.PublicLoan);
                startActivity(i8);
                break;
            case R.id.loanMenuBack:
                Intent intent0 = new Intent(PLMenuActivity.this, RoleFilterActivity.class);
                startActivity(intent0);
                this.finish();
                break;
            case R.id.rl_PhysicalSampling:
                System.out.println("点击    实物抽检按钮");
                Intent invent=new Intent(PLMenuActivity.this, PhysicalSamplingActivity.class);
                invent.putExtra("type", StaticUtil.ACCOUNTTYPE_PL);
                invent.putExtra("moduleType",Constants.PublicLoan);
                startActivity(invent);
                break;
            default:
                break;
        }
    }

    @Override
    public void onBackPressed() {
        // TODO Auto-generated method stub
        super.onBackPressed();
        Intent intent = new Intent(PLMenuActivity.this, RoleFilterActivity.class);
        startActivity(intent);
        finish();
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
        return super.onKeyDown(keyCode, event);
    }
}
