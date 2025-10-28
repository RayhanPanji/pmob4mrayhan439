package com.rayhan439.pmob4

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase

@Database(entities = [Warga::class], version = 1, exportSchema = false)
public abstract class WargaRoomDatabase : RoomDatabase() {

    abstract fun wargaDao(): WargaDao

    companion object {
        @Volatile
        private var INSTANCE: WargaRoomDatabase? = null

        fun getDatabase(context: Context): WargaRoomDatabase {
            return INSTANCE ?: synchronized(this) {
                val instance = Room.databaseBuilder(
                    context.applicationContext,
                    WargaRoomDatabase::class.java,
                    "warga_database"
                ).build()
                INSTANCE = instance
                instance
            }
        }
    }
}