package com.example.myfirstappkotlin.ui.View

import ApiClient.baseUrl
import AppBottomBar
import HomePage
import SessionManager
import android.util.Log
import android.widget.Toast
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.Image
import androidx.compose.runtime.toMutableStateList
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.runtime.getValue
import androidx.compose.runtime.setValue
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.TabRow
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.remember
import androidx.compose.material3.Text
import androidx.compose.runtime.MutableState
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.snapshots.SnapshotStateList
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavHostController
import coil.compose.AsyncImage
import coil.compose.AsyncImagePainter
import coil.compose.rememberAsyncImagePainter
import coil.request.ImageRequest
import com.example.myfirstappkotlin.R
import com.example.myfirstappkotlin.data.models.Frame
import com.example.myfirstappkotlin.data.models.UserInfo
import com.example.myfirstappkotlin.ui.Layout.BackNavBar
import com.example.myfirstappkotlin.ui.Utils.failedtoshop
import com.example.myfirstappkotlin.ui.Utils.setupwwait
import com.example.myfirstappkotlin.ui.Utils.shopingwaitanimation
import com.example.myfirstappkotlin.ui.Utils.successshop
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

@OptIn(ExperimentalFoundationApi::class)
@Composable
fun FrameStore(navController: NavHostController) {
    val user = remember { mutableStateOf(SessionManager.currentUser) }
    val homePage: HomePage = viewModel()
    val context = LocalContext.current
    var currentFrame = remember { mutableStateOf("") }
    var scope = rememberCoroutineScope()
    val framelist = remember { mutableStateListOf<Frame>() }
    var showConfirm = remember{ mutableStateOf(false) }

    fun fetchData() {
        scope.launch {
            currentFrame.value = user?.value?.frames
                ?.firstOrNull { it.isused }
                ?.frameData?.url
                ?.let { "$baseUrl/Frame_avatar/$it" } ?: ""

            Log.d("currentFrame", currentFrame.value)

            val res = homePage.FectAllFrame()
            if (res.RC == 200) {
                framelist.clear()
                framelist.addAll(res.RD ?: emptyList())
            } else {
                Toast.makeText(context, res.RM, Toast.LENGTH_SHORT).show()
                navController.navigate("home")
            }
        }
    }

    LaunchedEffect(Unit) {
        fetchData()
    }


    Scaffold(
        topBar = {
            BackNavBar(
                title = "Scopix Store",
                onBackClick = { navController.popBackStack() }
            )
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
        ) {

            Box(
                modifier = Modifier
                    .weight(1f)
                    .padding(2.dp, top = 6.dp, bottom = 6.dp)
                    .fillMaxWidth()
                    .border(
                        width = 1.dp,
                        color = Color.Gray,
                        shape = RoundedCornerShape(8.dp)
                    )
            ) {
                Box(
                    modifier = Modifier
                        .align(Alignment.TopEnd)
                        .padding(10.dp)
                        .border(
                            width = 1.dp,
                            color = Color.Gray,
                            shape = RoundedCornerShape(8.dp)
                        )
                        .padding(3.dp)
                        .padding(horizontal = 6.dp)
                ) {
                    Row(
                        modifier = Modifier.align(alignment = Alignment.Center),
                        verticalAlignment = Alignment.CenterVertically
                    ){
                        Text("${user?.value?.coin}")
                        Spacer(modifier = Modifier.width(4.dp))
                        Image(
                            painter = painterResource(id = R.drawable.paid_24px),
                            contentDescription = "coin",
                            modifier = Modifier.size(20.dp),
                            colorFilter = ColorFilter.tint(Color.Yellow)
                        )
                    }
                }

                Box(
                    modifier = Modifier
                        .size(170.dp)
                        .align(Alignment.Center)
                ) {

                    AsyncImage(
                        model = ImageRequest.Builder(LocalContext.current)
                            .data("$baseUrl/ImgStorage/UserAvatar/${user?.value?.avatar}")
                            .crossfade(true)
                            .build(),
                        contentDescription = null,
                        contentScale = ContentScale.Crop,
                        modifier = Modifier
                            .matchParentSize()
                            .padding(16.dp)
                            .clip(CircleShape),
                        placeholder = painterResource(id = R.drawable.loadingcatwait),
                        error = painterResource(id = R.drawable.errorimg)
                    )

                    AsyncImage(
                        model = ImageRequest.Builder(LocalContext.current)
                            .data(currentFrame.value)
                            .crossfade(true)
                            .build(),
                        contentDescription = null,
                        contentScale = ContentScale.Crop,
                        modifier = Modifier.fillMaxSize(),
                        placeholder = painterResource(id = R.drawable.loadingcatwait),
                        error = painterResource(id = R.drawable.errorimg)
                    )

                }

            }


            LazyVerticalGrid(
                columns = GridCells.Fixed(3),
                modifier = Modifier
                    .weight(2f)
                    .fillMaxWidth()
            ) {
                items(framelist.size) { index ->
                    val ownedFrameIds = SessionManager.currentUser?.frames?.map { it.frameData?.id } ?: emptyList()
                    val usedFrameIds = SessionManager.currentUser?.frames
                        ?.filter { it.isused }
                        ?.mapNotNull { it.frameData?.id } ?: emptyList()

                    val isUsed = framelist[index].id in usedFrameIds
                    val isOwner = framelist[index].id in ownedFrameIds
                    FrameCard(frame = framelist[index], currentFrame = currentFrame, homePage = homePage, isOwner =  isOwner, isUsed = isUsed,   onTransactionSuccess = {  } , user = user)
                }
            }
        }
    }




}


