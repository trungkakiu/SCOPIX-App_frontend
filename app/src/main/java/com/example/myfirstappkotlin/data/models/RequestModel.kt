package com.example.myfirstappkotlin.data.models


data class LoginRequest(
    val email: String,
    val password: String
)


data class RegisterRequest(
    val email: String,
    val username: String,
    val password: String
)

data class TransactionData(
    val UserID: Int,
    val amount: Int?,
    val transactionCode: String     
)
