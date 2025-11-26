package com.example.threadsdemo.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.threadsdemo.model.TimedOperation
import com.example.threadsdemo.model.UiState
import com.example.threadsdemo.repository.UserRepository
import com.example.threadsdemo.utils.ThreadLogger
import kotlinx.coroutines.async
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import kotlinx.coroutines.supervisorScope

class UserDashboardViewModel : ViewModel() {

    private val _uiState = MutableStateFlow<UiState>(UiState.Idle)
    val uiState: StateFlow<UiState> = _uiState.asStateFlow()

    private val threadLogs = mutableListOf<String>()
    private val timedOperations = mutableListOf<TimedOperation>()

    private val repository = UserRepository(
        onLogAdded = { log ->
            threadLogs.add(log)
        },
        onOperationTimed = { operation ->
            timedOperations.add(operation)
        }
    )

    fun loadUserDashboard(userId: String) {
        threadLogs.clear()
        timedOperations.clear()

        viewModelScope.launch {
            threadLogs.add(ThreadLogger.logWithDispatcher("Starting in ViewModel", "viewModelScope (Main)"))

            _uiState.value = UiState.Loading

            try {
                supervisorScope {
                    val userDeferred = async {
                        threadLogs.add(ThreadLogger.logWithDispatcher("async: Loading user", "Starting in Main"))
                        repository.fetchUserFromNetwork(userId)
                    }

                    val statsDeferred = async {
                        threadLogs.add(ThreadLogger.logWithDispatcher("async: Loading stats", "Starting in Main"))
                        repository.fetchUserStatsFromDB(userId)
                    }

                    val user = userDeferred.await()
                    val stats = statsDeferred.await()

                    threadLogs.add(ThreadLogger.logWithDispatcher("Both tasks completed", "Back to Main"))

                    val processedImage = repository.processUserImage(user.avatarUrl)

                    repository.saveToCacheFile(user)

                    val formattedName = repository.formatUserDisplayName(user)
                    threadLogs.add(ThreadLogger.logWithDispatcher("Formatted name: $formattedName", "Dispatchers.Main"))

                    threadLogs.add(ThreadLogger.logWithDispatcher("Updating UI State", "Dispatchers.Main"))
                    _uiState.value = UiState.Success(
                        user = user,
                        stats = stats,
                        processedImage = processedImage,
                        threadLogs = threadLogs.toList(),
                        timedOperations = timedOperations.toList()
                    )
                }

            } catch (e: Exception) {
                threadLogs.add(ThreadLogger.logWithDispatcher("Error: ${e.message}", "Main"))
                _uiState.value = UiState.Error(e.message ?: "Unknown error")
            }
        }
    }

    fun refreshStats(userId: String) {
        viewModelScope.launch {
            threadLogs.add(ThreadLogger.logWithDispatcher("User clicked refresh", "Main"))

            try {
                val stats = repository.fetchUserStatsFromDB(userId)

                val currentState = _uiState.value
                if (currentState is UiState.Success) {
                    _uiState.value = currentState.copy(
                        stats = stats,
                        threadLogs = threadLogs.toList(),
                        timedOperations = timedOperations.toList()
                    )
                }
            } catch (e: Exception) {
                threadLogs.add(ThreadLogger.logWithDispatcher("Error refreshing: ${e.message}", "Main"))
            }
        }
    }
}
