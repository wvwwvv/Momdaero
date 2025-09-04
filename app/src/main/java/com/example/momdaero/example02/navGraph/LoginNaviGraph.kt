package com.example.momdaero.example02.navGraph

import androidx.compose.runtime.Composable
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import com.example.momdaero.example02.model.Routes
import com.example.momdaero.example02.uicomponents.account.ChildAccountAddScreen
import com.example.momdaero.example02.uicomponents.account.ChildAccountEditScreen
import com.example.momdaero.example02.uicomponents.auth.NewLoginScreen
import com.example.momdaero.example02.uicomponents.auth.ParentSignUpScreen
import com.example.momdaero.example02.uicomponents.auth.StartScreen
import com.example.momdaero.example02.uicomponents.main.RouteMapScreen


@Composable
fun LoginNavGraph(navController: NavHostController) {

    NavHost(navController = navController, startDestination = Routes.Start.route) {

        // 새로운 앱 구조에 맞는 네비게이션
        composable(route = Routes.Start.route) {
            StartScreen(navController = navController)
        }

        composable(route = Routes.ParentSignUp.route) {
            ParentSignUpScreen(navController = navController)
        }
        composable(route = Routes.Login.route) {
            NewLoginScreen(navController = navController)
        }
        composable(route = Routes.RouteMap.route) { backStackEntry ->
            val phoneNumber = backStackEntry.arguments?.getString("phoneNumber") ?: ""
            val parentValue = backStackEntry.arguments?.getString("parentValue") ?: "true"
            RouteMapScreen(navController = navController, phoneNumber = phoneNumber, parentValue = parentValue)
        }

        composable(route = Routes.ChildAccountAdd.route) { backStackEntry ->
            val phoneNumber = backStackEntry.arguments?.getString("phoneNumber") ?: ""
            ChildAccountAddScreen(navController = navController, phoneNumber = phoneNumber)
        }

        composable(route = Routes.ChildAccountEdit.route) { backStackEntry ->
            val phoneNumber = backStackEntry.arguments?.getString("phoneNumber") ?: ""
            ChildAccountEditScreen(navController = navController, phoneNumber = phoneNumber)
        }
    }
}