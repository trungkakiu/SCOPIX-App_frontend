package com.example.myfirstappkotlin.ui.View

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowDropDown
import androidx.compose.material.icons.filled.KeyboardArrowUp
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.material3.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.unit.dp
import androidx.compose.runtime.setValue
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.sp
import androidx.navigation.NavController
import com.example.myfirstappkotlin.ui.Layout.BackNavBar

@Composable
fun phoneCard_view(navController: NavController) {
    val options = listOf("Viettel", "Vinaphone", "Mobifone")
    val options2 = listOf("10.000", "20.000", "50.000", "100.000", "200.000", "500.000", "1.000.000")
    var expanded by remember { mutableStateOf(false) }
    var CardtypeSelected by remember { mutableStateOf(options[0]) }
    var Cardvalue by remember { mutableStateOf(options2[0]) }
    var Cardnumber by remember { mutableStateOf("") }
    var Cardseri by remember { mutableStateOf("") }


    Scaffold(
        topBar = {
            BackNavBar(
                title = "Nạp xu",
                onBackClick = { navController.popBackStack() }
            )
        },
        bottomBar = {

        }
    ){
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(it)
                .background(color = Color.Black)
        ){
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(10.dp)
            ){
                Row(
                    verticalAlignment = androidx.compose.ui.Alignment.CenterVertically
                ){
                    Text("Loại thẻ:", style = TextStyle(
                        color = Color.White,
                        fontSize = 18.sp
                    ), modifier = Modifier.weight(1f)
                    )
                    Spacer(
                        modifier = Modifier
                            .width(10.dp)
                    )
                    CardTypeDropdown(modifier = Modifier.weight(3f) ,options = options, onOptionSelected = { CardtypeSelected = it })
                }

                Spacer(
                    modifier = Modifier
                        .height(20.dp)
                )

                Row(
                    verticalAlignment = androidx.compose.ui.Alignment.CenterVertically
                ){
                    Text("Mệnh giá:", style = TextStyle(
                        color = Color.White,
                        fontSize = 18.sp
                    ), modifier = Modifier.weight(1f)
                    )
                    Spacer(
                        modifier = Modifier
                            .width(10.dp)
                    )
                    CardTypeDropdown(modifier = Modifier.weight(3f) ,options = options2, onOptionSelected = { Cardvalue = it })
                }

                Spacer(
                    modifier = Modifier
                        .height(20.dp)
                )

                Row(
                    verticalAlignment = androidx.compose.ui.Alignment.CenterVertically
                ){
                    Text("Mã Thẻ:", style = TextStyle(
                        color = Color.White,
                        fontSize = 18.sp
                    ), modifier = Modifier.weight(1f)
                    )
                    Spacer(
                        modifier = Modifier
                            .width(10.dp)
                    )
                    CardTypeOutline(
                        modifier = Modifier.weight(3f),
                        label = "Nhập mã thẻ",
                        defaultValue = "",
                        onValueChange = { selectedType ->
                            Cardnumber = selectedType
                        }
                    )
                }

                Spacer(
                    modifier = Modifier
                        .height(20.dp)
                )

                Row(
                    verticalAlignment = androidx.compose.ui.Alignment.CenterVertically
                ){
                    Text("Mã seri:", style = TextStyle(
                        color = Color.White,
                        fontSize = 18.sp
                    ), modifier = Modifier.weight(1f)
                    )
                    Spacer(
                        modifier = Modifier
                            .width(10.dp)
                    )
                    CardTypeOutline(
                        modifier = Modifier.weight(3f),
                        label = "Nhập số seri",
                        defaultValue = "",
                        onValueChange = { selectedType ->
                                Cardseri = selectedType
                        }
                    )
                }

                Spacer(
                    modifier = Modifier
                        .height(20.dp)
                )
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(50.dp)
                    , contentAlignment = Alignment.Center
                ){
                    Button(
                        onClick = { /*TODO*/ },
                        modifier = Modifier
                            .width(120.dp)
                            .height(50.dp),
                        shape = RoundedCornerShape(12.dp)
                    ) {
                        Text("Nạp")
                    }
                }
                Spacer(
                    modifier = Modifier
                        .height(20.dp)
                )
                Box(
                    modifier = Modifier.padding(horizontal = 10.dp)
                ){
                    Box(
                        modifier = Modifier.fillMaxWidth().background(color = Color(0xFF06c1c1)).height(2.dp)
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
                                append("Quạn trọng")
                            }
                            append(" chọn đúng mệnh giá thẻ để tránh phát sinh sự kiện ngoài ý muốn, nếu sai mệnh giá xu sẽ được cộng tự động theo công thức ở trên nhưng không được nhận xu thưởng")
                        },
                        style = TextStyle(fontSize = 17.sp, color = Color.White)
                    )


                }
            }
        }
    }

}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CardTypeDropdown(
    options: List<String>,
    modifier: Modifier,
    onOptionSelected: (String) -> Unit
) {
    var expanded by remember { mutableStateOf(false) }
    var selectedOption by remember { mutableStateOf(options[0]) }

    ExposedDropdownMenuBox(
        modifier = modifier,
        expanded = expanded,
        onExpandedChange = { expanded = !expanded }
    ) {
        OutlinedTextField(
            value = selectedOption,
            onValueChange = {},
            readOnly = true,
            label = { Text("Loại thẻ") },
            trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded) },
            modifier = Modifier.menuAnchor().fillMaxWidth()
        )

        ExposedDropdownMenu(
            expanded = expanded,
            onDismissRequest = { expanded = false }
        ) {
            options.forEach { option ->
                DropdownMenuItem(
                    text = { Text(option) },
                    onClick = {
                        selectedOption = option
                        expanded = false
                        onOptionSelected(option)
                    }
                )
            }
        }
    }
}


@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CardTypeOutline(
    label: String,
    modifier: Modifier = Modifier,
    defaultValue: String = "",
    onValueChange: (String) -> Unit
) {
    var value by remember { mutableStateOf(defaultValue) }
    var isBlank by remember { mutableStateOf(false) }

    OutlinedTextField(
        value = value,
        onValueChange = {
            value = it
            isBlank = false
            onValueChange(it)
        },
        label = { Text(label) },
        textStyle = LocalTextStyle.current.copy(color = Color.White),
        isError = isBlank,
        singleLine = true,
        modifier = modifier.fillMaxWidth()
    )
}

