package com.ciric.module.publicloan;
import java.util.ArrayList;
import com.ciric.activity.R;
import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.BaseAdapter;
import android.widget.TextView;
/**
 * <p>@author tangjn</p>
 * <p>@date 2017-7-21</p>
 */
public class PLTaskListAdapter extends BaseAdapter
{
	//
	private LayoutInflater mInflater;
	private ArrayList<CommenBean> beanList;

	public PLTaskListAdapter(Context context, ArrayList<CommenBean> beans)
	{
		this.beanList = beans;
		mInflater = LayoutInflater.from(context);
	}

	public View getView(int position, View convertView, ViewGroup parent)
	{
		CommenBean cb = beanList.get(position);
		ViewHolder viewHolder = null;
		if (convertView == null)
		{
			convertView = mInflater.inflate(
					R.layout.list_item_publicloan_tasklist, null);
			viewHolder = new ViewHolder();

			viewHolder.TvPlanId = (TextView) convertView
					.findViewById(R.id.TvPlanId);
			viewHolder.TvPlanStatus = (TextView) convertView
					.findViewById(R.id.TvPlanStatus);
			convertView.setTag(viewHolder);
		} else
		{
			viewHolder = (ViewHolder) convertView.getTag();
		}
		viewHolder.TvPlanId.setText(cb.getEpccode());
		viewHolder.TvPlanStatus.setText(cb.getStatus());
		
		if(cb.isSelect()==true)
		{
			convertView.setBackgroundResource(R.drawable.border_select_cancle);
		}else{
			convertView.setBackgroundResource(R.drawable.border);
		}
		return convertView;
	}

	public int getCount()
	{
		return beanList.size();
	}

	public Object getItem(int position)
	{
		return beanList.get(position);
	}

	public long getItemId(int position)
	{
		return position;
	}

	public static class ViewHolder
	{
		// public TextView TvSerialNumber;
		public TextView TvPlanStatus;
		public TextView TvPlanId;
	}
}
