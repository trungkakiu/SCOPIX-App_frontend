package com.example.myfirstappkotlin
import AppBottomBar
import AppTopBar
import AuthenPageView
import HomeScreen
import MainLayout
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import com.google.accompanist.navigation.animation.AnimatedNavHost
import com.google.accompanist.navigation.animation.composable
import com.google.accompanist.navigation.animation.rememberAnimatedNavController
import androidx.compose.animation.*
import androidx.compose.animation.core.tween
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Scaffold
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.navigation.NavType
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.navArgument
import com.example.myfirstappkotlin.ui.View.AccountView
import com.example.myfirstappkotlin.ui.View.ComicReadingScreen
import com.example.myfirstappkotlin.ui.View.Comic_mark_store
import com.example.myfirstappkotlin.ui.View.ComicdetailScreen
import com.example.myfirstappkotlin.ui.View.ShopScreen
import HomeScreen
import NetworkMonitor
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.SnackbarHostState
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.remember
import androidx.compose.ui.platform.LocalContext
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.runtime.rememberCoroutineScope
import com.example.myfirstappkotlin.ui.View.CoinStoreMain
import com.example.myfirstappkotlin.ui.View.FrameStore
import com.example.myfirstappkotlin.ui.View.MyCoinView
import com.example.myfirstappkotlin.ui.View.NetworkDisconnect
import com.example.myfirstappkotlin.ui.View.SplashScreen
import com.example.myfirstappkotlin.ui.View.UserFrameStore
import com.example.myfirstappkotlin.ui.View.banking_view
import com.example.myfirstappkotlin.ui.View.phoneCard_view
import com.example.myfirstappkotlin.ui.theme.MyFirstAppKotlinTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            MyFirstAppKotlinTheme {
                MyAppNavigation()
            }
        }
    }
}

@OptIn(ExperimentalAnimationApi::class, ExperimentalMaterial3Api::class)
@Composable
fun MyAppNavigation() {
    val navController = rememberAnimatedNavController()
    val navBackStackEntry = navController.currentBackStackEntryAsState()
    val currentRoute = navBackStackEntry.value?.destination?.route
    val context = LocalContext.current
    val networkMonitor = remember { NetworkMonitor(context) }
    val isConnected by networkMonitor.isConnected.collectAsState()


    LaunchedEffect(isConnected) {
        if (!isConnected) {
            navController.navigate("lostconected") {
                popUpTo(0) { inclusive = true }
            }
        }
    }

    Scaffold(
        bottomBar = {
            when (currentRoute) {
                "home", "Saved",  "me" -> {
                    AppBottomBar(navController)
                }
            }
        },
        topBar ={
            when (currentRoute) {
                "home" -> {
                    AppTopBar(navController)
                }
            }
        }
    ) { innerPadding ->
        AnimatedNavHost(
            navController = navController,
            startDestination = "splash",
            modifier = Modifier.padding(bottom = innerPadding.calculateBottomPadding()),
            enterTransition = { slideInHorizontally(
                initialOffsetX = { it },
                animationSpec = tween(durationMillis = 700)
            ) + fadeIn(animationSpec = tween(500)) },
            exitTransition = { slideOutHorizontally (
                targetOffsetX = { -it },
                animationSpec = tween(durationMillis = 700)
            ) + fadeOut(animationSpec = tween(500)) },
            popEnterTransition = { slideInHorizontally(
                initialOffsetX = { -it },
                animationSpec = tween(durationMillis = 700)
            )  + fadeIn(animationSpec = tween(500)) },
            popExitTransition = { slideOutHorizontally (
                targetOffsetX = { it },
                animationSpec = tween(durationMillis = 700)
            ) + fadeOut(animationSpec = tween(500)) }
        ) {
            composable("splash") { SplashScreen(navController) }
            composable("mycoin") { MyCoinView(navController) }
            composable("lostconected") { NetworkDisconnect(navController) }
            composable(
                route = "login?isLogon={isLogon}",
                arguments = listOf(
                    navArgument("isLogon") {
                        type = NavType.BoolType
                        defaultValue = false
                    }
                )
            ) { backStackEntry ->
                val isLogon = backStackEntry.arguments?.getBoolean("isLogon") ?: false
                AuthenPageView(navController, isLogon = isLogon)
            }
            composable("home")  { HomeScreen(navController) }
            composable("coinstore")  { CoinStoreMain(navController) }
            composable("banking")  { banking_view(navController) }
            composable("phonecard")  { phoneCard_view(navController) }
            composable("framestorage")  { UserFrameStore(navController) }
            composable("framestore")  { FrameStore(navController) }
            composable("me") { AccountView(navController) }
            composable(
                route = "chapter/{comicID}/{chapterNumber}",
                arguments = listOf(
                    navArgument("comicID") { type = NavType.StringType },
                    navArgument("chapterNumber") { type = NavType.IntType }
                ),
            ) { backStackEntry ->
                val comicID = backStackEntry.arguments?.getString("comicID") ?: ""
                val chapterNumber = backStackEntry.arguments?.getInt("chapterNumber") ?: 0
                ComicReadingScreen(navController = navController, comicId = comicID, chapterNumber = chapterNumber )
            }
            composable("Saved") { Comic_mark_store(navController) }
            composable("Store") { ShopScreen(navController) }
            composable(
                route = "comicdetail/{comicId}",
                arguments = listOf(navArgument("comicId") { type = NavType.StringType })
            ) { backStackEntry ->
                val comicId = backStackEntry.arguments?.getString("comicId") ?: ""
                ComicdetailScreen(navController = navController, comicId = comicId)
            }
        }
    }
}




