package com.ciric.adapter;
import java.util.ArrayList;
import com.ciric.activity.R;
import com.ciric.bean.InventoryPosition;

import android.content.Context;
import android.graphics.Color;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.BaseAdapter;
import android.widget.TextView;
public class InventoryPositionsAdapter extends BaseAdapter{
	private LayoutInflater mInflater;
	private Context context;
	private ArrayList<InventoryPosition> list =  new ArrayList<InventoryPosition>();
	public InventoryPositionsAdapter(Context context, ArrayList<InventoryPosition> _list){
		super();
		this.list=_list;
		this.context=context;
		mInflater = LayoutInflater.from(context);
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
	//getView
	public View getView(final int position, View view, ViewGroup arg2) {
		InventoryPosition ip=list.get(position);
		ViewHolder viewHolder = null;
		if(view==null){
//			view=View.inflate(context, com.ciric.activity.R.layout.insh_lv_item, null);
			view = mInflater.inflate(R.layout.list_item_inventory_positions, null);			
			viewHolder = new ViewHolder();
			viewHolder.tv		=	(TextView)view.findViewById(R.id.iven_posi);
			viewHolder.sn		=	(TextView)view.findViewById(R.id.iven_sn);
			viewHolder.unscan  	= 	(TextView)view.findViewById(R.id.iven_unscan);
			view.setTag(viewHolder);
		}else{
			viewHolder = (ViewHolder) view.getTag();
		}
		if(ip.isSelected()){
			view.setBackgroundColor(Color.rgb(40,155,212));
			viewHolder.sn.setTextColor(Color.WHITE);
			viewHolder.tv.setTextColor(Color.WHITE);
			viewHolder.unscan.setTextColor(Color.WHITE);
		}else{
			view.setBackgroundColor(Color.WHITE);
			viewHolder.sn.setTextColor(Color.rgb(40,155,212));
			viewHolder.tv.setTextColor(Color.BLACK);
			viewHolder.unscan.setTextColor(Color.BLACK);
		}
		
		viewHolder.sn.setText(String.valueOf(position+1));
		viewHolder.tv.setText(ip.getPosition());
		viewHolder.unscan.setText(ip.getUnscanNumber());
		
		return view;
	}
	
	
	public static class ViewHolder{ 
		public TextView sn;
        public TextView tv;
        public TextView unscan;
    }
}
