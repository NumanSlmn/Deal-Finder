package com.example.dealfinder.data.local;

import android.content.Context;

import androidx.room.Database;
import androidx.room.Room;
import androidx.room.RoomDatabase;

import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

/**
 * Uygulamanın yerel SQLite veritabanını yöneten RoomDatabase sınıfı.
 */
@Database(
        entities = {WatchlistEntity.class, HistoryEntity.class},
        version = 1,
        exportSchema = false
)
public abstract class AppDatabase extends RoomDatabase {

    private static final String DATABASE_NAME = "dealfinder_db";
    private static volatile AppDatabase instance;

    /** Veritabanı yazma/okuma işlemleri için arka plan iş parçacığı havuzu. */
    public static final ExecutorService databaseWriteExecutor = Executors.newFixedThreadPool(4);

    public abstract WatchlistDao watchlistDao();

    /**
     * Thread-safe Singleton AppDatabase örneği döndürür.
     */
    public static AppDatabase getInstance(Context context) {
        if (instance == null) {
            synchronized (AppDatabase.class) {
                if (instance == null) {
                    instance = Room.databaseBuilder(
                                    context.getApplicationContext(),
                                    AppDatabase.class,
                                    DATABASE_NAME
                            )
                            .fallbackToDestructiveMigration(true)
                            .build();
                }
            }
        }
        return instance;
    }
}
