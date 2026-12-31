package com.example.campusbuy.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ExitToApp
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.campusbuy.data.FirebaseManager
import com.example.campusbuy.data.Order
import com.example.campusbuy.data.Product

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ProfileScreen(
    onLogoutClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val user = remember { FirebaseManager.currentUser }

    var selectedTab by remember { mutableStateOf(0) } // 0 = Purchases, 1 = Sales/Listings

    var purchases by remember { mutableStateOf<List<Order>>(emptyList()) }
    var sales by remember { mutableStateOf<List<Order>>(emptyList()) }
    var myListings by remember { mutableStateOf<List<Product>>(emptyList()) }

    var isLoading by remember { mutableStateOf(true) }
    var errorMessage by remember { mutableStateOf<String?>(null) }

    LaunchedEffect(selectedTab) {
        isLoading = true
        errorMessage = null
        if (selectedTab == 0) {
            FirebaseManager.getMyPurchases(
                { list ->
                    purchases = list
                    isLoading = false
                },
                { error ->
                    errorMessage = error
                    isLoading = false
                }
            )
        } else {
            FirebaseManager.getMySales(
                { salesList ->
                    sales = salesList
                    FirebaseManager.getMyListings(
                        { listingsList ->
                            myListings = listingsList
                            isLoading = false
                        },
                        { error ->
                            errorMessage = error
                            isLoading = false
                        }
                    )
                },
                { error ->
                    errorMessage = error
                    isLoading = false
                }
            )
        }
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(Color(0xFFF9FAFB))
    ) {
        // Top Profile Banner
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .background(Color(0xFF0066FF))
                .padding(24.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Text(
                        text = user?.name ?: "User Profile",
                        color = Color.White,
                        fontSize = 22.sp,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = "${user?.role}: ${user?.userId}",
                        color = Color.White,
                        fontSize = 14.sp
                    )
                    Text(
                        text = user?.email ?: "",
                        color = Color(0xFFE0E7FF),
                        fontSize = 12.sp
                    )
                }

                IconButton(
                    onClick = {
                        FirebaseManager.logout()
                        onLogoutClick()
                    },
                    modifier = Modifier.background(Color.White.copy(alpha = 0.2f), RoundedCornerShape(24.dp))
                ) {
                    Icon(Icons.Default.ExitToApp, contentDescription = "Log Out", tint = Color.White)
                }
            }
        }

        // Tabs
        TabRow(
            selectedTabIndex = selectedTab,
            containerColor = Color.White,
            contentColor = Color(0xFF0066FF)
        ) {
            Tab(
                selected = selectedTab == 0,
                onClick = { selectedTab = 0 },
                text = { Text("Purchases", fontWeight = FontWeight.Bold) }
            )
            Tab(
                selected = selectedTab == 1,
                onClick = { selectedTab = 1 },
                text = { Text("Listings & Sales", fontWeight = FontWeight.Bold) }
            )
        }

        if (isLoading) {
            Box(modifier = Modifier.fillMaxSize().weight(1f), contentAlignment = Alignment.Center) {
                CircularProgressIndicator(color = Color(0xFF0066FF))
            }
        } else if (errorMessage != null) {
            Box(modifier = Modifier.fillMaxSize().weight(1f).padding(16.dp), contentAlignment = Alignment.Center) {
                Text(errorMessage!!, color = MaterialTheme.colorScheme.error)
            }
        } else {
            LazyColumn(
                modifier = Modifier
                    .fillMaxSize()
                    .weight(1f)
                    .padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                if (selectedTab == 0) {
                    if (purchases.isEmpty()) {
                        item {
                            Box(modifier = Modifier.fillMaxWidth().padding(32.dp), contentAlignment = Alignment.Center) {
                                Text("You haven't bought anything yet.", color = Color(0xFF4B5563))
                            }
                        }
                    } else {
                        items(purchases) { order ->
                            OrderHistoryCard(order = order, isSellerView = false)
                        }
                    }
                } else {
                    if (myListings.isEmpty() && sales.isEmpty()) {
                        item {
                            Box(modifier = Modifier.fillMaxWidth().padding(32.dp), contentAlignment = Alignment.Center) {
                                Text("You haven't listed any items.", color = Color(0xFF4B5563))
                            }
                        }
                    } else {
                        item {
                            Text("Active/Pending Listings", fontWeight = FontWeight.Bold, fontSize = 14.sp, color = Color(0xFF4B5563), modifier = Modifier.padding(bottom = 6.dp))
                        }
                        
                        items(myListings) { prod ->
                            Card(
                                modifier = Modifier.fillMaxWidth(),
                                shape = RoundedCornerShape(12.dp),
                                colors = CardDefaults.cardColors(containerColor = Color.White),
                                elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
                            ) {
                                Column(modifier = Modifier.padding(16.dp)) {
                                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                                        Column(modifier = Modifier.weight(1f)) {
                                            Text(prod.title, fontWeight = FontWeight.Bold, fontSize = 15.sp)
                                            Text(prod.category, fontSize = 12.sp, color = Color(0xFF4B5563))
                                        }
                                        
                                        Row(verticalAlignment = Alignment.CenterVertically) {
                                            Text("₹${prod.price.toInt()}", fontWeight = FontWeight.Bold, color = Color(0xFF0066FF), fontSize = 15.sp)
                                            Spacer(modifier = Modifier.width(12.dp))
                                            
                                            val badgeColor = when (prod.status) {
                                                "AVAILABLE" -> Color(0xFFD1FAE5)
                                                "PENDING" -> Color(0xFFFEF3C7)
                                                else -> Color(0xFFF3F4F6)
                                            }
                                            val textCol = when (prod.status) {
                                                "AVAILABLE" -> Color(0xFF065F46)
                                                "PENDING" -> Color(0xFF92400E)
                                                else -> Color.Gray
                                            }
                                            Box(
                                                modifier = Modifier
                                                    .background(badgeColor, RoundedCornerShape(6.dp))
                                                    .padding(horizontal = 8.dp, vertical = 4.dp)
                                            ) {
                                                Text(prod.status, color = textCol, fontSize = 10.sp, fontWeight = FontWeight.Bold)
                                            }
                                        }
                                    }
                                    
                                    if (prod.status == "AVAILABLE") {
                                        Spacer(modifier = Modifier.height(12.dp))
                                        Button(
                                            onClick = {
                                                FirebaseManager.markProductAsSold(
                                                    prod.id,
                                                    {
                                                        FirebaseManager.getMyListings(
                                                            { listingsList ->
                                                                myListings = listingsList
                                                            },
                                                            { error ->
                                                                errorMessage = error
                                                            }
                                                        )
                                                    },
                                                    { error ->
                                                        errorMessage = error
                                                    }
                                                )
                                            },
                                            modifier = Modifier.fillMaxWidth().height(36.dp),
                                            colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF10B981)),
                                            shape = RoundedCornerShape(8.dp),
                                            contentPadding = PaddingValues(0.dp)
                                        ) {
                                            Text("Mark as Sold", fontSize = 12.sp, fontWeight = FontWeight.Bold)
                                        }
                                    }
                                }
                            }
                        }

                        if (sales.isNotEmpty()) {
                            item {
                                Spacer(modifier = Modifier.height(16.dp))
                                Text("Sold Items History", fontWeight = FontWeight.Bold, fontSize = 14.sp, color = Color(0xFF4B5563), modifier = Modifier.padding(bottom = 6.dp))
                            }
                            items(sales) { order ->
                                OrderHistoryCard(order = order, isSellerView = true)
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun OrderHistoryCard(order: Order, isSellerView: Boolean) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(12.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                Text(order.product.title, fontWeight = FontWeight.Bold, fontSize = 16.sp)
                Text("₹${order.price.toInt()}", fontWeight = FontWeight.Bold, color = Color(0xFF0066FF), fontSize = 16.sp)
            }
            
            Spacer(modifier = Modifier.height(4.dp))
            
            Text(
                text = if (isSellerView) "Buyer: ${order.buyer.name} (${order.buyer.role})" else "Seller: ${order.seller.name} (${order.seller.role})",
                fontSize = 12.sp,
                color = Color(0xFF4B5563)
            )

            Spacer(modifier = Modifier.height(8.dp))
            Divider(color = Color(0xFFF3F4F6))
            Spacer(modifier = Modifier.height(8.dp))

            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                Column {
                    Text("Payment: ${order.paymentMethod}", fontSize = 11.sp, color = Color.DarkGray)
                    Text("TXN ID: ${order.transactionId ?: "POD-PENDING"}", fontSize = 11.sp, color = Color(0xFF9CA3AF))
                }

                Box(
                    modifier = Modifier
                        .background(Color(0xFFD1FAE5), RoundedCornerShape(6.dp))
                        .padding(horizontal = 8.dp, vertical = 4.dp)
                ) {
                    Text("SUCCESS", color = Color(0xFF065F46), fontSize = 10.sp, fontWeight = FontWeight.Bold)
                }
            }
        }
    }
}
