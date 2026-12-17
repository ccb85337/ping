package com.ciric.activity;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Iterator;
import java.util.List;
import java.util.Map;
import java.util.Map.Entry;
import java.util.Set;
import java.util.Timer;
import java.util.TimerTask;

import zutil.android.Messager;
import android.app.Activity;
import android.app.ProgressDialog;
import android.content.Context;
import android.content.Intent;
import android.graphics.Color;
import android.graphics.drawable.AnimationDrawable;
import android.os.AsyncTask;
import android.os.Bundle;
import android.os.Handler;
import android.os.Message;
import android.os.PowerManager;
import android.os.PowerManager.WakeLock;
import android.util.Log;
import android.view.KeyEvent;
import android.view.View;
import android.view.View.OnClickListener;
import android.view.Window;
import android.widget.AdapterView;
import android.widget.AdapterView.OnItemClickListener;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ImageButton;
import android.widget.ListView;
import android.widget.RelativeLayout;
import android.widget.TextView;
import android.widget.Toast;

import com.ciric.adapter.InventoryDetailAdapter;
import com.ciric.bean.CheckPlanBean;
import com.ciric.bean.CheckPlanUpload;
import com.ciric.bean.InventoryPosition;
import com.ciric.bean.LoginResponse;
import com.ciric.bean.LoginResponseLab;
import com.ciric.db.BigDBFactory;
import com.ciric.db.DBFactory;
import com.ciric.thread.RequestThreads;
import com.ciric.util.Barcode2D;
import com.ciric.util.CheckParser;
import com.ciric.util.IBarcodeResult;
import com.ciric.util.InventoryUtil;
import com.ciric.util.RfidReader;
import com.ciric.util.Sound;
import com.ciric.util.Tools;
import com.ciric.util.resultParser;
import com.tangjn.mydialog.DialogHelper;
import com.tangjn.mydialog.DialogInventoryScanning;
import com.tangjn.mydialog.DialogInventorySetting;
//import com.ciric.util.ReaderUtil;

public class InventoryDetailActivity extends BaseActivity implements ActivityCommen,OnClickListener, IBarcodeResult {
	static final int DOWNLOAD_RETURN = 0x4350;
	static final int WRITEDATATODB_RETURN = 0x4351;
	static final int GETDATAFROMDB_RETURN = 0x4353;
	static final int COMPARESCANDATA_RETURN = 0x4354;
	static final int UPLOAD_RETURN = 0x4355;
	static final int UPDATE_UI = 0x4356;
	static final int GETPOSITIONSINFOFROMDB_RETURN = 0x4357;
	static final int READER_RETURN =0x02;
	static final int UPDATE_UI_SCANNINGDIALOG = 0x4358;
	
	static final int STOPREADING_UPDATETASKOBJSTATE_RETURN = 0x4359;
	
	static final int EXIT = 0x4400;
	private Button 				BtnBack;
	private TextView 			TvInfo;
	private ListView 			LvList;
	
	private ImageButton ImgBtn;
	
	private RelativeLayout 		ANIMATION_loadingCon;
	private AnimationDrawable 	ANIMATION_loadingAnimation;
	private View 				ANIMATION_loadingView;	
	private TextView 			ANIMATION_loadingInfo; 
	private String INFO_downloading = "盘点任务下载中...";
	private String INFO_wait = "努力加载中，请稍候...";
	private String INFO_exitting = "退出中，请稍候...";
	private String INFO_loadingdata = "努力加载中...";
	private String INFO_scanning_cannot_back = "正在扫描！退出前请停止扫描!";
	private String INFO_uploading="正在上传，请稍候...";
	/**
	 * inventory type,such as "个贷"、"账户资料"
	 */
	private String id;
	private String name;
	/**
	 * the download data from server 
	 */
	private String download_data = null;
	/**
	 * database factory
	 */
	private DBFactory dbfactory;
	/**
	 * task list 
	 */
	private ArrayList<CheckPlanBean> tags_list = new ArrayList<CheckPlanBean>();
	/**
	 * list view adapter
	 */
	private InventoryDetailAdapter tagsAdapter;
	/**
	 * select condition
	 */
	private String tTotalSql		="";
	private String tInventoriedSql	="";
	private String aSql				=" and 1=1 ";
	private String cTotalSql		="";
	private String cInventoriedSql	="";
	private String cPosition		="";
	private String cState			="";
	
