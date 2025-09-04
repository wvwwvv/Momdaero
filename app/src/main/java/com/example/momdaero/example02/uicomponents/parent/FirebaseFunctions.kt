package com.example.momdaero.example02.uicomponents.parent

import android.util.Log
import com.example.momdaero.example02.model.LocationData
import com.google.android.gms.maps.model.LatLng
import com.google.firebase.database.DataSnapshot
import com.google.firebase.database.DatabaseError
import com.google.firebase.database.FirebaseDatabase
import com.google.firebase.database.ValueEventListener
import kotlinx.coroutines.tasks.await
import org.json.JSONObject
import kotlin.coroutines.resume
import kotlin.coroutines.suspendCoroutine

fun fetchLocationDataFromFirebase(
    phoneNumber: String,
    onResult: (LocationData) -> Unit
) {
    val database = FirebaseDatabase.getInstance().reference
    val locationRef = database.child("users").child(phoneNumber).child("location")

    locationRef.addListenerForSingleValueEvent(object : ValueEventListener {
        override fun onDataChange(snapshot: DataSnapshot) {
            val lat = snapshot.child("latitude").getValue(Double::class.java)
            val lng = snapshot.child("longitude").getValue(Double::class.java)
            val arrived = snapshot.child("arrived").getValue(Boolean::class.java) ?: false

            val latLng = if (lat != null && lng != null) LatLng(lat, lng) else null
            onResult(LocationData(latLng, arrived))
        }

        override fun onCancelled(error: DatabaseError) {
            Log.e("Firebase", "Failed to load location", error.toException())
            onResult(LocationData(null, false))
        }
    })
}

suspend fun fetchLocationDataSuspend(phoneNumber: String): LocationData =
    suspendCoroutine { cont ->
        fetchLocationDataFromFirebase(phoneNumber) { locationData ->
            cont.resume(locationData)
        }
    }
fun sendRouteToFirebase(
    parentPhoneNumber: String,
    routeJson: String
) {
    val db = FirebaseDatabase.getInstance().getReference("routes")
    db.child(parentPhoneNumber)
        .setValue(routeJson)
        .addOnSuccessListener {
            Log.d("FIREBASE_ROUTE", "저장 성공")
        }
        .addOnFailureListener {
            Log.e("FIREBASE_ROUTE", "저장 실패", it)
        }
}

fun parseRouteJsonAndUpdateState(
    jsonStr: String,
    onUpdate: (
        start: LatLng?,
        end: LatLng?,
        waypoints: List<LatLng>,
        routePoints: List<LatLng>
    ) -> Unit
) {
    try {
        val json = JSONObject(jsonStr)

        val geometry = json
            .getJSONArray("routes")
            .getJSONObject(0)
            .getJSONObject("geometry")
            .getJSONArray("coordinates")

        val routePoints = mutableListOf<LatLng>()
        for (i in 0 until geometry.length()) {
            val coord = geometry.getJSONArray(i)
            val lng = coord.getDouble(0)
            val lat = coord.getDouble(1)
            routePoints.add(LatLng(lat, lng))
        }

        val waypointArray = json.getJSONArray("waypoints")
        val wpList = mutableListOf<LatLng>()
        for (i in 0 until waypointArray.length()) {
            val wp = waypointArray.getJSONObject(i)
            val loc = wp.getJSONArray("location")
            val lng = loc.getDouble(0)
            val lat = loc.getDouble(1)
            wpList.add(LatLng(lat, lng))
        }

        val start = wpList.firstOrNull()
        val end = wpList.lastOrNull()
        val mids = wpList.drop(1).dropLast(1)

        onUpdate(start, end, mids, routePoints)

    } catch (e: Exception) {
        Log.e("Firebase", "경로 파싱 실패: ${e.message}")
    }
}
suspend fun getOpponentPhoneNumber(phoneNum: String): String? {
    val db = FirebaseDatabase.getInstance()
    val ref = db.getReference("users").child(phoneNum).child("opponentPhoneNumber")

    return try {
        val snapshot = ref.get().await()
        snapshot.getValue(String::class.java)
    } catch (e: Exception) {
        e.printStackTrace()
        null
    }
}