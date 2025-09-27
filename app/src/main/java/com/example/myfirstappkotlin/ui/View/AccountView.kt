package com.example.myfirstappkotlin.ui.View

import ApiClient.baseUrl
import AppBottomBar
import SessionManager
import android.Manifest
import android.content.Context
import android.net.Uri
import android.os.Build
import android.util.Log
import android.widget.Toast
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.ExperimentalAnimationApi
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Scaffold
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.setValue
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.MutableState
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment

import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.imageResource
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.content.FileProvider
import androidx.lifecycle.viewmodel.compose.viewModel
import kotlinx.coroutines.launch
import coil.compose.rememberAsyncImagePainter
import androidx.navigation.NavController
import androidx.navigation.NavHostController
import coil.request.ImageRequest
import com.example.myfirstappkotlin.R
import com.example.myfirstappkotlin.ui.Utils.failedtoshop
import com.example.myfirstappkotlin.ui.Utils.setupwwait
import com.example.myfirstappkotlin.ui.Utils.successshop
import com.example.myfirstappkotlin.ui.model.AuthenController
import kotlinx.coroutines.delay
import java.io.File


@OptIn(
    ExperimentalMaterial3Api::class,
    ExperimentalAnimationApi::class
)
@ExperimentalMaterial3Api
@Composable
fun AccountView(
    navController: NavHostController,
    backgroundUrl: String = SessionManager.currentUser?.background
        ?.let { "$baseUrl/ImgStorage/Userbackground/$it" } ?: "",
    frameUrl: String = SessionManager.currentUser
        ?.frames?.firstOrNull { it.isused }
        ?.frameData?.url
        ?.let { "$baseUrl/Frame_avatar/$it" } ?: "",
    avatarUrl: String = SessionManager.currentUser?.avatar
        ?.takeIf { !it.isNullOrEmpty() && it != "null" }
        ?.let { "$baseUrl/ImgStorage/UserAvatar/$it" }
        ?: "",

) {
    val authenController: AuthenController = viewModel()
    val imageUri = remember { mutableStateOf<Uri?>(null) }
    val imagebgrUri = remember { mutableStateOf<Uri?>(null) }
    val user = SessionManager.currentUser
    val avatarPainter = rememberAsyncImagePainter(
        model = imageUri.value ?: ImageRequest.Builder(LocalContext.current)
            .data(avatarUrl.ifEmpty { R.drawable.nouser })
            .crossfade(true)
            .build()
    )

    val backgroundPainter = rememberAsyncImagePainter(
        model = imagebgrUri.value ?: ImageRequest.Builder(LocalContext.current)
            .data(backgroundUrl.ifEmpty { R.drawable.nologin_infobackground })
            .crossfade(true)
            .build()
    )
    var Authen = SessionManager.isAuthen
    val context = LocalContext.current
    val drawableId = R.drawable.download3
    val imageBitmap = ImageBitmap.imageResource(context.resources, drawableId)
    val scrollState = rememberScrollState()
    var showBackgroundSheet by remember { mutableStateOf(false) }
    var showAvatarSheet by remember { mutableStateOf(false) }
    val avatarUri = remember { mutableStateOf<Uri?>(null) }
    val scope = rememberCoroutineScope()
    val backgroundUri = remember { mutableStateOf<Uri?>(null) }
    var imageUri_1 by remember { mutableStateOf<Uri?>(null) }
    var chancePass by remember { mutableStateOf(false) }
    var commitCode by remember { mutableStateOf(false) }
    var isload by remember { mutableStateOf(false) }
    var isError by remember { mutableStateOf(false) }
    var isSucess by remember { mutableStateOf(false) }
    var errortille by remember { mutableStateOf("Đang xác minh") }
    var email by remember { mutableStateOf(user?.email ?: "") }

    fun uriToByteArray(context: Context, uri: Uri): ByteArray? {
        return try {
            context.contentResolver.openInputStream(uri)?.use { it.readBytes() }
        } catch (e: Exception) {
            e.printStackTrace(); null
        }
    }

    val imagePickerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.GetContent()
    ) { uri ->
        uri?.let {
            showAvatarSheet = false
            avatarUri.value = it
            scope.launch {
                val byteArray = uriToByteArray(context, it)
                if (byteArray == null) {
                    Toast.makeText(context, "Không đọc được ảnh", Toast.LENGTH_SHORT).show()
                    return@launch
                }
                try {
                    val result = authenController.UploadAvatar(context, byteArray)
                    Toast.makeText(context, result.RM, Toast.LENGTH_SHORT).show()
                    if (result.RC == 200) {
                        val meResult = authenController.fecthMe()
                        if (meResult.RC == 200) {
                            Toast.makeText(context, "Đã cập nhật ảnh đại diện", Toast.LENGTH_SHORT).show()
                        }
                    }
                } catch (e: Exception) {
                    Toast.makeText(context, "Lỗi khi upload ảnh", Toast.LENGTH_SHORT).show()
                }
            }
        }
    }

    val backgroundPickerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.GetContent()
    ) { uri ->
        uri?.let {
            showBackgroundSheet = false
            backgroundUri.value = it
            scope.launch {
                val byteArray = uriToByteArray(context, it)
                if (byteArray == null) {
                    Toast.makeText(context, "Không đọc được ảnh", Toast.LENGTH_SHORT).show()
                    return@launch
                }
                try {
                    val result = authenController.UploadBackground(context, byteArray)
                    Toast.makeText(context, result.RM, Toast.LENGTH_SHORT).show()
                    if (result.RC == 200) {
                        val meResult = authenController.fecthMe()
                        if (meResult.RC == 200) {
                            Toast.makeText(context, "Đã cập nhật ảnh nền", Toast.LENGTH_SHORT).show()
                        }
                    }
                } catch (e: Exception) {
                    Toast.makeText(context, "Lỗi khi upload ảnh", Toast.LENGTH_SHORT).show()
                }
            }
        }
    }

    val cameraLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.TakePicture()
    ) { success ->
        if (success) {
            Toast.makeText(context, "Đã chụp ảnh", Toast.LENGTH_SHORT).show()
        }
    }

    fun createImageUri(context: Context): Uri {
        val image = File(context.cacheDir, "temp_image.jpg")
        return FileProvider.getUriForFile(
            context,
            context.packageName + ".provider",
            image
        )
    }

    fun onSocialMenuClick(label: String) {
        when(label) {
            "Danh sách bạn bè" -> navController.navigate("friends_list")
            "Lời mời kết bạn" -> navController.navigate("friend_requests")
            "Danh sách follower" -> navController.navigate("followers_list")
            "Danh sách đang follow" -> navController.navigate("following_list")
        }
    }

    fun onMenuClick(label: String) {
        when (label) {
            "Làm nhiệm vụ nhận xu" -> {
                Toast.makeText(context, "Chức năng đang phát triển", Toast.LENGTH_SHORT).show()
            }
            "Xu của bạn" -> {
                navController.navigate("mycoin")
            }
            "Kho khung đại diện" -> {
                navController.navigate("framestorage")
            }
            "Đổi mật khẩu" -> {
                chancePass = true
            }
            "Nạp xu" -> {
                navController.navigate("coinstore")
            }
            "Đăng xuất" -> {
                authenController.logout(context)
                navController.navigate("home")
            }
        }
    }

    if (showBackgroundSheet) {
        ModalBottomSheet(
            onDismissRequest = { showBackgroundSheet = false },
            sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
        ) {
            Column(
                Modifier
                    .fillMaxWidth()
                    .padding(16.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Text("Chọn ảnh nền mới", fontWeight = FontWeight.Bold)
                Spacer(Modifier.height(12.dp))
                Button(onClick = {
                    imageUri_1 = createImageUri(context)
                    imageUri_1?.let { uri ->
                        cameraLauncher.launch(uri)
                    }
                }) {
                    Text("Chụp ảnh")
                }
                Button(onClick = {
                    backgroundPickerLauncher.launch("image/*")
                }) { Text("Chọn từ thư viện") }
            }
        }
    }

    if (isload) {

        AlertDialog(
            onDismissRequest = { isload = false },
            shape = RoundedCornerShape(16.dp),
            containerColor = MaterialTheme.colorScheme.surface,
            title = {
                Text(
                    text = errortille ,
                    style = MaterialTheme.typography.titleLarge,
                    color = MaterialTheme.colorScheme.onSurface
                )
            },
            text = {
                Column(verticalArrangement = Arrangement.Center,
                    horizontalAlignment = Alignment.CenterHorizontally,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    if(isError == false && isSucess == false){
                        setupwwait()
                    }else if(isError == true){
                        failedtoshop()
                    }else{
                        successshop()
                    }

                }
            },
            confirmButton = {
                if(
                    isError == true || isSucess == true
                ){
                    Button(
                        onClick = {
                            isload = false
                        },
                        colors = ButtonDefaults.buttonColors(
                            containerColor = MaterialTheme.colorScheme.primary
                        )
                    ) {
                        Text(
                            text = "Đóng",
                            color = MaterialTheme.colorScheme.onPrimary
                        )
                    }
                }

            },
            dismissButton = {

            }
        )
    }

    if (commitCode) {
        var code by remember { mutableStateOf("") }
        var newPass by remember { mutableStateOf("") }
        AlertDialog(
            onDismissRequest = { commitCode = false },
            shape = RoundedCornerShape(16.dp),
            containerColor = MaterialTheme.colorScheme.surface,
            title = {
                Text(
                    text = "Xác nhận mã code",
                    style = MaterialTheme.typography.titleLarge,
                    color = MaterialTheme.colorScheme.onSurface
                )
            },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    OutlinedTextField(
                        value = email,
                        onValueChange = {},
                        label = { Text("Email") },
                        enabled = false,
                        readOnly = true,
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                    OutlinedTextField(
                        value = newPass,
                        onValueChange = { newPass = it },
                        label = { Text("Nhập mật khẩu mới") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                    OutlinedTextField(
                        value = code,
                        onValueChange = { code = it },
                        label = { Text("Nhập mã code") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        scope.launch {
                            isload = true
                            isError = false
                            isSucess = false
                            commitCode = false
                            errortille = "Đang xác minh"
                            var res = authenController.Vetificode(user?.id ?: 0, code, newPass)

                            if (res.RC == 200) {
                                delay(1000)
                                isSucess = true
                                errortille = "Đổi mật khẩu thành công"
                                val sharedPref = context.getSharedPreferences("auth", Context.MODE_PRIVATE)
                                with(sharedPref.edit()) {
                                    putString("password", newPass)
                                    apply()
                                }
                            }else{
                                isError = true
                                errortille = res.RM
                            }
                        }

                    },
                    colors = ButtonDefaults.buttonColors(
                        containerColor = MaterialTheme.colorScheme.primary
                    )
                ) {
                    Text(
                        text = "Xác nhận",
                        color = MaterialTheme.colorScheme.onPrimary
                    )
                }
            },
            dismissButton = {
                OutlinedButton(
                    onClick = {
                        commitCode = false
                    }
                ) {
                    Text(
                        text = "Hủy",
                        color = MaterialTheme.colorScheme.primary
                    )
                }
            }
        )
    }

    if (chancePass) {
        var oldPassword by remember { mutableStateOf("") }


        AlertDialog(
            onDismissRequest = { chancePass = false },
            shape = RoundedCornerShape(16.dp),
            containerColor = MaterialTheme.colorScheme.surface,
            title = {
                Text(
                    text = "Xác minh mật khẩu",
                    style = MaterialTheme.typography.titleLarge,
                    color = MaterialTheme.colorScheme.onSurface
                )
            },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    OutlinedTextField(
                        value = email,
                        onValueChange = {},
                        label = { Text("Email") },
                        enabled = false,
                        readOnly = true,
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                    OutlinedTextField(
                        value = oldPassword,
                        onValueChange = { oldPassword = it },
                        label = { Text("Mật khẩu hiện tại") },
                        singleLine = true,
                        visualTransformation = PasswordVisualTransformation(),
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        scope.launch {
                            chancePass = false
                            errortille = "Đang xác minh"
                            isError = false
                            isload = true
                            val result = authenController.OldpassValid(user?.id ?: 0, oldPassword)
                            if(
                                result.RC == 200
                            ){
                                delay(1000)
                                isload = false
                                commitCode = true
                            }else{
                                isError = true
                                errortille = result.RM
                            }


                        }
                    },
                    colors = ButtonDefaults.buttonColors(
                        containerColor = MaterialTheme.colorScheme.primary
                    )
                ) {
                    Text(
                        text = "Xác minh",
                        color = MaterialTheme.colorScheme.onPrimary
                    )
                }
            },
            dismissButton = {
                OutlinedButton(
                    onClick = { chancePass = false }
                ) {
                    Text(
                        text = "Hủy",
                        color = MaterialTheme.colorScheme.primary
                    )
                }
            }
        )

    }

    if (showAvatarSheet) {
        ModalBottomSheet(
            onDismissRequest = { showAvatarSheet = false },
            sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
        ) {
            Column(
                Modifier
                    .fillMaxWidth()
                    .padding(16.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Text("Chọn ảnh đại diện mới", fontWeight = FontWeight.Bold)
                Spacer(Modifier.height(12.dp))
                Button(onClick = {
                    imageUri_1 = createImageUri(context)
                    imageUri_1?.let { uri ->
                        cameraLauncher.launch(uri)
                    }
                }) {
                    Text("Chụp ảnh")
                }
                Button(onClick = {
                    imagePickerLauncher.launch("image/*")
                }) { Text("Chọn từ thư viện") }
            }
        }
    }



    Scaffold(
        topBar = { /*  */ },
        bottomBar = { /*  */ }

    ) {
        Column(
            modifier = Modifier
                .padding(it)
                .fillMaxWidth()
                .verticalScroll(scrollState)
        ) {


            Box(
                modifier = Modifier
                    .fillMaxWidth()
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(2.dp)
                ) {

                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(2.dp)
                    ) {
                        Image(
                            painter = backgroundPainter,
                            contentDescription = "Background",
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(180.dp).clickable{
                                    showBackgroundSheet = true
                                },
                            contentScale = ContentScale.Crop
                        )

                        TopRightGearMenu(
                            modifier = Modifier.align(Alignment.TopEnd),
                            navController = navController,
                            avatarUri = imageUri,
                            backgroundUri = imagebgrUri,
                            onPickAvatar = { imagePickerLauncher.launch("image/*") },
                            onPickBackground = { backgroundPickerLauncher.launch("image/*") }
                        )
                    }

                    Box(
                        modifier = Modifier
                            .padding(top = 90.dp)
                            .size(150.dp)
                            .align(Alignment.TopCenter)
                    ) {

                        Image(
                            painter = avatarPainter,
                            contentDescription = "Avatar",
                            modifier = Modifier
                                .matchParentSize().clickable{
                                    showAvatarSheet = true
                                }
                                .padding(17.dp)
                                .clip(CircleShape),
                            contentScale = ContentScale.Crop
                        )
                        Image(
                            painter = rememberAsyncImagePainter(frameUrl),
                            contentDescription = "Frame Avatar",
                            modifier = Modifier
                                .matchParentSize(),
                            contentScale = ContentScale.Fit
                        )
                    }

                    Card(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 10.dp)
                            .padding(top = 240.dp)
                            .align(Alignment.TopCenter)
                    ) {
                        Box {
                            Image(
                                bitmap = imageBitmap,
                                contentDescription = null,
                                modifier = Modifier.matchParentSize(),
                                contentScale = ContentScale.Crop
                            )

                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(12.dp),
                                horizontalAlignment = Alignment.CenterHorizontally
                            ) {
                                Box(
                                    modifier = Modifier.background(
                                        color = Color.White,
                                        shape = RoundedCornerShape(6.dp)
                                    ).border(2.dp, Color.Gray, RoundedCornerShape(6.dp))
                                        .padding(horizontal = 10.dp, vertical = 6.dp)
                                ){
                                    Text(
                                        text = when {
                                            Authen && !user?.name.isNullOrEmpty() -> user!!.name
                                            Authen -> "Phàm nhân vô danh"
                                            else -> "Du khách thập phương"
                                        }
                                        ,fontSize = 22.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = Color.Black
                                    )
                                }

                                Spacer(modifier = Modifier.height(8.dp))
                                Text(
                                    text = "Tu vi: ${user?.tuvi ?: "Phàm nhân"}",
                                    fontSize = 16.sp,
                                    color = Color.Red
                                )
                            }
                        }
                    }

                    if(Authen){

                        Column(modifier = Modifier.fillMaxWidth().padding(top = 370.dp,start = 10.dp, end = 10.dp)) {
                            Text("Tài khoản",
                                fontSize = 17.sp,
                                color = Color.Cyan,
                                fontWeight = FontWeight.Bold
                            )
                            Card(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 10.dp)
                                    .padding(top = 10.dp)

                            ) {
                                Column(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(horizontal = 5.dp, vertical = 20.dp),
                                    horizontalAlignment = Alignment.Start,
                                ) {
                                    val socialItems = listOf(
                                        Pair(R.drawable.group_24px, "Danh sách bạn bè"),
                                        Pair(R.drawable.person_add_24px, "Lời mời kết bạn"),
                                        Pair(R.drawable.group_24px, "Danh sách follower"),
                                        Pair(R.drawable.person_heart_24px, "Danh sách đang follow")
                                    )
                                    socialItems.forEach { (icon, label) ->
                                        Row(
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .clickable {
                                                    onSocialMenuClick(label)
                                                }
                                                .padding(horizontal = 10.dp, vertical = 6.dp),
                                            verticalAlignment = Alignment.CenterVertically
                                        ) {
                                            Image(
                                                painter = painterResource(id = icon),
                                                contentDescription = label,
                                                modifier = Modifier.size(30.dp),
                                                colorFilter = ColorFilter.tint(Color(0xFF06c1c1))
                                            )

                                            Spacer(modifier = Modifier.width(16.dp))

                                            Text(
                                                text = label,
                                                fontSize = 18.sp,
                                                fontWeight = FontWeight.Bold,
                                                color = Color.White
                                            )

                                        }
                                        Spacer(modifier = Modifier.height(10.dp))
                                    }
                                }

                            }



                            Spacer(modifier = Modifier.height(20.dp))
                            Text("Chức năng thành viên",
                                fontSize = 17.sp,
                                color = Color.Cyan,
                                fontWeight = FontWeight.Bold
                            )
                            Card(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 10.dp)
                                    .padding(top = 10.dp)

                            ) {
                                Column(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(horizontal = 5.dp, vertical = 20.dp),
                                    horizontalAlignment = Alignment.Start,
                                ) {

                                        Column(modifier = Modifier.fillMaxWidth()) {
                                            val items = listOf(
                                                Pair(R.drawable.assignment_24px, "Làm nhiệm vụ nhận xu"),
                                                Pair(R.drawable.account_balance_24px, "Xu của bạn"),
                                                Pair(R.drawable.image_inset_24px, "Kho khung đại diện"),
                                                Pair(R.drawable.vpn_key_24px, "Đổi mật khẩu"),
                                                Pair(R.drawable.currency_exchange_24px, "Nạp xu"),
                                                Pair(R.drawable.logout_24px, "Đăng xuất")
                                            )

                                            items.forEach { (icon, label) ->
                                                Row(
                                                    modifier = Modifier
                                                        .fillMaxWidth()
                                                        .clickable { onMenuClick(label) }
                                                        .padding(horizontal = 10.dp, vertical = 6.dp),
                                                    verticalAlignment = Alignment.CenterVertically
                                                ) {
                                                    Image(
                                                        painter = painterResource(id = icon),
                                                        contentDescription = label,
                                                        modifier = Modifier.size(30.dp),
                                                        colorFilter = ColorFilter.tint(Color(0xFF06c1c1))
                                                    )

                                                    Spacer(modifier = Modifier.width(16.dp))

                                                    Text(
                                                        text = label,
                                                        color = if (label == "Nạp xu") Color.Yellow else if (label == "Đăng xuất") Color.Red else Color.White,
                                                        fontSize = 18.sp,
                                                        fontWeight = FontWeight.Bold
                                                    )
                                                }
                                                Spacer(modifier = Modifier.height(10.dp))
                                            }
                                        }



                                }
                            }

                        }
                    }


                    Column (
                        modifier = Modifier.padding(top = 360.dp ,start = 10.dp, end = 10.dp)
                    ) {
                        if(!Authen){
                            Text("Chức năng khách",
                                fontSize = 17.sp,
                                color = Color.Red,
                                fontWeight = FontWeight.Bold
                            )
                            Spacer(modifier = Modifier.height(10.dp))
                            Column(
                                modifier = Modifier.fillMaxWidth().background(color = Color(0xFF2C2C2C), shape = RoundedCornerShape(10.dp)),
                                horizontalAlignment = Alignment.CenterHorizontally
                            ) {
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(top = 10.dp)
                                        .padding(horizontal = 5.dp)
                                        .clickable {
                                            navController.navigate("login?isLogon=true")
                                        },
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Image(
                                        painter = painterResource(id = R.drawable.login_24px),
                                        contentDescription = "Login",
                                        modifier = Modifier
                                            .weight(1f)
                                            .size(30.dp),
                                        colorFilter = ColorFilter.tint(Color(0xFF06c1c1))
                                    )

                                    Text(
                                        text = "Đăng nhập",
                                        modifier = Modifier.weight(4f),
                                        color = Color.Cyan,
                                        fontSize = 18.sp,
                                        fontWeight = FontWeight.Bold
                                    )
                                }

                                Spacer(modifier = Modifier.height(20.dp))
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(bottom = 10.dp)
                                        .padding(horizontal = 5.dp)
                                        .clickable {
                                            navController.navigate("login?isLogon=false")
                                        },
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Image(
                                        painter = painterResource(id = R.drawable.person_add_24px),
                                        contentDescription = "Login",
                                        modifier = Modifier
                                            .weight(1f)
                                            .size(30.dp),
                                        colorFilter = ColorFilter.tint(Color(0xFF06c1c1))
                                    )

                                    Text(
                                        text = "Đăng ký",
                                        modifier = Modifier.weight(4f),
                                        color = Color.Cyan,
                                        fontSize = 18.sp,
                                        fontWeight = FontWeight.Bold
                                    )
                                }

                            }

                        }
                    }



                }

            }

        }

    }



}




