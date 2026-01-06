@file:OptIn(ExperimentalMaterial3Api::class)

package com.itflow.app.ui.screens.vendor

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.expandVertically
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavController

data class VendorFAQ(
    val question: String,
    val answer: String,
    val category: String
)

@Composable
fun VendorFAQsScreen(
    navController: NavController
) {
    val faqs = listOf(
        VendorFAQ(
            "How do I add a new device for rent?",
            "Go to Dashboard → My Devices → Tap '+' button → Fill device details (name, category, specs, daily rate, photos) → Submit. Your device will be visible after admin approval.",
            "Devices"
        ),
        VendorFAQ(
            "How do I manage rental requests?",
            "Go to Rental Orders to view all requests. You can approve, reject, or mark rentals as completed. Use filters to sort by status (pending, active, completed).",
            "Rentals"
        ),
        VendorFAQ(
            "When do I receive payment?",
            "Payments are processed within 2-3 business days after the rental is completed and confirmed. Funds are transferred directly to your registered bank account.",
            "Payments"
        ),
        VendorFAQ(
            "How do I update my device pricing?",
            "Go to My Devices → Select the device → Edit → Update daily/weekly/monthly rates → Save. New rates apply to future bookings only.",
            "Devices"
        ),
        VendorFAQ(
            "What if a customer damages my device?",
            "Report immediately through the app with photos. Our support team will investigate and facilitate compensation. We recommend documenting device condition before/after rentals.",
            "Policy"
        ),
        VendorFAQ(
            "How do I list a property/workspace?",
            "Go to Dashboard → My Properties → Add Property → Enter details (type, location, capacity, amenities, pricing, photos) → Submit for approval.",
            "Properties"
        ),
        VendorFAQ(
            "How can I improve my visibility?",
            "Maintain high ratings, respond quickly to inquiries, keep device availability updated, add quality photos, and offer competitive pricing. Top-rated vendors get featured.",
            "Growth"
        ),
        VendorFAQ(
            "How do I communicate with customers?",
            "Use the in-app chat feature in each active booking. You'll receive notifications when customers message you. Quick responses improve your rating.",
            "Communication"
        ),
        VendorFAQ(
            "What are the commission fees?",
            "ITFlow charges a small commission on successful rentals. The exact percentage is shown in your payout details. No fees for cancelled or rejected bookings.",
            "Payments"
        ),
        VendorFAQ(
            "How do I handle rental extensions?",
            "When a customer requests an extension, you'll receive a notification. Review and approve from Rental Orders. Additional payment is auto-calculated and collected.",
            "Rentals"
        )
    )
    
    var expandedIndex by remember { mutableStateOf<Int?>(null) }
    var searchQuery by remember { mutableStateOf("") }
    
    val filteredFaqs = if (searchQuery.isEmpty()) faqs else {
        faqs.filter { 
            it.question.contains(searchQuery, ignoreCase = true) ||
            it.answer.contains(searchQuery, ignoreCase = true)
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0xFFF6F8FC))
    ) {
        // Gradient Header
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .background(
                    brush = Brush.verticalGradient(
                        colors = listOf(Color(0xFF1E40AF), Color(0xFF3B82F6))
                    )
                )
                .padding(20.dp)
        ) {
            Column {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    IconButton(
                        onClick = { navController.popBackStack() },
                        modifier = Modifier
                            .size(40.dp)
                            .background(Color.White.copy(alpha = 0.1f), CircleShape)
                    ) {
                        Icon(Icons.Default.ArrowBack, "Back", tint = Color.White)
                    }
                    Spacer(modifier = Modifier.width(12.dp))
                    Column {
                        Text("Vendor FAQs", fontSize = 20.sp, fontWeight = FontWeight.Bold, color = Color.White)
                        Text("Answers for vendors", fontSize = 12.sp, color = Color.White.copy(alpha = 0.7f))
                    }
                }
                
                Spacer(modifier = Modifier.height(16.dp))
                
                // Search
                OutlinedTextField(
                    value = searchQuery,
                    onValueChange = { searchQuery = it },
                    placeholder = { Text("Search FAQs...", color = Color.White.copy(alpha = 0.6f)) },
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(12.dp),
                    singleLine = true,
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = Color.White.copy(alpha = 0.5f),
                        unfocusedBorderColor = Color.White.copy(alpha = 0.3f),
                        focusedTextColor = Color.White,
                        unfocusedTextColor = Color.White,
                        cursorColor = Color.White
                    ),
                    leadingIcon = { Icon(Icons.Default.Search, null, tint = Color.White.copy(alpha = 0.7f)) },
                    trailingIcon = {
                        if (searchQuery.isNotEmpty()) {
                            IconButton(onClick = { searchQuery = "" }) {
                                Icon(Icons.Default.Clear, null, tint = Color.White.copy(alpha = 0.7f))
                            }
                        }
                    }
                )
            }
        }
        
        // Count
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Text("${filteredFaqs.size} questions", color = Color.Gray, fontSize = 13.sp)
        }
        
        // FAQ List
        LazyColumn(
            modifier = Modifier.padding(horizontal = 16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            itemsIndexed(filteredFaqs) { index, faq ->
                VendorFAQCard(
                    faq = faq,
                    index = index + 1,
                    isExpanded = expandedIndex == index,
                    onClick = { 
                        expandedIndex = if (expandedIndex == index) null else index 
                    }
                )
            }
            item { Spacer(modifier = Modifier.height(16.dp)) }
        }
    }
}

