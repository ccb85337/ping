/**
 *
 */
package com.ciric.module.piaoju.extend;

/**
 * <p>@author tangjn</p>
 * <p>@date 2017-3-24</p>
 */

import com.ciric.activity.R;

import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.TextView;

import androidx.fragment.app.Fragment;
import androidx.fragment.app.FragmentActivity;
import androidx.fragment.app.FragmentPagerAdapter;
import androidx.viewpager.widget.ViewPager;

import java.util.ArrayList;
import java.util.List;

public class Bill2FinishActivity extends FragmentActivity {
    private ViewPager mViewPager;
    private FragmentPagerAdapter mAdapter;
    private List<Fragment> mFragments = new ArrayList<Fragment>();

    private Button BtnUnfinish;
    private Button BtnFinish;

    private String OPTYPE;
    private String PAWNTYPE;
    private String APPLYID;

    private TextView TVApplyInfo;
    private TextView TVTitle;
    private Button BtnBack;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_account_finish_main);
        PAWNTYPE = getIntent().getStringExtra("type");
        OPTYPE = getIntent().getStringExtra("optype");
        APPLYID = getIntent().getStringExtra("applyid");
        mViewPager = (ViewPager) findViewById(R.id.viewpager);
        initView();
        mAdapter = new FragmentPagerAdapter(getSupportFragmentManager()) {
            @Override
            public int getCount() {
                return mFragments.size();
            }

            @Override
            public Fragment getItem(int arg0) {
                return mFragments.get(arg0);
            }
        };

        mViewPager.setAdapter(mAdapter);
        mViewPager.setOnPageChangeListener(new ViewPager.OnPageChangeListener() {
            private int currentIndex;

            public void onPageSelected(int position) {
                resetTabBtn();
                switch (position) {
                    case 0:
                        BtnFinish.setBackgroundResource(R.drawable.bg_tab_white_press);

                        break;
                    case 1:
                        BtnUnfinish.setBackgroundResource(R.drawable.bg_tab_white_press);
                        break;
                }
                currentIndex = position;
            }

            public void onPageScrolled(int arg0, float arg1, int arg2) {

            }

            public void onPageScrollStateChanged(int arg0) {
            }
        });

    }

    protected void resetTabBtn() {
        BtnFinish.setBackgroundResource(R.drawable.bg_tab_white_normal);
        BtnUnfinish.setBackgroundResource(R.drawable.bg_tab_white_normal);
    }

    private void initView() {

        TVApplyInfo = (TextView) findViewById(R.id.TVApplyInfo);
        TVTitle = (TextView) findViewById(R.id.inputTitle);
        BtnBack = (Button) findViewById(R.id.BtnBack);
        BtnBack.setOnClickListener(new View.OnClickListener() {
            public void onClick(View arg0) {
                // TODO Auto-generated method stub
                Bill2FinishActivity.this.finish();
            }
        });
        if (OPTYPE.equals("01")) TVApplyInfo.setText("申请类型：入库");
        if (OPTYPE.equals("02")) TVApplyInfo.setText("申请类型：出库");
        TVTitle.setText("申请单完成明细");
        BtnFinish = (Button) findViewById(R.id.BtnFinish);
        BtnUnfinish = (Button) findViewById(R.id.BtnUnfinish);

        BtnFinish.setOnClickListener(new View.OnClickListener() {
            public void onClick(View arg0) {
                // TODO Auto-generated method stub
                //resetTabBtn();
                //BtnFinish.setBackgroundResource(R.drawable.bg_tab_white_press);
            }
        });
        BtnUnfinish.setOnClickListener(new View.OnClickListener() {
            public void onClick(View arg0) {
                // TODO Auto-generated method stub
                //resetTabBtn();
                //BtnUnfinish.setBackgroundResource(R.drawable.bg_tab_white_press);
            }
        });
        Bill2FragmentFinish ff = new Bill2FragmentFinish();
        Bill2FragmentUnFinish fuf = new Bill2FragmentUnFinish();
        Bundle bundle = new Bundle();
        bundle.putString("optype", OPTYPE);
        bundle.putString("pawntype", PAWNTYPE);
        bundle.putString("applyid", APPLYID);
        ff.setArguments(bundle);
        fuf.setArguments(bundle);
        mFragments.add(ff);
        mFragments.add(fuf);
    }
}

