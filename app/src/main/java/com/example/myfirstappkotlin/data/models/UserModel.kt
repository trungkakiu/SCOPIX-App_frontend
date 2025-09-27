package com.example.myfirstappkotlin.data.models

data class UserInfo(
    val id: Int,
    val name: String,
    val email: String,
    val avatar: String,
    val role: String,
    val sucmanh: Int,
    val tuvi: String,
    val background: String?,
    var frames: List<UserFrame>,
    var coin: Int
)


data class UserFrame(
    val id: Int,
    val frameData: AvatarFrame?,
    val isused: Boolean
)

data class Author(
    val id: Int,
    val Author_name: String,
    val Age: String
)