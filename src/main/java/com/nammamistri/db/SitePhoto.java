package com.nammamistri.db;

import androidx.room.Entity;
import androidx.room.PrimaryKey;

@Entity(tableName = "site_photos")
public class SitePhoto {
    @PrimaryKey(autoGenerate = true)
    public int id;
    public String filePath;   // absolute path on device storage
    public String caption;
    public long timestamp;
}
