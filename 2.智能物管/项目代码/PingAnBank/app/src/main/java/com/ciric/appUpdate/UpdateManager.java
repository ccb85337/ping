package com.ciric.appUpdate;

import android.app.AlertDialog;
import android.app.Dialog;
import android.content.Context;
import android.content.DialogInterface;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.net.Uri;
import android.os.Build;
import android.os.Environment;
import android.os.Handler;
import android.os.Message;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ProgressBar;
import android.widget.Toast;
import androidx.core.content.FileProvider;
import com.ciric.activity.R;
import com.ciric.util.ACache;
import com.ciric.util.HttpUtil;
import com.hsm.barcode.DecoderConfigValues;

import java.io.File;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.net.MalformedURLException;
import java.util.HashMap;
import org.apache.http.HttpEntity;
import org.apache.http.HttpResponse;
import org.apache.http.client.methods.HttpGet;
import org.apache.http.impl.client.DefaultHttpClient;
import zutil.android.io.Separator;

/* loaded from: classes.dex */
public class UpdateManager {
	private static final int DOWNLOADING = 1;
	private static final int DOWNLOAD_ERRO = 2;
	private static final int DOWNLOAD_FINISH = 3;
	private Context mContext;
	private Dialog mDownloadDialog;
	HashMap<String, String> mHashMap;
	private ProgressBar mProgress;
	private String mSavePath;
	private int progress;
	private String url;
	private int what;
	private boolean cancelUpdate = false;
	private Handler outHandler = null;
//	private ACache mCache;
	private int versionCode;
	private int serviceCode;
	private static Dialog noticeDialog;
	private Handler mHandler = new Handler() { // from class: com.ciric.appUpdate.UpdateManager.1
		/* JADX WARN: Can't fix incorrect switch cases order, some code will duplicate */
		@Override // android.os.Handler
		public void handleMessage(Message msg) {
			switch (msg.what) {
//				case 1:
//					if (progress > 0 && progress < 100) {
//						mProgress.setProgress(progress);
//						//思路：把版本写入xml
//						return;
//					}
//					if (progress == 863){
//						mCache.put("new_version",String.valueOf(serviceCode));
//						Log.e("获得最新版本:",mCache.getAsString("new_version"));
//					}
//					return;
				case 1:
					if (progress > 0 && progress < 100) {
						mProgress.setProgress(progress);
						return;
					}
					return;
				case 2:
					Toast.makeText(mContext, "更新失败", Toast.LENGTH_LONG).show();
					break;
				case 3:
					break;
				default:
					return;
			}
			installApk();
		}
	};

	public UpdateManager(String URL, Context context, HashMap<String, String> mHashMap) {
		this.url = URL;
		this.mContext = context;
		this.mHashMap = mHashMap;
	}

	public void checkUpdate() {
		if (isUpdate()) {
			showNoticeDialog();
		} else {
			Toast.makeText(mContext, (int) R.string.soft_update_no, Toast.LENGTH_LONG).show();
		}
	}

//	private boolean isUpdate() {
////		int versionCode = getVersionCode(mContext);
//		mCache = ACache.get(mContext);
//		if (mCache.getAsString("server_version") == null){
//			versionCode = 30;
//			mCache.put("server_version","30");
//			mCache.put("apk_versionName",mHashMap.get("name"));
//		}else {
//			versionCode = Integer.valueOf(mCache.getAsString("server_version"));
//			mCache.put("apk_versionName",mHashMap.get("name"));
//		}
//		if (mHashMap != null) {
//			serviceCode = Integer.valueOf(mHashMap.get("version")).intValue();
//			if (serviceCode > versionCode) {
//				return true;
//			}
//		}
//		return false;
//	}

//	private boolean isUpdate() {
//		int versionCode = getVersionCode(mContext);
//		if (mHashMap != null) {
//			int serviceCode = Integer.valueOf(mHashMap.get("version")).intValue();
//			if (serviceCode > versionCode) {
//				return true;
//			}
//		}
//		return false;
//	}

