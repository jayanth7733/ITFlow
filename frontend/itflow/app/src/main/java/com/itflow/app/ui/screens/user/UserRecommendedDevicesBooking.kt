@file:OptIn(ExperimentalMaterial3Api::class)

package com.itflow.app.ui.screens.user

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.CalendarMonth
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavController

@Composable
fun UserRecommendedDeviceBookingScreen(
    navController: NavController
) {
    var days by remember { mutableIntStateOf(1) }
    var promoCode by remember { mutableStateOf("") }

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
                text = "Booking Summary",
                fontSize = 18.sp,
                fontWeight = FontWeight.SemiBold
            )
        }

        /* ---------------- RENTAL PERIOD ---------------- */

        BookingCard {
            Text("Rental Period", fontWeight = FontWeight.Bold)

            Spacer(modifier = Modifier.height(16.dp))

            Row(modifier = Modifier.fillMaxWidth()) {
                DateBox("Start Date")
                Spacer(modifier = Modifier.width(8.dp))
                DateBox("End Date")
            }

            Spacer(modifier = Modifier.height(20.dp))

            Row(verticalAlignment = Alignment.CenterVertically) {
                Text("Duration")

                Spacer(modifier = Modifier.width(24.dp))

                QuantityButton("-") { if (days > 1) days-- }

                Spacer(modifier = Modifier.width(12.dp))

                Text(days.toString(), fontWeight = FontWeight.Bold)

                Spacer(modifier = Modifier.width(12.dp))

                QuantityButton("+") { days++ }

                Spacer(modifier = Modifier.width(8.dp))

                Text("Days")
            }
        }

        /* ---------------- ORDER DETAILS ---------------- */

        BookingCard {
            Text("Order Details", fontWeight = FontWeight.Bold)

            Spacer(modifier = Modifier.height(16.dp))

            BookingOrderRow(
                "MacBook Pro M2",
                "Device Rental (2 Days)",
                "$90.00"
            )

            Spacer(modifier = Modifier.height(12.dp))

            BookingOrderRow(
                "Magic Mouse",
                "Add-on",
                "$6.00"
            )

            Divider(
                modifier = Modifier.padding(vertical = 12.dp),
                color = Color(0xFFE0E0E0)
            )

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text("Total", fontWeight = FontWeight.Bold)
                Text(
                    "$96.00",
                    fontWeight = FontWeight.Bold,
                    color = Color(0xFF2962FF)
                )
            }
        }

        /* ---------------- PROMO CODE ---------------- */

        BookingCard {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text("Promo Code", fontWeight = FontWeight.Medium)
                Text("View Offers", color = Color(0xFF2962FF), fontSize = 12.sp)
            }

            Spacer(modifier = Modifier.height(12.dp))

            OutlinedTextField(
                value = promoCode,
                onValueChange = { promoCode = it },
                placeholder = { Text("Enter code") },
                modifier = Modifier.fillMaxWidth(),
                singleLine = true,
                shape = RoundedCornerShape(14.dp)
            )
        }

        Spacer(modifier = Modifier.height(16.dp))

        /* ---------------- BUTTON ---------------- */

        Button(
            onClick = { navController.navigate("payment_screen") },
            modifier = Modifier
                .padding(16.dp)
                .fillMaxWidth()
                .height(54.dp),
            shape = RoundedCornerShape(16.dp),
            colors = ButtonDefaults.buttonColors(
                containerColor = Color(0xFF2962FF)
            )
        ) {
            Text("Proceed to Payment", color = Color.White)
        }
    }
}

/* ---------------- COMPONENTS ---------------- */

@Composable
fun BookingCard(content: @Composable ColumnScope.() -> Unit) {
    Card(
        modifier = Modifier
            .padding(horizontal = 16.dp, vertical = 8.dp)
            .fillMaxWidth(),
        shape = RoundedCornerShape(20.dp)
    ) {
        Column(modifier = Modifier.padding(16.dp), content = content)
    }
}

@Composable
fun DateBox(label: String) {
    Column(
        modifier = Modifier
            .background(Color(0xFFF3F5F9), RoundedCornerShape(12.dp))
            .padding(12.dp)
            .width(160.dp)
    ) {
        Text(label, fontSize = 11.sp, color = Color.Gray)

        Spacer(modifier = Modifier.height(6.dp))

        Row(verticalAlignment = Alignment.CenterVertically) {
            Icon(
                Icons.Default.CalendarMonth,
                contentDescription = null,
                modifier = Modifier.size(16.dp),
                tint = Color.Gray
            )
            Spacer(modifier = Modifier.width(6.dp))
            Text("mm/dd/yyyy", fontSize = 13.sp)
        }
    }
}

@Composable
fun QuantityButton(text: String, onClick: () -> Unit) {
    IconButton(
        onClick = onClick,
        modifier = Modifier
            .size(36.dp)
            .background(Color(0xFFF0F0F0), CircleShape)
    ) {
        Text(text, fontSize = 18.sp)
    }
}

@Composable
fun BookingOrderRow(
    title: String,
    subtitle: String,
    amount: String
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Column {
            Text(title, fontWeight = FontWeight.Medium)
            Text(subtitle, fontSize = 12.sp, color = Color.Gray)
        }
        Text(amount, fontWeight = FontWeight.Medium)
    }
}

