package com.ciric.db;

import android.content.Context;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteDatabase.CursorFactory;
import android.database.sqlite.SQLiteOpenHelper;
import android.util.Log;


/**
 * @author 007
 */

public class DBOpenHelper extends SQLiteOpenHelper {
    public static final int DB_VERSION = 330;

    //盘点
    final String CREATE_TABLE_CHECK = "CREATE TABLE IF NOT EXISTS check_plan(id integer primary key autoincrement," +
            "planid," +
            "scope," +
            "type," +
            "number," +
            "plan_creater," +
            "create_date," +
            "finish_date," +
            "tag_id," +
            "sys_position_id," +
            "scan_position_id," +
            "state," +
            "businessId," +
            "mortgageCode)";

    final String CREATE_TABLE_PLAN = "CREATE TABLE IF NOT EXISTS plan_info(id integer primary key autoincrement," +
            "planid," +
            "planname," +
            "plan_state," +//状态0初始 1任务完成
            "type," +
            "number," +
            "date," +
            "description," +
            "checkType)";

    //盘亏处理
    final String CREATE_TABLE_LOSS_CHECK = "CREATE TABLE IF NOT EXISTS loss_check_plan(id integer primary key autoincrement," +
            "planid," +
            "scope," +
            "type," +
            "number," +
            "plan_creater," +
            "create_date," +
            "finish_date," +
            "tag_id," +
            "sys_position_id," +
            "scan_position_id," +
            "state," +
            "businessId," +
            "mortgageCode)";

    final String CREATE_TABLE_LOSS_PLAN = "CREATE TABLE IF NOT EXISTS loss_plan_info(id integer primary key autoincrement," +
            "planid," +
            "planname," +
            "plan_state," +//状态0初始 1任务完成
            "type," +
            "number," +
            "date," +
            "description," +
            "checkType)";

    //实物抽检
    final String CREATE_TABLE_SPOT_CHECK = "CREATE TABLE IF NOT EXISTS spot_check_plan(id integer primary key autoincrement," +
            "planid," +
            "scope," +
            "type," +
            "number," +
            "plan_creater," +
            "create_date," +
            "finish_date," +
            "tag_id," +
            "sys_position_id," +
            "scan_position_id," +
            "state," +
            "businessId," +
            "mortgageCode)";

    final String CREATE_TABLE_SPOT_PLAN = "CREATE TABLE IF NOT EXISTS spot_plan_info(id integer primary key autoincrement," +
            "planid," +
            "planname," +
            "plan_state," +//状态0初始 1任务完成
            "type," +
            "number," +
            "date," +
            "description," +
            "checkType)";


    final String CREATE_TABLE_TRANSFER = "CREATE TABLE IF NOT EXISTS transfer(id integer primary key autoincrement," +
            "transfersid," +
            "planname," +
            "scope," +
            "number," +
            "username," +
            "tag_id," +
            "posi_now," +
            "posi_new," +
            "outuser," +
            "date_create," +
            "date_finish," +
            "state)";
    //出入库用表公用表input 1.入库    2.表示出库
    //tab_state 初始 0,  1扫描到   2出入库已处理
    //初始为0未上架
    //1已经上架
    final String CREATE_TABLE_pubInOut = "CREATE TABLE IF NOT EXISTS pubInOut(id integer primary key autoincrement," +
            "task_no," +//任务编号
            "type," +//类型 1出库 2借出 3归还 4入库 5货架确认
            "isPartial," +//是否为全部处理1为全部0部分
            "tab_no," +//标签号
            "yapin_no," +//押品编号
            "borrower," +//借款人
            "creater," +//创建者
            "create_time," +//创建时间
            "finish_time," +//完成时间
            "tab_state," +//标签状态
            "field1," +
            "field2," +
            "field3)";//是入库为1，不是为0

