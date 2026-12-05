package com.example.homework1.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Help
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material.icons.automirrored.filled.Logout
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.homework1.ui.theme.*

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MoreOptionsScreen(onLogout: () -> Unit) {
    var showLogoutDialog by remember { mutableStateOf(false) }
    var showSettingsDialog by remember { mutableStateOf(false) }

    if (showLogoutDialog) {
        LogoutConfirmationDialog(
            onConfirm = {
                showLogoutDialog = false
                onLogout()
            },
            onDismiss = { showLogoutDialog = false }
        )
    }

    if (showSettingsDialog) {
        SettingsComposeDialog(
            onDismiss = { showSettingsDialog = false }
        )
    }

    Scaffold(
        containerColor = WinArenaBackground,
        topBar = {
            TopAppBar(
                title = { Text("More", color = Color.White, fontSize = 18.sp, fontWeight = FontWeight.Bold) },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = WinArenaBackground)
            )
        }
    ) { padding ->
        LazyColumn(modifier = Modifier.padding(padding).padding(horizontal = 16.dp)) {
            item {
                Spacer(modifier = Modifier.height(16.dp))
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Box(
                        modifier = Modifier.size(64.dp).background(WinArenaPrimary, CircleShape),
                        contentAlignment = Alignment.Center
                    ) {
                        Text("PC", color = Color.White, fontSize = 24.sp, fontWeight = FontWeight.Bold)
                    }
                    Spacer(modifier = Modifier.width(16.dp))
                    Column {
                        Text("Paola Castro", color = Color.White, fontSize = 18.sp, fontWeight = FontWeight.Bold)
                        Text("Internal Validator", color = WinArenaTextSecondary, fontSize = 14.sp)
                        Text("ID: EMP90210", color = WinArenaTextSecondary, fontSize = 14.sp)
                    }
                }
                Spacer(modifier = Modifier.height(32.dp))

                MoreMenuItem("Settings", Icons.Default.Settings, onClick = { showSettingsDialog = true })
                MoreMenuItem("Help & Support", Icons.AutoMirrored.Filled.Help)
                MoreMenuItem("About Digital Verify", Icons.Default.Info)

                Spacer(modifier = Modifier.height(32.dp))

                Row(
                    modifier = Modifier.fillMaxWidth().clickable { showLogoutDialog = true }.padding(vertical = 12.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(Icons.AutoMirrored.Filled.Logout, null, tint = StatusRejected)
                    Spacer(modifier = Modifier.width(16.dp))
                    Text("Logout", color = StatusRejected, fontSize = 16.sp, fontWeight = FontWeight.Medium)
                }
            }
        }
    }
}

