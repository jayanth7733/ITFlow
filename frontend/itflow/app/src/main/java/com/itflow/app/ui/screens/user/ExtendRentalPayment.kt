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
import com.itflow.app.network.*
import kotlinx.coroutines.launch
import java.time.LocalDate
import java.time.format.DateTimeFormatter

@Composable
fun ExtendRentalPaymentScreen(
    navController: NavController,
    amount: String = "0.00",
    rentalId: Int = 0,
    days: Int = 1
) {
    var selectedMethod by remember { mutableStateOf("CARD") }
    var isProcessing by remember { mutableStateOf(false) }
    var errorMessage by remember { mutableStateOf("") }
    
    val scope = rememberCoroutineScope()

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0xFFF8FAFC))
    ) {

        /* ---------- TOP BAR ---------- */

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
                text = "Payment",
                fontSize = 18.sp,
                fontWeight = FontWeight.SemiBold
            )
        }

        /* ---------- TOTAL ---------- */

        Column(
            modifier = Modifier.fillMaxWidth(),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text("Extension Amount", fontSize = 12.sp, color = Color.Gray)
            Text("₹$amount", fontSize = 28.sp, fontWeight = FontWeight.Bold, color = Color(0xFF2563EB))
            Text("for $days additional day(s)", fontSize = 13.sp, color = Color.Gray)
        }

        Spacer(modifier = Modifier.height(12.dp))
        
        // Error message
        if (errorMessage.isNotEmpty()) {
            Card(
                modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp),
                colors = CardDefaults.cardColors(containerColor = Color(0xFFFFEBEE))
            ) {
                Row(modifier = Modifier.padding(12.dp)) {
                    Text("⚠️ $errorMessage", color = Color(0xFFD32F2F), fontSize = 13.sp)
                }
            }
            Spacer(modifier = Modifier.height(8.dp))
        }

        /* ---------- SAVED METHODS ---------- */

        ExtendPaymentSectionHeader("Saved Methods", "Manage")

        ExtendPaymentOption(
            title = "Visa •••• 4242",
            subtitle = "Card",
            badge = "Default",
            selected = selectedMethod == "CARD",
            onSelect = { selectedMethod = "CARD" }
        )

        ExtendPaymentOption(
            title = "user@paytm",
            subtitle = "UPI",
            selected = selectedMethod == "PAYTM",
            onSelect = { selectedMethod = "PAYTM" }
        )

        Spacer(modifier = Modifier.height(8.dp))

        /* ---------- OTHER METHODS ---------- */

        ExtendPaymentSectionHeader("Other Payment Methods")

        ExtendPaymentOption(
            title = "UPI / Wallet",
            subtitle = "Google Pay, PhonePe, Paytm",
            leadingIcon = Icons.Default.PhoneAndroid,
            selected = selectedMethod == "UPI",
            onSelect = { selectedMethod = "UPI" }
        )

        ExtendPaymentOption(
            title = "Credit / Debit Card",
            subtitle = "Visa, Mastercard, Amex",
            leadingIcon = Icons.Default.CreditCard,
            selected = selectedMethod == "CARD2",
            onSelect = { selectedMethod = "CARD2" }
        )

        ExtendPaymentOption(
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
                if (rentalId > 0) {
                    isProcessing = true
                    errorMessage = ""
                    scope.launch {
                        try {
                            val userId = SessionManager.userId ?: 0
                            // Get current rental end date and extend
                            val rentalsResponse = ApiClient.apiService.getUserRentals(
                                UserRentalsRequest(user_id = userId)
                            )
                            val rental = rentalsResponse.body()?.rentals?.find { it.id == rentalId }
                            if (rental != null) {
                                val currentEnd = LocalDate.parse(rental.end_date.take(10), DateTimeFormatter.ISO_LOCAL_DATE)
                                val newEnd = currentEnd.plusDays(days.toLong())
                                val newEndDate = newEnd.format(DateTimeFormatter.ISO_LOCAL_DATE)
                                
                                val response = ApiClient.apiService.extendRental(
                                    ExtendRentalRequest(rentalId, userId, newEndDate)
                                )
                                if (response.isSuccessful && response.body()?.success == true) {
                                    // Success - navigate to confirmation
                                    navController.navigate("user_extend_confirmed") {
                                        popUpTo("user_active_rentals") { inclusive = false }
                                    }
                                } else {
                                    errorMessage = response.body()?.message ?: "Failed to extend rental"
                                }
                            } else {
                                errorMessage = "Rental not found"
                            }
                        } catch (e: Exception) {
                            errorMessage = "Error: ${e.message}"
                        } finally {
                            isProcessing = false
                        }
                    }
                }
            },
            modifier = Modifier
                .padding(16.dp)
                .fillMaxWidth()
                .height(54.dp),
            shape = RoundedCornerShape(16.dp),
            colors = ButtonDefaults.buttonColors(
                containerColor = Color(0xFF2563EB)
            ),
            enabled = !isProcessing
        ) {
            if (isProcessing) {
                CircularProgressIndicator(color = Color.White, strokeWidth = 2.dp, modifier = Modifier.size(20.dp))
            } else {
                Text(
                    text = "Pay ₹$amount",
                    fontWeight = FontWeight.Bold,
                    color = Color.White
                )
            }
        }
    }
}

/* ---------- PRIVATE COMPONENTS ---------- */

@Composable
private fun ExtendPaymentSectionHeader(
    title: String,
    action: String? = null
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 8.dp),
        horizontalArrangement = Arrangement.SpaceBetween
    ) {

        Text(title, fontWeight = FontWeight.Medium)

        action?.let {
            Text(it, fontSize = 12.sp, color = Color(0xFF2563EB))
        }
    }
}

@Composable
private fun ExtendPaymentOption(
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
            modifier = Modifier.padding(16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {

            Icon(
                imageVector = leadingIcon,
                contentDescription = null,
                tint = Color(0xFF2563EB),
                modifier = Modifier.size(32.dp)
            )

            Spacer(modifier = Modifier.width(12.dp))

            Column(modifier = Modifier.weight(1f)) {

                Row(verticalAlignment = Alignment.CenterVertically) {

                    Text(title, fontWeight = FontWeight.Medium)

                    badge?.let {
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = it,
                            fontSize = 10.sp,
                            color = Color(0xFF2563EB),
                            modifier = Modifier
                                .clip(CircleShape)
                                .background(Color(0xFFE0E7FF))
                                .padding(horizontal = 8.dp, vertical = 2.dp)
                        )
                    }
                }

                Text(subtitle, fontSize = 12.sp, color = Color.Gray)
            }

            RadioButton(
                selected = selected,
                onClick = onSelect
            )
        }
    }
}

