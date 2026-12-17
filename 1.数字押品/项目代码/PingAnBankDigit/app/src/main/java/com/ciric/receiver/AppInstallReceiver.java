package com.ciric.receiver;

import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.net.Uri;
import android.text.TextUtils;
import android.util.Log;
import android.widget.Toast;

/**
 * （安装/替换/卸载）接收者，可以接收三个广播
 * 当其他应用被（安装/替换/卸载）后，Android操作系统会自动检测到，系统会自动的发出以下三种广播
 *  1安装
 *  2替换
 *  3卸载
 */

public class AppInstallReceiver extends BroadcastReceiver {

    private final String TAG = AppInstallReceiver.class.getSimpleName();

    @Override
    public void onReceive(Context context, Intent intent) {
        // TODO: This method is called when the BroadcastReceiver is receiving
        // an Intent broadcast.
        //获取广播中包含的应用包名
        Uri uri = intent.getData();

        //获取接收的广播动作
        String action = intent.getAction();

        //过滤动作
        if (action.equals("android.intent.action.PACKAGE_ADDED")) {
            Log.d("GuiShou", uri + "被安装");
        } else if (action.equals("android.intent.action.PACKAGE_REPLACED")) {
            Log.d("GuiShou", uri + "被替换");
        } else if (action.equals("android.intent.action.PACKAGE_REMOVED")) {
            Log.d("GuiShou", uri + "被卸载");
        }

    }
}