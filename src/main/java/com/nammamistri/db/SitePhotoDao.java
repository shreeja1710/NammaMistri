package com.nammamistri.db;

import androidx.room.*;
import java.util.List;

@Dao
public interface SitePhotoDao {
    @Insert
    void insert(SitePhoto photo);

    @Delete
    void delete(SitePhoto photo);

    @Query("SELECT * FROM site_photos ORDER BY timestamp DESC")
    List<SitePhoto> getAll();
}
