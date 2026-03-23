package com.vsdroid.app.data.repository

import com.vsdroid.app.data.db.dao.CustomLanguageDao
import com.vsdroid.app.data.model.CustomLanguage
import kotlinx.coroutines.flow.Flow
import javax.inject.Inject
import javax.inject.Singleton

/**
 * Repository para gerenciar linguagens customizadas armazenadas localmente
 */
@Singleton
class CustomLanguageLocalRepository @Inject constructor(
    private val customLanguageDao: CustomLanguageDao,
) {
    fun getAllLanguages(): Flow<List<CustomLanguage>> = customLanguageDao.getAllLanguages()

    fun getPublicLanguages(limit: Int = 50): Flow<List<CustomLanguage>> = 
        customLanguageDao.getPublicLanguages(limit)

    fun getUserLanguages(ownerUid: String): Flow<List<CustomLanguage>> = 
        customLanguageDao.getUserLanguages(ownerUid)

    suspend fun getLanguageById(id: String): CustomLanguage? = 
        customLanguageDao.getLanguageById(id)

    suspend fun getLanguageByName(name: String): CustomLanguage? = 
        customLanguageDao.getLanguageByName(name)

    suspend fun saveLanguage(language: CustomLanguage) {
        // Check if exists
        val existing = customLanguageDao.getLanguageById(language.id)
        if (existing != null) {
            customLanguageDao.updateLanguage(language)
        } else {
            customLanguageDao.insertLanguage(language)
        }
    }

    suspend fun deleteLanguage(language: CustomLanguage) = 
        customLanguageDao.deleteLanguage(language)

    suspend fun deleteLanguageById(id: String) = 
        customLanguageDao.deleteLanguageById(id)

    suspend fun incrementShareCount(id: String) = 
        customLanguageDao.incrementShareCount(id)

    suspend fun getLanguageCount(): Int = 
        customLanguageDao.getLanguageCount()
}
