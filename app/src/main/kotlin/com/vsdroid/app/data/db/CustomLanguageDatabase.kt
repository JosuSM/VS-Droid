package com.vsdroid.app.data.db

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.room.TypeConverters
import com.vsdroid.app.data.db.converter.CustomLanguageConverters
import com.vsdroid.app.data.db.dao.CustomLanguageDao
import com.vsdroid.app.data.model.CustomLanguage

@Database(entities = [CustomLanguage::class], version = 1, exportSchema = false)
@TypeConverters(CustomLanguageConverters::class)
abstract class CustomLanguageDatabase : RoomDatabase() {
    abstract fun customLanguageDao(): CustomLanguageDao

    companion object {
        @Volatile
        private var instance: CustomLanguageDatabase? = null

        fun getInstance(context: Context): CustomLanguageDatabase =
            instance ?: synchronized(this) {
                instance ?: Room.databaseBuilder(
                    context.applicationContext,
                    CustomLanguageDatabase::class.java,
                    "custom_languages.db"
                ).build().also { instance = it }
            }
    }
}
