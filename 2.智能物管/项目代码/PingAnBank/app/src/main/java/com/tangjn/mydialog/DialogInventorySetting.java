package com.tangjn.mydialog;

import java.util.ArrayList;

import com.ciric.activity.R;
import com.ciric.adapter.InventoryPositionsAdapter;
import com.ciric.bean.InventoryPosition;
import com.ciric.util.InventoryUtil;

import android.annotation.SuppressLint;
import android.app.Dialog;
import android.content.Context;
import android.os.Bundle;
import android.util.DisplayMetrics;
import android.view.LayoutInflater;
import android.view.View;
import android.view.Window;
import android.view.WindowManager;
import android.widget.AbsListView;
import android.widget.AbsListView.OnScrollListener;
import android.widget.AdapterView;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.ImageView;
import android.widget.ListView;
import android.widget.RadioButton;
import android.widget.RadioGroup;
import android.widget.Spinner;
import android.widget.TextView;
import android.widget.Toast;
import android.widget.AdapterView.OnItemSelectedListener;

@SuppressLint("NewApi")
public class DialogInventorySetting extends Dialog{
	    private Context context;
	    private OnClickListener onClickListener;
	    
	    private RadioGroup GrpSelectData;
	    private RadioButton RadAllData;
	    private RadioButton RadUnScan;
	    private RadioButton RadScaned;
	    
	    private ListView LvPosition;
	    private Button BtnSelectAll;
	    private int scrollPosition;
	    
	    private TextView TvInfo;
	    private Button save;
	    
	    public  ArrayList<InventoryPosition> position_list = new ArrayList<InventoryPosition>();
	    
	    
//	    public static String SELECT_ALL_POSITION ="";
//	    public static String SELECT_ONE_POSITION ="ONE";
	    

	    
//	    public String selectPositionType = SELECT_ALL_POSITION;
//	    public String selectShowDataType = SELECT_DATA_ALLALL;
	    
	    /**
	     * 是否选择全部货架位，如果是全选，position不必赋值
	     * 如果不是全选，需要给position赋值
	     */
	    public boolean isSelectAll = true;
	    public String position = null;
	    public boolean isShowAll = true;
	    public String state = null;
	    public int position_index  = 0;
	    public DialogInventorySetting(Context _context) {
			super(_context);
			// TODO Auto-generated constructor stub
			context = _context;
		}
	    
	    public interface OnClickListener {	   
	    	public void onClickSelectAllPositions();	 
	    	public void onClickSelectOnePosition();
	    	public void save();
	    }
	 
	    public void setOnClicklistener(OnClickListener clickListenerInterface) {
	            this.onClickListener = clickListenerInterface;
	    }
	    
	    @Override
		protected void onCreate(Bundle savedInstanceState) {
			// TODO Auto-generated method stub
			super.onCreate(savedInstanceState);
			init();
		}


		public void init(){
			LayoutInflater inflater = LayoutInflater.from(context);
			View view = inflater.inflate(R.layout.popwindow_inventory_setting, null);
			setContentView(view);
			initView(view);
			Window dialogWindow = getWindow();
			WindowManager.LayoutParams lp = dialogWindow.getAttributes();
			DisplayMetrics d = context.getResources().getDisplayMetrics(); // 获取屏幕宽、高用
			lp.width 	= (int) (d.widthPixels * 1); // 高度设置为屏幕的0.6
			//lp.height 	= (int) (d.heightPixels * 0.8); // 高度设置为屏幕的0.6
			dialogWindow.setAttributes(lp);
	    }
		
