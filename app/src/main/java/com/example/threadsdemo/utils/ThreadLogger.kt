package com.example.threadsdemo.utils

import android.util.Log

object ThreadLogger {
    private const val TAG = "ThreadLogger"

    fun log(operation: String): String {
        val threadName = Thread.currentThread().name
        val threadId = Thread.currentThread().id
        val message = "[$operation] → Thread: $threadName (ID: $threadId)"

        Log.d(TAG, message)
        return message
    }

    fun logWithDispatcher(operation: String, dispatcher: String): String {
        val threadName = Thread.currentThread().name
        val message = "[$operation] → Dispatcher: $dispatcher | Thread: $threadName"

        Log.d(TAG, message)
        return message
    }
}
