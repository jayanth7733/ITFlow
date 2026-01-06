package com.itflow.app.ui.screens.user

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavController
import com.itflow.app.network.*
import kotlinx.coroutines.launch

/* =========================================================
   MAIN SCREEN
   ========================================================= */

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun UserSupportScreen(
    navController: NavController
) {
    val scrollState = rememberScrollState()
    val scope = rememberCoroutineScope()
    
    // Dynamic tickets state
    var recentTickets by remember { mutableStateOf<List<SupportTicket>>(emptyList()) }
    var isLoadingTickets by remember { mutableStateOf(true) }
    
    // Load recent tickets
    LaunchedEffect(Unit) {
        val userId = SessionManager.userId ?: return@LaunchedEffect
        scope.launch {
            try {
                val response = ApiClient.apiService.getUserTickets(UserTicketsRequest(userId))
                if (response.isSuccessful && response.body()?.success == true) {
                    recentTickets = response.body()!!.tickets.take(3) // Show only 3 recent
                }
            } catch (_: Exception) {}
            isLoadingTickets = false
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0xFFF6F8FC))
            .verticalScroll(scrollState)
    ) {

        /* ---------- TOP BAR ---------- */
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = "Support Center",
                fontSize = 20.sp,
                fontWeight = FontWeight.Bold
            )
        }

        /* ---------- QUICK ACTIONS ---------- */
        Column(modifier = Modifier.padding(horizontal = 16.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                SupportCard(
                    icon = Icons.Default.SmartToy,
                    title = "Chat with AI",
                    bgColor = Color(0xFFDBEAFE),
                    modifier = Modifier.weight(1f)
                ) {
                    navController.navigate("user_chat_ai")
                }

                SupportCard(
                    icon = Icons.Default.HeadsetMic,
                    title = "Human Support",
                    bgColor = Color(0xFFD1FAE5),
                    modifier = Modifier.weight(1f)
                ) {
                    navController.navigate("user_human_support")
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                SupportCard(
                    icon = Icons.Default.QuestionAnswer,
                    title = "FAQs",
                    bgColor = Color(0xFFFFEDD5),
                    modifier = Modifier.weight(1f)
                ) {
                    navController.navigate("user_faqs")
                }

                SupportCard(
                    icon = Icons.Default.ReceiptLong,
                    title = "My Tickets",
                    bgColor = Color(0xFFEDE9FE),
                    modifier = Modifier.weight(1f)
                ) {
                    navController.navigate("user_tickets")
                }
            }
        }

        Spacer(modifier = Modifier.height(24.dp))

        /* ---------- RECENT TICKETS (DYNAMIC) ---------- */
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp),
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Text("Recent Tickets", fontWeight = FontWeight.Bold)
            Text(
                "View All",
                color = Color(0xFF2563EB),
                fontSize = 12.sp,
                modifier = Modifier.clickable {
                    navController.navigate("user_tickets")
                }
            )
        }

        Spacer(modifier = Modifier.height(12.dp))

        Column(modifier = Modifier.padding(horizontal = 16.dp)) {
            if (isLoadingTickets) {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(16.dp)
                ) {
                    Box(Modifier.fillMaxWidth().padding(24.dp), contentAlignment = Alignment.Center) {
                        CircularProgressIndicator(modifier = Modifier.size(24.dp))
                    }
                }
            } else if (recentTickets.isEmpty()) {
                // No tickets message
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(16.dp),
                    colors = CardDefaults.cardColors(containerColor = Color.White)
                ) {
                    Column(
                        modifier = Modifier.fillMaxWidth().padding(24.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Text("🎫", fontSize = 32.sp)
                        Spacer(modifier = Modifier.height(8.dp))
                        Text("No tickets yet", fontWeight = FontWeight.Medium, fontSize = 14.sp)
                        Text("Your support tickets will appear here", fontSize = 12.sp, color = Color.Gray)
                    }
                }
            } else {
                // Show dynamic tickets
                recentTickets.forEachIndexed { index, ticket ->
                    val statusColor = when (ticket.status.lowercase()) {
                        "open" -> Color(0xFFFF9800)
                        "in_progress" -> Color(0xFF2563EB)
                        "resolved" -> Color(0xFF10B981)
                        else -> Color.Gray
                    }
                    val statusText = when (ticket.status.lowercase()) {
                        "open" -> "Open"
                        "in_progress" -> "In Progress"
                        "resolved" -> "Resolved"
                        "closed" -> "Closed"
                        else -> ticket.status
                    }
                    
                    TicketItem(
                        ticketId = "#TK-${ticket.id}",
                        title = ticket.subject,
                        status = statusText,
                        statusColor = statusColor
                    ) {
                        navController.navigate("user_tickets")
                    }
                    
                    if (index < recentTickets.lastIndex) {
                        Spacer(modifier = Modifier.height(12.dp))
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(24.dp))

        /* ---------- FAQ ---------- */
        Text(
            text = "Frequently Asked Questions",
            fontWeight = FontWeight.Bold,
            modifier = Modifier.padding(horizontal = 16.dp)
        )

        Spacer(modifier = Modifier.height(12.dp))

        Column(modifier = Modifier.padding(horizontal = 16.dp)) {
            FAQItem("How to extend my rental?")
            FAQItem("What if device gets damaged?")
            FAQItem("Payment methods accepted")
            FAQItem("How does AI recommendation work?")
        }

        Spacer(modifier = Modifier.height(32.dp))
    }
}

