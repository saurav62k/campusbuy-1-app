package com.example.campusbuy.ui

import android.graphics.BitmapFactory
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.campusbuy.data.FirebaseManager
import com.example.campusbuy.data.Product

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HomeScreen(
    onProductClick: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    var allProducts by remember { mutableStateOf<List<Product>>(emptyList()) }
    var searchVal by remember { mutableStateOf("") }
    var selectedCategory by remember { mutableStateOf("All") }
    var isLoading by remember { mutableStateOf(false) }
    var errorMessage by remember { mutableStateOf<String?>(null) }

    val products = remember(allProducts, searchVal) {
        if (searchVal.isBlank()) {
            allProducts
        } else {
            allProducts.filter {
                it.title.contains(searchVal, ignoreCase = true) ||
                it.description.contains(searchVal, ignoreCase = true)
            }
        }
    }

    val categories = listOf("All", "Books", "Electronics", "Stationary", "Vehicles", "Household Items", "Clothing", "Others")

    // Fetch products
    fun loadProducts() {
        isLoading = true
        errorMessage = null
        val catParam = if (selectedCategory == "All") null else selectedCategory
        FirebaseManager.getProducts(
            catParam,
            { list ->
                allProducts = list
                isLoading = false
            },
            { error ->
                errorMessage = error
                isLoading = false
            }
        )
    }

    LaunchedEffect(selectedCategory) {
        loadProducts()
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(Color(0xFFF9FAFB))
    ) {
        // Search Header
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .background(Color(0xFF0066FF))
                .padding(horizontal = 16.dp, vertical = 20.dp)
        ) {
            Column {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "Welcome, ${FirebaseManager.currentUser?.name ?: "Student"}",
                        color = Color(0xFFE0E7FF),
                        fontSize = 14.sp,
                        modifier = Modifier.weight(1f)
                    )
                    
                    val userAddress = FirebaseManager.currentUser?.address
                    if (!userAddress.isNullOrEmpty()) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier
                                .background(Color.White.copy(alpha = 0.15f), RoundedCornerShape(8.dp))
                                .padding(horizontal = 8.dp, vertical = 4.dp)
                        ) {
                            Text(
                                  text = userAddress,
                                  color = Color.White,
                                  fontSize = 10.sp,
                                  fontWeight = FontWeight.Bold
                            )
                        }
                    }
                }
                Text(
                    text = "Find College Essentials",
                    color = Color.White,
                    fontSize = 22.sp,
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier.padding(vertical = 8.dp)
                )

                OutlinedTextField(
                    value = searchVal,
                    onValueChange = { searchVal = it },
                    placeholder = { Text("Search books, cycles, lab gear...", color = Color(0xFF9CA3AF)) },
                    leadingIcon = { Icon(Icons.Default.Search, contentDescription = "Search", tint = Color.Gray) },
                    trailingIcon = {
                        if (searchVal.isNotEmpty()) {
                            IconButton(onClick = { searchVal = "" }) {
                                Text("Clear", color = Color(0xFF4B5563), fontSize = 12.sp)
                            }
                        }
                    },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(56.dp),
                    shape = RoundedCornerShape(12.dp),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedContainerColor = Color.White,
                        unfocusedContainerColor = Color.White,
                        focusedBorderColor = Color.Transparent,
                        unfocusedBorderColor = Color.Transparent,
                        focusedTextColor = Color.Black,
                        unfocusedTextColor = Color.Black
                    ),
                    singleLine = true
                )
            }
        }

        // Category Chips
        LazyRow(
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = 12.dp, horizontal = 16.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            items(categories) { category ->
                val isSelected = category == selectedCategory
                FilterChip(
                    selected = isSelected,
                    onClick = { selectedCategory = category },
                    label = { Text(category) },
                    colors = FilterChipDefaults.filterChipColors(
                        selectedContainerColor = Color(0xFF374151),
                        selectedLabelColor = Color.White,
                        containerColor = Color.White,
                        labelColor = Color(0xFF4B5563)
                    ),
                    border = FilterChipDefaults.filterChipBorder(
                        enabled = true,
                        selected = isSelected,
                        selectedBorderColor = Color(0xFF374151),
                        borderColor = Color(0xFF4B5563),
                        selectedBorderWidth = 1.dp,
                        borderWidth = 1.dp
                    )
                )
            }
        }

        // Error message
        errorMessage?.let {
            Column(
                modifier = Modifier.fillMaxWidth().padding(16.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Text(it, color = MaterialTheme.colorScheme.error)
                Spacer(modifier = Modifier.height(8.dp))
                TextButton(onClick = { loadProducts() }) {
                    Text("Retry", color = Color(0xFF0066FF), fontWeight = FontWeight.Bold)
                }
            }
        }

        // Products List
        if (isLoading) {
            Box(modifier = Modifier.fillMaxSize().weight(1f), contentAlignment = Alignment.Center) {
                CircularProgressIndicator(color = Color(0xFF0066FF))
            }
        } else if (products.isEmpty()) {
            Box(modifier = Modifier.fillMaxSize().weight(1f), contentAlignment = Alignment.Center) {
                Text("No items found. Be the first to list!", color = Color(0xFF4B5563), fontSize = 16.sp)
            }
        } else {
            LazyVerticalGrid(
                columns = GridCells.Fixed(2),
                modifier = Modifier
                    .fillMaxSize()
                    .weight(1f)
                    .padding(horizontal = 8.dp),
                contentPadding = PaddingValues(bottom = 16.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                items(products) { product ->
                    ProductCard(product = product, onClick = { onProductClick(product.id) })
                }
            }
        }
    }
}

