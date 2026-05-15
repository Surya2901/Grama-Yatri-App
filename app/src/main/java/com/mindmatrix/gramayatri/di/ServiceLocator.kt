package com.mindmatrix.gramayatri.di

import android.content.Context
import android.util.Log
import com.google.firebase.FirebaseApp
import com.google.firebase.FirebaseOptions
import com.mindmatrix.gramayatri.BuildConfig
import com.mindmatrix.gramayatri.ai.EtaAdvisor
import com.mindmatrix.gramayatri.ai.GeminiEtaAdvisor
import com.mindmatrix.gramayatri.ai.HeuristicEtaAdvisor
import com.mindmatrix.gramayatri.data.repository.FirebaseTransitRepository
import com.mindmatrix.gramayatri.data.repository.InMemoryTransitRepository
import com.mindmatrix.gramayatri.data.repository.TransitRepository

object ServiceLocator {
    fun repository(context: Context): TransitRepository {
        val databaseUrl = BuildConfig.FIREBASE_DATABASE_URL
        if (databaseUrl.isBlank()) {
            Log.w("GramaYatri", "Firebase Database URL is blank, using InMemory repository")
            return InMemoryTransitRepository()
        }

        return runCatching {
            ensureFirebase(context.applicationContext, databaseUrl)
            Log.i("GramaYatri", "Using Firebase repository with URL: $databaseUrl")
            FirebaseTransitRepository(databaseUrl)
        }.getOrElse { e ->
            Log.e("GramaYatri", "Failed to initialize Firebase repository: ${e.message}", e)
            InMemoryTransitRepository()
        }
    }

    fun etaAdvisor(): EtaAdvisor {
        val fallback = HeuristicEtaAdvisor()
        return if (BuildConfig.GEMINI_API_KEY.isBlank()) {
            fallback
        } else {
            GeminiEtaAdvisor(
                apiKey = BuildConfig.GEMINI_API_KEY,
                modelName = BuildConfig.GEMINI_MODEL,
                fallback = fallback,
            )
        }
    }

    private fun ensureFirebase(context: Context, databaseUrl: String) {
        val existing = runCatching { FirebaseApp.getInstance() }.getOrNull()
        if (existing != null) {
            Log.d("GramaYatri", "FirebaseApp already initialized")
            return
        }

        if (
            BuildConfig.FIREBASE_API_KEY.isBlank() ||
            BuildConfig.FIREBASE_APP_ID.isBlank() ||
            BuildConfig.FIREBASE_PROJECT_ID.isBlank()
        ) {
            Log.e("GramaYatri", "Firebase configuration is incomplete in local.properties")
            error("Firebase configuration is incomplete.")
        }

        Log.i("GramaYatri", "Initializing Firebase with App ID: ${BuildConfig.FIREBASE_APP_ID}")
        val options = FirebaseOptions.Builder()
            .setApiKey(BuildConfig.FIREBASE_API_KEY)
            .setApplicationId(BuildConfig.FIREBASE_APP_ID)
            .setProjectId(BuildConfig.FIREBASE_PROJECT_ID)
            .setDatabaseUrl(databaseUrl)
            .build()
        FirebaseApp.initializeApp(context, options)
    }
}
