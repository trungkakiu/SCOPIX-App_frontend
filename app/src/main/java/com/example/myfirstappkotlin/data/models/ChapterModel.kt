package com.example.myfirstappkotlin.data.models

data class chapterinfo (
    val totalChapters: Int,
    val id: Int,
    val comic_id: Int,
    val chapter_number: String,
    var Comments: List<Comment>?,
    val title: String,
    val images: List<img>?
)