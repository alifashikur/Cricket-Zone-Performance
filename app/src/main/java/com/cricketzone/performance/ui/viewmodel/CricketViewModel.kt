package com.cricketzone.performance.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.cricketzone.performance.data.model.Ground
import com.cricketzone.performance.data.model.Performance
import com.cricketzone.performance.data.model.Player
import com.cricketzone.performance.data.repository.GroundRepository
import com.cricketzone.performance.data.repository.PerformanceRepository
import com.cricketzone.performance.data.repository.PlayerRepository
import com.cricketzone.performance.util.AuthManager
import com.cricketzone.performance.util.Role
import com.cricketzone.performance.util.RoleHelper
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.launch

data class SweetSpotData(
    val groundId: String, val groundName: String, val city: String,
    val country: String, val pitchType: String,
    val avgRuns: Double, val matchCount: Int, val zone: String,
    val highScore: Int, val strikeRate: Double
)

data class PlayerAnalysis(
    val player: Player?,
    val careerAvg: Double,
    val careerSR: Double,
    val sweetSpots: List<SweetSpotData>,
    val byFormat: Map<String, Double>,
    val byPitch: Map<String, Double>,
    val last10: List<Performance>,
    val totalRuns: Int,
    val totalFours: Int,
    val totalSixes: Int
)

class CricketViewModel : ViewModel() {
    private val pRepo = PlayerRepository()
    private val gRepo = GroundRepository()
    private val perfRepo = PerformanceRepository()

    val players = MutableStateFlow<List<Player>>(emptyList())
    val grounds = MutableStateFlow<List<Ground>>(emptyList())
    val performances = MutableStateFlow<List<Performance>>(emptyList())
    val error = MutableStateFlow<String?>(null)

    fun load() {
        viewModelScope.launch {
            val role = AuthManager.role
            val country = AuthManager.country
            
            android.util.Log.d("CricketVM", "Loading data for role: $role, country: $country")
            
            val pFlow = if (role == Role.CONTRIBUTOR) 
                pRepo.getByCountry(country) else pRepo.getAll()
            
            val gFlow = if (role == Role.CONTRIBUTOR) 
                gRepo.getByCountry(country) else gRepo.getAll()
            
            val perfFlow = perfRepo.getAll()
            
            launch { 
                pFlow.collect { 
                    android.util.Log.d("CricketVM", "Players received: ${it.size}")
                    players.value = it 
                } 
            }
            launch { 
                gFlow.collect { 
                    android.util.Log.d("CricketVM", "Grounds received: ${it.size}")
                    grounds.value = it 
                } 
            }
            launch { 
                perfFlow.collect { 
                    android.util.Log.d("CricketVM", "Performances received: ${it.size}")
                    performances.value = it 
                } 
            }
        }
    }

    private fun getCurrentUser(): String = AuthManager.profile?.fullName ?: "Unknown"

    fun addPlayer(p: Player) = viewModelScope.launch {
        if (!RoleHelper.canAdd()) {
            error.value = "View-only access"
            return@launch
        }
        pRepo.add(p.copy(addedBy = getCurrentUser()))
    }

    fun updatePlayer(p: Player) = viewModelScope.launch {
        if (!RoleHelper.canEdit(p.country)) {
            error.value = "View-only access"
            return@launch
        }
        pRepo.update(p)
    }

    fun deletePlayer(id: String, country: String) = viewModelScope.launch {
        if (!RoleHelper.canEdit(country)) {
            error.value = "View-only access"
            return@launch
        }
        pRepo.delete(id)
    }

    fun addGround(g: Ground) = viewModelScope.launch {
        if (!RoleHelper.canAdd()) {
            error.value = "View-only access"
            return@launch
        }
        gRepo.add(g.copy(addedBy = getCurrentUser()))
    }

    fun updateGround(g: Ground) = viewModelScope.launch {
        if (!RoleHelper.canEdit(g.country)) {
            error.value = "View-only access"
            return@launch
        }
        gRepo.update(g)
    }

    fun deleteGround(id: String, country: String) = viewModelScope.launch {
        if (!RoleHelper.canEdit(country)) {
            error.value = "View-only access"
            return@launch
        }
        gRepo.delete(id)
    }

    fun addPerformance(p: Performance) = viewModelScope.launch {
        if (!RoleHelper.canAdd()) {
            error.value = "View-only access"
            return@launch
        }
        perfRepo.add(p.copy(addedBy = getCurrentUser()))
    }

    fun updatePerformance(p: Performance) = viewModelScope.launch {
        val playerCountry = players.value.find { it.id == p.playerId }?.country ?: ""
        if (!RoleHelper.canEdit(playerCountry)) {
            error.value = "View-only access"
            return@launch
        }
        perfRepo.update(p)
    }

    fun deletePerformance(id: String) = viewModelScope.launch {
        val perf = performances.value.find { it.id == id } ?: return@launch
        val playerCountry = players.value.find { it.id == perf.playerId }?.country ?: ""
        if (!RoleHelper.canEdit(playerCountry)) {
            error.value = "View-only access"
            return@launch
        }
        perfRepo.delete(id)
    }

    fun getFullAnalysis(playerId: String): PlayerAnalysis {
        val perfs  = performances.value.filter { it.playerId == playerId }
        val player = players.value.find { it.id == playerId }
        val totalBalls = perfs.sumOf { it.ballsFaced }

        val careerAvg = if (perfs.isEmpty()) 0.0 else perfs.map { it.runs }.average()
        val careerSR  = if (totalBalls == 0) 0.0 else perfs.sumOf { it.runs }.toDouble() / totalBalls * 100

        val sweetSpots = perfs.groupBy { it.groundId }.map { (gid, list) ->
            val g   = grounds.value.find { it.id == gid }
            val avg = list.map { it.runs }.average()
            val sr  = if (list.sumOf{it.ballsFaced} == 0) 0.0
            else list.sumOf{it.runs}.toDouble() / list.sumOf{it.ballsFaced} * 100
            val zone = when {
                avg > careerAvg * 1.2 -> "SWEET"
                avg < careerAvg * 0.8 -> "WEAK"
                else -> "NEUTRAL"
            }
            SweetSpotData(gid, g?.name ?: gid, g?.city ?: "", g?.country ?: "",
                g?.pitchType ?: "", avg, list.size, zone, list.maxOf { it.runs }, sr)
        }

        return PlayerAnalysis(
            player, careerAvg, careerSR, sweetSpots,
            byFormat = perfs.groupBy { it.format }.mapValues { it.value.map { p -> p.runs }.average() },
            byPitch  = perfs.groupBy { p -> grounds.value.find { it.id == p.groundId }?.pitchType ?: "Unknown" }
                .mapValues { it.value.map { p -> p.runs }.average() },
            last10 = perfs.sortedByDescending { it.matchDate }.take(10),
            totalRuns  = perfs.sumOf { it.runs },
            totalFours = perfs.sumOf { it.fours },
            totalSixes = perfs.sumOf { it.sixes }
        )
    }
}
