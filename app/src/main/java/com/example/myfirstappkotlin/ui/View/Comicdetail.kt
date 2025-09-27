package com.example.myfirstappkotlin.ui.View

import ApiClient.baseUrl
import HomePage
import android.content.Context
import android.util.Log
import android.widget.Toast
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.ExperimentalAnimationApi
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.LocalIndication
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.indication
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.PressInteraction
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.Card
import androidx.compose.material3.Text
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.wrapContentSize
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.Button
import androidx.compose.material.ButtonDefaults
import androidx.compose.material.ExperimentalMaterialApi
import androidx.compose.material.MaterialTheme
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Face
import androidx.compose.material.icons.rounded.Favorite
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material.icons.sharp.Settings
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.KeyboardArrowDown
import androidx.compose.material.icons.filled.Menu
import androidx.compose.material.icons.filled.Notifications
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Share
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.SnackbarHostState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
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
import androidx.media3.exoplayer.offline.Download
import androidx.navigation.NavHostController
import coil.compose.rememberImagePainter
import com.example.myfirstappkotlin.R
import com.example.myfirstappkotlin.data.models.fectComic
import com.example.myfirstappkotlin.ui.Layout.BackNavBar
import androidx.compose.foundation.pager.HorizontalPager
import kotlinx.coroutines.async
import kotlinx.coroutines.awaitAll
import kotlinx.coroutines.coroutineScope
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.material.OutlinedButton
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material3.LocalTextStyle
import androidx.compose.material3.OutlinedTextField
import com.google.firebase.firestore.auth.User
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.materialIcon
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.IconButton
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.TextFieldDefaults
import androidx.compose.runtime.MutableState
import androidx.compose.runtime.mutableStateMapOf
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.LayoutCoordinates
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.layout.positionInRoot
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.window.Popup
import androidx.compose.ui.window.PopupProperties
import coil.compose.AsyncImage
import coil.compose.rememberAsyncImagePainter
import coil.request.ImageRequest
import com.example.myfirstappkotlin.data.Singleton.ComicMarkData
import com.example.myfirstappkotlin.data.models.AvatarFrame
import com.example.myfirstappkotlin.data.models.Comment
import com.example.myfirstappkotlin.data.models.ReplyContent
import com.example.myfirstappkotlin.data.models.UserComent
import com.example.myfirstappkotlin.data.models.onwnerframe
import com.example.myfirstappkotlin.data.models.parentdata
import com.example.myfirstappkotlin.data.models.rscomment
import com.google.accompanist.flowlayout.FlowRow
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import java.time.Instant
import java.time.ZoneId
import java.time.format.DateTimeFormatter
import java.util.UUID
import kotlin.coroutines.cancellation.CancellationException


