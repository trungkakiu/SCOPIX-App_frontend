package com.example.myfirstappkotlin.ui.View

import android.widget.Toast
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.hoverable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.imageResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavHostController
import androidx.navigation.compose.rememberNavController
import com.example.myfirstappkotlin.R
import com.example.myfirstappkotlin.ui.Layout.BackNavBar

@Composable
fun ShopScreen(navController: NavHostController){
    val drawableId = R.drawable.download2
    val btn_1 = R.drawable.frameshop
    val btn_2 = R.drawable.linhthu2
    val Authen = SessionManager.isAuthen
    val drawableIdBgr = R.drawable.storebgr
    val context = LocalContext.current
    val imageBitmap = ImageBitmap.imageResource(context.resources, drawableId)
    val imageBitmapBgr = ImageBitmap.imageResource(context.resources, drawableIdBgr)
    val btn_1_bitmap = ImageBitmap.imageResource(context.resources, btn_1)
    val btn_2_bitmap = ImageBitmap.imageResource(context.resources, btn_2)

    var pressed by remember { mutableStateOf(false) }
    var pressed1 by remember { mutableStateOf(false) }
    var pressed2 by remember { mutableStateOf(false) }
    val scale by animateFloatAsState(
        targetValue = if (pressed) 0.97f else 1f,
        animationSpec = tween(durationMillis = 100),
        label = "scale"
    )

    val scalebtn1 by animateFloatAsState(
        targetValue = if (pressed1) 0.97f else 1f,
        animationSpec = tween(durationMillis = 100),
        label = "scale"
    )

    val scalebtn2 by animateFloatAsState(
        targetValue = if (pressed2) 0.97f else 1f,
        animationSpec = tween(durationMillis = 100),
        label = "scale"
    )
    Box(
        modifier = Modifier.fillMaxWidth().fillMaxHeight()
    ){

        BackNavBar(
            title = "Scopix home",
            onBackClick = { navController.popBackStack() }
        )
        Image(
            bitmap = imageBitmapBgr,
            contentDescription = null,
            modifier = Modifier.matchParentSize().padding(top = 77.dp),
            contentScale = ContentScale.Crop
        )
        Column(
            modifier = Modifier.fillMaxWidth().fillMaxHeight().padding(top = 90.dp)
        ) {


            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(150.dp)
                    .shadow(12.dp, RoundedCornerShape(10))
                    .padding(10.dp)
                    .graphicsLayer {
                        scaleX = scale
                        scaleY = scale
                    }
                    .pointerInput(Unit) {
                        detectTapGestures(
                            onPress = {
                                pressed = true
                                tryAwaitRelease()
                                pressed = false
                            },
                            onTap = {

                            }
                        )
                    }
                    .clip(RoundedCornerShape(10.dp))

            ) {
                Image(
                    bitmap = imageBitmap,
                    contentDescription = null,
                    modifier = Modifier.matchParentSize(),
                    contentScale = ContentScale.Crop
                )
                Text(
                    text = "Sự kiện tháng 9",
                    modifier = Modifier.padding(start = 10.dp, top = 10.dp),
                    color = Color.Yellow,
                    fontSize = 28.sp,
                    fontWeight = FontWeight.Bold
                )
            }

            Row(
                modifier = Modifier.fillMaxWidth().padding(25.dp),
            ){
                Image(
                    bitmap = btn_1_bitmap,
                    contentDescription = null,
                    modifier = Modifier
                        .width(150.dp).weight(1f)
                        .height(155.dp)
                        .graphicsLayer {
                            scaleX = scalebtn1
                            scaleY = scalebtn1
                        }
                        .shadow(25.dp, RoundedCornerShape(25.dp))
                        .clip(RoundedCornerShape(12.dp))
                        .pointerInput(Unit) {
                            detectTapGestures(
                                onPress = {
                                    pressed1 = true
                                    tryAwaitRelease()
                                    pressed1 = false
                                },
                                onTap = {
                                    if(Authen){
                                        navController.navigate("frameStore")
                                    }else{
                                        Toast.makeText(context, "Vui lòng đăng nhập để sử dụng", Toast.LENGTH_SHORT).show()
                                        navController.navigate("login?isLogon=true")
                                    }

                                }
                            )
                        },
                    contentScale = ContentScale.Crop
                )

                Image(
                    bitmap = btn_2_bitmap,
                    contentDescription = null,
                    modifier = Modifier
                        .width(150.dp).weight(1f)
                        .height(155.dp)
                        .graphicsLayer {
                            scaleX = scalebtn2
                            scaleY = scalebtn2
                        }
                        .shadow(25.dp, RoundedCornerShape(25.dp))
                        .clip(RoundedCornerShape(12.dp))
                        .pointerInput(Unit) {
                            detectTapGestures(
                                onPress = {
                                    pressed2 = true
                                    tryAwaitRelease()
                                    pressed2 = false
                                },
                                onTap = {
                                    // xử lý khi click
                                }
                            )
                        },
                    contentScale = ContentScale.Crop
                )


            }


        }

    }
}