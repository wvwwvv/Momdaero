package com.example.momdaero.example02.uicomponents.auth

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
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Divider
import androidx.compose.material3.LocalTextStyle
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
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
import androidx.compose.ui.text.input.KeyboardType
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
fun NewLoginScreen(navController: NavController, modifier: Modifier = Modifier) {
    var phoneNumber by remember { mutableStateOf("") }
    var password by remember { mutableStateOf("") }
    var isLoggingIn by remember { mutableStateOf(false) }

    val snackbarHostState = remember { SnackbarHostState() }
    val scope = rememberCoroutineScope()

    // Firebase Realtime Database 참조
    val database = Firebase.database
    val usersRef = database.getReference("users")

    val pink = Color(0xFFFEADB1)

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color.White)       // 전체 배경을 화이트로
            .padding(horizontal = 24.dp)
            .background(color = Color.White)
    ) {

        Column(
            modifier = modifier
                .fillMaxSize(),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Spacer(modifier = Modifier.height(40.dp))

            // 로고 + 제목
            Row(verticalAlignment = Alignment.CenterVertically) {
                Image(
                    painter = painterResource(id = R.drawable.logo),
                    contentDescription = "logo",
                    modifier = Modifier.size(35.dp)
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = "로그인",
                    color = pink,
                    fontSize = 20.sp
                )
            }
            Spacer(modifier = Modifier.height(4.dp))
            Divider(
                color = pink,
                thickness = 1.5.dp,
                modifier = Modifier.fillMaxWidth(0.6f)
            )

            Spacer(modifier = Modifier.height(24.dp))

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
                        .background(pink, RoundedCornerShape(12.dp))
                        .padding(start = 16.dp, end = 16.dp),
                    contentAlignment = Alignment.CenterStart
                ) {
                    if (phoneNumber.isEmpty()) {
                        Text(
                            text = "전화번호를 입력해주세요",
                            color = Color.White.copy(alpha = 0.5f),
                            fontSize = 14.sp
                        )
                    }
                    BasicTextField(
                        value = phoneNumber,
                        onValueChange = { phoneNumber = it },
                        singleLine = true,
                        textStyle = LocalTextStyle.current.copy(
                            color = Color.White,
                            fontSize = 14.sp
                        ),
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone),
                        modifier = Modifier
                            .fillMaxWidth()
                    )
                }
            }

            Spacer(modifier = Modifier.height(12.dp))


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
                        .background(pink, RoundedCornerShape(12.dp))
                        .padding(start = 16.dp, end = 16.dp),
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
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password),
                        modifier = Modifier
                            .fillMaxWidth()
                    )
                }
            }
            Spacer(modifier = Modifier.height(350.dp))

            Button(
                onClick = {
                    if (phoneNumber.isBlank() || password.isBlank()) {
                        scope.launch {
                            snackbarHostState.showSnackbar("전화번호와 비밀번호를 모두 입력해주세요.")
                        }
                        return@Button
                    }

                    isLoggingIn = true
                    val userId = phoneNumber.replace(Regex("[^0-9]"), "")

                    // Firebase에서 사용자 정보 확인
                    usersRef.child(userId)
                        .get()
                        .addOnSuccessListener { dataSnapshot ->
                            isLoggingIn = false
                            if (dataSnapshot.exists()) {
                                val user = dataSnapshot.getValue(UserProfile::class.java)
                                if (user?.phoneNumber == phoneNumber && user?.passwordHash == password) {
                                    // 로그인 성공
                                    Log.d("Login", "Login successful for user: $phoneNumber")
                                    val parentValue = user.parent.toString()
                                    Log.d("Login", "Login successful for user: $parentValue")
                                    navController.navigate("RouteMap/$phoneNumber/$parentValue") {
                                        popUpTo(Routes.Start.route) {
                                            inclusive = true
                                        }
                                        launchSingleTop = true
                                    }
                                } else {
                                    // 비밀번호 불일치
                                    scope.launch {
                                        snackbarHostState.showSnackbar("로그인에 실패했습니다. 전화번호와 비밀번호를 확인해주세요.")
                                    }
                                    Log.d("Login", "Login failed: credentials don't match")
                                }
                            } else {
                                // 사용자가 존재하지 않음
                                scope.launch {
                                    snackbarHostState.showSnackbar("로그인에 실패했습니다. 가입되지 않은 전화번호입니다.")
                                }
                                Log.d("Login", "Login failed: user does not exist")
                            }
                        }
                        .addOnFailureListener { e ->
                            isLoggingIn = false
                            scope.launch {
                                snackbarHostState.showSnackbar("로그인 중 오류가 발생했습니다. 다시 시도해주세요.")
                            }
                            Log.e("Login", "Error during login", e)
                        }
                },
                modifier = Modifier.fillMaxWidth()
                    .height(50.dp)
                    .padding(horizontal = 24.dp)
                    .shadow(4.dp, RoundedCornerShape(12.dp)),
                shape = RoundedCornerShape(12.dp),
                colors = ButtonDefaults.buttonColors(containerColor = pink),
                enabled = !isLoggingIn
            ) {
                Text(if (isLoggingIn) "로그인 중..." else "로그인")
            }
        }
    }

    SnackbarHost(hostState = snackbarHostState)
        }

        @Preview
        @Composable
        private fun NewLoginScreenPreview() {
            NewLoginScreen(navController = rememberNavController())
        }
