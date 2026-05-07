package com.shop.campusquickshop.models

data class User(
    val uid: String = "",
    val name: String = "",
    val email: String = "",
    val phone: String = "",
    val isAdmin: Boolean = false
)
