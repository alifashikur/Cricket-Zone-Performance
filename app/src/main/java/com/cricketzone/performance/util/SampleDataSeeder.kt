package com.cricketzone.performance.util

import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.WriteBatch
import kotlinx.coroutines.tasks.await
import android.util.Log

object SampleDataSeeder {
    private const val TAG = "SampleDataSeeder"

    suspend fun seedIfEmpty(db: FirebaseFirestore) {
        try {
            Log.d(TAG, "Checking if database is empty...")
            val check = db.collection(Col.PLAYERS).limit(1).get().await()
            if (!check.isEmpty) {
                Log.d(TAG, "Database already seeded.")
                return 
            }
        } catch (e: Exception) {
            Log.e(TAG, "Error checking database", e)
        }

        Log.d(TAG, "Starting seeding process...")
        val batch = db.batch()

        // ── 15 GROUNDS ──────────────────────────────────────────────────────────
        val groundList = listOf(
            mapOf("name" to "Wankhede Stadium",    "city" to "Mumbai",       "country" to "India",       "pitchType" to "Batting Paradise"),
            mapOf("name" to "Eden Gardens",        "city" to "Kolkata",      "country" to "India",       "pitchType" to "Helps Spinners"),
            mapOf("name" to "Chinnaswamy Stadium", "city" to "Bangalore",    "country" to "India",       "pitchType" to "Batting Paradise"),
            mapOf("name" to "MCG",                 "city" to "Melbourne",    "country" to "Australia",   "pitchType" to "Seam Friendly"),
            mapOf("name" to "SCG",                 "city" to "Sydney",       "country" to "Australia",   "pitchType" to "Batting Paradise"),
            mapOf("name" to "WACA",                "city" to "Perth",        "country" to "Australia",   "pitchType" to "Seam Friendly"),
            mapOf("name" to "Lord's",              "city" to "London",       "country" to "England",     "pitchType" to "Seam Friendly"),
            mapOf("name" to "Headingley",          "city" to "Leeds",        "country" to "England",     "pitchType" to "Seam Friendly"),
            mapOf("name" to "The Oval",            "city" to "London",       "country" to "England",     "pitchType" to "Balanced"),
            mapOf("name" to "Newlands",            "city" to "Cape Town",    "country" to "South Africa","pitchType" to "Seam Friendly"),
            mapOf("name" to "SuperSport Park",     "city" to "Centurion",    "country" to "South Africa","pitchType" to "Batting Paradise"),
            mapOf("name" to "Gaddafi Stadium",     "city" to "Lahore",       "country" to "Pakistan",    "pitchType" to "Helps Spinners"),
            mapOf("name" to "Hagley Oval",         "city" to "Christchurch", "country" to "New Zealand", "pitchType" to "Seam Friendly"),
            mapOf("name" to "Shere Bangla Stadium","city" to "Dhaka",        "country" to "Bangladesh",  "pitchType" to "Helps Spinners"),
            mapOf("name" to "Premadasa Stadium",   "city" to "Colombo",      "country" to "Sri Lanka",   "pitchType" to "Helps Spinners")
        )

        val gIds = mutableMapOf<String, String>()
        for (g in groundList) {
            val ref = db.collection(Col.GROUNDS).document()
            batch.set(ref, g + mapOf("id" to ref.id, "addedBy" to "system"))
            gIds[g["name"] as String] = ref.id
        }

        // Helper for players
        fun addPlayerToBatch(name: String, country: String, bat: String, bowl: String): String {
            val ref = db.collection(Col.PLAYERS).document()
            batch.set(ref, mapOf(
                "id" to ref.id, "name" to name, "country" to country,
                "battingStyle" to bat, "bowlingStyle" to bowl, "addedBy" to "system"
            ))
            return ref.id
        }

        // Helper for performances
        fun addPerfToBatch(pid: String, gid: String, date: String, opp: String, fmt: String,
                            runs: Int, balls: Int, fours: Int, sixes: Int,
                            wkts: Int = 0, overs: Double = 0.0, rc: Int = 0) {
            val ref = db.collection(Col.PERF).document()
            batch.set(ref, mapOf(
                "id" to ref.id, "playerId" to pid, "groundId" to gid,
                "matchDate" to date, "opposition" to opp, "format" to fmt,
                "runs" to runs, "ballsFaced" to balls, "fours" to fours, "sixes" to sixes,
                "wickets" to wkts, "overs" to overs, "runsConceded" to rc,
                "catches" to 0, "runOuts" to 0, "stumpings" to 0,
                "maidens" to 0, "dismissalType" to "bowled", "addedBy" to "system"
            ))
        }

        // Players (Sampling 30 for the first batch to stay under limit)
        val kohli = addPlayerToBatch("Virat Kohli", "India", "Right-hand bat", "Right-arm medium")
        val rohit = addPlayerToBatch("Rohit Sharma", "India", "Right-hand bat", "Right-arm off-break")
        val bumrah = addPlayerToBatch("Jasprit Bumrah", "India", "Right-hand bat", "Right-arm fast")
        val shakib = addPlayerToBatch("Shakib Al Hasan", "Bangladesh", "Left-hand bat", "Left-arm spin")
        val smith = addPlayerToBatch("Steve Smith", "Australia", "Right-hand bat", "Right-arm leg-break")
        val babar = addPlayerToBatch("Babar Azam", "Pakistan", "Right-hand bat", "Right-arm medium")
        val root = addPlayerToBatch("Joe Root", "England", "Right-hand bat", "Right-arm off-break")
        val williamson = addPlayerToBatch("Kane Williamson", "New Zealand", "Right-hand bat", "Right-arm off-break")
        val rashid = addPlayerToBatch("Rashid Khan", "Afghanistan", "Right-hand bat", "Right-arm leg-break")
        
        // Add some more to make it substantial
        addPlayerToBatch("Hardik Pandya", "India", "Right-hand bat", "Right-arm fast-medium")
        addPlayerToBatch("Mushfiqur Rahim", "Bangladesh", "Right-hand bat", "Wicket-keeper")
        addPlayerToBatch("Pat Cummins", "Australia", "Right-hand bat", "Right-arm fast")
        addPlayerToBatch("Mohammad Rizwan", "Pakistan", "Right-hand bat", "Wicket-keeper")
        addPlayerToBatch("Ben Stokes", "England", "Left-hand bat", "Right-arm fast-medium")

        // Performances
        val wank = gIds["Wankhede Stadium"]!!
        val shere = gIds["Shere Bangla Stadium"]!!
        val mcg = gIds["MCG"]!!
        val lords = gIds["Lord's"]!!

        addPerfToBatch(kohli, wank, "2024-03-10", "Australia", "ODI", 112, 105, 10, 2)
        addPerfToBatch(shakib, shere, "2024-04-15", "India", "Test", 65, 120, 7, 0, 4, 25.0, 88)
        addPerfToBatch(smith, mcg, "2024-01-20", "West Indies", "Test", 145, 250, 18, 0)
        addPerfToBatch(babar, lords, "2024-06-12", "England", "ODI", 82, 90, 8, 2)

        try {
            Log.d(TAG, "Committing batch...")
            batch.commit().await()
            Log.d(TAG, "Seeding complete.")
        } catch (e: Exception) {
            Log.e(TAG, "Batch commit failed", e)
        }
    }
}
