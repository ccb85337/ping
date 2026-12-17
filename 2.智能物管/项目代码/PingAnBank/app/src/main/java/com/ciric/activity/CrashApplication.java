package com.ciric.activity;

import zutil.android.AppManager;
import android.app.Activity;
import android.app.Application;
import android.content.Context;
import android.os.Build;

import androidx.multidex.MultiDex;

import java.util.ArrayList;

public class CrashApplication extends Application {
	public static boolean isNewDevice = false;
	private ArrayList<Activity> list;
	static{
		if(Build.VERSION.SDK_INT>=23){
			isNewDevice = true;
		}
	}
	@Override
	public void onCreate() {
		super.onCreate();
		list = new ArrayList<>();
		CrashHandler crashHandler = CrashHandler.getInstance();
		crashHandler.init(getApplicationContext());
	}

	@Override

	protected void attachBaseContext(Context base) {

		super.attachBaseContext(base);
		MultiDex.install(this);

	}

	public void AddActivity(Activity activity) {

		list.add(activity);

	}

	public void exit() {
		try {
			for (Activity activity : list) {
				if (activity != null)
					activity.finish();
			}
		} catch (Exception e) {
			e.printStackTrace();
		}
	}

	public void exitApp(Activity activity) {
		AppManager.getAppManager().AppExit(activity);
	}

	public void exitView(Activity activity) {
		AppManager.getAppManager().finishActivity(activity);
	}
}