/* =========================================================
   COMPONENTS
   ========================================================= */

@Composable
fun SupportCard(
    icon: ImageVector,
    title: String,
    bgColor: Color,
    modifier: Modifier = Modifier,
    onClick: () -> Unit
) {
    Card(
        modifier = modifier
            .height(110.dp)
            .shadow(4.dp, RoundedCornerShape(20.dp))
            .clickable { onClick() },
        shape = RoundedCornerShape(20.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(16.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            Box(
                modifier = Modifier
                    .size(42.dp)
                    .clip(CircleShape)
                    .background(bgColor),
                contentAlignment = Alignment.Center
            ) {
                Icon(icon, contentDescription = null)
            }
            Spacer(modifier = Modifier.height(10.dp))
            Text(title, fontSize = 12.sp)
        }
    }
}

@Composable
fun TicketItem(
    ticketId: String,
    title: String,
    status: String,
    statusColor: Color,
    onClick: () -> Unit
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .shadow(4.dp, RoundedCornerShape(16.dp))
            .clickable { onClick() },
        shape = RoundedCornerShape(16.dp)
    ) {
        Row(
            modifier = Modifier.padding(16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(ticketId, fontSize = 12.sp, color = Color.Gray)
                Spacer(modifier = Modifier.height(4.dp))
                Text(title, fontWeight = FontWeight.Medium)
            }
            Box(
                modifier = Modifier
                    .clip(RoundedCornerShape(20.dp))
                    .background(statusColor.copy(alpha = 0.15f))
                    .padding(horizontal = 10.dp, vertical = 4.dp)
            ) {
                Text(status, fontSize = 10.sp, color = statusColor)
            }
            Spacer(modifier = Modifier.width(8.dp))
            Icon(
                imageVector = Icons.Default.ChevronRight,
                contentDescription = null,
                tint = Color.Gray
            )
        }
    }
}

@Composable
fun FAQItem(question: String) {
    var expanded by remember { mutableStateOf(false) }

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .shadow(3.dp, RoundedCornerShape(16.dp))
            .clickable { expanded = !expanded },
        shape = RoundedCornerShape(16.dp)
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(question, fontSize = 13.sp)
                Icon(
                    imageVector = if (expanded)
                        Icons.Default.ExpandLess
                    else
                        Icons.Default.ExpandMore,
                    contentDescription = null
                )
            }
            if (expanded) {
                Spacer(modifier = Modifier.height(8.dp))
                Text(
                    text = "This section explains the process in detail.",
                    fontSize = 12.sp,
                    color = Color.Gray
                )
            }
        }
    }
    Spacer(modifier = Modifier.height(12.dp))
}
