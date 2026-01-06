package com.itflow.app.ui.screens.user

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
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

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun UserNotificationScreen(
    navController: NavController
) {

    var emailNotification by remember { mutableStateOf(true) }
    var smsNotification by remember { mutableStateOf(false) }
    var pushNotification by remember { mutableStateOf(true) }
    var rentalReminder by remember { mutableStateOf(true) }
    var paymentAlerts by remember { mutableStateOf(true) }
    var promotionsOffers by remember { mutableStateOf(false) }

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Text(
                        text = "Notifications",
                        fontSize = 18.sp,
                        fontWeight = FontWeight.SemiBold
                    )
                },
                navigationIcon = {
                    IconButton(onClick = { navController.popBackStack() }) {
                        Icon(
                            imageVector = Icons.Default.ArrowBack,
                            contentDescription = "Back"
                        )
                    }
                }
            )
        },
        containerColor = Color(0xFFF6F7FB)
    ) { padding ->

        Column(
            modifier = Modifier
                .padding(padding)
                .padding(16.dp)
        ) {

            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .shadow(6.dp, RoundedCornerShape(16.dp)),
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = Color.White)
            ) {

                Column(
                    modifier = Modifier.padding(16.dp)
                ) {

                    NotificationItem(
                        title = "Email Notifications",
                        subtitle = "Receive updates via email",
                        checked = emailNotification,
                        onCheckedChange = { emailNotification = it }
                    )

                    NotificationItem(
                        title = "SMS Notifications",
                        subtitle = "Receive text messages",
                        checked = smsNotification,
                        onCheckedChange = { smsNotification = it }
                    )

                    NotificationItem(
                        title = "Push Notifications",
                        subtitle = "Receive app notifications",
                        checked = pushNotification,
                        onCheckedChange = { pushNotification = it }
                    )

                    NotificationItem(
                        title = "Rental Reminders",
                        subtitle = "Get reminded before rental ends",
                        checked = rentalReminder,
                        onCheckedChange = { rentalReminder = it }
                    )

                    NotificationItem(
                        title = "Payment Alerts",
                        subtitle = "Notifications for payments",
                        checked = paymentAlerts,
                        onCheckedChange = { paymentAlerts = it }
                    )

                    NotificationItem(
                        title = "Promotions & Offers",
                        subtitle = "Receive special deals",
                        checked = promotionsOffers,
                        onCheckedChange = { promotionsOffers = it }
                    )
                }
            }
        }
    }
}

/* ---------------- REUSABLE ITEM ---------------- */

@Composable
fun NotificationItem(
    title: String,
    subtitle: String,
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit
) {

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 10.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {

        Column(
            modifier = Modifier.weight(1f)
        ) {
            Text(
                text = title,
                fontSize = 15.sp,
                fontWeight = FontWeight.Medium
            )
            Text(
                text = subtitle,
                fontSize = 12.sp,
                color = Color.Gray
            )
        }

        Switch(
            checked = checked,
            onCheckedChange = onCheckedChange
        )
    }
}

