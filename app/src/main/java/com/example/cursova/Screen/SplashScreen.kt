package com.example.cursova.Screen

import androidx.compose.animation.core.LinearOutSlowInEasing
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.keyframes
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.colorResource
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavController
import com.example.cursova.R
import kotlinx.coroutines.delay

@Composable
fun SplashScreen(navController: NavController) {




    LaunchedEffect(Unit) {
        delay(3000) // Задержка в 3 секунды
        navController.navigate("first_screen") {
            popUpTo("splash_screen") { inclusive = true }
        }
    }

    val gradient3 = Brush.linearGradient(
        colors = listOf(Color(0xFF5B00FF), Color(0xFF00E0FF))
    )

    // Анимация для точек
    val infiniteTransition = rememberInfiniteTransition()
    val alpha1 by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = keyframes {
                durationMillis = 1200
                0f at 0 with LinearOutSlowInEasing
                1f at 300 with LinearOutSlowInEasing
                0f at 600 with LinearOutSlowInEasing
                0f at 1200 with LinearOutSlowInEasing
            }
        )
    )
    val alpha2 by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = keyframes {
                durationMillis = 1200
                0f at 0 with LinearOutSlowInEasing
                0f at 300 with LinearOutSlowInEasing
                1f at 600 with LinearOutSlowInEasing
                0f at 1200 with LinearOutSlowInEasing
            }
        )
    )
    val alpha3 by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = keyframes {
                durationMillis = 1200
                0f at 0 with LinearOutSlowInEasing
                0f at 600 with LinearOutSlowInEasing
                1f at 900 with LinearOutSlowInEasing
                0f at 1200 with LinearOutSlowInEasing
            }
        )
    )

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(colorResource(id = R.color.фонпервогоэкрана)),
        contentAlignment = Alignment.Center
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            Image(
                painter = painterResource(id = R.drawable.packag),
                contentDescription = "Иконка приложения",
                modifier = Modifier
                    .size(100.dp)
                    .background(gradient3, shape = RoundedCornerShape(7.dp))
            )

            Spacer(modifier = Modifier.height(16.dp))

            Text(
                text = "Учет склада",
                fontSize = 24.sp,
                fontWeight = FontWeight.Bold,
                color = Color.Black,
                textAlign = TextAlign.Center
            )

            Text(
                text = "Спортивный комплекс",
                fontSize = 16.sp,
                color = Color.Black,
                textAlign = TextAlign.Center
            )

            Spacer(modifier = Modifier.height(32.dp))

            // Три точки с анимацией
            Row {
                Box(
                    modifier = Modifier
                        .size(12.dp)
                        .background(Color.Black.copy(alpha = alpha1), shape = RoundedCornerShape(50))
                )
                Spacer(modifier = Modifier.width(8.dp))
                Box(
                    modifier = Modifier
                        .size(12.dp)
                        .background(Color.Black.copy(alpha = alpha2), shape = RoundedCornerShape(50))
                )
                Spacer(modifier = Modifier.width(8.dp))
                Box(
                    modifier = Modifier
                        .size(12.dp)
                        .background(Color.Black.copy(alpha = alpha3), shape = RoundedCornerShape(50))
                )
            }

            Spacer(modifier = Modifier.height(32.dp))

            Text(
                text = "Загрузка приложения...",
                fontSize = 14.sp,
                color = Color.Black,
                textAlign = TextAlign.Center
            )
        }

        // Версия приложения внизу
        Text(
            text = "Версия 1.0.0",
            fontSize = 12.sp,
            color = Color.Black,
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .padding(bottom = 16.dp)
        )
    }
}