@Composable
private fun VendorFAQCard(
    faq: VendorFAQ,
    index: Int,
    isExpanded: Boolean,
    onClick: () -> Unit
) {
    val categoryColor = when (faq.category) {
        "Devices" -> Color(0xFF2563EB)
        "Rentals" -> Color(0xFF10B981)
        "Payments" -> Color(0xFFF59E0B)
        "Policy" -> Color(0xFFDC2626)
        "Properties" -> Color(0xFF8B5CF6)
        "Growth" -> Color(0xFF06B6D4)
        "Communication" -> Color(0xFFEC4899)
        else -> Color.Gray
    }
    
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clickable { onClick() },
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        elevation = CardDefaults.cardElevation(if (isExpanded) 4.dp else 2.dp)
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    modifier = Modifier.weight(1f),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    // Number badge
                    Box(
                        modifier = Modifier
                            .size(28.dp)
                            .background(categoryColor.copy(alpha = 0.1f), CircleShape),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            index.toString(),
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Bold,
                            color = categoryColor
                        )
                    }
                    Spacer(modifier = Modifier.width(12.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            faq.question,
                            fontWeight = FontWeight.SemiBold,
                            fontSize = 14.sp,
                            color = Color.Black
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        Surface(
                            shape = RoundedCornerShape(4.dp),
                            color = categoryColor.copy(alpha = 0.1f)
                        ) {
                            Text(
                                faq.category,
                                fontSize = 10.sp,
                                color = categoryColor,
                                fontWeight = FontWeight.Medium,
                                modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                            )
                        }
                    }
                }
                Icon(
                    if (isExpanded) Icons.Default.ExpandLess else Icons.Default.ExpandMore,
                    null,
                    tint = Color.Gray
                )
            }
            
            AnimatedVisibility(
                visible = isExpanded,
                enter = expandVertically(),
                exit = shrinkVertically()
            ) {
                Column {
                    Spacer(modifier = Modifier.height(12.dp))
                    Divider(color = Color(0xFFEEEEEE))
                    Spacer(modifier = Modifier.height(12.dp))
                    Row {
                        Icon(
                            Icons.Default.Lightbulb,
                            null,
                            tint = Color(0xFFF59E0B),
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            faq.answer,
                            fontSize = 13.sp,
                            color = Color.DarkGray,
                            lineHeight = 20.sp
                        )
                    }
                }
            }
        }
    }
}
