package com.example.data.repository

import android.content.Context
import android.util.Log
import com.example.data.local.AppDatabase
import com.example.data.model.*
import com.example.data.remote.GeminiRecommendationService
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.withContext

class MovieRepository(private val context: Context) {
    private val db = AppDatabase.getDatabase(context)
    private val movieDao = db.movieDao()
    private val watchHistoryDao = db.watchHistoryDao()
    private val watchlistDao = db.watchlistDao()
    private val favoriteDao = db.favoriteDao()
    private val offlineDownloadDao = db.offlineDownloadDao()
    private val subscriptionDao = db.userSubscriptionDao()
    private val reviewDao = db.movieReviewDao()
    private val creatorMetricsDao = db.creatorMetricsDao()
    private val aiService = GeminiRecommendationService()

    private val tag = "MovieRepository"

    val allMovies: Flow<List<Movie>> = movieDao.getAllMovies()
    val approvedMovies: Flow<List<Movie>> = movieDao.getApprovedMovies()
    val watchHistory: Flow<List<WatchHistory>> = watchHistoryDao.getWatchHistory()
    val watchlist: Flow<List<Watchlist>> = watchlistDao.getWatchlist()
    val favorites: Flow<List<Favorite>> = favoriteDao.getFavorites()
    val offlineDownloads: Flow<List<OfflineDownload>> = offlineDownloadDao.getDownloads()
    val currentSubscription: Flow<UserSubscription?> = subscriptionDao.getSubscription("current_user")

    // Seed database if empty on initialization
    suspend fun seedDatabase() = withContext(Dispatchers.IO) {
        val count = movieDao.getMovieByIdDirect("m1")
        if (count == null) {
            Log.d(tag, "Seeding database with default movies...")
            val seedList = AppDatabase.getSeedMovies()
            movieDao.insertMovies(seedList)

            // Seed some reviews
            reviewDao.insertReview(
                MovieReview(
                    movieId = "m1",
                    userName = "Amara K.",
                    userAvatar = "avatar_1",
                    rating = 5.0f,
                    comment = "Absolutely blew my mind! The production quality of KACINEMA and this movie is pure Hollywood standard."
                )
            )
            reviewDao.insertReview(
                MovieReview(
                    movieId = "m1",
                    userName = "Kofi B.",
                    userAvatar = "avatar_2",
                    rating = 4.5f,
                    comment = "Very engaging story. The special effects look stellar on my OLED screen!"
                )
            )
            reviewDao.insertReview(
                MovieReview(
                    movieId = "m2",
                    userName = "Tunde O.",
                    userAvatar = "avatar_3",
                    rating = 5.0f,
                    comment = "Lagos noir at its finest. The sound design is top tier. Proudly African!"
                )
            )

            // Seed creator metrics for Nolan Brothers and KACINEMA Studios
            creatorMetricsDao.insertMetrics(
                CreatorMetrics("Nolan Brothers", 1420500L, 89000, 312045.50)
            )
            creatorMetricsDao.insertMetrics(
                CreatorMetrics("Wanuri Kahiu", 894000L, 42000, 114500.20)
            )
            creatorMetricsDao.insertMetrics(
                CreatorMetrics("KACINEMA Studios", 2894000L, 195000, 754320.00)
            )
        }
    }

    fun getMoviesByCategory(category: String): Flow<List<Movie>> {
        return movieDao.getMoviesByCategory(category)
    }

    fun getMovieById(id: String): Flow<Movie?> {
        return movieDao.getMovieById(id)
    }

    suspend fun getMovieByIdDirect(id: String): Movie? = withContext(Dispatchers.IO) {
        return@withContext movieDao.getMovieByIdDirect(id)
    }

    suspend fun insertMovie(movie: Movie) = withContext(Dispatchers.IO) {
        movieDao.insertMovie(movie)
        // Ensure creator has metrics row
        creatorMetricsDao.insertMetrics(
            CreatorMetrics(movie.creatorName, 100L, 5, 25.00)
        )
    }

    suspend fun updateMovieApproval(movieId: String, approved: Boolean) = withContext(Dispatchers.IO) {
        val movie = movieDao.getMovieByIdDirect(movieId)
        if (movie != null) {
            movieDao.insertMovie(movie.copy(isApproved = approved))
        }
    }

    // Watch History
    suspend fun addToWatchHistory(movieId: String, progressMs: Long, totalMs: Long) = withContext(Dispatchers.IO) {
        val movie = movieDao.getMovieByIdDirect(movieId)
        if (movie != null) {
            watchHistoryDao.insertWatchHistory(
                WatchHistory(
                    movieId = movieId,
                    title = movie.title,
                    resumeTimeMs = progressMs,
                    totalDurationMs = totalMs,
                    lastWatchedTime = System.currentTimeMillis()
                )
            )
        }
    }

    suspend fun deleteHistoryItem(movieId: String) = withContext(Dispatchers.IO) {
        watchHistoryDao.deleteWatchHistoryItem(movieId)
    }

    suspend fun clearHistory() = withContext(Dispatchers.IO) {
        watchHistoryDao.clearWatchHistory()
    }

    // Watchlist
    suspend fun toggleWatchlist(movieId: String) = withContext(Dispatchers.IO) {
        val exists = watchlistDao.isInWatchlist(movieId).first()
        if (exists) {
            watchlistDao.deleteWatchlist(movieId)
        } else {
            watchlistDao.insertWatchlist(Watchlist(movieId = movieId))
        }
    }

