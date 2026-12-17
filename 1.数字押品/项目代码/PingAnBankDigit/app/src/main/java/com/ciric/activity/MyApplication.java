package com.ciric.activity;

import zutil.android.AppContext;
import zutil.android.AppManager;
import android.app.Activity;

public class MyApplication extends AppContext {
	@Override
	protected void onAfterOnCreate() {
	}

	public void exitApp(Activity activity) {
		AppManager.getAppManager().AppExit(activity);
	}

	public void exitView(Activity activity) {
		AppManager.getAppManager().finishActivity(activity);
	}
}