	private boolean isUpdate() {
		String versionName = getVersionName(mContext);
		if (mHashMap != null) {
			String serviceName = mHashMap.get("name").substring(4).replace("_",".");
			if (!versionName.equals(serviceName)) {
				return true;
			}
		}
		return false;
	}


	private int getVersionCode(Context context) {
		try {
			int versionCode = context.getPackageManager().getPackageInfo(context.getPackageName(), 0).versionCode;
			return versionCode;
		} catch (PackageManager.NameNotFoundException e) {
			e.printStackTrace();
			return 0;
		}
	}

	private String getVersionName(Context context){
		try {
			String versionName = context.getPackageManager().getPackageInfo(context.getPackageName(), 0).versionName;
			return versionName;
		} catch (PackageManager.NameNotFoundException e) {
			e.printStackTrace();
			return "";
		}
	}

	private void showNoticeDialog() {
 		AlertDialog.Builder builder = new AlertDialog.Builder(mContext);
 		builder.setCancelable(false);
 		builder.setTitle(R.string.soft_update_title);
 		builder.setMessage(R.string.soft_update_info);
		builder.setPositiveButton(R.string.soft_update_updatebtn, new DialogInterface.OnClickListener() { // from class: com.ciric.appUpdate.UpdateManager.2
			@Override // android.content.DialogInterface.OnClickListener
			public void onClick(DialogInterface dialog, int which) {
				dialog.dismiss();
				showDownloadDialog();
			}
		});
 		builder.setNegativeButton(R.string.soft_update_cancel, new DialogInterface.OnClickListener() {
			@Override
			public void onClick(DialogInterface dialog, int which) {
				dialog.dismiss();
				cancelUpdate = true;
			}
		});
 		if (noticeDialog == null){
			noticeDialog = builder.create();
			noticeDialog.show();
		}
 		if (!noticeDialog.isShowing()){
			noticeDialog.show();
		}
	}

	/* JADX INFO: Access modifiers changed from: private */
	public void showDownloadDialog() {
		AlertDialog.Builder builder = new AlertDialog.Builder(mContext);
		builder.setTitle(R.string.soft_updating);
		builder.setCancelable(false);
		LayoutInflater inflater = LayoutInflater.from(mContext);
		View v = inflater.inflate(R.layout.softupdate_progress, (ViewGroup) null);
		mProgress = (ProgressBar) v.findViewById(R.id.update_progress);
		builder.setView(v);
		builder.setNegativeButton(R.string.soft_update_cancel, new DialogInterface.OnClickListener() { // from class: com.ciric.appUpdate.UpdateManager.3
			@Override // android.content.DialogInterface.OnClickListener
			public void onClick(DialogInterface dialog, int which) {
				dialog.dismiss();
				cancelUpdate = true;
			}
		});
		mDownloadDialog = builder.create();
		mDownloadDialog.show();
		downloadApk();
	}

	public void cancelDownloadDialog(){
		if (noticeDialog != null){
			noticeDialog.dismiss();
		}
	}

	private void downloadApk() {
		new downloadApkThread(this, null).start();
	}

	/* JADX INFO: Access modifiers changed from: private */
	/* loaded from: classes.dex */
	public class downloadApkThread extends Thread {
		private downloadApkThread() {
		}

		/* synthetic */ downloadApkThread(UpdateManager updateManager, downloadApkThread downloadapkthread) {
			this();
		}

		@Override // java.lang.Thread, java.lang.Runnable
		public void run() {
			writeApk();
			mDownloadDialog.dismiss();
		}
	}

