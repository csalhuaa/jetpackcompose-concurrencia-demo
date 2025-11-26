package com.example.threadsdemo

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import com.example.threadsdemo.ui.UserDashboardScreen
import com.example.threadsdemo.ui.theme.ThreadsdemoTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            ThreadsdemoTheme {
                Surface(color = MaterialTheme.colorScheme.background) {
                    UserDashboardScreen()
                }
            }
        }
    }
}
