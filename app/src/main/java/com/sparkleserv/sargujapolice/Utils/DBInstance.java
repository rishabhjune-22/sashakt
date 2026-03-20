package com.sparkleserv.sargujapolice.Utils;
import androidx.room.Database;
import androidx.room.RoomDatabase;

import com.sparkleserv.sargujapolice.Dao.DaoDistrict;
import com.sparkleserv.sargujapolice.Models.mDistricts;

@Database(entities = {
        mDistricts.class
}, version = 1, exportSchema = false)
public abstract class DBInstance extends RoomDatabase {
    public abstract DaoDistrict daoDistrict();
}