	private boolean isSelectAll		=true;
	private String settingPosition  ="";
	private boolean isShowAll  		=true;
	private String settingState		="";
	private int 	position_index  =0;
	private RelativeLayout RLInfo;
	private TextView 	TvListInfo;
	private TextView 	TvSelectConditionNumber;
	private TextView 	TvSelectAllNumber;
	
	private EditText 	EtPosition;
	private Button 		BtnScanPosition;
	private Button  	BtnScanObj;
	private Button  	BtnHelper;
	private Button  	BtnSubmit;
	private TextView    TvScanNumber;
	private TextView 	TvTotalNumber;
	
	boolean isScanningPosition 	= false;
	boolean isScanningObj 		= false;
	private Map<String,String> dataMap 			= new HashMap<String,String>();
	private Set<String> listTask = new HashSet();
	private Map<String,String> outTaskDataMap 	= new HashMap<String,String>();
//	private ReaderUtil reader;
	private RfidReader reader;
	private Thread timer1;
	private Map<String,String> allDataMap		= new HashMap<String,String>();
	/**
	 * Scaned and update to the database tags in this map.
	 */
	private Map<String,String> scanedDataMap	= new HashMap<String,String>();
	int scanButtonId;
	private boolean isFunctionKeyClickable = true;
	private WakeLock wakeLock;
	private static String SHELVEFALG = "F";//货架位标签的标志
	private Barcode2D barcode2D;

	private TimerTask task;
	private Timer timer;

	private Handler handler = new Handler(){
		@Override
		public void handleMessage(Message msg) {
			super.handleMessage(msg);
			if(msg.what==DOWNLOAD_RETURN){
				//do nothing
			}
			else if(msg.what==WRITEDATATODB_RETURN){				
							
			}
			else if(msg.what==GETDATAFROMDB_RETURN){
				showSelectInfo();
				showTaskScanState();
				tags_list = (ArrayList<CheckPlanBean>)msg.obj;
				handler.sendEmptyMessage(UPDATE_UI);
			}
			else if(msg.what==UPDATE_UI){
				tagsAdapter = new InventoryDetailAdapter(getApplication(),tags_list);
				LvList.setAdapter(tagsAdapter);
				tagsAdapter.notifyDataSetChanged();
				InventoryUtil.stopLoadingAnimate(ANIMATION_loadingCon,ANIMATION_loadingAnimation,
						ANIMATION_loadingView);
				
			}
			else if(msg.what==GETPOSITIONSINFOFROMDB_RETURN){
				InventoryUtil.stopLoadingAnimate(ANIMATION_loadingCon, ANIMATION_loadingAnimation,
						ANIMATION_loadingView);
				showSettingDialog((ArrayList<InventoryPosition>)msg.obj);
				
			}
			else if(msg.what == READER_RETURN){
				String data = (String) msg.obj;
				Log.e("value",data);
				String value="";
				String[] datas = data.split("--BB--");
				if (datas != null && datas.length == 3) {					
					value = datas[1];
				}else{
					value = data;
				}
				if(isScanningPosition){
//					if(value.indexOf("F")!=-1&&value.length()==24){
//						String posi = value.substring(1,7);
//						EtPosition.setText(posi);
//						scan(scanButtonId);
//					}
				}else if(isScanningObj&&(value.length()==24)){
					value = value.substring(3,24);
					if(value.length()==21){
						dataMap.put(value, value);
						listTask.add(value);
//						scanningDialog.setTagsCount("标签数量"+String.valueOf(dataMap.size()));
						if(dataMap!=null){
							DialogInventoryScanning.setTagsCount("已扫数量："+String.valueOf(dataMap.size()));
						}
					}else{
						outTaskDataMap.put(value, value);
					}
				}								
			}
			
			else if(msg.what==UPDATE_UI_SCANNINGDIALOG){
				
				//set time counter
				String time_count = msg.obj.toString();
				DialogInventoryScanning.setTimeCount("计时："+time_count);
				
				//set number counter
//				int count = compareDataMaps();
//				count += Integer.parseInt(TvScanNumber.getText().toString());
//				DialogInventoryScanning.setTagsCount("盘点实物："+String.valueOf(count));
			}
			else if(msg.what==STOPREADING_UPDATETASKOBJSTATE_RETURN){				
				try {
					tTotalSql = InventoryUtil.getSelectScanSQLCondition(id, isSelectAll, settingPosition, isShowAll, settingState);
					getDataFromDataBase(tTotalSql);
				} catch (Exception e) {
					// TODO Auto-generated catch block
					e.printStackTrace();
					handler.sendEmptyMessage(UPDATE_UI);
				}
			}else if(msg.what==EXIT){
				InventoryDetailActivity.this.finish();
			}
			else if(msg.what==UPLOAD_RETURN){
				InventoryUtil.stopLoadingAnimate(ANIMATION_loadingCon,ANIMATION_loadingAnimation,
						ANIMATION_loadingView);
				if(msg.arg1==-1){					
					Toast.makeText(getApplicationContext(), "网络失败！", 
							Toast.LENGTH_SHORT).show();
				}else{
					resultParser ParserResult = new resultParser();
					try {
						String result = ParserResult.parse(msg.obj.toString());
						//log the message
						//write log to log file
						Log.e("return",msg.obj.toString());
						Tools.writeLog(getApplicationContext(), 
								"[上传返回][盘点任务："+id+"]"+msg.obj.toString()+"\n\n");
						//if return 000.it means upload success.
						if(result.equals("000")){							
							Log.e("result", msg.obj.toString());
							try{
								
								dbfactory.updateInventoryTaskState(id,"2","2");
								//dbfactory.updateInventoryTagsState(id,"1","2");
							}catch(Exception e){
								e.printStackTrace();
							}
							Toast.makeText(getApplicationContext(), 
									"上传成功！", Toast.LENGTH_SHORT).show();
							checkExit();
						}else{
							Toast.makeText(getApplicationContext(), 
									"上传失败！", Toast.LENGTH_SHORT).show();
						}						
					} catch (Exception e) {
						e.printStackTrace();
					}
				}
			}
		}
		
	};
	
