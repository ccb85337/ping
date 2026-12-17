package com.ciric.activity;

import android.app.Activity;
import android.app.KeyguardManager;
import android.content.Context;
import android.content.Intent;
import android.os.Bundle;
import android.os.PowerManager;
import android.util.Log;
import android.view.MotionEvent;
import com.ciric.util.ActivityManager;
import java.util.Timer;
import java.util.TimerTask;

public class BaseActivity extends Activity {
    private TimerTask task;
    private Timer timer;
    private long mLastActionTime;   // 上一次操作时间
    int currentTime = 0;
    public Activity mActivity;
    private Boolean black = false;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        this.mActivity = this;
        ActivityManager.getInstance().addActivity(mActivity);
    }

    class MyTask extends TimerTask {
        @Override
        public void run() {
            // 初始化计时器
            runOnUiThread(new Runnable() {
                @Override
                public void run() {
                    currentTime++;
//                    Log.e("测试：计时", String.valueOf(currentTime));
                    Log.e("测试：登出倒计时", String.valueOf(1800-currentTime));
                    if (System.currentTimeMillis() - mLastActionTime > 1000 * 60 * 30) {
                        stopTimer();
                        Intent intent = new Intent(BaseActivity.this,LoginActivity.class);
                        startActivity(intent);
                        ActivityManager.getInstance().finishActivitys();
                    }
                }
            });
        }
    }

    /**
     * 启动计时任务
     */
    private void startTimer() {
        timer = new Timer();
        task = new MyTask();
        // 初始化上次操作时间为登录成功的时间
        mLastActionTime = System.currentTimeMillis();
        // 每过1s检查一次
        timer.schedule(task, 0, 1000);
        Log.e("测试：登录时间为", String.valueOf(mLastActionTime));
    }

    /**
     * 停止计时
     */
    public void stopTimer() {
        timer.cancel();
    }

    @Override
    public boolean dispatchTouchEvent(MotionEvent ev) {
        mLastActionTime = System.currentTimeMillis();
        //Log.e(TAG, "正在点击屏幕");
        return super.dispatchTouchEvent(ev);
    }

    @Override
    protected void onResume() {
        super.onResume();
        PowerManager pm = (PowerManager) this.getSystemService(Context.POWER_SERVICE);
        boolean isScreenOn = pm.isScreenOn();
        Log.e("测试：", "是否锁屏" + !isScreenOn);
//        if (black){
//            stopTimer();
//            black = false;
//        }
//        currentTime = 0;
//        startTimer();
        Log.e("测试：", "onResume");
    }

    @Override
    protected void onStop() {
        super.onStop();
//        PowerManager pm = (PowerManager) this.getSystemService(Context.POWER_SERVICE);
//        boolean isScreenOn = pm.isScreenOn();
//        Log.e("测试：", "是否锁屏" + !isScreenOn);
//        if (!isScreenOn){
//            black = true;
//        }else {
//            stopTimer();
//        }
        Log.e("测试：", "onStop");
    }



    @Override
    protected void onDestroy(){
        super.onDestroy();
//        stopTimer();
        Log.e("测试：", "onDestroy");
    }

    /**
     * 判断是否黑屏
     * @param c
     * @return
     */
    public final static boolean isScreenLocked(Context c) {

        android.app.KeyguardManager mKeyguardManager = (KeyguardManager) c.getSystemService(c.KEYGUARD_SERVICE);
        return !mKeyguardManager.inKeyguardRestrictedInputMode();

    }

//    public void finishAllActivity() {
//        for (int i = 0, size = activityStack.size(); i < size; i++) {
//            if (null != activityStack.get(i)) {
//                activityStack.get(i).finish();
//                Log.e("测试：活动", activityStack.get(i) + "被关闭");
//            }
//        }
//        activityStack.clear();
//    }
}