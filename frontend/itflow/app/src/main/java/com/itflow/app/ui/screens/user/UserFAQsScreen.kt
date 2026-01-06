@file:OptIn(ExperimentalMaterial3Api::class)

package com.itflow.app.ui.screens.user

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

data class FAQ(
    val question: String,
    val answer: String,
    val category: String
)

@Composable
fun UserFAQsScreen(
    navController: NavController
) {
    val faqs = listOf(
        FAQ(
            "How do I rent a device?",
            "Browse available devices in the Explore section, select your desired device, choose rental dates, and complete the payment. You'll receive confirmation and pickup/delivery details.",
            "Rentals"
        ),
        FAQ(
            "How can I extend my rental period?",
            "Go to My Bookings → Select your active rental → Tap 'Extend Rental' → Choose new end date → Complete additional payment. Extensions are subject to availability.",
            "Rentals"
        ),
        FAQ(
            "What happens if a device gets damaged?",
            "Report damage immediately through the app. Minor wear is covered, but significant damage may incur repair costs. We recommend handling devices with care and reporting issues promptly.",
            "Policy"
        ),
        FAQ(
            "What payment methods are accepted?",
            "We accept UPI, Credit/Debit Cards, Net Banking, and popular wallets like Paytm and PhonePe. All payments are secured with industry-standard encryption.",
            "Payments"
        ),
        FAQ(
            "How does AI recommendation work?",
            "Our AI analyzes your requirements (project type, budget, duration) and suggests optimal devices based on specifications, availability, pricing, and vendor ratings.",
            "Features"
        ),
        FAQ(
            "Can I cancel my booking?",
            "Yes! Cancel from My Bookings before the rental starts for a full refund. Cancellations after pickup may incur charges. Check our cancellation policy for details.",
            "Policy"
        ),
        FAQ(
            "How do I contact the vendor?",
            "Use the 'Chat with Vendor' button in your active booking to message them directly. You can discuss pickup details, ask questions, or coordinate returns.",
            "Communication"
        ),
        FAQ(
            "What if I receive a defective device?",
            "Report it within 24 hours through the app. We'll arrange a replacement or full refund. Take photos as proof when you receive the device.",
            "Policy"
        ),
        FAQ(
            "How do I rate my experience?",
            "After your rental is complete, go to My Bookings → Completed → Tap 'Rate Experience' to leave a star rating and review for the vendor.",
            "Features"
        ),
        FAQ(
            "How do I book a workspace or meeting room?",
            "Go to Rent Spaces → Browse available properties → Select your preferred space → Choose date and time → Complete booking. Confirmation will be sent instantly.",
            "Spaces"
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
                        Text("FAQs", fontSize = 20.sp, fontWeight = FontWeight.Bold, color = Color.White)
                        Text("Find answers to common questions", fontSize = 12.sp, color = Color.White.copy(alpha = 0.7f))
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
        
        // FAQ Categories Quick Filter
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
                FAQCard(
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
private fun FAQCard(
    faq: FAQ,
    index: Int,
    isExpanded: Boolean,
    onClick: () -> Unit
) {
    val categoryColor = when (faq.category) {
        "Rentals" -> Color(0xFF2563EB)
        "Policy" -> Color(0xFFDC2626)
        "Payments" -> Color(0xFF10B981)
        "Features" -> Color(0xFF8B5CF6)
        "Communication" -> Color(0xFFF59E0B)
        "Spaces" -> Color(0xFF06B6D4)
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
