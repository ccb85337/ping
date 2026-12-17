package com.ciric.adapter;
import java.util.ArrayList;
import java.util.HashMap;
import com.ciric.activity.R;
import com.ciric.bean.TransferTaskBean;
import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.BaseAdapter;
import android.widget.CheckBox;
import android.widget.CompoundButton;
import android.widget.CompoundButton.OnCheckedChangeListener;
import android.widget.TextView;

public class TransferPlanTagsAdapter extends BaseAdapter {
	private LayoutInflater mInflater;
	private ArrayList<TransferTaskBean> transferTask_list;
	// 用来控制CheckBox的选中状况  
    private static HashMap<Integer,Boolean> isSelected;  
    private static boolean isAllTransfer = false;
	public TransferPlanTagsAdapter(Context context, ArrayList<TransferTaskBean> transferTaskList) {
        this.transferTask_list = transferTaskList;
        mInflater = LayoutInflater.from(context);
        isSelected = new HashMap<Integer, Boolean>();  
    }

    public int getCount() {
        return transferTask_list.size();
    }
    
    public Object getItem(int position) {
        return transferTask_list.get(position);
    }

    public long getItemId(int position) {
        return position;
    }
    
	public View getView(int position, View convertView, ViewGroup parent) {
		// TODO 自动生成的方法存根
		TransferTaskBean checkPlanTaskBean = transferTask_list.get(position);
		ViewHolderTags viewHolder = null;	
		if(convertView ==null){
			convertView = mInflater.inflate(R.layout.list_item_transfer_tags, null);
			
			viewHolder = new ViewHolderTags();
			viewHolder.cb = (CheckBox) convertView.findViewById(R.id.cb_transfer);
	    	viewHolder.outuser = (TextView) convertView.findViewById(R.id.outuser);
	    	viewHolder.tag_id = (TextView) convertView.findViewById(R.id.tag_id);
	    	viewHolder.posi_now = (TextView) convertView.findViewById(R.id.posi_now);
	    	viewHolder.posi_new = (TextView) convertView.findViewById(R.id.posi_new);
	    	//viewHolder.state = (TextView) convertView.findViewById(R.id.state);
	    	//viewHolder.finish_date = (TextView) convertView.findViewById(R.id.finish_date);
	    	convertView.setTag(viewHolder);
	    	if(isAllTransfer){
		    	for(int i=0;i<transferTask_list.size();i++){
					isSelected.put(i, true);
				}
	    	}
		}
		else{
			viewHolder = (ViewHolderTags) convertView.getTag();
		}
		
		
		//1
		viewHolder.cb.setOnCheckedChangeListener(null);
		
		//2
        if(isSelected!=null && isSelected.containsKey(position))
        {
            viewHolder.cb.setChecked(isSelected.get(position));
        }
        else
        {
            viewHolder.cb.setChecked(false);
        }

		viewHolder.outuser.setText(checkPlanTaskBean.getOutuser());
		viewHolder.tag_id.setText(String.valueOf(checkPlanTaskBean.getTag_id()));
		viewHolder.posi_now.setText(String.valueOf(checkPlanTaskBean.getPosi_now()));
		if(checkPlanTaskBean.getPosi_new().equals("0")){
			viewHolder.posi_new.setText("");
		}else{
			viewHolder.posi_new.setText(checkPlanTaskBean.getPosi_new());
		}
		
//		if(String.valueOf(checkPlanTaskBean.getFinish_date()).equals("0")){
//			viewHolder.finish_date.setText(String.valueOf(checkPlanTaskBean.getFinish_date()));
//		}
//		else{
//			viewHolder.finish_date.setText(String.valueOf(checkPlanTaskBean.getFinish_date().substring(5, checkPlanTaskBean.getFinish_date().length())));
//		}
//		if(checkPlanTaskBean.getState().equals("0")){
//			viewHolder.state.setText("未转移");
//		}else if(checkPlanTaskBean.getState().equals("1")){
//			viewHolder.state.setText("已设定位置");
//		}else if(checkPlanTaskBean.getState().equals("2")){
//			viewHolder.state.setText("完成转移");
//		}
		
		//3
		final int pos = position;
		viewHolder.cb.setOnCheckedChangeListener(new OnCheckedChangeListener() {
            public void onCheckedChanged(CompoundButton buttonView, boolean isChecked) {
                if(isChecked)
                {
                	isSelected.put(pos, isChecked);
                }
                else
                {
                	isSelected.remove(pos);
                }
            }
        });
		
    	return convertView;
	}

	
    public static void setIsSelected(HashMap<Integer,Boolean> isSelected) {  
    	TransferPlanTagsAdapter.isSelected = isSelected;  
    }  
    public static HashMap<Integer,Boolean> getIsSelected() {  
        return isSelected;  
    }  
    
	public static boolean isAllTransfer() {
		return isAllTransfer;
	}

	public static void setAllTransfer(boolean isAllTransfer) {
		TransferPlanTagsAdapter.isAllTransfer = isAllTransfer;
	}

	public static class ViewHolderTags{ 
		public CheckBox cb;
		public TextView outuser;
		public TextView tag_id;
		public TextView posi_now;
        public TextView posi_new;
        //public TextView state;
       // public TextView finish_date;
    }
}

