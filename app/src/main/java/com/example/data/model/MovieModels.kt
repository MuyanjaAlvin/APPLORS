package com.example.data.model

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "movies")
data class Movie(
    @PrimaryKey val id: String,
    val title: String,
    val description: String,
    val genre: String,
    val category: String, // "Trending", "Popular", "Recently Added", "Action", "Comedy", "Drama", "Romance", "Horror", "African Movies", "Hollywood"
    val duration: String,
    val rating: Float,
    val imageUrl: String, // String seed for UI styling / gradient generation
    val releaseYear: String,
    val videoUrl: String,
    val isPremium: Boolean,
    val creatorName: String,
    val subtitleUrl: String,
    val ageRating: String, // e.g. "PG-13", "R", "18+"
    val language: String,
    val country: String,
    val isApproved: Boolean = true
)

@Entity(tableName = "watch_history")
data class WatchHistory(
    @PrimaryKey val movieId: String,
    val title: String,
    val resumeTimeMs: Long,
    val totalDurationMs: Long,
    val lastWatchedTime: Long
)

@Entity(tableName = "watchlist")
data class Watchlist(
    @PrimaryKey val movieId: String,
    val addedTime: Long = System.currentTimeMillis()
)

@Entity(tableName = "favorites")
data class Favorite(
    @PrimaryKey val movieId: String,
    val addedTime: Long = System.currentTimeMillis()
)

@Entity(tableName = "offline_downloads")
data class OfflineDownload(
    @PrimaryKey val movieId: String,
    val title: String,
    val status: String, // "Downloading", "Completed", "Paused"
    val progress: Int, // 0-100
    val size: String, // e.g. "1.2 GB"
    val timestamp: Long = System.currentTimeMillis()
)

@Entity(tableName = "user_subscriptions")
data class UserSubscription(
    @PrimaryKey val userId: String = "current_user",
    val planName: String, // "Free", "Daily", "Monthly", "Yearly"
    val startTime: Long,
    val expireTime: Long,
    val amountPaid: Double,
    val paymentMethod: String, // "Stripe", "PayPal", "Mobile Money", "None"
    val isActive: Boolean
)

@Entity(tableName = "movie_reviews")
data class MovieReview(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val movieId: String,
    val userName: String,
    val userAvatar: String,
    val rating: Float,
    val comment: String,
    val timestamp: Long = System.currentTimeMillis()
)

@Entity(tableName = "creator_metrics")
data class CreatorMetrics(
    @PrimaryKey val creatorName: String,
    val totalViews: Long,
    val totalSubscribers: Int,
    val totalEarnings: Double
)
