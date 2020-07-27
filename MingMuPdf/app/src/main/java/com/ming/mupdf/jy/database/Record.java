package com.ming.mupdf.jy.database;

import org.greenrobot.greendao.annotation.Entity;
import org.greenrobot.greendao.annotation.Id;
import org.greenrobot.greendao.annotation.Generated;

@Entity
public class Record {

    @Id(autoincrement = true)
    private Long id;

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getPath() {
        return path;
    }

    public void setPath(String path) {
        this.path = path;
    }

    public long getTime() {
        return time;
    }

    public void setTime(long time) {
        this.time = time;
    }

    private String path;
    private long time;

    @Generated(hash = 1971421936)
    public Record(Long id, String path, long time) {
        this.id = id;
        this.path = path;
        this.time = time;
    }

    @Generated(hash = 477726293)
    public Record() {
    }

    @Override
    public String toString() {
        return "Record{" +
                "id=" + id +
                ", path='" + path + '\'' +
                ", time=" + time +
                '}';
    }
}
