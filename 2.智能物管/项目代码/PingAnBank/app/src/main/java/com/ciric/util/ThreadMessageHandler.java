package com.ciric.util;

public final class ThreadMessageHandler {
	//发送到盘点数据处理线程
	public static int  SEND_TO_HANDLER_SCAN_DATA_THREAD = 0x998;
	//发送到更新已读数据线程
	public static int  SEND_TO_HANDLER_UPDATA_READNUMBER_THREAD = 0x181;
	//发送到更新ListVIEW处理线程
	public static int  SEND_TO_HANDLER_UPDATA_LISTVIEW_THREAD = 0x369;
	//发送到UI 盘点数据处理完毕
	public static int  SEND_TO_UI_THREAD_HANDLER_SCAN_DATA_FINISH= 0x999;
	//发送到UI 获得更新已读数据完毕
	public static int  SEND_TO_UI_THREAD_HANDLER_UPDATA_READNUMBER_FINISH = 0x888;
	//发送到UI 获取List列表数据完毕
	public static int  SEND_TO_UI_THREAD_HANDLER_SCAN_LISTVIEW_FINISH = 0x366;
}