		public void initView(View v){
		      GrpSelectData		= (RadioGroup)v.findViewById(R.id.grp_select_data);
		      RadAllData		= (RadioButton)v.findViewById(R.id.show_all);
		      RadUnScan			= (RadioButton)v.findViewById(R.id.show_unscan);
		      RadScaned			= (RadioButton)v.findViewById(R.id.show_scan);
		    
		      LvPosition 		= (ListView)findViewById(R.id.listview_select_position);
		      BtnSelectAll		= (Button)findViewById(R.id.select_all_positions);
		      TvInfo			= (TextView)v.findViewById(R.id.info);
		      save				= (Button)v.findViewById(R.id.save);
		      
		      
		      
		      GrpSelectData.setOnCheckedChangeListener(new RadioGroup.OnCheckedChangeListener() {
					public void onCheckedChanged(RadioGroup arg0, int checkid) {
						
						// TODO Auto-generated method stub
						if(checkid == RadAllData.getId()){
//							Toast.makeText(context, RadAllData.getText().toString(), Toast.LENGTH_SHORT).show();
//							selectShowDataType = SELECT_DATA_ALLALL;
							isShowAll = true;
							state="";
						}else if(checkid == RadUnScan.getId()){
//							Toast.makeText(context, RadUnScan.getText().toString(), Toast.LENGTH_SHORT).show();
//							selectShowDataType = SELECT_DATA_UNSCAN;
							isShowAll = false;
							state = InventoryUtil.SELECT_DATA_UNSCAN;
//							
						}else if(checkid == RadScaned.getId()){
//							Toast.makeText(context, RadScaned.getText().toString(), Toast.LENGTH_SHORT).show();
							isShowAll = false;
							state = InventoryUtil.SELECT_DATA_SCANED;
						}
//						updateSelectedInfo();
						showSelectedInfo();
					}			    	  
		      });
		      
		      save.setOnClickListener(new View.OnClickListener() {				
		    	  public void onClick(View arg0) {
					// TODO Auto-generated method stub
					Toast.makeText(context, "保存", Toast.LENGTH_SHORT).show();
					onClickListener.save();
		    	  }
		      });
		      
		      LvPosition.setOnItemClickListener(new AdapterView.OnItemClickListener(){
		    	  public void onItemClick(AdapterView<?> arg0, View arg1,
						int index, long arg3) {
		    		  // TODO Auto-generated method stub
		    		  //Toast.makeText(context, String.valueOf(position_list.get(index).getPosition()), Toast.LENGTH_SHORT).show();
		    		  setListViewState(false);		    		 
		    		  position_list.get(index).setSelected(true);
		    		  updateListView();
		    		  /**
		    		   * 
		    		   */
		    		  isSelectAll = false;
		    		  position = position_list.get(index).getPosition();
		  			  LvPosition.setSelection(index); 
		  			  position_index = index;
		    		  
		  			showSelectedInfo();
		    	  }		    	  
		      });
		      LvPosition.setOnScrollListener(new OnScrollListener(){

					public void onScroll(AbsListView arg0, int arg1, int arg2,
							int arg3) {
						// TODO Auto-generated method stub
						  
					}

					public void onScrollStateChanged(AbsListView arg0, int scrollState) {
						// TODO Auto-generated method stub
						if (scrollState == OnScrollListener.SCROLL_STATE_IDLE) {  
							scrollPosition = LvPosition.getFirstVisiblePosition();  
				      }  
					}
		    	  
		      });
		      
		      BtnSelectAll.setOnClickListener(new View.OnClickListener() {				
		    	  public void onClick(View arg0) {
		    		  // TODO Auto-generated method stub
		    		  //Toast.makeText(context, "select all", Toast.LENGTH_SHORT).show();
		    		  setListViewState(true);		    				    		 
		    		  isSelectAll = true;
		    		  position = "";
		    		  updateListView();
		    		  showSelectedInfo();
		    	  }
		      });
		      
		     
		      
//		      updateSelectedInfo();
		      
		}
		
