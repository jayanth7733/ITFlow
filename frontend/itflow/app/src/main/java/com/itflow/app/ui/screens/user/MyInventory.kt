package com.itflow.app.ui.screens.user

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.FilterList
import androidx.compose.material.icons.filled.MoreVert
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavController

/* ---------------- DATA MODEL ---------------- */

data class InventoryItem(
    val name: String,
    val type: String,
    val specs: String,
    val price: String,
    val status: String
)

/* ---------------- SCREEN ---------------- */

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MyInventoryScreen(
    navController: NavController
) {

    var selectedCategory by remember { mutableStateOf("All") }
    var searchText by remember { mutableStateOf("") }

    val categories = listOf("All", "Laptops", "Servers", "Monitors")

    val inventoryList = listOf(
        InventoryItem("MacBook Pro M2", "Laptop", "16GB RAM • 512GB SSD", "$45/day", "Available"),
        InventoryItem("Dell PowerEdge R740", "Server", "64GB RAM • 2TB SSD", "$120/day", "Rented"),
        InventoryItem("Dell UltraSharp 27\"", "Monitor", "4K UHD • USB-C", "$15/day", "Available"),
        InventoryItem("HP Spectre x360", "Laptop", "16GB RAM • 1TB SSD", "$35/day", "Maintenance")
    )

    Scaffold(
        floatingActionButton = {
            FloatingActionButton(
                onClick = { /* Add Inventory */ },
                containerColor = Color(0xFF2962FF)
            ) {
                Icon(Icons.Default.Add, contentDescription = "Add", tint = Color.White)
            }
        }
    ) { padding ->

        Column(
            modifier = Modifier
                .fillMaxSize()
                .background(Color(0xFFF6F8FC))
                .padding(padding)
                .padding(16.dp)
        ) {

            /* ---------------- HEADER ---------------- */

            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.fillMaxWidth()
            ) {
                Text(
                    text = "My Inventory",
                    fontSize = 20.sp,
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier.weight(1f)
                )
            }

            Spacer(modifier = Modifier.height(16.dp))

            /* ---------------- STATS ---------------- */

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                InventoryStat("124", "Total", Color.Blue)
                InventoryStat("45", "Available", Color(0xFF2E7D32))
                InventoryStat("72", "Rented", Color(0xFF1565C0))
                InventoryStat("7", "Maintenance", Color(0xFFF57C00))
            }

            Spacer(modifier = Modifier.height(16.dp))

            /* ---------------- SEARCH + FILTER ---------------- */

            Row(verticalAlignment = Alignment.CenterVertically) {
                OutlinedTextField(
                    value = searchText,
                    onValueChange = { searchText = it },
                    placeholder = { Text("Search devices...") },
                    modifier = Modifier.weight(1f),
                    shape = RoundedCornerShape(12.dp)
                )

                Spacer(modifier = Modifier.width(8.dp))

                IconButton(
                    onClick = { /* Open Filter */ },
                    modifier = Modifier
                        .size(50.dp)
                        .clip(RoundedCornerShape(12.dp))
                        .background(Color.White)
                ) {
                    Icon(Icons.Default.FilterList, contentDescription = "Filter")
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            /* ---------------- CATEGORY SELECTOR ---------------- */

            Row(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                categories.forEach { category ->
                    FilterChip(
                        selected = selectedCategory == category,
                        onClick = { selectedCategory = category },
                        label = { Text(category) },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = Color(0xFF2962FF),
                            selectedLabelColor = Color.White
                        )
                    )
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            /* ---------------- INVENTORY LIST (SCROLL) ---------------- */

            LazyColumn(
                verticalArrangement = Arrangement.spacedBy(12.dp),
                modifier = Modifier.fillMaxSize()
            ) {
                items(inventoryList.filter {
                    selectedCategory == "All" || it.type == selectedCategory.dropLast(1)
                }) { item ->
                    InventoryCard(item)
                }
            }
        }
    }
}

/* ---------------- COMPONENTS ---------------- */

@Composable
fun InventoryStat(
    value: String,
    label: String,
    color: Color
) {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Text(value, fontWeight = FontWeight.Bold, color = color)
        Text(label, fontSize = 12.sp)
    }
}

@Composable
fun InventoryCard(item: InventoryItem) {

    val statusColor = when (item.status) {
        "Available" -> Color(0xFFDFF5E1)
        "Rented" -> Color(0xFFDDEBFF)
        else -> Color(0xFFFFE0B2)
    }

    val statusTextColor = when (item.status) {
        "Available" -> Color(0xFF2E7D32)
        "Rented" -> Color(0xFF1565C0)
        else -> Color(0xFFF57C00)
    }

    Card(
        shape = RoundedCornerShape(16.dp),
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = Color.White)
    ) {

        Column(modifier = Modifier.padding(16.dp)) {

            Row(verticalAlignment = Alignment.CenterVertically) {

                Box(
                    modifier = Modifier
                        .size(48.dp)
                        .clip(RoundedCornerShape(12.dp))
                        .background(Color(0xFFECEFF1))
                )

                Spacer(modifier = Modifier.width(12.dp))

                Column(modifier = Modifier.weight(1f)) {

                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text(item.name, fontWeight = FontWeight.Bold)

                        Spacer(modifier = Modifier.width(8.dp))

                        Text(
                            item.status,
                            fontSize = 10.sp,
                            color = statusTextColor,
                            modifier = Modifier
                                .clip(RoundedCornerShape(6.dp))
                                .background(statusColor)
                                .padding(horizontal = 6.dp, vertical = 2.dp)
                        )
                    }

                    Text(item.type, fontSize = 12.sp, color = Color.Gray)
                    Text(item.specs, fontSize = 12.sp, color = Color.Gray)
                }

                Icon(Icons.Default.MoreVert, contentDescription = "More")
            }

            Spacer(modifier = Modifier.height(8.dp))

            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(
                    item.price,
                    color = Color(0xFF2962FF),
                    fontWeight = FontWeight.Bold
                )

                Spacer(modifier = Modifier.weight(1f))

                Icon(Icons.Default.Edit, contentDescription = "Edit", modifier = Modifier.padding(end = 12.dp))
                Icon(Icons.Default.Delete, contentDescription = "Delete")
            }
        }
    }
}

