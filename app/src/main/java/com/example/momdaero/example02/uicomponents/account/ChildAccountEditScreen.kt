package com.example.momdaero.example02.uicomponents.account

import android.util.Log
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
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
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Divider
import androidx.compose.material3.Icon
import androidx.compose.material3.LocalTextStyle
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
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
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavController
import androidx.navigation.compose.rememberNavController
import com.example.momdaero.R
import com.example.momdaero.example02.model.Routes
import com.example.momdaero.example02.uicomponents.common.UserProfile
import com.google.firebase.database.ktx.database
import com.google.firebase.ktx.Firebase
import kotlinx.coroutines.launch

@Composable
fun ChildAccountEditScreen(
    navController: NavController,
    phoneNumber: String = "",
    modifier: Modifier = Modifier
) {
    var childName by remember { mutableStateOf("") }
    var childPhoneNumber by remember { mutableStateOf("") }
    var childPassword by remember { mutableStateOf("") }
    var confirmChildPassword by remember { mutableStateOf("") }
    var passwordError by remember { mutableStateOf<String?>(null) }
    var selectedTabIndex by remember { mutableIntStateOf(1) }
    var isLoading by remember { mutableStateOf(true) }
    var isUpdating by remember { mutableStateOf(false) }
    var isDeleting by remember { mutableStateOf(false) }

    val snackbarHostState = remember { SnackbarHostState() }
    val scope = rememberCoroutineScope()

    // Firebase Realtime Database 참조
    val database = Firebase.database
    val usersRef = database.getReference("users")

    // 비밀번호 일치 여부 실시간 확인
    val showPasswordError =
        confirmChildPassword.isNotEmpty() && childPassword.isNotEmpty() && childPassword != confirmChildPassword

    // 비밀번호 확인 실시간 검증
    LaunchedEffect(childPassword, confirmChildPassword) {
        passwordError = if (showPasswordError) {
            "비밀번호가 일치하지 않습니다."
        } else {
            null
        }
    }

    // 어린이 계정 정보 로드
    LaunchedEffect(phoneNumber) {
        val parentUserId = phoneNumber.replace(Regex("[^0-9]"), "")

        usersRef.child(parentUserId)
            .get()
            .addOnSuccessListener { dataSnapshot ->
                if (dataSnapshot.exists()) {
                    val parentUser = dataSnapshot.getValue(UserProfile::class.java)
                    if (parentUser != null && parentUser.opponentPhoneNumber != "0") {
                        // 어린이 계정 정보 가져오기
                        val childUserId =
                            parentUser.opponentPhoneNumber.replace(Regex("[^0-9]"), "")

                        usersRef.child(childUserId)
                            .get()
                            .addOnSuccessListener { childSnapshot ->
                                if (childSnapshot.exists()) {
                                    val childUser = childSnapshot.getValue(UserProfile::class.java)
                                    if (childUser != null) {
                                        childName = childUser.name
                                        childPhoneNumber = childUser.phoneNumber
                                        // 보안상 비밀번호는 표시하지 않음
                                    }
                                }
                                isLoading = false
                            }
                            .addOnFailureListener {
                                isLoading = false
                                Log.e("ChildAccountEdit", "Error loading child data")
                            }
                    } else {
                        isLoading = false
                        Log.e("ChildAccountEdit", "No child account found")
                    }
                } else {
                    isLoading = false
                    Log.e("ChildAccountEdit", "Parent account not found")
                }
            }
            .addOnFailureListener {
                isLoading = false
                Log.e("ChildAccountEdit", "Error loading parent data")
            }
    }

    // 어린이 계정 수정 로직
    fun updateChildAccount() {
        if (childPassword.isNotBlank() && childPassword != confirmChildPassword) {
            passwordError = "비밀번호가 일치하지 않습니다."
            return
        }

        isUpdating = true

        val childUserId = childPhoneNumber.replace(Regex("[^0-9]"), "")

        usersRef.child(childUserId)
            .get()
            .addOnSuccessListener { dataSnapshot ->
                if (dataSnapshot.exists()) {
                    val currentChildUser = dataSnapshot.getValue(UserProfile::class.java)
                    if (currentChildUser != null) {
                        val updatedChildUser = currentChildUser.copy(
                            name = childName,
                            phoneNumber = currentChildUser.phoneNumber, // 기존 전화번호 유지
                            passwordHash = if (childPassword.isNotBlank()) childPassword else currentChildUser.passwordHash,
                            parent = false, // 명시적으로 어린이 계정으로 설정
                            opponentPhoneNumber = currentChildUser.opponentPhoneNumber // 기존 부모 전화번호 유지
                        )

                        usersRef.child(childUserId).setValue(updatedChildUser)
                            .addOnSuccessListener {
                                isUpdating = false
                                scope.launch {
                                    snackbarHostState.showSnackbar("어린이 계정이 수정되었습니다.")
                                }
                                Log.d("ChildAccountEdit", "Child account updated successfully")
                            }
                            .addOnFailureListener { e ->
                                isUpdating = false
                                scope.launch {
                                    snackbarHostState.showSnackbar("어린이 계정 수정에 실패했습니다.")
                                }
                                Log.e("ChildAccountEdit", "Error updating child account", e)
                            }
                    }
                }
            }
            .addOnFailureListener { e ->
                isUpdating = false
                scope.launch {
                    snackbarHostState.showSnackbar("오류가 발생했습니다. 다시 시도해주세요.")
                }
                Log.e("ChildAccountEdit", "Error fetching child data", e)
            }
    }

    // 어린이 계정 삭제 로직
    fun deleteChildAccount() {
        isDeleting = true

        val parentUserId = phoneNumber.replace(Regex("[^0-9]"), "")
        val childUserId = childPhoneNumber.replace(Regex("[^0-9]"), "")

        // 1. 부모 계정의 opponentPhoneNumber를 "0"으로 변경
        usersRef.child(parentUserId)
            .get()
            .addOnSuccessListener { dataSnapshot ->
                if (dataSnapshot.exists()) {
                    val parentUser = dataSnapshot.getValue(UserProfile::class.java)
                    if (parentUser != null) {
                        val updatedParentUser = parentUser.copy(opponentPhoneNumber = "0")

                        usersRef.child(parentUserId).setValue(updatedParentUser)
                            .addOnSuccessListener {
                                // 2. 어린이 계정 삭제
                                usersRef.child(childUserId).removeValue()
                                    .addOnSuccessListener {
                                        isDeleting = false
                                        scope.launch {
                                            snackbarHostState.showSnackbar("어린이 계정이 삭제되었습니다.")
                                        }
                                        Log.d(
                                            "ChildAccountEdit",
                                            "Child account deleted successfully"
                                        )

                                        // 어린이 계정 추가 화면으로 이동
                                        navController.navigate("ChildAccountAdd/$phoneNumber") {
                                            popUpTo("ChildAccountEdit/$phoneNumber") {
                                                inclusive = true
                                            }
                                        }
                                    }
                                    .addOnFailureListener { e ->
                                        isDeleting = false
                                        scope.launch {
                                            snackbarHostState.showSnackbar("어린이 계정 삭제에 실패했습니다.")
                                        }
                                        Log.e("ChildAccountEdit", "Error deleting child account", e)
                                    }
                            }
                            .addOnFailureListener { e ->
                                isDeleting = false
                                scope.launch {
                                    snackbarHostState.showSnackbar("부모 계정 업데이트에 실패했습니다.")
                                }
                                Log.e("ChildAccountEdit", "Error updating parent account", e)
                            }
                    }
                }
            }
            .addOnFailureListener { e ->
                isDeleting = false
                scope.launch {
                    snackbarHostState.showSnackbar("오류가 발생했습니다. 다시 시도해주세요.")
                }
                Log.e("ChildAccountEdit", "Error fetching parent data", e)
            }
    }

    Scaffold(
        bottomBar = {
            NavigationBar {
                NavigationBarItem(
                    icon = { Icon(Icons.Default.LocationOn, contentDescription = "지도") },
                    label = { Text("지도") },
                    selected = selectedTabIndex == 0,
                    onClick = {
                        selectedTabIndex = 0
                        navController.navigate("RouteMap/$phoneNumber/true")
                    }
                )

                NavigationBarItem(
                    icon = { Icon(Icons.Default.Settings, contentDescription = "설정") },
                    label = { Text("설정") },
                    selected = selectedTabIndex == 1,
                    onClick = { selectedTabIndex = 1 }
                )
            }
        }
    ) { paddingValues ->
        Box(
            modifier = Modifier
                .background(color = Color.White)
        ) {
            Column(
                modifier = modifier
                    .fillMaxSize()
                    .padding(paddingValues)
                    .padding(16.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Spacer(modifier = Modifier.height(40.dp))

                // 상단 로고 + 타이틀 + 언더라인
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Image(
                        modifier = Modifier.size(35.dp),
                        painter = painterResource(id = R.drawable.logo),
                        contentDescription = "logo"
                    )
                    Text(
                        text = "어린이 계정 수정하기",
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

                Spacer(modifier = Modifier.height(24.dp))

                if (isLoading) {
                    Text(
                        text = "어린이 계정 정보를 불러오는 중...",
                        style = MaterialTheme.typography.bodyLarge,
                        modifier = Modifier.align(Alignment.CenterHorizontally)
                    )
                } else {

                }
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(56.dp)
                        .background(Color(0xFFFEADB1), RoundedCornerShape(5.dp))
                        .padding(horizontal = 16.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "이름",
                        color = Color.White,
                        fontSize = 14.sp,
                        modifier = Modifier.width(60.dp),
                        textAlign = TextAlign.Center
                    )
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(56.dp)
                            .background(Color(0xFFFEADB1), RoundedCornerShape(12.dp))
                            .padding(horizontal = 16.dp),
                        contentAlignment = Alignment.CenterStart
                    ) {
                        if (childName.isEmpty()) {
                            Text(
                                text = "이름을 입력해주세요",
                                color = Color.White.copy(alpha = 0.5f),
                                fontSize = 14.sp
                            )
                        }
                        BasicTextField(
                            value = childName,
                            onValueChange = { childName = it },
                            singleLine = true,
                            textStyle = LocalTextStyle.current.copy(
                                color = Color.White,
                                fontSize = 14.sp
                            ),
                            modifier = Modifier.fillMaxWidth()
                        )
                    }
                }

                Spacer(modifier = Modifier.height(12.dp))

                // 전화번호 + 중복확인
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(56.dp)
                        .background(Color(0xFFFEADB1), RoundedCornerShape(5.dp))
                        .padding(horizontal = 16.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "전화번호",
                        color = Color.White,
                        fontSize = 14.sp,
                        modifier = Modifier.width(60.dp),
                        textAlign = TextAlign.Center
                    )
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(56.dp)
                            .background(Color(0xFFFEADB1), RoundedCornerShape(12.dp))
                            .padding(start = 16.dp),
                        contentAlignment = Alignment.CenterStart
                    ) {
                        BasicTextField(
                            value = childPhoneNumber,
                            onValueChange = {},
                            singleLine = true,
                            textStyle = LocalTextStyle.current.copy(
                                color = Color.White.copy(alpha = 0.5f),
                                fontSize = 14.sp
                            ),
                            enabled = false
                        )
                    }
                }

                Spacer(modifier = Modifier.height(12.dp))

                // 비밀번호
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(56.dp)
                        .background(Color(0xFFFEADB1), RoundedCornerShape(5.dp))
                        .padding(horizontal = 16.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "비밀번호",
                        color = Color.White,
                        fontSize = 14.sp,
                        modifier = Modifier.width(60.dp),
                        textAlign = TextAlign.Center
                    )
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(56.dp)
                            .background(Color(0xFFFEADB1), RoundedCornerShape(12.dp))
                            .padding(start = 16.dp),
                        contentAlignment = Alignment.CenterStart
                    ) {
                        if (childPassword.isEmpty()) {
                            Text(
                                text = "새 비밀번호 (선택사항)",
                                color = Color.White.copy(alpha = 0.5f),
                                fontSize = 14.sp
                            )
                        }
                        BasicTextField(
                            value = childPassword,
                            onValueChange = { childPassword = it },
                            singleLine = true,
                            visualTransformation = PasswordVisualTransformation(),
                            textStyle = LocalTextStyle.current.copy(
                                color = Color.White,
                                fontSize = 14.sp
                            ),
                            modifier = Modifier.fillMaxWidth(),
//                                isError = passwordError != null
                        )
                    }
                }

                Spacer(modifier = Modifier.height(12.dp))

