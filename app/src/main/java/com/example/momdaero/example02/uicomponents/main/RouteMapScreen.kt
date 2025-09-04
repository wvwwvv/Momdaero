package com.example.momdaero.example02.uicomponents.main

import android.util.Log
import android.widget.Toast
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Divider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavController
import androidx.navigation.compose.rememberNavController
import com.example.momdaero.R
import com.example.momdaero.example02.uicomponents.common.UserProfile
import com.example.momdaero.example02.uicomponents.parent.ParentUiViewModel
import com.example.momdaero.example02.uicomponents.parent.getOpponentPhoneNumber
import com.google.firebase.database.ktx.database
import com.google.firebase.ktx.Firebase
import kotlinx.coroutines.launch

@Composable
fun RouteMapScreen(navController: NavController, phoneNumber: String = "", parentValue: String = "true", viewModel: ParentUiViewModel = viewModel(), modifier: Modifier = Modifier) {
    var selectedTabIndex by remember { mutableIntStateOf(0) }
    
    // parentValue를 Boolean으로 변환
    val isParent = parentValue.toBoolean()

    if (!isParent) {
        MapScreenChild(phoneNumber = phoneNumber)
        return
    }
    
    // Firebase Realtime Database 참조
    val database = Firebase.database
    val usersRef = database.getReference("users")
    
    // 사용자 정보 확인 후 적절한 화면으로 이동
    fun navigateToChildScreen() {
        val userId = phoneNumber.replace(Regex("[^0-9]"), "")
        
        usersRef.child(userId)
            .get()
            .addOnSuccessListener { dataSnapshot ->
                if (dataSnapshot.exists()) {
                    val user = dataSnapshot.getValue(UserProfile::class.java)
                    if (user != null) {
                        if (user.opponentPhoneNumber == "0") {
                            // 상대(자식)가 존재하지 않음 - 어린이 계정 추가 화면으로
                            navController.navigate("ChildAccountAdd/$phoneNumber")
                            Log.d("RouteMap", "No child account found, navigating to ChildAccountAdd")
                        } else {
                            // 상대(자식)가 존재함 - 어린이 계정 수정 화면으로
                            navController.navigate("ChildAccountEdit/$phoneNumber")
                            Log.d("RouteMap", "Child account found, navigating to ChildAccountEdit")
                        }
                    }
                } else {
                    Log.e("RouteMap", "User data not found")
                }
            }
            .addOnFailureListener { e ->
                Log.e("RouteMap", "Error fetching user data", e)
            }
    }
    
    Scaffold(
        containerColor = Color.White,
        topBar = {
            Column(
                modifier = Modifier.fillMaxWidth().padding(top = 32.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Center
            ){
                Row{
                    Image(
                        painter = painterResource(id = R.drawable.logo),
                        contentDescription = "logo",
                        modifier = Modifier.size(35.dp)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = if (isParent) "보호자 모드" else "어린이 모드",
                        style = MaterialTheme.typography.headlineSmall,
                        fontWeight = FontWeight.Bold,
                        color = Color(0xFFFEADB1),
                        fontSize = 20.sp
                    )
                }

                Spacer(modifier = Modifier.height(4.dp))
                Divider(
                    color = Color(0xFFFEADB1),
                    thickness = 1.5.dp,
                    modifier = Modifier.fillMaxWidth(0.6f)
                )
            }
        },
        bottomBar = {
            // parentValue가 true일 때만 하단 바 표시
            if (isParent) {
                BottomNavBar(
                    selectedTabIndex = selectedTabIndex,
                    onTabSelected = { index ->
                        selectedTabIndex = index
                        if (index == 1) { // 설정 탭
                            navigateToChildScreen()
                        }
                    }
                )
            }
        }
    ) { paddingValues ->

        val isAddingRoute by viewModel.isAddingRoute.collectAsState()       // 경로 생성 버튼 활성화
        val confirmRoute by viewModel.confirmRoute.collectAsState()         // 경로 전송 버튼 활성화
        val routeInProgress by viewModel.routeInProgress.collectAsState()   // 경로 취소 버튼 활성화
        val context = LocalContext.current
        val coroutineScope = rememberCoroutineScope()
        Column(
            modifier = modifier
                .fillMaxSize()
                .padding(paddingValues)
                .padding(16.dp),
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            // 카카오 지도 Placeholder
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f)
                    .background(Color.LightGray),
                contentAlignment = Alignment.Center
            ) {
                MapScreenParent(phoneNumber, viewModel)
            }

            Spacer(modifier = Modifier.height(16.dp))

            Button(
                onClick = {
                    coroutineScope.launch {
                        val opponent = getOpponentPhoneNumber(phoneNumber)
                        if (opponent == "0") {
                            viewModel.setIsAddingRoute(false)
                            Toast.makeText(
                                context,
                                "먼저 자녀의 계정을 만들어주세요",
                                Toast.LENGTH_SHORT
                            ).show()
                            return@launch
                        }
                        if(!isAddingRoute && !routeInProgress){
                            viewModel.setIsAddingRoute(true)
                        }else{
                            viewModel.setConfirmRoute(true)
                        }
                    }
                },
                modifier = Modifier.fillMaxWidth().height(50.dp)
                    .padding(horizontal = 24.dp)
                    .shadow(4.dp, RoundedCornerShape(12.dp)),
                shape = RoundedCornerShape(12.dp),
                colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFFEADB1))
            ) {
                if(routeInProgress){
                    Text("경로 취소", fontSize = 24.sp)
                }else if(!isAddingRoute){
                    Text("출발지 추가", fontSize = 24.sp)
                }else{
                    Text("경로 전송", fontSize = 24.sp)
                }

            }
        }
    }
}

@Composable
fun BottomNavBar(
    selectedTabIndex: Int,
    onTabSelected: (Int) -> Unit,
    modifier: Modifier = Modifier
) {
    NavigationBar(modifier = modifier) {
        NavigationBarItem(
            icon = {
                Icon(
                    Icons.Default.LocationOn,
                    contentDescription = "지도",
                    modifier = Modifier.size(24.dp)
                )
            },
            label = { Text("지도") },
            selected = selectedTabIndex == 0,
            onClick = { onTabSelected(0) }
        )
        
        NavigationBarItem(
            icon = {
                Icon(
                    Icons.Default.Settings,
                    contentDescription = "설정",
                    modifier = Modifier.size(24.dp)
                )
            },
            label = { Text("설정") },
            selected = selectedTabIndex == 1,
            onClick = { onTabSelected(1) }
        )
    }
}

@Preview
@Composable
private fun RouteMapScreenPreview() {
    RouteMapScreen(navController = rememberNavController(), phoneNumber = "01012345678", parentValue = "true")
}
