package com.example.ui.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.model.*
import com.example.data.repository.MovieRepository
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch

enum class UserType {
    GUEST, SUBSCRIBER, CREATOR, ADMIN
}

class CinemaViewModel(application: Application) : AndroidViewModel(application) {
    private val repository = MovieRepository(application)

    // Current profile type for testing easily
    private val _currentUserType = MutableStateFlow(UserType.SUBSCRIBER) // Default to Subscriber so user gets full content initially
    val currentUserType: StateFlow<UserType> = _currentUserType.asStateFlow()

    // Movies Catalog
    val allMovies: StateFlow<List<Movie>> = repository.allMovies
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val approvedMovies: StateFlow<List<Movie>> = repository.approvedMovies
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    // Watchlist & Favorites (Just Movie IDs)
    val watchlistIds: StateFlow<Set<String>> = repository.watchlist
        .map { list -> list.map { it.movieId }.toSet() }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptySet())

    val favoriteIds: StateFlow<Set<String>> = repository.favorites
        .map { list -> list.map { it.movieId }.toSet() }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptySet())

    // Watch History
    val watchHistory: StateFlow<List<WatchHistory>> = repository.watchHistory
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    // Downloads
    val offlineDownloads: StateFlow<List<OfflineDownload>> = repository.offlineDownloads
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    // Subscription
    val subscription: StateFlow<UserSubscription?> = repository.currentSubscription
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), null)

    // Player State
    private val _currentlyPlayingMovie = MutableStateFlow<Movie?>(null)
    val currentlyPlayingMovie: StateFlow<Movie?> = _currentlyPlayingMovie.asStateFlow()

    private val _playerProgressMs = MutableStateFlow(0L)
    val playerProgressMs: StateFlow<Long> = _playerProgressMs.asStateFlow()

    private val _playerPlaybackSpeed = MutableStateFlow(1.0f)
    val playerPlaybackSpeed: StateFlow<Float> = _playerPlaybackSpeed.asStateFlow()

    private val _playerQuality = MutableStateFlow("1080p") // 1080p, 720p, 480p, Auto
    val playerQuality: StateFlow<String> = _playerQuality.asStateFlow()

    private val _playerAudioLanguage = MutableStateFlow("Original (English)")
    val playerAudioLanguage: StateFlow<String> = _playerAudioLanguage.asStateFlow()

    private val _playerSubtitlesEnabled = MutableStateFlow(true)
    val playerSubtitlesEnabled: StateFlow<Boolean> = _playerSubtitlesEnabled.asStateFlow()

    private val _playerSubtitleLanguage = MutableStateFlow("English [CC]")
    val playerSubtitleLanguage: StateFlow<String> = _playerSubtitleLanguage.asStateFlow()

    private val _isPiPMode = MutableStateFlow(false)
    val isPiPMode: StateFlow<Boolean> = _isPiPMode.asStateFlow()

    // Search Filter State
    private val _searchQuery = MutableStateFlow("")
    val searchQuery: StateFlow<String> = _searchQuery.asStateFlow()

    private val _searchGenre = MutableStateFlow("All")
    val searchGenre: StateFlow<String> = _searchGenre.asStateFlow()

    private val _searchYear = MutableStateFlow("All")
    val searchYear: StateFlow<String> = _searchYear.asStateFlow()

    private val _searchCountry = MutableStateFlow("All")
    val searchCountry: StateFlow<String> = _searchCountry.asStateFlow()

    // AI Predictions / Recommendations
    private val _aiRecommendations = MutableStateFlow<List<Movie>>(emptyList())
    val aiRecommendations: StateFlow<List<Movie>> = _aiRecommendations.asStateFlow()

    private val _aiLoading = MutableStateFlow(false)
    val aiLoading: StateFlow<Boolean> = _aiLoading.asStateFlow()

    private val _aiTrendingPredictionText = MutableStateFlow("Predicting cinema trends...")
    val aiTrendingPredictionText: StateFlow<String> = _aiTrendingPredictionText.asStateFlow()

    // Coupon Manager
    private val _appliedCouponCode = MutableStateFlow<String?>(null)
    val appliedCouponCode: StateFlow<String?> = _appliedCouponCode.asStateFlow()

    private val _discountPercentage = MutableStateFlow(0)
    val discountPercentage: StateFlow<Int> = _discountPercentage.asStateFlow()

    init {
        viewModelScope.launch {
            // Seed base items if needed
            repository.seedDatabase()
            fetchAIPredictions()
        }
    }

    // Auth simulation
    fun switchUserType(type: UserType) {
        _currentUserType.value = type
        if (type == UserType.SUBSCRIBER || type == UserType.ADMIN || type == UserType.CREATOR) {
            // Instantly activate a subscription in database too for syncd profile check
            viewModelScope.launch {
                repository.checkoutSubscription("Monthly Plan", 9.99, "Auto Token")
            }
        } else {
            viewModelScope.launch {
                repository.cancelSubscription()
            }
        }
    }

    // AI Recommendations
    fun generateAIRecommendations() {
        viewModelScope.launch {
            _aiLoading.value = true
            repository.getAIRecommendations().collect { recs ->
                if (recs.isNotEmpty()) {
                    _aiRecommendations.value = recs
                } else {
                    // Fallback to top-rated movies if Gemini is unconfigured or fails
                    val all = allMovies.value
                    _aiRecommendations.value = all.sortedByDescending { it.rating }.take(3)
                }
                _aiLoading.value = false
            }
        }
    }

    fun fetchAIPredictions() {
        viewModelScope.launch {
            _aiTrendingPredictionText.value = repository.getAITrendingPrediction()
        }
    }

    // Search query & filtering
    fun updateSearchQuery(query: String) {
        _searchQuery.value = query
    }

    fun updateGenreFilter(genre: String) {
        _searchGenre.value = genre
    }

    fun updateYearFilter(year: String) {
        _searchYear.value = year
    }

    fun updateCountryFilter(country: String) {
        _searchCountry.value = country
    }

    // Player operations
    fun startPlayingMovie(movie: Movie) {
        _currentlyPlayingMovie.value = movie
        // Reset player parameters
        _playerProgressMs.value = 0L
        _playerPlaybackSpeed.value = 1.0f
        _playerQuality.value = "1080p"
        
        // Check if has resume time in watch history
        viewModelScope.launch {
            val history = watchHistory.value.firstOrNull { it.movieId == movie.id }
            if (history != null) {
                _playerProgressMs.value = history.resumeTimeMs
            }
        }
    }

    fun stopPlayingMovie() {
        val movie = _currentlyPlayingMovie.value
        if (movie != null) {
            // Save state to watch history
            viewModelScope.launch {
                repository.addToWatchHistory(movie.id, _playerProgressMs.value, 120 * 60 * 1000L) // 120m default
                // Update creator metrics views on completed watches
                if (_playerProgressMs.value > 10 * 1000L) {
                    repository.updateCreatorViewsAndEarnings(movie.creatorName, 1L)
                }
            }
        }
        _currentlyPlayingMovie.value = null
    }

    fun updatePlayerProgress(progressMs: Long) {
        _playerProgressMs.value = progressMs
    }

    fun updatePlaybackSpeed(speed: Float) {
        _playerPlaybackSpeed.value = speed
    }

    fun updatePlayerQuality(quality: String) {
        _playerQuality.value = quality
    }

    fun updateAudioLanguage(lang: String) {
        _playerAudioLanguage.value = lang
    }

    fun toggleSubtitles(enabled: Boolean) {
        _playerSubtitlesEnabled.value = enabled
    }

    fun updateSubtitleLanguage(lang: String) {
        _playerSubtitleLanguage.value = lang
    }

    fun setPiPMode(enabled: Boolean) {
        _isPiPMode.value = enabled
    }

    // Movie detail reviews
    fun getReviewsForMovie(movieId: String): Flow<List<MovieReview>> {
        return repository.getReviewsForMovie(movieId)
    }

    fun addMovieReview(movieId: String, comment: String, rating: Float) {
        viewModelScope.launch {
            val name = when (currentUserType.value) {
                UserType.GUEST -> "Guest Viewer"
                UserType.SUBSCRIBER -> "Subscriber User"
                UserType.CREATOR -> "Movie Creator"
                UserType.ADMIN -> "Platform Admin"
            }
            repository.addReview(movieId, name, comment, rating)
        }
    }

    // Watchlist & Favorites toggles
    fun toggleWatchlist(movieId: String) {
        viewModelScope.launch {
            repository.toggleWatchlist(movieId)
        }
    }

    fun toggleFavorite(movieId: String) {
        viewModelScope.launch {
            repository.toggleFavorite(movieId)
        }
    }

    // Downloads
    fun downloadMovie(movie: Movie) {
        viewModelScope.launch {
            repository.startOfflineDownload(movie.id, movie.title)
        }
    }

    fun removeDownload(movieId: String) {
        viewModelScope.launch {
            repository.deleteDownload(movieId)
        }
    }

    // Checkout Billing (Monthly, Daily, Yearly)
    fun subscribe(planName: String, price: Double, paymentMethod: String) {
        viewModelScope.launch {
            var finalPrice = price
            if (_discountPercentage.value > 0) {
                finalPrice = price * (1 - _discountPercentage.value / 100.0)
            }
            repository.checkoutSubscription(planName, finalPrice, paymentMethod)
            _currentUserType.value = UserType.SUBSCRIBER // Instantly promote
        }
    }

    fun cancelActiveSubscription() {
        viewModelScope.launch {
            repository.cancelSubscription()
            _currentUserType.value = UserType.GUEST // Demote
        }
    }

    fun applyCoupon(code: String): Boolean {
        return if (code.equals("KACINEMA20", ignoreCase = true)) {
            _appliedCouponCode.value = "KACINEMA20"
            _discountPercentage.value = 20
            true
        } else if (code.equals("CREATORVIP", ignoreCase = true)) {
            _appliedCouponCode.value = "CREATORVIP"
            _discountPercentage.value = 50
            true
        } else {
            false
        }
    }

    fun clearCoupon() {
        _appliedCouponCode.value = null
        _discountPercentage.value = 0
    }

    // Admin Operations
    fun approveMovie(movieId: String) {
        viewModelScope.launch {
            repository.updateMovieApproval(movieId, true)
        }
    }

    fun rejectMovie(movieId: String) {
        viewModelScope.launch {
            repository.updateMovieApproval(movieId, false)
        }
    }

    // Creator Operations (Movie Upload)
    fun uploadNewMovie(
        title: String,
        description: String,
        genre: String,
        duration: String,
        releaseYear: String,
        ageRating: String,
        language: String,
        country: String,
        isPremium: Boolean,
        thumbnailSeed: String
    ) {
        viewModelScope.launch {
            val movieId = "m_creator_${System.currentTimeMillis()}"
            val movie = Movie(
                id = movieId,
                title = title,
                description = description,
                genre = genre,
                category = "Recently Added",
                duration = duration,
                rating = 5.0f,
                imageUrl = thumbnailSeed,
                releaseYear = releaseYear,
                videoUrl = "https://storage.googleapis.com/gtv-videos-bucket/sample/BigBuckBunny.mp4",
                isPremium = isPremium,
                creatorName = "Creator",
                subtitleUrl = "English",
                ageRating = ageRating,
                language = language,
                country = country,
                isApproved = false // Wait for Admin approval! Fulfill "Approve/Reject upload" logic!
            )
            repository.insertMovie(movie)
        }
    }

    fun getCreatorMetrics(creatorName: String): Flow<CreatorMetrics?> {
        return repository.getMetricsForCreator(creatorName)
    }
}
