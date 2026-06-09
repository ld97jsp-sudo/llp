package com.example.data

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.*
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import org.json.JSONArray

private val Context.dataStore: DataStore<Preferences> by preferencesDataStore(name = "loop_live_settings")

class PreferencesManager(private val context: Context) {

    companion object {
        val KEY_THEME = stringPreferencesKey("theme_accent")
        val KEY_PLAYER_MODE = stringPreferencesKey("player_mode")
        val KEY_HOST = stringPreferencesKey("host")
        val KEY_USERNAME = stringPreferencesKey("username")
        val KEY_PASSWORD = stringPreferencesKey("password")
        val KEY_IS_LOGGED_IN = booleanPreferencesKey("is_logged_in")
        val KEY_FAVORITES_LIVE = stringPreferencesKey("favorites_live") // Store as JSON Array of IDs
        val KEY_FAVORITES_MOVIES = stringPreferencesKey("favorites_movies")
        val KEY_FAVORITES_SERIES = stringPreferencesKey("favorites_series")
        val KEY_FAVORITE_LIVE_ITEMS = stringPreferencesKey("favorite_live_items_list")
        val KEY_FAVORITE_MOVIE_ITEMS = stringPreferencesKey("favorite_movie_items_list")
        val KEY_FAVORITE_SERIES_ITEMS = stringPreferencesKey("favorite_series_items_list")
        val KEY_LANDSCAPE_MODE = booleanPreferencesKey("is_landscape_mode")
        val KEY_LANGUAGE = stringPreferencesKey("app_language")
        val KEY_GRID_COLUMNS = intPreferencesKey("grid_columns")
        // VOD Specific Settings
        val KEY_VOD_PLAYBACK_SPEED = floatPreferencesKey("vod_playback_speed")
        val KEY_VOD_ASPECT_RATIO = stringPreferencesKey("vod_aspect_ratio")
        val KEY_VOD_REPEAT_MODE = booleanPreferencesKey("vod_repeat_mode")
        val KEY_VOD_VOLUME_BOOST = stringPreferencesKey("vod_volume_boost")
        
        // Smart Server format overrides via admin activation codes
        val KEY_DEFAULT_LIVE_FORMAT = stringPreferencesKey("default_live_format")
        val KEY_DEFAULT_VOD_FORMAT = stringPreferencesKey("default_vod_format")
        val KEY_PROXY_URL = stringPreferencesKey("proxy_url")
    }

    val selectedTheme: Flow<String> = context.dataStore.data.map { preferences ->
        preferences[KEY_THEME] ?: "Cyan"
    }

    val defaultLiveFormat: Flow<String> = context.dataStore.data.map { preferences ->
        preferences[KEY_DEFAULT_LIVE_FORMAT] ?: "ts"
    }

    val defaultVodFormat: Flow<String> = context.dataStore.data.map { preferences ->
        preferences[KEY_DEFAULT_VOD_FORMAT] ?: "mp4"
    }

    val proxyUrl: Flow<String> = context.dataStore.data.map { preferences ->
        preferences[KEY_PROXY_URL] ?: ""
    }

    val appLanguage: Flow<String> = context.dataStore.data.map { preferences ->
        preferences[KEY_LANGUAGE] ?: "ar"
    }

    val gridColumns: Flow<Int> = context.dataStore.data.map { preferences ->
        preferences[KEY_GRID_COLUMNS] ?: 3
    }

    val vodPlaybackSpeed: Flow<Float> = context.dataStore.data.map { preferences ->
        preferences[KEY_VOD_PLAYBACK_SPEED] ?: 1.0f
    }

    val vodAspectRatio: Flow<String> = context.dataStore.data.map { preferences ->
        preferences[KEY_VOD_ASPECT_RATIO] ?: "Fit"
    }

    val vodRepeatMode: Flow<Boolean> = context.dataStore.data.map { preferences ->
        preferences[KEY_VOD_REPEAT_MODE] ?: false
    }

    val vodVolumeBoost: Flow<String> = context.dataStore.data.map { preferences ->
        preferences[KEY_VOD_VOLUME_BOOST] ?: "Standard"
    }

    val isLandscapeMode: Flow<Boolean> = context.dataStore.data.map { preferences ->
        preferences[KEY_LANDSCAPE_MODE] ?: false
    }

    val playerMode: Flow<String> = context.dataStore.data.map { preferences ->
        val mode = preferences[KEY_PLAYER_MODE] ?: "Standard"
        if (mode == "Smart") "Standard" else mode
    }

    val credentials: Flow<Triple<String, String, String>?> = context.dataStore.data.map { preferences ->
        val host = preferences[KEY_HOST]
        val username = preferences[KEY_USERNAME]
        val password = preferences[KEY_PASSWORD]
        if (!host.isNullOrEmpty() && !username.isNullOrEmpty() && !password.isNullOrEmpty()) {
            Triple(host, username, password)
        } else {
            null
        }
    }

