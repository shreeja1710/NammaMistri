package com.nammamistri.db;

import androidx.room.Entity;
import androidx.room.PrimaryKey;

@Entity(tableName = "workers")
public class Worker {
    @PrimaryKey(autoGenerate = true)
    public int id;
    public String name;
    public double dailyWage;
    public double daysWorked;
    public double advance;

    public double getTotal()   { return dailyWage * daysWorked; }
    public double getBalance() { return getTotal() - advance; }
}
