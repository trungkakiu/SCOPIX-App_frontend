package com.example.myfirstappkotlin.ui.View

import HomePage
import NetworkMonitor
import WSClient
import WSManager
import android.content.Context
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavHostController
import com.example.myfirstappkotlin.ui.model.AuthenController

import android.widget.Toast
import androidx.compose.foundation.layout.Column
import androidx.compose.material3.SnackbarHostState
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.setValue
import androidx.compose.runtime.remember
import com.example.myfirstappkotlin.ui.Utils.splashWait
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

@Composable
fun SplashScreen(navController: NavHostController) {
    val context = LocalContext.current
    val authenController: AuthenController = viewModel()
    var showSplash by remember { mutableStateOf(true) }
    var homePage: HomePage = viewModel()
    val snackbarHostState = remember { SnackbarHostState() }

    val networkMonitor = remember { NetworkMonitor(context) }
    val isConnected by networkMonitor.isConnected.collectAsState()



    LaunchedEffect(Unit) {
        if (!isConnected) {
            navController.navigate("lostconected") {
                popUpTo(0) { inclusive = true }
            }
            return@LaunchedEffect
        }
        val sharedPref = context.getSharedPreferences("auth", Context.MODE_PRIVATE)
        val remember = sharedPref.getBoolean("remember", false)
        val savedEmail = sharedPref.getString("email", null)
        val savedPassword = sharedPref.getString("password", null)


        homePage.loadComics(context, snackbarHostState)
        delay(1000)

        if (remember && !savedEmail.isNullOrEmpty() && !savedPassword.isNullOrEmpty()) {
            authenController.authenticate(savedEmail, savedPassword) { result ->
                if (result.RC == 200) {
                    CoroutineScope(Dispatchers.Main).launch {
                        navController.navigate("home") {
                            popUpTo("splash") { inclusive = true }
                        }
                    }
                }else if(result.RC == -204){
                    sharedPref.edit().putBoolean("remember", false).apply()
                    Toast.makeText(context, "Tài khoản hoặc mật khẩu đã bị thay đổi", Toast.LENGTH_SHORT).show()
                    navController.navigate("login") {
                        popUpTo("splash") { inclusive = true }
                    }
                }else{
                    navController.navigate("lostconected") {
                        popUpTo(0) { inclusive = true }
                    }
                }
            }
        } else {
            showSplash = false
            navController.navigate("home") {
                popUpTo("splash") { inclusive = true }
            }
        }
    }




    Box(
        modifier = Modifier.fillMaxSize(),
        contentAlignment = Alignment.Center
    ) {
        Column {
            splashWait()
            Text("Đang kiểm tra tài khoản...")
        }
    }
}
