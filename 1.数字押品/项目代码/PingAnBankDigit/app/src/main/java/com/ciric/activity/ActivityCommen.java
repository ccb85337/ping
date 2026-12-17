package com.ciric.activity;

public interface ActivityCommen{
	/***
	 * 初始UI组件
	 */
	public void initView();
	/***
	 * 初始化数据
	 */
	public void initData();
	/***
	 * 初始化读写器
	 */
	public void initReader();

	
	public void download() throws Exception;
	public void writeDataToDatabase() throws Exception;
	public void getDataFromDataBase(String sql) throws Exception;
	public void compareData() throws Exception;
	public void upload() throws Exception;
	
	public void checkExit();
	public void startAnotherActivity(String arg1, String arg2) throws Exception;
	public int getNumberFromDataBase(String sql) throws Exception;
    
}
