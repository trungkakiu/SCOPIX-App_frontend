package com.example.myfirstappkotlin.ui.View

import ApiClient.baseUrl
import AppBottomBar
import androidx.compose.animation.ExperimentalAnimationApi
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.Button
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.Menu
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.Icon
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Tab
import androidx.compose.material3.TabRow
import androidx.compose.material3.TabRowDefaults
import androidx.compose.material3.TabRowDefaults.tabIndicatorOffset
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.unit.dp
import androidx.navigation.NavController
import androidx.navigation.NavHostController
import coil.compose.rememberImagePainter
import com.example.myfirstappkotlin.data.Singleton.ComicMarkData
import com.example.myfirstappkotlin.data.Singleton.ReadingMarkComicSession
import com.example.myfirstappkotlin.data.repository.Comic_mark_controller
import kotlinx.coroutines.async
import kotlinx.coroutines.awaitAll
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch




@OptIn(ExperimentalAnimationApi::class, ExperimentalFoundationApi::class)
@Composable
fun Comic_mark_store(navController: NavHostController) {
    val session = ReadingMarkComicSession()
    val manager = ComicMarkData
    val pagerState = rememberPagerState(pageCount = { 3 })
    val user = SessionManager.currentUser
    val comicMarkController = Comic_mark_controller()
    val scope = rememberCoroutineScope()


    LaunchedEffect(Unit) {
        if (manager.Storage.value.isEmpty() && user != null) {
            val loaded = session.getComicMarkSession(navController.context).first()
            manager.isLoad.value = loaded

            if (!loaded) {
                val ressaveDeferred = async { comicMarkController.getComicMarkSession(user.id) }
                val reslikeDeferred = async { comicMarkController.getComicMarkLikedSession(user.id) }

                val (ressave, reslike) = awaitAll(ressaveDeferred, reslikeDeferred)

                manager.Storage.value = ressave.RD
                manager.LikeStore.value = reslike.RD
                manager.isLoad.value = true

            }
        }
    }


    val tabs = listOf(
        "Đã lưu" to Icons.Default.Menu,
        "Đã xem" to Icons.Default.Search,
        "Yêu thích" to Icons.Default.Favorite
    )

    Scaffold(
        topBar = { /*  */ },
        bottomBar = { /*  */ }
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
        ) {
            TabRow(
                selectedTabIndex = pagerState.currentPage,
                containerColor = Color(0xFF1A1C1C),
                contentColor = Color.White,
                indicator = { tabPositions ->
                    TabRowDefaults.Indicator(
                        Modifier
                            .tabIndicatorOffset(tabPositions[pagerState.currentPage])
                            .height(3.dp),
                        color = Color(0xFF00FFFF)
                    )
                }
            ) {
                tabs.forEachIndexed { index, (title, icon) ->
                    val selected = pagerState.currentPage == index
                    Tab(
                        modifier = Modifier.padding(top = 20.dp),
                        selected = selected,
                        onClick = { scope.launch { pagerState.animateScrollToPage(index) } },
                        text = {
                            Text(
                                text = title,
                                color = if (selected) Color(0xFF01E6E6) else Color.White
                            )
                        },
                        icon = {
                            Icon(
                                imageVector = icon,
                                contentDescription = title,
                                tint = if (selected) Color(0xFF01E6E6) else Color.White
                            )
                        }
                    )
                }
            }

            HorizontalPager(
                state = pagerState,
                modifier = Modifier.fillMaxSize()
            ) { page ->
                when (page) {
                    0 -> ComicSave(navController)
                    1 -> LastRead()
                    2 -> ComicLiked(navController)
                }
            }
        }
    }

}

@Composable
fun ComicSave(navController: NavController) {
    val Authen = SessionManager.isAuthen;
    if(!Authen){
        Column(
            modifier = Modifier.fillMaxSize().fillMaxHeight(),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ){
            Text("Đăng nhập để sử dụng chức năng này", color = Color.White)

            Spacer(modifier = Modifier.height(16.dp))

            Button(
                onClick = {
                    navController.navigate("login")
                },

            ) {
                Text("Đăng nhập")
            }
        }
    }else{
        LazyVerticalGrid(
            columns = GridCells.Fixed(3),
            modifier = Modifier
                .fillMaxSize()
                .background(Color(0xFF1A1C1C))
        ) {
            items(
                items = ComicMarkData.Storage.value,
                key = { it.id }
            ) { item ->
                Box(
                    modifier = Modifier
                        .padding(6.dp)
                        .height(200.dp)
                        .clip(RoundedCornerShape(12.dp))
                        .background(Color.Black)
                        .clickable {
                            navController.navigate("comicdetail/${item.id}")
                        }
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxSize()
                    ) {
                        Image(
                            painter = rememberImagePainter(
                                data = "${baseUrl}/ImgStorage/Comic/CoverImg/${item.cover_url}"
                            ),
                            contentDescription = null,
                            modifier = Modifier
                                .fillMaxWidth()
                                .weight(0.7f)
                                ,
                            contentScale = ContentScale.Crop
                        )

                        Text(
                            text = item.title,
                            color = Color.White,
                            modifier = Modifier
                                .fillMaxWidth()
                                .weight(0.3f)
                                .padding(6.dp),
                            maxLines = 2
                        )
                    }
                }

            }
        }

    }

}

@Composable
fun LastRead() {
    Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
        Text("Danh sách đã xem", color = Color.White)
    }
}

@Composable
fun ComicLiked(navController: NavController) {
    val Authen = SessionManager.isAuthen;
    if(!Authen){
        Column(
            modifier = Modifier.fillMaxSize(),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ){

            Text("Đăng nhập để sử dụng chức năng này", color = Color.White)

            Spacer(modifier = Modifier.height(16.dp))

            Button(
                onClick = {
                    navController.navigate("login")
                },

                ) {
                Text("Đăng nhập")
            }
        }

    }else{
        LazyVerticalGrid(
            columns = GridCells.Fixed(3),
            modifier = Modifier
                .fillMaxSize()
                .background(Color(0xFF1A1C1C))
        ) {
            items(
                items = ComicMarkData.LikeStore.value,
                key = { it.id }
            ) { item ->
                Box(
                    modifier = Modifier
                        .padding(6.dp)
                        .height(200.dp)
                        .clip(RoundedCornerShape(12.dp))
                        .background(Color.Black)
                        .clickable {
                            navController.navigate("comicdetail/${item.id}")
                        }
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxSize()
                    ) {
                        Image(
                            painter = rememberImagePainter(
                                data = "${baseUrl}/ImgStorage/Comic/CoverImg/${item.cover_url}"
                            ),
                            contentDescription = null,
                            modifier = Modifier
                                .fillMaxWidth()
                                .weight(0.7f)
                            ,
                            contentScale = ContentScale.Crop
                        )

                        Text(
                            text = item.title,
                            color = Color.White,
                            modifier = Modifier
                                .fillMaxWidth()
                                .weight(0.3f)
                                .padding(6.dp),
                            maxLines = 2
                        )
                    }
                }

            }
        }
    }
}