	@Override
	public boolean onKeyDown(int keyCode, KeyEvent event) {
		Log.e("keycode",String.valueOf(keyCode));		
		if(keyCode == KeyEvent.KEYCODE_BACK )  
		{  
			checkExit();
		}else if(keyCode == 131){
			if(!isFunctionKeyClickable)
				return false;
			//F1
			scan(R.id.scan_posi);
		}else if(keyCode == 132){
			if(!isFunctionKeyClickable)
				return false;
			//F2
			scan(R.id.scan_obj);
		}else if(keyCode == 158){
			//F3
			if((!isScanningPosition)&&(!isScanningObj)){
				showHelperDialog();
			}
		}else  if (keyCode == 139 || keyCode==280) {
            if (CrashApplication.isNewDevice) {
            	scan(R.id.scan_obj);
            }
            return true;
        }
		return false;       	
	}
	
	public void onClick(View v) {
		switch (v.getId()) {  
        case R.id.back:  
       	 	checkExit();
            break;   
        case R.id.setting_menu:
        	InventoryUtil.startLoadingAnimate(ANIMATION_loadingCon, ANIMATION_loadingAnimation, ANIMATION_loadingView, ANIMATION_loadingInfo,INFO_loadingdata);
        	try{
        		getPositionScanInfoFromDataBase();
        	}catch(Exception e){
        		e.printStackTrace();
        		handler.sendEmptyMessage(UPDATE_UI);
        	}
        	break;
        case R.id.scan_posi:
        	scan(R.id.scan_posi);
        	break;
        	
        case R.id.scan_obj:
        	scan(R.id.scan_obj);
        	break;
        	
        case R.id.helper:
        	if((!isScanningPosition)&&(!isScanningObj)){
				showHelperDialog();
			}
        	break;
        
        case R.id.submit_task:
        	try {
				upload();
			} catch (Exception e) {
				e.printStackTrace();
			}
        	break;
        	        	
        default:  
            break;  
		}  
	}
	