// 비밀번호 재확인
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(56.dp)
                        .background(Color(0xFFFEADB1), RoundedCornerShape(5.dp))
                        .padding(horizontal = 16.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "비밀번호\n재확인",
                        color = Color.White,
                        fontSize = 14.sp,
                        modifier = Modifier.width(60.dp),
                        textAlign = TextAlign.Center
                    )
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(56.dp)
                            .background(Color(0xFFFEADB1), RoundedCornerShape(12.dp))
                            .padding(start = 16.dp),
                        contentAlignment = Alignment.CenterStart
                    ) {
                        if (confirmChildPassword.isEmpty()) {
                            Text(
                                text = "새 비밀번호 재확인",
                                color = Color.White.copy(alpha = 0.5f),
                                fontSize = 14.sp
                            )
                        }
                        BasicTextField(
                            value = confirmChildPassword,
                            onValueChange = { confirmChildPassword = it },
                            singleLine = true,
                            visualTransformation = PasswordVisualTransformation(),
                            textStyle = LocalTextStyle.current.copy(
                                color = Color.White,
                                fontSize = 14.sp
                            ),
                            modifier = Modifier.fillMaxWidth(),
//                            isError = passwordError != null
                        )
                    }
                }

                if (passwordError != null) {
                    Text(
                        text = passwordError!!,
                        color = MaterialTheme.colorScheme.error,
                        style = MaterialTheme.typography.bodySmall,
                        modifier = Modifier.padding(start = 16.dp, top = 4.dp)
                    )
                }

                Spacer(modifier = Modifier.weight(1f))

                Button(
                    onClick = {
                        updateChildAccount()
                    },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(50.dp)
                        .padding(horizontal = 24.dp)
                        .shadow(4.dp, RoundedCornerShape(12.dp)),
                    shape = RoundedCornerShape(12.dp),
                    enabled = !isUpdating &&
                            childName.isNotBlank() &&
                            (childPassword.isBlank() || childPassword == confirmChildPassword),
                    colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFFEADB1),
                        disabledContainerColor = Color(0xFFBCC6C8), // 비활성화 시에도 핑크 유지
                        contentColor = Color.White,
                        disabledContentColor = Color.White
                        )
                ) {
                    Text(if (isUpdating) "수정 중..." else "어린이 계정 수정하기",color = Color.White, fontSize = 19.sp)
                }

                Spacer(Modifier.height(40.dp))

                Row(
                    modifier = Modifier
                        .height(56.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Button(
                        onClick = {
                            deleteChildAccount()
                        },
                        shape = RoundedCornerShape(1.dp),
                        enabled = !isDeleting,
                        colors = ButtonDefaults.buttonColors(
                            containerColor = Color(0xFFFF6565)
                        )
                    ) {
                        Text(if (isDeleting) "삭제 중..." else "어린이 계정 삭제하기", color = Color.White,fontSize = 14.sp)
                    }

                    Spacer(Modifier.weight(1f))

                    Button(
                        onClick = {
                            navController.navigate(Routes.Start.route) {
                                popUpTo(0) { inclusive = true }
                            }
                        },
                        shape = RoundedCornerShape(1.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = Color(0xFFFFBF00)
                        )
                    ) {
                        Text("로그아웃", color = Color.White, fontSize = 14.sp)
                    }
                }

            }
        }
    }

    SnackbarHost(hostState = snackbarHostState)
}

@Preview
@Composable
private fun ChildAccountEditScreenPreview() {
    ChildAccountEditScreen(navController = rememberNavController(), phoneNumber = "01012345678")
}
