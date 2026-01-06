package com.itflow.app.ui.screens.user

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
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

@Composable
fun DeviceRentalPaymentScreen(
    navController: NavController,
    amount: String = "0.00"
) {
    var selectedMethod by remember { mutableStateOf("CARD") }
    var isProcessing by remember { mutableStateOf(false) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0xFFF8FAFC))
    ) {

        /* ---------- TOP BAR ---------- */
        Row(
            modifier = Modifier.fillMaxWidth().padding(16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(
                imageVector = Icons.Default.ArrowBack,
                contentDescription = "Back",
                modifier = Modifier.size(24.dp).clickable { navController.popBackStack() }
            )
            Spacer(modifier = Modifier.width(12.dp))
            Text("Payment", fontSize = 18.sp, fontWeight = FontWeight.SemiBold)
        }

        /* ---------- TOTAL ---------- */
        Column(
            modifier = Modifier.fillMaxWidth(),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text("Total Amount", fontSize = 12.sp, color = Color.Gray)
            Text("₹$amount", fontSize = 28.sp, fontWeight = FontWeight.Bold, color = Color(0xFF2563EB))
            Text("Device Rental", fontSize = 13.sp, color = Color.Gray)
        }

        Spacer(modifier = Modifier.height(16.dp))

        /* ---------- SAVED METHODS ---------- */
        DevicePaymentSectionHeader("Saved Methods", "Manage")

        DevicePaymentOption(
            title = "Visa •••• 4242",
            subtitle = "Card",
            badge = "Default",
            selected = selectedMethod == "CARD",
            onSelect = { selectedMethod = "CARD" }
        )

        DevicePaymentOption(
            title = "user@paytm",
            subtitle = "UPI",
            selected = selectedMethod == "PAYTM",
            onSelect = { selectedMethod = "PAYTM" }
        )

        Spacer(modifier = Modifier.height(8.dp))

        /* ---------- OTHER METHODS ---------- */
        DevicePaymentSectionHeader("Other Payment Methods")

        DevicePaymentOption(
            title = "UPI / Wallet",
            subtitle = "Google Pay, PhonePe, Paytm",
            leadingIcon = Icons.Default.PhoneAndroid,
            selected = selectedMethod == "UPI",
            onSelect = { selectedMethod = "UPI" }
        )

        DevicePaymentOption(
            title = "Credit / Debit Card",
            subtitle = "Visa, Mastercard, Amex",
            leadingIcon = Icons.Default.CreditCard,
            selected = selectedMethod == "CARD2",
            onSelect = { selectedMethod = "CARD2" }
        )

        DevicePaymentOption(
            title = "Net Banking",
            subtitle = "All major banks",
            leadingIcon = Icons.Default.AccountBalance,
            selected = selectedMethod == "NET",
            onSelect = { selectedMethod = "NET" }
        )

        Spacer(modifier = Modifier.weight(1f))

        /* ---------- PAY BUTTON ---------- */
        Button(
            onClick = {
                isProcessing = true
                // Navigate to confirmation after "payment"
                navController.navigate("device_booking_confirmed") {
                    popUpTo("device_details") { inclusive = true }
                }
            },
            modifier = Modifier.padding(16.dp).fillMaxWidth().height(54.dp),
            shape = RoundedCornerShape(16.dp),
            colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF2563EB)),
            enabled = !isProcessing
        ) {
            if (isProcessing) {
                CircularProgressIndicator(color = Color.White, strokeWidth = 2.dp, modifier = Modifier.size(20.dp))
            } else {
                Text("Pay ₹$amount", fontWeight = FontWeight.Bold, color = Color.White)
            }
        }
    }
}

@Composable
private fun DevicePaymentSectionHeader(title: String, action: String? = null) {
    Row(
        modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 8.dp),
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Text(title, fontWeight = FontWeight.Medium)
        action?.let { Text(it, fontSize = 12.sp, color = Color(0xFF2563EB)) }
    }
}

@Composable
private fun DevicePaymentOption(
    title: String,
    subtitle: String,
    leadingIcon: ImageVector = Icons.Default.Payment,
    badge: String? = null,
    selected: Boolean,
    onSelect: () -> Unit
) {
    Card(
        modifier = Modifier.padding(horizontal = 16.dp, vertical = 6.dp).fillMaxWidth()
            .shadow(4.dp, RoundedCornerShape(16.dp)).clickable { onSelect() },
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White)
    ) {
        Row(modifier = Modifier.padding(16.dp), verticalAlignment = Alignment.CenterVertically) {
            Icon(leadingIcon, contentDescription = null, tint = Color(0xFF2563EB), modifier = Modifier.size(32.dp))
            Spacer(modifier = Modifier.width(12.dp))
            Column(modifier = Modifier.weight(1f)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(title, fontWeight = FontWeight.Medium)
                    badge?.let {
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(it, fontSize = 10.sp, color = Color(0xFF2563EB),
                            modifier = Modifier.clip(CircleShape).background(Color(0xFFE0E7FF))
                                .padding(horizontal = 8.dp, vertical = 2.dp))
                    }
                }
                Text(subtitle, fontSize = 12.sp, color = Color.Gray)
            }
            RadioButton(selected = selected, onClick = onSelect)
        }
    }
}
