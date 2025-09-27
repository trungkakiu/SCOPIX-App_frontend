import android.content.Context
import android.util.Log
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.LocalTextStyle
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.ExperimentalAnimationApi
import androidx.compose.animation.with
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.foundation.layout.Row
import androidx.compose.material.Checkbox
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.myfirstappkotlin.R
import com.example.myfirstappkotlin.ui.model.AuthenController
import androidx.navigation.NavController
import kotlinx.coroutines.launch

@OptIn(ExperimentalAnimationApi::class)
@Composable
fun AuthenPageView(navController: NavController, isLogon: Boolean) {
    var email by remember { mutableStateOf("") }
    var username by remember { mutableStateOf("") }
    var password by remember { mutableStateOf("") }
    var isLogin by remember { mutableStateOf(isLogon) }

    var emailBlank by remember { mutableStateOf(false) }
    var passBlank by remember { mutableStateOf(false) }
    var usernameBlank by remember { mutableStateOf(false) }
    var rememberMe by remember { mutableStateOf(false) }
    val focusManager = LocalFocusManager.current
    val context = LocalContext.current
    val AuthenController: AuthenController = viewModel()
    val snackbarHostState = remember { SnackbarHostState() }
    val scope = rememberCoroutineScope()

    LaunchedEffect(Unit) {
        if (SessionManager.isAuthen) {
            navController.navigate("home") {
                popUpTo("auth") { inclusive = true }
            }
        }
    }

    fun handleLogin() {
        emailBlank = email.isBlank()
        passBlank = password.isBlank()
        if (emailBlank || passBlank) return

        AuthenController.authenticate(email, password) { result ->
            Log.d("DEBUG_LOGIN_RESPONSE", "Login result: $result")
            scope.launch {
                snackbarHostState.showSnackbar(
                    if (result.RC == 200) "Đăng nhập thành công" else result.RM
                )

            }
            scope.launch {
                if (result.RC == 200) {
                    kotlinx.coroutines.delay(900)
                    navController.navigate("home")
                }
                if(result.RC == 200){
                    if (rememberMe) {
                        Log.d("DEBUG_PREF_SAVE", "Saving email=$email, password=$password, remember=$rememberMe")
                        val sharedPref = context.getSharedPreferences("auth", Context.MODE_PRIVATE)
                        with(sharedPref.edit()) {
                            putString("email", email)
                            putString("password", password)
                            putBoolean("remember", true)
                            apply()
                        }

                    }
                }
            }
        }
    }

    fun handleRegister() {
        emailBlank = email.isBlank()
        usernameBlank = username.isBlank()
        passBlank = password.isBlank()
        if (emailBlank || usernameBlank || passBlank) return

        scope.launch {
            AuthenController.Register(email, password, username){result ->

                scope.launch {
                    if(result.RC === 200){
                        isLogin = true
                    }
                    snackbarHostState.showSnackbar(
                        if (result.RC == 200) "Đăng lý tài khoản thành công" else result.RM
                    )

                }

            }

        }
    }

    Scaffold(snackbarHost = { SnackbarHost(snackbarHostState) }) { paddingValues ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues),
            contentAlignment = Alignment.Center
        ) {
            Image(
                painter = painterResource(id = R.drawable.bg_login),
                contentDescription = null,
                contentScale = ContentScale.Crop,
                modifier = Modifier.fillMaxSize()
            )

            Column(
                modifier = Modifier
                    .padding(24.dp)
                    .background(Color.White.copy(alpha = 0.95f), shape = RoundedCornerShape(16.dp))
                    .padding(24.dp)
                    .fillMaxWidth(),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                Text(
                    text = if (isLogin) "Đăng nhập" else "Đăng ký",
                    fontSize = 28.sp,
                    fontWeight = FontWeight.Bold,
                    color = Color(0xFF222222)
                )

                AnimatedContent(
                    targetState = isLogin,
                    transitionSpec = {
                        slideInHorizontally { it } + fadeIn() with
                                slideOutHorizontally { -it } + fadeOut()
                    },
                    label = "AuthSwitcher"
                ) { showLogin ->
                    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                        OutlinedTextField(
                            value = email,
                            onValueChange = {
                                email = it
                                emailBlank = false
                            },
                            label = { Text("Email") },
                            textStyle = LocalTextStyle.current.copy(color = Color.Black),
                            isError = emailBlank,
                            singleLine = true,
                            modifier = Modifier.fillMaxWidth()
                        )
                        if (emailBlank) Text("Email không được để trống", color = Color.Red, fontSize = 12.sp)

                        if (!showLogin) {
                            OutlinedTextField(
                                value = username,
                                onValueChange = {
                                    username = it
                                    usernameBlank = false
                                },
                                label = { Text("Tên người dùng") },
                                textStyle = LocalTextStyle.current.copy(color = Color.Black),
                                isError = usernameBlank,
                                singleLine = true,
                                modifier = Modifier.fillMaxWidth()
                            )
                            if (usernameBlank) Text("Tên người dùng không được để trống", color = Color.Red, fontSize = 12.sp)
                        }

                        OutlinedTextField(
                            value = password,
                            onValueChange = {
                                password = it
                                passBlank = false
                            },
                            label = { Text("Mật khẩu") },
                            visualTransformation = PasswordVisualTransformation(),
                            textStyle = LocalTextStyle.current.copy(color = Color.Black),
                            isError = passBlank,
                            singleLine = true,
                            modifier = Modifier.fillMaxWidth()
                        )
                        if (passBlank) Text("Mật khẩu không được để trống", color = Color.Red, fontSize = 12.sp)

                        Button(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(50.dp),
                            shape = RoundedCornerShape(8.dp),
                            onClick = {
                                focusManager.clearFocus()
                                if (showLogin) handleLogin() else handleRegister()
                            }
                        ) {
                            Text(if (showLogin) "Đăng nhập" else "Đăng ký")
                        }
                    }
                }
                Row(
                    horizontalArrangement = Arrangement.Center,
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.fillMaxWidth()
                ){
                    Checkbox(
                        checked = rememberMe,
                        onCheckedChange = { rememberMe = it },
                        modifier = Modifier
                    )
                    Text(
                        "Lưu đăng nhập",
                        color = Color.Black
                    )
                }


                TextButton(onClick = { isLogin = !isLogin }) {
                    Text(
                        text = if (isLogin) "Chưa có tài khoản? Đăng ký" else "Đã có tài khoản? Đăng nhập",
                        color = Color(0xFF3F51B5),
                        fontSize = 14.sp
                    )
                }
            }
        }
    }
}





