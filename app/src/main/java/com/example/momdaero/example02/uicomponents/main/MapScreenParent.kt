package com.example.momdaero.example02.uicomponents.main

import android.annotation.SuppressLint
import android.content.Context
import android.graphics.BitmapFactory
import android.util.Log
import android.widget.Toast
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.MutableState
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.momdaero.R
import com.example.momdaero.example02.uicomponents.parent.InstructionText
import com.example.momdaero.example02.uicomponents.parent.ParentUiViewModel
import com.example.momdaero.example02.uicomponents.parent.SendRouteConfirmDialog
import com.example.momdaero.example02.uicomponents.parent.childArrivedDialog
import com.example.momdaero.example02.uicomponents.parent.getBoundingBox
import com.example.momdaero.example02.uicomponents.parent.getOpponentPhoneNumber
import com.example.momdaero.example02.uicomponents.parent.getRoutePolylineFromMapbox
import com.example.momdaero.example02.uicomponents.parent.loadEmergencyPointsFromRaw
import com.example.momdaero.example02.uicomponents.parent.parseRouteJsonAndUpdateState
import com.example.momdaero.example02.uicomponents.parent.sendRouteToFirebase
import com.google.android.gms.maps.model.BitmapDescriptorFactory
import com.google.android.gms.maps.model.CameraPosition
import com.google.android.gms.maps.model.LatLng
import com.google.firebase.database.DataSnapshot
import com.google.firebase.database.DatabaseError
import com.google.firebase.database.FirebaseDatabase
import com.google.firebase.database.ValueEventListener
import com.google.maps.android.compose.GoogleMap
import com.google.maps.android.compose.Marker
import com.google.maps.android.compose.MarkerState
import com.google.maps.android.compose.Polyline
import com.google.maps.android.compose.rememberCameraPositionState
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlinx.coroutines.tasks.await
import kotlinx.coroutines.withContext
import okhttp3.OkHttpClient
import okhttp3.Request
import org.json.JSONArray
import org.json.JSONObject
import kotlin.coroutines.resume
import kotlin.coroutines.suspendCoroutine

