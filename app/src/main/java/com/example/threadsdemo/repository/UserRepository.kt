package com.example.threadsdemo.repository

import com.example.threadsdemo.model.ProcessedImage
import com.example.threadsdemo.model.TimedOperation
import com.example.threadsdemo.model.User
import com.example.threadsdemo.model.UserStats
import com.example.threadsdemo.utils.ThreadLogger
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.withContext
import kotlin.random.Random

class UserRepository(
    private val onLogAdded: (String) -> Unit = {},
    private val onOperationTimed: (TimedOperation) -> Unit = {}
) {

    suspend fun fetchUserFromNetwork(userId: String): User {
        val startTime = System.currentTimeMillis()

        return withContext(Dispatchers.IO) {
            val threadName = Thread.currentThread().name
            val log = ThreadLogger.logWithDispatcher("Fetching user from API", "Dispatchers.IO")
            onLogAdded(log)

            delay(2000)

            val duration = System.currentTimeMillis() - startTime
            onOperationTimed(
                TimedOperation(
                    name = "API Call (User)",
                    duration = duration,
                    thread = threadName,
                    dispatcher = "Dispatchers.IO"
                )
            )

            User(
                id = userId,
                name = "Juan Pérez",
                email = "juan@example.com",
                avatarUrl = "https://example.com/avatar.jpg"
            )
        }
    }

    suspend fun fetchUserStatsFromDB(userId: String): UserStats {
        val startTime = System.currentTimeMillis()

        return withContext(Dispatchers.IO) {
            val threadName = Thread.currentThread().name
            val log = ThreadLogger.logWithDispatcher("Fetching stats from DB", "Dispatchers.IO")
            onLogAdded(log)

            delay(1000)

            val duration = System.currentTimeMillis() - startTime
            onOperationTimed(
                TimedOperation(
                    name = "DB Query (Stats)",
                    duration = duration,
                    thread = threadName,
                    dispatcher = "Dispatchers.IO"
                )
            )

            UserStats(
                postsCount = Random.nextInt(10, 100),
                followersCount = Random.nextInt(100, 10000),
                likesCount = Random.nextInt(500, 50000)
            )
        }
    }

    suspend fun processUserImage(avatarUrl: String): ProcessedImage {
        val startTime = System.currentTimeMillis()

        return withContext(Dispatchers.Default) {
            val threadName = Thread.currentThread().name
            val log = ThreadLogger.logWithDispatcher("Processing image (CPU-intensive)", "Dispatchers.Default")
            onLogAdded(log)

            // Simulación más larga para que sea más visible
            var sum = 0L
            for (i in 1..20_000_000) { // 20M iteraciones
                sum += i
            }

            val processingTime = System.currentTimeMillis() - startTime

            onOperationTimed(
                TimedOperation(
                    name = "Image Processing",
                    duration = processingTime,
                    thread = threadName,
                    dispatcher = "Dispatchers.Default"
                )
            )

            ProcessedImage(
                originalSize = 2_500_000,
                compressedSize = 450_000,
                processingTimeMs = processingTime,
                threadUsed = threadName
            )
        }
    }

    suspend fun saveToCacheFile(user: User) {
        val startTime = System.currentTimeMillis()

        withContext(Dispatchers.IO) {
            val threadName = Thread.currentThread().name
            val log = ThreadLogger.logWithDispatcher("Saving to cache file", "Dispatchers.IO")
            onLogAdded(log)

            delay(500)

            val duration = System.currentTimeMillis() - startTime
            onOperationTimed(
                TimedOperation(
                    name = "Cache Save",
                    duration = duration,
                    thread = threadName,
                    dispatcher = "Dispatchers.IO"
                )
            )
        }
    }

    fun formatUserDisplayName(user: User): String {
        val log = ThreadLogger.logWithDispatcher("Formatting display name", "Dispatchers.Main")
        onLogAdded(log)

        return "${user.name.uppercase()} (${user.email})"
    }
}
