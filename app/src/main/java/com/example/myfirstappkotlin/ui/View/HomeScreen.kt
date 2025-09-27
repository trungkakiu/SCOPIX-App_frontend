import ApiClient.baseUrl
import android.annotation.SuppressLint
import android.content.Context
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.snapping.rememberSnapFlingBehavior
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.ExperimentalMaterialApi
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.mutableStateOf
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavHostController
import coil.compose.rememberImagePainter
import com.google.accompanist.pager.*
import androidx.compose.ui.platform.LocalContext
import androidx.compose.material.pullrefresh.PullRefreshState
import androidx.compose.material.pullrefresh.pullRefresh
import androidx.compose.material.pullrefresh.rememberPullRefreshState
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Surface
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.res.painterResource
import androidx.lifecycle.ViewModel
import com.example.myfirstappkotlin.R
import com.example.myfirstappkotlin.ui.model.AuthenController
import kotlinx.coroutines.launch
import com.google.accompanist.swiperefresh.SwipeRefresh
import com.google.accompanist.swiperefresh.rememberSwipeRefreshState
import kotlinx.coroutines.delay


@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ComicSection(title: String, comics: List<ComicsModel>, navController: NavHostController) {

    val listState = rememberLazyListState()
    Column(
        modifier = Modifier
            .clip(RoundedCornerShape(5.dp))
            .padding(horizontal = 8.dp),

    ) {
        Box(
            modifier = Modifier
                .padding(8.dp)
                .border(
                    width = 1.dp,
                    color = Color.White,
                    shape = RoundedCornerShape(6.dp)
                )
                .background(Color.Transparent, shape = RoundedCornerShape(6.dp))
                .padding(horizontal = 12.dp, vertical = 6.dp)
        ) {
            Text(
                text = title,
                color = Color.White,
                fontSize = 16.sp,
                fontWeight = FontWeight.Bold
            )
        }

        LazyRow(
            state = listState,
            flingBehavior = rememberSnapFlingBehavior(listState),
            modifier = Modifier.fillMaxWidth()
        ) {
            items(comics.size) { index ->
                Box(
                    modifier = Modifier
                        .padding(3.dp)
                        .width(125.dp)
                        .height(220.dp)
                        .graphicsLayer {
                            shadowElevation = 5.dp.toPx()
                            shape = RoundedCornerShape(5.dp)
                            clip = true
                        }
                        .drawBehind {
                            drawRoundRect(
                                color = Color.LightGray,
                                cornerRadius = CornerRadius(5.dp.toPx(), 5.dp.toPx()),
                                size = size
                            )
                        }
                        .background(Color.Black, shape = RoundedCornerShape(5.dp))
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable{
                            navController.navigate("comicdetail/${comics[index].id}")
                        }
                    ) {
                        Image(
                            painter = rememberImagePainter(
                                data = "${baseUrl}/ImgStorage/Comic/CoverImg/${comics[index].cover_url}",
                            ),
                            contentDescription = null,
                            modifier = Modifier
                                .fillMaxWidth()
                                .weight(0.7f),
                            contentScale = ContentScale.Crop
                        )

                        Text(
                            text = comics[index].title,
                            color = Color.White,
                            modifier = Modifier
                                .fillMaxWidth()
                                .weight(0.3f)
                                .padding(8.dp),
                            maxLines = 2
                        )

                    }


                }
            }
        }
    }
}

@OptIn(ExperimentalMaterialApi::class)
@Composable
fun HomeScreen(navController: NavHostController) {
    val context = LocalContext.current
    val homePage: HomePage = viewModel()

    val comics by ComicSessionManager.allComics.collectAsState()
    val newComics by ComicSessionManager.newComics.collectAsState()
    val recommendedComics by ComicSessionManager.recomendedComics.collectAsState()
    val updatedComics by ComicSessionManager.newupdatedComics.collectAsState()
    val completedComics by ComicSessionManager.completedComics.collectAsState()
    val comicListByCate by ComicSessionManager.comicByCate.collectAsState()
    val scope = rememberCoroutineScope()
    val snackbarHostState = remember { SnackbarHostState() }
    val isRefreshing = remember { mutableStateOf(false) }
    val swipeRefreshState = rememberSwipeRefreshState(isRefreshing.value)
    val pagerState = rememberPagerState()
    val screenWidth = LocalConfiguration.current.screenWidthDp.dp
    val outerPadding = 10.dp
    val itemWidth = screenWidth - (outerPadding * 2.8f)

    val pullRefreshState = rememberPullRefreshState(
        refreshing = isRefreshing.value,
        onRefresh = {
            scope.launch {
                isRefreshing.value = true
                homePage.loadComics(context, snackbarHostState) {
                    isRefreshing.value = false
                }
            }
        }
    )

    Box(
        modifier = Modifier
            .fillMaxSize()
            .pullRefresh(pullRefreshState)
    ) {
        Image(
            painter = painterResource(id = R.drawable.ami),
            contentDescription = null,
            modifier = Modifier.fillMaxSize(),
            contentScale = ContentScale.Crop
        )

        SwipeRefresh(
            state = swipeRefreshState,
            onRefresh = {
                scope.launch {
                    isRefreshing.value = true
                    delay(2000)
                    isRefreshing.value = false
                }
            }
        ) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .verticalScroll(rememberScrollState())
                    .padding(bottom = 16.dp, top = 100.dp)
            ) {
                HorizontalPager(
                    count = comics.size,
                    state = pagerState,
                    contentPadding = PaddingValues(horizontal = outerPadding),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(220.dp)
                ) { page ->
                    Box(
                        modifier = Modifier
                            .clickable{
                                navController.navigate("comicdetail/${comics[page].id}")
                            }
                            .width(itemWidth)
                            .clip(RoundedCornerShape(12.dp))
                            .background(Color(0xFFE3F2FD))
                            .padding(2.dp)
                    ) {
                        Image(
                            painter = rememberImagePainter(
                                data = "${baseUrl}/ImgStorage/Comic/CoverImg/${comics[page].cover_url}"
                            ),
                            contentDescription = null,
                            modifier = Modifier
                                .fillMaxSize()
                                .clip(RoundedCornerShape(8.dp)),
                            contentScale = ContentScale.Crop
                        )
                    }
                }

                Spacer(modifier = Modifier.height(16.dp))

                if (recommendedComics.isNotEmpty()) {
                    ComicSection("Truyện nên đọc", recommendedComics, navController)
                    Spacer(modifier = Modifier.height(16.dp))
                }

                if (newComics.isNotEmpty()) {
                    ComicSection("Truyện Mới", newComics, navController)
                    Spacer(modifier = Modifier.height(16.dp))
                }

                if (updatedComics.isNotEmpty()) {
                    ComicSection("Mới cập nhật", updatedComics, navController)
                    Spacer(modifier = Modifier.height(16.dp))
                }

                if (completedComics.isNotEmpty()) {
                    ComicSection("Truyện hoàn thành", completedComics, navController)
                    Spacer(modifier = Modifier.height(16.dp))
                }

                comicListByCate.forEach { category ->
                    if (category.comics.isNotEmpty()) {
                        ComicSection(category.category_name, category.comics, navController)
                        Spacer(modifier = Modifier.height(16.dp))
                    }
                }
            }
        }
    }

}



