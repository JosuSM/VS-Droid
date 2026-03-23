package com.vsdroid.app.data.firebase

import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore
import com.vsdroid.app.data.model.CustomLanguage
import kotlinx.coroutines.tasks.await
import javax.inject.Inject
import javax.inject.Singleton

/**
 * Serviço para compartilhar linguagens customizadas via Firebase
 */
@Singleton
class FirebaseLanguageSharingService @Inject constructor(
    private val firebaseAuth: FirebaseAuth,
    private val firestore: FirebaseFirestore,
) {
    companion object {
        private const val COLLECTION_LANGUAGES = "shared_languages"
    }

    suspend fun publishLanguage(language: CustomLanguage): Result<String> = runCatching {
        val userId = firebaseAuth.currentUser?.uid ?: throw Exception("Utilizador não autenticado")

        val languageData = mapOf(
            "name" to language.displayName,
            "description" to language.description,
            "fileExtension" to language.fileExtension,
            "keywords" to language.keywords,
            "builtInFunctions" to language.builtInFunctions,
            "commentPrefix" to language.commentPrefix,
            "caseSensitive" to language.caseSensitive,
            "supportsVariables" to language.supportsVariables,
            "supportsFunctions" to language.supportsFunctions,
            "supportsClasses" to language.supportsClasses,
            "ownerUid" to userId,
            "isAiGenerated" to language.isAiGenerated,
            "createdAt" to language.createdAt,
            "publishedAt" to System.currentTimeMillis(),
            "shareCount" to 0,
            "isPublic" to true,
        )

        val docRef = firestore.collection(COLLECTION_LANGUAGES)
            .add(languageData)
            .await()

        docRef.id
    }

    suspend fun unpublishLanguage(firebaseId: String): Result<Unit> = runCatching {
        val userId = firebaseAuth.currentUser?.uid ?: throw Exception("Utilizador não autenticado")

        firestore.collection(COLLECTION_LANGUAGES)
            .document(firebaseId)
            .delete()
            .await()
    }

    suspend fun getPublicLanguages(limit: Long = 100): Result<List<CustomLanguage>> = runCatching {
        firestore.collection(COLLECTION_LANGUAGES)
            .limit(limit)
            .get()
            .await()
            .documents
            .mapNotNull { doc ->
                try {
                    CustomLanguage(
                        id = doc.id,
                        name = doc.getString("name") ?: "Unknown",
                        displayName = doc.getString("name") ?: "Unknown",
                        description = doc.getString("description") ?: "",
                        fileExtension = doc.getString("fileExtension") ?: "",
                        keywords = (doc.get("keywords") as? List<*>)?.mapNotNull { it as? String } ?: emptyList(),
                        builtInFunctions = (doc.get("builtInFunctions") as? List<*>)?.mapNotNull { it as? String } ?: emptyList(),
                        commentPrefix = doc.getString("commentPrefix") ?: "//",
                        caseSensitive = doc.getBoolean("caseSensitive") ?: true,
                        supportsVariables = doc.getBoolean("supportsVariables") ?: true,
                        supportsFunctions = doc.getBoolean("supportsFunctions") ?: true,
                        supportsClasses = doc.getBoolean("supportsClasses") ?: false,
                        isAiGenerated = doc.getBoolean("isAiGenerated") ?: false,
                        createdAt = doc.getLong("createdAt") ?: 0L,
                        firebaseId = doc.id,
                        ownerUid = doc.getString("ownerUid"),
                        shareCount = doc.getLong("shareCount")?.toInt() ?: 0,
                        isPublic = true,
                    )
                } catch (e: Exception) {
                    null
                }
            }
    }

    suspend fun importLanguage(firebaseId: String): Result<CustomLanguage> = runCatching {
        val doc = firestore.collection(COLLECTION_LANGUAGES)
            .document(firebaseId)
            .get()
            .await()

        CustomLanguage(
            id = "${firebaseId}_imported_${System.currentTimeMillis()}",
            name = doc.getString("name") ?: "Unknown",
            displayName = doc.getString("name") ?: "Unknown",
            description = doc.getString("description") ?: "",
            fileExtension = doc.getString("fileExtension") ?: "",
            keywords = (doc.get("keywords") as? List<*>)?.mapNotNull { it as? String } ?: emptyList(),
            builtInFunctions = (doc.get("builtInFunctions") as? List<*>)?.mapNotNull { it as? String } ?: emptyList(),
            commentPrefix = doc.getString("commentPrefix") ?: "//",
            caseSensitive = doc.getBoolean("caseSensitive") ?: true,
            supportsVariables = doc.getBoolean("supportsVariables") ?: true,
            supportsFunctions = doc.getBoolean("supportsFunctions") ?: true,
            supportsClasses = doc.getBoolean("supportsClasses") ?: false,
            isAiGenerated = doc.getBoolean("isAiGenerated") ?: false,
            createdAt = doc.getLong("createdAt") ?: 0L,
            firebaseId = firebaseId,
            ownerUid = doc.getString("ownerUid"),
            shareCount = doc.getLong("shareCount")?.toInt() ?: 0,
            isPublic = true,
        )
    }

    suspend fun incrementShareCount(firebaseId: String): Result<Unit> = runCatching {
        firestore.collection(COLLECTION_LANGUAGES)
            .document(firebaseId)
            .update("shareCount", com.google.firebase.firestore.FieldValue.increment(1))
            .await()
    }

    suspend fun searchLanguages(query: String): Result<List<CustomLanguage>> = runCatching {
        firestore.collection(COLLECTION_LANGUAGES)
            .whereEqualTo("isPublic", true)
            .get()
            .await()
            .documents
            .filter { doc ->
                val name = doc.getString("name") ?: ""
                val description = doc.getString("description") ?: ""
                name.contains(query, ignoreCase = true) || 
                description.contains(query, ignoreCase = true)
            }
            .mapNotNull { doc ->
                try {
                    CustomLanguage(
                        id = doc.id,
                        name = doc.getString("name") ?: "Unknown",
                        displayName = doc.getString("name") ?: "Unknown",
                        description = doc.getString("description") ?: "",
                        fileExtension = doc.getString("fileExtension") ?: "",
                        keywords = (doc.get("keywords") as? List<*>)?.mapNotNull { it as? String } ?: emptyList(),
                        builtInFunctions = (doc.get("builtInFunctions") as? List<*>)?.mapNotNull { it as? String } ?: emptyList(),
                        commentPrefix = doc.getString("commentPrefix") ?: "//",
                        caseSensitive = doc.getBoolean("caseSensitive") ?: true,
                        supportsVariables = doc.getBoolean("supportsVariables") ?: true,
                        supportsFunctions = doc.getBoolean("supportsFunctions") ?: true,
                        supportsClasses = doc.getBoolean("supportsClasses") ?: false,
                        isAiGenerated = doc.getBoolean("isAiGenerated") ?: false,
                        createdAt = doc.getLong("createdAt") ?: 0L,
                        firebaseId = doc.id,
                        ownerUid = doc.getString("ownerUid"),
                        shareCount = doc.getLong("shareCount")?.toInt() ?: 0,
                        isPublic = true,
                    )
                } catch (e: Exception) {
                    null
                }
            }
    }
}
