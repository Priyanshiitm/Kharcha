package com.kharcha.app.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Clear
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.kharcha.app.data.AppSettings
import com.kharcha.app.data.Fmt
import com.kharcha.app.data.Stats
import com.kharcha.app.data.Transaction
import com.kharcha.app.data.TxType
import com.kharcha.app.ui.components.EmptyState
import com.kharcha.app.ui.components.MonthSelector
import com.kharcha.app.ui.components.SectionCard
import com.kharcha.app.ui.components.TransactionRow
import com.kharcha.app.ui.theme.IncomeGreen
import java.time.YearMonth

@Composable
fun TransactionsScreen(
    all: List<Transaction>,
    settings: AppSettings,
    month: YearMonth,
    contentPadding: PaddingValues,
    onPrev: () -> Unit,
    onNext: () -> Unit,
    onEdit: (Transaction) -> Unit
) {
    var query by rememberSaveable { mutableStateOf("") }
    var filter by rememberSaveable { mutableStateOf("ALL") }
    val cur = settings.currency

    val filtered = Stats.inMonth(all, month).filter { tx ->
        (filter == "ALL" || tx.type.name == filter) &&
                (query.isBlank() ||
                        tx.note.contains(query, ignoreCase = true) ||
                        tx.category.label.contains(query, ignoreCase = true))
    }
    val grouped = filtered.groupBy { it.date }

    LazyColumn(
        Modifier.fillMaxSize(),
        contentPadding = PaddingValues(
            start = 16.dp, end = 16.dp,
            top = contentPadding.calculateTopPadding() + 8.dp,
            bottom = contentPadding.calculateBottomPadding() + 88.dp
        ),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        item {
            Text("Transactions", style = MaterialTheme.typography.headlineSmall, modifier = Modifier.padding(horizontal = 4.dp))
        }
        item { MonthSelector(month, onPrev, onNext) }
        item {
            OutlinedTextField(
                value = query,
                onValueChange = { query = it },
                modifier = Modifier.fillMaxWidth(),
                placeholder = { Text("Search notes or categories") },
                leadingIcon = { Icon(Icons.Default.Search, contentDescription = null) },
                trailingIcon = {
                    if (query.isNotEmpty()) IconButton(onClick = { query = "" }) {
                        Icon(Icons.Default.Clear, contentDescription = "Clear")
                    }
                },
                singleLine = true,
                shape = MaterialTheme.shapes.medium,
                colors = OutlinedTextFieldDefaults.colors(
                    unfocusedContainerColor = MaterialTheme.colorScheme.surface,
                    focusedContainerColor = MaterialTheme.colorScheme.surface,
                    unfocusedBorderColor = MaterialTheme.colorScheme.outlineVariant
                )
            )
        }
        item {
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                listOf("ALL" to "All", "EXPENSE" to "Expenses", "INCOME" to "Income").forEach { (key, label) ->
                    FilterChip(
                        selected = filter == key,
                        onClick = { filter = key },
                        label = { Text(label) }
                    )
                }
            }
        }

        if (grouped.isEmpty()) {
            item {
                SectionCard {
                    EmptyState(
                        "🔍",
                        if (query.isNotBlank() || filter != "ALL") "No matching transactions" else "No transactions this month",
                        "Try a different month or add a new entry with the + button."
                    )
                }
            }
        }

        grouped.forEach { (date, dayItems) ->
            item(key = "h_${date.toEpochDay()}") {
                val dayNet = dayItems.sumOf { if (it.type == TxType.INCOME) it.amount else -it.amount }
                Row(
                    Modifier.fillMaxWidth().padding(start = 4.dp, end = 4.dp, top = 6.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        Fmt.dayHeader(date),
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.weight(1f)
                    )
                    Text(
                        (if (dayNet >= 0) "+" else "−") + Fmt.money(kotlin.math.abs(dayNet), cur),
                        style = MaterialTheme.typography.labelMedium,
                        color = if (dayNet >= 0) IncomeGreen else MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
            item(key = "g_${date.toEpochDay()}") {
                SectionCard {
                    dayItems.forEach { tx ->
                        TransactionRow(tx, cur, showDate = false) { onEdit(tx) }
                    }
                }
            }
        }
        item { Spacer(Modifier.height(8.dp)) }
    }
}
