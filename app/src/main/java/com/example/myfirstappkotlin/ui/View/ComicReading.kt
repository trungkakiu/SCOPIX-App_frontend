package com.example.myfirstappkotlin.ui.View

import ApiClient.baseUrl
import ComicImageWithLottieLoading
import HomePage
import SessionManager
import android.content.Context
import android.util.Log
import android.widget.Toast
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.wrapContentSize
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.Button
import androidx.compose.material.Text
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.ArrowForward
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LocalTextStyle
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.rememberModalBottomSheetState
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
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Popup
import androidx.compose.ui.window.PopupProperties

import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavHostController
import coil.compose.rememberAsyncImagePainter
import coil.compose.rememberImagePainter
import com.example.myfirstappkotlin.R
import com.example.myfirstappkotlin.data.models.AvatarFrame
import com.example.myfirstappkotlin.data.models.Comment
import com.example.myfirstappkotlin.data.models.UserComent
import com.example.myfirstappkotlin.data.models.chapterinfo
import com.example.myfirstappkotlin.data.models.fectComic
import com.example.myfirstappkotlin.data.models.onwnerframe
import com.example.myfirstappkotlin.data.models.parentdata
import com.example.myfirstappkotlin.data.models.rscomment
import com.example.myfirstappkotlin.ui.Utils.Emptycomment
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import java.net.URLEncoder
import java.nio.charset.StandardCharsets
import java.time.Instant
import java.time.ZoneId
import java.time.format.DateTimeFormatter


@OptIn(androidx.compose.material3.ExperimentalMaterial3Api::class)
@Composable

