package com.ciric.adapter;

import java.util.ArrayList;
import java.util.List;

import com.ciric.activity.R;
import com.ciric.bean.InputBean;

import android.content.Context;
import android.graphics.Color;
import android.text.Html;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.BaseAdapter;
import android.widget.TextView;

public class InputPlanAdapter extends BaseAdapter {
	//
	private LayoutInflater mInflater;
	private ArrayList<InputBean> inputplan_list;
	public InputPlanAdapter(Context context, ArrayList<InputBean> input_list) {
        this.inputplan_list = input_list;
        mInflater = LayoutInflater.from(context);
    }

	public View getView(int position, View convertView, ViewGroup parent) {
		// TODO 自动生成的方法存根
		InputBean entity = inputplan_list.get(position);
		ViewHolder viewHolder = null;	
		if(convertView ==null){
			convertView = mInflater.inflate(R.layout.list_select_item, null);
			
			viewHolder = new ViewHolder();
	    	viewHolder.tag_id = (TextView) convertView.findViewById(R.id.tag_id);
	    	viewHolder.task_id = (TextView) convertView.findViewById(R.id.task_id);
	    	viewHolder.type = (TextView)convertView.findViewById(R.id.type);
	    	viewHolder.read_state = (TextView) convertView.findViewById(R.id.read_state);
	    	
	    	convertView.setTag(viewHolder);
		}
		else{
			viewHolder = (ViewHolder) convertView.getTag();
		}
		viewHolder.tag_id.setText(entity.getTab_no());
		viewHolder.task_id.setText(entity.getTask_no());
		viewHolder.type.setText(entity.getType());
		
		if(entity.getTab_state().equals("0")){
			//viewHolder.read_state.setTextColor(Color.BLUE);
			viewHolder.read_state.setText("待处理");
		}else if(entity.getTab_state().equals("1")){
			viewHolder.read_state.setText("已扫");
		}else if(entity.getTab_state().equals("2")){
			viewHolder.read_state.setText("完成提交");
		}
		
    	return convertView;
	}

	//获取数组中的信息总量
    public int getCount() {
        return inputplan_list.size();
    }
    
    //
    public Object getItem(int position) {
        return inputplan_list.get(position);
    }

    public long getItemId(int position) {
        return position;
    }
	static class ViewHolder{ 
		public TextView tag_id;
		public TextView task_id;
		public TextView type;
        public TextView read_state;
    }
}
