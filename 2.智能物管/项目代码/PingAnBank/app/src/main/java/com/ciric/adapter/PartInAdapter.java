package com.ciric.adapter;

import java.util.HashMap;
import java.util.List;

import com.ciric.activity.R;
import com.ciric.bean.PubInOutBean;

import android.content.Context;
import android.view.View;
import android.view.ViewGroup;
import android.widget.BaseAdapter;
import android.widget.CheckBox;
import android.widget.TextView;

public class PartInAdapter extends BaseAdapter{
	public static HashMap<Integer, Boolean> isSelected;
	private List<PubInOutBean> list;
	private Context context;
	public PartInAdapter(Context context, List<PubInOutBean> list)
	{
		super();
		this.list=list;
		this.context=context;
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
		if(view==null)
		{
			view=View.inflate(context, R.layout.partin_lv_item, null);
		}
		//绑定TextView
		TextView partinTagValue=(TextView)view.findViewById(R.id.partinTagValue);
		TextView partinPersonName=(TextView)view.findViewById(R.id.partinPersonName);
		TextView partinTagState=(TextView)view.findViewById(R.id.partinTagState);
		final CheckBox cb=(CheckBox)view.findViewById(R.id.checkbox_show02);
		
		PubInOutBean scan=list.get(position);
		partinTagValue.setText(scan.getTab_no());
		partinPersonName.setText(scan.getBorrower());
		if(scan.getTab_state().equals("0")){
			partinTagState.setText("待处理");
		}else if(scan.getTab_state().equals("1")){
			partinTagState.setText("已完成");
		}else if(scan.getTab_state().equals("3")){
			partinTagState.setText("已扫描");
			cb.setChecked(true);//选中绑定
		}
		return view;
	}
}