@Composable
fun ComicdetailScreen(navController: NavHostController, comicId: String) {
    val context = LocalContext.current
    var curentScreen by remember { mutableStateOf("info") }
    var isLoading by remember { mutableStateOf(true) }
    var comic by remember { mutableStateOf<fectComic?>(null) }
    val homePage: HomePage = viewModel()
    val snackbarHostState = remember { SnackbarHostState() }
    val user = SessionManager.currentUser
    val authen = SessionManager.isAuthen
    val scope = rememberCoroutineScope()
    val pagerState = rememberPagerState(pageCount = { 2 })
    val focusManager = LocalFocusManager.current
    LaunchedEffect(Unit) {
        isLoading = true
        try {
            val result = homePage.fectComic(comicId, user?.id.toString())
            if (result.RC != 200) {
                snackbarHostState.showSnackbar(result.RM)
                navController.popBackStack()
            } else {
                comic = result.RD
                snackbarHostState.showSnackbar(result.RM)
            }
        } catch (e: CancellationException) {

        } catch (e: Exception) {
            Toast.makeText(context, "Đã xảy ra lỗi: ${e.message}", Toast.LENGTH_SHORT).show()
        } finally {
            delay(1000)
            isLoading = false
        }
    }

    Column(modifier = Modifier.fillMaxSize()) {
        BackNavBar(
            title = "Scopix home",
            onBackClick = { navController.popBackStack() }
        )
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .background(Color(0xFF1A1C1C))
                .padding(vertical = 10.dp),
            horizontalArrangement = Arrangement.Center
        ) {
            listOf("Thông tin" to 0, "Chương" to 1).forEach { (label, index) ->
                val isSelected = pagerState.currentPage == index
                Card(
                    modifier = Modifier
                        .width(160.dp)
                        .height(40.dp)
                        .padding(horizontal = 5.dp)
                        .clickable {
                            scope.launch { pagerState.animateScrollToPage(index) }
                        },
                    colors = CardDefaults.cardColors(
                        containerColor = Color(0xFF1A1C1C)
                    ),
                    elevation = CardDefaults.cardElevation(
                        defaultElevation = if (isSelected) 8.dp else 2.dp
                    )
                ) {
                    Box(modifier = Modifier.fillMaxSize()) {
                        Row(
                            modifier = Modifier
                                .align(Alignment.Center)
                                .padding(horizontal = 8.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.Center
                        ) {
                            Text(
                                text = label,
                                color = if (isSelected) Color(0xFF01e6e6) else Color.White,
                                style = MaterialTheme.typography.body1
                            )
                            Icon(
                                modifier = Modifier
                                    .size(30.dp)
                                    .padding(start = 5.dp),
                                imageVector = if (index == 1) Icons.Default.Menu else Icons.Default.Search,
                                contentDescription = label,
                                tint = if (isSelected) Color(0xFF01e6e6) else Color.White
                            )
                        }

                        if (isSelected) {
                            Box(
                                modifier = Modifier
                                    .align(Alignment.BottomCenter)
                                    .width(60.dp)
                                    .height(3.dp)
                                    .background(Color(0xFF00ffff))
                            )
                        }
                    }
                }
            }
        }


        @Composable
        fun ThongTinTabContent() {
            val user = SessionManager.currentUser
            val authen = SessionManager.isAuthen
            var expanded by remember { mutableStateOf(false) }
            var context = LocalContext.current
            val maxChars = 200
            val description = comic?.description ?: ""
            var isLiked by remember { mutableStateOf(comic?.userlike ?: false) }
            var isSaved by remember { mutableStateOf(comic?.userSave ?: false) }
            var likeCount by remember { mutableStateOf(comic?.like ?: 0) }
            val scrollState = rememberScrollState()
            val coroutineScope = rememberCoroutineScope()
            var showEditComment by remember { mutableStateOf(false) }
            var currentComment by remember { mutableStateOf<Comment?>(null) }
            var previusComment by remember { mutableStateOf("") }
            val displayText = if (expanded || description.length <= maxChars) {
                description
            } else {
                description.take(maxChars) + "..."
            }

            var scope = rememberCoroutineScope()

            LaunchedEffect(comic) {
                comic?.let {
                    if (!isLiked) isLiked = it.userlike
                    if (likeCount == 0) likeCount = it.like ?: 0
                    if (!isSaved) isSaved = it.userSave
                }
            }

            fun fectComic.updateComment(commentId: Int, newContent: String): fectComic {
                val updatedComments = comments?.map { comment ->
                    if (comment.id == commentId) {
                        comment.copy(content = newContent)
                    } else {
                        comment
                    }
                }?.toMutableList() ?: mutableListOf()

                return this.copy(comments = updatedComments)
            }


            if (showEditComment) {
                AlertDialog(
                    onDismissRequest = { showEditComment = false },
                    title = {
                        Text(
                            "Chỉnh sửa bình luận",
                            fontWeight = FontWeight.Bold,
                            fontSize = 20.sp,
                            color = Color(0xFF4DD0E1)
                        )
                    },
                    text = {
                        Column {
                            OutlinedTextField(
                                value = currentComment?.content ?: "",
                                onValueChange = { newText ->
                                    currentComment = currentComment?.copy(content = newText)
                                },
                                label = { Text("Nội dung bình luận") },
                                singleLine = false,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(120.dp)
                            )
                        }
                    },
                    confirmButton = {
                        androidx.compose.material3.Button(
                            onClick = {
                                if (currentComment != null){
                                    comic = comic?.updateComment(
                                        commentId = currentComment!!.id,
                                        newContent = currentComment!!.content
                                    )
                                    scope.launch {
                                        try {
                                            var res = homePage.UserEditComment(
                                                user?.id ?: 0,
                                                currentComment!!.id,
                                                currentComment!!.content
                                            )
                                            if(res.RC != 200){
                                                Toast.makeText(context, res.RM, Toast.LENGTH_SHORT).show()
                                                showEditComment = false
                                                comic = comic?.updateComment(
                                                    commentId = currentComment!!.id,
                                                    newContent = previusComment
                                                )
                                            }else{
                                                Toast.makeText(context, "Cập nhật thành công", Toast.LENGTH_SHORT).show()
                                            }
                                        }catch (e: Exception){
                                            Toast.makeText(context, "Lỗi: ${e.message}", Toast.LENGTH_SHORT).show()
                                        }
                                    }

                                }
                                showEditComment = false
                            },
                            colors = androidx.compose.material3.ButtonDefaults.buttonColors(
                                containerColor = Color(0xFF4DD0E1),
                                contentColor = Color.Black
                            ),
                            shape = RoundedCornerShape(10.dp),
                            modifier = Modifier.padding(end = 8.dp)
                        ) {
                            Text("Xác nhận")
                        }
                    },
                    dismissButton = {
                        androidx.compose.material3.OutlinedButton(
                            onClick = { showEditComment = false },
                            border = BorderStroke(1.dp, Color.Gray),
                            colors = androidx.compose.material3.ButtonDefaults.outlinedButtonColors(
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



            Column(
                modifier = Modifier
                    .background(Color(0xFF1A1C1C))
                    .fillMaxWidth()
                    .fillMaxHeight()
                    .padding(10.dp)

            ) {
                    Column(
                        modifier = Modifier
                            .weight(1f)
                            .verticalScroll(scrollState)
                            .padding(10.dp)
                    ) {

                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(220.dp)
                        )
                        {
                            Image(
                                painter = rememberImagePainter(
                                    data = "${baseUrl}/ImgStorage/Comic/CoverImg/${comic?.cover_url ?: "nall"} ",
                                ),
                                contentDescription = null,
                                modifier = Modifier
                                    .fillMaxSize()
                                    .fillMaxHeight()
                                    .weight(2f)
                                    .clip(RoundedCornerShape(8.dp)),
                                contentScale = ContentScale.Crop
                            )
                            Column(
                                modifier = Modifier
                                    .weight(3f)
                                    .fillMaxWidth()
                                    .padding(start = 10.dp)
                            ) {
                                Text("${comic?.title ?: "comic title"}" , modifier = Modifier.fillMaxWidth() , fontSize = 20.sp, color = Color.White, fontWeight = androidx.compose.ui.text.font.FontWeight.Bold)
                                Spacer(modifier = Modifier.height(8.dp))
                                FlowRow(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(1.dp),
                                    mainAxisSpacing = 2.dp,
                                    crossAxisSpacing = 2.dp
                                ) {
                                    comic?.categories?.forEach {
                                        Text(
                                            text = it.category_name,
                                            fontSize = 12.sp,
                                            fontWeight = FontWeight.Bold,
                                            color = Color.Black,
                                            modifier = Modifier
                                                .background(
                                                    Color(0xFF01e6e6),
                                                    RoundedCornerShape(8.dp)
                                                )
                                                .padding(horizontal = 8.dp, vertical = 2.dp)
                                                .clickable {

                                                }
                                        )
                                    }
                                }
                                Spacer(modifier = Modifier.height(10.dp))
                                Row {
                                    Row(
                                        modifier = Modifier.weight(1f)
                                    ){
                                        Image(
                                            painter = painterResource(id = R.drawable.visibility_24px),
                                            contentDescription = "Download",
                                            modifier = Modifier.size(30.dp),
                                            colorFilter = ColorFilter.tint(Color(0xFF06c1c1))
                                        )
                                        Text("${comic?.view ?: 0}", color = Color.White , modifier = Modifier.padding(start = 5.dp))
                                    }

                                    Row(
                                        modifier = Modifier.weight(1f),
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Icon(
                                            modifier = Modifier
                                                .size(30.dp)
                                                .clickable {
                                                    if (authen) {
                                                        if (isLiked) {
                                                            isLiked = false
                                                            likeCount -= 1
                                                        } else {
                                                            isLiked = true
                                                            likeCount += 1
                                                        }

                                                        scope.launch {
                                                            try {
                                                                val res =
                                                                    homePage.UserlikecomicAction(
                                                                        user?.id ?: 0,
                                                                        comicId
                                                                    )
                                                                if (res.RC == 200) {
                                                                    likeCount = res?.RD ?: 1
                                                                    Toast
                                                                        .makeText(
                                                                            context,
                                                                            "Cảm ơn phản hồi của bạn",
                                                                            Toast.LENGTH_SHORT
                                                                        )
                                                                        .show()
                                                                } else {
                                                                    isLiked = !isLiked
                                                                    likeCount =
                                                                        if (isLiked) likeCount + 1 else likeCount - 1

                                                                    Toast
                                                                        .makeText(
                                                                            context,
                                                                            "Lỗi!}",
                                                                            Toast.LENGTH_SHORT
                                                                        )
                                                                        .show()
                                                                }
                                                            } catch (e: Exception) {

                                                                isLiked = !isLiked
                                                                likeCount =
                                                                    if (isLiked) likeCount + 1 else likeCount - 1
                                                            }
                                                        }
                                                    } else {
                                                        navController.navigate("login")
                                                    }

                                                },
                                            imageVector = Icons.Default.Favorite,
                                            contentDescription = comicId,
                                            tint = if (isLiked) Color.Red else Color.White
                                        )


                                        Text(
                                            "${likeCount}",
                                            color = Color.White,
                                            modifier = Modifier.padding(start = 5.dp)
                                        )
                                    }

                                }
                                Spacer(modifier = Modifier.height(20.dp))
                                Row{
                                    Image(
                                        modifier = Modifier
                                            .size(38.dp)
                                            .weight(1.4f)
                                            .clickable {
                                                if (authen) {
                                                    if (isSaved) {
                                                        isSaved = false
                                                    } else {
                                                        isSaved = true
                                                    }

                                                    scope.launch {
                                                        val result = homePage.UserSavecomicAction(
                                                            user?.id ?: 0, comicId
                                                        )
                                                        if (result.RC != 200) {
                                                            isSaved = !isSaved
                                                            Toast
                                                                .makeText(
                                                                    context,
                                                                    "Lỗi: ${result.RM}",
                                                                    Toast.LENGTH_SHORT
                                                                )
                                                                .show()
                                                        } else {
                                                            Toast
                                                                .makeText(
                                                                    context,
                                                                    "Lưu truyện Thành công",
                                                                    Toast.LENGTH_SHORT
                                                                )
                                                                .show()

                                                        }
                                                    }
                                                } else {
                                                    navController.navigate("login")
                                                }

                                            },
                                        painter = painterResource(id = R.drawable.bookmark_24px),
                                        contentDescription = "Download",

                                        colorFilter = if(isSaved){
                                            ColorFilter.tint(Color(0xFF5903AA))
                                        }else{
                                            ColorFilter.tint(Color.White)
                                        }

                                    )
                                    Icon(

                                        modifier = Modifier
                                            .size(33.dp)
                                            .weight(1.4f),
                                        imageVector = Icons.Default.Share,
                                        contentDescription = comicId,
                                        tint = Color.White
                                    )
                                    Image(
                                        painter = painterResource(id = R.drawable.download_2_24px),
                                        contentDescription = "Download",
                                        modifier = Modifier
                                            .size(33.dp)
                                            .weight(1.4f)
                                    )
                                    Image(
                                        painter = painterResource(id = R.drawable.featured_seasonal_and_gifts_24px),
                                        contentDescription = "Download",
                                        modifier = Modifier
                                            .size(33.dp)
                                            .weight(3f),
                                        colorFilter = ColorFilter.tint(Color(0xFFD64100))
                                    )
                                }
                            }
                        }
                        Spacer(modifier = Modifier.height(10.dp))
                        Button(
                            modifier = Modifier.fillMaxWidth(),
                            onClick = {
                            },
                            colors = ButtonDefaults.buttonColors(
                                backgroundColor = Color(0xFF01e6e6),
                                contentColor = Color.White
                            )

                        ) {
                            Text("Đọc truyện chữ", fontWeight = FontWeight.ExtraBold)
                        }
                        Spacer(modifier = Modifier.height(10.dp))
                        Box(){
                            Column {
                                Row(
                                    Modifier.fillMaxWidth()
                                    ,horizontalArrangement = Arrangement.Center
                                    ,verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text("Tác Giả", color = Color.White, modifier = Modifier.padding(end = 10.dp), fontWeight = FontWeight.Bold)
                                    Box(
                                        modifier = Modifier
                                            .background(color = Color.White)
                                            .fillMaxWidth()
                                            .height(1.dp)
                                    )
                                }

                                Row(
                                    Modifier.fillMaxWidth()
                                    ,verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Box(
                                        modifier = Modifier
                                            .size(50.dp)
                                            .clip(RoundedCornerShape(50))
                                            .background(Color.Gray)
                                    )
                                    Text( comic?.AuthorInfo?.Author_name ?: "", color = Color.White, modifier = Modifier.padding(start = 10.dp))
                                }
                                Spacer(
                                    modifier = Modifier.height(10.dp)
                                )
                                Row(
                                    Modifier.fillMaxWidth()
                                    ,horizontalArrangement = Arrangement.Center
                                    ,verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text("Giới Thiệu", color = Color.White, modifier = Modifier.padding(end = 10.dp), fontWeight = FontWeight.Bold)
                                    Box(
                                        modifier = Modifier
                                            .background(color = Color.White)
                                            .fillMaxWidth()
                                            .height(1.dp)
                                    )
                                }

                                Column(modifier = Modifier.padding(start = 10.dp)) {
                                    Text(
                                        text = displayText,
                                        color = Color.White
                                    )
                                    if (description.length > maxChars) {
                                        Row(
                                            Modifier.fillMaxWidth()
                                            ,horizontalArrangement = Arrangement.Center
                                            ,verticalAlignment = Alignment.CenterVertically
                                        ){
                                            Text(
                                                text = if (expanded) "Thu gọn" else "Xem thêm",
                                                color = Color.Cyan,
                                                modifier = Modifier
                                                    .padding(end = 10.dp)
                                                    .clickable { expanded = !expanded }
                                            )
                                            Box(
                                                modifier = Modifier
                                                    .background(color = Color.White)
                                                    .fillMaxWidth()
                                                    .height(1.dp)
                                            )
                                        }

                                    }
                                }

                                Spacer(
                                    modifier = Modifier.height(10.dp)
                                )

                                Row(
                                    Modifier.fillMaxWidth()
                                    ,horizontalArrangement = Arrangement.Center
                                    ,verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text("Comment gần đây", color = Color.White, modifier = Modifier.padding(end = 10.dp), fontWeight = FontWeight.Bold)
                                    Box(
                                        modifier = Modifier
                                            .background(color = Color.White)
                                            .fillMaxWidth()
                                            .height(1.dp)
                                    )
                                }


                                @Composable
                                fun CommentItem(
                                    comment: Comment,
                                    level: Int,
                                    onReply: (Comment) -> Unit
                                ) {
                                    var showReplies by remember { mutableStateOf(false) }
                                    fun formatDate(isoDate: String): String {
                                        return try {
                                            val instant = Instant.parse(isoDate)
                                            val formatter = DateTimeFormatter.ofPattern("dd/MM/yyyy")
                                                .withZone(ZoneId.systemDefault())
                                            formatter.format(instant)
                                        } catch (e: Exception) {
                                            isoDate
                                        }
                                    }
                                    Column(
                                        modifier = Modifier.padding(
                                            start = if(level == 0) 0.dp else if (level == 1) 30.dp else if (level == 2) 60.dp else 0.dp,
                                            top = 8.dp,
                                            bottom = 8.dp
                                        )
                                    )   {
                                        Row() {
                                            val painter = if(comment.user.avatar != "null" && comment.user.avatar != "" && comment.user.avatar.length > 0){
                                                "$baseUrl/ImgStorage/UserAvatar/${comment.user.avatar}"

                                            }else{
                                                R.drawable.nouser
                                            }

                                            val frameUrl = "$baseUrl/Frame_avatar/${comment.user.ownedFrames?.firstOrNull { it.IsUsed == true }?.avatarFrame?.url ?: ""}"


                                            Box(
                                                modifier = Modifier
                                                    .size(50.dp)

                                            ){
                                                Image(
                                                    painter = rememberAsyncImagePainter(painter),
                                                    contentDescription = "Avatar",
                                                    modifier = Modifier
                                                        .matchParentSize()
                                                        .padding(1.dp)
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

                                            Spacer(modifier = Modifier.width(8.dp))

                                            var showPopup by remember { mutableStateOf(false) }
                                            var isPressed by remember { mutableStateOf(false) }


                                            val scale by animateFloatAsState(
                                                targetValue = if (isPressed) 0.99f else 1f,
                                                animationSpec = spring(
                                                    dampingRatio = Spring.DampingRatioMediumBouncy,
                                                    stiffness = Spring.StiffnessLow
                                                ),
                                                label = "scaleAnim"
                                            )
                                            Column(
                                                modifier = Modifier
                                                    .graphicsLayer(
                                                        scaleX = scale,
                                                        scaleY = scale
                                                    )
                                                    .clip(RoundedCornerShape(12.dp))
                                                    .background(Color(0xFFF0F0F0))
                                                    .pointerInput(Unit) {
                                                        detectTapGestures(
                                                            onLongPress = {
                                                                isPressed = true
                                                                showPopup = true
                                                                isPressed = false
                                                            },
                                                            onPress = {
                                                                isPressed = true
                                                                try {
                                                                    awaitRelease()
                                                                } finally {
                                                                    isPressed = false
                                                                }
                                                            }
                                                        )
                                                    }
                                                    .padding(12.dp)
                                                    .weight(1f)
                                            ) {
                                                Row(
                                                    modifier = Modifier.fillMaxWidth()
                                                        ,
                                                    verticalAlignment = Alignment.CenterVertically

                                                ) {
                                                    Text(
                                                        text = comment.user.name,
                                                        fontWeight = FontWeight.Bold,
                                                        fontSize = 14.sp,
                                                        color = Color.Black
                                                    )

                                                    if (comment.parent?.user?.name?.isNotEmpty() == true) {
                                                        Spacer(modifier = Modifier.width(4.dp))

                                                        Image(
                                                            painter = painterResource(id = R.drawable.play_arrow_24px),
                                                            contentDescription = "Reply to",
                                                            modifier = Modifier.size(20.dp),
                                                            colorFilter = ColorFilter.tint(Color(0xFFD64100))
                                                        )

                                                        Spacer(modifier = Modifier.width(4.dp))

                                                        Text(
                                                            text = comment.parent.user.name,
                                                            fontSize = 14.sp,
                                                            color = Color.Gray
                                                        )
                                                    }
                                                }



                                                Spacer(modifier = Modifier.height(4.dp))

                                                Text(
                                                    text = comment.content,
                                                    fontSize = 14.sp,
                                                    color = Color.DarkGray
                                                )

                                                Spacer(modifier = Modifier.height(6.dp))

                                                Row(
                                                    modifier = Modifier
                                                        .fillMaxWidth(),
                                                    horizontalArrangement = Arrangement.SpaceBetween
                                                ){
                                                    Text(
                                                        text = "${formatDate(comment?.createdAt ?: "")}",
                                                        fontSize = 12.sp,
                                                        color = Color.Gray
                                                    )
                                                    Text(
                                                        text = "Trả lời",
                                                        color = Color(0xFF1976D2),
                                                        fontSize = 13.sp,
                                                        modifier = Modifier.clickable {
                                                            if(authen){
                                                                if(comment.createdAt == "Đang gửi"){
                                                                    Toast.makeText(
                                                                        context,
                                                                        "Bình tĩnh nào!",
                                                                        Toast.LENGTH_SHORT
                                                                    ).show()
                                                                }else{
                                                                    onReply(comment)
                                                                    coroutineScope.launch {
                                                                        scrollState.animateScrollTo(scrollState.maxValue)
                                                                    }
                                                                }

                                                            }else{
                                                                Toast.makeText(
                                                                    context,
                                                                    "Đăng nhập để bình luận",
                                                                    Toast.LENGTH_SHORT
                                                                ).show()
                                                            }
                                                            }
                                                    )
                                                }
                                                if (showPopup) {
                                                    AnimatedVisibility(
                                                        visible = showPopup,
                                                        enter = fadeIn() + scaleIn(),
                                                        exit = fadeOut() + scaleOut()
                                                    ) {
                                                        Popup(
                                                            onDismissRequest = { showPopup = false },
                                                            properties = PopupProperties(focusable = true)
                                                        )  {
                                                            Box(
                                                                modifier = Modifier
                                                                    .wrapContentSize()
                                                                    .background(Color.White, RoundedCornerShape(16.dp))
                                                                    .border(1.dp, Color.Gray, RoundedCornerShape(16.dp))
                                                                    .padding(16.dp)
                                                            ) {
                                                                Column {
                                                                    if (user?.id == comment.user.id) {
                                                                        Row(
                                                                            verticalAlignment = Alignment.CenterVertically,
                                                                            modifier = Modifier.clickable{
                                                                                previusComment = comment.content
                                                                                currentComment = comment
                                                                                showEditComment = true
                                                                            }
                                                                        ) {
                                                                            Image(
                                                                                painter = painterResource(id = R.drawable.edit_24px),
                                                                                contentDescription = "Sửa bình luận",
                                                                                modifier = Modifier.size(30.dp),
                                                                                colorFilter = ColorFilter.tint(Color.Black)
                                                                            )
                                                                            Spacer(modifier = Modifier.width(6.dp))
                                                                            Text("Sửa")
                                                                        }
                                                                        Spacer(modifier = Modifier.height(6.dp))
                                                                        Row(
                                                                            modifier = Modifier.clickable{
                                                                               scope.launch {
                                                                                   val res = homePage.Userdeletecomment(user.id ,comment.id, comic?.id ?: 1)
                                                                                   if(res.RC == 200) {
                                                                                       comic = comic?.copy(
                                                                                           comments = res.RD!!
                                                                                       )
                                                                                       Log.d("DEBUG", "Trước khi tắt popup: $showPopup")
                                                                                       showPopup = false
                                                                                       Log.d("DEBUG", "Sau khi tắt popup: $showPopup")
                                                                                       Toast.makeText(
                                                                                           context,
                                                                                           "Xóa thành công",
                                                                                           Toast.LENGTH_SHORT
                                                                                       ).show()
                                                                                   }else{
                                                                                       Toast.makeText(
                                                                                           context,
                                                                                           "Lỗi: ${res.RM}",
                                                                                           Toast.LENGTH_SHORT
                                                                                       ).show()
                                                                                   }

                                                                               }

                                                                            },
                                                                            verticalAlignment = Alignment.CenterVertically
                                                                        ) {
                                                                            Image(
                                                                                painter = painterResource(id = R.drawable.cancel_24px),
                                                                                contentDescription = "Xóa bình luận",
                                                                                modifier = Modifier.size(30.dp),
                                                                                colorFilter = ColorFilter.tint(Color.Black)
                                                                            )
                                                                            Spacer(modifier = Modifier.width(6.dp))
                                                                            Text("Xóa")
                                                                        }
                                                                        Spacer(modifier = Modifier.height(6.dp))
                                                                    }
                                                                    Row(
                                                                        verticalAlignment = Alignment.CenterVertically,

                                                                    ) {
                                                                        Image(
                                                                            painter = painterResource(id = R.drawable.info_24px),
                                                                            contentDescription = "Thông tin",
                                                                            modifier = Modifier.size(30.dp),
                                                                            colorFilter = ColorFilter.tint(Color.Black)
                                                                        )
                                                                        Spacer(modifier = Modifier.width(6.dp))
                                                                        Text("Thông tin")
                                                                    }
                                                                }
                                                            }
                                                        }
                                                    }

                                                }

                                            }

                                        }
                                        if (comment.replies?.isNotEmpty() == true) {
                                            Spacer(modifier = Modifier.height(6.dp))
                                            Text(
                                                text = if (showReplies) "Ẩn câu trả lời" else "Xem ${comment.replies!!.size} câu trả lời",
                                                color = Color(0xFF1976D2),
                                                fontSize = 13.sp,
                                                modifier = Modifier
                                                    .padding(start = 55.dp)
                                                    .clickable { showReplies = !showReplies }
                                            )
                                        }
                                        if (showReplies && comment.replies?.isNotEmpty() == true) {
                                            comment.replies!!.forEach { reply ->
                                                CommentItem(
                                                    comment = reply,
                                                    level = level + 1,
                                                    onReply = onReply
                                                )
                                            }
                                        }
                                    }
                                }

                                @Composable
                                fun CommentSection(
                                    comments: List<Comment>,
                                    onReply: (Comment) -> Unit
                                ) {
                                    Column {
                                        comments.forEach { comment ->
                                            CommentItem(
                                                comment = comment,
                                                level = 0,
                                                onReply = onReply
                                            )
                                        }
                                    }
                                }

                                @Composable
                                fun CommentScreen(comicId: String, comic: fectComic?) {
                                    var comments by remember { mutableStateOf<List<Comment>>(emptyList()) }
                                    var replyTarget by remember { mutableStateOf<Comment?>(null) }
                                    var replyContent by remember { mutableStateOf("") }
                                    val user = SessionManager.currentUser

                                    LaunchedEffect(comic) {
                                        comments = comic?.comments ?: emptyList()
                                    }

                                    Column {
                                        CommentSection(
                                            comments = comments,
                                            onReply = { target -> replyTarget = target }
                                        )

                                        if (authen) {
                                            Row(
                                                modifier = Modifier
                                                    .fillMaxWidth()
                                                    .padding(horizontal = 1.dp, vertical = 8.dp)
                                                    .clip(RoundedCornerShape(20.dp))
                                                    .background(Color(0xFFF5F5F5))
                                                    .padding(8.dp),
                                                verticalAlignment = Alignment.CenterVertically
                                            ) {


                                                OutlinedTextField(
                                                    modifier = Modifier
                                                        .weight(1f)
                                                        .heightIn(min = 48.dp),
                                                    value = replyContent,
                                                    onValueChange = {
                                                        if (it.length <= 250) {
                                                            replyContent = it
                                                        } else {
                                                            Toast.makeText(
                                                                context,
                                                                "Tối đa 250 ký tự",
                                                                Toast.LENGTH_SHORT
                                                            ).show()
                                                        }
                                                    },
                                                    textStyle = TextStyle(
                                                        color = Color.Black,
                                                        fontSize = 14.sp
                                                    ),
                                                    label = {
                                                        Text(
                                                            text = "Trả lời ${replyTarget?.user?.name ?: "hoặc hãy viết gì đó"}",
                                                            fontSize = 14.sp
                                                        )
                                                    },
                                                    singleLine = false,
                                                    shape = RoundedCornerShape(16.dp),
                                                    colors = OutlinedTextFieldDefaults.colors(
                                                        focusedBorderColor = Color(0xFFD64100),
                                                        unfocusedBorderColor = Color.Gray,
                                                        cursorColor = Color(0xFFD64100)
                                                    )
                                                )

                                                Spacer(modifier = Modifier.width(8.dp))

                                                if (replyTarget != null) {
                                                    IconButton(
                                                        onClick = {
                                                            replyTarget = null
                                                            replyContent = ""
                                                        },
                                                        modifier = Modifier
                                                            .size(40.dp)
                                                            .background(Color.LightGray, CircleShape)
                                                    ) {
                                                        Icon(
                                                            imageVector = Icons.Default.Close,
                                                            contentDescription = "Hủy",
                                                            tint = Color.Black
                                                        )
                                                    }
                                                    Spacer(modifier = Modifier.width(8.dp))
                                                }


                                                Button(
                                                    onClick = {
                                                        if (!authen) {
                                                            Toast.makeText(
                                                                context,
                                                                "Đăng nhập để bình luận",
                                                                Toast.LENGTH_SHORT
                                                            ).show()
                                                        } else {
                                                            if (replyContent.isEmpty()) {
                                                                Toast.makeText(
                                                                    context,
                                                                    "Hãy ghi gì đó trước nhé!",
                                                                    Toast.LENGTH_SHORT
                                                                ).show()
                                                            } else {
                                                                focusManager.clearFocus()
                                                                val tempId = (System.currentTimeMillis() % Int.MAX_VALUE).toInt()
                                                                val tempComment = Comment(
                                                                    id = tempId,
                                                                    content = replyContent,
                                                                    userId = user?.id ?: 0,
                                                                    createdAt = "Đang gửi",
                                                                    user = UserComent(
                                                                        id = user?.id ?: 0,
                                                                        name = user?.name ?: "",
                                                                        avatar = user?.avatar ?: "",
                                                                        ownedFrames = listOf(
                                                                            onwnerframe(
                                                                                id = -1,
                                                                                UserID = user?.id ?: 0,
                                                                                IsUsed = false,
                                                                                FrameID = -1,
                                                                                avatarFrame = AvatarFrame(
                                                                                    id = 0,
                                                                                    framename = "Default",
                                                                                    url = user?.frames?.firstOrNull { it.isused }?.frameData?.url ?: "",
                                                                                    price = 0
                                                                                )
                                                                            )
                                                                        )
                                                                    ),
                                                                    parent = replyTarget?.let {
                                                                        parentdata(
                                                                            id = it.id,
                                                                            comicId = comicId,
                                                                            userId = it.user.id,
                                                                            user = it.user
                                                                        )
                                                                    },
                                                                    replies = null
                                                                )

                                                                fun addReply(list: List<Comment>, targetId: Int, reply: Comment): List<Comment> {
                                                                    return list.map { comment ->
                                                                        if (comment.id == targetId) {
                                                                            comment.copy(
                                                                                replies = (comment.replies?.toMutableList() ?: mutableListOf()).apply {
                                                                                    add(reply)
                                                                                }
                                                                            )
                                                                        } else {
                                                                            comment.replies?.let { replies ->
                                                                                val updatedReplies = addReply(replies, targetId, reply)
                                                                                comment.copy(replies = updatedReplies.toMutableList())
                                                                            } ?: comment
                                                                        }
                                                                    }
                                                                }






                                                                fun removeReplyById(list: List<Comment>, replyId: Int): List<Comment> {
                                                                    return list.mapNotNull { comment ->
                                                                        if (comment.id == replyId) {
                                                                            null
                                                                        } else {
                                                                            val newReplies = comment.replies
                                                                                ?.let { removeReplyById(it, replyId) }
                                                                                ?.toMutableList()
                                                                            comment.copy(replies = newReplies)
                                                                        }
                                                                    }
                                                                }


                                                                comments = if (replyTarget != null) {
                                                                    Log.d("addReply", "addReply ${replyTarget}")
                                                                    addReply(comments, replyTarget!!.id, tempComment)
                                                                } else {
                                                                    comments + tempComment
                                                                }

                                                                replyTarget = null
                                                                replyContent = ""

                                                                fun updateCreatedAt(list: List<Comment>, targetId: Int, newData: rscomment?): List<Comment> {
                                                                    return list.map { comment ->
                                                                        if (comment.id == targetId && newData != null) {
                                                                            comment.copy(
                                                                                id = newData.id,
                                                                                createdAt = newData.time,
                                                                                userId = newData.userId
                                                                            )
                                                                        } else {
                                                                            comment.copy(
                                                                                replies = comment.replies
                                                                                    ?.let { updateCreatedAt(it, targetId, newData) }
                                                                                    ?.toMutableList()
                                                                            )
                                                                        }
                                                                    }
                                                                }



                                                                scope.launch {
                                                                    val res = homePage.Userreplycomment(
                                                                        UserID = tempComment.user.id,
                                                                        ComicID = comicId.toInt(),
                                                                        ParentID = tempComment.parent?.id ?: -1,
                                                                        Content = tempComment.content
                                                                    )

                                                                    if (res.RC == 200) {
                                                                        delay(1000)
                                                                        Toast.makeText(
                                                                            context,
                                                                            "Bình luận thành công",
                                                                            Toast.LENGTH_SHORT
                                                                        ).show()
                                                                        comments = updateCreatedAt(comments, tempComment.id, res.RD)
                                                                    } else {
                                                                        delay(1000)
                                                                        Toast.makeText(
                                                                            context,
                                                                            "Bình luận thất bại",
                                                                            Toast.LENGTH_SHORT
                                                                        ).show()
                                                                        comments = removeReplyById(comments, tempComment.id)
                                                                        replyTarget = null
                                                                        replyContent = ""
                                                                    }
                                                                }
                                                            }
                                                        }
                                                    },
                                                    shape = CircleShape,
                                                    colors = ButtonDefaults.buttonColors(
                                                        backgroundColor = Color(0xFFD64100),
                                                        contentColor = Color.White
                                                    ),
                                                    contentPadding = PaddingValues(12.dp),
                                                    modifier = Modifier.size(52.dp)
                                                ) {
                                                    Icon(
                                                        painter = painterResource(id = R.drawable.send_24px),
                                                        contentDescription = "Send",
                                                        modifier = Modifier.size(28.dp),
                                                        tint = Color.White
                                                    )
                                                }
                                            }
                                        }
                                    }
                                }

                                CommentScreen(comicId, comic)
                                Log.d("comic", "comic Id: $comicId")
                            }
                        }
                    }

                    Row(){

                        Button(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(10.dp)
                                .weight(4f),
                            shape = RoundedCornerShape(10.dp),
                            onClick = {
                                scope.launch {
                                    val currentComic = comic ?: return@launch
                                    if(!authen){
                                        navController.navigate("login?isLogon=true")
                                        return@launch
                                    }
                                    if(
                                        currentComic.chapters.isNullOrEmpty() == true
                                    ){
                                        Toast.makeText(
                                            context,
                                            "Chưa có chapter!",
                                            Toast.LENGTH_SHORT
                                        ).show()
                                        return@launch
                                    }else{
                                        var chapterNum = currentComic?.readinghistory?.ChapterNumber ?: 0

                                        if (chapterNum == 0) {
                                            val result = homePage.createNewUserHis(comicId, user?.id.toString(), 0);
                                            chapterNum = if(result.RC == 200) 1 else 0
                                        }
                                        navController.navigate("chapter/${currentComic.id}/$chapterNum")
                                    }

                                }
                            },
                            colors = ButtonDefaults.buttonColors(
                                backgroundColor = Color(0xFF01e6e6),
                                contentColor = Color.White
                            )
                        ) {
                            if(!authen){
                                Text("Đăng nhập để đọc", fontWeight = FontWeight.ExtraBold)
                            }else{
                                if(comic?.chapters.isNullOrEmpty() == false ){
                                    if (comic?.readinghistory?.ChapterNumber != null) {
                                        val lastChapter = comic?.readinghistory?.ChapterNumber ?: "?"
                                        Text("Đọc tiếp chap: $lastChapter", fontWeight = FontWeight.ExtraBold)
                                    }else{
                                        Text("Bắt đầu đọc", fontWeight = FontWeight.ExtraBold)
                                    }

                                } else {
                                    Text("Chưa có chapter!", fontWeight = FontWeight.ExtraBold)
                                }

                            }

                        }
                        Button(
                            onClick = {
                                if(!authen){
                                    Toast.makeText(
                                        context,
                                        "Đăng nhập để bình luận",
                                        Toast.LENGTH_SHORT
                                    ).show()
                                }else{
                                    coroutineScope.launch {
                                        scrollState.animateScrollTo(scrollState.maxValue)
                                    }
                                }

                            },
                            modifier = Modifier
                                .weight(1f)
                                .fillMaxWidth()
                                .padding(10.dp),
                            shape = RoundedCornerShape(10.dp),
                            colors = ButtonDefaults.buttonColors(
                                backgroundColor = Color.LightGray,
                                contentColor = Color.Black
                            )
                        ) {
                            Image(
                                painter = painterResource(id = R.drawable.add_comment_24px),
                                contentDescription = "Thêm bình luận",
                                modifier = Modifier.size(33.dp),
                                colorFilter = ColorFilter.tint(Color.Black)
                            )
                        }


                    }

                }

        }

        @Composable
        fun ChapterTabContent() {
            var chapterFilter by remember { mutableStateOf("") }
            val chapters = comic?.chapters ?: emptyList()
            val groupSize = 3
            val groups = (chapters.size + groupSize - 1) / groupSize
            val listState = rememberLazyListState()
            val coroutineScope = rememberCoroutineScope()

            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .background(Color(0xFF1A1C1C))
            ) {
                Column(
                    modifier = Modifier
                        .weight(1f)
                        .verticalScroll(rememberScrollState())
                        .padding(15.dp)
                ) {
                    Text("${comic?.title ?: ""} tổng ${comic?.chapters?.size ?: 0} chương", color = Color.White)
                    Spacer(modifier = Modifier.height(10.dp))
                    Box(
                        modifier = Modifier
                            .height(1.dp)
                            .background(Color.White)
                            .fillMaxWidth()
                    )
                    Spacer(modifier = Modifier.height(10.dp))

                    if (chapters.isEmpty()) {
                        Text("Chưa có chapter!", color = Color.White)
                    } else {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text("Danh sách chương", color = Color.White, modifier = Modifier.weight(1f))
                        }

                        Spacer(modifier = Modifier.height(10.dp))

                        val filteredChapters = chapters
                            .filter { it.chapter_number.toString().contains(chapterFilter) }

                        for (chapter in filteredChapters) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(bottom = 10.dp)
                                    .clickable(
                                        onClick = {
                                            if (authen) {
                                                navController.navigate("chapter/${comic?.id}/${chapter.chapter_number}")
                                            } else {
                                                navController.navigate("login")
                                                Toast
                                                    .makeText(
                                                        context,
                                                        "Đăng nhập để đọc",
                                                        Toast.LENGTH_SHORT
                                                    )
                                                    .show()
                                            }
                                        }
                                    ),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Image(
                                    painter = painterResource(id = R.drawable.book_2_24px),
                                    contentDescription = "Chapter_icon",
                                    modifier = Modifier.size(30.dp),
                                    colorFilter = ColorFilter.tint(Color(0xFF06c1c1))
                                )

                                Text(
                                    "Chapter: ${chapter.chapter_number ?: ""}",
                                    modifier = Modifier.padding(start = 10.dp),
                                    color = Color.White
                                )
                            }
                        }
                    }
                }


                LazyRow(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 15.dp, vertical = 8.dp),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    items(groups) { i ->
                        val start = i * groupSize + 1
                        val end = minOf((i + 1) * groupSize, chapters.size)
                        OutlinedButton(
                            onClick = {
                                coroutineScope.launch {
                                    listState.animateScrollToItem(i * groupSize)
                                }
                            }
                        ) {
                            Text("$start-$end", color = Color.White)
                        }
                    }
                }

                Button(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(15.dp),
                    onClick = {
                        if (authen) {
                            navController.navigate("chapter/${comic?.id}/0")
                        } else {
                            navController.navigate("login")
                        }
                    },
                    colors = ButtonDefaults.buttonColors(
                        backgroundColor = Color(0xFF01e6e6),
                        contentColor = Color.White
                    )
                ) {
                    if (!authen) {
                        Text("Đăng nhập để đọc", fontWeight = FontWeight.ExtraBold)
                    } else {
                        if (chapters.isNotEmpty()) {
                            val lastChapter = comic?.readinghistory?.ChapterNumber
                            if (lastChapter != null) {
                                Text("Đọc tiếp chap: $lastChapter", fontWeight = FontWeight.ExtraBold)
                            } else {
                                Text("Bắt đầu đọc", fontWeight = FontWeight.ExtraBold)
                            }
                        } else {
                            Text("Chưa có chapter!", fontWeight = FontWeight.ExtraBold)
                        }
                    }
                }
            }
        }

        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(1.dp)
                .background(Color.White)
        )

        HorizontalPager(
            state = pagerState,
            modifier = Modifier.fillMaxSize()
        ) { page ->
            when (page) {
                0 -> ThongTinTabContent()
                1 -> ChapterTabContent()
            }
        }

    }
}





