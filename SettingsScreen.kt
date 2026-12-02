package com.kharcha.app.ui.screens

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.kharcha.app.data.AppSettings
import com.kharcha.app.data.Fmt
import com.kharcha.app.ui.components.SectionCard
import com.kharcha.app.ui.theme.ExpenseRed

@Composable
fun SettingsScreen(
    settings: AppSettings,
    txCount: Int,
    contentPadding: PaddingValues,
    onEditBudget: () -> Unit,
    onCurrency: (String) -> Unit,
    onExport: () -> Unit,
    onLoadDemo: () -> Unit,
    onClearAll: () -> Unit
) {
    var confirmClear by remember { mutableStateOf(false) }
    var confirmDemo by remember { mutableStateOf(false) }

    LazyColumn(
        Modifier.fillMaxSize(),
        contentPadding = PaddingValues(
            start = 16.dp, end = 16.dp,
            top = contentPadding.calculateTopPadding() + 8.dp,
            bottom = contentPadding.calculateBottomPadding() + 24.dp
        ),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        item {
            Text("Settings", style = MaterialTheme.typography.headlineSmall, modifier = Modifier.padding(horizontal = 4.dp))
        }
        item {
            SectionCard("Preferences") {
                SettingRow(
                    "🎯", "Monthly budget",
                    if (settings.monthlyBudget > 0) Fmt.money(settings.monthlyBudget, settings.currency) else "Not set",
                    onEditBudget
                )
                HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
                Column(Modifier.padding(vertical = 12.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text("💱", fontSize = 22.sp)
                        Spacer(Modifier.width(14.dp))
                        Text("Currency", style = MaterialTheme.typography.bodyLarge)
                    }
                    Row(
                        Modifier.padding(start = 40.dp, top = 8.dp),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        listOf("₹", "$", "€", "£", "¥").forEach { sym ->
                            FilterChip(
                                selected = settings.currency == sym,
                                onClick = { onCurrency(sym) },
                                label = { Text(sym) }
                            )
                        }
                    }
                }
            }
        }
        item {
            SectionCard("Your data") {
                SettingRow("📤", "Export to CSV", "Share in Excel, Sheets, WhatsApp or email", onExport)
                HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
                SettingRow("✨", "Load sample data", "Fills the app with 4 months of demo entries") { confirmDemo = true }
                HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
                SettingRow("🗑️", "Delete all data", "$txCount transactions stored on this phone", danger = true) {
                    confirmClear = true
                }
            }
        }
        item {
                        SectionCard("About") {
                SettingRow("👨‍💻", "Made by Priyansh Dwivedi", "Designed & developed with ❤️") {}
                HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
                SettingRow("💕", "With the contribution of Phalguni", "This app is dedicated to her") {}
                HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
                SettingRow("🔒", "100% private", "Your data never leaves your phone. No login, no ads.") {}
                HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
                SettingRow("ℹ️", "Kharcha", "Version 1.0") {}
            }
        }
    }

    if (confirmClear) {
        AlertDialog(
            onDismissRequest = { confirmClear = false },
            title = { Text("Delete everything?") },
            text = { Text("All $txCount transactions will be permanently deleted. Export a CSV first if you want a backup.") },
            confirmButton = {
                TextButton(onClick = { confirmClear = false; onClearAll() }) { Text("Delete all", color = ExpenseRed) }
            },
            dismissButton = { TextButton(onClick = { confirmClear = false }) { Text("Cancel") } }
        )
    }
    if (confirmDemo) {
        AlertDialog(
            onDismissRequest = { confirmDemo = false },
            title = { Text("Load sample data?") },
            text = { Text("This replaces your current transactions with demo entries.") },
            confirmButton = {
                TextButton(onClick = { confirmDemo = false; onLoadDemo() }) { Text("Load") }
            },
            dismissButton = { TextButton(onClick = { confirmDemo = false }) { Text("Cancel") } }
        )
    }
}

@Composable
private fun SettingRow(
    emoji: String,
    title: String,
    subtitle: String,
    onClick: () -> Unit
) = SettingRow(emoji, title, subtitle, danger = false, onClick = onClick)

@Composable
private fun SettingRow(
    emoji: String,
    title: String,
    subtitle: String,
    danger: Boolean,
    onClick: () -> Unit
) {
    Row(
        Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
            .padding(vertical = 12.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(emoji, fontSize = 22.sp)
        Spacer(Modifier.width(14.dp))
        Column(Modifier.weight(1f)) {
            Text(
                title,
                style = MaterialTheme.typography.bodyLarge,
                color = if (danger) ExpenseRed else Color.Unspecified
            )
            Text(subtitle, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
    }
}

@Composable
fun BudgetDialog(current: Double, currency: String, onDismiss: () -> Unit, onSave: (Double) -> Unit) {
    var text by remember { mutableStateOf(if (current > 0) current.toLong().toString() else "") }
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Monthly budget") },
        text = {
            Column {
                Text(
                    "How much do you want to spend in a month at most?",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Spacer(Modifier.width(0.dp))
                OutlinedTextField(
                    value = text,
                    onValueChange = { v -> if (v.all { it.isDigit() } && v.length <= 9) text = v },
                    prefix = { Text(currency) },
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    modifier = Modifier.fillMaxWidth().padding(top = 12.dp)
                )
            }
        },
        confirmButton = {
            TextButton(onClick = { onSave(text.toDoubleOrNull() ?: 0.0) }) { Text("Save") }
        },
        dismissButton = { TextButton(onClick = onDismiss) { Text("Cancel") } }
    )
}
