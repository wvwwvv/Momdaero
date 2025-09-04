package com.example.momdaero.example02

import android.util.Log
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Button
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.google.firebase.database.ktx.database
import com.google.firebase.ktx.Firebase

// 사용자 정보를 담을 데이터 클래스
data class UserProfile(
    val name: String = "testname",
    val phoneNumber: String = "01012345678",
    val passwordHash: String = "q1w2e3r4", // 실제로는 해시된 비밀번호를 저장해야 합니다.
    val isParent: Boolean = false,
    val opponentPhoneNumber: String = "0"
)

@Composable
fun TestScreen(modifier: Modifier = Modifier) { // 함수 이름을 TestScreen으로 변경 (일반적인 명명 규칙)
    var name by remember { mutableStateOf("") }
    var phoneNumber by remember { mutableStateOf("") }
    var password by remember { mutableStateOf("") }
    var message by remember { mutableStateOf("") } // 사용자에게 상태 메시지 표시

    // Firebase Realtime Database 참조
    // 최상위 노드를 "users"로 설정하고, 각 사용자 정보는 고유 ID 아래에 저장합니다.
    val database = Firebase.database
    val usersRef = database.getReference("users")

    Column(
        modifier = modifier
            .fillMaxSize()
            .padding(16.dp),
        verticalArrangement = Arrangement.Center,
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text("사용자 정보 입력")
        Spacer(modifier = Modifier.height(16.dp))

        OutlinedTextField(
            value = name,
            onValueChange = { name = it },
            label = { Text("이름") }
        )
        Spacer(modifier = Modifier.height(8.dp))

        OutlinedTextField(
            value = phoneNumber,
            onValueChange = { phoneNumber = it },
            label = { Text("전화번호") }
        )
        Spacer(modifier = Modifier.height(8.dp))

        OutlinedTextField(
            value = password,
            onValueChange = { password = it },
            label = { Text("비밀번호 (보안 주의!)") } // 사용자에게 경고
        )
        Spacer(modifier = Modifier.height(24.dp))

        Button(onClick = {
            if (name.isNotBlank() && phoneNumber.isNotBlank() && password.isNotBlank()) {
                // 중요: 실제 앱에서는 비밀번호를 해시해야 합니다.
                // 여기서는 예시로 그대로 사용하지만, 절대 프로덕션에서 이렇게 사용하면 안 됩니다.
                // Firebase Authentication 사용을 강력히 권장합니다.

                // 전화번호를 고유 키로 사용하거나, Firebase에서 제공하는 push()를 사용하여 고유 ID 생성 가능
                // 여기서는 전화번호를 키로 사용 (중복 가입 방지 로직 필요)
                val userId = phoneNumber.replace(Regex("[^0-9]"), "") // 숫자만 추출하여 ID로 사용

                if (userId.isNotBlank()) {
                    val userProfile = UserProfile(name, phoneNumber, password) // 실제로는 passwordHash

                    usersRef.child(userId).setValue(userProfile)
                        .addOnSuccessListener {
                            message = "정보가 성공적으로 저장되었습니다."
                            Log.d("FirebaseTest", "Data saved successfully for user: $userId")
                            // 입력 필드 초기화
                            name = ""
                            phoneNumber = ""
                            password = ""
                        }
                        .addOnFailureListener { e ->
                            message = "정보 저장에 실패했습니다: ${e.message}"
                            Log.e("FirebaseTest", "Error saving data", e)
                        }
                } else {
                    message = "유효한 전화번호를 입력해주세요."
                }
            } else {
                message = "모든 필드를 입력해주세요."
            }
        }) {
            Text("Firebase에 정보 저장")
        }
        Button(onClick = {
            // 이름이 "testname"인 사용자 검색
            usersRef.orderByChild("name").equalTo("testname")
                .get()
                .addOnSuccessListener { dataSnapshot ->
                    if (dataSnapshot.exists()) {
                        val result = StringBuilder()
                        for (child in dataSnapshot.children) {
                            val user = child.getValue(UserProfile::class.java)
                            result.append("이름: ${user?.name}, 전화번호: ${user?.phoneNumber}\n")
                        }
                        message = result.toString()
                        Log.d("FirebaseTest", "User(s) retrieved: $message")
                    } else {
                        message = "해당 이름을 가진 사용자가 없습니다."
                    }
                }
                .addOnFailureListener { e ->
                    message = "데이터 조회 실패: ${e.message}"
                    Log.e("FirebaseTest", "Error reading data", e)
                }
        }) {
            Text("이름이 testname인 사용자 조회")
        }
        Button(onClick = {
            usersRef.orderByChild("name").equalTo("testname")
                .get()
                .addOnSuccessListener { dataSnapshot ->
                    message = if (dataSnapshot.exists()) {
                        "이미 'testname'이라는 이름을 가진 사용자가 존재합니다."
                    } else {
                        "'testname'은 사용 가능합니다."
                    }
                }
                .addOnFailureListener { e ->
                    message = "중복 확인 실패: ${e.message}"
                    Log.e("FirebaseTest", "Duplicate check failed", e)
                }
        }) {
            Text("중복 확인")
        }

        Button(onClick = {
            // 특정 전화번호(01012345678)와 비밀번호(q1w2e3r4)를 가진 사용자 확인
            val targetPhoneNumber = "01012345678"
            val targetPassword = "q1w2e3r4"
            val userId = targetPhoneNumber.replace(Regex("[^0-9]"), "")

            usersRef.child(userId)
                .get()
                .addOnSuccessListener { dataSnapshot ->
                    if (dataSnapshot.exists()) {
                        val user = dataSnapshot.getValue(UserProfile::class.java)
                        if (user?.phoneNumber == targetPhoneNumber && user?.passwordHash == targetPassword) {
                            message = "사용자가 존재합니다 (전화번호: $targetPhoneNumber)"
                            Log.d("FirebaseTest", "User exists with matching credentials")
                        } else {
                            message = "사용자가 존재하지 않습니다 (정보가 일치하지 않음)"
                            Log.d("FirebaseTest", "User exists but credentials don't match")
                        }
                    } else {
                        message = "사용자가 존재하지 않습니다"
                        Log.d("FirebaseTest", "User does not exist")
                    }
                }
                .addOnFailureListener { e ->
                    message = "사용자 확인 실패: ${e.message}"
                    Log.e("FirebaseTest", "Error checking user existence", e)
                }
        }) {
            Text("특정 사용자 확인 (01012345678)")
        }

        Button(onClick = {
            // 01012345678 유저의 parent 확인 후 opponentPhoneNumber 업데이트
            val targetPhoneNumber = "01012345678"
            val userId = targetPhoneNumber.replace(Regex("[^0-9]"), "")
            val newOpponentPhoneNumber = "87654321010"
            
            usersRef.child(userId)
                .get()
                .addOnSuccessListener { dataSnapshot ->
                    if (dataSnapshot.exists()) {
                        val user = dataSnapshot.getValue(UserProfile::class.java)
                        if (user?.isParent == true) {
                            // isParent가 true면 opponentPhoneNumber 업데이트
                            val updatedUser = user.copy(opponentPhoneNumber = newOpponentPhoneNumber)
                            
                            usersRef.child(userId).setValue(updatedUser)
                                .addOnSuccessListener {
                                    message = "사용자는 부모입니다. opponentPhoneNumber가 $newOpponentPhoneNumber 로 업데이트되었습니다."
                                    Log.d("FirebaseTest", "opponentPhoneNumber updated successfully")
                                }
                                .addOnFailureListener { e ->
                                    message = "opponentPhoneNumber 업데이트 실패: ${e.message}"
                                    Log.e("FirebaseTest", "Error updating opponentPhoneNumber", e)
                                }
                        } else {
                            message = "사용자는 부모가 아닙니다 (parent: ${user?.isParent})"
                            Log.d("FirebaseTest", "User is not a parent")
                        }
                    } else {
                        message = "해당 전화번호의 사용자가 존재하지 않습니다"
                        Log.d("FirebaseTest", "User does not exist")
                    }
                }
                .addOnFailureListener { e ->
                    message = "사용자 확인 실패: ${e.message}"
                    Log.e("FirebaseTest", "Error checking user", e)
                }
        }) {
            Text("부모 확인 후 상대방 번호 설정")
        }

        Spacer(modifier = Modifier.height(16.dp))
        if (message.isNotBlank()) {
            Text(message)
        }
    }
}

@Preview(showBackground = true)
@Composable
private fun TestScreenPreview() { // Preview 함수 이름도 일관성 있게 변경
    TestScreen()
}