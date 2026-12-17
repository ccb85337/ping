package com.szcatic.common;

import android.graphics.drawable.AnimationDrawable;
import android.view.View;
import android.widget.RelativeLayout;
import android.widget.TextView;

/**
 * Created by Administrator on 2016/6/12.
 */
public class LoadingAnimationManager
{
    private RelativeLayout layout;
    private AnimationDrawable animater;
    private View view;
    private TextView textView;

    public LoadingAnimationManager(
            RelativeLayout layout,
            AnimationDrawable animater,
            View view,
            TextView textView)
    {
        this.layout = layout;
        this.animater = animater;
        this.view = view;
        this.textView = textView;
    }

    // start the loading animation
    public void startLoading(String msg)
    {
        if (layout.getVisibility() == View.GONE)
        {
            layout.setVisibility(View.VISIBLE);
            if (view.getVisibility() == View.GONE)
            {
                textView.setText(msg);
                view.setVisibility(View.VISIBLE);
                animater.start();
            } else
            {
                if (animater != null)
                {
                    animater.stop();
                    view.setVisibility(View.GONE);
                }
            }
        } else
        {
            layout.setVisibility(View.GONE);
        }
    }

    // stop the loading animation
    public void stopLoading()
    {
        if (animater != null && animater.isRunning())
        {
            animater.stop();//数据返回就停止动画
            view.setVisibility(View.GONE);//数据返回停止动画后将动画容器隐藏
            layout.setVisibility(View.GONE);//隐藏动画容器
        }
    }

    // check if the loading animation showing
    public boolean isLoadingShowing()
    {
        if (animater != null && animater.isRunning() &&
                (view.getVisibility() == View.VISIBLE) &&
                (layout.getVisibility() == View.VISIBLE))
        {
            return true;
        } else
        {
            return false;
        }
    }

}
