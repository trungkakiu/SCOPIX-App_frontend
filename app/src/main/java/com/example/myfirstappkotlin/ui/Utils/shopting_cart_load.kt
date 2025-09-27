package com.example.myfirstappkotlin.ui.Utils

import androidx.compose.foundation.layout.size
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.airbnb.lottie.compose.LottieAnimation
import com.airbnb.lottie.compose.LottieCompositionSpec
import com.airbnb.lottie.compose.LottieConstants
import com.airbnb.lottie.compose.animateLottieCompositionAsState
import com.airbnb.lottie.compose.rememberLottieComposition
import com.example.myfirstappkotlin.R

@Composable
fun shopingwaitanimation() {
    val composition by rememberLottieComposition(LottieCompositionSpec.RawRes(R.raw.shopping_cart))
    val progress by animateLottieCompositionAsState(
        composition,
        iterations = LottieConstants.IterateForever
    )

    LottieAnimation(
        composition = composition,
        progress = progress,
        modifier = Modifier.size(200.dp)
    )
}

@Composable
fun setupwwait() {
    val composition by rememberLottieComposition(LottieCompositionSpec.RawRes(R.raw.coloured_loader))
    val progress by animateLottieCompositionAsState(
        composition,
        iterations = LottieConstants.IterateForever
    )

    LottieAnimation(
        composition = composition,
        progress = progress,
        modifier = Modifier.size(200.dp)
    )
}

@Composable
fun splashWait() {
    val composition by rememberLottieComposition(LottieCompositionSpec.RawRes(R.raw.live_chatbot))
    val progress by animateLottieCompositionAsState(
        composition,
        iterations = LottieConstants.IterateForever
    )

    LottieAnimation(
        composition = composition,
        progress = progress,
        modifier = Modifier.size(200.dp)
    )
}


@Composable
fun failedtoshop() {
    val composition by rememberLottieComposition(LottieCompositionSpec.RawRes(R.raw.failed))
    val progress by animateLottieCompositionAsState(
        composition,
        iterations = 1,
    )

    LottieAnimation(
        composition = composition,
        progress = progress,
        modifier = Modifier.size(200.dp)
    )
}


@Composable
fun successshop() {
    val composition by rememberLottieComposition(LottieCompositionSpec.RawRes(R.raw.success_confetti))
    val progress by animateLottieCompositionAsState(
        composition,
        iterations = 1,
    )

    LottieAnimation(
        composition = composition,
        progress = progress,
        modifier = Modifier.size(200.dp)
    )
}

@Composable
fun conectlost() {
    val composition by rememberLottieComposition(LottieCompositionSpec.RawRes(R.raw.error_doodle_animation))
    val progress by animateLottieCompositionAsState(
        composition,
        iterations = LottieConstants.IterateForever
    )

    LottieAnimation(
        composition = composition,
        progress = progress,
        modifier = Modifier.size(200.dp)
    )
}

@Composable
fun Emptycomment() {
    val composition by rememberLottieComposition(LottieCompositionSpec.RawRes(R.raw.empty_ghost))
    val progress by animateLottieCompositionAsState(
        composition,
        iterations = LottieConstants.IterateForever
    )

    LottieAnimation(
        composition = composition,
        progress = progress,
        modifier = Modifier.size(200.dp)
    )
}


@Composable
fun Networkdisconected_2() {
    val composition by rememberLottieComposition(LottieCompositionSpec.RawRes(R.raw.lost_connections))
    val progress by animateLottieCompositionAsState(
        composition,
        iterations = LottieConstants.IterateForever
    )

    LottieAnimation(
        composition = composition,
        progress = progress,
        modifier = Modifier.size(200.dp)
    )
}

@Composable
fun nothinghere() {
    val composition by rememberLottieComposition(LottieCompositionSpec.RawRes(R.raw.boy_thinking))
    val progress by animateLottieCompositionAsState(
        composition,
        iterations = LottieConstants.IterateForever
    )

    LottieAnimation(
        composition = composition,
        progress = progress,
        modifier = Modifier.size(200.dp)
    )
}