    val isLoggedIn: Flow<Boolean> = context.dataStore.data.map { preferences ->
        preferences[KEY_IS_LOGGED_IN] ?: false
    }

    suspend fun saveTheme(theme: String) {
        context.dataStore.edit { preferences ->
            preferences[KEY_THEME] = theme
        }
    }

    suspend fun saveLandscapeMode(enabled: Boolean) {
        context.dataStore.edit { preferences ->
            preferences[KEY_LANDSCAPE_MODE] = enabled
        }
    }

    suspend fun savePlayerMode(mode: String) {
        context.dataStore.edit { preferences ->
            preferences[KEY_PLAYER_MODE] = mode
        }
    }

    suspend fun saveAppLanguage(lang: String) {
        context.dataStore.edit { preferences ->
            preferences[KEY_LANGUAGE] = lang
        }
    }

    suspend fun saveGridColumns(cols: Int) {
        context.dataStore.edit { preferences ->
            preferences[KEY_GRID_COLUMNS] = cols
        }
    }

    suspend fun saveVodPlaybackSpeed(speed: Float) {
        context.dataStore.edit { preferences ->
            preferences[KEY_VOD_PLAYBACK_SPEED] = speed
        }
    }

    suspend fun saveVodAspectRatio(ratio: String) {
        context.dataStore.edit { preferences ->
            preferences[KEY_VOD_ASPECT_RATIO] = ratio
        }
    }

    suspend fun saveVodRepeatMode(repeat: Boolean) {
        context.dataStore.edit { preferences ->
            preferences[KEY_VOD_REPEAT_MODE] = repeat
        }
    }

    suspend fun saveVodVolumeBoost(boostMode: String) {
        context.dataStore.edit { preferences ->
            preferences[KEY_VOD_VOLUME_BOOST] = boostMode
        }
    }

    suspend fun saveDefaultLiveFormat(format: String) {
        context.dataStore.edit { preferences ->
            preferences[KEY_DEFAULT_LIVE_FORMAT] = format
        }
    }

    suspend fun saveDefaultVodFormat(format: String) {
        context.dataStore.edit { preferences ->
            preferences[KEY_DEFAULT_VOD_FORMAT] = format
        }
    }

    suspend fun saveCredentials(host: String, username: String, password: String) {
        context.dataStore.edit { preferences ->
            preferences[KEY_HOST] = host
            preferences[KEY_USERNAME] = username
            preferences[KEY_PASSWORD] = password
            preferences[KEY_IS_LOGGED_IN] = true
        }
    }

    suspend fun clearSession() {
        context.dataStore.edit { preferences ->
            preferences[KEY_HOST] = ""
            preferences[KEY_USERNAME] = ""
            preferences[KEY_PASSWORD] = ""
            preferences[KEY_PROXY_URL] = ""
            preferences[KEY_IS_LOGGED_IN] = false
        }
    }

    suspend fun saveProxyUrl(url: String) {
        context.dataStore.edit { preferences ->
            preferences[KEY_PROXY_URL] = url
        }
    }

    val favoriteLiveStreams: Flow<Set<String>> = context.dataStore.data.map { preferences ->
        deserializeSet(preferences[KEY_FAVORITES_LIVE])
    }

    val favoriteMovies: Flow<Set<String>> = context.dataStore.data.map { preferences ->
        deserializeSet(preferences[KEY_FAVORITES_MOVIES])
    }

    val favoriteSeries: Flow<Set<String>> = context.dataStore.data.map { preferences ->
        deserializeSet(preferences[KEY_FAVORITES_SERIES])
    }

    val favoriteLiveStreamsList: Flow<List<LiveStreamItem>> = context.dataStore.data.map { preferences ->
        deserializeLiveStreamList(preferences[KEY_FAVORITE_LIVE_ITEMS])
    }

    val favoriteMoviesList: Flow<List<MovieStreamItem>> = context.dataStore.data.map { preferences ->
        deserializeMovieList(preferences[KEY_FAVORITE_MOVIE_ITEMS])
    }

    val favoriteSeriesList: Flow<List<SeriesItem>> = context.dataStore.data.map { preferences ->
        deserializeSeriesList(preferences[KEY_FAVORITE_SERIES_ITEMS])
    }

    suspend fun toggleFavoriteLiveItem(item: LiveStreamItem) {
        context.dataStore.edit { preferences ->
            val currentList = deserializeLiveStreamList(preferences[KEY_FAVORITE_LIVE_ITEMS]).toMutableList()
            val existing = currentList.find { it.streamId == item.streamId }
            val idStr = item.streamId.toString()
            
            if (existing != null) {
                currentList.remove(existing)
            } else {
                currentList.add(item)
            }
            preferences[KEY_FAVORITE_LIVE_ITEMS] = serializeLiveStreamList(currentList)
            
            val currentSet = deserializeSet(preferences[KEY_FAVORITES_LIVE]).toMutableSet()
            if (currentSet.contains(idStr)) currentSet.remove(idStr) else currentSet.add(idStr)
            preferences[KEY_FAVORITES_LIVE] = serializeSet(currentSet)
        }
    }

