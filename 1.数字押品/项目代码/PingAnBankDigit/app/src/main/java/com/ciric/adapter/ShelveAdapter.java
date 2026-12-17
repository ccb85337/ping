package com.ciric.adapter;

import java.util.HashMap;
import java.util.List;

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

public class ShelveAdapter extends BaseAdapter{


	private LayoutInflater mInflater;
	// 用来控制CheckBox的选中状况  
	public static HashMap<Integer, Boolean> isSelected;
	private List<PubInOutBean> list;
	private Context context;
	public ShelveAdapter(Context context, List<PubInOutBean> list){
		super();
		this.list=list;
		this.context=context;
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
	
	// 初始化 设置所有都为已经选择
    public void init() {//这个方法只在绑定的时候执行一次，如果不在activity里重新绑定，就不会再执行.
    	isSelected = new HashMap<Integer, Boolean>();
        for (int i = 0; i < list.size(); i++) {
        	isSelected.put(i, true);
        }
    }
	
	//getView
	public View getView(final int position, View view, ViewGroup arg2) {
		PubInOutBean scan=list.get(position);
		ViewHolder viewHolder = null;
		if(view==null)
		{
//			view=View.inflate(context, com.ciric.activity.R.layout.insh_lv_item, null);
			view = mInflater.inflate(R.layout.insh_lv_item, null);
			
			viewHolder = new ViewHolder();
			viewHolder.inshTagValue=(TextView)view.findViewById(R.id.inshTagValue);
			viewHolder.inshPersonName=(TextView)view.findViewById(R.id.inshPersonName);
			viewHolder.inshTagState=(TextView)view.findViewById(R.id.inshTagState);
			viewHolder.cb=(CheckBox)view.findViewById(R.id.inshcheckbox_show);
			view.setTag(viewHolder);
		}else{
			viewHolder = (ViewHolder) view.getTag();
		}
		
		viewHolder.cb.setOnCheckedChangeListener(null);
		
		if(isSelected!=null && isSelected.containsKey(position)){
	        viewHolder.cb.setChecked(isSelected.get(position));//获取isSelected里面复选框的状态，进行显示
	    }else{//这个应该不会被执行，因为在初始化的时候isSelected取的是list里的所有,也既是isSelected不可能为空
	        viewHolder.cb.setChecked(false);
	    }
		viewHolder.inshTagValue.setText(scan.getTab_no());
		viewHolder.inshPersonName.setText(scan.getBorrower());
		if(scan.getTab_state().equals("0")){
			viewHolder.inshTagState.setText("待处理");
		}else if(scan.getTab_state().equals("1")){
			viewHolder.inshTagState.setText("已完成");
		}else if(scan.getTab_state().equals("3")){
			viewHolder.inshTagState.setText("已扫描");
		}else if(scan.getTab_state().equals("4")){
			viewHolder.inshTagState.setText("已绑定");
			viewHolder.cb.setChecked(false);
		}
		final int pos = position;
		viewHolder.cb.setOnCheckedChangeListener(new CompoundButton.OnCheckedChangeListener() {
	        public void onCheckedChanged(CompoundButton buttonView, boolean isChecked) {
		        isSelected.put(pos,isChecked);//把这个复选框的状态保存在isSelected里面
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