fun ComicReadingScreen(navController: NavHostController, comicId: String, chapterNumber: Int) {
    var currentChapter by remember { mutableStateOf(chapterNumber) }
    var comic by remember { mutableStateOf<chapterinfo?>(null) }
    var isLoading by remember { mutableStateOf(true) }
    val homePage: HomePage = viewModel()
    var user = SessionManager.currentUser
    var authn = SessionManager.isAuthen
    val context = LocalContext.current
    var isActive by remember { mutableStateOf(false) }
    val snackbarHostState = remember { SnackbarHostState() }
    val listState = rememberLazyListState()
    var isOpenComment by remember { mutableStateOf(false) }
    var comments by remember { mutableStateOf<List<Comment>>(emptyList()) }
    var showEditComment by remember { mutableStateOf(false) }
    var currentComment by remember { mutableStateOf<Comment?>(null) }
    var previusComment by remember { mutableStateOf("") }


    fun buildImageUrl(imagePath: String): String {
        val baseUrlWithSlash = if (baseUrl.endsWith("/")) baseUrl else "$baseUrl/"
        val segments = imagePath.split("/")
        val encodedSegments = segments.map {
            URLEncoder.encode(it, "UTF-8").replace("+", "%20")
        }
        return "${baseUrlWithSlash}ImgStorage/Comic/ComicChapter/" + encodedSegments.joinToString("/")
    }

    LaunchedEffect(currentChapter) {
        isLoading = true
        try {
            val result = homePage.fectChapterByID(comicId , currentChapter)
            if (result.RC != 200) {
                snackbarHostState.showSnackbar(result.RM)
                navController.popBackStack()
            } else {
                comic = result.RD
                comments = result.RD?.Comments ?: emptyList()
            }
        } catch (e: Exception) {
            Toast.makeText(context, "Đã xảy ra lỗi: ${e.message}", Toast.LENGTH_SHORT).show()
        } finally {
            isLoading = false
            listState.animateScrollToItem(0)
        }
    }

    if (isOpenComment) {
        ModalBottomSheet(
            onDismissRequest = { isOpenComment = false },
            sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
        ) {
            @Composable
            fun CommentItem(
                comment: Comment,
                level: Int,
                onReply: (Comment) -> Unit
            ) {
                var showReplies by remember { mutableStateOf(false) }
                var user = SessionManager.currentUser
                var authen = SessionManager.isAuthen
                val context = LocalContext.current
                val scope = rememberCoroutineScope()
                val coroutineScope = rememberCoroutineScope()
                var homePage: HomePage = viewModel()
                val scrollState = rememberScrollState()
                var showPopup by remember { mutableStateOf(false) }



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


                fun List<Comment>.updateComment(commentId: Int, newContent: String): List<Comment> {
                    return this.map { comment ->
                        if (comment.id == commentId) {
                            comment.copy(content = newContent)
                        } else {
                            comment
                        }
                    }
                }


                if (showEditComment) {
                    AlertDialog(
                        onDismissRequest = {
                            showEditComment = false
                            showPopup = false
                        },
                        title = {
                            androidx.compose.material3.Text(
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
                                    label = { androidx.compose.material3.Text("Nội dung bình luận") },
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
                                    currentComment?.let { cmt ->
                                        comments = comments.updateComment(
                                            commentId = cmt.id,
                                            newContent = cmt.content
                                        )

                                        scope.launch {
                                            try {
                                                val res = homePage.UserEditChapterComment(
                                                    user?.id ?: 0,
                                                    cmt.id,
                                                    cmt.content
                                                )
                                                if (res.RC != 200) {
                                                    Toast.makeText(context, res.RM, Toast.LENGTH_SHORT).show()

                                                    comments = comments.updateComment(cmt.id, previusComment)
                                                } else {
                                                    Toast.makeText(context, "Cập nhật thành công", Toast.LENGTH_SHORT).show()
                                                }
                                            } catch (e: Exception) {
                                                Toast.makeText(context, "Lỗi: ${e.message}", Toast.LENGTH_SHORT).show()
                                            }
                                        }
                                    }
                                    showEditComment = false
                                    showPopup = false
                                },
                                colors = androidx.compose.material3.ButtonDefaults.buttonColors(
                                    containerColor = Color(0xFF4DD0E1),
                                    contentColor = Color.Black
                                ),
                                shape = RoundedCornerShape(10.dp),
                                modifier = Modifier.padding(end = 8.dp)
                            ) {
                                androidx.compose.material3.Text("Xác nhận")
                            }
                        },
                        dismissButton = {
                            androidx.compose.material3.OutlinedButton(
                                onClick = {
                                    showEditComment = false
                                    showPopup = false
                                },
                                border = BorderStroke(1.dp, Color.Gray),
                                colors = androidx.compose.material3.ButtonDefaults.outlinedButtonColors(
                                    contentColor = Color(0xFFB0BEC5)
                                ),
                                shape = RoundedCornerShape(10.dp)
                            ) {
                                androidx.compose.material3.Text("Hủy")
                            }
                        },
                        containerColor = Color(0xFF263238),
                        shape = RoundedCornerShape(16.dp)
                    )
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
                                androidx.compose.material3.Text(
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

                                    androidx.compose.material3.Text(
                                        text = comment.parent.user.name,
                                        fontSize = 14.sp,
                                        color = Color.Gray
                                    )
                                }
                            }



                            Spacer(modifier = Modifier.height(4.dp))

                            androidx.compose.material3.Text(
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
                                androidx.compose.material3.Text(
                                    text = "${formatDate(comment?.createdAt ?: "")}",
                                    fontSize = 12.sp,
                                    color = Color.Gray
                                )
                                androidx.compose.material3.Text(
                                    text = "Trả lời",
                                    color = Color(0xFF1976D2),
                                    fontSize = 13.sp,
                                    modifier = Modifier.clickable {
                                        if (authen) {
                                            if (comment.createdAt == "Đang gửi") {
                                                Toast.makeText(
                                                    context,
                                                    "Bình tĩnh nào!",
                                                    Toast.LENGTH_SHORT
                                                ).show()
                                            } else {
                                                onReply(comment)
                                                coroutineScope.launch {
                                                    scrollState.animateScrollTo(scrollState.maxValue)
                                                }
                                            }

                                        } else {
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
                                                            showEditComment = true
                                                            previusComment = comment.content
                                                            currentComment = comment
                                                        }
                                                    ) {
                                                        Image(
                                                            painter = painterResource(id = R.drawable.edit_24px),
                                                            contentDescription = "Sửa bình luận",
                                                            modifier = Modifier.size(30.dp),
                                                            colorFilter = ColorFilter.tint(Color.Black)
                                                        )
                                                        Spacer(modifier = Modifier.width(6.dp))
                                                        androidx.compose.material3.Text("Sửa")
                                                    }
                                                    Spacer(modifier = Modifier.height(6.dp))
                                                    Row(
                                                        modifier = Modifier.clickable{
                                                            scope.launch {
                                                                val res = homePage.UserdeleteChaptercomment(user.id , comment.id,  comicId.toInt(), comic?.id ?: 1 )
                                                                if(res.RC == 200) {
                                                                    comments = res.RD.orEmpty()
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
                                                        androidx.compose.material3.Text("Xóa")
                                                    }
                                                    Spacer(modifier = Modifier.height(6.dp))
                                                }
                                                Row(
                                                    verticalAlignment = Alignment.CenterVertically
                                                ) {
                                                    Image(
                                                        painter = painterResource(id = R.drawable.info_24px),
                                                        contentDescription = "Thông tin",
                                                        modifier = Modifier.size(30.dp),
                                                        colorFilter = ColorFilter.tint(Color.Black)
                                                    )
                                                    Spacer(modifier = Modifier.width(6.dp))
                                                    androidx.compose.material3.Text("Thông tin")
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
                        androidx.compose.material3.Text(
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
            fun CommentScreen(comicId: String) {
                var replyTarget by remember { mutableStateOf<Comment?>(null) }
                val context = LocalContext.current
                val focusManager = LocalFocusManager.current
                val homePage: HomePage = viewModel()
                val authen = SessionManager.isAuthen
                var replyContent by remember { mutableStateOf("") }
                val user = SessionManager.currentUser
                val scope = rememberCoroutineScope()
                val scrollState = rememberScrollState()

                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(max = 600.dp)
                ) {
                    // Danh sách bình luận scroll riêng
                    Column(
                        modifier = Modifier
                            .weight(1f)
                            .verticalScroll(scrollState)
                    ) {
                        CommentSection(
                            comments = comments,
                            onReply = { target -> replyTarget = target }
                        )
                    }

                    if (authen) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 8.dp, vertical = 6.dp)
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
                                    } else if (replyContent.isEmpty()) {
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
                                                            url = user?.frames?.firstOrNull { it.isused }?.frameData?.url
                                                                ?: "",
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
                                                        replies = (comment.replies?.toMutableList()
                                                            ?: mutableListOf()).apply {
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
                                                if (comment.id == replyId) null
                                                else {
                                                    val newReplies = comment.replies
                                                        ?.let { removeReplyById(it, replyId) }
                                                        ?.toMutableList()
                                                    comment.copy(replies = newReplies)
                                                }
                                            }
                                        }

                                        comments = if (replyTarget != null) {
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
                                            val res = homePage.UserreplyChaptercomment(
                                                UserID = tempComment.user.id,
                                                ComicID = comicId.toInt(),
                                                ParentID = tempComment.parent?.id ?: -1,
                                                ChapterID = comic?.id ?: -1,
                                                Content = tempComment.content
                                            )

                                            if (res.RC == 200) {
                                                delay(1000)
                                                Toast.makeText(context, "Bình luận thành công", Toast.LENGTH_SHORT).show()
                                                comments = updateCreatedAt(comments, tempComment.id, res.RD)
                                            } else {
                                                delay(1000)
                                                Toast.makeText(context, "Bình luận thất bại", Toast.LENGTH_SHORT).show()
                                                comments = removeReplyById(comments, tempComment.id)
                                                replyTarget = null
                                                replyContent = ""
                                            }
                                        }
                                    }
                                },
                                shape = CircleShape,
                                colors = androidx.compose.material.ButtonDefaults.buttonColors(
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


            Column(
                    Modifier
                        .fillMaxWidth()
                        .padding(16.dp),

            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = androidx.compose.foundation.layout.Arrangement.Center
            ) {
                if(comments.isEmpty() == true){
                    Emptycomment()
                    Spacer(
                        modifier = Modifier.height(6.dp)
                    )
                    Text(
                        "Hãy trở thành người bình luận đầu tiên!", fontSize = 20.sp,
                        color = Color.White
                    )
                    Spacer(
                        modifier = Modifier.height(6.dp)
                    )
                }
                Box(
                    modifier = Modifier
                        .fillMaxWidth()

                ){
                    CommentScreen(comicId = comicId)
                }

            }
        }
    }






    Box(
        modifier = Modifier
            .fillMaxSize()
            .pointerInput(Unit) {
                detectTapGestures(
                    onDoubleTap = {
                        isActive = !isActive
                    }
                )
            }
    ) {
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 2.dp),
            state = listState
        ) {
            items(count = comic?.images?.size ?: 0) { index ->
                val imgPath = comic?.images?.get(index)?.image_url ?: ""
                val fullUrl = buildImageUrl(imgPath)
                ComicImageWithLottieLoading(fullUrl)
            }
            item {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(100.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Button(
                        onClick = { currentChapter++ },
                        modifier = Modifier.padding(10.dp)
                    ) {
                        Text("Chapter tiếp theo")
                    }
                }
            }
        }

        fun NextChapter(){
            if (currentChapter < comic?.totalChapters ?: 0) {
                Log.d("Comic", "Comicinfo: $comic")
                currentChapter++
            }else{
                Toast.makeText(context, "Chapter cuối cùng rồi!", Toast.LENGTH_SHORT).show()
            }
        }

        fun OpenComment(){
            isOpenComment = !isOpenComment
        }

        fun PreChapter(){
            if (currentChapter > 1) {
                currentChapter--
            }else{
                Toast.makeText(context, "Đây là Chapter đầu tiên", Toast.LENGTH_SHORT).show()
            }
        }
        Box(modifier = Modifier.fillMaxSize()) {
            HeaderAnimated(
                isActive ,
                modifier = Modifier.align(Alignment.TopCenter),
                comic = comic,
                navController = navController
            )

            FooterAnimated(
                isActive,
                modifier = Modifier.align(Alignment.BottomCenter) ,
                comic = comic,
                OpenComment = { OpenComment() },
                NextChapter = { NextChapter() },
                PreChapter = { PreChapter() }
            )
        }
    }

}

@Composable
fun HeaderAnimated(isActive: Boolean,  modifier: Modifier = Modifier, comic: chapterinfo?, navController: NavHostController) {
    AnimatedVisibility(
        modifier = modifier,
        visible = isActive,
        enter = slideInVertically(
            initialOffsetY = { -it }
        ) + fadeIn(),
        exit = slideOutVertically(
            targetOffsetY = { -it }
        ) + fadeOut(),

    ) {
        Box(
            modifier = modifier
                .fillMaxWidth()
                .height(70.dp)
                .background(Color.Black.copy(alpha = 0.7f)),
            contentAlignment = Alignment.Center
        ) {
            BackHeaderNavBar( "Chapter ${comic?.chapter_number}" ?: "?", onBackClick = {
                navController.popBackStack()
            })
        }
    }
}

@Composable
fun FooterAnimated(isActive: Boolean, modifier: Modifier = Modifier, comic: chapterinfo?, NextChapter: () -> Unit, PreChapter: () -> Unit, OpenComment: () -> Unit){
    AnimatedVisibility(
        modifier = modifier,
        visible = isActive,
        enter = slideInVertically(
            initialOffsetY = { it }
        ) + fadeIn(),
        exit = slideOutVertically(
            targetOffsetY = { it }
        ) + fadeOut()
    ) {
        Box(
            modifier = modifier
                .fillMaxWidth()
                .height(60.dp)
                .background(Color.Black.copy(alpha = 0.7f)),
            contentAlignment = Alignment.Center,
        ) {

            BackFooterNav(
                Next = { NextChapter() },
                Comment = { OpenComment()},
                reload = {},
                Back = { PreChapter() },
                like = {},
            )
        }
    }
}

@Composable
fun BackHeaderNavBar(
    title: String,
    onBackClick: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(top = 25.dp, start = 10.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.Start
    ) {
        androidx.compose.material.Icon(
            imageVector = Icons.Default.ArrowBack,
            contentDescription = "Back",
            modifier = Modifier
                .size(35.dp)
                .clickable { onBackClick() },
            tint = Color.White
        )
        Spacer(modifier = Modifier.width(16.dp))
        androidx.compose.material.Text(
            text = title,
            fontSize = 20.sp,
            color = Color.White
        )
    }
}

@Composable
fun BackFooterNav(
    Next: () -> Unit,
    Comment: () -> Unit,
    reload: () -> Unit,
    Back: () -> Unit,
    like: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.Center
    ) {
        androidx.compose.material.Icon(
            imageVector = Icons.Default.ArrowBack,
            contentDescription = "Back",
            modifier = Modifier
                .size(35.dp)
                .clickable { Back() },
            tint = Color.White
        )
        Spacer(modifier = Modifier.width(60.dp))
        androidx.compose.material.Icon(
            imageVector = Icons.Default.Refresh,
            contentDescription = "Reload",
            modifier = Modifier
                .size(35.dp)
                .clickable { reload() },
            tint = Color.White
        )
        Spacer(modifier = Modifier.width(20.dp))
        androidx.compose.material.Icon(
            imageVector = Icons.Default.Favorite,
            contentDescription = "Like",
            modifier = Modifier
                .size(35.dp)
                .clickable { like() },
            tint = Color.White
        )
        Spacer(modifier = Modifier.width(20.dp))
        Icon(
            painter = painterResource(id = R.drawable.comment_24px),
            contentDescription = "Comment",
            modifier = Modifier
                .size(35.dp)
                .clickable { Comment() },
            tint = Color.White
        )

        Spacer(modifier = Modifier.width(60.dp))
        androidx.compose.material.Icon(
            imageVector = Icons.Default.ArrowForward,
            contentDescription = "next",
            modifier = Modifier
                .size(35.dp)
                .clickable { Next() },
            tint = Color.White
        )
    }
}



