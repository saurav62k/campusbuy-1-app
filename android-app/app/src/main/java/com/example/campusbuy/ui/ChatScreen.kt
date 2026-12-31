package com.example.campusbuy.ui

import androidx.compose.animation.*
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.Send
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.campusbuy.data.FirebaseManager
import com.example.campusbuy.data.ChatMessage
import com.example.campusbuy.data.User

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ChatScreen(
    productId: String,
    otherUserId: String,
    otherUserName: String,
    onBackClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val coroutineScope = rememberCoroutineScope()
    var messages by remember { mutableStateOf<List<ChatMessage>>(emptyList()) }
    var inputText by remember { mutableStateOf("") }
    var isSending by remember { mutableStateOf(false) }

    val listState = rememberLazyListState()

    var otherUserPresence by remember { mutableStateOf<User?>(null) }

    // Listen to other user's presence state in real time
    DisposableEffect(otherUserId) {
        val registration = FirebaseManager.listenToUserPresence(otherUserId) { user ->
            otherUserPresence = user
        }
        onDispose {
            registration.remove()
        }
    }

    // Real-time Firestore snapshot listener
    DisposableEffect(productId, otherUserId) {
        val registration = FirebaseManager.listenToChatMessages(
            productId,
            otherUserId,
            { list ->
                messages = list
            }
        )
        onDispose {
            registration.remove()
        }
    }

    // Scroll to bottom when new messages arrive
    LaunchedEffect(messages.size) {
        if (messages.isNotEmpty()) {
            listState.animateScrollToItem(messages.size - 1)
        }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Column {
                        Text(otherUserName, fontSize = 16.sp, fontWeight = FontWeight.Bold, color = Color(0xFF1F2937))
                        val presence = otherUserPresence?.lastOnline
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            if (presence == "online") {
                                Box(
                                    modifier = Modifier
                                        .size(8.dp)
                                        .background(Color(0xFF10B981), RoundedCornerShape(4.dp))
                                )
                                Spacer(modifier = Modifier.width(4.dp))
                                Text("Online", fontSize = 11.sp, color = Color(0xFF10B981), fontWeight = FontWeight.SemiBold)
                            } else if (!presence.isNullOrEmpty()) {
                                Box(
                                    modifier = Modifier
                                        .size(6.dp)
                                        .background(Color.Gray, RoundedCornerShape(3.dp))
                                )
                                Spacer(modifier = Modifier.width(4.dp))
                                val lastSeenText = remember(presence) {
                                    try {
                                        val timeMs = presence.toLong()
                                        val diff = System.currentTimeMillis() - timeMs
                                        val sdf = java.text.SimpleDateFormat("h:mm a", java.util.Locale.getDefault())
                                        val timeStr = sdf.format(java.util.Date(timeMs))
                                        
                                        if (diff < 24 * 60 * 60 * 1000) {
                                            "Last seen today at $timeStr"
                                        } else if (diff < 48 * 60 * 60 * 1000) {
                                            "Last seen yesterday at $timeStr"
                                        } else {
                                            val dateSdf = java.text.SimpleDateFormat("dd/MM/yyyy", java.util.Locale.getDefault())
                                            "Last seen on ${dateSdf.format(java.util.Date(timeMs))}"
                                        }
                                    } catch (e: Exception) {
                                        "Offline"
                                    }
                                }
                                Text(lastSeenText, fontSize = 11.sp, color = Color.Gray)
                            } else {
                                Text("Offline", fontSize = 11.sp, color = Color.Gray)
                            }
                        }
                    }
                },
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
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .background(Color(0xFFF3F4F6))
        ) {
            // Chat Messages list
            LazyColumn(
                state = listState,
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp),
                contentPadding = PaddingValues(vertical = 16.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                items(messages, key = { it.id }) { msg ->
                    val isMe = msg.sender.id == FirebaseManager.getCurrentUid()
                    var visible by remember { mutableStateOf(false) }
                    LaunchedEffect(Unit) {
                        visible = true
                    }
                    AnimatedVisibility(
                        visible = visible,
                        enter = scaleIn(initialScale = 0.8f) + fadeIn(),
                        exit = scaleOut(targetScale = 0.8f) + fadeOut()
                    ) {
                        ChatBubble(message = msg.content, isMe = isMe)
                    }
                }
            }

            // Input Bar
            Surface(
                modifier = Modifier.fillMaxWidth(),
                shadowElevation = 8.dp,
                color = Color.White
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 12.dp, vertical = 8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    OutlinedTextField(
                        value = inputText,
                        onValueChange = { inputText = it },
                        placeholder = { Text("Type a message...", color = Color(0xFF4B5563)) },
                        modifier = Modifier
                            .weight(1f)
                            .padding(end = 8.dp),
                        shape = RoundedCornerShape(24.dp),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedTextColor = Color(0xFF1F2937),
                            unfocusedTextColor = Color(0xFF1F2937),
                            focusedPlaceholderColor = Color(0xFF4B5563),
                            unfocusedPlaceholderColor = Color(0xFF4B5563),
                            focusedBorderColor = Color(0xFFD1D5DB),
                            unfocusedBorderColor = Color(0xFFD1D5DB)
                        ),
                        singleLine = true
                    )

                    IconButton(
                        onClick = {
                            if (inputText.isBlank() || isSending) return@IconButton
                            isSending = true
                            val textToSend = inputText
                            inputText = ""

                            FirebaseManager.sendMessage(
                                otherUserId,
                                otherUserName,
                                productId,
                                "",
                                textToSend,
                                {
                                    isSending = false
                                },
                                { error ->
                                    isSending = false
                                    inputText = textToSend
                                }
                            )
                        },
                        modifier = Modifier
                            .background(Color(0xFF0066FF), RoundedCornerShape(50.dp))
                            .size(48.dp),
                        enabled = !isSending
                    ) {
                        Icon(
                            Icons.Default.Send,
                            contentDescription = "Send",
                            tint = Color.White,
                            modifier = Modifier.size(20.dp)
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun ChatBubble(message: String, isMe: Boolean) {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 2.dp),
        contentAlignment = if (isMe) Alignment.CenterEnd else Alignment.CenterStart
    ) {
        Surface(
            color = if (isMe) Color(0xFF0066FF) else Color.White,
            shape = RoundedCornerShape(
                topStart = 16.dp,
                topEnd = 16.dp,
                bottomStart = if (isMe) 16.dp else 2.dp,
                bottomEnd = if (isMe) 2.dp else 16.dp
            ),
            modifier = Modifier.widthIn(max = 260.dp),
            shadowElevation = 1.dp
        ) {
            Text(
                text = message,
                color = if (isMe) Color.White else Color.Black,
                modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp),
                fontSize = 14.sp
            )
        }
    }
}
