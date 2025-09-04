package com.example.momdaero.example02.uicomponents.child

import android.annotation.SuppressLint
import android.util.Log
import com.google.android.gms.location.FusedLocationProviderClient
import com.google.android.gms.maps.model.LatLng
import com.google.firebase.database.DataSnapshot
import com.google.firebase.database.DatabaseError
import com.google.firebase.database.FirebaseDatabase
import com.google.firebase.database.ValueEventListener

// 화면 초기화 시 사용. 위치가 있으면 LatLng로 콜백
@SuppressLint("MissingPermission")
fun getLastKnownLocation(
    client: FusedLocationProviderClient,
    callback: (LatLng?) -> Unit
) {
    client.lastLocation.addOnSuccessListener { location ->
        if (location != null) {
            callback(LatLng(location.latitude, location.longitude))
        } else {
            callback(null)
        }
    }.addOnFailureListener {
        callback(null)
    }
}

// location 업데이트 (기존 arrived 값을 보존하면서 latitude/longitude만 변경)
fun updateLocationToFirebase(opponentPhone: String, location: LatLng?) {
    if (location == null) return

    val db = FirebaseDatabase.getInstance().reference
    val locationRef = db.child("location").child(opponentPhone)

    // 현재 노드에서 arrived 값을 읽어온 뒤, latitude/longitude와 함께 다시 씁니다.
    locationRef.addListenerForSingleValueEvent(object : ValueEventListener {
        override fun onDataChange(snapshot: DataSnapshot) {
            // snapshot.value가 Map 형태라면 arrived 값을 추출
            val currentMap = snapshot.getValue() as? Map<*, *>
            val arrivedValue = (currentMap?.get("arrived") as? Boolean) ?: false

            // 기존 arrived 값을 보존하면서 새 데이터 구성
            val newData = mapOf(
                "latitude"  to location.latitude,
                "longitude" to location.longitude,
                "arrived"   to arrivedValue
            )
            locationRef.setValue(newData)
        }

        override fun onCancelled(error: DatabaseError) {
            // 읽기 실패 시 로그를 출력
            Log.e("updateLocationToFirebase", "arrived 읽기 실패: ${error.message}")
        }
    })
}

// location 삭제
fun deleteLocationFromFirebase(opponentPhone: String) {
    val db = FirebaseDatabase.getInstance().reference
    db.child("location").child(opponentPhone).removeValue()
}
