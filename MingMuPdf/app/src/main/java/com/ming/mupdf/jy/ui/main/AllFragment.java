package com.ming.mupdf.jy.ui.main;

import android.Manifest;

import android.arch.lifecycle.ViewModelProviders;
import android.content.pm.PackageManager;
import android.graphics.Bitmap;
import android.graphics.pdf.PdfRenderer;
import android.os.Build;
import android.os.Bundle;
import android.os.Environment;

import android.os.Handler;
import android.os.ParcelFileDescriptor;
import android.support.annotation.NonNull;
import android.support.annotation.RequiresApi;
import android.support.v4.app.Fragment;
import android.support.v4.content.ContextCompat;
import android.support.v4.widget.SwipeRefreshLayout;
import android.support.v7.widget.LinearLayoutManager;
import android.support.v7.widget.RecyclerView;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;


import com.ming.mupdf.jy.MainActivity;
import com.ming.mupdf.jy.R;
import com.ming.mupdf.jy.common.Constant;
import com.ming.mupdf.jy.common.ListBean;
import com.ming.mupdf.jy.common.MyEvent;
import com.ming.mupdf.jy.common.Utils;


import org.greenrobot.eventbus.EventBus;
import org.greenrobot.eventbus.Subscribe;
import org.greenrobot.eventbus.ThreadMode;

import java.io.File;
import java.io.FileNotFoundException;
import java.io.IOException;
import java.util.ArrayList;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;


public class AllFragment extends Fragment {
    private static final String ARG_SECTION_NUMBER = "section_number";
    private AllViewModel pageViewModel;
    private RecyclerView recyclerView;
    private MyRecycleAdapter myRecycleAdapter;
    private ArrayList<ListBean> list;
    private ExecutorService fixedThreadPool;
    private ArrayList<ListBean> listBeans = new ArrayList<ListBean>();

    private ParcelFileDescriptor mDescriptor;
    private PdfRenderer mRenderer;
    private SwipeRefreshLayout srl;
    private String searchStr = "";
    private static final int REQUEST_EXTERNAL_STORAGE = 1;
    private static String[] PERMISSIONS_STORAGE = {
            "android.permission.READ_EXTERNAL_STORAGE",
            "android.permission.WRITE_EXTERNAL_STORAGE" };

     volatile boolean refreshing = false;
    private Handler handler=new Handler();

    public static AllFragment newInstance(int index) {

        AllFragment fragment = new AllFragment();
        Bundle bundle = new Bundle();
        bundle.putInt(ARG_SECTION_NUMBER, index);
        fragment.setArguments(bundle);

        return fragment;
    }

    @RequiresApi(api = Build.VERSION_CODES.LOLLIPOP)
    @Override
    public void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        pageViewModel = ViewModelProviders.of(this).get(AllViewModel.class);
        int index = 1;
        if (getArguments() != null) {
            index = getArguments().getInt(ARG_SECTION_NUMBER);
        }
        pageViewModel.setIndex(index);