	public void scan(int buttonid){
		scanButtonId = buttonid;
		if(buttonid==R.id.scan_posi){
			if(isScanningObj) {
				Toast.makeText(getApplicationContext(), "请先停止扫描实物！", Toast.LENGTH_SHORT).show();
				return;
			}
			if(!isScanningPosition){
				//开始扫描货架
				try{
//					reader.startRead();
					start();
				}catch(Exception e){
					e.printStackTrace();
					return;
				}
//				setButtonState(BtnScanPosition,true,"再按停止");
//				setButtonState(BtnScanObj,false,null);
//				setButtonState(BtnHelper,false,null);
//				setButtonState(BtnSubmit,false,null);
//				isScanningPosition = true;
//				showScanningDialog();
			}else if(isScanningPosition){
				//停止扫描货架
				setButtonState(BtnScanPosition,true,"扫描货架");
				setButtonState(BtnScanObj,true,null);
				setButtonState(BtnHelper,true,null);
				setButtonState(BtnSubmit,true,null);
				isScanningPosition = false;
				reader.stopRead();
			}
		}else if(buttonid==R.id.scan_obj){
			if(isScanningPosition){
				Toast.makeText(getApplicationContext(), "请先停止扫描货架！", Toast.LENGTH_SHORT).show();
				return;
			}
			if(!isScanningObj){
				if(EtPosition.getText().toString().length()==0){
					Toast.makeText(getApplicationContext(), "货架位为空，请先扫描货架位！", Toast.LENGTH_SHORT).show();
					return;
				}
				//开始扫描实物
				try{
					reader.startRead();
					startRefreshTimer();
				}catch(Exception e){
					e.printStackTrace();
					return;
				}
				setButtonState(BtnScanObj,true,"再按停止");
				setButtonState(BtnScanPosition,false,null);
				setButtonState(BtnHelper,false,null);
				setButtonState(BtnSubmit,false,null);
				isScanningObj = true;
				
				showScanningDialog();
			}else{
				//停止扫描实物
				setButtonState(BtnScanObj,true,"扫描实物");
				setButtonState(BtnScanPosition,true,null);
				setButtonState(BtnHelper,true,null);
				setButtonState(BtnSubmit,true,null);	
				isScanningObj = false;
				reader.stopRead();
				stopRefreshTimer();
			}
		}
	}
	
	public void setButtonState(Button btn,boolean enable,String text){
		btn.setEnabled(enable);
		if(text!=null){
			btn.setText(text);
		}
		
	}
	
	public void getDataMap(){
		String scanedDataSql = InventoryUtil.getAllScanedSQLCondition(id);
		ArrayList<CheckPlanBean> scaned_list	= dbfactory.getMatchTaskNoTagsForCheckPlan(scanedDataSql);
		for(CheckPlanBean obj:scaned_list){
			scanedDataMap.put(obj.getTag_id(),obj.getTag_id());
		}
		
		String allDataSql = InventoryUtil.getAllTotalSQLCondition(id);
		ArrayList<CheckPlanBean> all_list		= dbfactory.getMatchTaskNoTagsForCheckPlan(allDataSql);
		for(CheckPlanBean obj:all_list){
			allDataMap.put(obj.getTag_id(),obj.getTag_id());
		}
	}
	
	public int compareDataMaps(){
		int counter = 0;
//		Iterator it = dataMap.entrySet().iterator();
		Iterator<String> keys = dataMap.keySet().iterator();
		while(keys.hasNext()){
//			Entry<String,Object> entry = (Entry)it.next();
			String key = keys.next();
//			Object oj = entry.getKey();
//			String value = oj.toString();
			if(allDataMap.containsKey(key)&&!(scanedDataMap.containsKey(key))){
				counter++;
			}			
		}
		return counter;
	}
	
	public void showScanningDialog(){
		final DialogInventoryScanning scanningDialog = new DialogInventoryScanning(this);
		//scanningDialog.requestWindowFeature(Window.FEATURE_NO_TITLE);
		scanningDialog.requestWindowFeature(Window.FEATURE_NO_TITLE);
		scanningDialog.setCancelable(false);
		scanningDialog.show();
		if(dataMap!=null){
			DialogInventoryScanning.setTagsCount("标签数量："+String.valueOf(dataMap.size()));
		}
		scanningDialog.setOnClicklistener(new DialogInventoryScanning.OnClickListener(){

			public void stop() {
				timer1.interrupt();
				scan(scanButtonId);
				scanningDialog.dismiss();
				try {
					compareData();
				} catch (Exception e) {
					e.printStackTrace();
				}
			}
			
		});
		timer1 = new Thread(){		
			int i=0;
			@Override
			public void run() {
				super.run();
				
				while(!Thread.currentThread().isInterrupted()){
					
					Messager.send(handler,UPDATE_UI_SCANNINGDIALOG, String.valueOf(i));
					i++;
					try {
						Thread.sleep(1000);
					} catch (InterruptedException e) {
						e.printStackTrace();
						Thread.currentThread().interrupt();
					}
				}
			}	
		};
		timer1.start();
	}
	
