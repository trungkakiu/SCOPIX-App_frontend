// AppBottomBar.kt
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.height
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AccountBox
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.ShoppingCart
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import androidx.navigation.NavHostController
import androidx.navigation.compose.currentBackStackEntryAsState

@Composable
fun AppBottomBar(navController: NavHostController) {
    val navBackStackEntry = navController.currentBackStackEntryAsState()
    val currentRoute = navBackStackEntry.value?.destination?.route

    NavigationBar(modifier = Modifier.height(85.dp)) {

        NavigationBarItem(
            modifier = Modifier.padding(top = 15.dp),
            selected = currentRoute == "home",
            onClick = { navController.navigate("home") },
            icon = { Icon(Icons.Default.Home, contentDescription = "Home") },
            label = { Text("Trang chủ") }
        )
        NavigationBarItem(
            modifier = Modifier.padding(top = 15.dp),
            selected = currentRoute == "Saved",
            onClick = { navController.navigate("Saved") },
            icon = { Icon(Icons.Default.AccountBox, contentDescription = "Tủ truyện") },
            label = { Text("Tủ truyện") }
        )
        NavigationBarItem(
            modifier = Modifier.padding(top = 15.dp),
            selected = currentRoute == "Store",
            onClick = { navController.navigate("Store") },
            icon = { Icon(Icons.Default.ShoppingCart, contentDescription = "Cửa hàng") },
            label = { Text("Cửa hàng") }
        )
        NavigationBarItem(
            modifier = Modifier.padding(top = 15.dp),
            selected = currentRoute == "me",
            onClick = {
                if (currentRoute != "me") {
                    navController.navigate("me") {
                        launchSingleTop = true
                        restoreState = true
                    }
                }
            },
            icon = { Icon(Icons.Default.Person, contentDescription = "Tài khoản") },
            label = { Text("Tài khoản") }
        )
    }
}
