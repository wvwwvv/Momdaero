package com.example.momdaero.example02.uicomponents.parent

import android.content.Context
import android.util.Log
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import com.google.android.gms.maps.model.LatLng
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import okhttp3.OkHttpClient
import okhttp3.Request
import org.json.JSONArray
import org.json.JSONObject

@Composable
fun InstructionText(text: String) {
    Text(
        text = text,
        color = Color.White,
        modifier = Modifier
            .padding(top = 70.dp)
            .background(Color(0xAA000000))
            .padding(8.dp)
    )
}

fun getBoundingBox(points: List<LatLng>): Pair<LatLng, LatLng>? {
    if (points.isEmpty()) return null

    var minLat = Double.MAX_VALUE
    var maxLat = Double.MIN_VALUE
    var minLng = Double.MAX_VALUE
    var maxLng = Double.MIN_VALUE

    for (point in points) {
        if (point.latitude < minLat) minLat = point.latitude
        if (point.latitude > maxLat) maxLat = point.latitude
        if (point.longitude < minLng) minLng = point.longitude
        if (point.longitude > maxLng) maxLng = point.longitude
    }

    val southwest = LatLng(minLat, minLng)
    val northeast = LatLng(maxLat, maxLng)
    return southwest to northeast
}

fun loadEmergencyPointsFromRaw(context: Context): List<LatLng> {
    val points = mutableListOf<LatLng>()
    try {
        val inputStream = context.assets.open("emergency_bells.json")
        val jsonString = inputStream.bufferedReader().use { it.readText() }
        val jsonArray = JSONArray(jsonString)

        for (i in 0 until jsonArray.length()) {
            val obj = jsonArray.getJSONObject(i)
            val lat = obj.getDouble("latitude")
            val lng = obj.getDouble("longitude")
            points.add(LatLng(lat, lng))
        }
    } catch (e: Exception) {
        Log.e("EMERGENCY", "JSON 로딩 실패", e)
    }
    return points
}

suspend fun getRoutePolylineFromMapbox(
    start: LatLng,
    end: LatLng,
    waypoints: List<LatLng>,
    accessToken: String,
    rawJson: StringBuilder //이 파라미터에 JSON 응답을 채워 넣음
): List<LatLng>? {
    return withContext(Dispatchers.IO) {
        try {
            val allPoints = buildList {
                add(start)
                addAll(waypoints)
                add(end)
            }

            val coordinates = allPoints.joinToString(";") { "${it.longitude},${it.latitude}" }
            val url = "https://api.mapbox.com/directions/v5/mapbox/walking/$coordinates" +
                    "?geometries=geojson&access_token=$accessToken"

            Log.d("MAPBOX_URL", url)

            val client = OkHttpClient()
            val request = Request.Builder().url(url).build()
            val response = client.newCall(request).execute()
            if (!response.isSuccessful) return@withContext null

            val body = response.body?.string() ?: return@withContext null

            rawJson.clear()
            rawJson.append(body) //여기서 Json 문자열을 넣음

            val json = JSONObject(body)
            val routes = json.getJSONArray("routes")
            if (routes.length() == 0) return@withContext null

            val geometry = routes.getJSONObject(0)
                .getJSONObject("geometry")
                .getJSONArray("coordinates")

            val path = mutableListOf<LatLng>()
            for (i in 0 until geometry.length()) {
                val coord = geometry.getJSONArray(i)
                path.add(LatLng(coord.getDouble(1), coord.getDouble(0)))
            }

            path
        } catch (e: Exception) {
            Log.e("MAPBOX_ERROR", "예외 발생: ${e.message}", e)
            null
        }
    }
}