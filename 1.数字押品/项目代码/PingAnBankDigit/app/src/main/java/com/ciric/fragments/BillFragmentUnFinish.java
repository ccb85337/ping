package com.ciric.fragments;

import java.util.ArrayList;

import com.ciric.activity.AccDetailActivity;
import com.ciric.activity.AccInActivity;
import com.ciric.activity.R;
import com.ciric.adapter.AccAdapter;
import com.ciric.adapter.BillAdapter;
import com.ciric.bean.Account;
import com.ciric.db.DBFactory;

import android.content.Context;
import android.content.Intent;
import android.os.Bundle;

import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.AdapterView;
import android.widget.ListView;
import android.widget.TextView;
import android.widget.Toast;
import android.widget.AdapterView.OnItemClickListener;

import androidx.fragment.app.Fragment;

public class BillFragmentUnFinish extends Fragment {
    private ListView ListViewFragment;
    private BillAdapter accAdapter = null;//ListView适配器
    private ArrayList<Account> accounts = new ArrayList<Account>();
    private Context mContext;
    private DBFactory dbFactory;

    private String optype;
    private String pawntype;
    private String applyid;

    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container, Bundle savedInstanceState) {
        //获取上下文对象
        mContext = getActivity().getApplicationContext();
        //获取数据库对象
        dbFactory = new DBFactory(mContext);
        //获取activity中传递过来的参数
        Bundle bundle1 = getArguments();
        optype = bundle1.getString("optype");
        pawntype = bundle1.getString("pawntype");
        applyid = bundle1.getString("applyid");
        //获取未完成的数据
        accounts = dbFactory.getInAccountTaskList(optype, "待处理", pawntype, applyid);
        //获取布局对象
        View v = inflater.inflate(R.layout.fragment_finish_main, container, false);
        //获取listview
        ListViewFragment = (ListView) v.findViewById(R.id.ListViewFragment);
        //
        ListViewFragment.setClickable(true);
        ListViewFragment.setOnItemClickListener(new OnItemClickListener() {
            public void onItemClick(AdapterView<?> arg0, View arg1, int arg2,
                                    long arg3) {
                Toast.makeText(mContext, "开发中......", Toast.LENGTH_SHORT).show();
//				Log.e("clicked","clicked");
//				Account acc = (Account)ListViewFragment.getItemAtPosition(arg2);
//				Toast.makeText(mContext,acc.getRfid_code(),1000).show();
//				Intent in = new Intent(mContext,AccDetailActivity.class);
//				in.putExtra("rfidcode", acc.getRfid_code());
//				startActivity(in);
            }
        });
        //给listview绑定数据
        accAdapter = new BillAdapter(mContext, accounts);
        ListViewFragment.setAdapter(accAdapter);//绑定适配器
        accAdapter.notifyDataSetChanged();
        return v;

    }
}