    suspend fun toggleFavoriteMovieItem(item: MovieStreamItem) {
        context.dataStore.edit { preferences ->
            val currentList = deserializeMovieList(preferences[KEY_FAVORITE_MOVIE_ITEMS]).toMutableList()
            val existing = currentList.find { it.streamId == item.streamId }
            val idStr = item.streamId.toString()
            
            if (existing != null) {
                currentList.remove(existing)
            } else {
                currentList.add(item)
            }
            preferences[KEY_FAVORITE_MOVIE_ITEMS] = serializeMovieList(currentList)
            
            val currentSet = deserializeSet(preferences[KEY_FAVORITES_MOVIES]).toMutableSet()
            if (currentSet.contains(idStr)) currentSet.remove(idStr) else currentSet.add(idStr)
            preferences[KEY_FAVORITES_MOVIES] = serializeSet(currentSet)
        }
    }

    suspend fun toggleFavoriteSeriesItem(item: SeriesItem) {
        context.dataStore.edit { preferences ->
            val currentList = deserializeSeriesList(preferences[KEY_FAVORITE_SERIES_ITEMS]).toMutableList()
            val existing = currentList.find { it.seriesId == item.seriesId }
            val idStr = item.seriesId.toString()
            
            if (existing != null) {
                currentList.remove(existing)
            } else {
                currentList.add(item)
            }
            preferences[KEY_FAVORITE_SERIES_ITEMS] = serializeSeriesList(currentList)
            
            val currentSet = deserializeSet(preferences[KEY_FAVORITES_SERIES]).toMutableSet()
            if (currentSet.contains(idStr)) currentSet.remove(idStr) else currentSet.add(idStr)
            preferences[KEY_FAVORITES_SERIES] = serializeSet(currentSet)
        }
    }

    suspend fun toggleFavoriteLive(id: String) {
        // Fallback for ID toggling ONLY (constructs simple item if it doesn't exist)
        context.dataStore.edit { preferences ->
            val currentSet = deserializeSet(preferences[KEY_FAVORITES_LIVE]).toMutableSet()
            if (currentSet.contains(id)) {
                currentSet.remove(id)
                val currentList = deserializeLiveStreamList(preferences[KEY_FAVORITE_LIVE_ITEMS]).toMutableList()
                currentList.removeAll { it.streamId.toString() == id }
                preferences[KEY_FAVORITE_LIVE_ITEMS] = serializeLiveStreamList(currentList)
            } else {
                currentSet.add(id)
                val currentList = deserializeLiveStreamList(preferences[KEY_FAVORITE_LIVE_ITEMS]).toMutableList()
                currentList.add(LiveStreamItem(name = id, streamId = id.toIntOrNull() ?: 0, streamIcon = "", categoryId = ""))
                preferences[KEY_FAVORITE_LIVE_ITEMS] = serializeLiveStreamList(currentList)
            }
            preferences[KEY_FAVORITES_LIVE] = serializeSet(currentSet)
        }
    }

    suspend fun toggleFavoriteMovie(id: String) {
        context.dataStore.edit { preferences ->
            val currentSet = deserializeSet(preferences[KEY_FAVORITES_MOVIES]).toMutableSet()
            if (currentSet.contains(id)) {
                currentSet.remove(id)
                val currentList = deserializeMovieList(preferences[KEY_FAVORITE_MOVIE_ITEMS]).toMutableList()
                currentList.removeAll { it.streamId.toString() == id }
                preferences[KEY_FAVORITE_MOVIE_ITEMS] = serializeMovieList(currentList)
            } else {
                currentSet.add(id)
                val currentList = deserializeMovieList(preferences[KEY_FAVORITE_MOVIE_ITEMS]).toMutableList()
                currentList.add(MovieStreamItem(name = id, streamId = id.toIntOrNull() ?: 0, streamIcon = "", categoryId = ""))
                preferences[KEY_FAVORITE_MOVIE_ITEMS] = serializeMovieList(currentList)
            }
            preferences[KEY_FAVORITES_MOVIES] = serializeSet(currentSet)
        }
    }