		/***
		 * 初始化货架位选择列表
		 */
		public void initPositionListView(){
			//使能点击
			//SpSelectPosition.setVisibility(View.VISIBLE);
			InventoryPositionsAdapter ap = new InventoryPositionsAdapter(context,position_list);
			LvPosition.setAdapter(ap);
			ap.notifyDataSetChanged();	
			//初始化选择
			try {
				Thread.sleep(10);
			} catch (InterruptedException e) {
				// TODO Auto-generated catch block
				e.printStackTrace();
			}
			initSelect();			
		}	
		
		
		
		/***
		 * 设置选中信息
		 */
		
		public void showSelectedInfo(){
			TvInfo.setText(InventoryUtil.getSelectedInfo(isSelectAll,position,isShowAll,state));
		}
		
		
		/***
		 * 初始化选择界面
		 * 1、首次进入根据默认值进行选中设置
		 * 2、第n+1进入后需要由调用的Activity将相关的值传递过来初始化值，然后再根据这些值进行相关的选中设置
		 */
		public void initSelect(){
			if(isSelectAll){
				setListViewState(true);
			}else{
				//InventoryPosition ip = new InventoryPosition();
				//ip.setPosition(position);
				//ip.setSelected(false);
				//int index = position_list.indexOf(ip);
				//if(index!=-1){
				position_list.get(position_index).setSelected(true);
				//}
				updateListView();
				LvPosition.setSelection(position_index);  
			}
			
			if(isShowAll){
				RadAllData.setChecked(true);
			}else{
				if(state.equals(InventoryUtil.SELECT_DATA_UNSCAN)){
					RadUnScan.setChecked(true);
				}else if(state.equals(InventoryUtil.SELECT_DATA_SCANED)){
					RadScaned.setChecked(true);
				}
			}
			showSelectedInfo();
		}
		
		/**
		 * 更新listview绑定数据的状态
		 * @param isSelect
		 */
		public void setListViewState(boolean isSelect){
			for(int i=0;i<position_list.size();i++){
				position_list.get(i).setSelected(isSelect);
    		}   		  		    		  
			
		}
		/***
		 * 更新listview数据
		 */
		public void updateListView(){
			InventoryPositionsAdapter ap = new InventoryPositionsAdapter(context,position_list);
			LvPosition.setAdapter(ap);
			ap.notifyDataSetChanged();
		}
		
//		public void updateSelectedInfo(){
//			mysql = "";
//			position_sql="";
//			datatype_sql="";
//			String prefix = null;
//			String endfix = null;
//			
//			if(selectPositionType.equals(SELECT_ALL_POSITION)){
//				prefix = "全部货架";
//				
//			}else{
//				prefix = "货架"+selectPositionType;
//				position_sql = " and sys_position_id = '"+selectPositionType+"' ";
//			}
//			
//			if(selectShowDataType.endsWith(SELECT_DATA_ALLALL)){
//				endfix = "->全部押品";
//				
//			}else if(selectShowDataType.endsWith(SELECT_DATA_UNSCAN)){
//				endfix = "->未盘押品";
//				datatype_sql += " and state = '0'";
//			}else if(selectShowDataType.endsWith(SELECT_DATA_SCANED)){
//				endfix = "->已盘押品";
//				datatype_sql += " and state = '1'";
//			}
//			mysql = position_sql + datatype_sql;
//			select_info = prefix+endfix;
//			TvInfo.setText(select_info);
//		}
//		public String getPositionSql(){
//			return position_sql;
//		}
//		
//		public String getDataTypeSql(){
//			return datatype_sql;
//		}
//		public String getMysql(){
//			return mysql;
//		}
//		public String getSelectInfo(){
//			return select_info;
//		}
//		
//		public String getPosition(){
//			return position;
//		}
//		
//		public String getDataType(){
//			return selectShowDataType;
//		}
//
//		public String getState() {
//			return state;
//		}
//
//		public void setState(String state) {
//			this.state = state;
//		}
//
//		public void setPosition(String position) {
//			this.position = position;
//		}
//		
//		public void initSpinnerData(){
//			if(position.length()>0){
//				
//			}
//		}		
}
