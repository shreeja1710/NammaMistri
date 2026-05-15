package com.nammamistri.db;

import androidx.room.*;
import java.util.List;

@Dao
public interface WorkerDao {
    @Insert
    void insert(Worker worker);

    @Delete
    void delete(Worker worker);

    @Query("SELECT * FROM workers ORDER BY id DESC")
    List<Worker> getAll();
}
