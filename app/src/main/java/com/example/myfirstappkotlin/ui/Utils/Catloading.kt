import androidx.compose.runtime.*
import com.airbnb.lottie.compose.*
import androidx.compose.foundation.layout.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.example.myfirstappkotlin.R

@Composable
fun Catloading() {
    val composition by rememberLottieComposition(LottieCompositionSpec.RawRes(R.raw.loader_cat))
    val progress by animateLottieCompositionAsState(
        composition,
        iterations = LottieConstants.IterateForever
    )

    Box(
        modifier = Modifier.fillMaxSize(),
        contentAlignment = Alignment.Center
    ) {
        LottieAnimation(
            composition,
            progress,
            modifier = Modifier.size(80.dp)
        )
    }
}
