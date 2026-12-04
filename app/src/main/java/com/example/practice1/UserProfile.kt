package com.example.practice1

data class UserProfile(
    var name: String,
    var email: String? = null,
    var isActive: Boolean = false
)