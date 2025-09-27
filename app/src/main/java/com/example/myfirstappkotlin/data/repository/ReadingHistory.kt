package com.example.myfirstappkotlin.data.repository

import android.content.Context
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

val Context.dataStore by preferencesDataStore("reading_history")
class ReadingHistory {
    suspend fun saveLastReadChapter(context: Context, comicId: Int, chapterNumber: Int) {
        val key = intPreferencesKey("last_chapter_$comicId")
        context.dataStore.edit { prefs ->
            prefs[key] = chapterNumber
        }
    }

    fun getLastReadChapter(context: Context, comicId: Int): Flow<Int?> {
        val key = intPreferencesKey("last_chapter_$comicId")
        return context.dataStore.data.map { prefs ->
            prefs[key]
        }
    }
}