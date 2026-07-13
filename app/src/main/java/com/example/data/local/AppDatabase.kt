package com.example.data.local

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import com.example.data.model.*

@Database(
    entities = [
        Movie::class,
        WatchHistory::class,
        Watchlist::class,
        Favorite::class,
        OfflineDownload::class,
        UserSubscription::class,
        MovieReview::class,
        CreatorMetrics::class
    ],
    version = 1,
    exportSchema = false
)
abstract class AppDatabase : RoomDatabase() {
    abstract fun movieDao(): MovieDao
    abstract fun watchHistoryDao(): WatchHistoryDao
    abstract fun watchlistDao(): WatchlistDao
    abstract fun favoriteDao(): FavoriteDao
    abstract fun offlineDownloadDao(): OfflineDownloadDao
    abstract fun userSubscriptionDao(): UserSubscriptionDao
    abstract fun movieReviewDao(): MovieReviewDao
    abstract fun creatorMetricsDao(): CreatorMetricsDao

    companion object {
        @Volatile
        private var INSTANCE: AppDatabase? = null

        fun getDatabase(context: Context): AppDatabase {
            return INSTANCE ?: synchronized(this) {
                val instance = Room.databaseBuilder(
                    context.applicationContext,
                    AppDatabase::class.java,
                    "kacinema_database"
                )
                .fallbackToDestructiveMigration()
                .build()
                INSTANCE = instance
                instance
            }
        }

        // Mock Seed Data for the Movie Streaming App
        fun getSeedMovies(): List<Movie> {
            return listOf(
                Movie(
                    id = "m1",
                    title = "The Sentinel Frontier",
                    description = "In the year 2189, a veteran galactic pilot is thrust into a conspiracy that spans three planetary systems. Armed with only a prototype warp drive, she must safeguard a secret that could alter the trajectory of human history.",
                    genre = "Sci-Fi / Action",
                    category = "Trending",
                    duration = "2h 14m",
                    rating = 4.8f,
                    imageUrl = "g1", // styling code: Indigo & Cyan
                    releaseYear = "2026",
                    videoUrl = "https://storage.googleapis.com/gtv-videos-bucket/sample/BigBuckBunny.mp4",
                    isPremium = true,
                    creatorName = "Nolan Brothers",
                    subtitleUrl = "English, Spanish, French",
                    ageRating = "PG-13",
                    language = "English",
                    country = "USA"
                ),
                Movie(
                    id = "m2",
                    title = "Midnight in Lagos",
                    description = "A gritty, thrilling neo-noir drama set in the beating heart of Nigeria's coastal megacity. Two detectives follow a trail of luxury cars and high-tech corporate espionage, discovering secrets that the elite would pay anything to bury.",
                    genre = "Thriller / Drama",
                    category = "African Movies",
                    duration = "1h 58m",
                    rating = 4.7f,
                    imageUrl = "g2", // Crimson & Orange
                    releaseYear = "2025",
                    videoUrl = "https://storage.googleapis.com/gtv-videos-bucket/sample/ElephantsDream.mp4",
                    isPremium = false,
                    creatorName = "Abba T. Makama",
                    subtitleUrl = "English, Yoruba, Igbo",
                    ageRating = "R",
                    language = "English",
                    country = "Nigeria"
                ),
                Movie(
                    id = "m3",
                    title = "Cyber Hearts",
                    description = "In a fully automated metropolis, an android programmer and an underground biological artist team up to build a sentient AI canvas, sparking a technicolor romance and a battle for digital civil rights.",
                    genre = "Romance / Sci-Fi",
                    category = "Popular",
                    duration = "2h 05m",
                    rating = 4.5f,
                    imageUrl = "g3", // Hot Pink & Purple
                    releaseYear = "2025",
                    videoUrl = "https://storage.googleapis.com/gtv-videos-bucket/sample/ForBiggerBlazes.mp4",
                    isPremium = true,
                    creatorName = "Wachowski Studios",
                    subtitleUrl = "English, Japanese",
                    ageRating = "PG-13",
                    language = "English",
                    country = "Canada"
                ),
                Movie(
                    id = "m4",
                    title = "Shadow of the Kalahari",
                    description = "An breathtaking, epic wilderness survival saga documenting the deep connection between a modern conservationist and an ancient pride of lions protecting the pristine expanses of the desert.",
                    genre = "Documentary / Nature",
                    category = "Recently Added",
                    duration = "1h 42m",
                    rating = 4.9f,
                    imageUrl = "g4", // Sand & Gold
                    releaseYear = "2026",
                    videoUrl = "https://storage.googleapis.com/gtv-videos-bucket/sample/ForBiggerEscapes.mp4",
                    isPremium = false,
                    creatorName = "David Attenborough Team",
                    subtitleUrl = "English, Swahili, German",
                    ageRating = "G",
                    language = "English",
                    country = "Botswana"
                ),
                Movie(
                    id = "m5",
                    title = "The Comedy Club Chronicles",
                    description = "A hilarious behind-the-scenes mockumentary detailing the chaotic rivalries, stage frights, and bizarre routines of six aspiring comedians trying to make it big in a legendary local theater.",
                    genre = "Comedy",
                    category = "Comedy",
                    duration = "1h 50m",
                    rating = 4.3f,
                    imageUrl = "g5", // Yellow & Teal
                    releaseYear = "2025",
                    videoUrl = "https://storage.googleapis.com/gtv-videos-bucket/sample/ForBiggerFun.mp4",
                    isPremium = false,
                    creatorName = "Apatow Productions",
                    subtitleUrl = "English, Spanish",
                    ageRating = "16+",
                    language = "English",
                    country = "UK"
                ),
                Movie(
                    id = "m6",
                    title = "Echoes of the Ancestors",
                    description = "A stunning magical realism masterpiece set in a remote mountain kingdom, where a young woman gains the ability to communicate with centuries-old spirits to heal her village's water well.",
                    genre = "Drama / Fantasy",
                    category = "African Movies",
                    duration = "2h 10m",
                    rating = 4.8f,
                    imageUrl = "g6", // Emerald & Bronze
                    releaseYear = "2026",
                    videoUrl = "https://storage.googleapis.com/gtv-videos-bucket/sample/ForBiggerJoyrides.mp4",
                    isPremium = true,
                    creatorName = "Wanuri Kahiu",
                    subtitleUrl = "English, Swahili, French",
                    ageRating = "PG",
                    language = "Swahili",
                    country = "Kenya"
                ),
                Movie(
                    id = "m7",
                    title = "Neon Drift: Tokyo Protocol",
                    description = "High-octane action thriller detailing the secret underbelly of illegal self-driving racing clubs. When a hacker overrides a hypercar autopilot, a desperate driver must navigate Tokyo at 250mph.",
                    genre = "Action / Thriller",
                    category = "Action",
                    duration = "1h 55m",
                    rating = 4.6f,
                    imageUrl = "g7", // Dark Gray & Neon Red
                    releaseYear = "2026",
                    videoUrl = "https://storage.googleapis.com/gtv-videos-bucket/sample/ForBiggerMeltdowns.mp4",
                    isPremium = true,
                    creatorName = "Justin Lin",
                    subtitleUrl = "English, Japanese",
                    ageRating = "PG-13",
                    language = "Japanese",
                    country = "Japan"
                ),
                Movie(
                    id = "m8",
                    title = "Whispers in the Dark",
                    description = "An intense psychological horror mystery. An isolated lighthouse keeper discovers cryptic Morse code flashing from the sea depths, leading him into cosmic-scale madness.",
                    genre = "Horror / Mystery",
                    category = "Horror",
                    duration = "1h 38m",
                    rating = 4.4f,
                    imageUrl = "g8", // Deep Violet & Indigo
                    releaseYear = "2025",
                    videoUrl = "https://storage.googleapis.com/gtv-videos-bucket/sample/SubaruOutbackOnStreetAndDirt.mp4",
                    isPremium = false,
                    creatorName = "Robert Eggers",
                    subtitleUrl = "English",
                    ageRating = "R",
                    language = "English",
                    country = "USA"
                ),
                Movie(
                    id = "m9",
                    title = "Cosmic Odyssey: Starborne",
                    description = "Episode 1: The Gathering Storm. A high-budget space opera serial following a royal alliance between solar colonies as they face an impending interstellar supernova threat.",
                    genre = "Series / Sci-Fi",
                    category = "Series",
                    duration = "45m",
                    rating = 4.7f,
                    imageUrl = "g9", // Deep Space Blue
                    releaseYear = "2026",
                    videoUrl = "https://storage.googleapis.com/gtv-videos-bucket/sample/TearsOfSteel.mp4",
                    isPremium = true,
                    creatorName = "KACINEMA Studios",
                    subtitleUrl = "English, Swahili, Arabic, Spanish",
                    ageRating = "PG-13",
                    language = "English",
                    country = "Hollywood"
                )
            )
        }
    }
}
