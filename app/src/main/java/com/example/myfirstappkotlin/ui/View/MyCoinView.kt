package com.example.myfirstappkotlin.ui.View

import ApiClient.baseUrl
import android.net.Uri
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import java.time.Instant
import java.time.ZoneId
import java.time.format.DateTimeFormatter
import androidx.compose.material.Icon
import androidx.compose.foundation.lazy.items
import androidx.compose.material.Scaffold
import androidx.compose.material.Text
import androidx.compose.material3.Button
import androidx.compose.runtime.Composable
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavController
import androidx.navigation.NavHostController
import coil.compose.rememberAsyncImagePainter
import coil.request.ImageRequest
import com.example.myfirstappkotlin.R
import com.example.myfirstappkotlin.data.models.FetchCoinRS
import com.example.myfirstappkotlin.ui.Layout.BackNavBar
import androidx.compose.runtime.getValue
import androidx.compose.runtime.setValue
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.rememberCoroutineScope
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.myfirstappkotlin.data.models.coinRS
import com.example.myfirstappkotlin.ui.Utils.nothinghere
import com.example.myfirstappkotlin.ui.Utils.setupwwait
import com.example.myfirstappkotlin.ui.model.AuthenController
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

@Composable
fun MyCoinView(navController: NavController){
    var user = SessionManager.currentUser
    var authenController: AuthenController = viewModel()
    var listCointransaction = remember { mutableStateListOf<coinRS>() }

    var avatarUrl: String = SessionManager.currentUser?.avatar
    ?.takeIf { !it.isNullOrEmpty() && it != "null" }
        ?.let { "$baseUrl/ImgStorage/UserAvatar/$it" }
        ?: ""
    var frameUrl: String = SessionManager.currentUser
    ?.frames?.firstOrNull { it.isused }
        ?.frameData?.url
        ?.let { "$baseUrl/Frame_avatar/$it" } ?: ""

    var isload by remember { mutableStateOf(false) }
    val imageUri = remember { mutableStateOf<Uri?>(null) }
    val avatarPainter = rememberAsyncImagePainter(
        model = imageUri.value ?: ImageRequest.Builder(LocalContext.current)
            .data(avatarUrl.ifEmpty { R.drawable.nouser })
            .crossfade(true)
            .build()
    )

    val listState = rememberLazyListState()


    LaunchedEffect(Unit) {
        isload = true
        val res = authenController.fetchCointransaction(user?.id ?: 0)
        if (res.RC == 200) {
            listCointransaction.clear()
            listCointransaction.addAll(res.RD ?: emptyList())
            delay(2000)
            isload = false
        }
    }


    Scaffold(
        topBar = {
            BackNavBar(
                title = "Profile",
                onBackClick = { navController.popBackStack() }
            )
        },
        bottomBar = {

        }
    ) {
        Column(
            modifier = Modifier.fillMaxSize().background(color = Color(0xFF1E1E1E)).padding(it).padding(10.dp),

        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box(
                    modifier = Modifier
                        .size(130.dp)
                        .clip(CircleShape)
                ) {
                    Image(
                        painter = avatarPainter,
                        contentDescription = "Avatar",
                        modifier = Modifier
                            .matchParentSize()
                            .padding(17.dp)
                            .clip(CircleShape),
                        contentScale = ContentScale.Crop
                    )
                    Image(
                        painter = rememberAsyncImagePainter(frameUrl),
                        contentDescription = "Frame Avatar",
                        modifier = Modifier
                            .matchParentSize().padding(10.dp),
                        contentScale = ContentScale.Fit
                    )
                }

                Spacer(modifier = Modifier.width(16.dp))

                Column(
                    modifier = Modifier
                        .weight(1f)
                        .background(Color(0x33000000), shape = RoundedCornerShape(12.dp))
                        .padding(12.dp)
                ) {
                    Text(
                        text = user?.name ?: "Vô danh",
                        style = TextStyle(
                            fontSize = 20.sp,
                            fontWeight = FontWeight.Bold,
                            color = Color(0xFFFFC107)
                        ),
                        maxLines = 1
                    )
                    Spacer(modifier = Modifier.height(6.dp))
                    Text(
                        text = user?.email ?: "Không có email",
                        style = TextStyle(
                            fontSize = 14.sp,
                            color = Color.White.copy(alpha = 0.85f)
                        ),
                        maxLines = 1
                    )
                }
            }


            Row(
                modifier = Modifier.background(color = Color.White, shape = CircleShape)
                    .border(
                        width = 2.dp,
                        color = Color(0xFFFFC107),
                        shape = CircleShape
                    )
                    .align(Alignment.CenterHorizontally)
                    .padding(top = 10.dp).width(350.dp)
                    .height(40.dp)

                ,horizontalArrangement = androidx.compose.foundation.layout.Arrangement.Center
            ){
                androidx.compose.material3.Text(
                    buildAnnotatedString {
                        withStyle(
                            style = SpanStyle(
                                color = Color(0xFFFFC107),
                                fontWeight = FontWeight.Bold
                            )
                        ) {
                            append("Xu: ")
                        }
                        withStyle(
                            style = SpanStyle(
                                color = Color(0xFFFFC107),
                                fontWeight = FontWeight.Bold
                            )
                        ) {
                            append(user?.coin.toString() ?: "0")
                        }
                    },
                    style = TextStyle(fontSize = 20.sp, color = Color.White)
                )
            }

            Spacer(modifier = Modifier.height(15.dp))

            Button(
                modifier = Modifier.background(color = Color.White, shape = CircleShape)
                    .border(
                        width = 2.dp,
                        color = Color(0xFFFFC107),
                        shape = CircleShape
                    )
                    .align(Alignment.CenterHorizontally)
                    .width(150.dp)
                    .height(35.dp),
                onClick = {
                    navController.navigate("coinstore")
                }
            ){
                Row{
                    Text("Nạp thêm", style = TextStyle(fontSize = 12.sp))
                    Spacer(modifier = Modifier.width(5.dp))
                    Icon(
                        painter = rememberAsyncImagePainter(R.drawable.paid_24px),
                        contentDescription = "addcoin"
                        ,modifier = Modifier.size(30.dp)
                    )

                }
            }
            Text(
                text = "Lịch sử giao dịch",
                fontSize = 18.sp,
                fontWeight = FontWeight.Bold,
                color = Color.White,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 12.dp, horizontal = 16.dp)
            )
            if(isload){
                Box(
                    modifier = Modifier.weight(1f).fillMaxWidth(),
                    contentAlignment = Alignment.Center,
                ){
                    setupwwait()
                }
            }else{
                if(listCointransaction.isEmpty()){
                    Column(
                        verticalArrangement = Arrangement.Center,
                        modifier = Modifier.fillMaxWidth().fillMaxHeight(),
                        horizontalAlignment = Alignment.CenterHorizontally

                    ) {
                        Box(
                            modifier = Modifier.clip(
                                shape = CircleShape
                            ),
                            contentAlignment = Alignment.Center,
                        ){
                            nothinghere()
                        }
                        Spacer(modifier = Modifier.height(10.dp))
                        Text(
                            text = "Không có giao dịch nào",
                            fontSize = 18.sp,
                            fontWeight = FontWeight.Bold,
                            color = Color.White,
                        )
                    }
                }else{
                    LazyColumn(
                        state = listState,
                        modifier = Modifier
                            .weight(1f)
                            .fillMaxWidth()
                    ) {
                        items(listCointransaction) { item ->
                            val formattedDate = try {
                                Instant.parse(item.createdAt)
                                    .atZone(ZoneId.systemDefault())
                                    .format(DateTimeFormatter.ofPattern("dd/MM/yyyy : HH:mm"))
                            } catch (e: Exception) {
                                "No value"
                            }

                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 12.dp, vertical = 6.dp)
                                    .clip(RoundedCornerShape(12.dp))
                                    .background(Color(0xFF2C2C2C))
                                    .border(1.dp, Color(0xFF444444), RoundedCornerShape(12.dp))
                                    .padding(16.dp)
                            ) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween
                                ) {
                                    Column{
                                        Text(
                                            text = item.content,
                                            color = Color.White,
                                            fontSize = 15.sp,
                                            fontWeight = FontWeight.Medium
                                        )
                                        Spacer(
                                            modifier = Modifier.height(10.dp)
                                        )
                                        Text(
                                            text = formattedDate,
                                            color = Color.White,
                                            fontSize = 12.sp,
                                            fontWeight = FontWeight.Light
                                        )
                                    }

                                    Text(
                                        text = item.amount.toString(),
                                        color = if(item.type.equals("spend") == true) Color.Red else Color.Green,
                                        fontSize = 15.sp,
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
