package com.example.momdaero.example02.uicomponents.child

import android.content.Context
import android.util.Log
import androidx.compose.runtime.Composable
import com.example.momdaero.R
import com.example.momdaero.example02.model.EmergencyBell
import com.google.android.gms.maps.model.BitmapDescriptorFactory
import com.google.android.gms.maps.model.LatLng
import com.google.maps.android.compose.Marker
import com.google.maps.android.compose.MarkerState
import org.json.JSONArray

//비상벨 위치 로딩
fun loadEmergencyBellsFromAssets(context: Context): List<EmergencyBell> {
    return try {
        val inputStream = context.assets.open("emergency_bells.json")
        val json = inputStream.bufferedReader().use { it.readText() }
        val array = JSONArray(json)
        val list = mutableListOf<EmergencyBell>()
        for (i in 0 until array.length()) {
            val obj = array.getJSONObject(i)
            list.add(
                EmergencyBell(
                    latitude = obj.getDouble("latitude"),
                    longitude = obj.getDouble("longitude")
                )
            )
        }
        list
    } catch (e: Exception) {
        Log.e("EmergencyLoad", "로딩 실패: ${e.message}")
        emptyList()
    }
}

//경로 내의 비상벨 필터링
fun filterBellsInBounds(bells: List<EmergencyBell>, nw: LatLng, se: LatLng): List<LatLng> {
    return bells.map { LatLng(it.latitude, it.longitude) }.filter { point ->
        point.latitude <= nw.latitude && point.latitude >= se.latitude &&
                point.longitude >= nw.longitude && point.longitude <= se.longitude
    }
}

//비상벨 지도에 표시
@Composable
fun drawEmergencyBells(points: List<LatLng>) {
    points.forEach { latLng ->
        Marker(
            state = MarkerState(position = latLng),
            title = "비상벨",
            icon = BitmapDescriptorFactory.fromResource(R.drawable.marker_emergencybell)
        )
    }
}