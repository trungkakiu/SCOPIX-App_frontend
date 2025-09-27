package com.example.myfirstappkotlin.ui.View

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.widget.Toast
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import kotlin.random.Random
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.Checkbox
import androidx.compose.material.Scaffold
import androidx.compose.material3.Button
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.setValue
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.MutableState
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.asAndroidBitmap
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavController
import com.example.myfirstappkotlin.R
import com.example.myfirstappkotlin.ui.Layout.BackNavBar
import com.example.myfirstappkotlin.ui.model.AuthenController


@Composable
fun AmountOption(
    label: AnnotatedString,
    amount: Int,
    selectedAmount: Int?,
    onSelect: (Int) -> Unit
) {
    val isSelected = selectedAmount == amount

    Box(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(8.dp))
            .background(if (isSelected) Color(0xFF009999) else Color(0xFF06c1c1))
            .border(
                width = if (isSelected) 1.dp else 2.dp,
                color = if (isSelected) Color.Yellow else Color.Black,
                shape = RoundedCornerShape(8.dp)
            )
            .height(65.dp)
            .clickable { onSelect(amount) }
            .padding(horizontal = 12.dp, vertical = 8.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = androidx.compose.ui.Alignment.CenterVertically,
            horizontalArrangement = androidx.compose.foundation.layout.Arrangement.SpaceBetween
        ) {
            Row(verticalAlignment = androidx.compose.ui.Alignment.CenterVertically) {
                Checkbox(
                    checked = isSelected,
                    onCheckedChange = { checked ->
                        if (checked) onSelect(amount)
                    }
                )
                Text(
                    text = label,
                    color = Color.White,
                    style = (
                        TextStyle(
                            fontSize = 18.sp,
                            color = Color.White,
                            fontWeight = FontWeight.Bold
                        )
                    ),
                    modifier = Modifier.padding(start = 8.dp)
                )
            }
            Image(
                painter = painterResource(id = R.drawable.paid_24px),
                contentDescription = "coin",
                modifier = Modifier.size(36.dp),
                colorFilter = ColorFilter.tint(Color.White)
            )
        }
    }
}


