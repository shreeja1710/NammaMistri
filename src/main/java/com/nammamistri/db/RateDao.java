package com.nammamistri.db;

import androidx.room.*;
import java.util.List;

@Dao
public interface RateDao {
    @Insert
    void insert(Rate rate);

    @Delete
    void delete(Rate rate);

    @Query("SELECT * FROM rates ORDER BY id ASC")
    List<Rate> getAll();
}
