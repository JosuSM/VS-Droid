package com.vsdroid.app.data.db.dao

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.Query
import androidx.room.Update
import com.vsdroid.app.data.model.CustomLanguage
import kotlinx.coroutines.flow.Flow

@Dao
interface CustomLanguageDao {
    @Query("SELECT * FROM custom_languages ORDER BY createdAt DESC")
    fun getAllLanguages(): Flow<List<CustomLanguage>>

    @Query("SELECT * FROM custom_languages WHERE id = :id")
    suspend fun getLanguageById(id: String): CustomLanguage?

    @Query("SELECT * FROM custom_languages WHERE name = :name")
    suspend fun getLanguageByName(name: String): CustomLanguage?

    @Query("SELECT * FROM custom_languages WHERE isPublic = 1 ORDER BY shareCount DESC LIMIT :limit")
    fun getPublicLanguages(limit: Int = 50): Flow<List<CustomLanguage>>

    @Query("SELECT * FROM custom_languages WHERE ownerUid = :ownerUid ORDER BY createdAt DESC")
    fun getUserLanguages(ownerUid: String): Flow<List<CustomLanguage>>

    @Insert
    suspend fun insertLanguage(language: CustomLanguage)

    @Update
    suspend fun updateLanguage(language: CustomLanguage)

    @Delete
    suspend fun deleteLanguage(language: CustomLanguage)

    @Query("DELETE FROM custom_languages WHERE id = :id")
    suspend fun deleteLanguageById(id: String)

    @Query("UPDATE custom_languages SET shareCount = shareCount + 1 WHERE id = :id")
    suspend fun incrementShareCount(id: String)

    @Query("SELECT COUNT(*) FROM custom_languages")
    suspend fun getLanguageCount(): Int
}
