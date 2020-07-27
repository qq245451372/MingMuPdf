package com.ming.mupdf.jy.database;

import org.greenrobot.greendao.annotation.Entity;
import org.greenrobot.greendao.annotation.Id;
import org.greenrobot.greendao.annotation.Generated;

@Entity
public class Record {
    @Id(autoincrement = true)
    private long id;

    private String path;

    @Generated(hash = 1349041539)
    public Record(long id, String path) {
        this.id = id;
        this.path = path;
    }

    @Generated(hash = 477726293)
    public Record() {
    }

    public long getId() {
        return this.id;
    }

    public void setId(long id) {
        this.id = id;
    }

    public String getPath() {
        return this.path;
    }

    public void setPath(String path) {
        this.path = path;
    }

}
