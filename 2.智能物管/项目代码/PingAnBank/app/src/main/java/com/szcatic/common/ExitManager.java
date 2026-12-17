package com.szcatic.common;
import com.ciric.util.RfidReader;

import android.content.Context;
import android.content.SharedPreferences;
import android.os.Handler;
import android.util.Log;
import android.widget.Toast;

/**
 * Created by Administrator on 2016/6/12.
 * Why we need exit manager?Where,rfid app is different from normal app.
 * The device has rfid module,and it need to power on or power off.The most
 * important thing is you should power off the module before you exit the app.
 */
public class ExitManager
{
    private Context ctx;
    private RfidReader reader;
    private int what;
    private Handler handler;


    public ExitManager(Context mctx, RfidReader mreader, Handler mhander, int mwhat)
    {
        ctx = mctx;
        reader = mreader;
        what = mwhat;
        handler = mhander;

    }

    public ExitManager()
    {
    }

    /**
     * this method use a thread to close reader before exit the app.
     * we need several time to close the reader.here,I set 500ms.
     * after 500ms,this method will put some message into messagequeue.
     * main thread should exit when get the signal.
     */
    public void closeReaderBeforeExit()
    {

        new Thread()
        {
            @Override
            public void run()
            {
                // TODO Auto-generated method stub
                super.run();
                if (reader != null)
                {
                    reader.closeDevice();
                    reader.powerDown();
                } else
                {
                    handler.sendEmptyMessage(what);
                    return;
                }
                int counter = 1;
                while (!Thread.currentThread().isInterrupted() && (0 != counter))
                {
                    try
                    {
                        Thread.sleep(500);
                        counter--;
                    } catch (InterruptedException e)
                    {
                        // TODO Auto-generated catch block
                        e.printStackTrace();
                    }
                }
                handler.sendEmptyMessage(what);
            }

        }.start();
    }

    // return true means you can exit
    public boolean pressTwiceBackToExit(SharedPreferences sp,Context context){
//        long currentTime = System.currentTimeMillis();
//        long lastTime = sp.getLong("lastTime",0);
//        Log.e("ctime",String.valueOf(currentTime));
//        Log.e("ltime",String.valueOf(lastTime));
//        SharedPreferences.Editor editor = sp.edit();
//        if(currentTime-lastTime>2000){
//            editor.putLong("lastTime",currentTime);
//            editor.commit();
//            Toast.makeText(context, "再按一次返回!",Toast.LENGTH_SHORT).show();
//            return false;
//        }else{
            return true;
//        }
    }

    // exit without exception
    public void exit0(){
        System.exit(0);
    }
}

