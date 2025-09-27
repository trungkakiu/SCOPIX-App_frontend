import android.content.Context
import androidx.compose.runtime.mutableStateOf
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.example.myfirstappkotlin.data.models.CategoryRS
import com.example.myfirstappkotlin.data.models.UserInfo
import com.example.myfirstappkotlin.data.repository.dataStore
import com.google.common.reflect.TypeToken
import com.google.gson.Gson
import kotlinx.coroutines.flow.Flow
import androidx.compose.runtime.getValue
import androidx.compose.runtime.setValue

import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.map

object SessionManager {
    var token by mutableStateOf<String?>(null)
    var currentUser by mutableStateOf<UserInfo?>(null)
    var isAuthen by mutableStateOf(false)
}

object WSManager {
    val client = WSClient()
}

object ComicSessionManager {
    var allComics = MutableStateFlow<List<ComicsModel>>(emptyList())
    var newComics = MutableStateFlow<List<ComicsModel>> (emptyList())
    var recomendedComics = MutableStateFlow<List<ComicsModel>> (emptyList())
    var newupdatedComics = MutableStateFlow<List<ComicsModel>> (emptyList())
    var completedComics = MutableStateFlow<List<ComicsModel>> (emptyList())
    var comicByCate= MutableStateFlow<List<CategoryRS>> (emptyList())
    var isLoaded = MutableStateFlow(false)
    fun isLoaded(): Boolean {
        return isLoaded.value
    }
}


val Context.comicdataStore by preferencesDataStore("Comic_Session")

object ComicSessionKeys {
    val IS_LOADED = booleanPreferencesKey("isLoaded")
    val ALL_COMICS = stringPreferencesKey("allComics")
    val NEW_COMICS = stringPreferencesKey("newComics")
    val RECOMENDED_COMICS = stringPreferencesKey("recomendedComics")
    val NEW_UPDATED_COMICS = stringPreferencesKey("newupdatedComics")
    val COMPLETED_COMICS = stringPreferencesKey("completedComics")
    val COMIC_BY_CATE = stringPreferencesKey("comicByCate")
}

class ReadingComicSession {
    private val gson = Gson()
    private val comicType = object : TypeToken<List<ComicsModel>>() {}.type
    private val cateType = object : TypeToken<List<CategoryRS>>() {}.type

    suspend fun setComicSession(context: Context, manager: ComicSessionManager) {
        context.comicdataStore.edit { prefs ->
            prefs[ComicSessionKeys.IS_LOADED] = true
            prefs[ComicSessionKeys.ALL_COMICS] = gson.toJson(manager.allComics.value)
            prefs[ComicSessionKeys.NEW_COMICS] = gson.toJson(manager.newComics.value)
            prefs[ComicSessionKeys.RECOMENDED_COMICS] = gson.toJson(manager.recomendedComics.value)
            prefs[ComicSessionKeys.NEW_UPDATED_COMICS] = gson.toJson(manager.newupdatedComics.value)
            prefs[ComicSessionKeys.COMPLETED_COMICS] = gson.toJson(manager.completedComics.value)
            prefs[ComicSessionKeys.COMIC_BY_CATE] = gson.toJson(manager.comicByCate.value)
        }
    }

    suspend fun clearSession(context: Context) {
        context.comicdataStore.edit { prefs ->
            prefs[ComicSessionKeys.IS_LOADED] = false
        }
        ComicSessionManager.isLoaded.value = false
        ComicSessionManager.allComics.value = emptyList()
        ComicSessionManager.newComics.value = emptyList()
        ComicSessionManager.recomendedComics.value = emptyList()
        ComicSessionManager.newupdatedComics.value = emptyList()
        ComicSessionManager.completedComics.value = emptyList()
        ComicSessionManager.comicByCate.value = emptyList()
    }


    fun getComicSession(context: Context): Flow<Boolean> {
        return context.comicdataStore.data.map { prefs ->
            ComicSessionManager.isLoaded.value = prefs[ComicSessionKeys.IS_LOADED] ?: false
            ComicSessionManager.allComics.value = gson.fromJson(prefs[ComicSessionKeys.ALL_COMICS] ?: "[]", comicType)
            ComicSessionManager.newComics.value = gson.fromJson(prefs[ComicSessionKeys.NEW_COMICS] ?: "[]", comicType)
            ComicSessionManager.recomendedComics.value = gson.fromJson(prefs[ComicSessionKeys.RECOMENDED_COMICS] ?: "[]", comicType)
            ComicSessionManager.newupdatedComics.value = gson.fromJson(prefs[ComicSessionKeys.NEW_UPDATED_COMICS] ?: "[]", comicType)
            ComicSessionManager.completedComics.value = gson.fromJson(prefs[ComicSessionKeys.COMPLETED_COMICS] ?: "[]", comicType)
            ComicSessionManager.comicByCate.value = gson.fromJson(prefs[ComicSessionKeys.COMIC_BY_CATE] ?: "[]", cateType)

            ComicSessionManager.isLoaded()
        }
    }


}


