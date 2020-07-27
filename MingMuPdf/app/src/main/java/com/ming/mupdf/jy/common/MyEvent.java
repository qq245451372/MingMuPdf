package com.ming.mupdf.jy.common;

import com.ming.mupdf.jy.common.ListBean;

public class MyEvent {
    private int eid;
    private int index;
    private int count;
    private String searchStr;

    public String getSearchStr() {
        return searchStr;
    }

    public int getCount() {
        return count;
    }

    public void setCount(int count) {
        this.count = count;
    }

    public void setSearchStr(String searchStr) {
        this.searchStr = searchStr;
    }

    private ListBean listBean;

    public ListBean getListBean() {
        return listBean;
    }

    public void setListBean(ListBean listBean) {
        this.listBean = listBean;
    }

    public int getEid() {
        return eid;
    }

    public void setEid(int eid) {
        this.eid = eid;
    }

    public int getIndex() {
        return index;
    }

    public void setIndex(int index) {
        this.index = index;
    }

    public MyEvent(int eid,int index)
    {
        this.eid = eid;
        this.index = index;
    }

    public MyEvent(int eid,String searchStr)
    {
        this.eid = eid;
        this.searchStr = searchStr;
    }

    public MyEvent(int eid,ListBean listBean)
    {
        this.eid = eid;
        this.index = index;
        this.listBean = listBean;
    }

    @Override
    public String toString() {
        return "MyEvent{" +
                "eid=" + eid +
                ", index=" + index +
                '}';
    }
}