@Composable
fun MoreMenuItem(label: String, icon: ImageVector, onClick: () -> Unit = {}) {
    Row(
        modifier = Modifier.fillMaxWidth().clickable { onClick() }.padding(vertical = 12.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(icon, null, tint = WinArenaTextSecondary)
        Spacer(modifier = Modifier.width(16.dp))
        Text(label, color = Color.White, fontSize = 16.sp, modifier = Modifier.weight(1f))
        Icon(Icons.AutoMirrored.Filled.KeyboardArrowRight, null, tint = WinArenaTextSecondary)
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SettingsComposeDialog(onDismiss: () -> Unit) {
    var selectedTz by remember { mutableStateOf("America/Bogota (UTC-5)") }
    var currentPwd by remember { mutableStateOf("") }
    var newPwd by remember { mutableStateOf("") }
    var confirmPwd by remember { mutableStateOf("") }
    var errorMessage by remember { mutableStateOf("") }

    val timezones = listOf(
        "America/Bogota (UTC-5)",
        "America/Mexico_City (UTC-6)",
        "America/Lima (UTC-5)",
        "America/Santiago (UTC-4)",
        "America/Argentina/Buenos_Aires (UTC-3)",
        "America/Caracas (UTC-4)",
        "America/La_Paz (UTC-4)",
        "America/New_York (UTC-5)",
        "America/Chicago (UTC-6)",
        "America/Los_Angeles (UTC-8)",
        "Europe/Madrid (UTC+1)",
        "UTC"
    )
    var expanded by remember { mutableStateOf(false) }

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = WinArenaSurface,
        title = {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(Icons.Default.Settings, null, tint = WinArenaPrimary, modifier = Modifier.size(24.dp))
                Spacer(modifier = Modifier.width(12.dp))
                Column {
                    Text("Ajustes de Cuenta", color = Color.White, fontSize = 18.sp, fontWeight = FontWeight.Bold)
                    Text("Gestiona tu zona horaria y contraseña", color = WinArenaTextSecondary, fontSize = 12.sp)
                }
            }
        },
        text = {
            Column(modifier = Modifier.fillMaxWidth()) {
                HorizontalDivider(color = WinArenaBorder, modifier = Modifier.padding(vertical = 12.dp))

                Text("ZONA HORARIA", color = WinArenaPrimary, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                Text("Selecciona la zona horaria para visualizar reportes", color = WinArenaTextSecondary, fontSize = 11.sp)
                Spacer(modifier = Modifier.height(8.dp))

                ExposedDropdownMenuBox(
                    expanded = expanded,
                    onExpandedChange = { expanded = !expanded }
                ) {
                    OutlinedTextField(
                        value = selectedTz,
                        onValueChange = {},
                        readOnly = true,
                        trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = expanded) },
                        modifier = Modifier.menuAnchor(ExposedDropdownMenuAnchorType.PrimaryNotEditable).fillMaxWidth(),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedTextColor = Color.White,
                            unfocusedTextColor = Color.White,
                            focusedContainerColor = WinArenaBackground,
                            unfocusedContainerColor = WinArenaBackground,
                            focusedBorderColor = WinArenaPrimary,
                            unfocusedBorderColor = WinArenaBorder
                        ),
                        shape = RoundedCornerShape(12.dp)
                    )
                    ExposedDropdownMenu(
                        expanded = expanded,
                        onDismissRequest = { expanded = false }
                    ) {
                        timezones.forEach { tz ->
                            DropdownMenuItem(
                                text = { Text(tz, color = Color.White) },
                                onClick = {
                                    selectedTz = tz
                                    expanded = false
                                }
                            )
                        }
                    }
                }

                HorizontalDivider(color = WinArenaBorder, modifier = Modifier.padding(vertical = 16.dp))

                Text("CAMBIAR CONTRASEÑA", color = WinArenaPrimary, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                Text("Deja los campos vacíos si no deseas modificarla", color = WinArenaTextSecondary, fontSize = 11.sp)
                Spacer(modifier = Modifier.height(10.dp))

                OutlinedTextField(
                    value = currentPwd,
                    onValueChange = { currentPwd = it },
                    placeholder = { Text("Contraseña actual", color = WinArenaTextSecondary) },
                    visualTransformation = PasswordVisualTransformation(),
                    modifier = Modifier.fillMaxWidth(),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedTextColor = Color.White,
                        unfocusedTextColor = Color.White,
                        focusedContainerColor = WinArenaBackground,
                        unfocusedContainerColor = WinArenaBackground,
                        focusedBorderColor = WinArenaPrimary,
                        unfocusedBorderColor = WinArenaBorder
                    ),
                    shape = RoundedCornerShape(12.dp)
                )
                Spacer(modifier = Modifier.height(10.dp))

                OutlinedTextField(
                    value = newPwd,
                    onValueChange = { newPwd = it },
                    placeholder = { Text("Nueva contraseña", color = WinArenaTextSecondary) },
                    visualTransformation = PasswordVisualTransformation(),
                    modifier = Modifier.fillMaxWidth(),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedTextColor = Color.White,
                        unfocusedTextColor = Color.White,
                        focusedContainerColor = WinArenaBackground,
                        unfocusedContainerColor = WinArenaBackground,
                        focusedBorderColor = WinArenaPrimary,
                        unfocusedBorderColor = WinArenaBorder
                    ),
                    shape = RoundedCornerShape(12.dp)
                )
                Spacer(modifier = Modifier.height(10.dp))

                OutlinedTextField(
                    value = confirmPwd,
                    onValueChange = { confirmPwd = it },
                    placeholder = { Text("Confirmar nueva contraseña", color = WinArenaTextSecondary) },
                    visualTransformation = PasswordVisualTransformation(),
                    modifier = Modifier.fillMaxWidth(),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedTextColor = Color.White,
                        unfocusedTextColor = Color.White,
                        focusedContainerColor = WinArenaBackground,
                        unfocusedContainerColor = WinArenaBackground,
                        focusedBorderColor = WinArenaPrimary,
                        unfocusedBorderColor = WinArenaBorder
                    ),
                    shape = RoundedCornerShape(12.dp)
                )

                if (errorMessage.isNotEmpty()) {
                    Spacer(modifier = Modifier.height(10.dp))
                    Text(errorMessage, color = StatusRejected, fontSize = 12.sp)
                }
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    if (newPwd.isNotEmpty() || currentPwd.isNotEmpty()) {
                        if (currentPwd.isEmpty()) {
                            errorMessage = "Ingresa tu contraseña actual"
                            return@Button
                        }
                        if (newPwd.isEmpty()) {
                            errorMessage = "Ingresa la nueva contraseña"
                            return@Button
                        }
                        if (newPwd != confirmPwd) {
                            errorMessage = "Las contraseñas no coinciden"
                            return@Button
                        }
                    }
                    onDismiss()
                },
                colors = ButtonDefaults.buttonColors(containerColor = WinArenaPrimary),
                shape = RoundedCornerShape(12.dp)
            ) {
                Text("Guardar Cambios")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Cancelar", color = WinArenaTextSecondary)
            }
        }
    )
}

@Composable
fun LogoutConfirmationDialog(onConfirm: () -> Unit, onDismiss: () -> Unit) {
    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = WinArenaSurface,
        icon = { Icon(Icons.AutoMirrored.Filled.Logout, null, tint = StatusRejected, modifier = Modifier.size(48.dp)) },
        title = { Text("Logout", color = Color.White) },
        text = { Text("Are you sure you want to sign out of Digital Verify?", color = WinArenaTextSecondary) },
        confirmButton = {
            Button(
                onClick = onConfirm,
                colors = ButtonDefaults.buttonColors(containerColor = StatusRejected),
                shape = RoundedCornerShape(8.dp)
            ) {
                Text("Logout")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Cancel", color = WinArenaTextSecondary)
            }
        }
    )
}