	public void showSettingDialog(ArrayList<InventoryPosition> positionlist){
		final DialogInventorySetting confirmDialog = new DialogInventorySetting(this);
    	confirmDialog.position_list = positionlist;//dbfactory.getPositionsByTaskId(id);			
    	confirmDialog.requestWindowFeature(Window.FEATURE_NO_TITLE);
    	confirmDialog.show();
//    	confirmDialog.setListViewState(true);
    	confirmDialog.isSelectAll=isSelectAll;
		confirmDialog.position=settingPosition;
		confirmDialog.isShowAll=isShowAll;
		confirmDialog.state=settingState;
		confirmDialog.position_index = position_index;
		confirmDialog.initPositionListView();
    	confirmDialog.setOnClicklistener(new DialogInventorySetting.OnClickListener() {
			
			public void save() {
				isSelectAll 	= confirmDialog.isSelectAll;
				settingPosition = confirmDialog.position;
				isShowAll		= confirmDialog.isShowAll;
				settingState 	= confirmDialog.state;
				position_index	= confirmDialog.position_index;
				
				confirmDialog.dismiss();
				InventoryUtil.startLoadingAnimate(ANIMATION_loadingCon, ANIMATION_loadingAnimation, ANIMATION_loadingView, ANIMATION_loadingInfo, INFO_loadingdata);
				try {
					tTotalSql = InventoryUtil.getSelectScanSQLCondition(id, isSelectAll, settingPosition, isShowAll, settingState);
					getDataFromDataBase(tTotalSql);
				} catch (Exception e) {
					e.printStackTrace();
				}
			}

			public void onClickSelectAllPositions() {
			}

			public void onClickSelectOnePosition() {
				Toast.makeText(getApplicationContext(), "right click ", Toast.LENGTH_SHORT).show();
			}
		});
	}
	
	
	public void showSelectInfo(){
		TvListInfo.setText(InventoryUtil.getSelectedInfo(isSelectAll, settingPosition, isShowAll, settingState));
		int scNumber = dbfactory.getNumber(InventoryUtil.getSelectScanSQLCondition(id, isSelectAll, settingPosition, isShowAll, settingState));
		int saNumber = dbfactory.getNumber(InventoryUtil.getSelectTotalSQLCondition(id, isSelectAll, settingPosition, isShowAll, settingState));
		TvSelectConditionNumber.setText(String.valueOf(scNumber));
		TvSelectAllNumber.setText("个，共"+String.valueOf(saNumber)+"个");
		if(settingState.equals("1")&&isShowAll==false){
			//盘点过的
			RLInfo.setBackgroundColor(Color.rgb(198,240,163));
			TvSelectConditionNumber.setTextColor(Color.rgb(97,158,5));
		}
		else if(settingState.equals("0")&&isShowAll==false){
			//未盘点的
//			RLInfo.setBackgroundColor(Color.rgb(250,145,150));
			RLInfo.setBackgroundColor(Color.rgb(244,204,204));
			TvSelectConditionNumber.setTextColor(Color.rgb(245,8,20));
		}else{
			//其他
			RLInfo.setBackgroundColor(Color.rgb(255,220,130));
			TvSelectConditionNumber.setTextColor(Color.BLACK);
		}
	}
	
	public void showTaskScanState(){
		String taskScanNumber = InventoryUtil.getAllScanedSQLCondition(id);
		String taskTotalNumebr = InventoryUtil.getAllTotalSQLCondition(id);
		
		TvScanNumber.setText(String.valueOf(dbfactory.getNumber(taskScanNumber)));
		TvTotalNumber.setText(String.valueOf(dbfactory.getNumber(taskTotalNumebr)));
	}
	
	public void showHelperDialog(){
		final DialogHelper hDialog = new DialogHelper(this);
		hDialog.requestWindowFeature(Window.FEATURE_NO_TITLE);
		hDialog.show();
	}
	
