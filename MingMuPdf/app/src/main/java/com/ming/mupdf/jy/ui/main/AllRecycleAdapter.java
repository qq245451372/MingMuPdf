package com.ming.mupdf.jy.ui.main;

import android.annotation.SuppressLint;
import android.content.Context;
import android.content.Intent;
import android.net.Uri;
import android.os.Build;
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
import com.ming.mupdf.jy.database.Record;
import com.picc.cn.pdfui.DocumentActivity;

import org.greenrobot.eventbus.EventBus;

import java.io.File;
import java.util.List;

/*
① 创建一个继承RecyclerView.Adapter<VH>的Adapter类
② 创建一个继承RecyclerView.ViewHolder的静态内部类
③ 在Adapter中实现3个方法：
   onCreateViewHolder()
   onBindViewHolder()
   getItemCount()
*/
public class AllRecycleAdapter extends RecyclerView.Adapter<AllRecycleAdapter.MyViewHolder>{
    private Context context;
    private List<ListBean> list;
    private View inflater;

    //构造方法，传入数据
    public AllRecycleAdapter(Context context, List<ListBean> list){
        this.context = context;
        this.list = list;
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
        if (data.getBitmap() != null)
        {
            holder.iconView.setImageBitmap(data.getBitmap());
        }

        holder.parentView.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
//                Toast.makeText(MyRecycleAdapter.this.context,"aaa",Toast.LENGTH_SHORT).show();

                if (!file.isFile())
                    return;

                Intent intent = new Intent(AllRecycleAdapter.this.context, DocumentActivity.class);
                // API>=21: intent.addFlags(Intent.FLAG_ACTIVITY_NEW_DOCUMENT); /* launch as a new document */
                intent.addFlags(Intent.FLAG_ACTIVITY_CLEAR_WHEN_TASK_RESET); /* launch as a new document */
                intent.setAction(Intent.ACTION_VIEW);
                intent.setData(Uri.fromFile(file));
                AllRecycleAdapter.this.context.startActivity(intent);

                Record record = new Record();
                record.setPath(data.getPath());
                System.out.println("--------------"+data.getPath());
                SqliteUtils.insert(AllRecycleAdapter.this.context,record);
                EventBus.getDefault().post(new MyEvent(Constant.LAST_REFRESH,data));
            }

        });

        holder.parentView.setOnLongClickListener(new View.OnLongClickListener() {
            @Override
            public boolean onLongClick(View v) {
                showPopupMenu(v.findViewById(R.id.centerview),file, data);
                return true;
            }
        });

    }

    @SuppressLint("RestrictedApi")
    private void showPopupMenu(View view, final File file, final ListBean data) {
        // 这里的view代表popupMenu需要依附的view
        PopupMenu popupMenu = new PopupMenu(this.context, view);
        // 获取布局文件
        popupMenu.getMenuInflater().inflate(R.menu.menu, popupMenu.getMenu());
        popupMenu.show();


        // 通过上面这几行代码，就可以把控件显示出来了
        popupMenu.setOnMenuItemClickListener(new PopupMenu.OnMenuItemClickListener() {
            @Override
            public boolean onMenuItemClick(MenuItem item) {
                // 控件每一个item的点击事件
                switch (item.getItemId())
                {
                    case R.id.delmenu:
                        System.out.println(file.getAbsoluteFile());
                        System.out.println("删除啊啊啊啊啊");
                        file.delete();
//                        MyRecycleAdapter.this.list.remove(position);
//                        MyRecycleAdapter.this.notifyItemRemoved(position);
                        EventBus.getDefault().post(new MyEvent(Constant.DEL,data));
                        break;
                    case R.id.sendmenu:
                        Intent share = new Intent(Intent.ACTION_SEND);
                        Uri uri=null;
                        // 判断版本大于等于7.0
                        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.N) {
                            // "项目包名.fileprovider"即是在清单文件中配置的authorities
                            uri = FileProvider.getUriForFile(AllRecycleAdapter.this.context.getApplicationContext(), "com.ming.mupdf.jy.fileProvider", file);
                            // 给目标应用一个临时授权
                            share.addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION);
                        } else {
                            uri = Uri.fromFile(file);
                        }
                        share.putExtra(Intent.EXTRA_STREAM,uri);
                        share.setType("application/pdf");//此处可发送多种文件
                        share.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
                        share.addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION);
                        AllRecycleAdapter.this.context.startActivity(Intent.createChooser(share, "分享文件"));

                        break;
                }
                return true;
            }
        });
        popupMenu.setOnDismissListener(new PopupMenu.OnDismissListener() {
            @Override
            public void onDismiss(PopupMenu menu) {
                // 控件消失时的事件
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
