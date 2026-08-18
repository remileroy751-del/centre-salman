package com.salmanalfarissy.centre.ui.screens

import androidx.compose.animation.core.*
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.salmanalfarissy.centre.R
import com.salmanalfarissy.centre.ui.theme.Cream
import com.salmanalfarissy.centre.ui.theme.DeepGreenDark
import com.salmanalfarissy.centre.ui.theme.Gold
import kotlinx.coroutines.delay

private const val DUREE_SPLASH_MS = 5000L

@Composable
fun SplashScreen(onTermine: () -> Unit) {
    val scaleAnim = remember { Animatable(0.7f) }
    val fondAlpha = remember { Animatable(0f) }

    LaunchedEffect(Unit) {
        fondAlpha.animateTo(1f, animationSpec = tween(durationMillis = 900))
    }

    LaunchedEffect(Unit) {
        scaleAnim.animateTo(
            targetValue = 1f,
            animationSpec = tween(durationMillis = 700, easing = FastOutSlowInEasing)
        )
        delay(DUREE_SPLASH_MS - 700)
        onTermine()
    }

    Box(modifier = Modifier.fillMaxSize()) {

        // Image de fond (mosquée) floutée, en arrière-plan
        Image(
            painter = painterResource(id = R.drawable.splash_background),
            contentDescription = null,
            modifier = Modifier
                .fillMaxSize()
                .alpha(fondAlpha.value),
            contentScale = ContentScale.Crop
        )

        // Voile de couleur (dégradé) pour renforcer l'identité de marque et la lisibilité
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    Brush.verticalGradient(
                        colors = listOf(
                            DeepGreenDark.copy(alpha = 0.55f),
                            DeepGreenDark.copy(alpha = 0.72f),
                            DeepGreenDark.copy(alpha = 0.88f)
                        )
                    )
                )
        )

        // Contenu au premier plan : logo + nom + slogan + indicateur de chargement
        Column(
            modifier = Modifier.fillMaxSize().padding(24.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            Box(
                modifier = Modifier
                    .clip(RoundedCornerShape(28.dp))
                    .background(Cream)
                    .padding(18.dp)
            ) {
                Image(
                    painter = painterResource(id = R.drawable.logo),
                    contentDescription = "Logo Centre Salman Al Farissy",
                    modifier = Modifier
                        .size(190.dp)
                        .scale(scaleAnim.value),
                    contentScale = ContentScale.Fit
                )
            }

            Spacer(modifier = Modifier.height(28.dp))
            Text(
                text = "Centre Salman Al Farissy",
                fontSize = 23.sp,
                fontWeight = FontWeight.Bold,
                color = Cream
            )
            Spacer(modifier = Modifier.height(6.dp))
            Text(
                text = "Savoir  •  Discipline  •  Succès",
                fontSize = 14.sp,
                fontStyle = FontStyle.Italic,
                color = Gold
            )
            Spacer(modifier = Modifier.height(40.dp))
            LinearProgressIndicator(
                modifier = Modifier
                    .width(140.dp)
                    .height(3.dp),
                color = Gold,
                trackColor = Cream.copy(alpha = 0.25f)
            )
        }
    }
}

