package com.example.myfirstappkotlin.data.models

import ComicsModel


data class CategoryRS (
    val category_name: String,
    val description: String,
    val id: Int,
    val comics: List<ComicsModel>
)

data class AllComicByCate(
    val RM: String,
    val RC: Int,
    val RD: List<CategoryRS>
)