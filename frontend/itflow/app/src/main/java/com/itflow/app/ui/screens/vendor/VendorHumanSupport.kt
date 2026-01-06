@file:OptIn(ExperimentalMaterial3Api::class)

package com.itflow.app.ui.screens.vendor

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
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
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavController
import com.itflow.app.network.*
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

/**
 * Vendor Human Support - Chat with users who have booked devices/spaces
 */
@Composable
fun VendorHumanSupportScreen(navController: NavController) {
    var contacts by remember { mutableStateOf<List<VendorChatContact>>(emptyList()) }
    var isLoading by remember { mutableStateOf(true) }
    var selectedUser by remember { mutableStateOf<VendorChatContact?>(null) }
    
    val scope = rememberCoroutineScope()
    
    fun loadContacts() {
        val vendorId = SessionManager.vendorId ?: return
        isLoading = true
        scope.launch {
            try {
                val response = ApiClient.apiService.getVendorChatContacts(VendorIdRequest(vendorId))
                if (response.isSuccessful && response.body()?.success == true) {
                    contacts = response.body()!!.contacts
                }
            } catch (_: Exception) {}
            isLoading = false
        }
    }
    
    LaunchedEffect(Unit) { loadContacts() }
    
    if (selectedUser != null) {
        // Show chat screen
        VendorChatScreen(
            user = selectedUser!!,
            onBack = { selectedUser = null; loadContacts() }
        )
    } else {
        // Show contacts list
        Scaffold(
            topBar = {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(
                            brush = Brush.verticalGradient(
                                colors = listOf(Color(0xFF1E40AF), Color(0xFF3B82F6))
                            )
                        )
                        .padding(16.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        IconButton(
                            onClick = { navController.popBackStack() },
                            modifier = Modifier
                                .size(40.dp)
                                .background(Color.White.copy(alpha = 0.1f), CircleShape)
                        ) {
                            Icon(Icons.Default.ArrowBack, "Back", tint = Color.White)
                        }
                        Spacer(modifier = Modifier.width(12.dp))
                        Icon(
                            Icons.Default.HeadsetMic,
                            null,
                            tint = Color.White,
                            modifier = Modifier.size(28.dp)
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Column {
                            Text(
                                "Customer Support",
                                fontSize = 18.sp,
                                fontWeight = FontWeight.Bold,
                                color = Color.White
                            )
                            Text(
                                "Chat with your customers",
                                fontSize = 12.sp,
                                color = Color.White.copy(alpha = 0.7f)
                            )
                        }
                    }
                }
            },
            containerColor = Color(0xFFF8FAFF)
        ) { padding ->
            Column(Modifier.fillMaxSize().padding(padding)) {
                if (isLoading) {
                    Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                        CircularProgressIndicator(color = Color(0xFF2563EB))
                    }
                } else if (contacts.isEmpty()) {
                    Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                        Column(horizontalAlignment = Alignment.CenterHorizontally, modifier = Modifier.padding(32.dp)) {
                            Text("💬", fontSize = 56.sp)
                            Spacer(Modifier.height(12.dp))
                            Text("No active customers", fontWeight = FontWeight.Bold, fontSize = 18.sp)
                            Text("Chat with customers who have booked your devices or spaces", fontSize = 13.sp, color = Color.Gray, modifier = Modifier.padding(horizontal = 24.dp))
                        }
                    }
                } else {
                    Text(
                        "Select a customer to chat",
                        fontSize = 13.sp,
                        color = Color.Gray,
                        modifier = Modifier.padding(16.dp)
                    )
                    LazyColumn {
                        items(contacts) { contact ->
                            UserContactCard(contact) { selectedUser = contact }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun UserContactCard(contact: VendorChatContact, onClick: () -> Unit) {
    Card(
        modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 6.dp).clickable { onClick() },
        shape = RoundedCornerShape(14.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White)
    ) {
        Row(Modifier.padding(16.dp), verticalAlignment = Alignment.CenterVertically) {
            Box(
                modifier = Modifier.size(48.dp).clip(CircleShape).background(Color(0xFFE8F5E9)),
                contentAlignment = Alignment.Center
            ) {
                Icon(Icons.Default.Person, null, tint = Color(0xFF2E7D32), modifier = Modifier.size(24.dp))
            }
            Spacer(Modifier.width(12.dp))
            Column(Modifier.weight(1f)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(contact.full_name, fontWeight = FontWeight.Bold, fontSize = 15.sp)
                    if (contact.unread_count > 0) {
                        Spacer(Modifier.width(8.dp))
                        Surface(shape = CircleShape, color = Color(0xFF2563EB)) {
                            Text("${contact.unread_count}", fontSize = 11.sp, color = Color.White, modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp))
                        }
                    }
                }
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        if (contact.booking_type == "device") Icons.Default.Devices else Icons.Default.MeetingRoom,
                        null, modifier = Modifier.size(12.dp), tint = Color.Gray
                    )
                    Spacer(Modifier.width(4.dp))
                    Text(contact.item_name ?: "", fontSize = 12.sp, color = Color.Gray)
                }
                if (!contact.last_message.isNullOrBlank()) {
                    Text(contact.last_message, fontSize = 12.sp, color = Color.Gray, maxLines = 1, overflow = TextOverflow.Ellipsis)
                }
            }
            Icon(Icons.Default.ChevronRight, null, tint = Color.Gray)
        }
    }
}

