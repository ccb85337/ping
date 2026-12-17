package com.ciric.adapter;

import java.util.List;

import android.content.Context;
import android.graphics.Typeface;
import android.view.View;
import android.view.ViewGroup;
import android.widget.BaseAdapter;
import android.widget.TextView;

import com.ciric.activity.R;
import com.ciric.bean.InputBean;

public class ScanAdapter extends BaseAdapter{
	private List<InputBean> list;
	private Context context;
	public ScanAdapter(Context context, List<InputBean> list)
	{
		super();
		this.list=list;
		this.context=context;
		
	}
	public int getCount() {
		return list.size();
	}
	public Object getItem(int arg0) {
		return list.get(arg0);
	}
	public long getItemId(int arg0) {
		return arg0;
	}
	public View getView(int arg0, View content, ViewGroup arg2) {
		if(content==null)
		{
			content=View.inflate(context, R.layout.scan_item, null);
		}
		TextView tab=(TextView)content.findViewById(R.id.text_tab_no);
		TextView task=(TextView)content.findViewById(R.id.text_task_no);
		
		TextView state=(TextView)content.findViewById(R.id.text_tab_state);
		InputBean scan=list.get(arg0);
		if(scan.getTab_state().equals("0")){
			state.setText("待处理");
		}else if(scan.getTab_state().equals("1")){
			state.setText("已扫");
		}else if(scan.getTab_state().equals("2")){
			state.setText("完成提交");
		}
		tab.setText(scan.getTab_no());
		task.setText(scan.getTask_no());
//		state.setText(scan.getTab_state());
		return content;
	}

}
