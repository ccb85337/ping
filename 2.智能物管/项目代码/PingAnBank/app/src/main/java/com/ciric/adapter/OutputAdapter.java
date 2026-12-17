package com.ciric.adapter;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.Iterator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

import android.content.Context;
import android.view.View;
import android.view.ViewGroup;
import android.widget.BaseAdapter;
import android.widget.CheckBox;
import android.widget.TextView;

import com.ciric.activity.R;
import com.ciric.bean.PubInOutBean;

public class OutputAdapter extends BaseAdapter{
	private List<PubInOutBean> outputList;
	private Context context;
	public OutputAdapter(Context context,List<PubInOutBean> beans)
	{
		super();
		this.context=context;
		this.outputList=beans;
	}
	public int getCount() {
		return outputList.size();
	}
	public Object getItem(int arg0) {
		return outputList.get(arg0);
	}
	public long getItemId(int arg0) {
		return arg0;
	}
	public View getView(int arg0, View content, ViewGroup arg2) {
		if(content==null)
		{
			content=View.inflate(context, R.layout.output_item, null);
		}
		PubInOutBean output=outputList.get(arg0);
		TextView tab_no=(TextView)content.findViewById(R.id.text_out_tab);
		TextView borrower=(TextView)content.findViewById(R.id.text_out_borrower);
		TextView tab_state=(TextView)content.findViewById(R.id.text_out_tabState);
		final CheckBox cb=(CheckBox)content.findViewById(R.id.checkbox_show03);
		tab_no.setText(output.getTab_no());
		if(output.getTab_state().equals("0"))
		{
			tab_state.setText("待处理");
		}
		else if(output.getTab_state().equals("1"))
		{
		tab_state.setText("已完成");
		}
		else if(output.getTab_state().equals("2"))
		{
			tab_state.setText("已扫描");
			cb.setChecked(true);//选中绑定
		}
		borrower.setText(output.getBorrower());
		return content;
	}

}
