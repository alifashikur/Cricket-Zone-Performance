package com.cricketzone.performance.data.model

import androidx.annotation.Keep

@Keep
data class Notification(
    val id: String = "",
    val type: String = "",
    val fromUid: String = "",
    val fromName: String = "",
    val fromEmail: String = "",
    val country: String = "",
    val status: String = "unread",
    val createdAt: Long = 0
)
