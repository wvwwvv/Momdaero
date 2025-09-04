package com.example.momdaero.example02.uicomponents.parent

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp

@Composable
fun childArrivedDialog(onDismiss: () -> Unit) {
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
                    text = "자녀가 목적지에 무사히 도착했습니다",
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