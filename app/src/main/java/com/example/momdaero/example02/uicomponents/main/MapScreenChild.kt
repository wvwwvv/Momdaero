    // 기존에 정의되어 있는 데이터 모델 및 헬퍼 함수들
    // parseRouteJson, drawMarkers, loadEmergencyBellsFromAssets, calculateBoundingCorners,
    // filterBellsInBounds, drawEmergencyBells, NavigationModeBanner,
    // RouteCompleteDialog, RouteCancelledDialog 등은 동일하게 유지합니다.

    package com.example.momdaero.example02.uicomponents.main


    import android.Manifest
    import android.annotation.SuppressLint
    import android.content.pm.PackageManager
    import android.graphics.BitmapFactory
    import android.os.Looper
    import android.util.Log
    import androidx.activity.compose.rememberLauncherForActivityResult
    import androidx.activity.result.contract.ActivityResultContracts
    import androidx.compose.foundation.layout.Box
    import androidx.compose.foundation.layout.fillMaxSize
    import androidx.compose.foundation.layout.padding
    import androidx.compose.runtime.Composable
    import androidx.compose.runtime.LaunchedEffect
    import androidx.compose.runtime.getValue
    import androidx.compose.runtime.mutableStateOf
    import androidx.compose.runtime.remember
    import androidx.compose.runtime.rememberUpdatedState
    import androidx.compose.runtime.setValue
    import androidx.compose.ui.Modifier
    import androidx.compose.ui.graphics.Color
    import androidx.compose.ui.platform.LocalContext
    import androidx.compose.ui.unit.dp
    import androidx.core.content.ContextCompat
    import com.example.momdaero.R
    import com.example.momdaero.example02.model.RouteData
    import com.example.momdaero.example02.model.User
    import com.example.momdaero.example02.uicomponents.child.NavigationModeBanner
    import com.example.momdaero.example02.uicomponents.child.RouteCancelledDialog
    import com.example.momdaero.example02.uicomponents.child.RouteCompleteDialog
    import com.example.momdaero.example02.uicomponents.child.calculateBoundingCorners
    import com.example.momdaero.example02.uicomponents.child.deleteLocationFromFirebase
    import com.example.momdaero.example02.uicomponents.child.drawEmergencyBells
    import com.example.momdaero.example02.uicomponents.child.drawMarkers
    import com.example.momdaero.example02.uicomponents.child.filterBellsInBounds
    import com.example.momdaero.example02.uicomponents.child.getLastKnownLocation
    import com.example.momdaero.example02.uicomponents.child.loadEmergencyBellsFromAssets
    import com.example.momdaero.example02.uicomponents.child.parseRouteJson
    import com.example.momdaero.example02.uicomponents.child.updateLocationToFirebase
    import com.google.android.gms.location.LocationCallback
    import com.google.android.gms.location.LocationRequest
    import com.google.android.gms.location.LocationResult
    import com.google.android.gms.location.LocationServices
    import com.google.android.gms.location.Priority
    import com.google.android.gms.maps.CameraUpdateFactory
    import com.google.android.gms.maps.model.BitmapDescriptorFactory
    import com.google.android.gms.maps.model.LatLng
    import com.google.firebase.database.DataSnapshot
    import com.google.firebase.database.DatabaseError
    import com.google.firebase.database.FirebaseDatabase
    import com.google.firebase.database.ValueEventListener
    import com.google.firebase.database.ktx.database
    import com.google.firebase.ktx.Firebase
    import com.google.maps.android.compose.Circle
    import com.google.maps.android.compose.GoogleMap
    import com.google.maps.android.compose.Marker
    import com.google.maps.android.compose.MarkerState
    import com.google.maps.android.compose.Polyline
    import com.google.maps.android.compose.rememberCameraPositionState
    import kotlinx.coroutines.delay
    import kotlinx.coroutines.tasks.await
    import org.json.JSONObject


    @SuppressLint("MissingPermission")
    @Composable
    fun MapScreenChild(phoneNumber: String) {
        val context = LocalContext.current
        val fusedLocationClient = remember { LocationServices.getFusedLocationProviderClient(context) }

        val childPhone = phoneNumber
        var childUser by remember { mutableStateOf<User?>(null) }

        // 카메라 & 위치 상태
        val cameraPositionState = rememberCameraPositionState()
        val userLocation = remember { mutableStateOf<LatLng?>(null) }           // 사용자 현재 위치
        val routeData = remember { mutableStateOf<RouteData?>(null) }           // 경로 데이터
        val routePoints = remember { mutableStateOf<List<LatLng>>(emptyList()) }     // Polyline 좌표 리스트
        val showCancelMessage = remember { mutableStateOf(false) }              // 부모 취소 시 메시지
        val showCompletionDialog = remember { mutableStateOf(false) }           // 목적지 도착 시 메시지
        val didMoveCameraInitially = remember { mutableStateOf(false) }         // 최초 카메라 이동 여부

        // 권한 요청 상태
        val permission = Manifest.permission.ACCESS_FINE_LOCATION
        val permissionGranted = remember {
            mutableStateOf(
                ContextCompat.checkSelfPermission(context, permission)
                        == PackageManager.PERMISSION_GRANTED
            )
        }
        val launcher = rememberLauncherForActivityResult(
            contract = ActivityResultContracts.RequestPermission()
        ) { granted -> permissionGranted.value = granted }

        // 위치 콜백
        val locationCallback = rememberUpdatedState(object : LocationCallback() {
            override fun onLocationResult(result: LocationResult) {
                result.lastLocation?.let { loc ->
                    userLocation.value = LatLng(loc.latitude, loc.longitude)
                }
            }
        })

        // 앱 시작 시 권한 요청
        LaunchedEffect(Unit) {
            if (!permissionGranted.value) {
                launcher.launch(permission)
            }
        }

        // 권한 허용되면 마지막 위치 조회 및 실시간 업데이트 시작
        LaunchedEffect(permissionGranted.value) {
            if (permissionGranted.value) {
                // 마지막 알려진 위치 가져오기
                getLastKnownLocation(fusedLocationClient) { loc ->
                    loc?.let {
                        userLocation.value = it
                        cameraPositionState.move(CameraUpdateFactory.newLatLngZoom(it, 15f))
                        didMoveCameraInitially.value = true
                    }
                }
                // 위치 업데이트 요청
                val request = LocationRequest.Builder(Priority.PRIORITY_HIGH_ACCURACY, 3000L).build()
                fusedLocationClient.requestLocationUpdates(
                    request,
                    locationCallback.value,
                    Looper.getMainLooper()
                )
            }
        }

        // 자식 유저 정보 로드
        LaunchedEffect(childPhone) {
            try {
                val userRef = Firebase.database.getReference("users/$childPhone")
                val snap = userRef.get().await()
                childUser = snap.getValue(User::class.java)
            } catch (e: Exception) {
                Log.e("LoadChildUser", "유저 정보 로드 실패: ${e.message}")
            }
            Log.d("LoadChildUser", "childUser: $childUser")
        }

        // Firebase에서 경로 감지 - 경로 삭제 또는 생성 시 routeData, routePoints 상태 변경
        LaunchedEffect(childUser) {
            childUser?.opponentPhoneNumber?.let { parentPhone ->
                val database = FirebaseDatabase.getInstance()
                val routeRef = database.getReference("routes/$parentPhone")
                routeRef.addValueEventListener(object : ValueEventListener {
                    override fun onDataChange(snapshot: DataSnapshot) {
                        if (!snapshot.exists()) {
                            // 부모가 경로를 취소했을 때
                            if (routeData.value != null) {
                                routeData.value = null
                                routePoints.value = emptyList()
                                showCancelMessage.value = true

                                // arrived 필드를 false로 업데이트
                                FirebaseDatabase.getInstance()
                                    .getReference("location/$parentPhone/arrived")
                                    .setValue(false)
                                    .addOnFailureListener { e ->
                                        Log.e("SetArrivedFlag", "arrived 업데이트 실패: ${e.message}")
                                    }
                            }
                            return
                        }
                        try {
                            val raw = snapshot.value
                            val json = when (raw) {
                                is String -> raw
                                is Map<*, *> -> JSONObject(raw).toString()
                                else -> return
                            }
                            val route = parseRouteJson(json)
                            routeData.value = route
                            routePoints.value = route?.path ?: emptyList()
                        } catch (e: Exception) {
                            Log.e("Firebase", "파싱 오류: ${e.message}")
                        }
                    }

                    override fun onCancelled(error: DatabaseError) {
                        Log.e("Firebase", "실시간 감지 실패: ${error.message}")
                    }
                })
            }
        }

        // 사용자 위치 변경 시 카메라 이동, 도착 여부 판단 (1초마다)
        LaunchedEffect(routeData.value) {
            while (true) {
                delay(1000L) // 1초마다 체크

                val loc = userLocation.value
                val opponentPhone = childUser?.opponentPhoneNumber
                val destination = routeData.value?.waypoints?.last()?.latLng

                if (loc != null && opponentPhone != null && destination != null) {
                    val distance = calculateDistanceInMeters(loc, destination)
                    Log.d("DistanceCheck", "거리: $distance m")

                    if (distance <= 15f) {
                        // 목적지 도착 시
                        showCompletionDialog.value = true

                        // Firebase의 routes 노드를 삭제
                        FirebaseDatabase.getInstance()
                            .getReference("routes/$opponentPhone")
                            .setValue(null)

                        // arrived 필드를 true로 업데이트
                        FirebaseDatabase.getInstance()
                            .getReference("location/$opponentPhone/arrived")
                            .setValue(true)
                            .addOnFailureListener { e ->
                                Log.e("SetArrivedFlag", "arrived 업데이트 실패: ${e.message}")
                            }

                        routePoints.value = emptyList()
                        routeData.value = null
                        break // 반복 종료
                    } else {
                        // 목적지까지 아직 도착 전: 위치 업데이트
                        updateLocationToFirebase(opponentPhone, loc)
                    }
                }
            }
        }

        // Compose 지도 UI
        Box(modifier = Modifier.fillMaxSize()) {
            GoogleMap(
                modifier = Modifier.fillMaxSize(),
                cameraPositionState = cameraPositionState,
            ) {
                // 내 위치 마커 + Circle
                val resources = context.resources
                userLocation.value?.let { loc ->
                    Marker(
                        state = MarkerState(loc),
                        title = "내 위치",
                        icon = BitmapDescriptorFactory.fromBitmap(
                            BitmapFactory.decodeResource(resources, R.drawable.marker_child)
                        )
                    )
                    Circle(
                        center = loc,
                        radius = 15.0,
                        strokeColor = Color.Blue,
                        strokeWidth = 2f,
                        fillColor = Color(0x550000FF)
                    )
                }

                // 경로 및 비상벨 표시
                routeData.value?.let { data ->
                    drawMarkers(data)
                    if (data.path.isNotEmpty()) {
                        Polyline(points = data.path, color = Color.Blue, width = 10f)
                        val bells = loadEmergencyBellsFromAssets(context)
                        val bounds = calculateBoundingCorners(data.path)
                        val filtered = filterBellsInBounds(bells, bounds[0], bounds[2])
                        drawEmergencyBells(filtered)
                    }
                }
            }
        }

        NavigationModeBanner(modifier = Modifier.padding(16.dp)) // 좌상단 텍스트
        if (showCompletionDialog.value) {
            RouteCompleteDialog { showCompletionDialog.value = false }
        }
        if (showCancelMessage.value) {
            RouteCancelledDialog { showCancelMessage.value = false }
        }
    }

    // 현재 위치와 도착지 간 거리(m)를 계산
    fun calculateDistanceInMeters(loc1: LatLng, loc2: LatLng): Float {
        val results = FloatArray(1)
        android.location.Location.distanceBetween(
            loc1.latitude, loc1.longitude,
            loc2.latitude, loc2.longitude,
            results
        )
        return results[0]
    }