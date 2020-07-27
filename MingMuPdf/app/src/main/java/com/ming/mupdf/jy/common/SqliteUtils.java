package com.ming.mupdf.jy.common;

import android.app.Activity;
import android.content.Context;
import android.database.sqlite.SQLiteDatabase;

import com.ming.mupdf.jy.database.DaoMaster;
import com.ming.mupdf.jy.database.DaoSession;
import com.ming.mupdf.jy.database.Record;
import com.ming.mupdf.jy.database.RecordDao;

import java.io.File;
import java.lang.reflect.Array;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.List;
import java.util.Timer;


public class SqliteUtils {
    final static String dbName = "record.db";
    public static List<Record> queryAll(Activity content)
    {
        DaoMaster.DevOpenHelper daoHelper =new DaoMaster.DevOpenHelper(content, dbName, null);
        SQLiteDatabase db = daoHelper.getWritableDatabase();
        DaoMaster daoMaster =new DaoMaster(db);
        DaoSession daoSession = daoMaster.newSession();
        List<Record> list = daoSession.loadAll(Record.class);

            Collections.sort(list,new Comparator<Record>() {
                            @Override
                            public int compare(Record o1, Record o2) {
                                return (int)(o2.getTime() - o1.getTime());
                            }
                        });


        return list;
    }

    public static void insert(Context content, Record record)
    {
        DaoMaster.DevOpenHelper daoHelper =new DaoMaster.DevOpenHelper(content, dbName, null);
        SQLiteDatabase db = daoHelper.getWritableDatabase();
        DaoMaster daoMaster =new DaoMaster(db);
        DaoSession daoSession = daoMaster.newSession();

        List<Record> list = daoSession.queryBuilder(Record.class).where(RecordDao.Properties.Path.eq(record.getPath())).list();

        System.out.println("----------"+list.size());
//        if (list != null && list.size() > 0)
//        {
//            Record r = new Record(0,list.get(0).getPath(),System.currentTimeMillis());
//
////            Record r = list.get(0);
////            r.setTime(System.currentTimeMillis());
//            System.out.println("7777777777777");
//
//            System.out.println(r);
////            daoSession.update(r);
//        }
//
//        else
//        {
            Long id = null;
            if (list != null && list.size() > 0)
            {
                id = list.get(0).getId();
            }
            Record r = new Record(id,record.getPath(),System.currentTimeMillis());
//            r.setPath(record.getPath());
//            r.setTime(System.currentTimeMillis());

            System.out.println("66666666666666");
            System.out.println(r);
            daoSession.insertOrReplace(r);
//        }

    }

    public static void delRecord(Context content, String path)
    {
        DaoMaster.DevOpenHelper daoHelper =new DaoMaster.DevOpenHelper(content, dbName, null);
        SQLiteDatabase db = daoHelper.getWritableDatabase();
        DaoMaster daoMaster =new DaoMaster(db);
        DaoSession daoSession = daoMaster.newSession();

        List<Record> list = daoSession.queryBuilder(Record.class).where(RecordDao.Properties.Path.eq(path)).list();

        if (list != null && list.size() > 0)
        {
            for(int i = 0;i<list.size();i++)
            {
                daoSession.delete(list.get(i));
            }
        }

    }

    public static ListBean convertRecordToListBean(Record record)
    {
        File file = new File(record.getPath());
        ListBean listBean = new ListBean();
        listBean.setName(file.getName());
        listBean.setTime(Utils.getFileLastModifiedTime(file));
        listBean.setSize(Utils.FormetFileSize(Utils.getFileSize(file)));
        listBean.setPath(file.getAbsolutePath());

        return listBean;
    }


    public static List<ListBean> queryAllListBean(Activity content)
    {
//        DaoMaster.DevOpenHelper daoHelper =new DaoMaster.DevOpenHelper(content, dbName, null);
//        SQLiteDatabase db = daoHelper.getWritableDatabase();
//        DaoMaster daoMaster =new DaoMaster(db);
//        DaoSession daoSession = daoMaster.newSession();
//        List<Record> list = daoSession.loadAll(Record.class);
//        return list;
        List<Record> records = queryAll(content);
        List<ListBean> listBeans = new ArrayList<ListBean>();
        for(int i = 0;i<records.size();i++)
        {
            listBeans.add(convertRecordToListBean(records.get(i)));
        }

        System.out.println("111111111111111111  "+listBeans.size());
        return listBeans;
    }

}
