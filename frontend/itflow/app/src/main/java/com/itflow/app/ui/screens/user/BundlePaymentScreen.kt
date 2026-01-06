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
import com.itflow.app.network.*
import kotlinx.coroutines.launch
import java.time.LocalDate
import java.time.format.DateTimeFormatter

@Composable
fun BundlePaymentScreen(
    navController: NavController,
    amount: String = "0.00",
    deviceIds: String = "",
    days: Int = 1
) {
    var selectedMethod by remember { mutableStateOf("CARD") }
    var isProcessing by remember { mutableStateOf(false) }
    var errorMessage by remember { mutableStateOf("") }
    
    val scope = rememberCoroutineScope()
    val deviceIdList = deviceIds.split(",").mapNotNull { it.toIntOrNull() }

    Column(
        modifier = Modifier.fillMaxSize().background(Color(0xFFF8FAFC))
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
            Text("Bundle Payment", fontSize = 18.sp, fontWeight = FontWeight.SemiBold)
        }

        /* ---------- TOTAL ---------- */
        Column(
            modifier = Modifier.fillMaxWidth(),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text("Total Amount", fontSize = 12.sp, color = Color.Gray)
            Text("₹$amount", fontSize = 28.sp, fontWeight = FontWeight.Bold, color = Color(0xFF10B981))
            Text("${deviceIdList.size} device(s) × $days day(s)", fontSize = 13.sp, color = Color.Gray)
        }

        Spacer(modifier = Modifier.height(16.dp))
        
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

        /* ---------- PAYMENT METHODS ---------- */
        BundlePmtSectionHeader("Saved Methods", "Manage")

        BundlePmtOption("Visa •••• 4242", "Card", badge = "Default", selected = selectedMethod == "CARD") { selectedMethod = "CARD" }
        BundlePmtOption("user@paytm", "UPI", selected = selectedMethod == "PAYTM") { selectedMethod = "PAYTM" }

        Spacer(modifier = Modifier.height(8.dp))
        BundlePmtSectionHeader("Other Payment Methods")

        BundlePmtOption("UPI / Wallet", "Google Pay, PhonePe, Paytm", Icons.Default.PhoneAndroid, selected = selectedMethod == "UPI") { selectedMethod = "UPI" }
        BundlePmtOption("Credit / Debit Card", "Visa, Mastercard, Amex", Icons.Default.CreditCard, selected = selectedMethod == "CARD2") { selectedMethod = "CARD2" }
        BundlePmtOption("Net Banking", "All major banks", Icons.Default.AccountBalance, selected = selectedMethod == "NET") { selectedMethod = "NET" }

        Spacer(modifier = Modifier.weight(1f))

        /* ---------- PAY BUTTON ---------- */
        Button(
            onClick = {
                isProcessing = true
                errorMessage = ""
                scope.launch {
                    try {
                        val userId = SessionManager.userId ?: 0
                        val startDate = LocalDate.now().format(DateTimeFormatter.ISO_LOCAL_DATE)
                        val endDate = LocalDate.now().plusDays(days.toLong()).format(DateTimeFormatter.ISO_LOCAL_DATE)
                        
                        // Create rentals for all selected devices
                        var successCount = 0
                        for (deviceId in deviceIdList) {
                            try {
                                val request = CreateRentalRequest(userId, deviceId, startDate, endDate)
                                val response = ApiClient.apiService.createRental(request)
                                if (response.isSuccessful && response.body()?.success == true) {
                                    successCount++
                                }
                            } catch (e: Exception) { }
                        }
                        
                        if (successCount > 0) {
                            navController.navigate("bundle_confirmed/$successCount") {
                                popUpTo("user_bundle") { inclusive = true }
                            }
                        } else {
                            errorMessage = "Failed to book devices"
                        }
                    } catch (e: Exception) {
                        errorMessage = "Error: ${e.message}"
                    } finally {
                        isProcessing = false
                    }
                }
            },
            modifier = Modifier.padding(16.dp).fillMaxWidth().height(54.dp),
            shape = RoundedCornerShape(16.dp),
            colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF10B981)),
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
private fun BundlePmtSectionHeader(title: String, action: String? = null) {
    Row(
        modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 8.dp),
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Text(title, fontWeight = FontWeight.Medium)
        action?.let { Text(it, fontSize = 12.sp, color = Color(0xFF10B981)) }
    }
}

@Composable
private fun BundlePmtOption(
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
            Icon(leadingIcon, null, tint = Color(0xFF10B981), modifier = Modifier.size(32.dp))
            Spacer(modifier = Modifier.width(12.dp))
            Column(modifier = Modifier.weight(1f)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(title, fontWeight = FontWeight.Medium)
                    badge?.let {
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(it, fontSize = 10.sp, color = Color(0xFF10B981),
                            modifier = Modifier.clip(CircleShape).background(Color(0xFFD1FAE5))
                                .padding(horizontal = 8.dp, vertical = 2.dp))
                    }
                }
                Text(subtitle, fontSize = 12.sp, color = Color.Gray)
            }
            RadioButton(selected = selected, onClick = onSelect)
        }
    }
}
