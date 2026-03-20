package com.sparkleserv.sargujapolice.Utils;

import android.content.Context;

import androidx.annotation.NonNull;
import androidx.room.Room;
import androidx.room.RoomDatabase;
import androidx.sqlite.db.SupportSQLiteDatabase;

public class DBClient {
    private Context mCtx;
    private static DBClient mInstance;
    private DBInstance DBInstance;
    private DBClient(final Context mCtx) {
        this.mCtx = mCtx;
        DBInstance = Room.databaseBuilder(mCtx, DBInstance.class, "SP").addCallback(new RoomDatabase.Callback() {
            @Override
            public void onCreate(@NonNull SupportSQLiteDatabase db) {super.onCreate(db);}
        }).fallbackToDestructiveMigration().allowMainThreadQueries().build();
    }//end

    public static synchronized DBClient getInstance(Context mCtx) {
        if (mInstance == null) {
            mInstance = new DBClient(mCtx);
        }
        return mInstance;
    }//end

    public DBInstance getAppDatabase() {return DBInstance;}
}//end