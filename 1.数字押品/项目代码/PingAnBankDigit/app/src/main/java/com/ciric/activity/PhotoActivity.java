package com.ciric.activity;

import android.app.AlertDialog;
import android.content.ContentResolver;
import android.content.ContentValues;
import android.content.Context;
import android.content.DialogInterface;
import android.content.Intent;
import android.content.SharedPreferences;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.graphics.drawable.AnimationDrawable;
import android.net.Uri;
import android.os.Build;
import android.os.Bundle;
import android.os.Environment;
import android.os.FileObserver;
import android.os.Handler;
import android.os.Message;
import android.provider.MediaStore;
import android.util.Base64;
import android.util.Log;
import android.view.KeyEvent;
import android.view.LayoutInflater;
import android.view.View;
import android.view.WindowManager;
import android.widget.Button;
import android.widget.ImageButton;
import android.widget.RelativeLayout;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.Nullable;
import androidx.core.content.FileProvider;
import androidx.recyclerview.widget.GridLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.ciric.activity.dialog.ShowBottomDialog;
import com.ciric.adapter.InDetailAdapter;
import com.ciric.adapter.PhotoAdapter;
import com.ciric.bean.LoginResponse;
import com.ciric.bean.LoginResponseLab;
import com.ciric.http.RequestData;
import com.ciric.module.publicloan.CommenBean;
import com.ciric.module.publicloan.PLBigDBFactory;
import com.ciric.thread.RequestThreadSix;
import com.ciric.util.ActivityManager;
import com.ciric.util.InventoryUtil;
import com.ciric.util.Sound;
import com.ciric.util.Tools;
import com.szcatic.common.Constants;
import com.zhihu.matisse.Matisse;
import com.zhihu.matisse.internal.entity.Item;

import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

import java.io.ByteArrayOutputStream;
import java.io.File;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.net.URI;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.HashSet;
import java.util.Iterator;
import java.util.List;
import java.util.Map;

public class PhotoActivity extends BaseActivity implements RequestData.myCallback {

