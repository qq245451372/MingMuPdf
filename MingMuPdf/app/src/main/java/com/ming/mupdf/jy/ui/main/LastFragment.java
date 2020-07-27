package com.ming.mupdf.jy.ui.main;


import android.arch.lifecycle.ViewModelProviders;
import android.database.sqlite.SQLiteDatabase;
import android.os.Bundle;

import android.support.annotation.NonNull;
import android.support.v4.app.Fragment;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import com.ming.mupdf.jy.R;
import com.ming.mupdf.jy.database.DaoMaster;
import com.ming.mupdf.jy.database.DaoSession;
import com.ming.mupdf.jy.database.RecordDao;

public class LastFragment extends Fragment {
    private static final String ARG_SECTION_NUMBER = "section_number";
    private LastViewModel pageViewModel;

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

        DaoMaster.DevOpenHelper daoHelper =new DaoMaster.DevOpenHelper(getActivity(), "user.db", null);
        SQLiteDatabase db = daoHelper.getWritableDatabase();
        DaoMaster daoMaster =new DaoMaster(db);
        DaoSession daoSession = daoMaster.newSession();

        RecordDao recordDao = daoSession.getRecordDao();
//        recordDao.loadAll()
    }

    @Override
    public View onCreateView(
            @NonNull LayoutInflater inflater, ViewGroup container,
            Bundle savedInstanceState) {
        View root = inflater.inflate(R.layout.last_fragment, container, false);
        final TextView textView = root.findViewById(R.id.tip_text);

//        pageViewModel.getText().observe(this, new Observer<String>() {
//            @Override
//            public void onChanged(@Nullable String s) {
//
//                System.out.println("---------------"+s);
//                textView.setText(s);
//            }
//        });
        return root;
    }

}