    suspend fun toggleFavoriteSeries(id: String) {
        context.dataStore.edit { preferences ->
            val currentSet = deserializeSet(preferences[KEY_FAVORITES_SERIES]).toMutableSet()
            if (currentSet.contains(id)) {
                currentSet.remove(id)
                val currentList = deserializeSeriesList(preferences[KEY_FAVORITE_SERIES_ITEMS]).toMutableList()
                currentList.removeAll { it.seriesId.toString() == id }
                preferences[KEY_FAVORITE_SERIES_ITEMS] = serializeSeriesList(currentList)
            } else {
                currentSet.add(id)
                val currentList = deserializeSeriesList(preferences[KEY_FAVORITE_SERIES_ITEMS]).toMutableList()
                currentList.add(SeriesItem(name = id, seriesId = id.toIntOrNull() ?: 0, cover = "", categoryId = ""))
                preferences[KEY_FAVORITE_SERIES_ITEMS] = serializeSeriesList(currentList)
            }
            preferences[KEY_FAVORITES_SERIES] = serializeSet(currentSet)
        }
    }

    private fun serializeLiveStreamList(list: List<LiveStreamItem>): String {
        val array = JSONArray()
        list.forEach { item ->
            val obj = org.json.JSONObject().apply {
                put("num", item.num ?: 0)
                put("name", item.name)
                put("streamId", item.streamId)
                put("streamIcon", item.streamIcon ?: "")
                put("categoryId", item.categoryId ?: "")
            }
            array.put(obj)
        }
        return array.toString()
    }

    private fun deserializeLiveStreamList(json: String?): List<LiveStreamItem> {
        if (json.isNullOrEmpty()) return emptyList()
        val list = mutableListOf<LiveStreamItem>()
        try {
            val array = JSONArray(json)
            for (i in 0 until array.length()) {
                val obj = array.getJSONObject(i)
                list.add(
                    LiveStreamItem(
                        num = obj.optInt("num", 0),
                        name = obj.getString("name"),
                        streamId = obj.getInt("streamId"),
                        streamIcon = obj.optString("streamIcon", ""),
                        categoryId = obj.optString("categoryId", "")
                    )
                )
            }
        } catch (e: Exception) {
            e.printStackTrace()
        }
        return list
    }

    private fun serializeMovieList(list: List<MovieStreamItem>): String {
        val array = JSONArray()
        list.forEach { item ->
            val obj = org.json.JSONObject().apply {
                put("num", item.num ?: 0)
                put("name", item.name)
                put("streamId", item.streamId)
                put("streamIcon", item.streamIcon ?: "")
                put("categoryId", item.categoryId ?: "")
                put("containerExtension", item.containerExtension ?: "mp4")
            }
            array.put(obj)
        }
        return array.toString()
    }

    private fun deserializeMovieList(json: String?): List<MovieStreamItem> {
        if (json.isNullOrEmpty()) return emptyList()
        val list = mutableListOf<MovieStreamItem>()
        try {
            val array = JSONArray(json)
            for (i in 0 until array.length()) {
                val obj = array.getJSONObject(i)
                list.add(
                    MovieStreamItem(
                        num = obj.optInt("num", 0),
                        name = obj.getString("name"),
                        streamId = obj.getInt("streamId"),
                        streamIcon = obj.optString("streamIcon", ""),
                        categoryId = obj.optString("categoryId", ""),
                        containerExtension = obj.optString("containerExtension", "mp4")
                    )
                )
            }
        } catch (e: Exception) {
            e.printStackTrace()
        }
        return list
    }

    private fun serializeSeriesList(list: List<SeriesItem>): String {
        val array = JSONArray()
        list.forEach { item ->
            val obj = org.json.JSONObject().apply {
                put("num", item.num ?: 0)
                put("name", item.name)
                put("seriesId", item.seriesId)
                put("cover", item.cover ?: "")
                put("categoryId", item.categoryId ?: "")
            }
            array.put(obj)
        }
        return array.toString()
    }

    private fun deserializeSeriesList(json: String?): List<SeriesItem> {
        if (json.isNullOrEmpty()) return emptyList()
        val list = mutableListOf<SeriesItem>()
        try {
            val array = JSONArray(json)
            for (i in 0 until array.length()) {
                val obj = array.getJSONObject(i)
                list.add(
                    SeriesItem(
                        num = obj.optInt("num", 0),
                        name = obj.getString("name"),
                        seriesId = obj.getInt("seriesId"),
                        cover = obj.optString("cover", ""),
                        categoryId = obj.optString("categoryId", "")
                    )
                )
            }
        } catch (e: Exception) {
            e.printStackTrace()
        }
        return list
    }

    private fun serializeSet(set: Set<String>): String {
        val array = JSONArray()
        set.forEach { array.put(it) }
        return array.toString()
    }

    private fun deserializeSet(json: String?): Set<String> {
        if (json.isNullOrEmpty()) return emptySet()
        val set = mutableSetOf<String>()
        try {
            val array = JSONArray(json)
            for (i in 0 until array.length()) {
                set.add(array.getString(i))
            }
        } catch (e: Exception) {
            e.printStackTrace()
        }
        return set
    }
}