	@Override
	protected void onCreate(Bundle savedInstanceState) {
		super.onCreate(savedInstanceState);
		id	=	getIntent().getStringExtra("id");
		name	= 	getIntent().getStringExtra("name");
		setContentView(R.layout.activity_inventory_detail);
		barcode2D = new Barcode2D(this);
		initView();
		InventoryUtil.startLoadingAnimate(ANIMATION_loadingCon, ANIMATION_loadingAnimation, ANIMATION_loadingView, ANIMATION_loadingInfo, INFO_loadingdata);
		initData();
		init();
		new InitTask().execute();// open();
	}
	
	
	
	public void initView() {
		ANIMATION_loadingCon 		= (RelativeLayout)findViewById(R.id.loading_con);
		ANIMATION_loadingView 		= (View)findViewById(R.id.directsend_loading_view);
		ANIMATION_loadingAnimation 	= (AnimationDrawable)ANIMATION_loadingView.getBackground();
		ANIMATION_loadingInfo		= (TextView)findViewById(R.id.loading_info);
		LvList 						= (ListView)findViewById(R.id.list);
		BtnBack 					= (Button)findViewById(R.id.back);
		BtnBack.setOnClickListener(this);
		TvInfo						= (TextView)findViewById(R.id.info);
		TvInfo.setText(name);
		
		ImgBtn						= (ImageButton)findViewById(R.id.setting_menu);
		ImgBtn.setOnClickListener(this);
		
		RLInfo = (RelativeLayout)findViewById(R.id.ListInfo);
		TvListInfo = (TextView)findViewById(R.id.list_info);
		TvSelectConditionNumber  	= (TextView)findViewById(R.id.cnumber);
		TvSelectAllNumber  			= (TextView)findViewById(R.id.anumber);
		
		EtPosition 		= (EditText)findViewById(R.id.position);
		EtPosition.setEnabled(true);
		BtnScanPosition	= (Button)findViewById(R.id.scan_posi);
		BtnScanObj		= (Button)findViewById(R.id.scan_obj);
		BtnHelper		= (Button)findViewById(R.id.helper);
		BtnSubmit		= (Button)findViewById(R.id.submit_task);
		TvScanNumber	= (TextView)findViewById(R.id.scan_number);
		TvTotalNumber	= (TextView)findViewById(R.id.total_number);
		
		BtnScanPosition.setOnClickListener(this);
		BtnScanObj.setOnClickListener(this);
		BtnHelper.setOnClickListener(this);
		BtnSubmit.setOnClickListener(this);
		
		LvList.setClickable(true);
		LvList.setOnItemClickListener(new OnItemClickListener(){
			public void onItemClick(AdapterView<?> arg0, View arg1, int arg2,
					long arg3) {
				CheckPlanBean acc = (CheckPlanBean)LvList.getItemAtPosition(arg2);
				Intent in = new Intent(InventoryDetailActivity.this,AccDetailActivity.class);
				in.putExtra("rfidcode", acc.getTag_id());
				startActivity(in);
			}
		});
		
	}
	public void initData() {
		dbfactory = new DBFactory(getApplicationContext());
		tagsAdapter = new InventoryDetailAdapter(getApplication(),tags_list);
		LvList.setAdapter(tagsAdapter);
		try {
			tTotalSql = InventoryUtil.getAllTotalSQLCondition(id);
			getDataFromDataBase(tTotalSql);
		} catch (Exception e) {
			e.printStackTrace();
			handler.sendEmptyMessage(UPDATE_UI);
		}
		String iType = new BigDBFactory(getApplicationContext()).getInventoryState(id);
		if(iType.equals("2")){
			isFunctionKeyClickable = false;
			BtnScanPosition.setEnabled(false);
			BtnScanObj.setEnabled(false);
			BtnHelper.setEnabled(false);
			BtnSubmit.setEnabled(false);
			EtPosition.setEnabled(false);
			TvInfo.setText(name+"[已完成]");
			TvInfo.setBackgroundColor(Color.rgb(34,153,188));
		}
	}
	public void initReader() {
		reader	=	new RfidReader(getApplicationContext(),handler,28,10);
	}
	public void download() throws Exception {
	}
	public void writeDataToDatabase() throws Exception {
		
	}
	public void getDataFromDataBase(String sql) throws Exception {
		final String ssql = sql;
		new Thread(){
			@Override
			public void run() {
				super.run();
				ArrayList<CheckPlanBean> tags_list = dbfactory.getMatchTaskNoTagsForCheckPlan(ssql);
				getDataMap();
				Messager.send(handler, GETDATAFROMDB_RETURN, tags_list);
			}
		}.start();
		
		
	}
	