@Composable
fun FrameCard(
    frame: Frame,
    currentFrame: MutableState<String> = remember { mutableStateOf("") },
    homePage: HomePage = viewModel(),
    isOwner: Boolean = false,
    isUsed: Boolean = false,
    onTransactionSuccess: () -> Unit,
    user: MutableState<UserInfo?>,
) {
    var showConfirm by remember { mutableStateOf(false) }
    var cancelTransaction by remember { mutableStateOf(false) }
    var scope = rememberCoroutineScope()
    var isLoaded by remember { mutableStateOf(false) }
    var isendhttp by remember { mutableStateOf(false) }
    var issuccess by remember { mutableStateOf(false) }
    var titleShop by remember { mutableStateOf("") }
    var showUseCurrent by remember { mutableStateOf(false) }
    var isShopingAction by remember { mutableStateOf(false) }


    Column(
        modifier = Modifier
            .padding(2.dp)
            .fillMaxWidth()
            .clickable {
                currentFrame.value = "$baseUrl/Frame_avatar/${frame.url}"
            }
            .border(
                width = 1.dp,
                color = Color.Gray,
                shape = RoundedCornerShape(8.dp)
            )
            .clip(RoundedCornerShape(8.dp))
            .padding(5.dp)
    ) {

        Box(
            modifier = Modifier
                .fillMaxWidth()
                .aspectRatio(1f),
            contentAlignment = Alignment.Center
        ) {
            AsyncImage(
                model = ImageRequest.Builder(LocalContext.current)
                    .data("$baseUrl/Frame_avatar/${frame.url}")
                    .crossfade(true)
                    .build(),
                contentDescription = null,
                contentScale = ContentScale.Crop,
                modifier = Modifier.matchParentSize(),
                placeholder = painterResource(id = R.drawable.loadingcatwait),
                error = painterResource(id = R.drawable.errorimg)
            )
        }

        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(top = 4.dp),
            verticalArrangement = Arrangement.Center,
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(
                text = frame.framename,
                modifier = Modifier.padding(bottom = 2.dp),
                fontSize = 10.sp
            )

            Box(
                modifier = Modifier
                    .size(width = 80.dp, height = 40.dp)
                    .border(
                        width = 1.dp,
                        color = Color.Gray,
                        shape = RoundedCornerShape(8.dp)
                    )
                    .clickable {
                        if(!isOwner){
                            showConfirm = true
                        }else if(!isUsed){
                            showUseCurrent = true
                        }
                    },
                contentAlignment = Alignment.Center
            ) {
                if(isUsed){
                    Image(
                        painter = painterResource(id = R.drawable.check_24px),
                        contentDescription = "coin",
                        modifier = Modifier.size(20.dp),
                        colorFilter = ColorFilter.tint(Color.Yellow)
                    )
                }else if(isOwner){
                    Text("Sở hữu")
                }else{
                    Row(
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(text = "${frame.price}")
                        Spacer(modifier = Modifier.width(4.dp))
                        Image(
                            painter = painterResource(id = R.drawable.paid_24px),
                            contentDescription = "coin",
                            modifier = Modifier.size(20.dp),
                            colorFilter = ColorFilter.tint(Color.Yellow)
                        )
                    }
                }

            }

            if (isLoaded) {
                AlertDialog(
                    onDismissRequest = {  },
                    title = {
                        Text(
                            text = titleShop,
                            fontWeight = FontWeight.Bold,
                            fontSize = 20.sp,
                            color = Color(0xFF4DD0E1)
                        )

                    },
                    text = {
                        Column(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            if(!isendhttp){
                                if(isShopingAction){
                                    shopingwaitanimation()
                                }else{
                                    setupwwait()
                                }

                            }else{
                                if(issuccess){
                                    successshop()
                                }else{
                                    failedtoshop()
                                }
                            }

                        }
                    },

                    confirmButton = {
                        Button(
                            onClick = {
                                if(isendhttp){
                                    isLoaded = !isLoaded
                                    isendhttp = false
                                }
                            },
                            colors = ButtonDefaults.buttonColors(
                                containerColor = if(isendhttp && issuccess) Color(0xFF4DD0E1) else Color(0xFFB0BEC5),
                                contentColor = Color.Black
                            ),
                            shape = RoundedCornerShape(10.dp),
                            modifier = Modifier.padding(end = 8.dp)
                        ) {
                            Text("Đóng")
                        }
                    }
                )
            }

            if(showUseCurrent){
                AlertDialog(
                    onDismissRequest = { showConfirm = false },
                    title = {
                        Text(
                            frame.framename,
                            fontWeight = FontWeight.Bold,
                            fontSize = 20.sp,
                            color = Color(0xFF4DD0E1)
                        )
                    },
                    text = {
                        Column {
                            Spacer(modifier = Modifier.height(8.dp))
                            Text(
                                "Sử dụng Frame này?",
                                fontSize = 16.sp,
                                color = Color(0xFFB0BEC5)
                            )
                            Spacer(modifier = Modifier.height(8.dp))
                        }
                    },
                    confirmButton = {
                        Button(
                            onClick = {
                                showUseCurrent = false
                                scope.launch {
                                    isLoaded = true
                                    titleShop = "Xin chờ!"
                                    isendhttp = false
                                    isShopingAction = false
                                    val result = homePage.setDefaultFrame(user.value?.id ?: 0, frame.id)
                                    delay(2000)
                                    if(result.RC == 200){
                                        isendhttp = true
                                        issuccess = true
                                        titleShop = "Sử dụng thành công!"
                                        SessionManager.currentUser?.let { user ->
                                            val selectedFrameId = frame.id
                                            val updatedFrames = user.frames.map { userFrame ->
                                                when {
                                                    userFrame.isused -> userFrame.copy(isused = false)
                                                    userFrame.frameData?.id == selectedFrameId -> userFrame.copy(isused = true)
                                                    else -> userFrame
                                                }
                                            }
                                            val updatedUser = user.copy(frames = updatedFrames)
                                            SessionManager.currentUser = updatedUser
                                        }
                                    }else{
                                        isendhttp = true
                                        issuccess = false
                                        titleShop = result.RM
                                    }

                                }

                            },

                            colors = ButtonDefaults.buttonColors(
                                containerColor = Color(0xFF4DD0E1),
                                contentColor = Color.Black
                            ),
                            shape = RoundedCornerShape(10.dp),
                            modifier = Modifier.padding(end = 8.dp)
                        ) {
                            Text("Sử dụng")
                        }
                    },
                    dismissButton = {
                        OutlinedButton(
                            onClick = { showUseCurrent = false },
                            border = BorderStroke(1.dp, Color.Gray),
                            colors = ButtonDefaults.outlinedButtonColors(
                                contentColor = Color(0xFFB0BEC5)
                            ),
                            shape = RoundedCornerShape(10.dp)
                        ) {
                            Text("Hủy")
                        }
                    },
                    containerColor = Color(0xFF263238),
                    shape = RoundedCornerShape(16.dp)
                )
            }

            if (cancelTransaction) {
                AlertDialog(
                    onDismissRequest = { showConfirm = false },
                    title = {
                        Text(
                            "Giao dịch thất bại!",
                            fontWeight = FontWeight.Bold,
                            fontSize = 20.sp,
                            color = Color.Red
                        )
                    },
                    text = {
                        Column {
                            Text(
                                "Số dư xu của bạn không đủ",
                                fontSize = 16.sp,
                                color = Color(0xFFB0BEC5)
                            )
                            Spacer(modifier = Modifier.height(8.dp))
                            val missing = (frame.price - (user?.value?.coin ?: 0))
                            if (missing > 0) {
                                Text(
                                    "Còn thiếu: $missing xu",
                                    fontSize = 18.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = Color(0xFFFFC107)
                                )
                            }
                        }
                    },
                    confirmButton = {
                        Button(
                            onClick = { cancelTransaction = false },
                            colors = ButtonDefaults.buttonColors(
                                containerColor = Color(0xFF4DD0E1),
                                contentColor = Color.Black
                            ),
                            shape = RoundedCornerShape(10.dp),
                            modifier = Modifier.padding(end = 8.dp)
                        ) {
                            Text("Nạp xu")
                        }
                    },
                    dismissButton = {
                        OutlinedButton(
                            onClick = { cancelTransaction = false },
                            border = BorderStroke(1.dp, Color.Gray),
                            colors = ButtonDefaults.outlinedButtonColors(
                                contentColor = Color(0xFFB0BEC5)
                            ),
                            shape = RoundedCornerShape(10.dp)
                        ) {
                            Text("Hủy")
                        }
                    },
                    containerColor = Color(0xFF263238),
                    shape = RoundedCornerShape(16.dp)
                )
            }

            if (showConfirm) {
                AlertDialog(
                    onDismissRequest = { showConfirm = false },
                    title = {
                        Text(
                            "Xác nhận giao dịch",
                            fontWeight = FontWeight.Bold,
                            fontSize = 20.sp,
                            color = Color(0xFF4DD0E1)
                        )
                    },
                    text = {
                        Column {
                            Text(
                                "Bạn có chắc chắn muốn mua gói này?",
                                fontSize = 16.sp,
                                color = Color(0xFFB0BEC5)
                            )
                            Spacer(modifier = Modifier.height(8.dp))
                            Text(
                                "Giá trị: ${frame.price} xu",
                                fontSize = 18.sp,
                                fontWeight = FontWeight.Bold,
                                color = Color(0xFFFFC107)
                            )
                        }
                    },
                    confirmButton = {
                        Button(
                            onClick = {
                                showConfirm = false
                                scope.launch {
                                    if((user?.value?.coin ?: 0) < frame.price){
                                        cancelTransaction = true
                                    }else{
                                        isLoaded = true
                                        isShopingAction = true
                                        var res = homePage.buyFrame(frame.id, (user?.value?.id ?: 0))
                                        delay(2000)
                                        if (res.RC == 200) {
                                            onTransactionSuccess()
                                            val updatedUser = user.value?.copy(
                                                coin = res.RD?.coin ?: 0,
                                                frames = res.RD?.frames ?: emptyList()
                                            )
                                            user.value = updatedUser
                                            SessionManager.currentUser = updatedUser
                                            isendhttp = true
                                            issuccess = true
                                            titleShop = "Giao dịch thành công!"
                                        }else{
                                                isendhttp = true
                                                titleShop = res.RM
                                                issuccess = false
                                            }

                                        }
                                }

                            },

                            colors = ButtonDefaults.buttonColors(
                                containerColor = Color(0xFF4DD0E1),
                                contentColor = Color.Black
                            ),
                            shape = RoundedCornerShape(10.dp),
                            modifier = Modifier.padding(end = 8.dp)
                        ) {
                            Text("Mua")
                        }
                    },
                    dismissButton = {
                        OutlinedButton(
                            onClick = { showConfirm = false },
                            border = BorderStroke(1.dp, Color.Gray),
                            colors = ButtonDefaults.outlinedButtonColors(
                                contentColor = Color(0xFFB0BEC5)
                            ),
                            shape = RoundedCornerShape(10.dp)
                        ) {
                            Text("Hủy")
                        }
                    },
                    containerColor = Color(0xFF263238),
                    shape = RoundedCornerShape(16.dp)
                )
            }
        }
    }
}
