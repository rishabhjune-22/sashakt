package com.sparkleserv.sargujapolice.Dao;

import androidx.room.Dao;
import androidx.room.Insert;
import androidx.room.OnConflictStrategy;
import androidx.room.Query;
import com.sparkleserv.sargujapolice.Models.mDistricts;
import java.util.List;
@Dao
public interface DaoDistrict {

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    void insertAll(List<mDistricts> districts);

    @Query("SELECT Count(*) FROM mDistricts")
    int getCount();

    @Query("SELECT * FROM mDistricts")
    List<mDistricts> getAll();
}
