package com.ciric.module.publicloan;

import android.content.Context;
import android.graphics.Color;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.BaseAdapter;
import android.widget.LinearLayout;
import android.widget.TextView;
import com.ciric.activity.R;
import java.util.ArrayList;

/**
 * Created by Administrator on 2016/6/21.
 */
public class PLAddInAdapter extends BaseAdapter
{
	//
	private LayoutInflater mInflater;
	private ArrayList<CommenBean> beanList;
	private String moduleType;

	public PLAddInAdapter(Context context, ArrayList<CommenBean> beans,String moduleType)
	{
		this.beanList = beans;
		mInflater = LayoutInflater.from(context);
		this.moduleType = moduleType;
	}

	public View getView(int position, View convertView, ViewGroup parent)
	{
		CommenBean cb = beanList.get(position);
		ViewHolder viewHolder = null;
		if (convertView == null)
		{
			convertView = mInflater.inflate(R.layout.list_item_publicloan_inlist, null);
			viewHolder = new ViewHolder();
			// viewHolder.TvSerialNumber =
			// (TextView)convertView.findViewById(R.id.TvSerialNumber);
			viewHolder.TvSelect = (TextView) convertView.findViewById(R.id.TvSelect);
			viewHolder.TvYPSN = (TextView) convertView.findViewById(R.id.TvYPSN);
			viewHolder.TvBorrower = (TextView) convertView.findViewById(R.id.TvBorrower);
			viewHolder.TvRfidCode = (TextView) convertView.findViewById(R.id.TvRfidCode);
			viewHolder.TvPosition = (TextView) convertView.findViewById(R.id.TvPosition);
			viewHolder.TvStatus = (TextView) convertView.findViewById(R.id.TvStatus);
			viewHolder.TvSelectStatus = (LinearLayout) convertView.findViewById(R.id.selectStatus);
			viewHolder.TvProveNum = (TextView) convertView.findViewById(R.id.TvProveNum);
			viewHolder.TvProveNo = (TextView)convertView.findViewById(R.id.TvProveNo);
			viewHolder.TvcloseBagId = (TextView)convertView.findViewById(R.id.TvcloseBagId);
			viewHolder.TvproveType = (TextView)convertView.findViewById(R.id.TvproveType);
			viewHolder.TvownerName = (TextView)convertView.findViewById(R.id.TvownerName);
			viewHolder.tvTitleOwnerName = (TextView)convertView.findViewById(R.id.tv_title_ownerName);
//			viewHolder.llProveNo = (LinearLayout)convertView.findViewById(R.id.ll_proveNo);
//			viewHolder.llProveCertOrgName = (LinearLayout)convertView.findViewById(R.id.ll_proveCertOrgName);
//			viewHolder.llProveCertDate = (LinearLayout)convertView.findViewById(R.id.ll_proveCertDate);
//			viewHolder.llProveDueDate = (LinearLayout)convertView.findViewById(R.id.ll_proveDueDate);
//			viewHolder.llCloseBagId = (LinearLayout)convertView.findViewById(R.id.ll_closeBagId);
//			viewHolder.llCrdtCustName = (LinearLayout)convertView.findViewById(R.id.ll_crdtCustName);
//			viewHolder.llYPSN = (LinearLayout)convertView.findViewById(R.id.ll_YPSN);
//			viewHolder.llCtrId = (LinearLayout)convertView.findViewById(R.id.ll_ctrId);
			viewHolder.llProveType = (LinearLayout)convertView.findViewById(R.id.ll_proveType);
			convertView.setTag(viewHolder);
		} else
		{
			viewHolder = (ViewHolder) convertView.getTag();
		}
		// viewHolder.TvSerialNumber.setText(String.valueOf(position+1));
		viewHolder.TvProveNum.setText(cb.getProveNum());
		if (viewHolder.TvProveNum.getText().equals("1")){
			viewHolder.llProveType.setVisibility(View.VISIBLE);
//			viewHolder.llCloseBagId.setVisibility(View.GONE);
//			viewHolder.llCrdtCustName.setVisibility(View.GONE);
//			viewHolder.llYPSN.setVisibility(View.GONE);
//			viewHolder.llCtrId.setVisibility(View.GONE);

//			viewHolder.llProveNo.setVisibility(View.VISIBLE);
//			viewHolder.llProveCertOrgName.setVisibility(View.VISIBLE);
//			viewHolder.llProveCertDate.setVisibility(View.VISIBLE);
//			viewHolder.llProveDueDate.setVisibility(View.VISIBLE);
		}else{
			viewHolder.llProveType.setVisibility(View.GONE);
//			viewHolder.llProveNo.setVisibility(View.GONE);
//			viewHolder.llProveCertOrgName.setVisibility(View.GONE);
//			viewHolder.llProveCertDate.setVisibility(View.GONE);
//			viewHolder.llProveDueDate.setVisibility(View.GONE);

//			viewHolder.llCloseBagId.setVisibility(View.VISIBLE);
//			viewHolder.llCrdtCustName.setVisibility(View.VISIBLE);
//			viewHolder.llYPSN.setVisibility(View.VISIBLE);
//			viewHolder.llCtrId.setVisibility(View.VISIBLE);
		}
		if (moduleType.equals("2") || moduleType.equals("3")){
			viewHolder.tvTitleOwnerName.setText("权属人");
		}
		viewHolder.TvRfidCode.setText(cb.getEpccode());
		viewHolder.TvProveNo.setText(cb.getProveNo());
		viewHolder.TvYPSN.setText(cb.getFileno());
		viewHolder.TvcloseBagId.setText(cb.getCloseBagId());
		viewHolder.TvproveType.setText(cb.getProveType());
		viewHolder.TvownerName.setText(cb.getOwnerName());
		viewHolder.TvBorrower.setText(cb.getBorrower());
		viewHolder.TvPosition.setText(cb.getPosition());
		viewHolder.TvStatus.setText(cb.getStatus());
		convertView.setBackgroundResource(R.drawable.bg_list_item_unselect);
		
		// 状态为已扫描时，字体颜色为黄色，选择框可见
		if (cb.scaned)
		{
			convertView.setBackgroundResource(R.drawable.bg_list_item_selected);
			viewHolder.TvStatus.setTextColor(Color.rgb(255, 85, 0));
			viewHolder.TvSelectStatus.setVisibility(View.VISIBLE);
			// 被绑定时，状态为：已绑定，字体颜色为绿色，选择框不可见
			if (cb.isBind())
			{
				convertView.setBackgroundResource(R.drawable.bg_list_item_bind);
				viewHolder.TvStatus.setTextColor(Color.rgb(122,185,0));
				viewHolder.TvSelectStatus.setVisibility(View.GONE);
			}else{
				viewHolder.TvStatus.setTextColor(Color.rgb(255, 85, 0));
				viewHolder.TvSelectStatus.setVisibility(View.VISIBLE);
			}
		}else{
			viewHolder.TvStatus.setTextColor(Color.rgb(0,0,0));
			viewHolder.TvSelectStatus.setVisibility(View.GONE);
		}
		

		// 选择的状态
		if (cb.select)
		{
			viewHolder.TvSelect.setText("已选");
			viewHolder.TvSelect.setTextColor(Color.rgb(255, 85, 0));
		} else
		{
			viewHolder.TvSelect.setText("未选");
			viewHolder.TvSelect.setTextColor(Color.rgb(111, 111, 111));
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
		public TextView TvSelect;
		public TextView TvRfidCode;
		public TextView TvProveNum;
		public TextView TvProveNo;
		public TextView TvYPSN;
		public TextView TvcloseBagId;
		public TextView TvproveType;
		public TextView TvownerName;
		public TextView tvTitleOwnerName;
//		public LinearLayout llProveNo;

		public TextView TvBorrower;
		public TextView TvPosition;
		public TextView TvStatus;
		public LinearLayout TvSelectStatus;
		public LinearLayout llProveType;


//		public LinearLayout llProveCertOrgName;
//		public LinearLayout llProveCertDate;
//		public LinearLayout llProveDueDate;
//		public LinearLayout llCloseBagId;
//		public LinearLayout llCrdtCustName;
//		public LinearLayout llYPSN;
//		public LinearLayout llCtrId;
	}
}
