package com.example.momdaero.example02.uicomponents.common

import com.google.firebase.database.DatabaseReference
import com.google.firebase.database.ktx.database
import com.google.firebase.ktx.Firebase

object FirebaseUtils {
    private val database = Firebase.database
    val usersRef: DatabaseReference = database.getReference("users")
    
    fun getUserId(phoneNumber: String): String {
        return phoneNumber.replace(Regex("[^0-9]"), "")
    }
    
    fun createUserProfile(
        name: String,
        phoneNumber: String,
        password: String,
        isParent: Boolean = true
    ): UserProfile {
        return UserProfile(
            name = name,
            phoneNumber = phoneNumber,
            passwordHash = password, // 실제로는 해시화해야 함
            parent = isParent,
            opponentPhoneNumber = "0"
        )
    }
}
