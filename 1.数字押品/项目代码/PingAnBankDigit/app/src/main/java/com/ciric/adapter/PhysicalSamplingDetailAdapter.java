package com.ciric.adapter;

import android.content.Context;
import android.graphics.Color;
import android.text.SpannableString;
import android.text.Spanned;
import android.text.style.ForegroundColorSpan;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.BaseAdapter;
import android.widget.Button;
import android.widget.TextView;

import com.ciric.activity.R;
import com.ciric.bean.CheckPlanBean;

import java.util.ArrayList;

public class PhysicalSamplingDetailAdapter extends BaseAdapter {
    //
    private LayoutInflater mInflater;
    private ArrayList<CheckPlanBean> list;
    private String taskStatus;

    public PhysicalSamplingDetailAdapter(Context context, ArrayList<CheckPlanBean> _list,String taskStatus) {
        this.list = _list;
        mInflater = LayoutInflater.from(context);
        this.taskStatus = taskStatus;
    }

    public View getView(int position, View convertView, ViewGroup parent) {
        // TODO 自动生成的方法存根
        CheckPlanBean entity = list.get(position);
        PhysicalSamplingDetailAdapter.ViewHolder viewHolder = null;
        if(convertView ==null){
            convertView = mInflater.inflate(R.layout.list_item_spot_inventory_tags, null);

            viewHolder = new PhysicalSamplingDetailAdapter.ViewHolder();
            viewHolder.number = (TextView)convertView.findViewById(R.id.serial_number);
            viewHolder.tag_id = (TextView) convertView.findViewById(R.id.tag_id);
            viewHolder.tag_mortgageCode = (TextView)convertView.findViewById(R.id.tag_mortgageCode);
            viewHolder.btn_take_photo = (Button)convertView.findViewById(R.id.btn_take_photo);
            viewHolder.sys_posi = (TextView) convertView.findViewById(R.id.sys_posi);
            viewHolder.scan_posi = (TextView)convertView.findViewById(R.id.scan_posi);
            viewHolder.read_state = (TextView) convertView.findViewById(R.id.read_state);

            convertView.setTag(viewHolder);
        }
        else{
            viewHolder = (PhysicalSamplingDetailAdapter.ViewHolder) convertView.getTag();
        }
        viewHolder.number.setText(String.valueOf(position+1));
        SpannableString ss = new SpannableString(entity.getTag_id());
        SpannableString tt = new SpannableString(entity.getMortgageCode());
        //ss.setSpan(new ForegroundColorSpan(Color.RED), 0, 7, Spanned.SPAN_EXCLUSIVE_EXCLUSIVE);
        ss.setSpan(new ForegroundColorSpan(Color.BLACK), entity.getTag_id().length()-7, entity.getTag_id().length(), Spanned.SPAN_EXCLUSIVE_EXCLUSIVE);
        viewHolder.tag_id.setText(ss);
        viewHolder.tag_mortgageCode.setText(tt);
        viewHolder.sys_posi.setText(entity.getSys_position_id());
        viewHolder.scan_posi.setText(entity.getScan_position_id());

        if (taskStatus.equals("unFinish")){
            viewHolder.btn_take_photo.setVisibility(View.GONE);
        }

        if(entity.getState().equals("1")){
            viewHolder.read_state.setText("待处理");
        }else if(entity.getState().equals("2")){
            viewHolder.read_state.setText("已扫描");
        }else if(entity.getState().equals("4")){
            viewHolder.read_state.setText("未盘到");
        }

        viewHolder.btn_take_photo.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                onClickCallback.onCallback(position);
            }
        });

        return convertView;
    }

    //获取数组中的信息总量
    public int getCount() {
        return list.size();
    }
    //
    public Object getItem(int position) {
        return list.get(position);
    }

    public long getItemId(int position) {
        return position;
    }
    static class ViewHolder{
        public TextView number;
        public TextView tag_id;
        public TextView tag_mortgageCode;
        public TextView sys_posi;
        public TextView scan_posi;
        public TextView read_state;
        public Button btn_take_photo;
    }

    public static interface OnClickCallback{
        public void onCallback(int size);
    }

    OnClickCallback onClickCallback;

    public void setonClickCallback(OnClickCallback onClickCallback) {
        this.onClickCallback = onClickCallback;
    }
}
