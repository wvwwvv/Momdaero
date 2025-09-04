package com.example.momdaero.example02.uicomponents.auth

import android.util.Log
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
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
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Divider
import androidx.compose.material3.LocalTextStyle
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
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
import com.example.momdaero.example02.UserProfile
import com.example.momdaero.example02.model.Routes
import com.example.momdaero.example02.uicomponents.common.FirebaseUtils
import com.google.firebase.database.ktx.database
import com.google.firebase.ktx.Firebase
import kotlinx.coroutines.launch

@Composable
fun ParentSignUpScreen(navController: NavController, modifier: Modifier = Modifier) {
    var name by remember { mutableStateOf("") }
    var phoneNumber by remember { mutableStateOf("") }
    var password by remember { mutableStateOf("") }
    var confirmPassword by remember { mutableStateOf("") }
    var passwordError by remember { mutableStateOf<String?>(null) }
    var isDuplicateChecked by remember { mutableStateOf(false) }
    var checkedPhoneNumber by remember { mutableStateOf("") }
    var isCheckingDuplicate by remember { mutableStateOf(false) }

    val snackbarHostState = remember { SnackbarHostState() }
    val scope = rememberCoroutineScope()

    // Firebase Realtime Database 참조
    val database = Firebase.database
    val usersRef = database.getReference("users")

    // 비밀번호 일치 여부 확인
    val passwordsMatch =
        password.isNotEmpty() && confirmPassword.isNotEmpty() && password == confirmPassword
    val showPasswordError = confirmPassword.isNotEmpty() && password != confirmPassword

    // 전화번호가 변경되면 중복확인 상태 초기화
    LaunchedEffect(phoneNumber) {
        if (phoneNumber != checkedPhoneNumber) {
            isDuplicateChecked = false
        }
    }

    // 비밀번호 확인 실시간 검증
    LaunchedEffect(password, confirmPassword) {
        passwordError = if (showPasswordError) {
            "비밀번호가 일치하지 않습니다."
        } else {
            null
        }
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(color = Color.White)
            .padding(horizontal = 24.dp)
    ) {
        Column(
            modifier = Modifier.fillMaxSize(),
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
                    text = "부모 회원가입",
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

            // ────────── 이름 필드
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
                    if (name.isEmpty()) {
                        Text(
                            text = "이름을 입력해주세요",
                            color = Color.White.copy(alpha = 0.5f),
                            fontSize = 14.sp
                        )
                    }
                    BasicTextField(
                        value = name,
                        onValueChange = { name = it },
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

            // ────────── 전화번호 + 중복확인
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
                        value = phoneNumber,
                        onValueChange = { phoneNumber = it },
                        singleLine = true,
                        textStyle = LocalTextStyle.current.copy(
                            color = Color.White,
                            fontSize = 14.sp
                        ),
                    )
                    if (phoneNumber.isEmpty()) {
                        Text(
                            text = "전화번호를 입력해주세요",
                            color = Color.White.copy(alpha = 0.5f),
                            fontSize = 14.sp
                        )
                    }
                    Button(
                        onClick = {
                            if (phoneNumber.isBlank()) {
                                scope.launch {
                                    snackbarHostState.showSnackbar("전화번호를 입력해주세요.")
                                }
                                return@Button
                            }

                            isCheckingDuplicate = true
                            val userId = phoneNumber.replace(Regex("[^0-9]"), "")

                            usersRef.child(userId)
                                .get()
                                .addOnSuccessListener { dataSnapshot ->
                                    isCheckingDuplicate = false
                                    if (dataSnapshot.exists()) {
                                        // 이미 존재하는 사용자
                                        scope.launch {
                                            snackbarHostState.showSnackbar("이미 사용 중인 전화번호입니다.")
                                        }
                                        isDuplicateChecked = false
                                    } else {
                                        // 사용 가능한 전화번호
                                        scope.launch {
                                            snackbarHostState.showSnackbar("사용 가능한 전화번호입니다.")
                                        }
                                        isDuplicateChecked = true
                                        checkedPhoneNumber = phoneNumber
                                    }
                                }
                                .addOnFailureListener { e ->
                                    isCheckingDuplicate = false
                                    scope.launch {
                                        snackbarHostState.showSnackbar("중복확인에 실패했습니다. 다시 시도해주세요.")
                                    }
                                    isDuplicateChecked = false
                                    Log.e("ParentSignUp", "Error checking duplicate", e)
                                }
                        },
                        modifier = Modifier
                            .height(32.dp)
                            .align(Alignment.CenterEnd),
                        shape = RoundedCornerShape(6.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = Color.White),
                        contentPadding = PaddingValues(horizontal = 12.dp, vertical = 4.dp),
                        enabled = !isCheckingDuplicate
                    ) {
                        Text(
                            if (isCheckingDuplicate) "확인 중..." else "중복확인",
                            color = Color.Black,
                            fontSize = 12.sp
                        )
                    }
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
                    if (password.isEmpty()) {
                        Text(
                            text = "비밀번호를 입력해주세요",
                            color = Color.White.copy(alpha = 0.5f),
                            fontSize = 14.sp
                        )
                    }
                    BasicTextField(
                        value = password,
                        onValueChange = { password = it },
                        singleLine = true,
                        visualTransformation = PasswordVisualTransformation(),
                        textStyle = LocalTextStyle.current.copy(
                            color = Color.White,
                            fontSize = 14.sp
                        ),
                        modifier = Modifier.fillMaxWidth(),
//                        isError = passwordError != null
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
                    if (confirmPassword.isEmpty()) {
                        Text(
                            text = "비밀번호를 다시 입력해주세요",
                            color = Color.White.copy(alpha = 0.5f),
                            fontSize = 14.sp
                        )
                    }
                    BasicTextField(
                        value = confirmPassword,
                        onValueChange = { confirmPassword = it },
                        singleLine = true,
                        visualTransformation = PasswordVisualTransformation(),
                        textStyle = LocalTextStyle.current.copy(
                            color = Color.White,
                            fontSize = 14.sp
                        ),
                        modifier = Modifier.fillMaxWidth()
//                        ,isError = passowrdError != null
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

            Spacer(modifier = Modifier.height(280.dp))


            // 회원가입 버튼
            Button(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(50.dp)
                    .padding(horizontal = 24.dp)
                    .shadow(4.dp, RoundedCornerShape(12.dp)),
                shape = RoundedCornerShape(12.dp),
                colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFFEADB1),
                    disabledContainerColor = Color(0xFFFEADB1), // 비활성화 시에도 핑크 유지
                    contentColor = Color.White,
                    disabledContentColor = Color.White),
                onClick = {
                    // Firebase에 사용자 정보 저장
                    val userId = phoneNumber.replace(Regex("[^0-9]"), "")
                    val userProfile = UserProfile(
                        name = name,
                        phoneNumber = phoneNumber,
                        passwordHash = password, // 실제로는 해시화해야 함
                        isParent = true,
                        opponentPhoneNumber = "0"
                    )

                    FirebaseUtils.usersRef.child(userId).setValue(userProfile)
                        .addOnSuccessListener {
                            Log.d("ParentSignUp", "User created successfully")
                            navController.navigate(Routes.Start.route) {
                                popUpTo(Routes.ParentSignUp.route) {
                                    inclusive = true
                                }
                                launchSingleTop = true
                            }
                        }
                        .addOnFailureListener { e ->
                            scope.launch {
                                snackbarHostState.showSnackbar("회원가입에 실패했습니다. 다시 시도해주세요.")
                            }
                            Log.e("ParentSignUp", "Error creating user", e)
                        }
                },
                enabled = isDuplicateChecked &&
                        name.isNotBlank() &&
                        phoneNumber.isNotBlank() &&
                        password.isNotBlank() &&
                        confirmPassword.isNotBlank() &&
                        passwordsMatch &&
                        passwordError == null
            ) {
                Text("회원가입", color = Color.White, fontSize = 20.sp)
            }
        }
    }
    SnackbarHost(hostState = snackbarHostState)
}


@Preview
@Composable
private fun ParentSignUpScreenPreview() {
    ParentSignUpScreen(navController = rememberNavController())
}
