package com.example.homework1.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.automirrored.filled.CallMade
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.homework1.ui.theme.*

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HomeOverviewScreen(
    onSearchClick: () -> Unit = {},
    onReportsClick: () -> Unit = {},
    onViewAllClick: () -> Unit = {}
) {
    Scaffold(
        containerColor = WinArenaBackground,
        topBar = {
            TopAppBar(
                title = {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        DigitalVerifyLogo(size = 32.dp)
                        Spacer(modifier = Modifier.width(8.dp))
                        Text("Digital Verify", color = Color.White, fontSize = 18.sp, fontWeight = FontWeight.Bold)
                    }
                },
                actions = {
                    Box {
                        IconButton(onClick = {}) {
                            Icon(Icons.Default.Notifications, contentDescription = null, tint = Color.White)
                        }
                        Box(
                            modifier = Modifier
                                .size(8.dp)
                                .background(Color.Red, CircleShape)
                                .align(Alignment.TopEnd)
                                .offset(x = (-8).dp, y = 8.dp)
                        )
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = WinArenaBackground)
            )
        }
    ) { padding ->
        LazyColumn(
            modifier = Modifier
                .padding(padding)
                .fillMaxSize()
                .padding(horizontal = 16.dp)
        ) {
            item {
                Spacer(modifier = Modifier.height(16.dp))
                Text("Hello, Paola 👋", color = Color.White, fontSize = 20.sp, fontWeight = FontWeight.Bold)
                Text("Verification Overview", color = WinArenaTextSecondary, fontSize = 14.sp)
                Spacer(modifier = Modifier.height(24.dp))
            }

            item {
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                    MetricCard(modifier = Modifier.weight(1f), label = "Pending", value = "12", icon = Icons.AutoMirrored.Filled.CallMade, color = StatusPending)
                    MetricCard(modifier = Modifier.weight(1f), label = "In Review", value = "6", icon = Icons.AutoMirrored.Filled.ArrowForward, color = StatusInReview)
                }
                Spacer(modifier = Modifier.height(12.dp))
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                    MetricCard(modifier = Modifier.weight(1f), label = "Completed", value = "38", icon = Icons.Default.Check, color = StatusCompleted)
                    MetricCard(modifier = Modifier.weight(1f), label = "Rejected", value = "3", icon = Icons.Default.Close, color = StatusRejected)
                }
                Spacer(modifier = Modifier.height(32.dp))
            }

            item {
                Text("Average Review Time", color = Color.White, fontSize = 16.sp, fontWeight = FontWeight.Bold)
                Spacer(modifier = Modifier.height(8.dp))
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text("4 min", color = Color.White, fontSize = 24.sp, fontWeight = FontWeight.Bold)
                    Spacer(modifier = Modifier.width(8.dp))
                    Icon(Icons.Default.ArrowUpward, null, tint = StatusCompleted, modifier = Modifier.size(16.dp))
                    Text("1.2 min", color = StatusCompleted, fontSize = 14.sp)
                }
                Spacer(modifier = Modifier.height(32.dp))
            }

            item {
                Text("Quick Actions", color = Color.White, fontSize = 16.sp, fontWeight = FontWeight.Bold)
                Spacer(modifier = Modifier.height(16.dp))
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(16.dp)) {
                    QuickActionItem("Search", Icons.Default.Search, WinArenaPrimary, modifier = Modifier.weight(1f), onClick = onSearchClick)
                    QuickActionItem("Reports", Icons.Default.Description, Color(0xFF0088CC), modifier = Modifier.weight(1f), onClick = onReportsClick)
                }
                Spacer(modifier = Modifier.height(32.dp))
            }

            item {
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                    Text("Recent Cases", color = Color.White, fontSize = 16.sp, fontWeight = FontWeight.Bold)
                    TextButton(onClick = onViewAllClick) {
                        Text("View all", color = WinArenaPrimary, fontSize = 12.sp)
                    }
                }
                Spacer(modifier = Modifier.height(16.dp))
            }

            items(listOf(
                CaseData("DV-1024", "Account: 80948", "Proactive KYC", "IN REVIEW", StatusInReview),
                CaseData("DV-1023", "Account: 78125", "Fraud Review", "PENDING", StatusPending),
                CaseData("DV-1022", "Account: 66531", "Proactive KYC", "INFO REQUESTED", StatusInReview)
            )) { case ->
                CaseItem(case)
                Spacer(modifier = Modifier.height(12.dp))
            }
        }
    }
}

data class CaseData(val id: String, val account: String, val type: String, val status: String, val statusColor: Color)

@Composable
fun MetricCard(modifier: Modifier, label: String, value: String, icon: ImageVector, color: Color) {
    Surface(
        modifier = modifier,
        color = DashboardCardBg,
        shape = RoundedCornerShape(16.dp)
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(icon, null, tint = color, modifier = Modifier.size(16.dp))
                Spacer(modifier = Modifier.width(8.dp))
                Text(value, color = Color.White, fontSize = 24.sp, fontWeight = FontWeight.Bold)
            }
            Spacer(modifier = Modifier.height(4.dp))
            Text(label, color = WinArenaTextSecondary, fontSize = 12.sp)
        }
    }
}

@Composable
fun QuickActionItem(label: String, icon: ImageVector, color: Color, modifier: Modifier = Modifier, onClick: () -> Unit = {}) {
    Column(modifier = modifier, horizontalAlignment = Alignment.CenterHorizontally) {
        Surface(
            modifier = Modifier.size(56.dp),
            color = color.copy(alpha = 0.2f),
            shape = RoundedCornerShape(16.dp),
            border = androidx.compose.foundation.BorderStroke(1.dp, color.copy(alpha = 0.5f)),
            onClick = onClick
        ) {
            Box(contentAlignment = Alignment.Center) {
                Icon(icon, null, tint = color)
            }
        }
        Spacer(modifier = Modifier.height(8.dp))
        Text(label, color = WinArenaTextSecondary, fontSize = 12.sp)
    }
}

@Composable
fun CaseItem(case: CaseData) {
    Surface(
        modifier = Modifier.fillMaxWidth(),
        color = DashboardCardBg,
        shape = RoundedCornerShape(16.dp)
    ) {
        Row(
            modifier = Modifier.padding(16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Surface(
                modifier = Modifier.size(40.dp),
                color = WinArenaSecondary,
                shape = RoundedCornerShape(10.dp)
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Icon(Icons.Default.Folder, null, tint = WinArenaPrimary)
                }
            }
            Spacer(modifier = Modifier.width(16.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(case.id, color = Color.White, fontSize = 14.sp, fontWeight = FontWeight.Bold)
                Text(case.account, color = WinArenaTextSecondary, fontSize = 12.sp)
                Text(case.type, color = WinArenaTextSecondary, fontSize = 12.sp)
            }
            Surface(
                color = case.statusColor.copy(alpha = 0.1f),
                shape = RoundedCornerShape(8.dp),
                border = androidx.compose.foundation.BorderStroke(1.dp, case.statusColor.copy(alpha = 0.5f))
            ) {
                Text(
                    case.status,
                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                    color = case.statusColor,
                    fontSize = 10.sp,
                    fontWeight = FontWeight.Bold
                )
            }
        }
    }
}
