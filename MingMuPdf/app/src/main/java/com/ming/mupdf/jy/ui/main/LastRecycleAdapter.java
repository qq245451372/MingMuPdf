package com.ming.mupdf.jy.ui.main;

import android.annotation.SuppressLint;
import android.content.Context;
import android.content.Intent;
import android.graphics.Bitmap;
import android.graphics.pdf.PdfRenderer;
import android.net.Uri;
import android.os.Build;
import android.os.ParcelFileDescriptor;
import android.support.annotation.RequiresApi;
import android.support.v4.content.FileProvider;
import android.support.v7.widget.PopupMenu;
import android.support.v7.widget.RecyclerView;
import android.view.LayoutInflater;
import android.view.MenuItem;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.TextView;


import com.ming.mupdf.jy.R;
import com.ming.mupdf.jy.common.Constant;
import com.ming.mupdf.jy.common.ListBean;
import com.ming.mupdf.jy.common.MyEvent;
import com.ming.mupdf.jy.common.SqliteUtils;
import com.ming.mupdf.jy.common.Utils;
import com.ming.mupdf.jy.database.Record;
import com.picc.cn.pdfui.DocumentActivity;

import org.greenrobot.eventbus.EventBus;

import java.io.File;
import java.io.FileNotFoundException;
import java.io.IOException;
import java.util.List;

/*
① 创建一个继承RecyclerView.Adapter<VH>的Adapter类
② 创建一个继承RecyclerView.ViewHolder的静态内部类
③ 在Adapter中实现3个方法：
   onCreateViewHolder()
   onBindViewHolder()
   getItemCount()
*/
public class LastRecycleAdapter extends RecyclerView.Adapter<LastRecycleAdapter.MyViewHolder>{
    private Context context;
    private List<ListBean> list;
    private View inflater;
    private LastFragment lastFragment;
    //构造方法，传入数据
    public LastRecycleAdapter(LastFragment lastFragment,Context context, List<ListBean> list){
        this.context = context;
        this.list = list;
        this.lastFragment = lastFragment;
    }

    @Override
    public MyViewHolder onCreateViewHolder(ViewGroup parent, int viewType) {
        //创建ViewHolder，返回每一项的布局
        inflater = LayoutInflater.from(context).inflate(R.layout.list_item,parent,false);
        MyViewHolder myViewHolder = new MyViewHolder(inflater);

        return myViewHolder;
    }

    @RequiresApi(api = Build.VERSION_CODES.LOLLIPOP)
    @Override
    public void onBindViewHolder(MyViewHolder holder, final int position) {
        //将数据和控件绑定
        final ListBean data = list.get(position);
        holder.nameView.setText(data.getName());
        holder.timeView.setText(data.getTime());
        holder.sizeView.setText(data.getSize());

        final File file = new File(data.getPath());

        Bitmap bitmap = Utils.getBitmap(file,LastRecycleAdapter.this.context);
        if (bitmap != null)
        {
            holder.iconView.setImageBitmap(bitmap);
        }


        if (data.getBitmap() != null) {
            holder.iconView.setImageBitmap(data.getBitmap());
        }

        holder.parentView.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
//                Toast.makeText(MyRecycleAdapter.this.context,"aaa",Toast.LENGTH_SHORT).show();

                if (!file.isFile())
                {
                    SqliteUtils.delRecord(LastRecycleAdapter.this.context, data.getPath());
                    return;
                }

                Intent intent = new Intent(LastRecycleAdapter.this.context, DocumentActivity.class);
                // API>=21: intent.addFlags(Intent.FLAG_ACTIVITY_NEW_DOCUMENT); /* launch as a new document */
                intent.addFlags(Intent.FLAG_ACTIVITY_CLEAR_WHEN_TASK_RESET); /* launch as a new document */
                intent.setAction(Intent.ACTION_VIEW);
                intent.setData(Uri.fromFile(file));
                LastRecycleAdapter.this.context.startActivity(intent);

            }

        });

    }

    @Override
    public int getItemCount() {
        //返回Item总条数
        return list.size();
    }

    //内部类，绑定控件
    class MyViewHolder extends RecyclerView.ViewHolder{
        ImageView iconView;
        TextView nameView;
        TextView timeView;
        TextView sizeView;
        View parentView;

        public MyViewHolder(View itemView) {
            super(itemView);
            iconView = (ImageView) itemView.findViewById(R.id.pdficon);
            nameView = (TextView) itemView.findViewById(R.id.pdfname);
            timeView = (TextView) itemView.findViewById(R.id.pdf_time);
            sizeView = (TextView) itemView.findViewById(R.id.pdf_size);
            parentView = itemView;
        }
    }
}
