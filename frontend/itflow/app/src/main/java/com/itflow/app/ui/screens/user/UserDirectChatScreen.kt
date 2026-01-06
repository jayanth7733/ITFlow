@file:OptIn(ExperimentalMaterial3Api::class)

package com.itflow.app.ui.screens.user

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavController
import com.itflow.app.network.*
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

/**
 * Direct Chat Screen - Navigate from My Bookings with specific vendor
 */
@Composable
fun UserDirectChatScreen(
    navController: NavController,
    vendorId: Int,
    vendorName: String,
    itemName: String
) {
    var messages by remember { mutableStateOf<List<ChatMessage>>(emptyList()) }
    var messageText by remember { mutableStateOf("") }
    var isLoading by remember { mutableStateOf(true) }
    var isSending by remember { mutableStateOf(false) }
    var errorMessage by remember { mutableStateOf<String?>(null) }
    
    val scope = rememberCoroutineScope()
    val listState = rememberLazyListState()
    val userId = SessionManager.userId ?: 0
    
    fun loadMessages() {
        scope.launch {
            try {
                val response = ApiClient.apiService.getChatMessages(
                    GetChatMessagesRequest(userId, vendorId, "user")
                )
                if (response.isSuccessful && response.body()?.success == true) {
                    messages = response.body()!!.messages
                }
            } catch (e: Exception) {
                errorMessage = "Failed to load messages: ${e.message}"
            }
            isLoading = false
        }
    }
    
    fun sendMessage() {
        if (messageText.isBlank()) return
        val msg = messageText.trim()
        messageText = ""
        isSending = true
        
        scope.launch {
            try {
                val response = ApiClient.apiService.sendChatMessage(
                    SendChatMessageRequest(
                        sender_type = "user",
                        sender_id = userId,
                        receiver_type = "vendor",
                        receiver_id = vendorId,
                        message = msg
                    )
                )
                if (response.isSuccessful && response.body()?.success == true) {
                    loadMessages()
                    delay(100)
                    if (messages.isNotEmpty()) {
                        listState.animateScrollToItem(messages.size)
                    }
                }
            } catch (e: Exception) {
                errorMessage = "Failed to send message: ${e.message}"
            }
            isSending = false
        }
    }
    
    LaunchedEffect(Unit) { loadMessages() }
    
    // Auto-refresh every 5 seconds
    LaunchedEffect(Unit) {
        while (true) {
            delay(5000)
            loadMessages()
        }
    }
    
    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Column {
                        Text(vendorName.replace("%20", " "), fontWeight = FontWeight.Bold, fontSize = 16.sp)
                        Text(itemName.replace("%20", " "), fontSize = 12.sp, color = Color.Gray)
                    }
                },
                navigationIcon = {
                    IconButton(onClick = { navController.popBackStack() }) {
                        Icon(Icons.Default.ArrowBack, "Back")
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = Color.White)
            )
        },
        bottomBar = {
            Row(
                modifier = Modifier.fillMaxWidth().padding(12.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                OutlinedTextField(
                    value = messageText,
                    onValueChange = { messageText = it },
                    placeholder = { Text("Type a message...", color = Color.Gray, fontSize = 14.sp) },
                    shape = RoundedCornerShape(24.dp),
                    modifier = Modifier.weight(1f).heightIn(min = 48.dp),
                    singleLine = true
                )
                Spacer(Modifier.width(8.dp))
                IconButton(
                    onClick = { sendMessage() },
                    enabled = !isSending && messageText.isNotBlank(),
                    modifier = Modifier.size(48.dp).clip(CircleShape).background(Color(0xFF2563EB))
                ) {
                    if (isSending) {
                        CircularProgressIndicator(modifier = Modifier.size(20.dp), color = Color.White, strokeWidth = 2.dp)
                    } else {
                        Icon(Icons.Default.Send, "Send", tint = Color.White)
                    }
                }
            }
        },
        containerColor = Color(0xFFF8FAFF)
    ) { padding ->
        if (isLoading) {
            Box(Modifier.fillMaxSize().padding(padding), contentAlignment = Alignment.Center) {
                CircularProgressIndicator(color = Color(0xFF2563EB))
            }
        } else {
            LazyColumn(
                modifier = Modifier.fillMaxSize().padding(padding).padding(horizontal = 16.dp),
                state = listState,
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                item { Spacer(Modifier.height(8.dp)) }
                
                // Show error message if any
                errorMessage?.let { error ->
                    item {
                        Card(
                            modifier = Modifier.fillMaxWidth(),
                            colors = CardDefaults.cardColors(containerColor = Color(0xFFFFEBEE))
                        ) {
                            Row(
                                modifier = Modifier.padding(12.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text("⚠️", fontSize = 16.sp)
                                Spacer(Modifier.width(8.dp))
                                Text(error, color = Color(0xFFD32F2F), fontSize = 13.sp, modifier = Modifier.weight(1f))
                                IconButton(onClick = { errorMessage = null }) {
                                    Icon(Icons.Default.Close, "Dismiss", tint = Color(0xFFD32F2F))
                                }
                            }
                        }
                    }
                }
                
                if (messages.isEmpty() && errorMessage == null) {
                    item {
                        Column(horizontalAlignment = Alignment.CenterHorizontally, modifier = Modifier.fillMaxWidth().padding(32.dp)) {
                            Text("👋", fontSize = 40.sp)
                            Spacer(Modifier.height(8.dp))
                            Text("Start the conversation!", fontWeight = FontWeight.Medium)
                            Text("Send a message to ${vendorName.replace("%20", " ")}", fontSize = 12.sp, color = Color.Gray)
                        }
                    }
                }
                items(messages) { msg ->
                    val isMe = msg.sender_type == "user"
                    DirectChatBubble(message = msg.message, isMe = isMe, time = msg.created_at?.takeLast(8)?.take(5) ?: "")
                }
                item { Spacer(Modifier.height(8.dp)) }
            }
        }
    }
}

@Composable
private fun DirectChatBubble(message: String, isMe: Boolean, time: String) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = if (isMe) Arrangement.End else Arrangement.Start
    ) {
        Column(horizontalAlignment = if (isMe) Alignment.End else Alignment.Start) {
            Surface(
                shape = RoundedCornerShape(
                    topStart = 16.dp,
                    topEnd = 16.dp,
                    bottomStart = if (isMe) 16.dp else 4.dp,
                    bottomEnd = if (isMe) 4.dp else 16.dp
                ),
                color = if (isMe) Color(0xFF2563EB) else Color.White,
                shadowElevation = 1.dp
            ) {
                Text(
                    message,
                    fontSize = 14.sp,
                    color = if (isMe) Color.White else Color.Black,
                    modifier = Modifier.padding(12.dp).widthIn(max = 260.dp)
                )
            }
            Text(time, fontSize = 10.sp, color = Color.Gray, modifier = Modifier.padding(top = 2.dp, start = 4.dp, end = 4.dp))
        }
    }
}
