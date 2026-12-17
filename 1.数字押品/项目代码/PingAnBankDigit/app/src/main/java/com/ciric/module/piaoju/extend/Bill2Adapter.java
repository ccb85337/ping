/**
 * 
 */
package com.ciric.module.piaoju.extend;

/**
 * <p>@author tangjn</p>
 * <p>@date 2017-3-24</p>
 */
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import com.ciric.activity.R;
import com.ciric.bean.Account;
import com.ciric.bean.PubInOutBean;
import android.content.Context;
import android.graphics.Color;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.BaseAdapter;
import android.widget.CheckBox;
import android.widget.CompoundButton;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.CompoundButton.OnCheckedChangeListener;

public class Bill2Adapter extends BaseAdapter{
	private LayoutInflater mInflater;
	// 用来控制CheckBox的选中状况  
	public static HashMap<Integer, Boolean> isSelected;
	private List<Account> list;
	private Context context;
	public Bill2Adapter(Context context, List<Account> list){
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
			view = mInflater.inflate(R.layout.list_item_bill2, null);
			
			viewHolder = new ViewHolder();
			viewHolder.rfid_code=(TextView)view.findViewById(R.id.rfid_code);
			viewHolder.acc_name=(TextView)view.findViewById(R.id.acc_name);
			viewHolder.acc_no=(TextView)view.findViewById(R.id.acc_no);
			viewHolder.state=(TextView)view.findViewById(R.id.acc_state);
			viewHolder.applyid = (TextView)view.findViewById(R.id.apply_id);
			viewHolder.position=(TextView)view.findViewById(R.id.acc_posi);
			viewHolder.cb=(CheckBox)view.findViewById(R.id.cb);
			viewHolder.stcon = (LinearLayout)view.findViewById(R.id.st_con);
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
		viewHolder.applyid.setText(scan.getApply_id());
		if(scan.getState().equals("已扫描")){
			view.setBackgroundResource(R.drawable.border_yes);
		}else if(scan.getState().equals("已绑定")){
//			view.setBackgroundResource(R.drawable.bg_list_item_acc_binded_4);
			view.setBackgroundResource(R.drawable.border_binded);
		}else if(scan.getState().equals("已完成")){
			view.setBackgroundResource(R.drawable.bg_list_item_finishlist);
		}
		else if(scan.getState().equals("已选择")){
			view.setBackgroundResource(R.drawable.border_select_cancle);
		}
		else{
			view.setBackgroundResource(R.drawable.bg_list_item_finishlist);
		}
		
		
		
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
		
		
//		final int pos = position;
//		viewHolder.cb.setOnCheckedChangeListener(new CompoundButton.OnCheckedChangeListener() {
//	        public void onCheckedChanged(CompoundButton buttonView, boolean isChecked) {
//		        isSelected.put(pos,isChecked);
//	        }
//	    });
		
		return view;
	}
	public static class ViewHolder{ 
		public CheckBox cb;
		public TextView rfid_code;
		public TextView acc_name;
        public TextView acc_no;
        public TextView applyid;
        public TextView state;
        public TextView position;
        public LinearLayout stcon;
    }
}