    fun isInWatchlist(movieId: String): Flow<Boolean> {
        return watchlistDao.isInWatchlist(movieId)
    }

    // Favorites
    suspend fun toggleFavorite(movieId: String) = withContext(Dispatchers.IO) {
        val exists = favoriteDao.isInFavorites(movieId).first()
        if (exists) {
            favoriteDao.deleteFavorite(movieId)
        } else {
            favoriteDao.insertFavorite(Favorite(movieId = movieId))
        }
    }

    fun isInFavorites(movieId: String): Flow<Boolean> {
        return favoriteDao.isInFavorites(movieId)
    }

    // Reviews & Comments
    fun getReviewsForMovie(movieId: String): Flow<List<MovieReview>> {
        return reviewDao.getReviewsForMovie(movieId)
    }

    suspend fun addReview(movieId: String, userName: String, comment: String, rating: Float) = withContext(Dispatchers.IO) {
        reviewDao.insertReview(
            MovieReview(
                movieId = movieId,
                userName = userName,
                userAvatar = "avatar_user",
                rating = rating,
                comment = comment
            )
        )
    }

    // Offline downloads Simulation
    suspend fun startOfflineDownload(movieId: String, title: String) = withContext(Dispatchers.IO) {
        // Create initial download task
        offlineDownloadDao.insertDownload(
            OfflineDownload(
                movieId = movieId,
                title = title,
                status = "Downloading",
                progress = 5,
                size = "1.1 GB"
            )
        )

        // Asynchronously simulate progress
        // Normally done by WorkManager, here we simulate in IO scope for smooth user feedback
        kotlin.concurrent.thread(start = true) {
            var prog = 5
            while (prog < 100) {
                Thread.sleep(1500)
                prog += (10..25).random()
                if (prog > 100) prog = 100
                
                val currentStatus = if (prog == 100) "Completed" else "Downloading"
                
                // Save updated progress
                val dbInstance = AppDatabase.getDatabase(context)
                val dao = dbInstance.offlineDownloadDao()
                
                // Run blocking to ensure database insert is clean
                kotlinx.coroutines.runBlocking {
                    dao.insertDownload(
                        OfflineDownload(
                            movieId = movieId,
                            title = title,
                            status = currentStatus,
                            progress = prog,
                            size = "1.1 GB"
                        )
                    )
                }
            }
        }
    }

    suspend fun deleteDownload(movieId: String) = withContext(Dispatchers.IO) {
        offlineDownloadDao.deleteDownload(movieId)
    }

    // Subscriptions & Checkout Simulation (Stripe, PayPal, Mobile Money)
    suspend fun checkoutSubscription(planName: String, price: Double, method: String) = withContext(Dispatchers.IO) {
        val durationMs = when (planName) {
            "Daily" -> 24 * 60 * 60 * 1000L
            "Monthly" -> 30L * 24 * 60 * 60 * 1000L
            "Yearly" -> 365L * 24 * 60 * 60 * 1000L
            else -> 0L
        }

        val startTime = System.currentTimeMillis()
        val expireTime = startTime + durationMs

        val sub = UserSubscription(
            userId = "current_user",
            planName = planName,
            startTime = startTime,
            expireTime = expireTime,
            amountPaid = price,
            paymentMethod = method,
            isActive = true
        )
        subscriptionDao.insertSubscription(sub)
    }

    suspend fun cancelSubscription() = withContext(Dispatchers.IO) {
        subscriptionDao.clearSubscription("current_user")
    }

    // Creator Metrics & uploads
    fun getMetricsForCreator(creatorName: String): Flow<CreatorMetrics?> {
        return creatorMetricsDao.getMetricsForCreator(creatorName)
    }

    suspend fun updateCreatorViewsAndEarnings(creatorName: String, extraViews: Long) = withContext(Dispatchers.IO) {
        val old = creatorMetricsDao.getMetricsForCreator(creatorName).first()
        if (old != null) {
            val newViews = old.totalViews + extraViews
            val extraEarnings = extraViews * 0.12 // e.g. $0.12 per view
            val newEarnings = old.totalEarnings + extraEarnings
            creatorMetricsDao.insertMetrics(
                old.copy(totalViews = newViews, totalEarnings = newEarnings)
            )
        }
    }

    // AI Features - Recommendations
    suspend fun getAIRecommendations(): Flow<List<Movie>> = flow {
        // Collect required info
        val historyList = watchHistoryDao.getWatchHistory().first().map { it.title }
        val favoritesList = favoriteDao.getFavorites().first().map {
            movieDao.getMovieByIdDirect(it.movieId)?.title ?: ""
        }.filter { it.isNotEmpty() }
        val allAvailable = movieDao.getAllMovies().first().map { it.title }

        val recommendations = aiService.getMovieRecommendations(
            historyTitles = historyList,
            favoriteTitles = favoritesList,
            allAvailableMovies = allAvailable
        )

        val recommendedMovies = if (recommendations.isNotEmpty()) {
            val allMoviesList = movieDao.getAllMovies().first()
            allMoviesList.filter { movie ->
                recommendations.any { rec -> rec.equals(movie.title, ignoreCase = true) }
            }
        } else {
            emptyList()
        }

        emit(recommendedMovies)
    }.flowOn(Dispatchers.IO)

    suspend fun getAITrendingPrediction(): String {
        return aiService.getTrendingPrediction()
    }
}
