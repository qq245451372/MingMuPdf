package com.ming.mupdf.jy.ui.main;


import android.arch.lifecycle.ViewModelProviders;
import android.database.sqlite.SQLiteDatabase;
import android.os.Build;
import android.os.Bundle;

import android.support.annotation.NonNull;
import android.support.annotation.RequiresApi;
import android.support.v4.app.Fragment;
import android.support.v4.widget.SwipeRefreshLayout;
import android.support.v7.widget.LinearLayoutManager;
import android.support.v7.widget.RecyclerView;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import com.ming.mupdf.jy.R;
import com.ming.mupdf.jy.common.Constant;
import com.ming.mupdf.jy.common.ListBean;
import com.ming.mupdf.jy.common.MyEvent;
import com.ming.mupdf.jy.common.SqliteUtils;
import com.ming.mupdf.jy.database.DaoMaster;
import com.ming.mupdf.jy.database.DaoSession;
import com.ming.mupdf.jy.database.RecordDao;

import org.greenrobot.eventbus.EventBus;
import org.greenrobot.eventbus.Subscribe;
import org.greenrobot.eventbus.ThreadMode;

import java.util.ArrayList;
import java.util.List;

public class LastFragment extends Fragment {
    private static final String ARG_SECTION_NUMBER = "section_number";
    private LastViewModel pageViewModel;
    private SwipeRefreshLayout srl;
    private RecyclerView recyclerView;
    private LastRecycleAdapter lastRecycleAdapter;
    public static LastFragment newInstance(int index) {
//        return new LastFragment();
        LastFragment fragment = new LastFragment();
        Bundle bundle = new Bundle();
        bundle.putInt(ARG_SECTION_NUMBER, index);
        fragment.setArguments(bundle);
        return fragment;
    }

    @Override
    public void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
//        pageViewModel = ViewModelProviders.of(this).get(LastViewModel.class);
//        int index = 1;
//        if (getArguments() != null) {
//            index = getArguments().getInt(ARG_SECTION_NUMBER);
//        }
//        pageViewModel.setIndex(index);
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
        View root = inflater.inflate(R.layout.last_fragment, container, false);
//        final TextView textView = root.findViewById(R.id.tip_text);

//        pageViewModel.getText().observe(this, new Observer<String>() {
//            @Override
//            public void onChanged(@Nullable String s) {
//
//                System.out.println("---------------"+s);
//                textView.setText(s);
//            }
//        });

        recyclerView = root.findViewById(R.id.last_recyclerView);

        //处理刷新逻辑
        srl = (SwipeRefreshLayout) root.findViewById(R.id.swipe_refresh_layout2);//获取 SwipeRefreshLayout 实例
        srl.setColorSchemeResources(R.color.refreshColor);//设置刷新进度条颜色
        srl.setOnRefreshListener(new SwipeRefreshLayout.OnRefreshListener() {//设置刷新监听器
                                     @RequiresApi(api = Build.VERSION_CODES.LOLLIPOP)
                                     @Override
                                     public void onRefresh() {
                                         refreshListView();
                                         srl.setRefreshing(false);//当刷新事件结束时，隐藏刷新进度条
                                     }
                                 }

        );

        LinearLayoutManager manager = new LinearLayoutManager(getContext());
        manager.setOrientation(LinearLayoutManager.VERTICAL);
        recyclerView.setLayoutManager(manager);

        refreshListView();
        return root;
    }

    @RequiresApi(api = Build.VERSION_CODES.LOLLIPOP)
    public void refreshListView()
    {
        List<ListBean> lbs = SqliteUtils.queryAllListBean(getActivity());
        lastRecycleAdapter = new LastRecycleAdapter(this,getActivity(),lbs);

        recyclerView.setAdapter(lastRecycleAdapter);
        lastRecycleAdapter.notifyDataSetChanged();
    }

    @RequiresApi(api = Build.VERSION_CODES.LOLLIPOP)
    @Subscribe(threadMode = ThreadMode.MAIN)
    public void getMsgEvent(MyEvent reponse) {
        System.out.println("getMsgEvent  " + reponse);
        if (reponse.getEid() == Constant.DEL) {
//            listBeans.remove(reponse.getListBean());
//            ArrayList<ListBean> lbs = formatSearchList(listBeans);
//            myRecycleAdapter = new MyRecycleAdapter(getContext(), lbs);
//            recyclerView.setAdapter(myRecycleAdapter);
//            myRecycleAdapter.notifyDataSetChanged();
//            reponse.getListBean().getPath()

            SqliteUtils.delRecord(getActivity(),reponse.getListBean().getPath());
            refreshListView();
        }
        else if(reponse.getEid() == Constant.LAST_REFRESH)
        {
            refreshListView();
        }
    }

}