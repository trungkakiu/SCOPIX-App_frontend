// AppTopBar.kt
import ApiClient.baseUrl
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*

import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Notifications
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavHostController
import coil.compose.rememberAsyncImagePainter
import coil.compose.rememberImagePainter
import com.example.myfirstappkotlin.R

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AppTopBar(navController: NavHostController) {
    val (searchQuery, setSearchQuery) = remember { mutableStateOf("") }

    TopAppBar(
        title = {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                UserAvatar(navController)

                Spacer(Modifier.width(10.dp))

                CustomSearchBar(
                    query = searchQuery,
                    onQueryChange = setSearchQuery,
                    modifier = Modifier.weight(1f)
                )

                IconButton(onClick = {}) {
                    Icon(
                        modifier = Modifier.size(30.dp),
                        imageVector = Icons.Default.Notifications,
                        contentDescription = "Thông báo"
                    )
                }
            }
        }
    )
}

@Composable
fun UserAvatar(navController: NavHostController) {
    val frameUrl: String = run {
        val frame = SessionManager.currentUser?.frames?.firstOrNull { it.isused }
        frame?.frameData?.url?.let { "$baseUrl/Frame_avatar/$it" } ?: ""
    }
    val avatarUrl: String
    if(SessionManager.currentUser?.avatar != null && SessionManager.currentUser?.avatar != "null"){
        avatarUrl =  "${baseUrl}/ImgStorage/UserAvatar/${SessionManager.currentUser?.avatar}"
    }else{
        avatarUrl = ""
    }
    Box(
        modifier = Modifier
            .size(60.dp)
            .clickable {
                navController.navigate("me")
            }
    ) {

        Image(
            painter = rememberAsyncImagePainter(
                model = if (!avatarUrl.isNullOrEmpty() ) {
                    avatarUrl
                } else {
                    R.drawable.frame2
                }
            ),
            contentDescription = "Avatar",
                modifier = Modifier
                    .matchParentSize()
                    .padding(5.dp)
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
}

@Composable
fun CustomSearchBar(
    query: String,
    onQueryChange: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        shape = MaterialTheme.shapes.large,
        tonalElevation = 2.dp,
        modifier = modifier
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier
                .padding(horizontal = 10.dp, vertical = 2.dp)
        ) {
            Icon(
                imageVector = Icons.Default.Search,
                contentDescription = "Search",
                modifier = Modifier.padding(end = 8.dp).size(30.dp)
            )
            Box(
                modifier = Modifier
                    .weight(1f)
                    .height(40.dp),
                contentAlignment = Alignment.CenterStart
            ) {
                if (query.isEmpty()) {
                    Text(
                        text = "Tìm truyện...",
                        color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.5f),
                        fontSize = 14.sp
                    )
                }
                BasicTextField(
                    value = query,
                    onValueChange = onQueryChange,
                    singleLine = true,
                    textStyle = TextStyle(
                        color = MaterialTheme.colorScheme.onSurface,
                        fontSize = 14.sp
                    ),
                    modifier = Modifier.fillMaxWidth()
                )
            }
        }
    }
}
