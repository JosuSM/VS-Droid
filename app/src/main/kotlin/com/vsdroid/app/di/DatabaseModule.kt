package com.vsdroid.app.di

import android.content.Context
import com.vsdroid.app.data.db.CustomLanguageDatabase
import com.vsdroid.app.data.db.dao.CustomLanguageDao
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
object DatabaseModule {
    @Singleton
    @Provides
    fun provideCustomLanguageDatabase(
        @ApplicationContext context: Context,
    ): CustomLanguageDatabase {
        return CustomLanguageDatabase.getInstance(context)
    }

    @Singleton
    @Provides
    fun provideCustomLanguageDao(
        database: CustomLanguageDatabase,
    ): CustomLanguageDao = database.customLanguageDao()
}
