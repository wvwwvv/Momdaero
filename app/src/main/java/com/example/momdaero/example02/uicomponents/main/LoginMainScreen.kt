package com.example.momdaero.example02.uicomponents.main

import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Scaffold
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import androidx.navigation.compose.rememberNavController
import com.example.momdaero.example02.navGraph.LoginNavGraph

@Composable
fun LoginMainScreen(modifier: Modifier = Modifier) {
    val navController = rememberNavController()
    
    Scaffold(
        modifier = modifier.fillMaxSize()
    ) { paddingValues ->
        LoginNavGraph(
            navController = navController
        )
    }
}

@Preview(showBackground = true)
@Composable
private fun LoginMainScreenPreview() {
    LoginMainScreen()
}
