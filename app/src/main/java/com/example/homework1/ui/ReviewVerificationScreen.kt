package com.example.homework1.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.MoreVert
import androidx.compose.material3.*
import androidx.compose.material3.TabRowDefaults.tabIndicatorOffset
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.homework1.ui.theme.*

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ReviewVerificationScreen(onBack: () -> Unit, onSubmit: () -> Unit) {
    var selectedTab by remember { mutableStateOf(0) }
    val tabs = listOf("Overview", "Documents (3)", "Activity")
    
    var decision by remember { mutableStateOf("Approve") }
    var comments by remember { mutableStateOf("") }

    Scaffold(
        containerColor = WinArenaBackground,
        topBar = {
            TopAppBar(
                title = { Text("Review Verification", color = Color.White, fontSize = 18.sp, fontWeight = FontWeight.Bold) },
                navigationIcon = {
                    IconButton(onClick = onBack) { Icon(Icons.AutoMirrored.Filled.ArrowBack, null, tint = Color.White) }
                },
                actions = {
                    IconButton(onClick = {}) { Icon(Icons.Default.MoreVert, null, tint = Color.White) }
                },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = WinArenaBackground)
            )
        }
    ) { padding ->
        Column(modifier = Modifier.padding(padding)) {
            TabRow(
                selectedTabIndex = selectedTab,
                containerColor = WinArenaBackground,
                contentColor = WinArenaPrimary,
                divider = { HorizontalDivider(color = WinArenaDivider) },
                indicator = { tabPositions ->
                    if (selectedTab < tabPositions.size) {
                        TabRowDefaults.SecondaryIndicator(
                            Modifier.tabIndicatorOffset(tabPositions[selectedTab]),
                            color = WinArenaPrimary
                        )
                    }
                }
            ) {
                tabs.forEachIndexed { index, title ->
                    Tab(
                        selected = selectedTab == index,
                        onClick = { selectedTab = index },
                        text = { Text(title, fontSize = 14.sp) },
                        selectedContentColor = WinArenaPrimary,
                        unselectedContentColor = WinArenaTextSecondary
                    )
                }
            }
            
            LazyColumn(modifier = Modifier.padding(16.dp)) {
                item {
                    Text("Case Overview", color = WinArenaPrimary, fontSize = 14.sp, fontWeight = FontWeight.Bold)
                    Spacer(modifier = Modifier.height(16.dp))
                    
                    InfoRow("Account Number", "80948")
                    InfoRow("Type", "Fraud Review")
                    InfoRow("Submitted", "May 23, 2026 10:14 AM")
                    InfoRow("Status", "PENDING", StatusPending)
                    
                    Spacer(modifier = Modifier.height(32.dp))
                    Text("Decision", color = WinArenaPrimary, fontSize = 14.sp, fontWeight = FontWeight.Bold)
                    Spacer(modifier = Modifier.height(16.dp))
                    
                    DecisionOption("Approve Verification", selected = decision == "Approve", onSelect = { decision = "Approve" })
                    DecisionOption("Reject Verification (Needs Reupload)", selected = decision == "Reject", onSelect = { decision = "Reject" })
                    DecisionOption("Request Additional Documents", selected = decision == "Request", onSelect = { decision = "Request" })
                    
                    Spacer(modifier = Modifier.height(32.dp))
                    Text("Comments (required)", color = WinArenaTextSecondary, fontSize = 14.sp)
                    Spacer(modifier = Modifier.height(8.dp))
                    OutlinedTextField(
                        value = comments,
                        onValueChange = { comments = it },
                        modifier = Modifier.fillMaxWidth().height(120.dp),
                        placeholder = { Text("Add comments about your decision...", color = WinArenaTextSecondary) },
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = WinArenaPrimary,
                            unfocusedBorderColor = WinArenaBorder,
                            focusedContainerColor = WinArenaSurface,
                            unfocusedContainerColor = WinArenaSurface,
                            focusedTextColor = Color.White,
                            unfocusedTextColor = Color.White
                        )
                    )
                    
                    Spacer(modifier = Modifier.height(32.dp))
                    Button(
                        onClick = onSubmit,
                        modifier = Modifier.fillMaxWidth().height(56.dp),
                        shape = RoundedCornerShape(12.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = WinArenaPrimary)
                    ) {
                        Text("Submit Decision", fontWeight = FontWeight.Bold)
                    }
                }
            }
        }
    }
}

@Composable
fun DecisionOption(label: String, selected: Boolean, onSelect: () -> Unit) {
    Row(
        modifier = Modifier.fillMaxWidth().padding(vertical = 8.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Checkbox(
            selected, 
            onCheckedChange = { if (it) onSelect() },
            colors = CheckboxDefaults.colors(
                checkedColor = WinArenaPrimary,
                uncheckedColor = WinArenaTextSecondary
            )
        )
        Spacer(modifier = Modifier.width(8.dp))
        Text(label, color = Color.White, fontSize = 14.sp)
    }
}
