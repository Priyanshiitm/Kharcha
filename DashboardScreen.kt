package com.kharcha.app.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.kharcha.app.data.AppSettings
import com.kharcha.app.data.Fmt
import com.kharcha.app.data.Stats
import com.kharcha.app.data.Transaction
import com.kharcha.app.data.TxType
import com.kharcha.app.ui.components.DonutChart
import com.kharcha.app.ui.components.EmptyState
import com.kharcha.app.ui.components.MonthSelector
import com.kharcha.app.ui.components.SectionCard
import com.kharcha.app.ui.components.TransactionRow
import com.kharcha.app.ui.theme.Brand
import com.kharcha.app.ui.theme.BrandDark
import com.kharcha.app.ui.theme.ExpenseRed
import com.kharcha.app.ui.theme.IncomeGreen
import java.time.LocalDate
import java.time.YearMonth

@Composable
fun DashboardScreen(
    all: List<Transaction>,
    settings: AppSettings,
    month: YearMonth,
    contentPadding: PaddingValues,
    onPrev: () -> Unit,
    onNext: () -> Unit,
    onEdit: (Transaction) -> Unit,
    onSeeAll: () -> Unit,
    onSetBudget: () -> Unit,
    onLoadDemo: () -> Unit
) {
    val cur = settings.currency
    val monthTx = Stats.inMonth(all, month)
    val spent = Stats.total(monthTx, TxType.EXPENSE)
    val income = Stats.total(monthTx, TxType.INCOME)
    val byCat = Stats.byCategory(monthTx)

    LazyColumn(
        Modifier.fillMaxSize(),
        contentPadding = PaddingValues(
            start = 16.dp, end = 16.dp,
            top = contentPadding.calculateTopPadding() + 8.dp,
            bottom = contentPadding.calculateBottomPadding() + 88.dp
        ),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        item {
            Column(Modifier.padding(horizontal = 4.dp)) {
                Text(greeting(), style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                Text("Your money, simplified", style = MaterialTheme.typography.headlineSmall)
            }
        }
        item { MonthSelector(month, onPrev, onNext) }

        item { BalanceCard(spent, income, cur) }

        item { BudgetCard(spent, settings.monthlyBudget, month, cur, onSetBudget) }

        if (all.isEmpty()) {
            item {
                SectionCard {
                    EmptyState(
                        "👛", "No transactions yet",
                        "Tap the + button to add your first expense, or load sample data to explore the app."
                    )
                    OutlinedButton(onClick = onLoadDemo, modifier = Modifier.fillMaxWidth()) {
                        Text("Load sample data")
                    }
                }
            }
        }

        if (byCat.isNotEmpty()) {
            item {
                SectionCard("Where your money went") {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        DonutChart(
                            slices = byCat.map { it.first.color to it.second },
                            modifier = Modifier.size(140.dp),
                            thickness = 18.dp
                        ) {
                            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                Text("Spent", style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                Text(Fmt.compact(spent, cur), style = MaterialTheme.typography.titleMedium)
                            }
                        }
                        Spacer(Modifier.width(18.dp))
                        Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            byCat.take(5).forEach { (cat, amt) ->
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Box(Modifier.size(10.dp).clip(CircleShape).background(cat.color))
                                    Spacer(Modifier.width(8.dp))
                                    Text(cat.label, style = MaterialTheme.typography.bodyMedium, modifier = Modifier.weight(1f), maxLines = 1)
                                    Text(
                                        "${(amt / spent * 100).toInt()}%",
                                        style = MaterialTheme.typography.labelMedium,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }

        if (monthTx.isNotEmpty()) {
            item {
                SectionCard {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text("Recent transactions", style = MaterialTheme.typography.titleMedium, modifier = Modifier.weight(1f))
                        TextButton(onClick = onSeeAll) { Text("See all") }
                    }
                    monthTx.take(5).forEach { tx ->
                        TransactionRow(tx, cur, showDate = true) { onEdit(tx) }
                    }
                }
            }
        } else if (all.isNotEmpty()) {
            item {
                SectionCard {
                    EmptyState("🗓️", "Nothing in ${Fmt.monthTitle(month)}", "No transactions were added this month.")
                }
            }
        }
    }
}

@Composable
private fun BalanceCard(spent: Double, income: Double, cur: String) {
    val balance = income - spent
    Box(
        Modifier
            .fillMaxWidth()
            .clip(MaterialTheme.shapes.large)
            .background(Brush.linearGradient(listOf(Brand, BrandDark, Color(0xFF6D28D9))))
            .padding(20.dp)
    ) {
        Column {
            Text("Spent this month", color = Color.White.copy(alpha = 0.8f), style = MaterialTheme.typography.bodyMedium)
            Spacer(Modifier.height(4.dp))
            Text(Fmt.money(spent, cur), color = Color.White, style = MaterialTheme.typography.displaySmall)
            Spacer(Modifier.height(18.dp))
            Row {
                MiniStat("Income", Fmt.money(income, cur), "↓", Modifier.weight(1f))
                MiniStat("Balance", Fmt.money(balance, cur), if (balance >= 0) "✓" else "!", Modifier.weight(1f))
            }
        }
    }
}

@Composable
private fun MiniStat(label: String, value: String, icon: String, modifier: Modifier) {
    Row(modifier, verticalAlignment = Alignment.CenterVertically) {
        Box(
            Modifier.size(30.dp).clip(CircleShape).background(Color.White.copy(alpha = 0.18f)),
            contentAlignment = Alignment.Center
        ) { Text(icon, color = Color.White, fontWeight = FontWeight.Bold) }
        Spacer(Modifier.width(8.dp))
        Column {
            Text(label, color = Color.White.copy(alpha = 0.75f), style = MaterialTheme.typography.labelMedium)
            Text(value, color = Color.White, style = MaterialTheme.typography.titleMedium, maxLines = 1)
        }
    }
}

@Composable
private fun BudgetCard(spent: Double, budget: Double, month: YearMonth, cur: String, onSetBudget: () -> Unit) {
    SectionCard {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Text("Monthly budget", style = MaterialTheme.typography.titleMedium, modifier = Modifier.weight(1f))
            TextButton(onClick = onSetBudget) { Text(if (budget > 0) "Edit" else "Set budget") }
        }
        if (budget <= 0) {
            Text(
                "Set a monthly budget to see how much you can still spend each day.",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            return@SectionCard
        }
        val ratio = (spent / budget).toFloat()
        val barColor = when {
            ratio >= 1f -> ExpenseRed
            ratio >= 0.8f -> Color(0xFFF59E0B)
            else -> IncomeGreen
        }
        Spacer(Modifier.height(4.dp))
        LinearProgressIndicator(
            progress = { ratio.coerceIn(0f, 1f) },
            modifier = Modifier.fillMaxWidth().height(10.dp).clip(CircleShape),
            color = barColor,
            trackColor = MaterialTheme.colorScheme.surfaceVariant,
            strokeCap = StrokeCap.Round
        )
        Spacer(Modifier.height(10.dp))
        val left = budget - spent
        Row {
            Text(
                if (left >= 0) "${Fmt.money(left, cur)} left" else "${Fmt.money(-left, cur)} over budget",
                style = MaterialTheme.typography.bodyLarge,
                fontWeight = FontWeight.SemiBold,
                color = if (left >= 0) MaterialTheme.colorScheme.onSurface else ExpenseRed,
                modifier = Modifier.weight(1f)
            )
            Text(
                "of ${Fmt.money(budget, cur)}",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
        if (month == YearMonth.now() && left > 0) {
            val daysLeft = month.lengthOfMonth() - LocalDate.now().dayOfMonth + 1
            Spacer(Modifier.height(4.dp))
            Text(
                "You can spend about ${Fmt.money(left / daysLeft, cur)} per day for the next $daysLeft days",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}

private fun greeting(): String {
    val h = java.time.LocalTime.now().hour
    return when {
        h < 12 -> "Good morning 👋"
        h < 17 -> "Good afternoon 👋"
        else -> "Good evening 👋"
    }
}
