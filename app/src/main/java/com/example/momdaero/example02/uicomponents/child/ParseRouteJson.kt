package com.example.momdaero.example02.uicomponents.child

import android.content.Context
import android.util.Log
import com.example.momdaero.example02.model.RouteData
import com.example.momdaero.example02.model.Waypoint
import com.google.android.gms.maps.model.LatLng
import org.json.JSONObject


//Json 파싱
fun parseRouteJson(json: String): RouteData? {
    return try {
        val obj = JSONObject(json)
        val route = obj.getJSONArray("routes").getJSONObject(0)

        val geometry = route.getJSONObject("geometry").getJSONArray("coordinates")
        val path = mutableListOf<LatLng>()
        for (i in 0 until geometry.length()) {
            val coord = geometry.getJSONArray(i)
            path.add(LatLng(coord.getDouble(1), coord.getDouble(0)))
        }

        val waypointsJson = obj.getJSONArray("waypoints")
        val waypoints = mutableListOf<Waypoint>()
        for (i in 0 until waypointsJson.length()) {
            val wp = waypointsJson.getJSONObject(i)
            val coord = wp.getJSONArray("location")
            waypoints.add(
                Waypoint(
                    latLng = LatLng(coord.getDouble(1), coord.getDouble(0)),
                    name = wp.optString("name", "")
                )
            )
        }

        RouteData(path = path, waypoints = waypoints)
    } catch (e: Exception) {
        Log.e("RouteParse", "JSON 파싱 실패: ${e.message}")
        null
    }
}


//테스트용 - 기존에 저장된 json 파일로 테스트
fun loadRouteDataFromAssets(context: Context): RouteData? {
    return try {
        val inputStream = context.assets.open("route1.json")
        val json = inputStream.bufferedReader().use { it.readText() }
        parseRouteJson(json)
    } catch (e: Exception) {
        Log.e("RouteLoad", "JSON 로드 실패: ${e.message}")
        null
    }
}