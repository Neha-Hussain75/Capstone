package com.example.sociallearningapp.onboarding

import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.*
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.graphics.Color
import com.example.sociallearningapp.ui.theme.AppText
import com.example.sociallearningapp.ui.theme.DeepGreen
import com.example.sociallearningapp.ui.theme.SoftGreen
import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily
import com.example.sociallearningapp.R

data class OnboardingPage(
    val title: String,
    val description: String,
    val imageRes: Int,
    val color: Color = AppText
)

@Composable
fun OnboardingPager(
    pages: List<OnboardingPage>,
    pageIndex: Int
) {
    val page = pages.getOrNull(pageIndex) ?: return
    val Lato = FontFamily(
        Font(R.font.lato_black )     // Bold
    )
val sans          = FontFamily(
        Font(R.font.sourcesans3_regular)   // Bold
    )
    val roboto    = FontFamily(
        Font(R.font.roboto_bold),

    )
    Surface(
        modifier = Modifier.fillMaxSize(),
        color = DeepGreen
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 24.dp),
            verticalArrangement = Arrangement.Top,
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Spacer(modifier = Modifier.height(12.dp))

            // 🔹 Image
            Image(
                painter = painterResource(id = page.imageRes),
                contentDescription = null,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(320.dp)
                    .padding(vertical = 8.dp)
            )

            Spacer(modifier = Modifier.height(32.dp))

            // 🔹 Title
            Text(
                text = page.title,
                fontSize =34.sp,
                fontWeight = FontWeight.Bold,
                color =Color(0xFFD1D5DB),
                fontFamily = roboto,
                textAlign = TextAlign.Center , lineHeight = 40.sp          )

            Spacer(modifier = Modifier.height(8.dp))

            // 🔹 Description
            Text(
                text = page.description,
                fontSize = 14.sp,
                lineHeight = 22.sp,
                fontFamily = sans         ,  modifier = Modifier.padding(horizontal = 16.dp),
                textAlign = TextAlign.Center,
                color = Color(0xFFD1D5DB)//✅ Description text black
            )
        }
    }
}
