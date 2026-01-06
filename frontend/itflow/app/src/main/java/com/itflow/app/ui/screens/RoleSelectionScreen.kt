package com.itflow.app.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.Store
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavController

@Composable
fun RoleSelectionScreen(
    navController: NavController
) {

    val backgroundGradient = Brush.verticalGradient(
        colors = listOf(Color(0xFF2F6BFF), Color(0xFF1E4FD8))
    )

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(backgroundGradient),
        contentAlignment = Alignment.Center
    ) {

        Card(
            modifier = Modifier.padding(24.dp),
            shape = RoundedCornerShape(28.dp)
        ) {

            Column(
                modifier = Modifier.padding(24.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {

                Text(
                    text = "ITFlow",
                    fontSize = 22.sp,
                    fontWeight = FontWeight.Bold
                )

                Spacer(modifier = Modifier.height(6.dp))

                Text(
                    text = "Select your role to continue",
                    fontSize = 13.sp,
                    color = Color.Gray
                )

                Spacer(modifier = Modifier.height(24.dp))

                RoleItem(
                    icon = Icons.Default.Person,
                    title = "User",
                    subtitle = "Student / Corporate / Freelancer",
                    bgColor = Color(0xFFEAF1FF),
                    iconBg = Color(0xFF2F6BFF)
                ) {
                    navController.navigate("user_login")
                }

                Spacer(modifier = Modifier.height(14.dp))

                RoleItem(
                    icon = Icons.Default.Store,
                    title = "Vendor",
                    subtitle = "Device & Equipment Provider",
                    bgColor = Color(0xFFF4ECFF),
                    iconBg = Color(0xFF7A3FF2)
                ) {
                    navController.navigate("vendor_login")
                }

                Spacer(modifier = Modifier.height(14.dp))

                RoleItem(
                    icon = Icons.Default.Settings,
                    title = "Admin",
                    subtitle = "Platform Administrator",
                    bgColor = Color(0xFF0F172A),
                    iconBg = Color.Black,
                    titleColor = Color.White,
                    subtitleColor = Color(0xFFCBD5E1)
                ) {
                    navController.navigate("admin_login")
                }
            }
        }
    }
}

@Composable
private fun RoleItem(
    icon: ImageVector,
    title: String,
    subtitle: String,
    bgColor: Color,
    iconBg: Color,
    titleColor: Color = Color.Black,
    subtitleColor: Color = Color.Gray,
    onClick: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(16.dp))
            .background(bgColor)
            .clickable(onClick = onClick)
            .padding(14.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {

        Box(
            modifier = Modifier
                .size(42.dp)
                .clip(RoundedCornerShape(12.dp))
                .background(iconBg),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = icon,
                contentDescription = title,
                tint = Color.White
            )
        }

        Spacer(modifier = Modifier.width(14.dp))

        Column {
            Text(
                text = title,
                fontSize = 15.sp,
                fontWeight = FontWeight.SemiBold,
                color = titleColor
            )
            Text(
                text = subtitle,
                fontSize = 12.sp,
                color = subtitleColor
            )
        }
    }
}
