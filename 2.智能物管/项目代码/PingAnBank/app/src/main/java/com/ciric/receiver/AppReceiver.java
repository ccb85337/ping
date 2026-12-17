package com.ciric.receiver;

import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;
import android.net.Uri;
import android.util.Log;

public class AppReceiver extends BroadcastReceiver {
    @Override
    public void onReceive(Context context, Intent intent) {

        if (intent.getAction().equals("android.intent.action.PACKAGE_ADDED")) {     // install
            String packageName = intent.getDataString();

            Log.i("homer", "安装了 :" + packageName);
        }

        if (intent.getAction().equals("android.intent.action.PACKAGE_REMOVED")) {   // uninstall
            String packageName = intent.getDataString();

            Log.i("homer", "卸载了 :" + packageName);
        }
    }
}