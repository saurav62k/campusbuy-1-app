package com.example.campusbuy

import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Email
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Person
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import androidx.navigation3.runtime.NavKey
import androidx.navigation3.runtime.entryProvider
import androidx.navigation3.runtime.rememberNavBackStack
import androidx.navigation3.ui.NavDisplay
import com.example.campusbuy.ui.SplashScreen
import com.example.campusbuy.ui.ChatScreen
import com.example.campusbuy.ui.HomeScreen
import com.example.campusbuy.ui.InboxScreen
import com.example.campusbuy.ui.LoginScreen
import com.example.campusbuy.ui.ProductDetailsScreen
import com.example.campusbuy.ui.ProfileScreen
import com.example.campusbuy.ui.SellScreen

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MainNavigation() {
    val startDestination = Splash
    val backStack = rememberNavBackStack(startDestination)

    val currentKey = backStack.lastOrNull()
    val showBottomBar = currentKey is Home || currentKey is Sell || currentKey is Inbox || currentKey is Profile

    // Safe tab switching helper to prevent backstack leaks
    val navigateToTab: (NavKey) -> Unit = remember(backStack) {
        { tabKey ->
            while (backStack.isNotEmpty()) {
                val last = backStack.lastOrNull()
                if (last == Login) {
                    backStack.removeLastOrNull()
                    break
                }
                if (last == Home || last == Sell || last == Inbox || last == Profile) {
                    if (last == tabKey) break
                    backStack.removeLastOrNull()
                } else {
                    backStack.removeLastOrNull() // Pop details
                }
            }
            if (backStack.lastOrNull() != tabKey) {
                backStack.add(tabKey)
            }
        }
    }

    Scaffold(
        bottomBar = {
            if (showBottomBar) {
                NavigationBar(
                    containerColor = Color.White,
                    tonalElevation = 8.dp
                ) {
                    NavigationBarItem(
                        selected = currentKey is Home,
                        onClick = { navigateToTab(Home) },
                        icon = { Icon(Icons.Default.Home, contentDescription = "Home") },
                        label = { Text("Home") },
                        colors = NavigationBarItemDefaults.colors(
                            selectedIconColor = Color.Black,
                            selectedTextColor = Color.Black,
                            unselectedIconColor = Color(0xFF4B5563),
                            unselectedTextColor = Color(0xFF4B5563),
                            indicatorColor = Color(0xFFEEF2F6)
                        )
                    )
                    NavigationBarItem(
                        selected = currentKey is Sell,
                        onClick = { navigateToTab(Sell) },
                        icon = { Icon(Icons.Default.Add, contentDescription = "Sell") },
                        label = { Text("Sell") },
                        colors = NavigationBarItemDefaults.colors(
                            selectedIconColor = Color.Black,
                            selectedTextColor = Color.Black,
                            unselectedIconColor = Color(0xFF4B5563),
                            unselectedTextColor = Color(0xFF4B5563),
                            indicatorColor = Color(0xFFEEF2F6)
                        )
                    )
                    NavigationBarItem(
                        selected = currentKey is Inbox,
                        onClick = { navigateToTab(Inbox) },
                        icon = { Icon(Icons.Default.Email, contentDescription = "Chats") },
                        label = { Text("Chats") },
                        colors = NavigationBarItemDefaults.colors(
                            selectedIconColor = Color.Black,
                            selectedTextColor = Color.Black,
                            unselectedIconColor = Color(0xFF4B5563),
                            unselectedTextColor = Color(0xFF4B5563),
                            indicatorColor = Color(0xFFEEF2F6)
                        )
                    )
                    NavigationBarItem(
                        selected = currentKey is Profile,
                        onClick = { navigateToTab(Profile) },
                        icon = { Icon(Icons.Default.Person, contentDescription = "Profile") },
                        label = { Text("Profile") },
                        colors = NavigationBarItemDefaults.colors(
                            selectedIconColor = Color.Black,
                            selectedTextColor = Color.Black,
                            unselectedIconColor = Color(0xFF4B5563),
                            unselectedTextColor = Color(0xFF4B5563),
                            indicatorColor = Color(0xFFEEF2F6)
                        )
                    )
                }
            }
        }
    ) { innerPadding ->
        NavDisplay(
            backStack = backStack,
            onBack = { backStack.removeLastOrNull() },
            modifier = Modifier.padding(innerPadding),
            entryProvider = entryProvider {
                entry<Splash> {
                    SplashScreen(onSplashComplete = { isLoggedIn ->
                        backStack.removeLastOrNull()
                        if (isLoggedIn) {
                            backStack.add(Home)
                        } else {
                            backStack.add(Login)
                        }
                    })
                }
                entry<Login> {
                    LoginScreen(onLoginSuccess = {
                        while (backStack.isNotEmpty()) backStack.removeLastOrNull()
                        backStack.add(Home)
                    })
                }
                entry<Home> {
                    HomeScreen(onProductClick = { id ->
                        backStack.add(ProductDetails(id))
                    })
                }
                entry<ProductDetails> { key ->
                    ProductDetailsScreen(
                        productId = key.productId,
                        onBackClick = { backStack.removeLastOrNull() },
                        onChatClick = { prodId, sellerId, sellerName ->
                            backStack.add(Chat(prodId, sellerId, sellerName))
                        },
                        onDeleteSuccess = {
                            backStack.removeLastOrNull()
                        }
                    )
                }
                entry<Sell> {
                    SellScreen(onSellSuccess = {
                        while (backStack.isNotEmpty()) backStack.removeLastOrNull()
                        backStack.add(Home)
                    })
                }
                entry<Chat> { key ->
                    ChatScreen(
                        productId = key.productId,
                        otherUserId = key.otherUserId,
                        otherUserName = key.otherUserName,
                        onBackClick = { backStack.removeLastOrNull() }
                    )
                }
                entry<Inbox> {
                    InboxScreen(onRoomClick = { prodId, otherId, otherName ->
                        backStack.add(Chat(prodId, otherId, otherName))
                    })
                }
                entry<Profile> {
                    ProfileScreen(onLogoutClick = {
                        while (backStack.isNotEmpty()) backStack.removeLastOrNull()
                        backStack.add(Login)
                    })
                }
            }
        )
    }
}
