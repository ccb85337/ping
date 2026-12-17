package com.ciric.adapter;

import android.content.Context;
import android.net.Uri;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.bumptech.glide.Glide;
import com.ciric.activity.R;
import com.ciric.activity.dialog.ShowBottomDialog;
import com.szcatic.common.Constants;
import com.zhihu.matisse.internal.entity.Item;

import java.util.ArrayList;

public class PhotoAdapter extends RecyclerView.Adapter<PhotoAdapter.ViewHolder>
{
    private Context context;
    private ArrayList<Uri> uriArrayList;
    private ShowBottomDialog showBottomDialog;
    private ArrayList<Item> selectItems;
    private String photoName;

    public PhotoAdapter(Context context, ArrayList<Uri> uriArrayList, ShowBottomDialog showBottomDialog, ArrayList<Item> selectItems,String photoName)
    {
        this.context = context;
        this.uriArrayList = uriArrayList;
        this.showBottomDialog = showBottomDialog;
        this.selectItems = selectItems;
        this.photoName = photoName;
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType)
    {
        View itemView = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_photo, parent, false);
        ViewHolder viewHolder = new ViewHolder(itemView);

        return viewHolder;
    }


    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position)
    {
//            Bitmap bitmap = BitmapFactory.decodeStream(context.getContentResolver().openInputStream(uriArrayList.get(position)));
//            holder.ivPhoto.setImageBitmap(uriArrayList.get(position));
        holder.ivPhoto.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                addPhotoCallback.onCallback();
//                showBottomDialog.BottomDialog(context, Constants.REQUEST_CODE_CHOOSE,Constants.REQUEST_CODE_TAKE,selectItems,photoName);
            }
        });
        if (position < uriArrayList.size()){
            Glide.with(context).load(uriArrayList.get(position)).into(holder.ivPhoto);
            holder.ivPhoto.setBackground(context.getResources().getDrawable(R.drawable.null_bg));
            holder.ivClear.setVisibility(View.VISIBLE);
            photoCallback.onCallback(uriArrayList.size());
            holder.ivPhoto.setClickable(false);
        }else {
            holder.ivPhoto.setBackground(context.getResources().getDrawable(R.drawable.add_bg));
            if (uriArrayList.size() == 0){
                holder.ivPhoto.setVisibility(View.GONE);
                photoCallback.onCallback(uriArrayList.size());
            }else {
                holder.ivPhoto.setImageResource(R.drawable.ic_add_a_photo);//最后一个显示加号图片
                holder.ivPhoto.setVisibility(View.VISIBLE);
                holder.ivPhoto.setClickable(true);
            }
            holder.ivClear.setVisibility(View.GONE);
        }
            holder.ivClear.getBackground().setAlpha(200);//0--255为透明度值
            holder.ivClear.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View v) {
                    deletePhotoCallback.onCallback(position);
//                    uriArrayList.remove(position);
//                    notifyItemRemoved(position);
//                    notifyDataSetChanged();
                }
            });
    }

    @Override
    public int getItemCount()
    {
        //return mList.size() + 1;//因为最后多了一个添加图片的ImageView
        int count = uriArrayList == null ? 1 : uriArrayList.size() + 1;
        if (count > 9) {
            return uriArrayList.size();
        } else {
            return count;
        }
    }

    class ViewHolder extends RecyclerView.ViewHolder
    {
        private ImageView ivClear;
        private ImageView ivPhoto;

        public ViewHolder(@NonNull View itemView)
        {
            super(itemView);
            this.ivClear = itemView.findViewById(R.id.iv_clear);
            this.ivPhoto = itemView.findViewById(R.id.iv_photo);
        }

    }

    public static interface PhotoCallback{
        public void onCallback(int size);
    }

    PhotoCallback photoCallback;

    public void setPhotoCallback(PhotoCallback photoCallback) {
        this.photoCallback = photoCallback;
    }

    public static interface AddPhotoCallback{
        public void onCallback();
    }

    AddPhotoCallback addPhotoCallback;

    public void setAddPhotoCallback(AddPhotoCallback addPhotoCallback) {
        this.addPhotoCallback = addPhotoCallback;
    }

    public static interface DeletePhotoCallback{
        public void onCallback(int size);
    }

    DeletePhotoCallback deletePhotoCallback;

    public void setDeletePhotoCallback(DeletePhotoCallback deletePhotoCallback) {
        this.deletePhotoCallback = deletePhotoCallback;
    }
}