//package com.example.snapcook
//
//import android.os.Bundle
//import androidx.activity.ComponentActivity
//import androidx.activity.compose.setContent
//import androidx.compose.foundation.BorderStroke
//import androidx.compose.foundation.Image
//import androidx.compose.foundation.background
//import androidx.compose.foundation.layout.*
//import androidx.compose.material3.*
//import androidx.compose.runtime.Composable
//import androidx.compose.ui.Alignment
//import androidx.compose.ui.Modifier
//import androidx.compose.ui.graphics.Color
//import androidx.compose.ui.res.painterResource
//import androidx.compose.ui.text.SpanStyle
//import androidx.compose.ui.text.buildAnnotatedString
//import androidx.compose.ui.text.font.FontWeight
//import androidx.compose.ui.text.withStyle
//import androidx.compose.ui.tooling.preview.Preview
//import androidx.compose.ui.unit.dp
//import androidx.compose.ui.unit.sp
//import androidx.navigation.NavController
//import androidx.navigation.compose.NavHost
//import androidx.navigation.compose.composable
//import androidx.navigation.compose.rememberNavController
//import com.example.snapcook.ui.theme.SnapcookTheme
//
//class MainActivity : ComponentActivity() {
//    override fun onCreate(savedInstanceState: Bundle?) {
//        super.onCreate(savedInstanceState)
//        setContent {
//            SnapcookTheme {
//                SnapcookAppNavigation()
//            }
//        }
//    }
//}
//
//@Composable
//fun SnapcookAppNavigation() {
//    val navController = rememberNavController()
//
//    // NavHost mengatur perpindahan layar
//    NavHost(navController = navController, startDestination = "welcome") {
//
//        composable("welcome") {
//            WelcomeScreen(navController = navController)
//        }
//
//        composable("sign_in") {
//            SignInScreen(navController = navController)
//        }
//
//        composable("register") {
//            RegisterScreen(navController = navController)
//        }
//
//        composable("home") {
//            HomeScreen(navController = navController)
//        }
//
//        composable("profile") {
//            ProfileScreen(navController = navController)
//        }
//
//        composable("recipe_list") {
//            RecipeListScreen(navController = navController, autoFocusSearch = false)
//        }
//
//        composable("saved_recipes") {
//            SavedRecipesScreen(navController = navController)
//        }
//    }
//}
//
//@Composable
//fun WelcomeScreen(navController: NavController, modifier: Modifier = Modifier) {
//    // Definisi Warna
//    val deepRed = Color(0xFF8B0000)
//    val snapOrange = Color(0xFFF57C00)
//    val cookGreen = Color(0xFF388E3C)
//    val buttonStrokeColor = Color.White // Outline putih agar terlihat
//    val taglineColor = Color(0xFFE0E0E0) // Abu-abu terang
//
//    Box(
//        modifier = modifier
//            .fillMaxSize()
//            .background(deepRed), // Background merah
//        contentAlignment = Alignment.Center
//    ) {
//        Column(
//            horizontalAlignment = Alignment.CenterHorizontally
//        ) {
//            Image(
//                painter = painterResource(id = R.drawable.snapcook_logo),
//                contentDescription = "Snapcook Logo",
//                modifier = Modifier
//                    .fillMaxWidth(0.75f)
//                    .aspectRatio(1f)
//            )
//            Spacer(modifier = Modifier.height(16.dp))
//            Text(
//                text = buildAnnotatedString {
//                    withStyle(style = SpanStyle(color = snapOrange)) { append("Snap") }
//                    withStyle(style = SpanStyle(color = cookGreen)) { append("cook") }
//                },
//                fontSize = 54.sp,
//                fontWeight = FontWeight.Bold
//            )
//            Spacer(modifier = Modifier.height(8.dp))
//            Text(
//                text = "Smart Food & Calorie Tracker",
//                color = taglineColor,
//                fontSize = 16.sp
//            )
//            Spacer(modifier = Modifier.height(48.dp))
//
//            Column(
//                horizontalAlignment = Alignment.CenterHorizontally
//            ) {
//                // Tombol Sign In
//                OutlinedButton(
//                    onClick = { navController.navigate("sign_in") },
//                    modifier = Modifier.width(180.dp),
//                    border = BorderStroke(1.dp, buttonStrokeColor),
//                    colors = ButtonDefaults.outlinedButtonColors(
//                        contentColor = buttonStrokeColor
//                    )
//                ) {
//                    Text("Sign in", color = Color.White)
//                }
//
//                Spacer(modifier = Modifier.height(16.dp))
//
//                // Tombol Register
//                OutlinedButton(
//                    onClick = { navController.navigate("register") },
//                    modifier = Modifier.width(180.dp),
//                    border = BorderStroke(1.dp, buttonStrokeColor),
//                    colors = ButtonDefaults.outlinedButtonColors(
//                        contentColor = buttonStrokeColor
//                    )
//                ) {
//                    Text("Register", color = Color.White)
//                }
//
//                Spacer(modifier = Modifier.height(16.dp))
//
//                OutlinedButton(
//                    onClick = { navController.navigate("home") }, // Langsung ke Home
//                    modifier = Modifier.width(180.dp),
//                    border = BorderStroke(1.dp, buttonStrokeColor),
//                    colors = ButtonDefaults.outlinedButtonColors(
//                        contentColor = buttonStrokeColor
//                    )
//                ) {
//                    Text("Guest Mode", color = Color.White)
//                }
//            }
//        }
//    }
//}
//
//@Preview(showBackground = true)
//@Composable
//fun WelcomeScreenPreview() {
//    SnapcookTheme {
//        WelcomeScreen(navController = rememberNavController())
//    }
//}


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
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.example.snapcook.ui.theme.SnapcookTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            SnapcookTheme {
                SnapcookAppNavigation()
            }
        }
    }
}

