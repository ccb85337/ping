package com.ciric.adapter;

import java.util.ArrayList;
import java.util.List;

import com.ciric.activity.R;
import com.ciric.bean.CheckPlanBean;
import com.ciric.bean.InputBean;

import android.content.Context;
import android.graphics.Color;
import android.text.Html;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.BaseAdapter;
import android.widget.TextView;

public class CheckPlanTagsAdapter extends BaseAdapter {
	//
	private LayoutInflater mInflater;
	private ArrayList<CheckPlanBean> check_tags_list;
	public CheckPlanTagsAdapter(Context context, ArrayList<CheckPlanBean> checktagslist) {
        this.check_tags_list = checktagslist;
        mInflater = LayoutInflater.from(context);
    }

	public View getView(int position, View convertView, ViewGroup parent) {
		// TODO 自动生成的方法存根
		CheckPlanBean entity = check_tags_list.get(position);
		ViewHolder viewHolder = null;	
		if(convertView ==null){
			convertView = mInflater.inflate(R.layout.list_item_checkplan_tags, null);
			
			viewHolder = new ViewHolder();
	    	viewHolder.tag_id = (TextView) convertView.findViewById(R.id.tag_id);
	    	viewHolder.sys_posi = (TextView) convertView.findViewById(R.id.sys_posi);
	    	viewHolder.scan_posi = (TextView)convertView.findViewById(R.id.scan_posi);
	    	viewHolder.read_state = (TextView) convertView.findViewById(R.id.read_state);
	    	
	    	convertView.setTag(viewHolder);
		}
		else{
			viewHolder = (ViewHolder) convertView.getTag();
		}
		viewHolder.tag_id.setText(entity.getTag_id());
		viewHolder.sys_posi.setText(entity.getSys_position_id());
		viewHolder.scan_posi.setText(entity.getScan_position_id());
		
		if(entity.getState().equals("0")){
			//viewHolder.read_state.setTextColor(Color.BLUE);
			viewHolder.read_state.setText("待处理");
		}else if(entity.getState().equals("1")){
			viewHolder.read_state.setText("已扫描");
		}else if(entity.getState().equals("2")){
			viewHolder.read_state.setText("完成提交");
		}
		
    	return convertView;
	}

	//获取数组中的信息总量
    public int getCount() {
        return check_tags_list.size();
    }
    //
    public Object getItem(int position) {
        return check_tags_list.get(position);
    }

    public long getItemId(int position) {
        return position;
    }
	static class ViewHolder{ 
		public TextView tag_id;
		public TextView sys_posi;
		public TextView scan_posi;
        public TextView read_state;
    }
}
