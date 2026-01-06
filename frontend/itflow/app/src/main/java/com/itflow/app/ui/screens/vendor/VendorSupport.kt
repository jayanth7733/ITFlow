@file:OptIn(ExperimentalMaterial3Api::class)

package com.itflow.app.ui.screens.vendor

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
   VENDOR SUPPORT SCREEN
   ========================================================= */

@Composable
fun VendorSupportScreen(
    navController: NavController
) {
    val scrollState = rememberScrollState()
    val scope = rememberCoroutineScope()
    
    // Dynamic tickets state - tickets FROM users TO this vendor
    var recentTickets by remember { mutableStateOf<List<SupportTicket>>(emptyList()) }
    var isLoadingTickets by remember { mutableStateOf(true) }
    
    // Load recent tickets from users
    LaunchedEffect(Unit) {
        val vendorId = SessionManager.vendorId ?: return@LaunchedEffect
        scope.launch {
            try {
                val response = ApiClient.apiService.getVendorTickets(VendorTicketsRequest(vendorId))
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

        /* ---------------- TOP BAR ---------------- */
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(
                imageVector = Icons.Default.ArrowBack,
                contentDescription = "Back",
                modifier = Modifier
                    .size(24.dp)
                    .clickable { navController.popBackStack() }
            )
            Spacer(modifier = Modifier.width(12.dp))
            Text(
                text = "Vendor Support",
                fontSize = 18.sp,
                fontWeight = FontWeight.SemiBold
            )
        }

        /* ---------------- QUICK ACTIONS ---------------- */
        Column(modifier = Modifier.padding(horizontal = 16.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                VendorSupportCard(
                    icon = Icons.Default.SmartToy,
                    title = "Chat with AI",
                    bgColor = Color(0xFFDBEAFE),
                    modifier = Modifier.weight(1f)
                ) {
                    navController.navigate("vendor_chat_ai")
                }

                VendorSupportCard(
                    icon = Icons.Default.HeadsetMic,
                    title = "Human Support",
                    bgColor = Color(0xFFD1FAE5),
                    modifier = Modifier.weight(1f)
                ) {
                    navController.navigate("vendor_human_support")
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                VendorSupportCard(
                    icon = Icons.Default.QuestionAnswer,
                    title = "FAQs",
                    bgColor = Color(0xFFFFEDD5),
                    modifier = Modifier.weight(1f)
                ) {
                    navController.navigate("vendor_faqs")
                }

                VendorSupportCard(
                    icon = Icons.Default.ReceiptLong,
                    title = "Customer Tickets",
                    bgColor = Color(0xFFEDE9FE),
                    modifier = Modifier.weight(1f)
                ) {
                    navController.navigate("vendor_tickets")
                }
            }
        }

        Spacer(modifier = Modifier.height(24.dp))

        /* ---------------- RECENT CUSTOMER TICKETS (DYNAMIC) ---------------- */
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp),
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Text(
                text = "Customer Tickets",
                fontWeight = FontWeight.Bold
            )
            Text(
                text = "View All",
                fontSize = 12.sp,
                color = Color(0xFF2563EB),
                modifier = Modifier.clickable {
                    navController.navigate("vendor_tickets")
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
                        Text("No tickets", fontWeight = FontWeight.Medium, fontSize = 14.sp)
                        Text("Customer support tickets will appear here", fontSize = 12.sp, color = Color.Gray)
                    }
                }
            } else {
                // Show dynamic tickets from users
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
                    
                    VendorTicketItem(
                        ticketId = "#TK-${ticket.id}",
                        title = ticket.subject,
                        userName = ticket.user_name ?: "Customer",
                        status = statusText,
                        statusColor = statusColor
                    ) {
                        navController.navigate("vendor_tickets")
                    }
                    
                    if (index < recentTickets.lastIndex) {
                        Spacer(modifier = Modifier.height(12.dp))
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(24.dp))

        /* ---------------- FAQ ---------------- */
        Text(
            text = "Frequently Asked Questions",
            fontWeight = FontWeight.Bold,
            modifier = Modifier.padding(horizontal = 16.dp)
        )

        Spacer(modifier = Modifier.height(12.dp))

        Column(modifier = Modifier.padding(horizontal = 16.dp)) {
            VendorFAQItem("How to respond to customer tickets?")
            VendorFAQItem("What if a rented device is damaged?")
            VendorFAQItem("How long does engineer support take?")
            VendorFAQItem("How does AI support work?")
        }

        Spacer(modifier = Modifier.height(32.dp))
    }
}

/* =========================================================
   SUPPORT CARD
   ========================================================= */

@Composable
private fun VendorSupportCard(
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
            Text(text = title, fontSize = 12.sp)
        }
    }
}

/* =========================================================
   TICKET ITEM
   ========================================================= */

@Composable
private fun VendorTicketItem(
    ticketId: String,
    title: String,
    userName: String,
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
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(ticketId, fontSize = 12.sp, color = Color.Gray)
                    Spacer(modifier = Modifier.width(8.dp))
                    Text("• $userName", fontSize = 11.sp, color = Color(0xFF2563EB))
                }
                Spacer(modifier = Modifier.height(4.dp))
                Text(title, fontWeight = FontWeight.Medium)
            }
            Box(
                modifier = Modifier
                    .clip(RoundedCornerShape(20.dp))
                    .background(statusColor.copy(alpha = 0.15f))
                    .padding(horizontal = 10.dp, vertical = 4.dp)
            ) {
                Text(text = status, fontSize = 10.sp, color = statusColor)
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

/* =========================================================
   FAQ ITEM
   ========================================================= */

@Composable
private fun VendorFAQItem(question: String) {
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
                Text(text = question, fontSize = 13.sp)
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
