package com.cricketzone.performance.data.model

import androidx.annotation.Keep

@Keep
data class Performance(
    val id: String = "",
    val playerId: String = "",
    val groundId: String = "",
    val matchDate: String = "",
    val opposition: String = "",
    val format: String = "",
    val runs: Int = 0,
    val ballsFaced: Int = 0,
    val fours: Int = 0,
    val sixes: Int = 0,
    val wickets: Int = 0,
    val overs: Double = 0.0,
    val runsConceded: Int = 0,
    val addedBy: String = ""
)
