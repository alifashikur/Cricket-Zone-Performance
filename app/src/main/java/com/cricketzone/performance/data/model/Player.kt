package com.cricketzone.performance.data.model

import androidx.annotation.Keep

@Keep
data class Player(
    val id: String = "",
    val name: String = "",
    val country: String = "",
    val battingStyle: String = "",
    val bowlingStyle: String = "",
    val addedBy: String = ""
)