@Composable
private fun VendorChatScreen(user: VendorChatContact, onBack: () -> Unit) {
    var messages by remember { mutableStateOf<List<ChatMessage>>(emptyList()) }
    var messageText by remember { mutableStateOf("") }
    var isLoading by remember { mutableStateOf(true) }
    var isSending by remember { mutableStateOf(false) }
    
    val scope = rememberCoroutineScope()
    val listState = rememberLazyListState()
    val vendorId = SessionManager.vendorId ?: 0
    
    fun loadMessages() {
        scope.launch {
            try {
                val response = ApiClient.apiService.getChatMessages(
                    GetChatMessagesRequest(user.user_id, vendorId, "vendor")
                )
                if (response.isSuccessful && response.body()?.success == true) {
                    messages = response.body()!!.messages
                }
            } catch (_: Exception) {}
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
                        sender_type = "vendor",
                        sender_id = vendorId,
                        receiver_type = "user",
                        receiver_id = user.user_id,
                        message = msg
                    )
                )
                if (response.isSuccessful && response.body()?.success == true) {
                    loadMessages()
                    delay(100)
                    listState.animateScrollToItem(messages.size)
                }
            } catch (_: Exception) {}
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
                        Text(user.full_name, fontWeight = FontWeight.Bold, fontSize = 16.sp)
                        Text(user.item_name ?: "", fontSize = 12.sp, color = Color.Gray)
                    }
                },
                navigationIcon = {
                    IconButton(onClick = onBack) {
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
                    placeholder = { Text("Type your message...", color = Color.Gray) },
                    shape = RoundedCornerShape(24.dp),
                    modifier = Modifier.weight(1f).height(52.dp),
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
                if (messages.isEmpty()) {
                    item {
                        Column(horizontalAlignment = Alignment.CenterHorizontally, modifier = Modifier.fillMaxWidth().padding(32.dp)) {
                            Text("👋", fontSize = 40.sp)
                            Spacer(Modifier.height(8.dp))
                            Text("Start the conversation!", fontWeight = FontWeight.Medium)
                            Text("Send a message to ${user.full_name}", fontSize = 12.sp, color = Color.Gray)
                        }
                    }
                }
                items(messages) { msg ->
                    val isMe = msg.sender_type == "vendor"
                    VendorChatBubble(message = msg.message, isMe = isMe, time = msg.created_at?.takeLast(8)?.take(5) ?: "")
                }
                item { Spacer(Modifier.height(8.dp)) }
            }
        }
    }
}

@Composable
private fun VendorChatBubble(message: String, isMe: Boolean, time: String) {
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