    final String CREATE_TABLE_TRANSFER_PLAN_INFO = "CREATE TABLE IF NOT EXISTS transfer_plan_info(id integer primary key autoincrement," +
            "planid," +
            "planname," +
            "plan_state," +//状态0初始 1任务完成
            "type," +
            "number," +
            "date," +
            "description)";

    final String CREATE_TABLE_CHECK_MORE = "CREATE TABLE IF NOT EXISTS check_more(id integer primary key autoincrement," +
            "planid," +
            "tag_id," +
            "sys_position_id," +//状态0初始 1任务完成
            "scan_position_id," +
            "state)";

    final String CREATE_TABLE_LOSS_CHECK_MORE = "CREATE TABLE IF NOT EXISTS loss_check_more(id integer primary key autoincrement," +
            "planid," +
            "tag_id," +
            "sys_position_id," +//状态0初始 1任务完成
            "scan_position_id," +
            "state)";

    final String CREATE_TABLE_SPOT_CHECK_MORE = "CREATE TABLE IF NOT EXISTS spot_check_more(id integer primary key autoincrement," +
            "planid," +
            "tag_id," +
            "sys_position_id," +//状态0初始 1任务完成
            "scan_position_id," +
            "state)";

    final String CREATE_TABLE_ACCOUNT = "CREATE TABLE IF NOT EXISTS pabaccount(id integer primary key autoincrement," +
            "apply_id," +
            "apply_type," +
            "rfid_code," +
            "acc_no," +
            "acc_name," +
            "position," +
            "tran_time," +
            "state," +
            "type," +
            "apply_state)";

    public DBOpenHelper(Context context, String name, CursorFactory factory,
                        int version) {
        super(context, name, factory, version);
        Log.v("new", String.valueOf(version));
        //Log.v("new",String.valueOf(DB_VERSION));

    }

    public void onCreate(SQLiteDatabase db) {
        Log.v("MSg", "onCreate In dbopenhepler");
        db.execSQL(CREATE_TABLE_CHECK);
        db.execSQL(CREATE_TABLE_TRANSFER);
        db.execSQL(CREATE_TABLE_pubInOut);
        db.execSQL(CREATE_TABLE_PLAN);
        db.execSQL(CREATE_TABLE_CHECK_MORE);
        db.execSQL(CREATE_TABLE_TRANSFER_PLAN_INFO);
        db.execSQL(CREATE_TABLE_ACCOUNT);
        db.execSQL(CREATE_TABLE_LOSS_CHECK);
        db.execSQL(CREATE_TABLE_LOSS_PLAN);
        db.execSQL(CREATE_TABLE_SPOT_CHECK);
        db.execSQL(CREATE_TABLE_SPOT_PLAN);
        db.execSQL(CREATE_TABLE_LOSS_CHECK_MORE);
        db.execSQL(CREATE_TABLE_SPOT_CHECK_MORE);
    }

    @Override
    public void onUpgrade(SQLiteDatabase db, int oldversion, int newversion) {

        Log.v("MSg update", "database update!!!");
        Log.v("the newversion", String.valueOf(newversion));
        Log.v("the oldversion", String.valueOf(oldversion));
//		if(oldversion==1){
//			db.execSQL(CREATE_TABLE_ACCOUNT);
//			Log.e("account table","created!!!" );
//		}
//		if(oldversion==2){
//			db.execSQL(CREATE_TABLE_ACCOUNT);
//			Log.e("account table","created!!!" );
//		}
        if (newversion > oldversion) {
            db.execSQL(CREATE_TABLE_ACCOUNT);
            db.execSQL(CREATE_TABLE_LOSS_CHECK);
            db.execSQL(CREATE_TABLE_LOSS_PLAN);
            db.execSQL(CREATE_TABLE_LOSS_CHECK_MORE);
            db.execSQL(CREATE_TABLE_SPOT_CHECK);
            db.execSQL(CREATE_TABLE_SPOT_PLAN);
            db.execSQL(CREATE_TABLE_SPOT_CHECK_MORE);
            Log.e("account table", "created!!!");
        }
    }


}
