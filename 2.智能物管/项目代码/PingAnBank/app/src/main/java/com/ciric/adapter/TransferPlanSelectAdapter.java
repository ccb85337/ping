package com.ciric.adapter;
import java.util.ArrayList;
import java.util.HashMap;
import com.ciric.activity.R;
import com.ciric.bean.TransferPlanTaskBean;
import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.BaseAdapter;
import android.widget.CheckBox;
import android.widget.TextView;

public class TransferPlanSelectAdapter extends BaseAdapter {
	//
	private LayoutInflater mInflater;
	private ArrayList<TransferPlanTaskBean> transferTask_list;
	// 用来控制CheckBox的选中状况  
    private static HashMap<Integer,Boolean> isSelected;  
	public TransferPlanSelectAdapter(Context context, ArrayList<TransferPlanTaskBean> transferTaskList) {
        this.transferTask_list = transferTaskList;
        mInflater = LayoutInflater.from(context);
        isSelected = new HashMap<Integer, Boolean>();  
    }

	public View getView(int position, View convertView, ViewGroup parent) {
		// TODO 自动生成的方法存根
		TransferPlanTaskBean checkPlanTaskBean = transferTask_list.get(position);
		ViewHolder viewHolder = null;	
		if(convertView ==null){
			convertView = mInflater.inflate(R.layout.list_item_transfer_task, null);
			
			viewHolder = new ViewHolder();
			viewHolder.cb = (CheckBox) convertView.findViewById(R.id.transfer_task);
	    	viewHolder.plan_name = (TextView) convertView.findViewById(R.id.transfer_task_id);
	    	viewHolder.plan_number = (TextView) convertView.findViewById(R.id.plan_number);
	    	viewHolder.state = (TextView) convertView.findViewById(R.id.plan_state);
	    	//viewHolder.posi_new = (TextView) convertView.findViewById(R.id.posi_new);	    	
	    	convertView.setTag(viewHolder);
		}
		else{
			viewHolder = (ViewHolder) convertView.getTag();
		}
		viewHolder.cb.setChecked(checkPlanTaskBean.isMycheck());
		viewHolder.plan_name.setText(checkPlanTaskBean.getPlanname());
		viewHolder.plan_number.setText(checkPlanTaskBean.getPlan_number());
		viewHolder.state.setText(String.valueOf(checkPlanTaskBean.getPlan_state()));
		
		

		if(String.valueOf(checkPlanTaskBean.getPlan_state()).equals("finish"))
		{
			viewHolder.state.setText("完成调拨");
		}
		else if(String.valueOf(checkPlanTaskBean.getPlan_state()).equals("working")){
			viewHolder.state.setText("处理中");
		}else if(String.valueOf(checkPlanTaskBean.getPlan_state()).equals("unfinish")){
			viewHolder.state.setText("未处理");
		}
		//viewHolder.posi_new.setText(String.valueOf(checkPlanTaskBean.getPosi_new()));
    	return convertView;
	}

	//获取数组中的信息总量
    public int getCount() {
        return transferTask_list.size();
    }
    
    //
    public Object getItem(int position) {
        return transferTask_list.get(position);
    }

    public long getItemId(int position) {
        return position;
    }
    public static void setIsSelected(HashMap<Integer,Boolean> isSelected) {  
    	TransferPlanSelectAdapter.isSelected = isSelected;  
    }  
    public static HashMap<Integer,Boolean> getIsSelected() {  
        return isSelected;  
    }  
	public static class ViewHolder{ 
		public CheckBox cb;
		public TextView plan_name;
		public TextView plan_number;
		public TextView state;
    }
}