        EventBus.getDefault().register(this);//订阅

    }

    @Override
    public void onDestroy() {
        super.onDestroy();
        EventBus.getDefault().unregister(this);//解除订阅
    }

    @RequiresApi(api = Build.VERSION_CODES.LOLLIPOP)
    @Override
    public View onCreateView(
            @NonNull LayoutInflater inflater, ViewGroup container,
            Bundle savedInstanceState) {
        View root = inflater.inflate(R.layout.all_fragment, container, false);
//        final TextView textView = root.findViewById(R.id.section_label);
//        pageViewModel.getText().observe(this, new Observer<String>() {
//            @Override
//            public void onChanged(@Nullable String s) {
//
//                System.out.println("---------------"+s);
//                textView.setText(s);
//            }
//        });

        recyclerView = root.findViewById(R.id.all_recyclerView);

        //处理刷新逻辑
        srl = (SwipeRefreshLayout) root.findViewById(R.id.swipe_refresh_layout);//获取 SwipeRefreshLayout 实例
        srl.setColorSchemeResources(R.color.refreshColor);//设置刷新进度条颜色
        srl.setOnRefreshListener(new SwipeRefreshLayout.OnRefreshListener() {//设置刷新监听器
                                     @RequiresApi(api = Build.VERSION_CODES.LOLLIPOP)
                                     @Override
                                     public void onRefresh() {
                                             readFile();
                                     }
                                 }

        );

        if (MainActivity.shouldAskPermission())
        {
            if (ContextCompat.checkSelfPermission(getActivity(), Manifest.permission.READ_EXTERNAL_STORAGE) == PackageManager.PERMISSION_GRANTED)
            {
                refreshListView();
            }
        }
        else
        {
            refreshListView();
        }

        return root;
    }

    @RequiresApi(api = Build.VERSION_CODES.LOLLIPOP)
    private void readFile() {
        listBeans.clear();
        fixedThreadPool = Executors.newFixedThreadPool(5);

        File file = Environment.getExternalStorageDirectory();
        System.out.println(file);

        final File[] files = file.listFiles();

        if (refreshing)
        {
            srl.setRefreshing(false);//当刷新事件结束时，隐藏刷新进度条
            return;
        }
        if (files == null)
        {
            srl.setRefreshing(false);//当刷新事件结束时，隐藏刷新进度条
            return;
        }
        for (int i = 0;i<files.length;i++)
        {
            if(files[i].isDirectory()){
                final int finalI = i;
                fixedThreadPool.execute(new Runnable() {
                    public void run() {
                        readFile(files[finalI].listFiles());
                    }
                });
            }
            else
            {
                if(files[i].getName().endsWith(".pdf"))
                {
                    addData(files[i]);
                }
            }
        }

        fixedThreadPool.shutdown();

        refreshing = true;
        new Thread(new Runnable() {
            @Override
            public void run() {
                while(true){
                    if(fixedThreadPool.isTerminated()){
                        System.out.println("所有的子线程都结束了！");
                        refreshing = false;

                        handler.postDelayed(new Runnable() {
                            @Override
                            public void run() {
                                srl.setRefreshing(false);//当刷新事件结束时，隐藏刷新进度条
                                MyEvent myEvent = new MyEvent(Constant.TIPS,0);
                                myEvent.setCount(listBeans.size());
                                EventBus.getDefault().post(myEvent);
                            }
                        },0);

                        break;
                    }
                    try {
                        Thread.sleep(1000);
                    } catch (InterruptedException e) {
                        e.printStackTrace();
                    }
                }
            }
        }).start();

    }

    @RequiresApi(api = Build.VERSION_CODES.LOLLIPOP)
    private synchronized void addData(File file){

        ListBean listBean = new ListBean();
        listBean.setName(file.getName());
        listBean.setTime(Utils.getFileLastModifiedTime(file));
        listBean.setSize(Utils.FormetFileSize(Utils.getFileSize(file)));
        listBean.setPath(file.getAbsolutePath());
        listBeans.add(listBean);

        //初始化PdfRender
        try {
            ParcelFileDescriptor mDescriptor = ParcelFileDescriptor.open(file, ParcelFileDescriptor.MODE_READ_ONLY);
            if (mDescriptor != null) {
                try {
                    PdfRenderer mRenderer = new PdfRenderer(mDescriptor);
                    PdfRenderer.Page currentPage = mRenderer.openPage(0);
                    Bitmap bitmap = Bitmap.createBitmap(224, 274, Bitmap.Config
                            .ARGB_8888);
                    currentPage.render(bitmap, null, null, PdfRenderer.Page.RENDER_MODE_FOR_DISPLAY);
                    //关闭当前Page对象
                    currentPage.close();
                    listBean.setBitmap(bitmap);
                } catch (IOException e) {
                    e.printStackTrace();
                }
            }
        } catch (FileNotFoundException e) {
            e.printStackTrace();
        }

        getActivity().runOnUiThread(new Runnable() {
            @Override
            public void run() {
                myRecycleAdapter.notifyDataSetChanged();
            }
        });
    }

    @RequiresApi(api = Build.VERSION_CODES.LOLLIPOP)
    private void readFile(final File[] files){
        if(files!=null && files.length>0){
            for(int i=0;i<files.length;i++){
                if(files[i].isDirectory()){
                    final int tag=i;
                    readFile(files[tag].listFiles());
                }else{
                    if(files[i].getName().endsWith(".pdf"))
                    {
                        addData(files[i]);
                    }
                }

            }
        }
    }

    @RequiresApi(api = Build.VERSION_CODES.LOLLIPOP)
    public void refreshListView()
    {
        readFile();

        ArrayList<ListBean> lbs = formatSearchList(listBeans);
        myRecycleAdapter = new MyRecycleAdapter(getContext(),lbs);

//        myRecycleAdapter = new MyRecycleAdapter(getContext(),listBeans);
        /*
        与ListView效果对应的可以通过LinearLayoutManager来设置
        与GridView效果对应的可以通过GridLayoutManager来设置
        与瀑布流对应的可以通过StaggeredGridLayoutManager来设置
        */
        //LinearLayoutManager manager = new LinearLayoutManager(context,LinearLayoutManager.VERTICAL,false);
        LinearLayoutManager manager = new LinearLayoutManager(getContext());
        manager.setOrientation(LinearLayoutManager.VERTICAL);
        recyclerView.setLayoutManager(manager);
        recyclerView.setAdapter(myRecycleAdapter);
        myRecycleAdapter.notifyDataSetChanged();
    }

    public ArrayList<ListBean> formatSearchList(ArrayList<ListBean> list)
    {
        ArrayList<ListBean> slists = new ArrayList<ListBean>();
        if (searchStr == null || "".equals(searchStr))
        {
            return list;
        }
        for(int i = 0;i < list.size();i++)
        {
            ListBean lb = list.get(i);
            if (lb.getName().contains(searchStr))
            {
                slists.add(lb);
            }
        }
        return slists;
    }

    @RequiresApi(api = Build.VERSION_CODES.LOLLIPOP)
    @Subscribe(threadMode = ThreadMode.MAIN)
    public void getMsgEvent(MyEvent reponse){
        System.out.println("getMsgEvent  "+reponse);
        if (reponse.getEid() == Constant.DEL)
        {
            listBeans.remove(reponse.getListBean());
            ArrayList<ListBean> lbs = formatSearchList(listBeans);
            myRecycleAdapter = new MyRecycleAdapter(getContext(),lbs);
            recyclerView.setAdapter(myRecycleAdapter);
            myRecycleAdapter.notifyDataSetChanged();
        }
        else if(reponse.getEid() == Constant.REFRESH)
        {
            refreshListView();
        }
        else if(reponse.getEid() == Constant.SEARCH)
        {
            String sStr = reponse.getSearchStr();

            searchStr = sStr;

            ArrayList<ListBean> lbs = formatSearchList(listBeans);
            myRecycleAdapter = new MyRecycleAdapter(getContext(),lbs);
            recyclerView.setAdapter(myRecycleAdapter);
            myRecycleAdapter.notifyDataSetChanged();
        }
    }

}