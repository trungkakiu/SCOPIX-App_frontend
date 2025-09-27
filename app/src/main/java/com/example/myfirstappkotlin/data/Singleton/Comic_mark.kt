package com.example.myfirstappkotlin.data.Singleton

import ComicsModel
import android.content.Context
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.google.common.reflect.TypeToken
import com.google.gson.Gson
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.map

val Context.dataStore by preferencesDataStore("Comic_mark_session")

object ComicMarkData {
    var Storage = MutableStateFlow<List<ComicsModel>>(emptyList())
    var LikeStore = MutableStateFlow<List<ComicsModel>>(emptyList())
    var isLoad =  MutableStateFlow<Boolean>(false)
}

object ComicMarkSessionKeys {
    val IS_LOADED = booleanPreferencesKey("isLoad")
    val LIKE_STORAGE = stringPreferencesKey("LikeStorage")
    val STORAGE = stringPreferencesKey("StorageStorage")

}

class ReadingMarkComicSession {
    private val gson = Gson()
    private val comicType = object : TypeToken<List<ComicsModel>>() {}.type

    suspend fun setComicMarkSession(context: Context, manager: ComicMarkData) {
        context.dataStore.edit { prefs ->

            prefs[ComicMarkSessionKeys.IS_LOADED] = manager.isLoad.value
            prefs[ComicMarkSessionKeys.LIKE_STORAGE] = gson.toJson(manager.LikeStore.value)
            prefs[ComicMarkSessionKeys.STORAGE] = gson.toJson(manager.Storage.value)
        }
    }


    fun getComicMarkSession(context: Context): Flow<Boolean> {
        return context.dataStore.data.map { prefs ->
            val isLoaded = prefs[ComicMarkSessionKeys.IS_LOADED] ?: false
            ComicMarkData.isLoad.value = isLoaded
            ComicMarkData.LikeStore.value = gson.fromJson(prefs[ComicMarkSessionKeys.LIKE_STORAGE] ?: "[]", comicType)
            ComicMarkData.Storage.value = gson.fromJson(prefs[ComicMarkSessionKeys.STORAGE] ?: "[]", comicType)
            isLoaded
        }
    }
}


