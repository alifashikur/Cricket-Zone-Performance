package com.cricketzone.performance.data.repository

import com.cricketzone.performance.data.model.UserProfile
import com.cricketzone.performance.util.AuthManager
import com.cricketzone.performance.util.Col
import com.cricketzone.performance.util.FirebaseHelper
import com.cricketzone.performance.util.Role
import com.google.firebase.auth.userProfileChangeRequest
import kotlinx.coroutines.tasks.await
import kotlinx.coroutines.withTimeoutOrNull

class AuthRepository {
    private val auth = FirebaseHelper.auth
    private val db = FirebaseHelper.db

    // প্রোফাইল রিকভারি লজিক: ডাটাবেস কাজ না করলে এখান থেকে তথ্য নিবে
    private fun getProfileFromAuth(): UserProfile {
        val user = auth.currentUser ?: return UserProfile()
        val meta = user.displayName ?: ""
        val parts = meta.split("|")
        
        val name = parts.getOrNull(0) ?: "User"
        val role = parts.getOrNull(1) ?: (if (user.email?.contains("admin") == true) Role.ADMIN else Role.VIEWER)
        val country = parts.getOrNull(2) ?: ""

        return UserProfile(
            uid = user.uid,
            email = user.email ?: "",
            fullName = name,
            role = role,
            assignedCountry = country,
            isActive = true,
            status = "approved"
        )
    }

    suspend fun signIn(email: String, pass: String): Result<UserProfile> {
        return try {
            val r = auth.signInWithEmailAndPassword(email, pass).await()
            val uid = r.user!!.uid
            
            val p = try {
                // ১. ডাটাবেস থেকে চেষ্টা করো
                val doc = withTimeoutOrNull(3000) { db.collection(Col.USERS).document(uid).get().await() }
                if (doc != null && doc.exists()) {
                    doc.toObject(UserProfile::class.java)!!.copy(uid = uid)
                } else {
                    // ২. ডাটাবেসে না থাকলে প্রোফাইল মেমোরি থেকে নাও
                    getProfileFromAuth()
                }
            } catch (e: Exception) {
                // ৩. এরর হলে প্রোফাইল মেমোরি থেকে নাও
                getProfileFromAuth()
            }
            
            AuthManager.profile = p
            Result.success(p)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun signUp(email: String, pass: String, name: String, role: String, country: String): Result<UserProfile> {
        return try {
            val r = auth.createUserWithEmailAndPassword(email, pass).await()
            val uid = r.user!!.uid
            
            // গুরুত্বপূর্ণ: রোল এবং দেশের নাম অ্যাকাউন্টের সাথে পার্মানেন্টলি গেঁথে দেওয়া হচ্ছে
            val profileUpdates = userProfileChangeRequest {
                displayName = "$name|$role|$country"
            }
            r.user!!.updateProfile(profileUpdates).await()

            val p = UserProfile(
                uid = uid,
                email = email,
                fullName = name,
                role = role,
                assignedCountry = country,
                isActive = true,
                status = "approved"
            )
            
            // ডাটাবেসেও ব্যাকআপ হিসেবে সেভ করা হচ্ছে
            try {
                withTimeoutOrNull(3000) {
                    db.collection(Col.USERS).document(uid).set(p).await()
                }
            } catch (e: Exception) {}
            
            AuthManager.profile = p
            Result.success(p)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    fun signOut() {
        auth.signOut()
        AuthManager.clear()
    }

    suspend fun restoreSession(): UserProfile? {
        if (auth.currentUser == null) return null
        val p = getProfileFromAuth()
        AuthManager.profile = p
        return p
    }
}
