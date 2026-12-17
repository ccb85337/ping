package com.ciric.adapter;

import java.util.ArrayList;
import java.util.List;

import com.ciric.activity.R;

import android.content.Context;
import android.text.Html;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.BaseAdapter;
import android.widget.TextView;

public class MySimpleAdapterForReader extends BaseAdapter {
	//
	private LayoutInflater mInflater;
	private String[] tag_list;
	public MySimpleAdapterForReader(Context context, String[] list) {
        this.tag_list = list;
        mInflater = LayoutInflater.from(context);
    }

	public View getView(int position, View convertView, ViewGroup parent) {
		// TODO 自动生成的方法存根
		String tag = tag_list[position];
		ViewHolder viewHolder = null;	
		if(convertView ==null){
			convertView = mInflater.inflate(R.layout.list_item_layout, null);
			
			viewHolder = new ViewHolder();
	    	viewHolder.tag_item = (TextView) convertView.findViewById(R.id.tv_tag);
	    	
	    	convertView.setTag(viewHolder);
		}
		else{
			viewHolder = (ViewHolder) convertView.getTag();
		}
		viewHolder.tag_item.setText(tag);
		
    	return convertView;
	}

	//获取数组中的信息总量
    public int getCount() {
        return tag_list.length;
    }
    
    //
    public Object getItem(int position) {
        return tag_list[position];
    }

    public long getItemId(int position) {
        return position;
    }
	static class ViewHolder { 
        public TextView tag_item;
        
    }
}
