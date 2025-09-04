package com.example.momdaero.example02.model

sealed class Routes(val route: String) {
    object Start : Routes("Start")
    object ParentSignUp : Routes("ParentSignUp")
    object Login : Routes("Login")
    object RouteMap : Routes("RouteMap/{phoneNumber}/{parentValue}")
    object ChildAccountAdd : Routes("ChildAccountAdd/{phoneNumber}")
    object ChildAccountEdit : Routes("ChildAccountEdit/{phoneNumber}")
}