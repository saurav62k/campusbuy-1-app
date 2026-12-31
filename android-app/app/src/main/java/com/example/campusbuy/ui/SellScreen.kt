package com.example.campusbuy.ui

import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.net.Uri
import android.util.Base64
import java.io.ByteArrayOutputStream
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.*
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Close
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.campusbuy.data.FirebaseManager

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SellScreen(
    onSellSuccess: () -> Unit,
    modifier: Modifier = Modifier
) {
    val coroutineScope = rememberCoroutineScope()
    val context = LocalContext.current
    var title by remember { mutableStateOf("") }
    var description by remember { mutableStateOf("") }
    var priceStr by remember { mutableStateOf("") }
    var selectedCategory by remember { mutableStateOf("Books") }
    var selectedCondition by remember { mutableStateOf("Good") }
    
    val imagesList = remember { mutableStateListOf<String>() }
    
    var selectedAddress by remember { mutableStateOf(FirebaseManager.currentUser?.address ?: "Govind Guru Boys Hostel") }
    var addressDropdownExpanded by remember { mutableStateOf(false) }

    var isLoading by remember { mutableStateOf(false) }
    var errorMessage by remember { mutableStateOf<String?>(null) }

    val textFieldColors = OutlinedTextFieldDefaults.colors(
        focusedTextColor = Color(0xFF1F2937),
        unfocusedTextColor = Color(0xFF1F2937),
        focusedLabelColor = Color(0xFF4B5563),
        unfocusedLabelColor = Color(0xFF4B5563),
        focusedBorderColor = Color(0xFF0066FF),
        unfocusedBorderColor = Color(0xFF9CA3AF),
        focusedPlaceholderColor = Color(0xFF4B5563),
        unfocusedPlaceholderColor = Color(0xFF4B5563)
    )

    val photoPickerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.GetMultipleContents()
    ) { uris: List<Uri> ->
        uris.forEach { uri ->
            if (imagesList.size >= 3) return@forEach
            try {
                val inputStream = context.contentResolver.openInputStream(uri)
                val bytes = inputStream?.readBytes()
                if (bytes != null) {
                    var bitmap = BitmapFactory.decodeByteArray(bytes, 0, bytes.size)
                    
                    val maxDimension = 800
                    if (bitmap.width > maxDimension || bitmap.height > maxDimension) {
                        val aspectRatio = bitmap.width.toFloat() / bitmap.height.toFloat()
                        val newWidth: Int
                        val newHeight: Int
                        if (bitmap.width > bitmap.height) {
                            newWidth = maxDimension
                            newHeight = (maxDimension / aspectRatio).toInt()
                        } else {
                            newHeight = maxDimension
                            newWidth = (maxDimension * aspectRatio).toInt()
                        }
                        val scaled = Bitmap.createScaledBitmap(bitmap, newWidth, newHeight, true)
                        bitmap = scaled
                    }

                    val outputStream = ByteArrayOutputStream()
                    bitmap.compress(Bitmap.CompressFormat.JPEG, 60, outputStream)
                    val compressedBytes = outputStream.toByteArray()
                    val base64Str = Base64.encodeToString(compressedBytes, Base64.DEFAULT)
                    imagesList.add(base64Str)
                }
            } catch (e: Exception) {
                errorMessage = "Failed to load image: ${e.message}"
            }
        }
    }

    val categories = listOf("Books", "Electronics", "Stationary", "Vehicles", "Household Items", "Clothing", "Others")
    val conditions = listOf("New", "Like New", "Good", "Fair")
    val addresses = listOf(
        "Govind Guru Boys Hostel",
        "Rani Durgawati Girls Hostel",
        "Sone Boys Hostel",
        "OBC Boys Hostel",
        "OBC Girls Hostel"
    )

    var visible by remember { mutableStateOf(false) }
    LaunchedEffect(Unit) {
        visible = true
    }

    Box(modifier = modifier.fillMaxSize().background(Color(0xFFF9FAFB))) {
        AnimatedVisibility(
            visible = visible,
            enter = slideInVertically(initialOffsetY = { it / 6 }) + fadeIn(animationSpec = tween(400)),
            exit = fadeOut(),
            modifier = Modifier.fillMaxSize()
        ) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(16.dp)
                    .verticalScroll(rememberScrollState())
            ) {
                Text(
                    text = "Sell an Item",
                    fontSize = 24.sp,
                    fontWeight = FontWeight.Bold,
                    color = Color.Black,
                    modifier = Modifier.padding(bottom = 16.dp)
                )

                OutlinedTextField(
                    value = title,
                    onValueChange = { title = it },
                    label = { Text("Product Title") },
                    modifier = Modifier.fillMaxWidth().padding(bottom = 16.dp),
                    shape = RoundedCornerShape(12.dp),
                    colors = textFieldColors
                )

                OutlinedTextField(
                    value = description,
                    onValueChange = { description = it },
                    label = { Text("Describe what you are selling") },
                    modifier = Modifier.fillMaxWidth().height(120.dp).padding(bottom = 16.dp),
                    shape = RoundedCornerShape(12.dp),
                    maxLines = 5,
                    colors = textFieldColors
                )

                OutlinedTextField(
                    value = priceStr,
                    onValueChange = { priceStr = it },
                    label = { Text("Price (₹)") },
                    modifier = Modifier.fillMaxWidth().padding(bottom = 16.dp),
                    shape = RoundedCornerShape(12.dp),
                    singleLine = true,
                    colors = textFieldColors
                )

                Text(
                    text = "Category",
                    fontWeight = FontWeight.Bold,
                    fontSize = 14.sp,
                    color = Color(0xFF4B5563),
                    modifier = Modifier.padding(bottom = 8.dp)
                )
                Row(
                    modifier = Modifier.fillMaxWidth().padding(bottom = 16.dp),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Box(modifier = Modifier.weight(1f)) {
                        var expanded by remember { mutableStateOf(false) }
                        ExposedDropdownMenuBox(
                            expanded = expanded,
                            onExpandedChange = { expanded = !expanded }
                        ) {
                            OutlinedTextField(
                                readOnly = true,
                                value = selectedCategory,
                                onValueChange = {},
                                label = { Text("Select Category") },
                                trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = expanded) },
                                colors = textFieldColors,
                                modifier = Modifier.fillMaxWidth().menuAnchor(),
                                shape = RoundedCornerShape(12.dp)
                            )
                            ExposedDropdownMenu(
                                expanded = expanded,
                                onDismissRequest = { expanded = false },
                                modifier = Modifier.background(Color.White)
                            ) {
                                categories.forEach { selectionOption ->
                                    DropdownMenuItem(
                                        text = { Text(selectionOption, color = Color.Black) },
                                        onClick = {
                                            selectedCategory = selectionOption
                                            expanded = false
                                        }
                                    )
                                }
                            }
                        }
                    }
                }

                Text(
                    text = "Product Condition",
                    fontWeight = FontWeight.Bold,
                    fontSize = 14.sp,
                    color = Color(0xFF4B5563),
                    modifier = Modifier.padding(bottom = 8.dp)
                )
                Row(
                    modifier = Modifier.fillMaxWidth().padding(bottom = 16.dp),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    conditions.forEach { cond ->
                        val isSelected = selectedCondition == cond
                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .background(
                                    if (isSelected) Color(0xFF0066FF) else Color.White,
                                    RoundedCornerShape(10.dp)
                                )
                                .border(
                                    1.dp,
                                    if (isSelected) Color.Transparent else Color.LightGray,
                                    RoundedCornerShape(10.dp)
                                )
                                .clickable { selectedCondition = cond }
                                .padding(vertical = 10.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = cond,
                                color = if (isSelected) Color.White else Color.Black,
                                fontSize = 12.sp,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }
                }

                Text(
                    text = "Address / Location",
                    fontWeight = FontWeight.Bold,
                    fontSize = 14.sp,
                    color = Color(0xFF4B5563),
                    modifier = Modifier.padding(bottom = 8.dp)
                )
                Row(
                    modifier = Modifier.fillMaxWidth().padding(bottom = 16.dp),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Box(modifier = Modifier.weight(1f)) {
                        ExposedDropdownMenuBox(
                            expanded = addressDropdownExpanded,
                            onExpandedChange = { addressDropdownExpanded = !addressDropdownExpanded }
                        ) {
                            OutlinedTextField(
                                readOnly = true,
                                value = selectedAddress,
                                onValueChange = {},
                                label = { Text("Select Hostel Location") },
                                trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = addressDropdownExpanded) },
                                colors = textFieldColors,
                                modifier = Modifier.fillMaxWidth().menuAnchor(),
                                shape = RoundedCornerShape(12.dp)
                            )
                            ExposedDropdownMenu(
                                expanded = addressDropdownExpanded,
                                onDismissRequest = { addressDropdownExpanded = false },
                                modifier = Modifier.background(Color.White)
                            ) {
                                addresses.forEach { selectionOption ->
                                    DropdownMenuItem(
                                        text = { Text(selectionOption, color = Color.Black) },
                                        onClick = {
                                            selectedAddress = selectionOption
                                            addressDropdownExpanded = false
                                        }
                                    )
                                }
                            }
                        }
                    }
                }

                Text(
                    text = "Product Images (Maximum 3)",
                    fontWeight = FontWeight.Bold,
                    fontSize = 14.sp,
                    color = Color(0xFF4B5563),
                    modifier = Modifier.padding(bottom = 8.dp)
                )
                
                if (imagesList.isNotEmpty()) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(bottom = 12.dp),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        imagesList.forEachIndexed { index, base64 ->
                            Box(
                                modifier = Modifier
                                    .size(80.dp)
                                    .clip(RoundedCornerShape(8.dp))
                                    .border(1.dp, Color.LightGray, RoundedCornerShape(8.dp))
                            ) {
                                val bitmap = remember(base64) {
                                    try {
                                        val decoded = Base64.decode(base64, Base64.DEFAULT)
                                        BitmapFactory.decodeByteArray(decoded, 0, decoded.size)
                                    } catch (e: Exception) {
                                        null
                                    }
                                }
                                if (bitmap != null) {
                                    Image(
                                        bitmap = bitmap.asImageBitmap(),
                                        contentDescription = "Upload $index",
                                        modifier = Modifier.fillMaxSize(),
                                        contentScale = ContentScale.Crop
                                    )
                                }
                                IconButton(
                                    onClick = { imagesList.removeAt(index) },
                                    modifier = Modifier
                                        .align(Alignment.TopEnd)
                                        .size(24.dp)
                                        .background(Color.Black.copy(alpha = 0.6f), RoundedCornerShape(12.dp))
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.Close,
                                        contentDescription = "Remove",
                                        tint = Color.White,
                                        modifier = Modifier.size(14.dp)
                                    )
                                }
                            }
                        }
                    }
                }

                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(100.dp)
                        .background(Color.White, RoundedCornerShape(12.dp))
                        .border(1.dp, Color.LightGray, RoundedCornerShape(12.dp))
                        .clickable(enabled = imagesList.size < 3) { photoPickerLauncher.launch("image/*") }
                        .padding(16.dp),
                    contentAlignment = Alignment.Center
                ) {
                    if (imagesList.size >= 3) {
                        Text("✅ Maximum 3 Photos Selected", color = Color(0xFF10B981), fontWeight = FontWeight.Bold)
                    } else {
                        Text("📷 Click to Add Photo (${imagesList.size}/3)", color = Color(0xFF4B5563), textAlign = TextAlign.Center)
                    }
                }

                Spacer(modifier = Modifier.height(24.dp))

                errorMessage?.let {
                    Text(
                        text = it,
                        color = MaterialTheme.colorScheme.error,
                        fontWeight = FontWeight.Medium,
                        modifier = Modifier.padding(bottom = 16.dp),
                        textAlign = TextAlign.Center
                    )
                }

                Button(
                    onClick = {
                        errorMessage = null
                        val price = priceStr.toDoubleOrNull()
                        if (title.isBlank() || description.isBlank() || price == null || price <= 0) {
                            errorMessage = "Please fill in all details with valid price"
                            return@Button
                        }

                        isLoading = true
                        FirebaseManager.createProduct(
                            title,
                            description,
                            price,
                            selectedCategory,
                            selectedCondition,
                            imagesList.toList(),
                            selectedAddress,
                            {
                                isLoading = false
                                onSellSuccess()
                            },
                            { error ->
                                isLoading = false
                                errorMessage = error
                            }
                        )
                    },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(50.dp),
                    shape = RoundedCornerShape(12.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF0066FF)),
                    enabled = !isLoading
                ) {
                    if (isLoading) {
                        CircularProgressIndicator(color = Color.White, modifier = Modifier.size(24.dp))
                    } else {
                        Text("List Item for Sale", fontSize = 16.sp, fontWeight = FontWeight.Bold)
                    }
                }
            }
        }
    }
}
