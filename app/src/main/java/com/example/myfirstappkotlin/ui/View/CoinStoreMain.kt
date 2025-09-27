package com.example.myfirstappkotlin.ui.View

import HomePage
import SessionManager
import androidx.compose.foundation.BorderStroke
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
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.LocalTextStyle
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavController
import com.example.myfirstappkotlin.R
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.withStyle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.myfirstappkotlin.ui.Layout.BackNavBar
import com.example.myfirstappkotlin.ui.Utils.failedtoshop
import com.example.myfirstappkotlin.ui.Utils.setupwwait
import com.example.myfirstappkotlin.ui.Utils.successshop
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch


@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CoinStoreMain(navController: NavController){
    var couponActive by remember { mutableStateOf(false) }
    var isLoad by remember { mutableStateOf(false) }
    var EndHttp by remember { mutableStateOf(false) }
    var isSuccess by remember { mutableStateOf(false) }
    var homePage : HomePage = viewModel()
    var couponValueBlank by remember { mutableStateOf(false) }
    var user = remember { mutableStateOf(SessionManager.currentUser) }
    var title by remember { mutableStateOf("Xin chờ") }
    var couponValue by remember { mutableStateOf("") }
    val scope = rememberCoroutineScope()


    fun couponSend(){
        if(couponValue.isEmpty()){
            couponValueBlank = true
        }else{
            isLoad = true
            EndHttp = false
            scope.launch {
                var res = homePage.ActiveCoupon(user?.value?.id ?: 0, couponValue)
                if(res != null){
                    delay(2000)
                    EndHttp = true
                    if(res.RC == 200){
                        isSuccess = true
                        title = "Thành công"
                        if(user != null){
                            val updatedUser = user.value?.copy(
                                coin = res.RD ?: 0,
                            )
                            user.value = updatedUser
                            SessionManager.currentUser = updatedUser
                        }

                    }else{
                        isSuccess = false
                        title = res.RM
                    }
                }
            }

        }
    }


    if(isLoad){
        AlertDialog(
            onDismissRequest = { isLoad = false },
            title = {
                Text(
                    title,
                    fontWeight = FontWeight.Bold,
                    fontSize = 20.sp,
                    color = Color(0xFF4DD0E1)
                )
            },
            text = {
                Column(
                    modifier = Modifier.fillMaxWidth(),
                    verticalArrangement = Arrangement.Center,
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Spacer(modifier = Modifier.height(8.dp))
                    if(!EndHttp){
                        setupwwait()
                    }else{
                        if(isSuccess){
                            successshop()
                        }else{
                            failedtoshop()
                        }
                    }
                    Spacer(modifier = Modifier.height(8.dp))
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        isLoad = false
                        title = "Xin chờ"
                    },

                    colors = ButtonDefaults.buttonColors(
                        containerColor = Color(0xFF4DD0E1),
                        contentColor = Color.Black
                    ),
                    shape = RoundedCornerShape(10.dp),
                    modifier = Modifier.padding(end = 8.dp)
                ) {
                    Text("Đóng")
                }
            },
            dismissButton = {

            },
            containerColor = Color(0xFF263238),
            shape = RoundedCornerShape(16.dp)
        )
    }


    if (couponActive) {
        ModalBottomSheet(
            onDismissRequest = { couponActive = false },
            sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
        ) {
            Column(
                Modifier
                    .fillMaxWidth()
                    .padding(16.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = androidx.compose.foundation.layout.Arrangement.Center
            ) {
                Text("Nhập mã quà tặng", fontWeight = FontWeight.Bold)
                Spacer(Modifier.height(12.dp))
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 6.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(4f)) {
                        OutlinedTextField(
                            value = couponValue,
                            onValueChange = {
                                couponValue = it
                                couponValueBlank = false
                            },
                            label = { Text("Coupon") },
                            textStyle = LocalTextStyle.current.copy(color = Color.White),
                            isError = couponValueBlank,
                            singleLine = true,
                            modifier = Modifier.fillMaxWidth()
                        )
                        if (couponValueBlank) {
                            Text(
                                text = "Không được để trống",
                                color = Color.Red,
                                fontSize = 12.sp,
                                modifier = Modifier.padding(start = 8.dp, top = 4.dp)
                            )
                        }
                    }

                    Spacer(modifier = Modifier.width(12.dp))

                    Button(
                        onClick = {
                            couponSend()
                        },
                        modifier = Modifier
                            .weight(1f).padding(top = 10.dp)
                            .height(60.dp),

                        shape = RoundedCornerShape(8.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF06c1c1))
                    ) {
                        Image(
                            painter = painterResource(id = R.drawable.send_24px),
                            contentDescription = "coin",
                            modifier = Modifier.size(49.dp),
                            colorFilter = ColorFilter.tint(Color.White)
                        )
                    }
                }


            }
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
            modifier = Modifier
                .fillMaxSize().padding(top = 10.dp)
                .padding(it)
        ){
            Text("Vui lòng chọn 1 trong các phương thức sau:" , modifier = Modifier.padding(start = 5.dp))

            Column(
                modifier = Modifier
                    .fillMaxWidth().padding(10.dp)
            ) {
                Box(
                    modifier = Modifier.fillMaxWidth(),
                    contentAlignment = androidx.compose.ui.Alignment.Center
                ){
                    Text("Tất cả giao dịch đều được bảo mật", color = Color.Red)
                }
                Spacer(Modifier.height(15.dp))
                Box(
                    modifier = Modifier.padding(horizontal = 20.dp)
                ){
                    Box(
                        modifier = Modifier.fillMaxWidth().background(color = Color(0xFF06c1c1)).height(1.dp)
                    )
                }
                Spacer(Modifier.height(15.dp))
                Box(
                    modifier = Modifier.fillMaxWidth().clip(RoundedCornerShape(5.dp)).background(color = Color(0xFF06c1c1)).height(65.dp)
                        .border(
                            width = 2.dp,
                            color = Color.Black,
                            shape = RoundedCornerShape(5.dp)
                        ).clickable{
                            navController.navigate("banking")
                        }
                ){
                    Row(
                        modifier = Modifier.fillMaxWidth().padding(10.dp)
                        ,verticalAlignment = androidx.compose.ui.Alignment.CenterVertically
                        ,horizontalArrangement = androidx.compose.foundation.layout.Arrangement.Center
                    ){
                        Image(
                            painter = painterResource(id = R.drawable.account_balance_24px),
                            contentDescription = "coin",
                            modifier = Modifier.size(40.dp).weight(1f),
                            colorFilter = ColorFilter.tint(Color.White)
                        )
                        Spacer(Modifier.width(10.dp))
                        Text("Nạp xu qua ngân hàng", modifier = Modifier.weight(3f), style = TextStyle(
                            color = Color.White,
                            fontSize = 18.sp,
                        ))
                    }
                }
                Spacer(Modifier.height(15.dp))
                Box(
                    modifier = Modifier.padding(horizontal = 20.dp)
                ){
                    Box(
                        modifier = Modifier.fillMaxWidth().background(color = Color(0xFF06c1c1)).height(1.dp)
                    )
                }
                Spacer(Modifier.height(15.dp))
                Box(
                    modifier = Modifier.fillMaxWidth().clip(RoundedCornerShape(5.dp)).background(color = Color(0xFF06c1c1)).height(65.dp)
                        .border(
                            width = 2.dp,
                            color = Color.Black,
                            shape = RoundedCornerShape(5.dp)
                        ).clickable{
                            navController.navigate("phonecard")
                        }
                ){
                    Row(
                        modifier = Modifier.fillMaxWidth().padding(10.dp)
                        ,verticalAlignment = androidx.compose.ui.Alignment.CenterVertically
                        ,horizontalArrangement = androidx.compose.foundation.layout.Arrangement.Center
                    ){
                        Image(
                            painter = painterResource(id = R.drawable.contact_phone_24px),
                            contentDescription = "coin",
                            modifier = Modifier.size(40.dp).weight(1f),
                            colorFilter = ColorFilter.tint(Color.White)
                        )
                        Spacer(Modifier.width(10.dp))
                        Text("Nạp qua thẻ điện thoại", modifier = Modifier.weight(3f), style = TextStyle(
                            color = Color.White,
                            fontSize = 18.sp,
                        ))
                    }
                }
                Spacer(Modifier.height(15.dp))
                Box(
                    modifier = Modifier.padding(horizontal = 20.dp)
                ){
                    Box(
                        modifier = Modifier.fillMaxWidth().background(color = Color(0xFF06c1c1)).height(1.dp)
                    )
                }
                Spacer(Modifier.height(15.dp))
                Box(
                    modifier = Modifier.fillMaxWidth().clip(RoundedCornerShape(5.dp)).background(color = Color(0xFF06c1c1)).height(65.dp)
                        .border(
                            width = 2.dp,
                            color = Color.Black,
                            shape = RoundedCornerShape(5.dp)
                        )
                ){
                    Row(
                        modifier = Modifier.fillMaxWidth().padding(10.dp)
                        ,verticalAlignment = androidx.compose.ui.Alignment.CenterVertically
                        ,horizontalArrangement = androidx.compose.foundation.layout.Arrangement.Center
                    ){
                        Image(
                            painter = painterResource(id = R.drawable.zalopayicon),
                            contentDescription = "coin",
                            modifier = Modifier
                                .size(40.dp)
                                .weight(1f),
                            colorFilter = ColorFilter.tint(Color.White)
                        )
                        Spacer(Modifier.width(10.dp))
                        Text("Nạp qua ví zalo pay", modifier = Modifier.weight(3f), style = TextStyle(
                            color = Color.White,
                            fontSize = 18.sp,
                        ))
                    }
                }
                Spacer(Modifier.height(15.dp))
                Box(
                    modifier = Modifier.padding(horizontal = 20.dp)
                ){
                    Box(
                        modifier = Modifier.fillMaxWidth().background(color = Color(0xFF06c1c1)).height(1.dp)
                    )
                }
                Spacer(Modifier.height(15.dp))
                Box(
                    modifier = Modifier.fillMaxWidth().clip(RoundedCornerShape(5.dp)).background(color = Color(0xFF06c1c1)).height(65.dp)
                        .border(
                            width = 2.dp,
                            color = Color.Black,
                            shape = RoundedCornerShape(5.dp)
                        )
                        .clickable{
                            couponActive = true
                        }
                ){
                    Row(
                        modifier = Modifier.fillMaxWidth().padding(10.dp)
                        ,verticalAlignment = androidx.compose.ui.Alignment.CenterVertically
                        ,horizontalArrangement = androidx.compose.foundation.layout.Arrangement.Center
                    ){
                        Image(
                            painter = painterResource(id = R.drawable.confirmation_number_24px),
                            contentDescription = "coin",
                            modifier = Modifier.size(40.dp).weight(1f),
                            colorFilter = ColorFilter.tint(Color.White)
                        )
                        Spacer(Modifier.width(10.dp))
                        Text("Nhập mã quà tặng", modifier = Modifier.weight(3f), style = TextStyle(
                            color = Color.White,
                            fontSize = 18.sp,
                        ))
                    }
                }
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
                        append(" bạn sẽ nhận được số lượng xu tương ứng với số tiền bạn chọn")
                    },
                    style = TextStyle(fontSize = 17.sp, color = Color.White)
                )
                Spacer(modifier = Modifier.height(14.dp))
                Text(
                    buildAnnotatedString {
                        withStyle(style = SpanStyle(color = Color(0xFFFFC107), fontWeight = FontWeight.Bold)) {
                            append("Xu")
                        }
                        append(" dùng để mua vật phẩm trong cửa hàng và dùng để mở khóa chương VIP")
                    },
                    style = TextStyle(fontSize = 17.sp, color = Color.White)
                )

                Spacer(modifier = Modifier.height(14.dp))
                Text(
                    buildAnnotatedString {
                        withStyle(style = SpanStyle(color = Color(0xFFFFC107), fontWeight = FontWeight.Bold)) {
                            append("Nhiệm vụ nhận xu")
                        }
                        append(" sẽ được phát hàng ngày, phần thưởng sẽ tùy theo độ khó nhiệm vụ")
                    },
                    style = TextStyle(fontSize = 17.sp, color = Color.White)
                )


            }

        }
    }
}