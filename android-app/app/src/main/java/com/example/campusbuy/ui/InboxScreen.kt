package com.example.campusbuy.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.campusbuy.data.FirebaseManager
import com.example.campusbuy.data.ChatRoom

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun InboxScreen(
    onRoomClick: (String, String, String) -> Unit, // productId, otherUserId, otherUserName
    modifier: Modifier = Modifier
) {
    var rooms by remember { mutableStateOf<List<ChatRoom>>(emptyList()) }
    var isLoading by remember { mutableStateOf(true) }
    var errorMessage by remember { mutableStateOf<String?>(null) }

    LaunchedEffect(Unit) {
        FirebaseManager.getChatRooms(
            { list ->
                rooms = list
                isLoading = false
            },
            { error ->
                errorMessage = error
                isLoading = false
            }
        )
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(Color(0xFFF9FAFB))
    ) {
        // Header
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .background(Color(0xFF0066FF))
                .padding(horizontal = 16.dp, vertical = 20.dp)
        ) {
            Text(
                text = "Chats",
                color = Color.White,
                fontSize = 24.sp,
                fontWeight = FontWeight.Bold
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
        } else if (rooms.isEmpty()) {
            Box(modifier = Modifier.fillMaxSize().weight(1f), contentAlignment = Alignment.Center) {
                Text("No active conversations", color = Color(0xFF4B5563), fontSize = 16.sp)
            }
        } else {
            LazyColumn(
                modifier = Modifier
                    .fillMaxSize()
                    .weight(1f)
                    .padding(8.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                items(rooms) { room ->
                    ChatRoomItem(room = room, onClick = {
                        onRoomClick(room.product.id, room.otherUser.id, room.otherUser.name)
                    })
                }
            }
        }
    }
}

@Composable
fun ChatRoomItem(room: ChatRoom, onClick: () -> Unit) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clickable { onClick() },
        shape = RoundedCornerShape(12.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            // Profile Initials Placeholder
            Box(
                modifier = Modifier
                    .size(48.dp)
                    .background(Color(0xFFEEF2F6), RoundedCornerShape(24.dp)),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = room.otherUser.name.take(2).uppercase(),
                    fontWeight = FontWeight.Bold,
                    color = Color(0xFF0066FF),
                    fontSize = 16.sp
                )
            }

            Spacer(modifier = Modifier.width(12.dp))

            // Text Info
            Column(modifier = Modifier.weight(1f)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(
                        text = room.otherUser.name,
                        fontSize = 15.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color.Black
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = if (room.otherUser.role == "TEACHER") "TEACHER" else "STUDENT",
                        fontSize = 8.sp,
                        fontWeight = FontWeight.Bold,
                        color = if (room.otherUser.role == "TEACHER") Color(0xFFD97706) else Color(0xFF10B981),
                        modifier = Modifier
                            .background(
                                if (room.otherUser.role == "TEACHER") Color(0xFFFEF3C7) else Color(0xFFD1FAE5),
                                RoundedCornerShape(4.dp)
                            )
                            .padding(horizontal = 4.dp, vertical = 2.dp)
                    )
                }

                Spacer(modifier = Modifier.height(2.dp))
                
                Text(
                    text = "Item: ${room.product.title}",
                    fontSize = 12.sp,
                    color = Color(0xFF0066FF),
                    fontWeight = FontWeight.Medium,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                
                Spacer(modifier = Modifier.height(4.dp))
                
                Text(
                    text = room.lastMessage.content,
                    fontSize = 13.sp,
                    color = Color(0xFF4B5563),
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }
    }
}