	/* JADX INFO: Access modifiers changed from: private */
	public void writeApk() {
		try {
			mSavePath = Environment.getExternalStorageDirectory() + Separator.SLASH;
			DefaultHttpClient defaultHttpClient = new DefaultHttpClient();
			HttpGet httpGet = new HttpGet(url);
			defaultHttpClient.getParams().setParameter("http.connection.timeout", Integer.valueOf((int) HttpUtil.REQUEST_TIMEOUT));
			HttpResponse response = defaultHttpClient.execute(httpGet);
			if (response.getStatusLine().getStatusCode() == 200) {
				HttpEntity entity = response.getEntity();
				InputStream inputStream = entity.getContent();//1
				long length1 = entity.getContentLength();
				long length = 655360;//5242880
				File file = new File(mSavePath);
				if (!file.exists()) {
					file.mkdir();
				}
//				File apkFile = new File(mSavePath, mHashMap.get("name") + ".apk");
				File apkFile = new File(this.mSavePath, this.mHashMap.get("name"));
				FileOutputStream fos = new FileOutputStream(apkFile);
				int count = 0;
				byte[] buf = new byte[1024];
				while (true) {
					int numread = inputStream.read(buf);
					count += numread;
					progress = (int) ((count / ((float) length)) * 100.0f);
					System.out.println("progress的长度:" + progress);
					mHandler.sendEmptyMessage(1);
					if (numread > 0) {
						fos.write(buf, 0, numread);
						if (cancelUpdate) {
							break;
						}
					} else {
						mHandler.sendEmptyMessage(3);
						break;
					}
				}
				fos.close();
				inputStream.close();
			}
		} catch (MalformedURLException e) {
			mHandler.sendEmptyMessage(2);
			e.printStackTrace();
		} catch (IOException e2) {
			mHandler.sendEmptyMessage(2);
			e2.printStackTrace();
		}
	}

	/* JADX INFO: Access modifiers changed from: private */
//	public void installApk() {
//		File apkfile = new File(mSavePath, mHashMap.get("name") + ".apk");
//		Uri contentUri = FileProvider.getUriForFile(mContext, "com.ciric.activity.fileprovider", apkfile);
//		if (apkfile.exists()) {
//			Intent intent = new Intent("android.intent.action.VIEW");
//			intent.addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION);
////			intent.addFlags(DecoderConfigValues.SymbologyFlags.SYMBOLOGY_POSICODE_LIMITED_2);
//			intent.addCategory("android.intent.category.DEFAULT");
////			Uri contentUri = FileProvider.getUriForFile(mContext, "com.ciric.activity.fileprovider", apkfile);
////			i.setDataAndType(Uri.parse("file://" + apkfile.toString()), "application/vnd.android.package-archive");
//			intent.setDataAndType(contentUri, "application/vnd.android.package-archive");
//			this.mContext.startActivity(intent);
//		}
//	}

//	public void installApk() {
////		File file = new File(mSavePath, mHashMap.get("name") + ".apk");
//		File file = new File(mSavePath, mHashMap.get("name"));
//		Intent intent = new Intent(Intent.ACTION_VIEW);
//		intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
//		intent.setAction(Intent.ACTION_VIEW);
//
//		if (Build.VERSION.SDK_INT >= 24) {
//			Uri apkUri = FileProvider.getUriForFile(mContext, "com.ciric.activity.fileprovider", file);
//			intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
//			intent.addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION);
//			intent.setDataAndType(apkUri, "application/vnd.android.package-archive");
//		} else {
//			intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
//			intent.setDataAndType(Uri.fromFile(file), "application/vnd.android.package-archive");
//		}
//		mContext.startActivity(intent);
//	}

	public void installApk() {
		File file = new File(mSavePath, mHashMap.get("name"));
		Intent intent = new Intent(Intent.ACTION_VIEW);
		intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
		intent.setAction(Intent.ACTION_VIEW);

		if (Build.VERSION.SDK_INT >= 24) {
			Uri apkUri = FileProvider.getUriForFile(mContext, "com.ciric.activity.fileprovider", file);
			intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
			intent.addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION);
			intent.setDataAndType(apkUri, "application/vnd.android.package-archive");
		} else {
			intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
			intent.setDataAndType(Uri.fromFile(file), "application/vnd.android.package-archive");
		}
		mContext.startActivity(intent);


//		File apkfile = new File(this.mSavePath, this.mHashMap.get("name"));
//		if (apkfile.exists()) {
//			Intent intent = new Intent("android.intent.action.VIEW");
//			intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
//			intent.addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION);
//			intent.addCategory("android.intent.category.DEFAULT");
//			intent.setDataAndType(Uri.parse("file://" + apkfile.toString()), "application/vnd.android.package-archive");
//			this.mContext.startActivity(intent);
//		}
	}

}
