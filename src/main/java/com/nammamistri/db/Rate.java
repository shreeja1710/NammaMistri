package com.nammamistri.db;

import androidx.room.Entity;
import androidx.room.PrimaryKey;

@Entity(tableName = "rates")
public class Rate {
    @PrimaryKey(autoGenerate = true)
    public int id;
    public String material;
    public double price;
    public String unit;
}
