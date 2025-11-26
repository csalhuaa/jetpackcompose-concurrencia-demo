package com.example.threadsdemo.model

data class User(
    val id: String,
    val name: String,
    val email: String,
    val avatarUrl: String
)

data class UserStats(
    val postsCount: Int,
    val followersCount: Int,
    val likesCount: Int
)

data class ProcessedImage(
    val originalSize: Long,
    val compressedSize: Long,
    val processingTimeMs: Long,
    val threadUsed: String  // ← NUEVO
)

data class TimedOperation(
    val name: String,
    val duration: Long,
    val thread: String,
    val dispatcher: String
)

sealed class UiState {
    object Idle : UiState()
    object Loading : UiState()
    data class Success(
        val user: User,
        val stats: UserStats,
        val processedImage: ProcessedImage,
        val threadLogs: List<String>,
        val timedOperations: List<TimedOperation>  // ← NUEVO
    ) : UiState()
    data class Error(val message: String) : UiState()
}