	public void getPositionScanInfoFromDataBase(){
		new Thread(){
			@Override
			public void run() {
				super.run();
				ArrayList<InventoryPosition> position_scan_info_list =  dbfactory.getPositionsByTaskId(id);	
				Messager.send(handler, GETPOSITIONSINFOFROMDB_RETURN, position_scan_info_list);
			}
		}.start();
	}
	
	public void compareData() throws Exception {
		InventoryUtil.startLoadingAnimate(ANIMATION_loadingCon, ANIMATION_loadingAnimation,
				ANIMATION_loadingView, ANIMATION_loadingInfo, INFO_loadingdata);
		new Thread(){
			@Override
			public void run() {
				super.run();
				Iterator it = dataMap.entrySet().iterator();
				ArrayList<String> mylist = new ArrayList<String>();
				String[] tags = new String[mylist.size()];
				while(it.hasNext()){
					Entry<String,Object> entry = (Entry)it.next();
					Object oj = entry.getKey();
					mylist.add(oj.toString());
				}
				tags = (String[])mylist.toArray(tags);
				
				try{
					dbfactory.updateCheckPlanTagsStateAll(id,tags,EtPosition.getText().toString(),"1");
					dbfactory.updateInventoryTaskState(id, "0", "1");
					
					//////////////////////////
					List<String> tagList = dbfactory.getCheckPlanTagIdformId(id);
					List<String> checkMoreList = dbfactory.getCheckMoreRFIDformIf(id);
					List<String> targetList = new ArrayList<String>(listTask);//扫到的rfid
					
					targetList.removeAll(tagList);//去差集，为盘盈
					targetList.removeAll(checkMoreList);//去差集
					
					dbfactory.insetCheckMoreData(targetList,id,EtPosition.getText().toString());
					//////////////////////////
					handler.sendEmptyMessage(STOPREADING_UPDATETASKOBJSTATE_RETURN);
				}catch(Exception e){
					Toast.makeText(getApplicationContext(),"更新失败", Toast.LENGTH_SHORT).show();
					handler.sendEmptyMessage(UPDATE_UI);
				}
			}
		}.start();
	}
	public void upload() throws Exception {
		if((!isScanningPosition)&&(!isScanningObj)){
			InventoryUtil.startLoadingAnimate(ANIMATION_loadingCon,ANIMATION_loadingAnimation,
					ANIMATION_loadingView,ANIMATION_loadingInfo,INFO_uploading);
			new Thread(){
				@Override
				public void run() {
					super.run();
					try{
						Context mContext = getApplicationContext();						
						List<CheckPlanUpload> checkPlans=new BigDBFactory(mContext).getInventoryUploads(id);
						String upLoad_xml=new CheckParser(mContext).serialize_up_check_plan(checkPlans);
						Tools.writeLog(getApplicationContext(), "[上传][盘点任务："+id+"]"+upLoad_xml+"\n\n");
						LoginResponse LoginRes=LoginResponseLab.get(getApplicationContext()).getLoginResponse();//登陆信息获取
						RequestThreads reqcheckplanThread = new RequestThreads(
								"inXml",
								upLoad_xml,
								"http://com/znwg/server/mobile/MobileService/",
								"checkPlanUpLoad",
								LoginRes.getIp(),
								handler,
								UPLOAD_RETURN);
						reqcheckplanThread.start();
						
					}
					catch(Exception e)
					{
						e.printStackTrace();
						handler.sendEmptyMessage(UPDATE_UI);
					}
				}				
			}.start();
		}
	}
	public void checkExit() {
		if(InventoryUtil.isLoadingShowing(ANIMATION_loadingCon,ANIMATION_loadingAnimation,
				ANIMATION_loadingView)||isScanningPosition||isScanningObj){
			if(isScanningPosition||isScanningObj){
				Toast.makeText(getApplicationContext(), INFO_scanning_cannot_back, Toast.LENGTH_SHORT).show();
			}else{
				Toast.makeText(getApplicationContext(), INFO_wait, Toast.LENGTH_SHORT).show();
			}
		}else{
			InventoryUtil.startLoadingAnimate(ANIMATION_loadingCon,ANIMATION_loadingAnimation,
					ANIMATION_loadingView,ANIMATION_loadingInfo,INFO_exitting);
			new Thread(){

				@Override
				public void run() {
					super.run();
					if(reader!=null){
						reader.closeDevice();
						reader.powerDown();
					}else{
						handler.sendEmptyMessage(EXIT);
						return;
					}
					int counter =1;
					while(!Thread.currentThread().isInterrupted()&&(0!=counter)){
						try {
							Thread.sleep(500);
							counter--;
						} catch (InterruptedException e) {
							e.printStackTrace();
						}						
					}
					handler.sendEmptyMessage(EXIT);
				}
			}.start();
			
		}
	}
	public void startAnotherActivity(String arg1, String arg2) throws Exception {
		
	}

