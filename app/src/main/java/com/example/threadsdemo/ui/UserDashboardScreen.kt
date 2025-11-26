package com.example.threadsdemo.ui

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.threadsdemo.model.UiState
import com.example.threadsdemo.viewmodel.UserDashboardViewModel

@Composable
fun UserDashboardScreen(
    viewModel: UserDashboardViewModel = viewModel()
) {
    val uiState by viewModel.uiState.collectAsState()

    LaunchedEffect(Unit) {
        viewModel.loadUserDashboard("user123")
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(20.dp)
    ) {
        // Título
        Text(
            text = "🧵 Thread Demo",
            fontSize = 24.sp,
            fontWeight = FontWeight.Bold,
            modifier = Modifier.padding(bottom = 24.dp)
        )

        when (val state = uiState) {
            is UiState.Idle -> {
                Text("Esperando...", fontSize = 16.sp)
            }

            is UiState.Loading -> {
                LoadingSection()
            }

            is UiState.Success -> {
                SuccessSection(
                    state = state,
                    onRefreshClick = { viewModel.refreshStats("user123") }
                )
            }

            is UiState.Error -> {
                ErrorSection(message = state.message)
            }
        }
    }
}

@Composable
fun LoadingSection() {
    Column(
        modifier = Modifier.fillMaxSize(),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        CircularProgressIndicator(
            modifier = Modifier.size(48.dp),
            strokeWidth = 4.dp
        )
        Spacer(modifier = Modifier.height(20.dp))
        Text(
            "Cargando en múltiples threads...",
            fontSize = 16.sp,
            color = Color.Gray
        )
    }
}

@Composable
fun SuccessSection(
    state: UiState.Success,
    onRefreshClick: () -> Unit
) {
    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        // Usuario
        item {
            SimpleCard(
                title = "👤 Usuario",
                backgroundColor = Color(0xFFF5F5F5)
            ) {
                InfoRow("Nombre", state.user.name)
                InfoRow("Email", state.user.email)
            }
        }

        // Estadísticas
        item {
            SimpleCard(
                title = "📊 Estadísticas",
                backgroundColor = Color(0xFFF5F5F5),
                actionButton = {
                    TextButton(onClick = onRefreshClick) {
                        Text("Refrescar", fontSize = 14.sp)
                    }
                }
            ) {
                InfoRow("Posts", "${state.stats.postsCount}")
                InfoRow("Seguidores", "${state.stats.followersCount}")
                InfoRow("Likes", "${state.stats.likesCount}")
            }
        }

        // Imagen procesada
        item {
            SimpleCard(
                title = "🖼️ Procesamiento de Imagen",
                backgroundColor = Color(0xFFF5F5F5)
            ) {
                InfoRow("Original", "${state.processedImage.originalSize / 1000} KB")
                InfoRow("Comprimida", "${state.processedImage.compressedSize / 1000} KB")
                InfoRow(
                    "Tiempo",
                    "${state.processedImage.processingTimeMs} ms",
                    valueColor = Color(0xFF4CAF50)
                )
                Spacer(modifier = Modifier.height(8.dp))
                Text(
                    "Thread: ${state.processedImage.threadUsed}",
                    fontSize = 13.sp,
                    color = Color(0xFF1976D2),
                    fontWeight = FontWeight.Medium
                )
            }
        }

        // Timeline - DESTACADA
        item {
            Card(
                modifier = Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(containerColor = Color(0xFFE3F2FD)),
                elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
            ) {
                Column(modifier = Modifier.padding(20.dp)) {
                    Text(
                        "⏱️ Timeline de Ejecución",
                        fontSize = 18.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color(0xFF1565C0)
                    )

                    Spacer(modifier = Modifier.height(16.dp))

                    state.timedOperations.forEach { op ->
                        TimelineItem(op)
                        Spacer(modifier = Modifier.height(12.dp))
                    }

                    HorizontalDivider(
                        thickness = 1.dp,
                        color = Color(0xFF90CAF9),
                        modifier = Modifier.padding(vertical = 12.dp)
                    )

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            "TIEMPO TOTAL",
                            fontSize = 14.sp,
                            fontWeight = FontWeight.Bold,
                            color = Color(0xFF1565C0)
                        )
                        Text(
                            "${state.timedOperations.sumOf { it.duration }}ms",
                            fontSize = 20.sp,
                            fontWeight = FontWeight.Bold,
                            color = Color(0xFF1976D2)
                        )
                    }
                }
            }
        }

        // Thread Logs
        item {
            Text(
                "🧵 Thread Logs",
                fontSize = 18.sp,
                fontWeight = FontWeight.Bold,
                modifier = Modifier.padding(top = 8.dp)
            )
        }

        items(state.threadLogs) { log ->
            Card(
                modifier = Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(containerColor = Color(0xFF263238))
            ) {
                Text(
                    text = log,
                    modifier = Modifier.padding(12.dp),
                    fontSize = 13.sp,  // ← Aumentado de 11sp
                    fontFamily = FontFamily.Monospace,
                    color = Color(0xFF4CAF50),
                    lineHeight = 18.sp
                )
            }
        }

        // Espaciado final
        item {
            Spacer(modifier = Modifier.height(16.dp))
        }
    }
}

@Composable
fun SimpleCard(
    title: String,
    backgroundColor: Color,
    actionButton: @Composable (() -> Unit)? = null,
    content: @Composable ColumnScope.() -> Unit
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = backgroundColor),
        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    title,
                    fontSize = 16.sp,
                    fontWeight = FontWeight.Bold
                )
                actionButton?.invoke()
            }

            Spacer(modifier = Modifier.height(12.dp))

            content()
        }
    }
}

@Composable
fun InfoRow(
    label: String,
    value: String,
    valueColor: Color = Color.Black
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 4.dp),
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Text(
            label,
            fontSize = 14.sp,
            color = Color.Gray
        )
        Text(
            value,
            fontSize = 14.sp,
            fontWeight = FontWeight.Medium,
            color = valueColor
        )
    }
}

@Composable
fun TimelineItem(operation: com.example.threadsdemo.model.TimedOperation) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Column(modifier = Modifier.weight(1f)) {
            Text(
                operation.name,
                fontSize = 15.sp,  // ← Aumentado
                fontWeight = FontWeight.SemiBold,
                color = Color(0xFF1565C0)
            )
            Text(
                operation.thread,
                fontSize = 12.sp,  // ← Aumentado
                color = Color.Gray,
                modifier = Modifier.padding(top = 2.dp)
            )
        }

        Text(
            "${operation.duration}ms",
            fontSize = 16.sp,  // ← Aumentado
            fontWeight = FontWeight.Bold,
            color = Color(0xFFFF6F00)
        )
    }
}

@Composable
fun ErrorSection(message: String) {
    Column(
        modifier = Modifier.fillMaxSize(),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Text(
            "❌ Error",
            fontSize = 24.sp,
            fontWeight = FontWeight.Bold,
            color = Color.Red
        )
        Spacer(modifier = Modifier.height(12.dp))
        Text(
            message,
            fontSize = 16.sp,
            color = Color.Gray
        )
    }
}
