package com.ciric.adapter;
import java.util.List;
import com.ciric.activity.R;
import com.ciric.bean.Apply;
import android.content.Context;
import android.graphics.Color;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.BaseAdapter;
import android.widget.TextView;
public class AccApplyListAdapter extends BaseAdapter{
	private LayoutInflater mInflater;
	private List<Apply> list;
	private Context context;
	public AccApplyListAdapter(Context context, List<Apply> list){
		super();
		this.list=list;
		this.context=context;
		mInflater = LayoutInflater.from(context);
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
		Apply apply=list.get(position);
		ViewHolder viewHolder = null;
		if(view==null){
			view = mInflater.inflate(R.layout.list_item_account_applylist, null);
			viewHolder = new ViewHolder();
			viewHolder.applyId=(TextView)view.findViewById(R.id.TvApplyID);
			viewHolder.downloadTime=(TextView)view.findViewById(R.id.TvDownLoadTime);
			viewHolder.applyState=(TextView)view.findViewById(R.id.TvApplyState);
			
			view.setTag(viewHolder);
		}else{
			viewHolder = (ViewHolder) view.getTag();
		}
		
		
		viewHolder.applyId.setText(apply.getApplyId());
		viewHolder.downloadTime.setText(apply.getDownloadTime());
		
		if(apply.getApplyState().equals("1")){
			viewHolder.applyState.setTextColor(Color.rgb(255,152,41));
			viewHolder.applyState.setText("完成");
		}else if(apply.getApplyState().equals("0")){
			viewHolder.applyState.setText("待处理");
			viewHolder.applyState.setTextColor(Color.rgb(140,140,140));
		}
		return view;
	}
	public static class ViewHolder{ 
		public TextView applyId;
        public TextView downloadTime;
        public TextView applyState;

    }
}