@Composable
fun TopRightGearMenu(
    modifier: Modifier = Modifier,
    navController: NavController,
    avatarUri: MutableState<Uri?>,
    backgroundUri: MutableState<Uri?>,
    onPickAvatar: (() -> Unit)? = null,
    onPickBackground: (() -> Unit)? = null
) {
    val Authen = SessionManager.isAuthen
    var expanded by remember { mutableStateOf(false) }
    val context = LocalContext.current
    val authenController: AuthenController = viewModel()
    var pendingAction by remember { mutableStateOf<String?>(null) }



    val permissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { isGranted ->
        if (isGranted) {
            when (pendingAction) {
                "background" -> onPickBackground?.invoke()
                "avatar" -> onPickAvatar?.invoke()
            }
        } else {
            Toast.makeText(context, "Bạn chưa cấp quyền truy cập ảnh", Toast.LENGTH_SHORT).show()
        }
        pendingAction = null
    }

    fun requestImagePermission() {
        val permission = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            Manifest.permission.READ_MEDIA_IMAGES
        } else {
            Manifest.permission.READ_EXTERNAL_STORAGE
        }
        permissionLauncher.launch(permission)
    }




    Box(
        modifier = modifier
            .padding(8.dp)
            .size(50.dp)
            .clip(CircleShape)
            .background(MaterialTheme.colorScheme.surface)
            .clickable { expanded = true },
        contentAlignment = Alignment.Center
    ) {
        Icon(
            imageVector = Icons.Default.Settings,
            contentDescription = "Cài đặt",
            tint = MaterialTheme.colorScheme.onSurface
        )

        DropdownMenu(
            expanded = expanded,
            onDismissRequest = { expanded = false }
        ) {
            DropdownMenuItem(
                text = { Text("Cài đặt tài khoản") },
                onClick = {
                    expanded = false
                        Toast.makeText(
                            context,
                            "Chức năng đang phát triển",
                            Toast.LENGTH_SHORT
                        ).show(
                    )
                }
            )
            DropdownMenuItem(
                text = { Text("Đổi ảnh nền") },
                onClick = {
                    expanded = false
                    if(Authen){
                        pendingAction = "background"
                        requestImagePermission()
                    }else{
                        navController.navigate("login?isLogon=true") {
                            popUpTo("home") { inclusive = false }
                        }
                        Toast.makeText(context, "Bạn chưa đăng nhập", Toast.LENGTH_SHORT).show()
                    }

                }
            )
            DropdownMenuItem(
                text = { Text("Đổi Avatar") },
                onClick = {
                    expanded = false
                    if(Authen){
                        pendingAction = "avatar"
                        requestImagePermission()
                    }else{
                        navController.navigate("login?isLogon=true") {
                            popUpTo("home") { inclusive = false }
                        }
                        Toast.makeText(context, "Bạn chưa đăng nhập", Toast.LENGTH_SHORT).show()
                    }

                }
            )
            if(!Authen) {
                DropdownMenuItem(
                    text = { Text("Đăng nhập") },
                    onClick = {
                        expanded = false
                        navController.navigate("login?isLogon=true") {
                            popUpTo("home") { inclusive = false }
                        }
                    }
                )
            }else{
                DropdownMenuItem(
                    text = { Text("Đăng xuất") },
                    onClick = {
                        expanded = false
                        navController.navigate("home")
                        authenController.logout(context)
                    }
                )
            }

        }
    }
}
