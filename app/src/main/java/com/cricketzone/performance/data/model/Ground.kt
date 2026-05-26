package com.cricketzone.performance.data.model

import androidx.annotation.Keep

@Keep
data class Ground(
    val id: String = "",
    val name: String = "",
    val city: String = "",
    val country: String = "",
    val pitchType: String = "",
    val addedBy: String = ""
)
