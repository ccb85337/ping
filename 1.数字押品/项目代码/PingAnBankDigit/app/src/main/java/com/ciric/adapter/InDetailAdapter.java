package com.ciric.adapter;

import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.BaseAdapter;
import android.widget.CheckBox;
import android.widget.CompoundButton;
import android.widget.TextView;

import com.ciric.activity.R;
import com.ciric.bean.PubInOutBean;
import com.ciric.module.publicloan.CommenBean;

import java.util.HashMap;
import java.util.List;

public class InDetailAdapter extends BaseAdapter {
    private LayoutInflater mInflater;
    // 用来控制CheckBox的选中状况  
    public static HashMap<Integer, Boolean> isSelected;
    private List<CommenBean> list;
    private Context context;
    private int type;
    public InDetailAdapter(Context context, List<CommenBean> list,int type){
        super();
        this.list=list;
        this.context=context;
        this.type = type;
        mInflater = LayoutInflater.from(context);
        init();
    }
    //返回总数
    public int getCount() {
        return list.size();
    }
    //返回当前的项
    public Object getItem(int arg0) {
        return list.get(arg0);
    }
    //返回当前项的Id
    public long getItemId(int arg0) {
        return arg0;
    }
    // 初始化
    public void init() {
        isSelected = new HashMap<Integer, Boolean>();
        for (int i = 0; i < list.size(); i++) {
            CommenBean scanData=list.get(i);
            if(scanData.getStatus().equals("3")){
                isSelected.put(i, true);
            }else{
                isSelected.put(i, false);
            }
        }
    }
    //getView
    public View getView(final int position, View view, ViewGroup arg2) {
        CommenBean scan=list.get(position);
        InDetailAdapter.ViewHolder viewHolder = null;
        if(view==null){
//			view=View.inflate(context, com.ciric.activity.R.layout.insh_lv_item, null);
            view = mInflater.inflate(R.layout.insh_lv_item, null);

            viewHolder = new InDetailAdapter.ViewHolder();
            viewHolder.inshTagValue=(TextView)view.findViewById(R.id.inshTagValue);
            viewHolder.inshPersonName=(TextView)view.findViewById(R.id.inshPersonName);
            viewHolder.inshTagState=(TextView)view.findViewById(R.id.inshTagState);
            viewHolder.cb=(CheckBox)view.findViewById(R.id.inshcheckbox_show);
            view.setTag(viewHolder);
        }else{
            viewHolder = (InDetailAdapter.ViewHolder) view.getTag();
        }
        viewHolder.cb.setOnCheckedChangeListener(null);
        if(isSelected!=null && isSelected.containsKey(position)){
            viewHolder.cb.setChecked(isSelected.get(position));
        }else{
            viewHolder.cb.setChecked(false);
        }
        if (type == 1 || type == 2){
//            viewHolder.cb.setVisibility(View.INVISIBLE);
        }
        viewHolder.inshTagValue.setText(scan.getEpccode());
        viewHolder.inshPersonName.setText(scan.getBorrower());
        if(scan.getStatus().equals("0")){
            viewHolder.inshTagState.setText("待处理");
            if (type == 1 || type == 2){
                viewHolder.cb.setVisibility(View.INVISIBLE);
            }else {
                viewHolder.cb.setVisibility(View.VISIBLE);
            }

        }else if(scan.getStatus().equals("1")){
            viewHolder.inshTagState.setText("已完成");
        }else if(scan.getStatus().equals("3")){
            viewHolder.inshTagState.setText("已扫描");
            viewHolder.cb.setVisibility(View.VISIBLE);
        }else if(scan.getStatus().equals("4")){
            viewHolder.inshTagState.setText("已绑定");
            viewHolder.cb.setChecked(false);
        }
        final int pos = position;
        viewHolder.cb.setOnCheckedChangeListener(new CompoundButton.OnCheckedChangeListener() {
            public void onCheckedChanged(CompoundButton buttonView, boolean isChecked) {
                isSelected.put(pos,isChecked);
            }
        });
        return view;
    }
    public static class ViewHolder{
        public CheckBox cb;
        public TextView inshTagValue;
        public TextView inshPersonName;
        public TextView inshTagState;
    }
}