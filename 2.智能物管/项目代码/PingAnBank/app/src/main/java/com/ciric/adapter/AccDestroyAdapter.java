package com.ciric.adapter;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;

import com.ciric.activity.AccDetailActivity;
import com.ciric.activity.AccOutActivity;
import com.ciric.activity.R;
import com.ciric.activity.SearchTagActivity;
import com.ciric.bean.Account;
import com.ciric.bean.PubInOutBean;
import com.ciric.util.UIHelper;

import android.content.Context;
import android.content.Intent;
import android.graphics.Color;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.AdapterView;
import android.widget.AdapterView.OnItemClickListener;
import android.widget.AdapterView.OnItemLongClickListener;
import android.widget.BaseAdapter;
import android.widget.CheckBox;
import android.widget.CompoundButton;
import android.widget.LinearLayout;
import android.widget.ListView;
import android.widget.TextView;
import android.widget.Toast;
import android.widget.CompoundButton.OnCheckedChangeListener;

public class AccDestroyAdapter extends BaseAdapter{
	private LayoutInflater mInflater;
	// 用来控制CheckBox的选中状况  
	public static HashMap<Integer, Boolean> isSelected;
	private List<Account> list;
	private Context context;
	public AccDestroyAdapter(Context context, List<Account> list){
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
	// 初始化
    public void init() {
    	isSelected = new HashMap<Integer, Boolean>();
        for (int i = 0; i < list.size(); i++) {
        	Account scanData=list.get(i);
        	if(scanData.getState().equals("已扫描")){
        		isSelected.put(i, true);
        	}else{
        		isSelected.put(i, false);
        	}
        }
    }
	//getView
	public View getView(final int position, View view, ViewGroup arg2) {
		Account scan=list.get(position);
		ViewHolder viewHolder = null;
		if(view==null){
//			view=View.inflate(context, com.ciric.activity.R.layout.insh_lv_item, null);
			view = mInflater.inflate(R.layout.list_item_account_destroy, null);
			
			viewHolder = new ViewHolder();
			viewHolder.rfid_code=(TextView)view.findViewById(R.id.rfid_code);
			viewHolder.acc_name=(TextView)view.findViewById(R.id.acc_name);
			viewHolder.acc_no=(TextView)view.findViewById(R.id.acc_no);
			viewHolder.state=(TextView)view.findViewById(R.id.acc_state);
			viewHolder.position=(TextView)view.findViewById(R.id.acc_posi);
			viewHolder.cb=(CheckBox)view.findViewById(R.id.cb);
			viewHolder.stcon = (LinearLayout)view.findViewById(R.id.st_con);
			viewHolder.target_list = (ListView)view.findViewById(R.id.ListTarget);
			view.setTag(viewHolder);
		}else{
			viewHolder = (ViewHolder) view.getTag();
		}
		viewHolder.cb.setOnCheckedChangeListener(null);
		if(isSelected!=null && isSelected.containsKey(position)){
	        viewHolder.cb.setChecked(isSelected.get(position));
	    }else{
	        viewHolder.cb.setChecked(false);
	    }
		view.setBackgroundResource(R.drawable.border);
		viewHolder.acc_name.setText(scan.getAcc_name());
		viewHolder.acc_no.setText(scan.getAcc_no());
		viewHolder.rfid_code.setText(scan.getRfid_code());
		viewHolder.position.setText(scan.getPosition());
		viewHolder.state.setText(scan.getState());
//		if(scan.getState().equals("已扫描")){
//			view.setBackgroundResource(R.drawable.border_yes);
//		}else if(scan.getState().equals("已绑定")){
//			view.setBackgroundResource(R.drawable.bg_list_item_acc_binded_4);
//		}else if(scan.getState().equals("已完成")){
//			view.setBackgroundResource(R.drawable.border_finish);
//		}
//		else{
//			view.setBackgroundResource(R.drawable.border);
//		}
		if(scan.getState().equals("已扫描")){
			view.setBackgroundResource(R.drawable.border_yes);
		}
		
		AccDestroyChildAdapter accAdapter=new AccDestroyChildAdapter(context, scan.getTarget());
		viewHolder.target_list.setAdapter(accAdapter);		
		accAdapter.notifyDataSetChanged();
		UIHelper.setListViewHeightBasedOnChildren(viewHolder.target_list);
		final ListView lv = viewHolder.target_list;
		viewHolder.target_list.setOnItemLongClickListener(new OnItemLongClickListener(){
			public boolean onItemLongClick(AdapterView<?> arg0, View arg1,
					int arg2, long arg3)
			{
				// TODO Auto-generated method stub
				Toast.makeText(context, "查找", Toast.LENGTH_SHORT).show();
				Intent in = new Intent(context,SearchTagActivity.class); 
				in.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK);  
				Account acc = (Account)lv.getItemAtPosition(arg2);
				in.putExtra("tag_id", acc.getRfid_code());
				in.putExtra("sysposi", acc.getPosition());
				context.startActivity(in);//startActivityForResult(in, 100); 
				return false;
			}
		});
		viewHolder.target_list.setOnItemClickListener(new OnItemClickListener(){
			public void onItemClick(AdapterView<?> arg0, View arg1, int arg2,
					long arg3)
			{
				// TODO Auto-generated method stub
				Toast.makeText(context,"联网查询",Toast.LENGTH_SHORT).show();
				Account acc = (Account)lv.getItemAtPosition(arg2);
				Intent in = new Intent(context,AccDetailActivity.class);
				in.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK);  
				in.putExtra("rfidcode", acc.getRfid_code());
				context.startActivity(in);
			}
		});
		
//		if(scan.getState().equals("0")){
//			viewHolder.state.setText("待处理");
//		}else if(scan.getState().equals("1")){
//			viewHolder.state.setText("已完成");
//		}else if(scan.getState().equals("3")){
//			viewHolder.state.setText("已扫描");
//			view.setBackgroundResource(R.drawable.border_yes);
//			
//		}else if(scan.getState().equals("4")){
//			viewHolder.state.setText("已绑定");
//			viewHolder.cb.setChecked(false);
//		}
		final int pos = position;
		viewHolder.cb.setOnCheckedChangeListener(new OnCheckedChangeListener() {
	        public void onCheckedChanged(CompoundButton buttonView, boolean isChecked) {
		        isSelected.put(pos,isChecked);
	        }
	    });
		return view;
	}
	public static class ViewHolder{ 
		public CheckBox cb;
		public TextView rfid_code;
		public TextView acc_name;
        public TextView acc_no;
        public TextView state;
        public TextView position;
        public LinearLayout stcon;
        public ListView target_list;
    }
}
