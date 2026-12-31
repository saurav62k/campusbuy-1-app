package com.example.campusbuy.ui

import android.graphics.BitmapFactory
import androidx.compose.animation.*
import androidx.compose.animation.core.tween
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Email
import androidx.compose.material.icons.filled.Person
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.campusbuy.data.FirebaseManager
import com.example.campusbuy.data.Product

@OptIn(ExperimentalMaterial3Api::class, ExperimentalFoundationApi::class)
@Composable
fun ProductDetailsScreen(
    productId: String,
    onBackClick: () -> Unit,
    onChatClick: (String, String, String) -> Unit, // productId, sellerId, sellerName
    onDeleteSuccess: () -> Unit,
    modifier: Modifier = Modifier
) {
    var product by remember { mutableStateOf<Product?>(null) }
    var isLoading by remember { mutableStateOf(true) }
    var errorMessage by remember { mutableStateOf<String?>(null) }
    var isDeleting by remember { mutableStateOf(false) }
    
    var showOfferDialog by remember { mutableStateOf(false) }

    LaunchedEffect(productId) {
        FirebaseManager.getProductById(
            productId,
            { loaded ->
                product = loaded
                isLoading = false
            },
            { error ->
                errorMessage = error
                isLoading = false
            }
        )
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Product Details") },
                navigationIcon = {
                    IconButton(onClick = onBackClick) {
                        Icon(Icons.Default.ArrowBack, contentDescription = "Back")
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = Color.White,
                    titleContentColor = Color(0xFF1F2937),
                    navigationIconContentColor = Color(0xFF1F2937)
                ),
                windowInsets = WindowInsets(0, 0, 0, 0)
            )
        },
        modifier = modifier
    ) { innerPadding ->
        if (isLoading) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding),
                contentAlignment = Alignment.Center
            ) {
                CircularProgressIndicator(color = Color(0xFF0066FF))
            }
        } else if (errorMessage != null || product == null) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding)
                    .padding(16.dp),
                contentAlignment = Alignment.Center
            ) {
                Text(errorMessage ?: "Product not found", color = MaterialTheme.colorScheme.error)
            }
        } else {
            val prod = product!!
            val isSeller = remember(prod.seller) {
                val uid = FirebaseManager.getCurrentUid()
                uid != null && prod.seller.id == uid
            }

            val allImages = remember(prod) {
                if (prod.imagesList.isNotEmpty()) prod.imagesList else listOfNotNull(prod.imageBase64)
            }

            if (showOfferDialog) {
                val discount5 = (prod.price * 0.95).toInt()
                val discount9 = (prod.price * 0.91).toInt()
                val discount13 = (prod.price * 0.87).toInt()

                AlertDialog(
                    onDismissRequest = { showOfferDialog = false },
                    title = { Text("Make an Offer", fontWeight = FontWeight.Bold) },
                    text = {
                        Column(
                            modifier = Modifier.fillMaxWidth(),
                            verticalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Text("Select an offer price to send to the seller:", color = Color.Gray, fontSize = 14.sp)
                            
                            val offers = listOf(
                                5 to discount5,
                                9 to discount9,
                                13 to discount13
                            )
                            
                            offers.forEach { (percent, price) ->
                                Card(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .clickable {
                                            showOfferDialog = false
                                            isLoading = true
                                            val offerText = "Hello, I am interested in your item. My offer is ₹$price ($percent% off)."
                                            FirebaseManager.sendMessage(
                                                 prod.seller.id,
                                                 prod.seller.name,
                                                 prod.id,
                                                 prod.title,
                                                 offerText,
                                                 {
                                                     isLoading = false
                                                     onChatClick(prod.id, prod.seller.id, prod.seller.name)
                                                 },
                                                 { error ->
                                                     isLoading = false
                                                     errorMessage = "Failed to make offer: $error"
                                                 }
                                             )
                                        },
                                    colors = CardDefaults.cardColors(containerColor = Color(0xFFF3F4F6)),
                                    shape = RoundedCornerShape(10.dp)
                                ) {
                                    Row(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .padding(16.dp),
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Text("₹$price", fontSize = 18.sp, fontWeight = FontWeight.Bold, color = Color(0xFF0066FF))
                                        Text("$percent% Off", fontSize = 12.sp, fontWeight = FontWeight.Bold, color = Color(0xFF10B981))
                                    }
                                }
                            }
                        }
                    },
                    confirmButton = {
                        TextButton(onClick = { showOfferDialog = false }) {
                            Text("Cancel", color = Color.Black)
                        }
                    }
                )
            }

            var visible by remember { mutableStateOf(false) }
            LaunchedEffect(Unit) {
                visible = true
            }

            AnimatedVisibility(
                visible = visible,
                enter = slideInVertically(initialOffsetY = { it / 6 }) + fadeIn(animationSpec = tween(400)),
                exit = fadeOut(),
                modifier = Modifier.fillMaxSize()
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(innerPadding)
                        .background(Color(0xFFF9FAFB))
                ) {
                Column(
                    modifier = Modifier
                        .weight(1f)
                        .verticalScroll(rememberScrollState())
                ) {
                    // Image Carousel Section
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(260.dp)
                            .background(Color(0xFFE5E7EB))
                    ) {
                        val pagerState = rememberPagerState(pageCount = { allImages.size })
                        if (allImages.isNotEmpty()) {
                            Box(modifier = Modifier.fillMaxSize()) {
                                HorizontalPager(
                                    state = pagerState,
                                    modifier = Modifier.fillMaxSize()
                                ) { page ->
                                    val base64 = allImages[page]
                                    val imgBitmap = remember(base64) {
                                        try {
                                            val decoded = android.util.Base64.decode(base64, android.util.Base64.DEFAULT)
                                            BitmapFactory.decodeByteArray(decoded, 0, decoded.size)?.asImageBitmap()
                                        } catch (e: Exception) {
                                            null
                                        }
                                    }
                                    if (imgBitmap != null) {
                                        Image(
                                            bitmap = imgBitmap,
                                            contentDescription = "${prod.title} page $page",
                                            modifier = Modifier.fillMaxSize(),
                                            contentScale = ContentScale.Crop
                                        )
                                    } else {
                                        Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                                            Text("📷 Image Load Failed", color = Color(0xFF4B5563), fontSize = 16.sp)
                                        }
                                    }
                                }
                                if (allImages.size > 1) {
                                    Row(
                                        modifier = Modifier
                                            .align(Alignment.BottomCenter)
                                            .padding(bottom = 12.dp),
                                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                                    ) {
                                        repeat(allImages.size) { index ->
                                            val isSelected = pagerState.currentPage == index
                                            Box(
                                                modifier = Modifier
                                                    .size(8.dp)
                                                    .background(
                                                        if (isSelected) Color(0xFF0066FF) else Color.White.copy(alpha = 0.5f),
                                                        RoundedCornerShape(4.dp)
                                                    )
                                            )
                                        }
                                    }
                                }
                            }
                        } else {
                            Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                                Text("📷 No Image Available", color = Color(0xFF4B5563), fontSize = 16.sp)
                            }
                        }

                        // Condition Badge
                        Box(
                            modifier = Modifier
                                .align(Alignment.BottomStart)
                                .padding(16.dp)
                                .background(Color(0xFF0066FF), RoundedCornerShape(8.dp))
                                .padding(horizontal = 10.dp, vertical = 4.dp)
                        ) {
                            Text(prod.condition, color = Color.White, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                        }
                    }

                    // Product Details Card
                    Card(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(16.dp),
                        colors = CardDefaults.cardColors(containerColor = Color.White),
                        shape = RoundedCornerShape(16.dp)
                    ) {
                        Column(modifier = Modifier.padding(16.dp)) {
                            Text(prod.category, color = Color(0xFF0066FF), fontSize = 12.sp, fontWeight = FontWeight.Bold)
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(prod.title, fontSize = 22.sp, fontWeight = FontWeight.Bold, color = Color.Black)
                            Spacer(modifier = Modifier.height(8.dp))
                            Text(
                                text = "₹${prod.price.toInt()}",
                                fontSize = 26.sp,
                                fontWeight = FontWeight.Bold,
                                color = Color(0xFF0066FF)
                            )
                        }
                    }

                    // Description Card
                    Card(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 16.dp)
                            .padding(bottom = 16.dp),
                        colors = CardDefaults.cardColors(containerColor = Color.White),
                        shape = RoundedCornerShape(16.dp)
                    ) {
                        Column(modifier = Modifier.padding(16.dp)) {
                            Text("Description", fontSize = 16.sp, fontWeight = FontWeight.Bold, color = Color.Black)
                            Spacer(modifier = Modifier.height(8.dp))
                            Text(prod.description, fontSize = 14.sp, color = Color.DarkGray, lineHeight = 20.sp)
                        }
                    }

                    // Seller Info Card
                    Card(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 16.dp)
                            .padding(bottom = 16.dp),
                        colors = CardDefaults.cardColors(containerColor = Color.White),
                        shape = RoundedCornerShape(16.dp)
                    ) {
                        Column(modifier = Modifier.padding(16.dp)) {
                            Text("Seller Information", fontSize = 16.sp, fontWeight = FontWeight.Bold, color = Color.Black)
                            Spacer(modifier = Modifier.height(12.dp))
                            
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(Icons.Default.Person, contentDescription = "Seller", tint = Color(0xFF4B5563), modifier = Modifier.size(20.dp))
                                Spacer(modifier = Modifier.width(8.dp))
                                Text(prod.seller.name, fontSize = 14.sp, fontWeight = FontWeight.Medium, color = Color(0xFF1F2937))
                                Spacer(modifier = Modifier.width(6.dp))
                                Text(
                                    text = if (prod.seller.role == "TEACHER") "TEACHER" else "STUDENT",
                                    fontSize = 9.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = if (prod.seller.role == "TEACHER") Color(0xFFD97706) else Color(0xFF10B981),
                                    modifier = Modifier
                                        .background(
                                            if (prod.seller.role == "TEACHER") Color(0xFFFEF3C7) else Color(0xFFD1FAE5),
                                            RoundedCornerShape(4.dp)
                                        )
                                        .padding(horizontal = 6.dp, vertical = 2.dp)
                                )
                            }
                            
                            val sellerAddress = prod.address.ifEmpty { prod.seller.address }
                            if (sellerAddress.isNotEmpty()) {
                                Spacer(modifier = Modifier.height(8.dp))
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Text("📍 Location: ", fontSize = 11.sp, fontWeight = FontWeight.Bold, color = Color.Gray)
                                    Text(sellerAddress, fontSize = 13.sp, fontWeight = FontWeight.SemiBold, color = Color.DarkGray)
                                }
                            }

                            Spacer(modifier = Modifier.height(8.dp))
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(Icons.Default.Email, contentDescription = "Email", tint = Color(0xFF4B5563), modifier = Modifier.size(20.dp))
                                Spacer(modifier = Modifier.width(8.dp))
                                Text(prod.seller.email, fontSize = 14.sp, color = Color(0xFF4B5563))
                            }
                        }
                    }
                }

                // Bottom CTA bar
                Surface(
                    modifier = Modifier.fillMaxWidth(),
                    shadowElevation = 8.dp,
                    color = Color.White
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(16.dp),
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        if (isSeller) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(12.dp)
                            ) {
                                Button(
                                    onClick = {
                                        isDeleting = true
                                         FirebaseManager.deleteProduct(
                                             prod.id,
                                             {
                                                 isDeleting = false
                                                 onDeleteSuccess()
                                             },
                                             { error ->
                                                 isDeleting = false
                                                 errorMessage = error
                                             }
                                         )
                                    },
                                    modifier = Modifier.weight(1f).height(50.dp),
                                    colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.error),
                                    shape = RoundedCornerShape(12.dp),
                                    enabled = !isDeleting
                                ) {
                                    Icon(Icons.Default.Delete, contentDescription = "Delete")
                                    Spacer(modifier = Modifier.width(8.dp))
                                    Text("Delete", fontWeight = FontWeight.Bold)
                                }

                                val isSold = prod.status == "SOLD"
                                Button(
                                    onClick = {
                                        if (!isSold) {
                                             FirebaseManager.markProductAsSold(
                                                 prod.id,
                                                 {
                                                     product = Product(
                                                         prod.id,
                                                         prod.title,
                                                         prod.description,
                                                         prod.price,
                                                         prod.category,
                                                         prod.condition,
                                                         prod.imageBase64,
                                                         prod.imagesList,
                                                         prod.seller,
                                                         "SOLD",
                                                         prod.address,
                                                         prod.createdAt
                                                     )
                                                 },
                                                 { error ->
                                                     errorMessage = error
                                                 }
                                             )
                                        }
                                    },
                                    modifier = Modifier.weight(1f).height(50.dp),
                                    colors = ButtonDefaults.buttonColors(containerColor = if (isSold) Color.Gray else Color(0xFF10B981)),
                                    shape = RoundedCornerShape(12.dp),
                                    enabled = !isSold
                                ) {
                                    Text(if (isSold) "Sold" else "Mark as Sold", fontWeight = FontWeight.Bold)
                                }
                            }
                        } else {
                            OutlinedButton(
                                onClick = { onChatClick(prod.id, prod.seller.id, prod.seller.name) },
                                modifier = Modifier
                                    .weight(1f)
                                    .height(50.dp),
                                shape = RoundedCornerShape(12.dp),
                                border = ButtonDefaults.outlinedButtonBorder.copy(width = 1.5.dp),
                                colors = ButtonDefaults.outlinedButtonColors(contentColor = Color(0xFF0066FF))
                            ) {
                                Text("Chat with Seller", fontWeight = FontWeight.Bold)
                            }

                            Button(
                                onClick = { showOfferDialog = true },
                                modifier = Modifier
                                    .weight(1f)
                                    .height(50.dp),
                                shape = RoundedCornerShape(12.dp),
                                colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF0066FF))
                            ) {
                                Text("Make Offer", fontWeight = FontWeight.Bold)
                            }
                        }
                    }
                }
            }
        }
    }
}
}
