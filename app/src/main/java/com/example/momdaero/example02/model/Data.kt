package com.example.momdaero.example02.model

import com.google.android.gms.maps.model.LatLng

// Firebase에 저장된 구조와 동일하게
data class User(
    val parent: Boolean = false,
    val name: String = "",
    val opponentPhoneNumber: String = "",
    val passwordHash: String = "",
    val phoneNumber: String = ""
)

// 경로 전체 정보
data class RouteData(
    val path: List<LatLng>, //polyline으로 그릴 경로 좌표들의 리스트
    val waypoints: List<Waypoint> //출발지, 경유지, 도착지 정보를 담은 리스트
)

data class Waypoint(
    val latLng: LatLng, //위도, 경도
    val name: String //지점 이름
)

data class EmergencyBell(
    val latitude: Double, //위도
    val longitude: Double //경도
)
//자식 위치와 도착여부
data class LocationData(
    val latLng: LatLng?,
    val arrived: Boolean
)