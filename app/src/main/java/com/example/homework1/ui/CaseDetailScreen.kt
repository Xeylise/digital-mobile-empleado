package com.example.homework1.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Description
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material.icons.filled.MoreVert
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.homework1.ui.theme.*

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CaseDetailScreen(onBack: () -> Unit, onReview: () -> Unit) {
    Scaffold(
        containerColor = WinArenaBackground,
        topBar = {
            TopAppBar(
                title = { Text("DV-1024", color = Color.White, fontSize = 18.sp, fontWeight = FontWeight.Bold) },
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
        LazyColumn(modifier = Modifier.padding(padding).padding(horizontal = 16.dp)) {
            item {
                Surface(
                    color = StatusInReview.copy(alpha = 0.1f),
                    shape = RoundedCornerShape(8.dp)
                ) {
                    Text(
                        "IN REVIEW",
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 4.dp),
                        color = StatusInReview,
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Bold
                    )
                }
                Spacer(modifier = Modifier.height(24.dp))
                
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                    Column {
                        Text("Priority", color = WinArenaTextSecondary, fontSize = 14.sp)
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Box(modifier = Modifier.size(8.dp).background(Color(0xFFFFA500), CircleShape))
                            Spacer(modifier = Modifier.width(8.dp))
                            Text("Medium", color = Color.White, fontSize = 14.sp, fontWeight = FontWeight.Medium)
                        }
                    }
                    Column(horizontalAlignment = Alignment.End) {
                        Text("Type", color = WinArenaTextSecondary, fontSize = 14.sp)
                        Text("Fraud Review", color = Color.White, fontSize = 14.sp, fontWeight = FontWeight.Medium)
                    }
                }
                
                Spacer(modifier = Modifier.height(32.dp))
                Text("Account Information", color = WinArenaPrimary, fontSize = 14.sp, fontWeight = FontWeight.Bold)
                Spacer(modifier = Modifier.height(16.dp))
                
                InfoRow("Account Number", "80948")
                InfoRow("Country", "United States")
                InfoRow("Member Since", "Apr 12, 2026")
                InfoRow("Account Status", "Suspended", Color.Red)
                InfoRow("Verification Reason", "Fraud Review")
                
                Spacer(modifier = Modifier.height(32.dp))
                Text("Documents (3)", color = WinArenaPrimary, fontSize = 14.sp, fontWeight = FontWeight.Bold)
                Spacer(modifier = Modifier.height(16.dp))
                
                DocumentItem("ID Card (Front)")
                DocumentItem("ID Card (Back)")
                DocumentItem("Proof of Address")
                
                Spacer(modifier = Modifier.height(48.dp))
                Button(
                    onClick = onReview,
                    modifier = Modifier.fillMaxWidth().height(56.dp),
                    shape = RoundedCornerShape(12.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = WinArenaPrimary)
                ) {
                    Text("Review Verification", fontWeight = FontWeight.Bold)
                }
                Spacer(modifier = Modifier.height(24.dp))
            }
        }
    }
}

@Composable
fun InfoRow(label: String, value: String, valueColor: Color = Color.White) {
    Row(modifier = Modifier.fillMaxWidth().padding(vertical = 8.dp), horizontalArrangement = Arrangement.SpaceBetween) {
        Text(label, color = WinArenaTextSecondary, fontSize = 14.sp)
        Text(value, color = valueColor, fontSize = 14.sp, fontWeight = FontWeight.Medium)
    }
}

@Composable
fun DocumentItem(name: String) {
    Surface(
        modifier = Modifier.fillMaxWidth().padding(vertical = 6.dp),
        color = DashboardCardBg,
        shape = RoundedCornerShape(12.dp)
    ) {
        Row(modifier = Modifier.padding(16.dp), verticalAlignment = Alignment.CenterVertically) {
            Icon(Icons.Default.Description, null, tint = WinArenaTextSecondary)
            Spacer(modifier = Modifier.width(16.dp))
            Text(name, color = Color.White, modifier = Modifier.weight(1f), fontSize = 14.sp)
            Icon(Icons.AutoMirrored.Filled.KeyboardArrowRight, null, tint = WinArenaTextSecondary)
        }
    }
}

@Preview(showBackground = true)
@Composable
fun CaseDetailScreenPreview() {
    Homework1Theme {
        CaseDetailScreen(onBack = {}, onReview = {})
    }
}
