package com.itflow.app.ui.screens.user

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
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

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun UserBundlePaymentScreen(
    navController: NavController
) {

    var selectedMethod by remember { mutableStateOf("UPI") }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0xFFF7F9FC))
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
                text = "Bundle Payment",
                fontSize = 18.sp,
                fontWeight = FontWeight.SemiBold
            )
        }

        /* ---------------- TOTAL AMOUNT ---------------- */

        Column(
            modifier = Modifier.fillMaxWidth(),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(
                text = "Total Amount",
                fontSize = 12.sp,
                color = Color.Gray
            )

            Text(
                text = "$56.00",
                fontSize = 28.sp,
                fontWeight = FontWeight.Bold
            )
        }

        Spacer(modifier = Modifier.height(24.dp))

        /* ---------------- SAVED METHODS ---------------- */

        BundleSectionHeader(title = "Saved Methods", action = "Manage")

        BundlePaymentOptionCard(
            title = "Visa •••• 4242",
            subtitle = "Card",
            badge = "Default",
            selected = selectedMethod == "CARD",
            onSelect = { selectedMethod = "CARD" }
        )

        BundlePaymentOptionCard(
            title = "user@paytm",
            subtitle = "UPI",
            selected = selectedMethod == "PAYTM",
            onSelect = { selectedMethod = "PAYTM" }
        )

        Spacer(modifier = Modifier.height(12.dp))

        /* ---------------- OTHER METHODS ---------------- */

        BundleSectionHeader(title = "Other Payment Methods")

        BundlePaymentOptionCard(
            title = "UPI / Wallet",
            subtitle = "Google Pay, PhonePe, Paytm",
            leadingIcon = Icons.Default.PhoneAndroid,
            selected = selectedMethod == "UPI",
            onSelect = { selectedMethod = "UPI" }
        )

        BundlePaymentOptionCard(
            title = "Credit / Debit Card",
            subtitle = "Visa, Mastercard, Amex",
            leadingIcon = Icons.Default.CreditCard,
            selected = selectedMethod == "CARD2",
            onSelect = { selectedMethod = "CARD2" }
        )

        BundlePaymentOptionCard(
            title = "Net Banking",
            subtitle = "All major banks",
            leadingIcon = Icons.Default.AccountBalance,
            selected = selectedMethod == "NET",
            onSelect = { selectedMethod = "NET" }
        )

        BundlePaymentOptionCard(
            title = "Corporate Billing",
            subtitle = "Postpaid Invoice",
            leadingIcon = Icons.Default.ReceiptLong,
            selected = selectedMethod == "CORPORATE",
            onSelect = { selectedMethod = "CORPORATE" }
        )

        Spacer(modifier = Modifier.weight(1f))

        /* ---------------- PAY BUTTON ---------------- */

        Button(
            onClick = {
                // TODO: Integrate payment gateway
            },
            modifier = Modifier
                .padding(16.dp)
                .fillMaxWidth()
                .height(54.dp),
            shape = RoundedCornerShape(16.dp),
            colors = ButtonDefaults.buttonColors(
                containerColor = Color(0xFF2962FF)
            )
        ) {
            Text(
                text = "Pay Now",
                fontSize = 16.sp,
                fontWeight = FontWeight.Bold,
                color = Color.White
            )
        }
    }
}

/* ---------------- COMPONENTS ---------------- */

@Composable
fun BundleSectionHeader(
    title: String,
    action: String? = null
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 8.dp),
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Text(text = title, fontSize = 14.sp, fontWeight = FontWeight.Medium)

        action?.let {
            Text(
                text = it,
                fontSize = 12.sp,
                color = Color(0xFF2962FF)
            )
        }
    }
}

@Composable
fun BundlePaymentOptionCard(
    title: String,
    subtitle: String,
    leadingIcon: ImageVector = Icons.Default.Payment,
    badge: String? = null,
    selected: Boolean,
    onSelect: () -> Unit
) {

    Card(
        modifier = Modifier
            .padding(horizontal = 16.dp, vertical = 6.dp)
            .fillMaxWidth()
            .shadow(4.dp, RoundedCornerShape(16.dp))
            .clickable { onSelect() },
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White)
    ) {

        Row(
            modifier = Modifier
                .padding(16.dp)
                .fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {

            Icon(
                imageVector = leadingIcon,
                contentDescription = null,
                tint = Color(0xFF2962FF),
                modifier = Modifier.size(32.dp)
            )

            Spacer(modifier = Modifier.width(12.dp))

            Column(modifier = Modifier.weight(1f)) {

                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(
                        text = title,
                        fontSize = 14.sp,
                        fontWeight = FontWeight.Medium
                    )

                    badge?.let {
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = it,
                            fontSize = 10.sp,
                            color = Color(0xFF2962FF),
                            modifier = Modifier
                                .clip(CircleShape)
                                .background(Color(0xFFE3F2FD))
                                .padding(horizontal = 8.dp, vertical = 2.dp)
                        )
                    }
                }

                Text(
                    text = subtitle,
                    fontSize = 12.sp,
                    color = Color.Gray
                )
            }

            RadioButton(
                selected = selected,
                onClick = onSelect
            )
        }
    }
}

