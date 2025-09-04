package com.example.momdaero.example02.uicomponents.child

import androidx.compose.runtime.Composable
import com.example.momdaero.R
import com.example.momdaero.example02.model.RouteData
import com.google.android.gms.maps.model.BitmapDescriptorFactory
import com.google.android.gms.maps.model.LatLng
import com.google.maps.android.compose.Marker
import com.google.maps.android.compose.MarkerState


@Composable
fun drawMarkers(routeData: RouteData) {
    routeData.waypoints.forEachIndexed { index, waypoint ->
        val icon = when (index) {
            0 -> BitmapDescriptorFactory.fromResource(R.drawable.marker_start)
            routeData.waypoints.lastIndex -> BitmapDescriptorFactory.fromResource(R.drawable.marker_destination)
            else -> {
                val resId = when (index) {
                    1 -> R.drawable.marker_waypoint1
                    2 -> R.drawable.marker_waypoint2
                    3 -> R.drawable.marker_waypoint3
                    4 -> R.drawable.marker_waypoint4
                    5 -> R.drawable.marker_waypoint5
                    else -> R.drawable.marker_waypoint1
                }
                BitmapDescriptorFactory.fromResource(resId)
            }
        }

        Marker(
            state = MarkerState(position = waypoint.latLng),
            title = waypoint.name.ifBlank { "경유지 ${index}" },
            icon = icon
        )
    }
}

//경로의 좌상단 ~ 우하단 좌표 구하기
fun calculateBoundingCorners(path: List<LatLng>): List<LatLng> {
    if (path.isEmpty()) return emptyList()

    var minLat = Double.MAX_VALUE
    var maxLat = -Double.MAX_VALUE
    var minLng = Double.MAX_VALUE
    var maxLng = -Double.MAX_VALUE

    for (point in path) {
        minLat = minOf(minLat, point.latitude)
        maxLat = maxOf(maxLat, point.latitude)
        minLng = minOf(minLng, point.longitude)
        maxLng = maxOf(maxLng, point.longitude)
    }

    val nw = LatLng(maxLat, minLng) // 좌상단
    val ne = LatLng(maxLat, maxLng) // 우상단
    val se = LatLng(minLat, maxLng) // 우하단
    val sw = LatLng(minLat, minLng) // 좌하단

    return listOf(nw, ne, se, sw)
}

//경로 포함하는 직사각형 4개의 꼭짓점 지도에 표시
@Composable
fun drawBoundingBoxMarkers(corners: List<LatLng>) {
    corners.forEachIndexed { index, point ->
        Marker(
            state = MarkerState(position = point),
            title = "Box ${index + 1}",
            icon = BitmapDescriptorFactory.defaultMarker(BitmapDescriptorFactory.HUE_RED)
        )
    }
}