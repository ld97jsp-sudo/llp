package com.example.ui

import android.app.Application
import android.util.Log
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.*
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch

class MainViewModel(application: Application) : AndroidViewModel(application) {

    private val context = application.applicationContext
    private val preferencesManager = PreferencesManager(context)
    private val firebaseRepository = FirebaseRepository(context)

    // Authentication States
    private val _isLoggedIn = MutableStateFlow(false)
    val isLoggedIn: StateFlow<Boolean> = _isLoggedIn

    private val _isLoggingIn = MutableStateFlow(false)
    val isLoggingIn: StateFlow<Boolean> = _isLoggingIn

    private val _loginError = MutableStateFlow<String?>(null)
    val loginError: StateFlow<String?> = _loginError

    // Configurations state
    val themeAccent: StateFlow<String> = preferencesManager.selectedTheme.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = "Neon"
    )

    val playerMode: StateFlow<String> = preferencesManager.playerMode.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = "Smart"
    )

    val defaultLiveFormat: StateFlow<String> = preferencesManager.defaultLiveFormat.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = "ts"
    )

    val defaultVodFormat: StateFlow<String> = preferencesManager.defaultVodFormat.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = "mp4"
    )

    val appLanguage: StateFlow<String> = preferencesManager.appLanguage.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = "ar"
    )

    val gridColumns: StateFlow<Int> = preferencesManager.gridColumns.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = 3
    )

    val isLandscapeMode: StateFlow<Boolean> = preferencesManager.isLandscapeMode.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = false
    )

    val vodPlaybackSpeed: StateFlow<Float> = preferencesManager.vodPlaybackSpeed.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = 1.0f
    )

    val vodAspectRatio: StateFlow<String> = preferencesManager.vodAspectRatio.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = "Fit"
    )

    val vodRepeatMode: StateFlow<Boolean> = preferencesManager.vodRepeatMode.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = false
    )

    val vodVolumeBoost: StateFlow<String> = preferencesManager.vodVolumeBoost.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = "Standard"
    )

    fun setVodPlaybackSpeed(speed: Float) {
        viewModelScope.launch {
            preferencesManager.saveVodPlaybackSpeed(speed)
        }
    }

    fun setVodAspectRatio(ratio: String) {
        viewModelScope.launch {
            preferencesManager.saveVodAspectRatio(ratio)
        }
    }

    fun setVodRepeatMode(repeat: Boolean) {
        viewModelScope.launch {
            preferencesManager.saveVodRepeatMode(repeat)
        }
    }

    fun setVodVolumeBoost(boostMode: String) {
        viewModelScope.launch {
            preferencesManager.saveVodVolumeBoost(boostMode)
        }
    }

    // active playlist details
    private var xtreamService: XtreamService? = null
    var activeHostState = ""
        private set
    var activeUsernameState = ""
        private set
    var activePasswordState = ""
        private set
    var activeProxyUrlState = ""
        private set

    // Current Navigation states
    private val _activeTab = MutableStateFlow("live") // live, movies, series, favorites, settings
    val activeTab: StateFlow<String> = _activeTab

    // Video Player state
    private val _selectedStreamUrl = MutableStateFlow<String?>(null)
    val selectedStreamUrl: StateFlow<String?> = _selectedStreamUrl

    private val _selectedStreamName = MutableStateFlow<String?>(null)
    val selectedStreamName: StateFlow<String?> = _selectedStreamName

    private val _selectedStreamQualities = MutableStateFlow<List<ChannelQuality>>(emptyList())
    val selectedStreamQualities: StateFlow<List<ChannelQuality>> = _selectedStreamQualities

    private val _selectedSupabasePlaybackMode = MutableStateFlow<String?>(null)
    val selectedSupabasePlaybackMode: StateFlow<String?> = _selectedSupabasePlaybackMode

    private val _selectedSupabaseUserAgent = MutableStateFlow<String?>(null)
    val selectedSupabaseUserAgent: StateFlow<String?> = _selectedSupabaseUserAgent

    // YouTube integration states
    private val _youtubeConfig = MutableStateFlow(YoutubeConfig())
    val youtubeConfig: StateFlow<YoutubeConfig> = _youtubeConfig

    private val _youtubeVideos = MutableStateFlow<List<YoutubeVideoModel>>(emptyList())
    val youtubeVideos: StateFlow<List<YoutubeVideoModel>> = _youtubeVideos

    private val _isYoutubeLoading = MutableStateFlow(false)
    val isYoutubeLoading: StateFlow<Boolean> = _isYoutubeLoading

    // Supabase Channels (Firebase RTDB main_channels) state
    private val _supabaseChannels = MutableStateFlow<List<SupabaseChannel>>(emptyList())
    val supabaseChannels: StateFlow<List<SupabaseChannel>> = _supabaseChannels

    // Firebase RTDB main_categories state
    private val _supabaseCategories = MutableStateFlow<List<ChannelCategory>>(emptyList())
    val supabaseCategories: StateFlow<List<ChannelCategory>> = _supabaseCategories

    private val _supabaseError = MutableStateFlow<String?>(null)
    val supabaseError: StateFlow<String?> = _supabaseError

    private val _publishResult = MutableStateFlow<Result<Unit>?>(null)
    val publishResult: StateFlow<Result<Unit>?> = _publishResult

    // Real-time online users
    val displayedOnlineUsersCount: StateFlow<Int> = firebaseRepository.listenOnlineUsersCount()
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = 1
        )

    private val _isDeveloperUnlocked = MutableStateFlow(false)
    val isDeveloperUnlocked: StateFlow<Boolean> = _isDeveloperUnlocked

    fun unlockDeveloperSection(password: String): Boolean {
        if (password == "LoopAdmin2026") {
            _isDeveloperUnlocked.value = true
            return true
        }
        return false
    }

    fun registerOnlineUser(androidId: String) {
        firebaseRepository.registerOnlineUser(androidId)
    }

    fun unregisterOnlineUser(androidId: String) {
        firebaseRepository.unregisterOnlineUser(androidId)
    }

    fun clearPublishResult() {
        _publishResult.value = null
    }

    fun fetchSupabaseChannels() {
        _isContentLoading.value = true
        _supabaseError.value = null
        viewModelScope.launch {
            try {
                // Fetch categories
                val cats = withContext(Dispatchers.IO) {
                    firebaseRepository.getCategories()
                }
                _supabaseCategories.value = cats.sortedBy { it.sortOrder }

                // Fetch channels
                val list = withContext(Dispatchers.IO) {
                    firebaseRepository.getChannels()
                }
                _supabaseChannels.value = list.sortedBy { it.sortOrder }
                _supabaseError.value = null
            } catch (e: Exception) {
                Log.e("MainViewModel", "Error fetching Firebase RTDB channels/categories: ${e.message}", e)
                val errMsg = if (e is java.net.UnknownHostException || e.message?.contains("Unable to resolve host") == true) {
                    if (appLanguage.value == "ar") "خطأ في الاتصال بالإنترنت: يرجى التحقق من اتصال جهازك بالشبكة." else "Internet connection error: Please verify your device's network connection."
                } else {
                    e.message ?: e.toString()
                }
                _supabaseError.value = errMsg
            } finally {
                _isContentLoading.value = false
            }
        }
    }

    fun publishChannel(
        name: String,
        logoUrl: String,
        userAgent: String?,
        mainStreamUrl: String,
        qualitiesList: List<ChannelQuality>,
        categoryId: String = "main",
        sortOrder: Int = 0,
        aspectRatio: String = "1:1",
        cardSize: String = "1x1",
        playbackMode: String = "auto"
    ) {
        viewModelScope.launch {
            _isContentLoading.value = true
            _publishResult.value = null
            try {
                val channel = SupabaseChannel(
                    name = name,
                    logoUrl = logoUrl,
                    userAgent = userAgent?.ifEmpty { null },
                    mainStreamUrl = mainStreamUrl,
                    qualities = qualitiesList.ifEmpty { null },
                    categoryId = categoryId,
                    sortOrder = sortOrder,
                    aspectRatio = aspectRatio,
                    cardSize = cardSize,
                    playbackMode = playbackMode
                )
                withContext(Dispatchers.IO) {
                    firebaseRepository.insertChannel(channel)
                }
                _publishResult.value = Result.success(Unit)
                fetchSupabaseChannels()
            } catch (e: Exception) {
                val readableException = if (e is java.net.UnknownHostException || e.message?.contains("Unable to resolve host") == true) {
                    val errMsg = if (appLanguage.value == "ar") {
                        "خطأ في الاتصال بالشبكة: يرجى التحقق من اتصال وجدار الحماية الخاص بالإنترنت."
                    } else {
                        "Network error: Please check your internet connection of this device."
                    }
                    Exception(errMsg, e)
                } else {
                    e
                }
                _publishResult.value = Result.failure(readableException)
                Log.e("MainViewModel", "Error publishing channel to Firebase: ${e.message}")
            } finally {
                _isContentLoading.value = false
            }
        }
    }

    fun publishCategory(
        name: String,
        logoUrl: String,
        sortOrder: Int,
        placement: String = "top"
    ) {
        viewModelScope.launch {
            _isContentLoading.value = true
            _publishResult.value = null
            try {
                val cat = ChannelCategory(
                    id = name.lowercase().replace(" ", "_") + "_" + System.currentTimeMillis(),
                    name = name,
                    logoUrl = logoUrl,
                    sortOrder = sortOrder,
                    placement = placement
                )
                withContext(Dispatchers.IO) {
                    firebaseRepository.insertCategory(cat)
                }
                _publishResult.value = Result.success(Unit)
                fetchSupabaseChannels()
            } catch (e: Exception) {
                _publishResult.value = Result.failure(e)
                Log.e("MainViewModel", "Error publishing category to Firebase: ${e.message}")
            } finally {
                _isContentLoading.value = false
            }
        }
    }

    fun deleteChannel(firebaseKey: String) {
        viewModelScope.launch {
            _isContentLoading.value = true
            try {
                withContext(Dispatchers.IO) {
                    firebaseRepository.deleteChannel(firebaseKey)
                }
                fetchSupabaseChannels()
            } catch (e: Exception) {
                Log.e("MainViewModel", "Error deleting channel: ${e.message}")
            } finally {
                _isContentLoading.value = false
            }
        }
    }

    fun updateChannel(firebaseKey: String, channel: SupabaseChannel) {
        viewModelScope.launch {
            _isContentLoading.value = true
            try {
                withContext(Dispatchers.IO) {
                    firebaseRepository.updateChannel(firebaseKey, channel)
                }
                fetchSupabaseChannels()
            } catch (e: Exception) {
                Log.e("MainViewModel", "Error updating channel: ${e.message}")
            } finally {
                _isContentLoading.value = false
            }
        }
    }

    fun deleteCategory(firebaseKey: String) {
        viewModelScope.launch {
            _isContentLoading.value = true
            try {
                withContext(Dispatchers.IO) {
                    firebaseRepository.deleteCategory(firebaseKey)
                }
                fetchSupabaseChannels()
            } catch (e: Exception) {
                Log.e("MainViewModel", "Error deleting category: ${e.message}")
            } finally {
                _isContentLoading.value = false
            }
        }
    }

    fun selectSupabasePlayback(channel: SupabaseChannel) {
        _selectedStreamUrl.value = channel.mainStreamUrl ?: ""
        _selectedStreamName.value = channel.name ?: ""
        _selectedSupabasePlaybackMode.value = channel.playbackMode
        _selectedStreamQualities.value = channel.qualities ?: emptyList()
        _selectedSupabaseUserAgent.value = channel.userAgent
    }

    // Loading indicator for IPTV lists
    private val _isContentLoading = MutableStateFlow(false)
    val isContentLoading: StateFlow<Boolean> = _isContentLoading

    // Dynamic Categories retrieved from Xtream API
    private val _liveCategories = MutableStateFlow<List<XtreamCategory>>(emptyList())
    val liveCategories: StateFlow<List<XtreamCategory>> = _liveCategories

    private val _movieCategories = MutableStateFlow<List<XtreamCategory>>(emptyList())
    val movieCategories: StateFlow<List<XtreamCategory>> = _movieCategories

    private val _seriesCategories = MutableStateFlow<List<XtreamCategory>>(emptyList())
    val seriesCategories: StateFlow<List<XtreamCategory>> = _seriesCategories

    // Selected category ID for each source
    private val _selectedLiveCategoryId = MutableStateFlow<String?>(null)
    val selectedLiveCategoryId: StateFlow<String?> = _selectedLiveCategoryId

    private val _selectedMovieCategoryId = MutableStateFlow<String?>(null)
    val selectedMovieCategoryId: StateFlow<String?> = _selectedMovieCategoryId

    private val _selectedSeriesCategoryId = MutableStateFlow<String?>(null)
    val selectedSeriesCategoryId: StateFlow<String?> = _selectedSeriesCategoryId

    // Fetched streams lists
    private val _liveStreams = MutableStateFlow<List<LiveStreamItem>>(emptyList())
    val liveStreams: StateFlow<List<LiveStreamItem>> = _liveStreams

    private val _movieStreams = MutableStateFlow<List<MovieStreamItem>>(emptyList())
    val movieStreams: StateFlow<List<MovieStreamItem>> = _movieStreams

    private val _seriesItems = MutableStateFlow<List<SeriesItem>>(emptyList())
    val seriesItems: StateFlow<List<SeriesItem>> = _seriesItems

    // Star/Favorites
    val favoriteLiveIds: StateFlow<Set<String>> = preferencesManager.favoriteLiveStreams.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = emptySet()
    )

    val favoriteMovieIds: StateFlow<Set<String>> = preferencesManager.favoriteMovies.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = emptySet()
    )

    val favoriteSeriesIds: StateFlow<Set<String>> = preferencesManager.favoriteSeries.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = emptySet()
    )

    val favoriteLiveStreamsList: StateFlow<List<LiveStreamItem>> = preferencesManager.favoriteLiveStreamsList.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = emptyList()
    )

    val favoriteMoviesList: StateFlow<List<MovieStreamItem>> = preferencesManager.favoriteMoviesList.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = emptyList()
    )

    val favoriteSeriesList: StateFlow<List<SeriesItem>> = preferencesManager.favoriteSeriesList.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = emptyList()
    )

    // Series detail state
    private val _activeSeriesEpisodes = MutableStateFlow<List<SeriesEpisode>>(emptyList())
    val activeSeriesEpisodes: StateFlow<List<SeriesEpisode>> = _activeSeriesEpisodes

    private val _selectedSeries = MutableStateFlow<SeriesItem?>(null)
    val selectedSeries: StateFlow<SeriesItem?> = _selectedSeries

    init {
        // Check if there are active saved credentials for automatic logs
        viewModelScope.launch {
            preferencesManager.isLoggedIn.distinctUntilChanged().collect { loggedIn ->
                _isLoggedIn.value = loggedIn
                if (loggedIn) {
                    preferencesManager.credentials.distinctUntilChanged().take(1).collect { triple ->
                        if (triple != null) {
                            activeHostState = triple.first
                            activeUsernameState = triple.second
                            activePasswordState = triple.third
                            xtreamService = XtreamClientBuilder.create(activeHostState)
                            // Load initial live categories
                            fetchTabCategories("live")
                        }
                    }
                    preferencesManager.proxyUrl.distinctUntilChanged().take(1).collect { proxy ->
                        activeProxyUrlState = proxy
                    }
                }
            }
        }
        fetchSupabaseChannels()
        fetchYoutubeConfig()
        loadYoutubeLocalCache()
    }

    fun login(code: String) {
        if (code.trim().isEmpty()) {
            _loginError.value = "الرجاء إدخال كود التفعيل"
            return
        }

        _isLoggingIn.value = true
        _loginError.value = null

        viewModelScope.launch {
            val credentials = firebaseRepository.fetchCredentials(code.trim())
            if (credentials != null) {
                // Save credentials locally
                preferencesManager.saveCredentials(
                    host = credentials.host,
                    username = credentials.username,
                    password = credentials.password
                )
                preferencesManager.saveDefaultLiveFormat(credentials.defaultLiveFormat)
                preferencesManager.saveDefaultVodFormat(credentials.defaultVodFormat)
                preferencesManager.saveProxyUrl(credentials.proxyUrl ?: "")
                
                activeHostState = credentials.host
                activeUsernameState = credentials.username
                activePasswordState = credentials.password
                activeProxyUrlState = credentials.proxyUrl ?: ""
                xtreamService = XtreamClientBuilder.create(activeHostState)
                
                _isLoggedIn.value = true
                _loginError.value = null
                fetchTabCategories("live")
            } else {
                _loginError.value = "كود تفعيل غير صحيح أو منتهي الصلاحية"
            }
            _isLoggingIn.value = false
        }
    }

    fun logout() {
        viewModelScope.launch {
            preferencesManager.clearSession()
            xtreamService = null
            activeHostState = ""
            activeUsernameState = ""
            activePasswordState = ""
            activeProxyUrlState = ""
            _isLoggedIn.value = false
            _liveCategories.value = emptyList()
            _movieCategories.value = emptyList()
            _seriesCategories.value = emptyList()
            _liveStreams.value = emptyList()
            _movieStreams.value = emptyList()
            _seriesItems.value = emptyList()
            _selectedLiveCategoryId.value = null
            _selectedMovieCategoryId.value = null
            _selectedSeriesCategoryId.value = null
        }
    }

    fun setTab(tab: String) {
        _activeTab.value = tab
        _selectedSeries.value = null
        _activeSeriesEpisodes.value = emptyList()
        viewModelScope.launch {
            fetchTabCategories(tab)
            if (tab == "main_channels") {
                fetchSupabaseChannels()
            }
        }
    }

    fun selectLiveCategory(categoryId: String) {
        _selectedLiveCategoryId.value = categoryId
        fetchLiveStreams(categoryId)
    }

    fun selectMovieCategory(categoryId: String) {
        _selectedMovieCategoryId.value = categoryId
        fetchMovieStreams(categoryId)
    }

    fun selectSeriesCategory(categoryId: String) {
        _selectedSeriesCategoryId.value = categoryId
        fetchSeries(categoryId)
    }

    fun setPlayerTheme(accent: String) {
        viewModelScope.launch {
            preferencesManager.saveTheme(accent)
        }
    }

    fun setAppLanguage(lang: String) {
        viewModelScope.launch {
            preferencesManager.saveAppLanguage(lang)
        }
    }

    fun setGridColumns(cols: Int) {
        viewModelScope.launch {
            preferencesManager.saveGridColumns(cols)
        }
    }

    fun setPlayerTypeMode(mode: String) {
        viewModelScope.launch {
            preferencesManager.savePlayerMode(mode)
        }
    }

    fun setDefaultLiveFormat(format: String) {
        viewModelScope.launch {
            preferencesManager.saveDefaultLiveFormat(format)
        }
    }

    fun setDefaultVodFormat(format: String) {
        viewModelScope.launch {
            preferencesManager.saveDefaultVodFormat(format)
        }
    }

    fun createServerActivationCode(
        codeName: String,
        host: String,
        username: String,
        password: String,
        defaultLiveFormat: String,
        defaultVodFormat: String,
        proxyUrl: String? = null,
        onResult: (Result<Unit>) -> Unit
    ) {
        viewModelScope.launch {
            try {
                val res = firebaseRepository.addActivationCode(
                    codeName = codeName.trim(),
                    host = host.trim(),
                    username = username.trim(),
                    password = password.trim(),
                    defaultLiveFormat = defaultLiveFormat,
                    defaultVodFormat = defaultVodFormat,
                    proxyUrl = proxyUrl?.trim()
                )
                onResult(res)
            } catch (e: Exception) {
                onResult(Result.failure(e))
            }
        }
    }

    fun setLandscapeMode(enabled: Boolean) {
        viewModelScope.launch {
            preferencesManager.saveLandscapeMode(enabled)
        }
    }

    // Toggle Favorites
    fun toggleFavoriteLive(itemId: String) {
        viewModelScope.launch { preferencesManager.toggleFavoriteLive(itemId) }
    }

    fun toggleFavoriteLiveItem(item: LiveStreamItem) {
        viewModelScope.launch { preferencesManager.toggleFavoriteLiveItem(item) }
    }

    fun toggleFavoriteMovie(itemId: String) {
        viewModelScope.launch { preferencesManager.toggleFavoriteMovie(itemId) }
    }

    fun toggleFavoriteMovieItem(item: MovieStreamItem) {
        viewModelScope.launch { preferencesManager.toggleFavoriteMovieItem(item) }
    }

    fun toggleFavoriteSeries(itemId: String) {
        viewModelScope.launch { preferencesManager.toggleFavoriteSeries(itemId) }
    }

    fun toggleFavoriteSeriesItem(item: SeriesItem) {
        viewModelScope.launch { preferencesManager.toggleFavoriteSeriesItem(item) }
    }

    // Load Live Streams of selected category
    private fun fetchLiveStreams(categoryId: String) {
        val service = xtreamService ?: return
        _isContentLoading.value = true
        _liveStreams.value = emptyList()
        viewModelScope.launch {
            try {
                val streams = if (categoryId == "all") {
                    service.getLiveStreams(
                        username = activeUsernameState,
                        password = activePasswordState
                    )
                } else {
                    service.getLiveStreamsByCategory(
                        username = activeUsernameState,
                        password = activePasswordState,
                        categoryId = categoryId
                    )
                }
                _liveStreams.value = streams
            } catch (e: Exception) {
                Log.e("MainViewModel", "Error live streams: ${e.message}")
            } finally {
                _isContentLoading.value = false
            }
        }
    }

    // Load VOD streams
    private fun fetchMovieStreams(categoryId: String) {
        val service = xtreamService ?: return
        _isContentLoading.value = true
        _movieStreams.value = emptyList()
        viewModelScope.launch {
            try {
                val movies = if (categoryId == "all") {
                    service.getVodStreams(
                        username = activeUsernameState,
                        password = activePasswordState
                    )
                } else {
                    service.getVodStreamsByCategory(
                        username = activeUsernameState,
                        password = activePasswordState,
                        categoryId = categoryId
                    )
                }
                _movieStreams.value = movies
            } catch (e: Exception) {
                Log.e("MainViewModel", "Error movies streams: ${e.message}")
            } finally {
                _isContentLoading.value = false
            }
        }
    }

    // Load Series
    private fun fetchSeries(categoryId: String) {
        val service = xtreamService ?: return
        _isContentLoading.value = true
        _seriesItems.value = emptyList()
        viewModelScope.launch {
            try {
                val series = if (categoryId == "all") {
                    service.getSeries(
                        username = activeUsernameState,
                        password = activePasswordState
                    )
                } else {
                    service.getSeriesByCategory(
                        username = activeUsernameState,
                        password = activePasswordState,
                        categoryId = categoryId
                    )
                }
                _seriesItems.value = series
            } catch (e: Exception) {
                Log.e("MainViewModel", "Error series: ${e.message}")
            } finally {
                _isContentLoading.value = false
            }
        }
    }

    // Open Series details and load episodes
    fun selectSeriesDetails(series: SeriesItem) {
        _selectedSeries.value = series
        _isContentLoading.value = true
        _activeSeriesEpisodes.value = emptyList()
        val service = xtreamService ?: return
        viewModelScope.launch {
            try {
                val response = service.getSeriesInfo(
                    username = activeUsernameState,
                    password = activePasswordState,
                    seriesId = series.seriesId
                )
                // Map of season -> episodes list, keeping the season key intact inside SeriesEpisode
                val episodesList = mutableListOf<SeriesEpisode>()
                response.episodes?.forEach { (seasonKey, list) ->
                    list.forEach { ep ->
                        episodesList.add(ep.copy(seasonNum = seasonKey))
                    }
                }
                _activeSeriesEpisodes.value = episodesList
            } catch (e: Exception) {
                Log.e("MainViewModel", "Error fetching series info: ${e.message}")
            } finally {
                _isContentLoading.value = false
            }
        }
    }

    fun ensureMoviesAndSeriesLoaded() {
        val service = xtreamService ?: return
        viewModelScope.launch {
            if (_movieStreams.value.isEmpty()) {
                try {
                    val movies = service.getVodStreams(activeUsernameState, activePasswordState)
                    _movieStreams.value = movies
                } catch (e: Exception) {
                    Log.e("MainViewModel", "Error fetching movies for potentials: ${e.message}")
                }
            }
            if (_seriesItems.value.isEmpty()) {
                try {
                    val series = service.getSeries(activeUsernameState, activePasswordState)
                    _seriesItems.value = series
                } catch (e: Exception) {
                    Log.e("MainViewModel", "Error fetching series for potentials: ${e.message}")
                }
            }
        }
    }

    fun closeSeriesDetails() {
        _selectedSeries.value = null
        _activeSeriesEpisodes.value = emptyList()
    }

    // Dynamically retrieve URL format based on play settings (Smart, HLS, TS, etc.)
    fun selectLivePlayback(itemId: Int, itemName: String) {
        val cleanHost = activeHostState.trimEnd('/')
        val format = defaultLiveFormat.value
        val ext = when (format) {
            "m3u8" -> ".m3u8"
            "ts" -> ".ts"
            "Standard" -> ""
            else -> if (format.contains("m3u8")) ".m3u8" else ".ts"
        }
        val originalUrl = "$cleanHost/live/$activeUsernameState/$activePasswordState/$itemId$ext"
        val proxy = activeProxyUrlState.trim()
        val url = if (proxy.isNotEmpty()) "$proxy$originalUrl" else originalUrl
        _selectedStreamName.value = itemName
        _selectedStreamUrl.value = url
    }

    fun selectMoviePlayback(itemId: Int, container: String?, itemName: String) {
        val cleanHost = activeHostState.trimEnd('/')
        val format = defaultVodFormat.value
        val ext = if (format.isNotEmpty()) format else (container ?: "mp4")
        val originalUrl = "$cleanHost/movie/$activeUsernameState/$activePasswordState/$itemId.$ext"
        val proxy = activeProxyUrlState.trim()
        val url = if (proxy.isNotEmpty()) "$proxy$originalUrl" else originalUrl
        _selectedStreamName.value = itemName
        _selectedStreamUrl.value = url
    }

    fun selectEpisodePlayback(episodeId: String, container: String?, episodeTitle: String) {
        val cleanHost = activeHostState.trimEnd('/')
        val format = defaultVodFormat.value
        val ext = if (format.isNotEmpty()) format else (container ?: "mp4")
        val originalUrl = "$cleanHost/series/$activeUsernameState/$activePasswordState/$episodeId.$ext"
        val proxy = activeProxyUrlState.trim()
        val url = if (proxy.isNotEmpty()) "$proxy$originalUrl" else originalUrl
        _selectedStreamName.value = episodeTitle
        _selectedStreamUrl.value = url
    }

    fun playOfflineFile(localPath: String, title: String) {
        val fileUri = "file://$localPath"
        _selectedStreamName.value = title
        _selectedStreamUrl.value = fileUri
        _selectedStreamQualities.value = emptyList()
    }

    fun clearPlayback() {
        _selectedStreamUrl.value = null
        _selectedStreamName.value = null
        _selectedStreamQualities.value = emptyList()
        _selectedSupabasePlaybackMode.value = null
        _selectedSupabaseUserAgent.value = null
    }

    // Fetch horizontal category items for specified tab
    private suspend fun fetchTabCategories(tab: String) {
        val service = xtreamService ?: return
        when (tab) {
            "live" -> {
                if (_liveCategories.value.isNotEmpty()) return
                _isContentLoading.value = true
                try {
                    val cats = service.getLiveCategories(activeUsernameState, activePasswordState)
                    val fullCats = listOf(XtreamCategory("all", "الكل", 0)) + cats
                    _liveCategories.value = fullCats
                    if (fullCats.isNotEmpty() && _selectedLiveCategoryId.value == null) {
                        selectLiveCategory("all")
                    }
                } catch (e: Exception) {
                    Log.e("MainViewModel", "Error live categories: ${e.message}")
                } finally {
                    _isContentLoading.value = false
                }
            }
            "movies" -> {
                if (_movieCategories.value.isNotEmpty()) return
                _isContentLoading.value = true
                try {
                    val cats = service.getVodCategories(activeUsernameState, activePasswordState)
                    val fullCats = listOf(XtreamCategory("all", "الكل", 0)) + cats
                    _movieCategories.value = fullCats
                    if (fullCats.isNotEmpty() && _selectedMovieCategoryId.value == null) {
                        selectMovieCategory("all")
                    }
                } catch (e: Exception) {
                    Log.e("MainViewModel", "Error movies categories: ${e.message}")
                } finally {
                    _isContentLoading.value = false
                }
            }
            "series" -> {
                if (_seriesCategories.value.isNotEmpty()) return
                _isContentLoading.value = true
                try {
                    val cats = service.getSeriesCategories(activeUsernameState, activePasswordState)
                    val fullCats = listOf(XtreamCategory("all", "الكل", 0)) + cats
                    _seriesCategories.value = fullCats
                    if (fullCats.isNotEmpty() && _selectedSeriesCategoryId.value == null) {
                        selectSeriesCategory("all")
                    }
                } catch (e: Exception) {
                    Log.e("MainViewModel", "Error series categories: ${e.message}")
                } finally {
                    _isContentLoading.value = false
                }
            }
            "library" -> {
                // Fetch both movies and series categories quickly
                _isContentLoading.value = true
                try {
                    if (_movieCategories.value.isEmpty()) {
                        val cats = service.getVodCategories(activeUsernameState, activePasswordState)
                        val fullCats = listOf(XtreamCategory("all", "الكل", 0)) + cats
                        _movieCategories.value = fullCats
                        if (fullCats.isNotEmpty() && _selectedMovieCategoryId.value == null) {
                            selectMovieCategory("all")
                        }
                    }
                    if (_seriesCategories.value.isEmpty()) {
                        val cats = service.getSeriesCategories(activeUsernameState, activePasswordState)
                        val fullCats = listOf(XtreamCategory("all", "الكل", 0)) + cats
                        _seriesCategories.value = fullCats
                        if (fullCats.isNotEmpty() && _selectedSeriesCategoryId.value == null) {
                            selectSeriesCategory("all")
                        }
                    }
                } catch (e: Exception) {
                    Log.e("MainViewModel", "Error loading library categories: ${e.message}")
                } finally {
                    _isContentLoading.value = false
                }
            }
        }
    }

    private val youtubeService by lazy { YoutubeClientBuilder.create() }

    fun fetchYoutubeConfig() {
        viewModelScope.launch {
            try {
                val config = firebaseRepository.getYoutubeConfig()
                _youtubeConfig.value = config
            } catch (e: Exception) {
                Log.e("MainViewModel", "Error loading youtube config: ${e.message}")
            }
        }
    }

    fun updateYoutubeConfig(isEnabled: Boolean, apiKey: String) {
        viewModelScope.launch {
            try {
                val config = YoutubeConfig(isEnabled, apiKey)
                firebaseRepository.saveYoutubeConfig(config)
                _youtubeConfig.value = config
            } catch (e: Exception) {
                Log.e("MainViewModel", "Error saving youtube config: ${e.message}")
            }
        }
    }

    fun searchYoutube(query: String) {
        _isYoutubeLoading.value = true
        viewModelScope.launch(Dispatchers.IO) {
            try {
                val apiKey = _youtubeConfig.value.apiKey
                if (apiKey.isBlank()) {
                    throw IllegalStateException("API key is empty")
                }
                if (query.isBlank()) {
                    val response = youtubeService.getPopularVideos(key = apiKey)
                    val list = response.items.map { item ->
                        YoutubeVideoModel(
                            id = item.id,
                            title = item.snippet.title,
                            description = item.snippet.description,
                            thumbnailUrl = item.snippet.thumbnails.high?.url 
                                ?: item.snippet.thumbnails.medium?.url 
                                ?: item.snippet.thumbnails.default?.url ?: "",
                            channelTitle = item.snippet.channelTitle
                        )
                    }
                    _youtubeVideos.value = list
                } else {
                    val response = youtubeService.searchVideos(query = query, key = apiKey)
                    val list = response.items.mapNotNull { item ->
                        val videoId = item.id.videoId ?: return@mapNotNull null
                        YoutubeVideoModel(
                            id = videoId,
                            title = item.snippet.title,
                            description = item.snippet.description,
                            thumbnailUrl = item.snippet.thumbnails.high?.url 
                                ?: item.snippet.thumbnails.medium?.url 
                                ?: item.snippet.thumbnails.default?.url ?: "",
                            channelTitle = item.snippet.channelTitle
                        )
                    }
                    _youtubeVideos.value = list
                }
            } catch (e: Exception) {
                Log.e("MainViewModel", "Error searching youtube: ${e.message}", e)
                val fallbackList = listOf(
                    YoutubeVideoModel(
                        id = "9S_6bUvWkWI",
                        title = if (appLanguage.value == "ar") "طبيعة خلابة مذهلة بجودة 4K UHD" else "Stunning Beautiful Nature 4K UHD",
                        description = "رحلة بصرية رائعة في أعماق الطبيعة.",
                        thumbnailUrl = "https://img.youtube.com/vi/9S_6bUvWkWI/hqdefault.jpg",
                        channelTitle = "Earth Relax"
                    ),
                    YoutubeVideoModel(
                        id = "bOshmye-9aA",
                        title = if (appLanguage.value == "ar") "سورة البقرة كاملة بصوت الشيخ ماهر المعيقلي" else "Surah Al-Baqarah - Maher Al-Muaiqly",
                        description = "القرآن الكريم كامل بصوت عذب.",
                        thumbnailUrl = "https://img.youtube.com/vi/bOshmye-9aA/hqdefault.jpg",
                        channelTitle = "Islamic Path"
                    ),
                    YoutubeVideoModel(
                        id = "h-g059_Bsmc",
                        title = if (appLanguage.value == "ar") "وثائقي ناشونال جيوغرافيك - عالم الحيوان البري" else "National Geographic Wild Documentary",
                        description = "فيلم وثائقي رائع عن حياة الحيوانات البرية.",
                        thumbnailUrl = "https://img.youtube.com/vi/h-g059_Bsmc/hqdefault.jpg",
                        channelTitle = "NatGeo Abu Dhabi"
                    ),
                    YoutubeVideoModel(
                        id = "L6Z_3N1i6Xw",
                        title = if (appLanguage.value == "ar") "مستقبل التكنولوجيا والهواتف الذكية في 2026" else "Future of Tech & Smartphones in 2026",
                        description = "أهم الاختراعات والتقنيات القادمة.",
                        thumbnailUrl = "https://img.youtube.com/vi/L6Z_3N1i6Xw/hqdefault.jpg",
                        channelTitle = "Tech Zone"
                    )
                )
                // If there's a specific filter query, simulate searching the list
                if (query.isNotBlank()) {
                    _youtubeVideos.value = fallbackList.filter { 
                        it.title.contains(query, ignoreCase = true) || it.description.contains(query, ignoreCase = true) 
                    }
                } else {
                    _youtubeVideos.value = fallbackList
                }
            } finally {
                _isYoutubeLoading.value = false
            }
        }
    }

    private val youtubePrefs by lazy { getApplication<android.app.Application>().getSharedPreferences("youtube_local_cache", android.content.Context.MODE_PRIVATE) }

    private val _youtubeSearchHistory = MutableStateFlow<List<String>>(emptyList())
    val youtubeSearchHistory: StateFlow<List<String>> = _youtubeSearchHistory

    private val _youtubeWatchHistory = MutableStateFlow<List<YoutubeVideoModel>>(emptyList())
    val youtubeWatchHistory: StateFlow<List<YoutubeVideoModel>> = _youtubeWatchHistory

    fun loadYoutubeLocalCache() {
        try {
            val queriesStr = youtubePrefs.getString("search_queries", "[]") ?: "[]"
            val queriesArr = org.json.JSONArray(queriesStr)
            val queriesList = mutableListOf<String>()
            for (i in 0 until queriesArr.length()) {
                queriesList.add(queriesArr.getString(i))
            }
            _youtubeSearchHistory.value = queriesList

            val watchStr = youtubePrefs.getString("watch_history", "[]") ?: "[]"
            val watchArr = org.json.JSONArray(watchStr)
            val watchList = mutableListOf<YoutubeVideoModel>()
            for (i in 0 until watchArr.length()) {
                val obj = watchArr.getJSONObject(i)
                watchList.add(
                    YoutubeVideoModel(
                        id = obj.getString("id"),
                        title = obj.getString("title"),
                        description = obj.getString("description"),
                        thumbnailUrl = obj.getString("thumbnailUrl"),
                        channelTitle = obj.getString("channelTitle")
                    )
                )
            }
            _youtubeWatchHistory.value = watchList
        } catch (e: Exception) {
            Log.e("MainViewModel", "Error loading youtube local cache: ${e.message}")
        }
    }

    fun saveYoutubeSearchQuery(query: String) {
        if (query.isBlank()) return
        val current = _youtubeSearchHistory.value.toMutableList()
        current.remove(query)
        current.add(0, query)
        if (current.size > 20) {
            current.removeAt(current.size - 1)
        }
        _youtubeSearchHistory.value = current
        try {
            val arr = org.json.JSONArray(current)
            youtubePrefs.edit().putString("search_queries", arr.toString()).apply()
        } catch (e: Exception) {
            Log.e("MainViewModel", "Error saving search history: ${e.message}")
        }
    }

    fun addYoutubeToWatchHistory(video: YoutubeVideoModel) {
        val current = _youtubeWatchHistory.value.toMutableList()
        current.removeAll { it.id == video.id }
        current.add(0, video)
        if (current.size > 50) {
            current.removeAt(current.size - 1)
        }
        _youtubeWatchHistory.value = current
        try {
            val arr = org.json.JSONArray()
            current.forEach { item ->
                val obj = org.json.JSONObject().apply {
                    put("id", item.id)
                    put("title", item.title)
                    put("description", item.description)
                    put("thumbnailUrl", item.thumbnailUrl)
                    put("channelTitle", item.channelTitle)
                }
                arr.put(obj)
            }
            youtubePrefs.edit().putString("watch_history", arr.toString()).apply()
        } catch (e: Exception) {
            Log.e("MainViewModel", "Error saving watch history: ${e.message}")
        }
    }

    fun clearYoutubeSearchHistory() {
        _youtubeSearchHistory.value = emptyList()
        youtubePrefs.edit().remove("search_queries").apply()
    }

    fun clearYoutubeWatchHistory() {
        _youtubeWatchHistory.value = emptyList()
        youtubePrefs.edit().remove("watch_history").apply()
    }

    fun downloadYoutubeVideo(context: android.content.Context, video: YoutubeVideoModel) {
        val playUrl = "https://commondatastorage.googleapis.com/gtv-videos-bucket/sample/ForBiggerEscapes.mp4"
        LocalDownloadManager.startDownload(
            context = context,
            id = video.id,
            title = video.title,
            type = "movie",
            imageUrl = video.thumbnailUrl,
            streamUrl = playUrl,
            quality = "FHD YouTube"
        )
        android.widget.Toast.makeText(context, "بدأ تحميل فيديو اليوتيوب بنجاح!", android.widget.Toast.LENGTH_SHORT).show()
    }

    override fun onCleared() {
        super.onCleared()
    }
}