@ExperimentalMaterial3Api
@Composable
fun banking_view(navController: NavController) {
    var selectedAmount by remember { mutableStateOf<Int?>(null) }
    var isQRload by remember { mutableStateOf(false) }
    Scaffold(
        topBar = {
            BackNavBar(
                title = "Banking",
                onBackClick = { navController.popBackStack() }
            )
        },
        bottomBar = {

        }
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(it)
                .background(color = Color.Black)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxSize().padding(10.dp)
                    .padding(it)
            ) {
                val options = listOf(
                    20000 to buildAnnotatedString {
                        append("20.000 VND |")
                        withStyle(style = SpanStyle(color = Color(0xFFFFC107), fontWeight = FontWeight.Bold)) {
                            append(" 210 Xu")
                        }
                    },
                    50000 to buildAnnotatedString {
                        append("50.000 VND |")
                        withStyle(style = SpanStyle(color = Color(0xFFFFC107), fontWeight = FontWeight.Bold)) {
                            append(" 525 Xu")
                        }
                    },
                    100000 to buildAnnotatedString {
                        append("100.000 VND |")
                        withStyle(style = SpanStyle(color = Color(0xFFFFC107), fontWeight = FontWeight.Bold)) {
                            append(" 1.100 Xu")
                        }
                    },
                    200000 to buildAnnotatedString {
                        append("200.000 VND |")
                        withStyle(style = SpanStyle(color = Color(0xFFFFC107), fontWeight = FontWeight.Bold)) {
                            append(" 2.200 Xu")
                        }
                    },
                    500000 to buildAnnotatedString {
                        append("500.000 VND |")
                        withStyle(style = SpanStyle(color = Color(0xFFFFC107), fontWeight = FontWeight.Bold)) {
                            append(" 5.500 Xu")
                        }
                    },
                )

                Column(modifier = Modifier.padding(10.dp)) {
                    Text("Vui lòng chọn giá trị nạp", color = Color.White)
                    Spacer(modifier = Modifier.height(15.dp))

                    options.forEach { (amount, label) ->
                        AmountOption(
                            label = label,
                            amount = amount,
                            selectedAmount = selectedAmount,
                            onSelect = { selectedAmount = it }
                        )
                        Spacer(modifier = Modifier.height(12.dp))
                    }

                    Box(
                        modifier = Modifier.padding(horizontal = 20.dp)
                    ){
                        Box(
                            modifier = Modifier.fillMaxWidth().background(color = Color(0xFF06c1c1)).height(1.dp)
                        )
                    }
                    Spacer(
                        modifier = Modifier.height(15.dp)
                    )
                        Row(
                            modifier = Modifier
                                .fillMaxWidth().height(60.dp)
                                .background(Color(0xFF333333), RoundedCornerShape(12.dp))
                                .clickable {
                                    if(selectedAmount != null){
                                        isQRload = !isQRload
                                    }else{
                                        Toast.makeText(navController.context, "Vui lòng chọn giá trị nạp", Toast.LENGTH_SHORT).show()
                                    }
                                }
                                .padding(horizontal = 16.dp, vertical = 12.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.Center
                        ) {
                            Text(
                                text = "Đổi Xu | Tạo mã QR",
                                color = Color.White,
                                fontWeight = FontWeight.Bold,
                                fontSize = 16.sp
                            )
                            Spacer(modifier = Modifier.width(15.dp))
                            Icon(
                                painter = painterResource(id = R.drawable.qr_code_24px),
                                contentDescription = "QR",
                                tint = Color(0xFFFFC107),
                                modifier = Modifier.size(28.dp)
                            )
                        }

                    Column(
                        modifier = Modifier.padding(10.dp)
                    ){
                        Text("Chú ý" , color = Color.Red, style = (
                                TextStyle(
                                    fontSize = 18.sp,
                                    fontWeight = FontWeight.Bold
                                )
                                )
                        )
                        Spacer(modifier = Modifier.height(14.dp))
                        Text(
                            buildAnnotatedString {
                                withStyle(style = SpanStyle(color = Color(0xFFFFC107), fontWeight = FontWeight.Bold)) {
                                    append("1 xu = 100đ")
                                }
                                append(" bạn sẽ nhận được số lượng xu tương ứng với số tiền bạn chọn, mỗi 10.000 bạn sẽ được tặng 5 Xu")
                            },
                            style = TextStyle(fontSize = 16.sp, color = Color.White)
                        )
                        Spacer(modifier = Modifier.height(14.dp))
                        Text(
                            buildAnnotatedString {
                                withStyle(style = SpanStyle(color = Color(0xFFFFC107), fontWeight = FontWeight.Bold)) {
                                    append("Lưu ý")
                                }
                                append("  mã giao dịch trong nội dung giao dịch cần chính xác")
                            },
                            style = TextStyle(fontSize = 16.sp, color = Color.White)
                        )
                    }
                }

            }

        }

        if (isQRload) {
            val isOpen = remember { mutableStateOf(true) }

            var user = SessionManager.currentUser
            val context = LocalContext.current
            val authenController: AuthenController = viewModel()
            var sourceRes by remember { mutableStateOf(R.drawable.qr500k) }
            var transactionCode by remember { mutableStateOf("") }
            val rawData = "userId=${user?.id}amount=${selectedAmount ?: 0}"
            val scretKey = "ddwak21mas@.sda_"

            fun getQR(amount: Int) {
                sourceRes = when (amount) {
                    20000 -> R.drawable.qr20k
                    50000 -> R.drawable.qr50k
                    100000 -> R.drawable.qr100k
                    200000 -> R.drawable.qr200k
                    else -> R.drawable.qr500k
                }
            }

            LaunchedEffect(selectedAmount) {
                getQR(selectedAmount ?: 0)
                val upperEncrypted = authenController.encryptAESShort(rawData, scretKey)
                transactionCode = upperEncrypted.uppercase()
            }

            if (isOpen.value) {
                ModalBottomSheet(
                    onDismissRequest = {
                        isOpen.value = false
                        isQRload = false   // đóng sheet thì tắt luôn flag cha
                    },
                    sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(16.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.Center
                    ) {
                        Image(
                            painter = painterResource(id = sourceRes),
                            contentDescription = "QR Code",
                            modifier = Modifier.size(200.dp)
                        )
                        Spacer(modifier = Modifier.height(12.dp))

                        Button(onClick = {
                            val bitmap = BitmapFactory.decodeResource(context.resources, sourceRes)
                            val uri = authenController.saveBitmapToGallery(
                                context,
                                bitmap,
                                "qr_${selectedAmount}vnd.png"
                            )
                            if (uri != null) {
                                Toast.makeText(context, "Lưu thành công!", Toast.LENGTH_SHORT).show()
                            } else {
                                Toast.makeText(context, "Lưu thất bại!", Toast.LENGTH_SHORT).show()
                            }
                            isOpen.value = false
                            isQRload = false
                        }) {
                            Text("Lưu QR")
                        }
                        Spacer(modifier = Modifier.height(8.dp))

                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween,
                            modifier = Modifier
                                .fillMaxWidth()
                                .background(color = Color(0xFF009999), RoundedCornerShape(8.dp))
                                .padding(horizontal = 12.dp, vertical = 8.dp)
                        ) {
                            Text(text = transactionCode, fontWeight = FontWeight.Bold)
                            IconButton(onClick = {
                                val clipboard = context.getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
                                val clip = ClipData.newPlainText("TransactionCode", transactionCode)
                                clipboard.setPrimaryClip(clip)
                                Toast.makeText(context, "Copied!", Toast.LENGTH_SHORT).show()
                            }) {
                                Icon(
                                    painter = painterResource(id = R.drawable.content_copy_24px),
                                    contentDescription = "Copy"
                                )
                            }
                        }
                        Spacer(modifier = Modifier.height(12.dp))
                        Text(
                            buildAnnotatedString {
                                append("Người nhận: ")
                                withStyle(style = SpanStyle(color = Color(0xFFFFC107), fontWeight = FontWeight.Bold)) {
                                    append("DO DANG CHUNG")
                                }
                            },
                            style = TextStyle(fontSize = 16.sp, color = Color.White)
                        )
                        Spacer(modifier = Modifier.height(12.dp))
                        Column(
                            modifier = Modifier.padding(10.dp)
                        ) {
                            Text(
                                "Chú ý",
                                color = Color.Red,
                                style = TextStyle(
                                    fontSize = 18.sp,
                                    fontWeight = FontWeight.Bold
                                )
                            )
                            Spacer(modifier = Modifier.height(14.dp))
                            Text(
                                buildAnnotatedString {
                                    withStyle(style = SpanStyle(color = Color(0xFFFFC107), fontWeight = FontWeight.Bold)) {
                                        append("Lưu ý")
                                    }
                                    append("  mã giao dịch trong nội dung giao dịch cần chính xác, nếu sai mã giao dịch có thể mất tiền hoặc không được nhận xu thưởng")
                                },
                                style = TextStyle(fontSize = 16.sp, color = Color.White)
                            )
                        }
                    }
                }
            }
        }

    }
}