@Composable
fun SnapcookAppNavigation() {
    val navController = rememberNavController()

    // NavHost mengatur perpindahan layar
    NavHost(navController = navController, startDestination = "welcome") {

        composable("welcome") {
            WelcomeScreen(navController = navController)
        }

        composable("sign_in") {
            SignInScreen(navController = navController)
        }

        composable("register") {
            RegisterScreen(navController = navController)
        }

        composable("home") {
            HomeScreen(navController = navController)
        }

        composable("profile") {
            ProfileScreen(navController = navController)
        }

        composable("history") {
            HistoryScreen(navController = navController)
        }

        // --- UPDATE PENTING: Route Recipe List untuk Search ---
        // Diubah agar bisa menerima parameter ?autoFocus=true
        composable(
            route = "recipe_list?autoFocus={autoFocus}",
            arguments = listOf(
                navArgument("autoFocus") {
                    type = NavType.BoolType
                    defaultValue = false // Defaultnya false (tidak langsung buka keyboard)
                }
            )
        ) { backStackEntry ->
            val autoFocus = backStackEntry.arguments?.getBoolean("autoFocus") ?: false
            RecipeListScreen(navController = navController, autoFocusSearch = autoFocus)
        }

        // Route Detail Resep
        composable(
            route = "recipe_detail/{recipeId}",
            arguments = listOf(navArgument("recipeId") { type = NavType.StringType })
        ) { backStackEntry ->
            val recipeId = backStackEntry.arguments?.getString("recipeId")
            if (recipeId != null) {
                RecipeDetailScreen(navController = navController, recipeId = recipeId)
            }
        }

        composable("saved_recipes") {
            SavedRecipesScreen(navController = navController)
        }
    }
}

@Composable
fun WelcomeScreen(navController: NavController, modifier: Modifier = Modifier) {
    // Definisi Warna
    val deepRed = Color(0xFF8B0000)
    val snapOrange = Color(0xFFF57C00)
    val cookGreen = Color(0xFF388E3C)
    val buttonStrokeColor = Color.White // Outline putih agar terlihat
    val taglineColor = Color(0xFFE0E0E0) // Abu-abu terang

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(deepRed), // Background merah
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

            Column(
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                // Tombol Sign In
                OutlinedButton(
                    onClick = { navController.navigate("sign_in") },
                    modifier = Modifier.width(180.dp),
                    border = BorderStroke(1.dp, buttonStrokeColor),
                    colors = ButtonDefaults.outlinedButtonColors(
                        contentColor = buttonStrokeColor
                    )
                ) {
                    Text("Sign in", color = Color.White)
                }

                Spacer(modifier = Modifier.height(16.dp))

                // Tombol Register
                OutlinedButton(
                    onClick = { navController.navigate("register") },
                    modifier = Modifier.width(180.dp),
                    border = BorderStroke(1.dp, buttonStrokeColor),
                    colors = ButtonDefaults.outlinedButtonColors(
                        contentColor = buttonStrokeColor
                    )
                ) {
                    Text("Register", color = Color.White)
                }

                Spacer(modifier = Modifier.height(16.dp))

                OutlinedButton(
                    onClick = { navController.navigate("home") }, // Langsung ke Home
                    modifier = Modifier.width(180.dp),
                    border = BorderStroke(1.dp, buttonStrokeColor),
                    colors = ButtonDefaults.outlinedButtonColors(
                        contentColor = buttonStrokeColor
                    )
                ) {
                    Text("Guest Mode", color = Color.White)
                }
            }
        }
    }
}

@Preview(showBackground = true)
@Composable
fun WelcomeScreenPreview() {
    SnapcookTheme {
        WelcomeScreen(navController = rememberNavController())
    }
}