@Composable
fun ProductCard(product: Product, onClick: () -> Unit) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clickable { onClick() },
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Column(modifier = Modifier.fillMaxWidth()) {
            // Image Box
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(140.dp)
                    .background(Color(0xFFE5E7EB))
            ) {
                val imageBitmap = remember(product.imageBase64) {
                    if (!product.imageBase64.isNullOrEmpty()) {
                        try {
                            val decoded = android.util.Base64.decode(product.imageBase64, android.util.Base64.DEFAULT)
                            BitmapFactory.decodeByteArray(decoded, 0, decoded.size)?.asImageBitmap()
                        } catch (e: Exception) {
                            null
                        }
                    } else {
                        null
                    }
                }

                if (imageBitmap != null) {
                    Image(
                        bitmap = imageBitmap,
                        contentDescription = product.title,
                        modifier = Modifier.fillMaxSize(),
                        contentScale = ContentScale.Crop
                    )
                } else {
                    // Placeholder icon
                    Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                        Text("📷 No Image", color = Color(0xFF4B5563), fontSize = 14.sp)
                    }
                }

                // Condition badge
                Box(
                    modifier = Modifier
                        .align(Alignment.TopStart)
                        .padding(8.dp)
                        .background(Color.Black.copy(alpha = 0.6f), RoundedCornerShape(6.dp))
                        .padding(horizontal = 6.dp, vertical = 2.dp)
                ) {
                    Text(product.condition, color = Color.White, fontSize = 10.sp, fontWeight = FontWeight.Bold)
                }
            }

            // Info
            Column(modifier = Modifier.padding(12.dp)) {
                Text(
                    text = product.title,
                    fontSize = 14.sp,
                    fontWeight = FontWeight.Bold,
                    color = Color.Black,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    text = product.category,
                    fontSize = 11.sp,
                    color = Color(0xFF4B5563)
                )
                Spacer(modifier = Modifier.height(6.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "₹${product.price.toInt()}",
                        fontSize = 16.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color(0xFF0066FF)
                    )
                    
                    // Product status indicator
                    Text(
                        text = if (product.status == "SOLD") "Sold" else "For Sale",
                        fontSize = 10.sp,
                        fontWeight = FontWeight.Bold,
                        color = if (product.status == "SOLD") Color(0xFFDC2626) else Color(0xFF10B981),
                        modifier = Modifier
                            .background(
                                if (product.status == "SOLD") Color(0xFFFEE2E2) else Color(0xFFD1FAE5),
                                RoundedCornerShape(4.dp)
                            )
                            .padding(horizontal = 6.dp, vertical = 2.dp)
                    )
                }
            }
        }
    }
}
