package com.example.momdaero.example02.uicomponents.child

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.momdaero.R

@Composable
fun NavigationModeBanner(modifier: Modifier = Modifier) {
    Row(
        modifier = modifier
            .background(Color.White.copy(alpha = 0.7f), shape = RoundedCornerShape(50))
            .padding(horizontal = 28.dp, vertical = 7.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Image(
            painter = painterResource(id = R.drawable.img1),
            contentDescription = "도착 아이콘",
            modifier = Modifier.size(32.dp)
        )
        Spacer(modifier = Modifier.width(10.dp))
        Text(
            text = "길찾기 모드",
            style = MaterialTheme.typography.titleMedium.copy(
                fontWeight = FontWeight.Bold
            ),
            color = Color(0xFFF5A9B8) // 밝고 옅은 분홍색
        )
    }
}

@Composable
fun RouteCompleteDialog(onDismiss: () -> Unit) {
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0x55000000)) // 반투명 배경
            .padding(32.dp),
        contentAlignment = Alignment.Center
    ) {
        Box(
            modifier = Modifier
                .background(Color.White, shape = RoundedCornerShape(8.dp))
                .border(
                    width = 2.dp,
                    color = Color(0xFFF5A9B8), // 연분홍 테두리
                    shape = RoundedCornerShape(8.dp)
                )
                .padding(horizontal = 16.dp, vertical = 16.dp)
        ) {
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Text(
                    text = "길찾기가 완료되었습니다",
                    fontWeight = FontWeight.Bold,
                    style = MaterialTheme.typography.titleMedium,
                    color = Color.Black
                )

                Spacer(modifier = Modifier.padding(top = 16.dp))

                Box(
                    modifier = Modifier
                        .border(
                            width = 2.dp,
                            color = Color(0xFF43A047), // 초록 테두리
                            shape = RoundedCornerShape(6.dp)
                        )
                        .background(Color.White, shape = RoundedCornerShape(6.dp))
                        .clickable { onDismiss() }
                        .padding(horizontal = 24.dp, vertical = 8.dp)
                ) {
                    Text(
                        text = "확인",
                        color = Color(0xFF43A047),
                        fontWeight = FontWeight.SemiBold
                    )
                }
            }
        }
    }
}

@Composable
fun RouteCancelledDialog(onDismiss: () -> Unit) {
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0x55000000)) // 반투명 배경
            .padding(32.dp),
        contentAlignment = Alignment.Center
    ) {
        Box(
            modifier = Modifier
                .background(Color.White, shape = RoundedCornerShape(8.dp))
                .border(
                    width = 2.dp,
                    color = Color(0xFFF5A9B8), // 연분홍 테두리
                    shape = RoundedCornerShape(8.dp)
                )
                .padding(horizontal = 24.dp, vertical = 24.dp)
        ) {
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Text(
                    text = "길찾기가 취소되었습니다",
                    fontWeight = FontWeight.Bold,
                    style = MaterialTheme.typography.titleMedium,
                    color = Color.Black
                )

                Spacer(modifier = Modifier.padding(top = 16.dp))

                Box(
                    modifier = Modifier
                        .border(
                            width = 2.dp,
                            color = Color(0xFF43A047), // 초록 테두리
                            shape = RoundedCornerShape(6.dp)
                        )
                        .background(Color.White, shape = RoundedCornerShape(6.dp))
                        .clickable { onDismiss() }
                        .padding(horizontal = 24.dp, vertical = 8.dp)
                ) {
                    Text(
                        text = "확인",
                        color = Color(0xFF43A047),
                        fontWeight = FontWeight.SemiBold
                    )
                }
            }
        }
    }
}


