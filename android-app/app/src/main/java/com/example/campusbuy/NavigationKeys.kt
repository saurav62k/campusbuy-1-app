package com.example.campusbuy

import androidx.navigation3.runtime.NavKey
import kotlinx.serialization.Serializable

@Serializable data object Splash : NavKey
@Serializable data object Login : NavKey
@Serializable data object Home : NavKey
@Serializable data class ProductDetails(val productId: String) : NavKey
@Serializable data object Sell : NavKey
@Serializable data class Chat(val productId: String, val otherUserId: String, val otherUserName: String) : NavKey
@Serializable data object Inbox : NavKey
@Serializable data object Profile : NavKey
