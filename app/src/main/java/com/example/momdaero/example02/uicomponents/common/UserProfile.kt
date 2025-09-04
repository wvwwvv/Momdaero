package com.example.momdaero.example02.uicomponents.common

// 사용자 정보를 담을 데이터 클래스
data class UserProfile(
    val name: String = "",
    val phoneNumber: String = "",
    val passwordHash: String = "",
    val parent: Boolean = true,
    val opponentPhoneNumber: String = "0"
)
