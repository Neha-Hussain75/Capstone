package com.example.sociallearningapp.onboarding

import android.app.Activity
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.navigation.NavController
import androidx.compose.ui.graphics.Color
import com.example.sociallearningapp.R
import com.example.sociallearningapp.ui.theme.AppText
import com.example.sociallearningapp.ui.theme.ButtonGreen
import com.example.sociallearningapp.ui.theme.DeepGreen
import com.google.android.gms.ads.*
import com.google.android.gms.ads.interstitial.InterstitialAd
import com.google.android.gms.ads.interstitial.InterstitialAdLoadCallback
import kotlinx.coroutines.launch

@Composable
fun OnboardingScreens(
    navController: NavController,
    onFinish: () -> Unit
) {
    val pages = listOf(
        OnboardingPage(
            "Welcome to StudySphere",
            "Boost your learning with quizzes, tasks, and study groups.",
            R.drawable.welcome
        ),
        OnboardingPage(
            "All-in-One Learning",
            "Track your quiz scores, manage tasks, and collaborate easily.",
            R.drawable.features
        ),
        OnboardingPage(
            "Privacy & Terms",
            "Your data is safe and secure. Learn worry-free!",
            R.drawable.privacy
        )
    )

    var index by remember { mutableStateOf(0) }
    val last = pages.lastIndex
    var interstitialAd by remember { mutableStateOf<InterstitialAd?>(null) }
    val context = LocalContext.current
    val coroutineScope = rememberCoroutineScope()

    LaunchedEffect(Unit) {
        val adRequest = AdRequest.Builder().build()
        InterstitialAd.load(
            context as Activity,
            "ca-app-pub-3940256099942544/1033173712", // ✅ Interstitial Test Ad ID
            adRequest,
            object : InterstitialAdLoadCallback() {
                override fun onAdLoaded(ad: InterstitialAd) {
                    interstitialAd = ad
                }

                override fun onAdFailedToLoad(adError: LoadAdError) {
                    interstitialAd = null
                }
            }
        )
    }


    Surface(modifier = Modifier.fillMaxSize(), color = DeepGreen) {
        Column(modifier = Modifier.fillMaxSize().padding(20.dp)) {

            // 🔹 Skip Button
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.End) {
                TextButton(onClick = { onFinish() }) {
                    Text("Skip", color = Color(0xFFD1D5DB))
                }
            }

            Box(modifier = Modifier.weight(1f), contentAlignment = Alignment.Center) {
                OnboardingPager(pages, index)
            }

            // 🔹 Dots Indicator
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.Center) {
                repeat(pages.size) { i ->
                    Box(
                        modifier = Modifier
                            .padding(6.dp)
                            .size(if (i == index) 12.dp else 8.dp)
                            .background(ButtonGreen, RoundedCornerShape(50))
                    )
                }
            }

            // 🔹 Navigation Buttons
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                if (index > 0) {
                    TextButton(onClick = { index-- }) { Text("Back", color = AppText) }
                } else Spacer(Modifier.width(64.dp))

                Button(
                    onClick = {
                        if (index < last) {
                            index++
                        } else {
                            coroutineScope.launch {
                                val navigateToLogin = { onFinish() }
                                if (interstitialAd != null) {
                                    interstitialAd?.fullScreenContentCallback =
                                        object : FullScreenContentCallback() {
                                            override fun onAdDismissedFullScreenContent() {
                                                interstitialAd = null
                                                onFinish() // ✅ Navigate after close
                                            }

                                            override fun onAdFailedToShowFullScreenContent(error: AdError) {
                                                interstitialAd = null
                                                onFinish()
                                            }
                                        }
                                    interstitialAd?.show(context as Activity)
                                } else {
                                    onFinish()
                                }

                            }
                        }
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = ButtonGreen)
                ) {
                    Text(if (index < last) "Next" else "Finish", color = Color(0xFFD1D5DB))
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            // 🔹 Banner Ad
            BannerAdView(modifier = Modifier.fillMaxWidth().height(50.dp))
        }
    }
}