	public int getNumberFromDataBase(String sql) throws Exception {
		return 0;
	}

	@Override
	protected void onDestroy() {
		close();
		super.onDestroy();

	}

	@Override
	protected void onPause() {
		super.onPause();		
		releaseWakeLock();
		
	}

	@Override
	protected void onResume() {
		super.onResume();	
		acquireWakeLock();
	}		
	
	public void init(){
		new Thread(){

			@Override
			public void run() {
				super.run();
				initReader();
				reader.openDevice();
				reader.powerOn();
			}			
		}.start();
	}

	private void acquireWakeLock() {  
        if (wakeLock == null) {  
        	PowerManager pm = (PowerManager) getSystemService(Context.POWER_SERVICE);  
        	wakeLock = pm.newWakeLock(PowerManager.SCREEN_DIM_WAKE_LOCK, this.getClass().getCanonicalName());  
        	wakeLock.acquire();  
        }  
	}  
	private void releaseWakeLock() {  
		if (wakeLock != null && wakeLock.isHeld()) {  
			wakeLock.release();  
			wakeLock = null;  
		}  
	}

	@Override
	public void getBarcode(String barcode) {
		String temp = barcode.substring(0, 1);
		if (SHELVEFALG.equals(temp)) {//读到的标签是以	SHELVEFALG 开头
			if (barcode.length() >= 7) {
				Sound.callAlarm(getApplicationContext());//声音提醒
				//1、截取标签前6位得到实物标签
//                String posId = barcode.substring(1, 7);//货架位标签截取六位
				//2、把货架位标签显示在sheclvePosTV上面
				EtPosition.setText(barcode.replace("F","").trim());
//				scan(scanButtonId);
			} else {
				Toast.makeText(InventoryDetailActivity.this, "货架位标签出错!", Toast.LENGTH_LONG).show();
			}
		} else {
			//do nothing
		}
		stop();
	}


	public class InitTask extends AsyncTask<String, Integer, Boolean> {
		ProgressDialog mypDialog;

		@Override
		protected Boolean doInBackground(String... params) {
			// TODO Auto-generated method stub
			try {
				open();
				Thread.sleep(1000);
			} catch (InterruptedException e) {
				e.printStackTrace();
			}
			return true;
		}

		@Override
		protected void onPostExecute(Boolean result) {
			super.onPostExecute(result);
			mypDialog.cancel();
		}

		@Override
		protected void onPreExecute() {
			// TODO Auto-generated method stub
			super.onPreExecute();
			mypDialog = new ProgressDialog(InventoryDetailActivity.this);
			mypDialog.setProgressStyle(ProgressDialog.STYLE_SPINNER);
			mypDialog.setMessage("加载中...");
			mypDialog.setCanceledOnTouchOutside(false);
			mypDialog.setCancelable(false);
			mypDialog.show();
		}

	}

	private void open() {
		barcode2D.open(this, this);
	}

	private void start() {
		barcode2D.startScan(this);
	}

	private void stop() {
		barcode2D.stopScan(this);
	}

	private void close() {
		barcode2D.stopScan(this);
		barcode2D.close(this);
	}

	/**
	 * 启动计时任务
	 */
	private void startRefreshTimer() {
		timer = new Timer();
		task = new RefreshTask();
		// 每过1s检查一次
		timer.schedule(task, 0, 2000);
	}

	/**
	 * 停止计时
	 */
	public void stopRefreshTimer() {
		timer.cancel();
	}

	class RefreshTask extends TimerTask {
		@Override
		public void run() {
			// 初始化计时器
			runOnUiThread(new Runnable() {
				@Override
				public void run() {
					showTaskScanState();
				}
			});
		}
	}
}
