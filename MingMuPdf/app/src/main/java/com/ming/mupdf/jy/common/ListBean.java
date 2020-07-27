package com.ming.mupdf.jy.common;

import android.graphics.Bitmap;

import java.io.Serializable;
import java.util.List;

public class ListBean implements Serializable {
    public ListBean()
    {

    }

    public ListBean(String name,String time,String size)
    {
        this.name = name;
        this.time = time;
        this.size = size;
    }
    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getTime() {
        return time;
    }

    public void setTime(String time) {
        this.time = time;
    }

    public String getSize() {
        return size;
    }

    public void setSize(String size) {
        this.size = size;
    }

    private String name;
    private String time;
    private String size;
    private String path;

    public Bitmap getBitmap() {
        return bitmap;
    }

    public void setBitmap(Bitmap bitmap) {
        this.bitmap = bitmap;
    }

    private Bitmap bitmap;

    public String getPath() {
        return path;
    }

    public void setPath(String path) {
        this.path = path;
    }
}
