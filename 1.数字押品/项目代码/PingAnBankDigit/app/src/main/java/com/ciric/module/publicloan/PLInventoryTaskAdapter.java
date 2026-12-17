/**
 * 
 */
package com.ciric.module.publicloan;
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
/**
 * <p>@author tangjn</p>
 * <p>@date 2017-3-14</p>
 */
public class PLInventoryTaskAdapter extends BaseAdapter {
		//
		private LayoutInflater mInflater;
		private ArrayList<CheckPlanTaskBean> checkPlanTask_list;
		
		public PLInventoryTaskAdapter(Context context, ArrayList<CheckPlanTaskBean> checkPlanTaskList) {
	        this.checkPlanTask_list = checkPlanTaskList;
	        mInflater = LayoutInflater.from(context);
	        
	    }

		public View getView(int position, View convertView, ViewGroup parent) {
			// TODO 自动生成的方法存根
			CheckPlanTaskBean checkPlanTaskBean = checkPlanTask_list.get(position);
			ViewHolder viewHolder = null;	
			if(convertView ==null){
				convertView = mInflater.inflate(R.layout.list_item_inventory_task2, null);			
				viewHolder = new ViewHolder();					
				viewHolder.serial_number = (TextView) convertView.findViewById(R.id.serial_number);
		    	viewHolder.task_id = (TextView) convertView.findViewById(R.id.task_id);
//		    	viewHolder.planname = (TextView) convertView.findViewById(R.id.task_id);
		    	viewHolder.plan_number = (TextView) convertView.findViewById(R.id.plan_number);
		    	viewHolder.plan_state = (TextView) convertView.findViewById(R.id.plan_state);
		    	viewHolder.scope = (TextView) convertView.findViewById(R.id.scope);
		    	viewHolder.create_date = (TextView) convertView.findViewById(R.id.create_date);
		    	viewHolder.plan_type = (TextView) convertView.findViewById(R.id.plan_type);
		    	viewHolder.tv_plan_number_title = (TextView)convertView.findViewById(R.id.tv_plan_number_title);
		    	convertView.setTag(viewHolder);
			}
			else{
				viewHolder = (ViewHolder) convertView.getTag();
			}

			viewHolder.serial_number.setText(String.valueOf(position+1));
			
			viewHolder.task_id.setText(checkPlanTaskBean.getPlanname());
			viewHolder.plan_number.setText(String.valueOf(checkPlanTaskBean.getPlan_number()));
			
			viewHolder.scope.setText(String.valueOf(checkPlanTaskBean.getScope()));
			viewHolder.create_date.setText(String.valueOf(checkPlanTaskBean.getCreate_date()));
			
			if(String.valueOf(checkPlanTaskBean.getPlan_state()).equals("finish"))
			{
				viewHolder.plan_state.setText("完成盘点");
				viewHolder.plan_state.setTextColor(Color.rgb(34,153,188));
			}
			else if(String.valueOf(checkPlanTaskBean.getPlan_state()).equals("working")){
				viewHolder.plan_state.setText("处理中......");
				viewHolder.plan_state.setTextColor(Color.RED);
			}else if(String.valueOf(checkPlanTaskBean.getPlan_state()).equals("unfinish")){
				viewHolder.plan_state.setText("未处理");
				viewHolder.plan_state.setTextColor(Color.RED);
			}else if(String.valueOf(checkPlanTaskBean.getPlan_state()).equals("loss")){
				viewHolder.tv_plan_number_title.setText("盘亏数量：");
				viewHolder.plan_state.setText("盘亏处理");
				viewHolder.plan_state.setTextColor(Color.RED);
			}
			/***
			 * 盘点任务范围：00：全库，01：非全库
			 */
			if(String.valueOf(checkPlanTaskBean.getType()).equals("00")){
				viewHolder.plan_type.setText("全库盘点");
			}else if(String.valueOf(checkPlanTaskBean.getType()).equals("01"))
			{
				viewHolder.plan_type.setText("非全库盘点");
			}
	    	return convertView;
		}

		//获取数组中的信息总量
	    public int getCount() {
	        return checkPlanTask_list.size();
	    }
	    
	    public Object getItem(int position) {
	        return checkPlanTask_list.get(position);
	    }

	    public long getItemId(int position) {
	        return position;
	    }
	  
		public static class ViewHolder{ 
			public TextView serial_number;
			public TextView task_id;
			public TextView plan_number;
	        public TextView scope;
	        public TextView create_date;
	        public TextView plan_state;
	        public TextView plan_type;
	        public TextView tv_plan_number_title;
	    }
	}