    private ShowBottomDialog showBottomDialog;
    private Button btnTakePhoto;
    private Button inShReturnBtn;
    private RecyclerView rvPhoto;
    private ArrayList<Uri> mSelected;
    private ArrayList<Uri> uniqueList;
    private List<String> base64;
    private Uri imageUri;
    private GridLayoutManager layoutManager;
    private ArrayList<Item> selectItems;
    private String takeTime;
    private TextView tvTip;
    private static String API_CHECK_PLAN_UPLOAD = "checkPlanUdmpImgUpload";
    private static final int UPLOAD_TASK_RETURN = 0x412;
    private static final int SUBMIT_SUCCESS = 0X01;
    private static final int SUBMIT_FAIL = 0X02;
    private String orgId;
    private String userid;
    private String token;
    private String username;
    private String ip;
    private String domainName;
    private SharedPreferences sp;
    private String type;
    private String moduleType;
    private PLBigDBFactory dbfactory;
    private String planid;
    private String businessId;
    private String rfidcode;
    private String taskid;
    private String name;
    private AlertDialog.Builder alert;
    /**
     * ANIMATIOIN_* use for loading animation
     */
    private RelativeLayout ANIMATION_loadingCon;
    private AnimationDrawable ANIMATION_loadingAnimation;
    private View ANIMATION_loadingView;
    private TextView ANIMATION_loadingInfo;
    private String INFO_uploading = "正在上传，请稍候...";

    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        getWindow().setFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON, WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON);
        setContentView(R.layout.activity_photo);

        // 获取登录信息
        LoginResponse login = LoginResponseLab.get(getApplicationContext())
                .getLoginResponse();
        orgId = login.getOrgId();
        userid = login.getUserId();
        token = login.getToken();
        username = login.getUsername();
        planid = getIntent().getStringExtra("planid");
        businessId = getIntent().getStringExtra("businessId");
        rfidcode = getIntent().getStringExtra("rfidcode");
        taskid = getIntent().getStringExtra("taskid");
        moduleType = getIntent().getStringExtra("moduleType");
        name = getIntent().getStringExtra("name");
        sp = getSharedPreferences("mySetting", Context.MODE_PRIVATE);
        ip = sp.getString("ipPort", "rsb.pingan.com.cn").toString();
        domainName = sp.getString("domainName", "bfiles.pingan.com.cn");
        dbfactory = new PLBigDBFactory(getApplicationContext());
        initView();
        initClick();
    }

    private void initView() {
        ANIMATION_loadingCon = (RelativeLayout) findViewById(R.id.loading_con);
        ANIMATION_loadingView = (View) findViewById(R.id.directsend_loading_view);
        ANIMATION_loadingAnimation = (AnimationDrawable) ANIMATION_loadingView.getBackground();
        ANIMATION_loadingInfo = (TextView) findViewById(R.id.loading_info);
        btnTakePhoto = (Button) findViewById(R.id.btn_take_photo);
        rvPhoto = (RecyclerView) findViewById(R.id.rv_photo);
        inShReturnBtn = (Button) findViewById(R.id.inShReturnBtn);
        tvTip = (TextView) findViewById(R.id.tv_tip);
        mSelected = new ArrayList<Uri>();
        base64 = new ArrayList<>();
        showBottomDialog = new ShowBottomDialog();
        layoutManager = new GridLayoutManager(this, 3);
        rvPhoto.setLayoutManager(layoutManager);
    }

    private void initClick() {
        inShReturnBtn.setOnClickListener(new View.OnClickListener() {
            public void onClick(View v) {
                Intent in = new Intent(PhotoActivity.this, PhysicalSamplingDetailActivity.class);
                in.putExtra("name", name);
                in.putExtra("id", taskid);
                in.putExtra("moduleType", moduleType);
                startActivity(in);
                finish();
            }
        });
        btnTakePhoto.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                if (btnTakePhoto.getText().equals("拍照上传")) {
                    Date date = new Date();
                    SimpleDateFormat simpleDateFormat = new SimpleDateFormat("yyyyMMddHHmmss");
                    takeTime = simpleDateFormat.format(date);
                    showBottomDialog.BottomDialog(PhotoActivity.this, Constants.REQUEST_CODE_CHOOSE, Constants.REQUEST_CODE_TAKE, selectItems, rfidcode + "(" + takeTime + ").jpg");
                } else {
                    // 初始化提交提示框
                    alert = new AlertDialog.Builder(PhotoActivity.this).setTitle("提交提示")
                            .setMessage("是否提交相片？")
                            .setPositiveButton("确定", new DialogInterface.OnClickListener() {
                                public void onClick(DialogInterface dialog, int which) {
                                    try {
                                        try {
                                            InventoryUtil.startLoadingAnimate(ANIMATION_loadingCon, ANIMATION_loadingAnimation,
                                                    ANIMATION_loadingView, ANIMATION_loadingInfo, INFO_uploading);
                                            JSONObject jsonObject = new JSONObject();
                                            jsonObject.put("orgId", orgId);
                                            jsonObject.put("planid", planid);
                                            jsonObject.put("userId", userid);
                                            jsonObject.put("token",token);
                                            jsonObject.put("businessId", businessId);

                                            JSONArray jsonArray = new JSONArray();
                                            for (int i = 0; i < base64.size(); i++) {
                                                int lastIndex = mSelected.get(i).getPath().lastIndexOf('/');
                                                JSONObject object = new JSONObject();
                                                object.put("imgFileName", mSelected.get(i).getPath().substring(lastIndex + 1).replace(".jpg", ""));
                                                object.put("imgType", "jpg");
                                                object.put("imgData", base64.get(i));
                                                jsonArray.put(object);
                                                jsonObject.put("imgList", jsonArray);
                                            }

                                            RequestData requestData = new RequestData(PhotoActivity.this);
//                        requestData.setUrl("https://rsb-stg.pingan.com.cn/consume/stp/emp/rfid-core-digit/znwg/service/MobileServiceSix/checkPlanUdmpImgUpload");
//                        requestData.post(jsonObject.toString());
                                            Log.e("httpsLog",jsonObject.toString());
                                            Log.e("httpsLog","https://" + domainName + "/consume/stp/emp/rfid-core-digit/znwg/service/MobileServiceSix/checkPlanUdmpImgUpload");
                                            requestData.sendPostWithJson("https://" + domainName + "/consume/stp/emp/rfid-core-digit/znwg/service/MobileServiceSix/checkPlanUdmpImgUpload", jsonObject.toString());

//                        sender(jsonObject.toString(), API_CHECK_PLAN_UPLOAD,
//                                UPLOAD_TASK_RETURN);

                                        } catch (JSONException | IOException e) {
                                            e.printStackTrace();
                                        }
                                    } catch (Exception e) {
                                        // do nothing
                                    }
                                }
                            }).setNegativeButton("取消", null);
                    alert.show();
                }


            }
        });
    }

    @Override
    public boolean onKeyDown(int keyCode, KeyEvent event) {
        // TODO Auto-generated method stub

        if (keyCode == KeyEvent.KEYCODE_BACK) {
            Intent in = new Intent(PhotoActivity.this, PhysicalSamplingDetailActivity.class);
            in.putExtra("name", name);
            in.putExtra("id", taskid);
            in.putExtra("moduleType", moduleType);
            startActivity(in);
            finish();
            return true;
        }

        //继续执行父类的其他点击事件
        return super.onKeyDown(keyCode, event);
    }


    public void sender(String json, String api, int callback) {
        RequestThreadSix t = new RequestThreadSix("inXml", json,
                "http://com/znwg/server/mobile/MobileService/", api, ip,
                handler, callback);
        t.start();
    }

    private Handler handler = new Handler() {
        public void handleMessage(Message msg) {
            super.handleMessage(msg);
            if (msg.what == UPLOAD_TASK_RETURN) {

                if (msg.obj != null) {
                    Log.e("出库确认返回", (String) msg.obj);

                }
            }

            if (msg.what == SUBMIT_SUCCESS) {
                InventoryUtil.stopLoadingAnimate(ANIMATION_loadingCon, ANIMATION_loadingAnimation,
                        ANIMATION_loadingView);
                Log.e("httpsLog", msg.obj.toString());
                Toast.makeText(PhotoActivity.this, "提交成功", Toast.LENGTH_LONG).show();
//                String[] str = new String[]{rfidcode};
//                dbfactory.updateSpotCheckPhotoPlanTagsState(planid, businessId, str, "", "1");
                Intent in = new Intent(PhotoActivity.this, PhysicalSamplingDetailActivity.class);
                in.putExtra("name", name);
                in.putExtra("id", taskid);
                in.putExtra("moduleType", moduleType);
                startActivity(in);
                finish();
            }

            if (msg.what == SUBMIT_FAIL) {
                InventoryUtil.stopLoadingAnimate(ANIMATION_loadingCon, ANIMATION_loadingAnimation,
                        ANIMATION_loadingView);
                Log.e("httpsLog", msg.obj.toString());
                Toast.makeText(PhotoActivity.this, "提交失败," + msg.obj.toString(), Toast.LENGTH_LONG).show();
            }
        }
    };


    @Override
    protected void onActivityResult(int requestCode, int resultCode, @Nullable Intent data) {
        super.onActivityResult(requestCode, resultCode, data);
        if (requestCode == Constants.REQUEST_CODE_CHOOSE && data != null) {
            if (mSelected.size() != 0) {
                ArrayList<Uri> uriArrayList = (ArrayList<Uri>) Matisse.obtainResult(data);
                for (int i = 0; i < uriArrayList.size(); i++) {
                    mSelected.add(uriArrayList.get(i));
                    base64.add(uriToBase64(uriArrayList.get(i)));
                }
                uniqueList = new ArrayList<>(new HashSet<>(mSelected));
            } else {
                mSelected = (ArrayList<Uri>) Matisse.obtainResult(data);
                uniqueList = new ArrayList<>(new HashSet<>(mSelected));
                for (int i = 0; i < mSelected.size(); i++) {
                    try {
                        if (checkUriSize(mSelected.get(i))) {
                            base64.add(uriToBase64(mSelected.get(i)));
                        }
                    } catch (IOException e) {
                        e.printStackTrace();
                    }

                }
            }

            selectItems = Matisse.obtainSelected(data);
            Log.d("Matisse", "mSelected: " + mSelected);
            PhotoAdapter photoAdapter = new PhotoAdapter(PhotoActivity.this, uniqueList, showBottomDialog, selectItems, "");
            photoAdapter.setPhotoCallback(photoCallback);
            photoAdapter.setAddPhotoCallback(addPhotoCallback);
            photoAdapter.setDeletePhotoCallback(deletePhotoCallback);
            rvPhoto.setAdapter(photoAdapter);
        } else if (requestCode == Constants.REQUEST_CODE_TAKE && resultCode != 0) {
            try {
                File outputImage = new File(getExternalCacheDir(), rfidcode + "(" + takeTime + ").jpg");
                // 将拍摄的照片显示出来
                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.N) {
                    //大于等于版本24（7.0）的场合
                    imageUri = FileProvider.getUriForFile(PhotoActivity.this, "com.ciric.pab.fileprovider", outputImage);
                } else {
                    //小于android 版本7.0（24）的场合
                    imageUri = Uri.fromFile(outputImage);
                    compressImage(getBitmapFromUri(imageUri),outputImage.getAbsolutePath(),30);
                }
                getExternalCacheDir().delete();
//                getContentResolver().delete(MediaStore.Images.Media.EXTERNAL_CONTENT_URI, MediaStore.Images.Media.DATA + "=?", new String[]{String.valueOf(imageUri)});//删除系统缩略图
//                outputImage.delete();
//                Bitmap bitmap = BitmapFactory.decodeStream(getContentResolver().openInputStream(imageUri));

                ContentValues values = new ContentValues();
                values.put(MediaStore.MediaColumns.DISPLAY_NAME, rfidcode + "(" + takeTime + ")");
                values.put(MediaStore.Images.Media.MIME_TYPE, "image/jpeg");
                ContentResolver contentResolver = getContentResolver();

                try {
                    // 将Bitmap保存到相册
                    Uri photouri = contentResolver.insert(MediaStore.Images.Media.EXTERNAL_CONTENT_URI, values);
                    if (photouri != null) {
                        // 获取输出流
                        android.os.ParcelFileDescriptor parcelFileDescriptor = contentResolver.openFileDescriptor(photouri, "w");
                        if (parcelFileDescriptor != null) {
                            java.io.FileOutputStream fileOutputStream = new java.io.FileOutputStream(parcelFileDescriptor.getFileDescriptor());
                            getBitmapFromUri(imageUri).compress(Bitmap.CompressFormat.JPEG, 30, fileOutputStream);
                            fileOutputStream.close();
                            parcelFileDescriptor.close();
                        }
                        Intent mediaScanIntent = new Intent(Intent.ACTION_MEDIA_SCANNER_SCAN_FILE);
                        mediaScanIntent.setData(photouri);
                        sendBroadcast(mediaScanIntent);
                    }
                } catch (Exception e) {
                    e.printStackTrace();
                }

//                Uri uri = Uri.parse();
                File image;
                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.N) {
                    image = getFileFromPath(Environment.getExternalStoragePublicDirectory(Environment.DIRECTORY_PICTURES).getAbsoluteFile() + "/" + rfidcode + "(" + takeTime + ").jpg");
                } else {
                    image = outputImage;
                }

                Uri uri = Uri.fromFile(image);
                if (checkUriSize(uri)) {
                    mSelected.add(uri);
                    base64.add(uriToBase64(uri));
                    uniqueList = new ArrayList<>(new HashSet<>(mSelected));
                }
                PhotoAdapter photoAdapter = new PhotoAdapter(PhotoActivity.this, uniqueList, showBottomDialog, selectItems, rfidcode + "(" + takeTime + ").jpg");
                photoAdapter.setPhotoCallback(photoCallback);
                photoAdapter.setAddPhotoCallback(addPhotoCallback);
                photoAdapter.setDeletePhotoCallback(deletePhotoCallback);
                rvPhoto.setAdapter(photoAdapter);
            } catch (Exception e) {
                e.printStackTrace();
            }
            Log.d("Matisse", "mSelected: " + "CHENGGONG");
        }
    }

    public void compressImage(Bitmap image, String targetPath, int quality) {
        FileOutputStream fos = null;
        try {
            fos = new FileOutputStream(targetPath);
            // 将Bitmap压缩到FileOutputStream中，质量为0-100，100为最高质量
            image.compress(Bitmap.CompressFormat.JPEG, quality, fos);
        } catch (Exception e) {
            e.printStackTrace();
        } finally {
            try {
                if (fos != null) {
                    fos.close();
                }
            } catch (Exception e) {
                e.printStackTrace();
            }
        }
    }


    public static File getFileFromPath(String imagePath) {
        // 确保路径不为空并且是一个有效的文件路径
        if (imagePath != null && !imagePath.isEmpty()) {
            return new File(imagePath);
        }
        return null;
    }

    public void saveImageToGallery(Uri imageUri) {
        if (imageUri == null) {
            return;
        }
        ContentValues values = new ContentValues();
        values.put(MediaStore.Images.Media.DATA, imageUri.getPath());
        values.put(MediaStore.Images.Media.MIME_TYPE, "image/jpeg");
        values.put(MediaStore.Images.Media.DATE_TAKEN, System.currentTimeMillis());
        values.put(MediaStore.Images.Media.ORIENTATION, 0);

        Uri insertUri = getContentResolver().insert(MediaStore.Images.Media.EXTERNAL_CONTENT_URI, values);
        if (insertUri != null) {
            getContentResolver().update(insertUri, values, null, null);
        }
    }

    public Bitmap getBitmapFromUri(Uri uri) throws IOException {
        // 获取内容解析器
        ContentResolver contentResolver = getContentResolver();
        // 通过内容解析器和图片URI打开一个输入流
        InputStream inputStream = contentResolver.openInputStream(uri);
        // 使用BitmapFactory解码输入流得到Bitmap对象
        Bitmap bitmap = BitmapFactory.decodeStream(inputStream);
        // 关闭输入流
        if (inputStream != null) {
            inputStream.close();
        }
        return bitmap;
    }

    private boolean checkUriSize(Uri uri) throws IOException {
        InputStream input = getContentResolver().openInputStream(uri);
        long uriSize = input.available();
        final long MAX_SIZE = 5120 * 1024; // 5MB
        if (uriSize > MAX_SIZE) {
            // 文件大于1MB，需要进行压缩或其他处理
            // 可以调用压缩方法或其他逻辑
            return false;
        } else {
            // 文件小于或等于1MB，可以直接使
            return true;
        }
    }

    public String uriToBase64(Uri uri) {
        try (InputStream inputStream = getContentResolver().openInputStream(uri);
             ByteArrayOutputStream byteArrayOutputStream = new ByteArrayOutputStream()) {
            if (inputStream != null) {
                byte[] buffer = new byte[1024];
                int bytesRead;
                while ((bytesRead = inputStream.read(buffer)) != -1) {
                    byteArrayOutputStream.write(buffer, 0, bytesRead);
                }
                byte[] bytes = byteArrayOutputStream.toByteArray();
                return Base64.encodeToString(bytes, Base64.DEFAULT);
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
        return null;
    }

    PhotoAdapter.PhotoCallback photoCallback = new PhotoAdapter.PhotoCallback() {
        @Override
        public void onCallback(int size) {
            if (size == 0) {
                tvTip.setVisibility(View.VISIBLE);
                btnTakePhoto.setText("拍照上传");
            } else {
                tvTip.setVisibility(View.GONE);
                btnTakePhoto.setText("提交");
            }
        }
    };

    PhotoAdapter.AddPhotoCallback addPhotoCallback = new PhotoAdapter.AddPhotoCallback() {
        @Override
        public void onCallback() {
            Date date = new Date();
            SimpleDateFormat simpleDateFormat = new SimpleDateFormat("yyyyMMddHHmmss");
            takeTime = simpleDateFormat.format(date);
            showBottomDialog.BottomDialog(PhotoActivity.this, Constants.REQUEST_CODE_CHOOSE, Constants.REQUEST_CODE_TAKE, selectItems, rfidcode + "(" + takeTime + ").jpg");
        }
    };

    PhotoAdapter.DeletePhotoCallback deletePhotoCallback = new PhotoAdapter.DeletePhotoCallback() {
        @Override
        public void onCallback(int size) {
            mSelected.remove(uniqueList.get(size));
            uniqueList.remove(size);
            PhotoAdapter photoAdapter = new PhotoAdapter(PhotoActivity.this, uniqueList, showBottomDialog, selectItems, "");
            photoAdapter.setPhotoCallback(photoCallback);
            photoAdapter.setAddPhotoCallback(addPhotoCallback);
            photoAdapter.setDeletePhotoCallback(deletePhotoCallback);
            rvPhoto.setAdapter(photoAdapter);
        }
    };

    @Override
    public void onSuccess(String response) {

//        Toast.makeText(this, response, Toast.LENGTH_LONG).show();
        Message message = new Message();
        message.what = SUBMIT_SUCCESS;
        message.obj = response;
        handler.sendMessage(message);

    }

    @Override
    public void onFail(IOException e) {
        Log.e("httpsLog", e.toString());
        Message message = new Message();
        message.what = SUBMIT_FAIL;
        message.obj = e;
        handler.sendMessage(message);
//        Toast.makeText(this, e.toString(), Toast.LENGTH_LONG).show();
    }
}