@SuppressLint("CoroutineCreationDuringComposition")
@Composable
fun MapScreenParent(phoneNumber: String, viewModel: ParentUiViewModel = viewModel()) {
    val context = LocalContext.current
    val isAddingRoute by viewModel.isAddingRoute.collectAsState()                                                       // 경로 생성 버튼 활성화
    val confirmRoute by viewModel.confirmRoute.collectAsState()                                                         // 경로 전송 버튼 활성화
    val routeInProgress by viewModel.routeInProgress.collectAsState()                                                   // 경로 취소 버튼 활성화
    val coroutineScope = rememberCoroutineScope()

    var startMarkerPosition by remember { mutableStateOf<LatLng?>(null) }                                          // 경로 관련 정보들
    var endMarkerPosition by remember { mutableStateOf<LatLng?>(null) }
    var routePoints by remember { mutableStateOf<List<LatLng>>(emptyList()) }
    val rawJson = StringBuilder()
    val waypoints = remember { mutableStateListOf<LatLng>() }

    val mapboxToken = "pk.eyJ1Ijoia2thbmc1NDMwIiwiYSI6ImNtYXFpZ2JqZzAwYjUybHBxajZqaG83YXUifQ.07YqAYk3Oad8XSYzCNsKIw"    // 맵박스 토큰
    val emergencyPoints = loadEmergencyPointsFromRaw(context)                                                           // 비상벨 정보
    val firebaseLocation = remember { mutableStateOf<LatLng?>(null) }                                              // 자녀 위치
    val phoneNum = phoneNumber

    val cameraPositionState = rememberCameraPositionState()
    var isCameraInitialized by remember { mutableStateOf(false) }
    var childArrived by remember { mutableStateOf(false) }                                                          // 자녀 도착 여부

    var showCompletionDialog by remember { mutableStateOf(false) }
    val updateInterval: Long = 5000                                                                                       // 자녀 위치 갱신 주기 (1000당 1초)

    suspend fun fetchInitialLocationAndLoop() {                                                                           // 갱신 주기 마다 location에서 자녀의 현 위치와 도착 여부 받아오기
        if (phoneNum != null) {
            val db = FirebaseDatabase.getInstance()

            val firstSnapshot = db.getReference("location/$phoneNum").get().await()
            val firstLat = firstSnapshot.child("latitude").getValue(Double::class.java)
            val firstLng = firstSnapshot.child("longitude").getValue(Double::class.java)
            val firstArrived = firstSnapshot.child("arrived").getValue(Boolean::class.java) ?: false

            if (firstLat != null && firstLng != null) {
                val firstLatLng = LatLng(firstLat, firstLng)
                firebaseLocation.value = firstLatLng
                childArrived = firstArrived
                cameraPositionState.position = CameraPosition.fromLatLngZoom(firstLatLng, 16f)
                isCameraInitialized = true
            }

            while (true) {
                val snapshot = db.getReference("location/$phoneNum").get().await()
                val lat = snapshot.child("latitude").getValue(Double::class.java)
                val lng = snapshot.child("longitude").getValue(Double::class.java)
                val arrived = snapshot.child("arrived").getValue(Boolean::class.java) ?: false

                if (lat != null && lng != null) {
                    firebaseLocation.value = LatLng(lat, lng)
                    childArrived = arrived
                }

                delay(updateInterval)
            }
        }
    }

    fun handleChildArrival() {                                                                                          // 자녀가 도착했을 때 경로 초기화, 도착 안내 보내기
        if (childArrived) {
            childArrived = false
            showCompletionDialog = true
            startMarkerPosition = null
            endMarkerPosition = null
            routePoints = emptyList()
            rawJson.clear()
            waypoints.clear()
            viewModel.setRouteInProgress(false)
            val db = FirebaseDatabase.getInstance()
            db.getReference("location/$phoneNum/arrived").setValue(false)
                .addOnFailureListener {
                    Log.e("Firebase", "도착 상태 초기화 실패: ${it.message}")
                }
        }
    }

    fun fetchRouteIfExists() {                                                                                            // 진행중인 경로가 있다면 받아오기
        if (phoneNum == null) return

        val db = FirebaseDatabase.getInstance()
        db.getReference("routes/$phoneNum")
            .get()
            .addOnSuccessListener { snapshot ->
                val exists = snapshot.exists()
                viewModel.setRouteInProgress(exists)

                if (exists) {
                    val routeRef = db.getReference("routes/$phoneNum")
                    routeRef.addListenerForSingleValueEvent(object : ValueEventListener {
                        override fun onDataChange(snapshot: DataSnapshot) {
                            if (!snapshot.exists()) {
                                startMarkerPosition = null
                                endMarkerPosition = null
                                waypoints.clear()
                                routePoints = emptyList()
                                rawJson.clear()
                                return
                            }

                            val raw = snapshot.value
                            val jsonStr = when (raw) {
                                is String -> raw
                                is Map<*, *> -> JSONObject(raw).toString()
                                else -> return
                            }

                            rawJson.clear()
                            rawJson.append(jsonStr)

                            parseRouteJsonAndUpdateState(jsonStr) { start, end, mids, points ->
                                startMarkerPosition = start
                                endMarkerPosition = end
                                waypoints.clear()
                                waypoints.addAll(mids)
                                routePoints = points
                            }
                        }

                        override fun onCancelled(error: DatabaseError) {
                            Log.e("Firebase", "경로 로드 실패: ${error.message}")
                        }
                    })
                }
            }
            .addOnFailureListener {
                Log.e("Firebase", "routes 체크 실패: ${it.message}")
                viewModel.setRouteInProgress(false)
            }
    }
    LaunchedEffect(Unit) {
        fetchInitialLocationAndLoop()
    }

    LaunchedEffect(childArrived) {
        handleChildArrival()
    }

    LaunchedEffect(phoneNum) {
        fetchRouteIfExists()
    }

    Box(modifier = Modifier.fillMaxSize()) {
        GoogleMap(
            modifier = Modifier.fillMaxSize(),
            cameraPositionState = cameraPositionState,
            onMapClick = { latLng ->                                                                                    // 경로 설정 시 온클릭들
                if (isAddingRoute) {
                    coroutineScope.launch {
                        when {
                            startMarkerPosition == null -> {
                                startMarkerPosition = latLng
                                endMarkerPosition = null
                                routePoints = emptyList()
                                waypoints.clear()
                                Toast.makeText(context, "출발지 설정됨", Toast.LENGTH_SHORT).show()
                            }

                            endMarkerPosition == null -> {
                                endMarkerPosition = latLng
                                Toast.makeText(context, "도착지 설정됨", Toast.LENGTH_SHORT).show()
                            }

                            waypoints.size < 5 -> {
                                waypoints.add(latLng)
                                Toast.makeText(
                                    context,
                                    "경유지 추가 (${waypoints.size}/5)",
                                    Toast.LENGTH_SHORT
                                ).show()
                            }

                            else -> {
                                if(!routeInProgress)
                                    Toast.makeText(context, "경유지는 최대 5개까지 가능합니다", Toast.LENGTH_SHORT)
                                        .show()
                            }
                        }

                        if (startMarkerPosition != null && endMarkerPosition != null) {
                            val polyline = getRoutePolylineFromMapbox(
                                startMarkerPosition!!,
                                endMarkerPosition!!,
                                waypoints.toList(),
                                mapboxToken,
                                rawJson
                            )
                            if (!polyline.isNullOrEmpty()) {
                                val isFirstRoute = routePoints.isEmpty()
                                routePoints = polyline
                            } else {
                                Toast.makeText(context, "경로를 찾을 수 없습니다", Toast.LENGTH_SHORT).show()
                            }
                        }
                    }
                }
            }
        ) {
            val resources = context.resources
            firebaseLocation.value?.let { location ->
                Marker(
                    state = MarkerState(position = location),
                    title = "자녀 위치",
                    icon = BitmapDescriptorFactory.fromBitmap(
                        BitmapFactory.decodeResource(resources, R.drawable.marker_child))
                )
            }
            if (routePoints.isNotEmpty()) {
                Polyline(points = routePoints, color = Color.Blue, width = 10f)
                val boundingBox = getBoundingBox(routePoints)

                boundingBox?.let { (sw, ne) ->
                    val emergencyPointsInRoute = emergencyPoints.filter {
                        it.latitude in sw.latitude..ne.latitude &&
                                it.longitude in sw.longitude..ne.longitude
                    }

                    emergencyPointsInRoute.forEach { point ->
                        Marker(
                            state = MarkerState(position = point),
                            title = null,
                            icon = BitmapDescriptorFactory.fromBitmap(
                                BitmapFactory.decodeResource(resources, R.drawable.marker_emergencybell)
                            ),onClick = { true })
                    }
                }
            }

            waypoints.forEachIndexed { index, wp ->
                val iconId = when (index) {
                    0 -> R.drawable.marker_waypoint1
                    1 -> R.drawable.marker_waypoint2
                    2 -> R.drawable.marker_waypoint3
                    3 -> R.drawable.marker_waypoint4
                    4 -> R.drawable.marker_waypoint5
                    else -> R.drawable.marker_waypoint1
                }

                Marker(
                    state = MarkerState(position = wp),
                    title = "경유지 ${index + 1}",
                    icon = BitmapDescriptorFactory.fromBitmap(
                        BitmapFactory.decodeResource(resources, iconId)
                    )
                )
            }

            startMarkerPosition?.let {
                Marker(
                    state = MarkerState(position = it),
                    title = "출발지",
                    icon = BitmapDescriptorFactory.fromBitmap(
                        BitmapFactory.decodeResource(resources, R.drawable.marker_start),
                    )
                )
            }

            endMarkerPosition?.let {
                Marker(
                    state = MarkerState(position = it),
                    title = "도착지",
                    icon = BitmapDescriptorFactory.fromBitmap(
                        BitmapFactory.decodeResource(resources, R.drawable.marker_destination)
                    )
                )
            }
        }

        if (isAddingRoute && startMarkerPosition == null) {
            InstructionText("지도를 눌러 출발지를 설정하세요")
        } else if (isAddingRoute && endMarkerPosition == null) {
            InstructionText("지도를 눌러 도착지를 설정하세요")
        } else if (isAddingRoute && waypoints.size < 5) {
            InstructionText("경유지를 최대 5개까지 추가할 수 있습니다 (${waypoints.size}/5)")
        }

        if (confirmRoute && routePoints.isNotEmpty() && !routeInProgress) {
            SendRouteConfirmDialog(
                message = "경로를 전송하시겠습니까?",
                onConfirm = {
                    Toast.makeText(context, "전송 완료!", Toast.LENGTH_SHORT).show()
                    sendRouteToFirebase(
                        parentPhoneNumber = phoneNumber,
                        routeJson = rawJson.toString()
                    )
                    viewModel.setRouteInProgress(true)
                    viewModel.setIsAddingRoute(false)
                    viewModel.setConfirmRoute(false)
                },
                onDismiss = {
                    viewModel.setConfirmRoute(false)
                }
            )
        }else if(confirmRoute && routeInProgress){
            SendRouteConfirmDialog(
                message = "경로를 취소하시겠습니까?",
                onConfirm = {
                    val routeRef = FirebaseDatabase.getInstance()
                        .getReference("routes/$phoneNumber")

                    routeRef.removeValue()
                        .addOnSuccessListener {
                            Toast.makeText(context, "경로가 취소되었습니다", Toast.LENGTH_SHORT).show()
                        }
                        .addOnFailureListener {
                            Toast.makeText(context, "경로 취소 실패: ${it.message}", Toast.LENGTH_SHORT).show()
                        }
                    startMarkerPosition = null
                    endMarkerPosition = null
                    routePoints = emptyList()
                    rawJson.clear()
                    waypoints.clear()
                    viewModel.setRouteInProgress(false)
                    viewModel.setIsAddingRoute(false)
                    viewModel.setConfirmRoute(false)
                },
                onDismiss = {
                    viewModel.setConfirmRoute(false)
                }
            )
        }else{
            viewModel.setConfirmRoute(false)
        }
        if (isAddingRoute && (startMarkerPosition != null))
        {
            Button(
                onClick = {
                    when {
                        waypoints.isNotEmpty() -> {
                            waypoints.removeAt(waypoints.lastIndex)
                            Toast.makeText(context, "최근 경유지 제거됨", Toast.LENGTH_SHORT).show()
                        }

                        endMarkerPosition != null -> {
                            endMarkerPosition = null
                            Toast.makeText(context, "도착지 제거됨", Toast.LENGTH_SHORT).show()
                        }

                        startMarkerPosition != null -> {
                            startMarkerPosition = null
                            Toast.makeText(context, "출발지 제거됨", Toast.LENGTH_SHORT).show()
                        }
                    }
                    routePoints = emptyList()
                },
                modifier = Modifier
                    .align(Alignment.BottomStart)
                    .padding(16.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = Color(0xFFfe6666),
                    contentColor = Color.White
                )
            ) {
                Text("되돌리기")
                coroutineScope.launch {
                    if (startMarkerPosition != null && endMarkerPosition != null) {
                        val polyline = getRoutePolylineFromMapbox(
                            startMarkerPosition!!,
                            endMarkerPosition!!,
                            waypoints.toList(),
                            mapboxToken,
                            rawJson

                        )
                        if (!polyline.isNullOrEmpty()) {
                            routePoints = polyline
                        } else {
                            Toast.makeText(context, "경로를 찾을 수 없습니다", Toast.LENGTH_SHORT).show()
                        }
                    }
                }
            }
        }
        if (showCompletionDialog) {
            childArrivedDialog { showCompletionDialog = false } //목적지 도착시 메시지
        }
    }
}

