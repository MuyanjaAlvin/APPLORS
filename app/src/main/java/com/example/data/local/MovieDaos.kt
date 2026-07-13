package com.example.data.local

import androidx.room.*
import com.example.data.model.*
import kotlinx.coroutines.flow.Flow

@Dao
interface MovieDao {
    @Query("SELECT * FROM movies ORDER BY rating DESC")
    fun getAllMovies(): Flow<List<Movie>>

    @Query("SELECT * FROM movies WHERE isApproved = 1 ORDER BY rating DESC")
    fun getApprovedMovies(): Flow<List<Movie>>

    @Query("SELECT * FROM movies WHERE id = :id LIMIT 1")
    suspend fun getMovieByIdDirect(id: String): Movie?

    @Query("SELECT * FROM movies WHERE id = :id")
    fun getMovieById(id: String): Flow<Movie?>

    @Query("SELECT * FROM movies WHERE category = :category AND isApproved = 1")
    fun getMoviesByCategory(category: String): Flow<List<Movie>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertMovie(movie: Movie)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertMovies(movies: List<Movie>)

    @Update
    suspend fun updateMovie(movie: Movie)

    @Delete
    suspend fun deleteMovie(movie: Movie)
}

@Dao
interface WatchHistoryDao {
    @Query("SELECT * FROM watch_history ORDER BY lastWatchedTime DESC")
    fun getWatchHistory(): Flow<List<WatchHistory>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertWatchHistory(item: WatchHistory)

    @Query("DELETE FROM watch_history WHERE movieId = :movieId")
    suspend fun deleteWatchHistoryItem(movieId: String)

    @Query("DELETE FROM watch_history")
    suspend fun clearWatchHistory()
}

@Dao
interface WatchlistDao {
    @Query("SELECT * FROM watchlist ORDER BY addedTime DESC")
    fun getWatchlist(): Flow<List<Watchlist>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertWatchlist(item: Watchlist)

    @Query("DELETE FROM watchlist WHERE movieId = :movieId")
    suspend fun deleteWatchlist(movieId: String)

    @Query("SELECT EXISTS(SELECT 1 FROM watchlist WHERE movieId = :movieId LIMIT 1)")
    fun isInWatchlist(movieId: String): Flow<Boolean>
}

@Dao
interface FavoriteDao {
    @Query("SELECT * FROM favorites ORDER BY addedTime DESC")
    fun getFavorites(): Flow<List<Favorite>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertFavorite(item: Favorite)

    @Query("DELETE FROM favorites WHERE movieId = :movieId")
    suspend fun deleteFavorite(movieId: String)

    @Query("SELECT EXISTS(SELECT 1 FROM favorites WHERE movieId = :movieId LIMIT 1)")
    fun isInFavorites(movieId: String): Flow<Boolean>
}

@Dao
interface OfflineDownloadDao {
    @Query("SELECT * FROM offline_downloads ORDER BY timestamp DESC")
    fun getDownloads(): Flow<List<OfflineDownload>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertDownload(item: OfflineDownload)

    @Query("DELETE FROM offline_downloads WHERE movieId = :movieId")
    suspend fun deleteDownload(movieId: String)
}

@Dao
interface UserSubscriptionDao {
    @Query("SELECT * FROM user_subscriptions WHERE userId = :userId LIMIT 1")
    fun getSubscription(userId: String = "current_user"): Flow<UserSubscription?>

    @Query("SELECT * FROM user_subscriptions WHERE userId = :userId LIMIT 1")
    suspend fun getSubscriptionDirect(userId: String = "current_user"): UserSubscription?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertSubscription(sub: UserSubscription)

    @Query("DELETE FROM user_subscriptions WHERE userId = :userId")
    suspend fun clearSubscription(userId: String = "current_user")
}

@Dao
interface MovieReviewDao {
    @Query("SELECT * FROM movie_reviews WHERE movieId = :movieId ORDER BY timestamp DESC")
    fun getReviewsForMovie(movieId: String): Flow<List<MovieReview>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertReview(review: MovieReview)
}

@Dao
interface CreatorMetricsDao {
    @Query("SELECT * FROM creator_metrics WHERE creatorName = :creatorName LIMIT 1")
    fun getMetricsForCreator(creatorName: String): Flow<CreatorMetrics?>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertMetrics(metrics: CreatorMetrics)
}
