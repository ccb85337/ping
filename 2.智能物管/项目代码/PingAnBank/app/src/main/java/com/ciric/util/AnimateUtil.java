package com.ciric.util;

import android.graphics.drawable.AnimationDrawable;
import android.view.View;
import android.widget.RelativeLayout;
public class AnimateUtil {
	/*******
	 * 加载等待动画
	 */
	public static void startLoadingAnimate(RelativeLayout loadingCon,AnimationDrawable loadingAnimation,View DirectInitLoading){
		//DirectInitLoading = (View)findViewById(R.id.directsend_loading_view);
		if(loadingCon.getVisibility()==View.GONE){
			loadingCon.setVisibility(View.VISIBLE);
			if(DirectInitLoading.getVisibility() == View.GONE){
				DirectInitLoading.setVisibility(View.VISIBLE);
				loadingAnimation = (AnimationDrawable)DirectInitLoading.getBackground();
				loadingAnimation.start();
			}
			else{
				if(loadingAnimation!=null){  
				    loadingAnimation.stop();
				    DirectInitLoading.setVisibility(View.GONE);
				}
			}
		}
		else{
			loadingCon.setVisibility(View.GONE);
		}
	}
	
	/*****
	 * 停止动画
	 */
	public static void stopLoadingAnimate(RelativeLayout loadingCon,AnimationDrawable loadingAnimation,View DirectInitLoading){
		if(loadingAnimation!=null){
			loadingAnimation.stop();//数据返回就停止动画
			DirectInitLoading.setVisibility(View.GONE);//数据返回停止动画后将动画容器隐藏
			loadingCon.setVisibility(View.GONE);//隐藏动画容器
		}
	}
}
