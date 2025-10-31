package com.example.snapcook

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.example.snapcook.ui.theme.SnapcookTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            SnapcookTheme {
                // Kita panggil Navigasi utama aplikasi
                SnapcookAppNavigation()
            }
        }
    }
}

// ---------------------------------------------------
// NAVIGASI UTAMA (Mesin Pindah Layar)
// ---------------------------------------------------

@Composable
fun SnapcookAppNavigation() {
    // 1. Buat NavController
    val navController = rememberNavController()

    // 2. Buat NavHost (Daftar semua layar)
    NavHost(navController = navController, startDestination = "welcome") {

        // Layar Welcome
        composable("welcome") {
            WelcomeScreen(navController = navController)
        }

        // Layar Sign In (Sekarang memanggil dari file lain)
        composable("sign_in") {
            SignInScreen(navController = navController)
        }

        // Layar Register (Sekarang memanggil dari file lain)
        composable("register") {
            RegisterScreen(navController = navController)
        }
    }
}


// ---------------------------------------------------
// 1. WELCOME SCREEN
// ---------------------------------------------------

@Composable
fun WelcomeScreen(navController: NavController, modifier: Modifier = Modifier) {
    // (Definisi warna...)
    val lightBlue = Color(0xFF80DEEA)
    val lightGreen = Color(0xFFA5D6A7)
    val snapOrange = Color(0xFFF57C00)
    val cookGreen = Color(0xFF388E3C)
    val buttonStrokeColor = Color(0xFF4E342E)
    val taglineColor = Color(0xFFF0F4C3)

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(
                Brush.verticalGradient(
                    colors = listOf(lightBlue, lightGreen)
                )
            ),
        contentAlignment = Alignment.Center
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally
        ) {

            Image(
                painter = painterResource(id = R.drawable.snapcook_logo),
                contentDescription = "Snapcook Logo",
                modifier = Modifier
                    .fillMaxWidth(0.75f)
                    .aspectRatio(1f)
            )
            Spacer(modifier = Modifier.height(16.dp))
            Text(
                text = buildAnnotatedString {
                    withStyle(style = SpanStyle(color = snapOrange)) { append("Snap") }
                    withStyle(style = SpanStyle(color = cookGreen)) { append("cook") }
                },
                fontSize = 54.sp,
                fontWeight = FontWeight.Bold
            )
            Spacer(modifier = Modifier.height(8.dp))
            Text(
                text = "Smart Food & Calorie Tracker",
                color = taglineColor,
                fontSize = 16.sp
            )
            Spacer(modifier = Modifier.height(48.dp))

            // Column untuk tombol (Sign in di atas)
            Column(
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                // Tombol Sign In (di atas)
                OutlinedButton(
                    onClick = { navController.navigate("sign_in") },
                    modifier = Modifier.width(180.dp),
                    border = BorderStroke(1.dp, buttonStrokeColor),
                    colors = ButtonDefaults.outlinedButtonColors(
                        contentColor = buttonStrokeColor
                    )
                ) {
                    Text("Sign in")
                }

                Spacer(modifier = Modifier.height(16.dp))

                // Tombol Register (di bawah)
                OutlinedButton(
                    onClick = { navController.navigate("register") },
                    modifier = Modifier.width(180.dp),
                    border = BorderStroke(1.dp, buttonStrokeColor),
                    colors = ButtonDefaults.outlinedButtonColors(
                        contentColor = buttonStrokeColor
                    )
                ) {
                    Text("Register")
                }
            }
        }
    }
}

// ---------------------------------------------------
// PREVIEW (Hanya untuk WelcomeScreen)
// ---------------------------------------------------

@Preview(showBackground = true)
@Composable
fun WelcomeScreenPreview() {
    SnapcookTheme {
        WelcomeScreen(navController = rememberNavController())
    }
}