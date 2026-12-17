package com.ciric.adapter;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;

import com.ciric.activity.R;
import com.ciric.bean.CheckPlanTaskBean;
import com.ciric.bean.PlanOverView;

import android.content.Context;
import android.graphics.Color;
import android.text.Html;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.BaseAdapter;
import android.widget.CheckBox;
import android.widget.TextView;

public class CheckPlanSelectAdapter extends BaseAdapter {
	//
	private LayoutInflater mInflater;
	private ArrayList<CheckPlanTaskBean> checkPlanTask_list;
	// 用来控制CheckBox的选中状况  
    private static HashMap<Integer,Boolean> isSelected;  
	public CheckPlanSelectAdapter(Context context, ArrayList<CheckPlanTaskBean> checkPlanTaskList) {
        this.checkPlanTask_list = checkPlanTaskList;
        mInflater = LayoutInflater.from(context);
        isSelected = new HashMap<Integer, Boolean>();  
    }

	public View getView(int position, View convertView, ViewGroup parent) {
		// TODO 自动生成的方法存根
		CheckPlanTaskBean checkPlanTaskBean = checkPlanTask_list.get(position);
		ViewHolder viewHolder = null;	
		if(convertView ==null){
			convertView = mInflater.inflate(R.layout.list_item_checkplan_task, null);
			
			viewHolder = new ViewHolder();
			
			
			viewHolder.cb = (CheckBox)convertView.findViewById(R.id.check_task);
	    	viewHolder.task_id = (TextView) convertView.findViewById(R.id.task_id);
//	    	viewHolder.planname = (TextView) convertView.findViewById(R.id.task_id);
	    	viewHolder.plan_number = (TextView) convertView.findViewById(R.id.plan_number);
	    	viewHolder.plan_state = (TextView) convertView.findViewById(R.id.plan_state);
	    	viewHolder.scope = (TextView) convertView.findViewById(R.id.scope);
	    	viewHolder.create_date = (TextView) convertView.findViewById(R.id.create_date);
	    	viewHolder.plan_type = (TextView) convertView.findViewById(R.id.plan_type);
	    	convertView.setTag(viewHolder);
		}
		else{
			viewHolder = (ViewHolder) convertView.getTag();
		}
//		if(checkPlanTaskBean.isMycheck()==true){
//			viewHolder.cb.setChecked(true);
//		}else{
//			
//		}
		viewHolder.cb.setChecked(checkPlanTaskBean.isMycheck());
		viewHolder.task_id.setText(checkPlanTaskBean.getPlanname());
		viewHolder.plan_number.setText(String.valueOf(checkPlanTaskBean.getPlan_number()));
		
		viewHolder.scope.setText(String.valueOf(checkPlanTaskBean.getScope()));
		viewHolder.create_date.setText(String.valueOf(checkPlanTaskBean.getCreate_date()));
		
		if(String.valueOf(checkPlanTaskBean.getPlan_state()).equals("finish"))
		{
			viewHolder.plan_state.setText("完成盘点");
		}
		else if(String.valueOf(checkPlanTaskBean.getPlan_state()).equals("working")){
			viewHolder.plan_state.setText("处理中");
		}else if(String.valueOf(checkPlanTaskBean.getPlan_state()).equals("unfinish")){
			viewHolder.plan_state.setText("未处理");
		}
		
		if(String.valueOf(checkPlanTaskBean.getType()).equals("1")){
			viewHolder.plan_type.setText("全库盘点");
		}else if(String.valueOf(checkPlanTaskBean.getType()).equals("0")){
			viewHolder.plan_type.setText("非全库盘点");
		}
		
		// 根据isSelected来设置checkbox的选中状况  
		//viewHolder.cb.setChecked(getIsSelected().get(position));  
		
    	return convertView;
	}

	//获取数组中的信息总量
    public int getCount() {
        return checkPlanTask_list.size();
    }
    
    //
    public Object getItem(int position) {
        return checkPlanTask_list.get(position);
    }

    public long getItemId(int position) {
        return position;
    }
    public static void setIsSelected(HashMap<Integer,Boolean> isSelected) {  
    	CheckPlanSelectAdapter.isSelected = isSelected;  
    }  
    public static HashMap<Integer,Boolean> getIsSelected() {  
        return isSelected;  
    }  
	public static class ViewHolder{ 
		public CheckBox cb;
		public TextView task_id;
//		public TextView planname;
		public TextView plan_number;
        public TextView scope;
        public TextView create_date;
        public TextView plan_state;
        public TextView plan_type;
    }
}
