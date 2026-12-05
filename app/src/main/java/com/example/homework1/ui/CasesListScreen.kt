package com.example.homework1.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.MoreVert
import androidx.compose.material3.*
import androidx.compose.runtime.*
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
fun CasesListScreen(onCaseClick: () -> Unit) {
    var searchQuery by remember { mutableStateOf("") }
    var selectedFilter by remember { mutableStateOf("Pending") }
    val filters = listOf("All", "Pending", "In Review", "Fraud")

    Scaffold(
        containerColor = WinArenaBackground,
        topBar = {
            TopAppBar(
                title = { Text("All Cases", color = Color.White, fontSize = 18.sp, fontWeight = FontWeight.Bold) },
                navigationIcon = {
                    IconButton(onClick = {}) { Icon(Icons.AutoMirrored.Filled.ArrowBack, null, tint = Color.White) }
                },
                actions = {
                    IconButton(onClick = {}) { Icon(Icons.Default.MoreVert, null, tint = Color.White) }
                },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = WinArenaBackground)
            )
        }
    ) { padding ->
        Column(modifier = Modifier.padding(padding).padding(horizontal = 16.dp)) {
            OutlinedTextField(
                value = searchQuery,
                onValueChange = { searchQuery = it },
                modifier = Modifier.fillMaxWidth(),
                placeholder = { Text("Search by case ID, account, status...", color = WinArenaTextSecondary) },
                leadingIcon = { Icon(Icons.Default.Search, null, tint = WinArenaTextSecondary) },
                shape = RoundedCornerShape(12.dp),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = WinArenaPrimary,
                    unfocusedBorderColor = WinArenaBorder,
                    focusedContainerColor = WinArenaSurface,
                    unfocusedContainerColor = WinArenaSurface,
                    focusedTextColor = Color.White,
                    unfocusedTextColor = Color.White
                )
            )
            
            Spacer(modifier = Modifier.height(16.dp))
            
            LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                items(filters) { filter ->
                    FilterChip(
                        selected = selectedFilter == filter,
                        onClick = { selectedFilter = filter },
                        label = { Text(filter) },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = WinArenaPrimary,
                            selectedLabelColor = Color.White,
                            containerColor = WinArenaSurface,
                            labelColor = WinArenaTextSecondary
                        ),
                        border = null
                    )
                }
            }
            
            Spacer(modifier = Modifier.height(16.dp))
            
            LazyColumn(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                items(listOf(
                    CaseDetailedData("DV-1024", "Account: 80948", "Proactive KYC", "IN REVIEW", StatusInReview, "Medium", Color(0xFFFFA500)),
                    CaseDetailedData("DV-1023", "Account: 78125", "Fraud Review", "PENDING", StatusPending, "High", Color.Red),
                    CaseDetailedData("DV-1022", "Account: 66531", "Proactive KYC", "INFO REQUESTED", StatusInReview, "Medium", Color(0xFFFFA500)),
                    CaseDetailedData("DV-1021", "Account: 44890", "Proactive KYC", "PENDING", StatusPending, "Low", Color.Green)
                )) { case ->
                    CaseDetailedItem(case, onClick = onCaseClick)
                }
            }
        }
    }
}

data class CaseDetailedData(
    val id: String, val account: String, val type: String, 
    val status: String, val statusColor: Color, 
    val priority: String, val priorityColor: Color
)

@Composable
fun CaseDetailedItem(case: CaseDetailedData, onClick: () -> Unit) {
    Surface(
        modifier = Modifier.fillMaxWidth(),
        color = DashboardCardBg,
        shape = RoundedCornerShape(16.dp),
        onClick = onClick
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                Column {
                    Text(case.id, color = Color.White, fontSize = 16.sp, fontWeight = FontWeight.Bold)
                    Text(case.account, color = WinArenaTextSecondary, fontSize = 12.sp)
                    Text(case.type, color = WinArenaTextSecondary, fontSize = 12.sp)
                    Text("Assigned to: Paola Castro", color = WinArenaTextSecondary, fontSize = 12.sp)
                }
                Column(horizontalAlignment = Alignment.End) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Box(modifier = Modifier.size(8.dp).background(case.priorityColor, CircleShape))
                        Spacer(modifier = Modifier.width(4.dp))
                        Text(case.priority, color = case.priorityColor, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                    }
                    Spacer(modifier = Modifier.height(8.dp))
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
    }
}

@Preview(showBackground = true)
@Composable
fun CasesListScreenPreview() {
    Homework1Theme {
        CasesListScreen(onCaseClick = {})
    }
}
