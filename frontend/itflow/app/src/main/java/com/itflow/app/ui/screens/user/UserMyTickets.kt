package com.itflow.app.ui.screens.user

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.ChevronRight
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavController

/* ---------------- MODELS ---------------- */

enum class TicketStatus { OPEN, IN_PROGRESS, PENDING, RESOLVED }
enum class TicketPriority { HIGH, MEDIUM, LOW }

data class Ticket(
    val id: String,
    val title: String,
    val date: String,
    val priority: TicketPriority,
    val status: TicketStatus
)

/* ---------------- SCREEN ---------------- */

@Composable
fun UserMyTicketsScreen(
    navController: NavController
) {

    var selectedTab by remember { mutableStateOf("All") }

    val tickets = listOf(
        Ticket("#TK-8829", "Laptop Overheating", "Today, 10:30 AM", TicketPriority.HIGH, TicketStatus.IN_PROGRESS),
        Ticket("#TK-8821", "Network Configuration", "Yesterday", TicketPriority.MEDIUM, TicketStatus.RESOLVED),
        Ticket("#TK-8815", "Software Installation", "Oct 24, 2023", TicketPriority.LOW, TicketStatus.PENDING),
        Ticket("#TK-8809", "Device Replacement", "Oct 22, 2023", TicketPriority.HIGH, TicketStatus.RESOLVED)
    )

    val filteredTickets = when (selectedTab) {
        "Open" -> tickets.filter { it.status != TicketStatus.RESOLVED }
        "Resolved" -> tickets.filter { it.status == TicketStatus.RESOLVED }
        else -> tickets
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0xFFF6F8FC))
    ) {

        /* ---------- HEADER ---------- */

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {

            Icon(
                imageVector = Icons.Default.ArrowBack,
                contentDescription = "Back",
                modifier = Modifier.clickable {
                    navController.popBackStack()
                }
            )

            Spacer(modifier = Modifier.width(12.dp))

            Text(
                text = "My Tickets",
                fontSize = 18.sp,
                fontWeight = FontWeight.SemiBold
            )
        }

        /* ---------- TABS (FIXED) ---------- */

        Row(
            modifier = Modifier
                .padding(horizontal = 16.dp)
                .background(Color.White, RoundedCornerShape(20.dp))
                .padding(4.dp)
                .fillMaxWidth()
        ) {

            TicketTab("All", selectedTab) { selectedTab = it }
            TicketTab("Open", selectedTab) { selectedTab = it }
            TicketTab("Resolved", selectedTab) { selectedTab = it }
        }

        Spacer(modifier = Modifier.height(12.dp))

        /* ---------- LIST ---------- */

        LazyColumn(
            modifier = Modifier.padding(horizontal = 16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            items(filteredTickets) { ticket ->
                TicketCard(ticket)
            }
        }
    }
}

/* ---------------- TAB ITEM (FIXED weight) ---------------- */

@Composable
fun RowScope.TicketTab(
    title: String,
    selectedTab: String,
    onClick: (String) -> Unit
) {
    val selected = title == selectedTab

    Box(
        modifier = Modifier
            .weight(1f)
            .clickable { onClick(title) }
            .background(
                if (selected) Color(0xFFF1F4FF) else Color.Transparent,
                RoundedCornerShape(16.dp)
            )
            .padding(vertical = 8.dp),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = title,
            fontSize = 13.sp,
            fontWeight = if (selected) FontWeight.SemiBold else FontWeight.Normal,
            color = Color(0xFF2F3A5F)
        )
    }
}

/* ---------------- CARD ---------------- */

@Composable
fun TicketCard(ticket: Ticket) {

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .shadow(3.dp, RoundedCornerShape(16.dp))
            .background(Color.White, RoundedCornerShape(16.dp))
            .padding(16.dp)
    ) {

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween
        ) {

            Text(ticket.id, fontSize = 12.sp, color = Color.Gray)

            Row {
                PriorityChip(ticket.priority)
                Spacer(modifier = Modifier.width(6.dp))
                StatusChip(ticket.status)
            }
        }

        Spacer(modifier = Modifier.height(8.dp))

        Text(
            text = ticket.title,
            fontSize = 15.sp,
            fontWeight = FontWeight.SemiBold
        )

        Spacer(modifier = Modifier.height(4.dp))

        Text(
            text = ticket.date,
            fontSize = 12.sp,
            color = Color.Gray
        )

        Icon(
            imageVector = Icons.Filled.ChevronRight,
            contentDescription = null,
            tint = Color.Gray,
            modifier = Modifier.align(Alignment.End)
        )
    }
}

/* ---------------- CHIPS ---------------- */

@Composable
fun PriorityChip(priority: TicketPriority) {

    val bg = when (priority) {
        TicketPriority.HIGH -> Color(0xFFFFEAEA)
        TicketPriority.MEDIUM -> Color(0xFFFFF1D6)
        TicketPriority.LOW -> Color(0xFFEAF3FF)
    }

    Box(
        modifier = Modifier
            .background(bg, RoundedCornerShape(12.dp))
            .padding(horizontal = 8.dp, vertical = 4.dp)
    ) {
        Text(priority.name.lowercase().replaceFirstChar { it.uppercaseChar() }, fontSize = 11.sp)
    }
}

@Composable
fun StatusChip(status: TicketStatus) {

    val (text, bg) = when (status) {
        TicketStatus.RESOLVED -> "Resolved" to Color(0xFFE8F7EF)
        TicketStatus.IN_PROGRESS -> "In Progress" to Color(0xFFFFF0E0)
        TicketStatus.PENDING -> "Pending" to Color(0xFFEFF2F7)
        TicketStatus.OPEN -> "Open" to Color(0xFFEFF2F7)
    }

    Box(
        modifier = Modifier
            .background(bg, RoundedCornerShape(12.dp))
            .padding(horizontal = 8.dp, vertical = 4.dp)
    ) {
        Text(text, fontSize = 11.sp)
    }
}

