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
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.kharcha.app.data.AppSettings
import com.kharcha.app.data.Fmt
import com.kharcha.app.data.Stats
import com.kharcha.app.data.Transaction
import com.kharcha.app.data.TxType
import com.kharcha.app.ui.components.AmountChange
import com.kharcha.app.ui.components.BarChart
import com.kharcha.app.ui.components.CategoryBadge
import com.kharcha.app.ui.components.DonutChart
import com.kharcha.app.ui.components.EmptyState
import com.kharcha.app.ui.components.MonthSelector
import com.kharcha.app.ui.components.SectionCard
import com.kharcha.app.ui.theme.ExpenseRed
import com.kharcha.app.ui.theme.IncomeGreen
import java.time.LocalDate
import java.time.YearMonth

@Composable
fun AnalyticsScreen(
    all: List<Transaction>,
    settings: AppSettings,
    month: YearMonth,
    contentPadding: PaddingValues,
    onPrev: () -> Unit,
    onNext: () -> Unit
) {
    val cur = settings.currency
    val monthTx = Stats.inMonth(all, month)
    val spent = Stats.total(monthTx, TxType.EXPENSE)
    val prevSpent = Stats.total(Stats.inMonth(all, month.minusMonths(1)), TxType.EXPENSE)
    val byCat = Stats.byCategory(monthTx)
    val daily = Stats.dailyExpenses(all, month)
    val trend = Stats.lastMonths(all, month, 6)

    val isCurrent = month == YearMonth.now()
    val daysCounted = if (isCurrent) LocalDate.now().dayOfMonth else month.lengthOfMonth()
    val avgPerDay = if (daysCounted > 0) spent / daysCounted else 0.0
    val maxDayIdx = daily.indices.maxByOrNull { daily[it] } ?: -1
    val change = if (prevSpent > 0) (spent - prevSpent) / prevSpent * 100 else null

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
            Text("Analytics", style = MaterialTheme.typography.headlineSmall, modifier = Modifier.padding(horizontal = 4.dp))
        }
        item { MonthSelector(month, onPrev, onNext) }

        if (monthTx.none { it.type == TxType.EXPENSE }) {
            item {
                SectionCard {
                    EmptyState("📊", "No expenses in ${Fmt.monthTitle(month)}", "Add a few expenses and your charts will show up here.")
                }
            }
        } else {
            // Quick insight tiles
            item {
                Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                    InsightTile("Total spent", Fmt.money(spent, cur), Modifier.weight(1f)) {
                        AmountChange(change)
                        if (change != null) Text(
                            " vs last month",
                            style = MaterialTheme.typography.labelMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    InsightTile("Daily average", Fmt.money(avgPerDay, cur), Modifier.weight(1f)) {
                        Text(
                            "over $daysCounted days",
                            style = MaterialTheme.typography.labelMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }
            item {
                Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                    val top = byCat.firstOrNull()
                    InsightTile("Top category", top?.let { "${it.first.emoji} ${it.first.label}" } ?: "-", Modifier.weight(1f)) {
                        if (top != null) Text(
                            Fmt.money(top.second, cur),
                            style = MaterialTheme.typography.labelMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    InsightTile(
                        "Biggest day",
                        if (maxDayIdx >= 0) Fmt.fullDate(month.atDay(maxDayIdx + 1)).substringBeforeLast(" ") else "-",
                        Modifier.weight(1f)
                    ) {
                        if (maxDayIdx >= 0) Text(
                            Fmt.money(daily[maxDayIdx], cur),
                            style = MaterialTheme.typography.labelMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }

            item {
                SectionCard("Daily spending") {
                    Text(
                        "Tap a bar to see the amount",
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Spacer(Modifier.height(8.dp))
                    BarChart(
                        series = listOf(daily),
                        colors = listOf(MaterialTheme.colorScheme.primary),
                        labels = (1..daily.size).map { it.toString() },
                        modifier = Modifier.fillMaxWidth().height(190.dp),
                        highlightIndex = if (isCurrent) LocalDate.now().dayOfMonth - 1 else -1,
                        labelEvery = 5,
                        valueLabel = { Fmt.compact(it, cur) }
                    )
                }
            }

            item {
                SectionCard("Category breakdown") {
                    Box(Modifier.fillMaxWidth(), contentAlignment = Alignment.Center) {
                        DonutChart(
                            slices = byCat.map { it.first.color to it.second },
                            modifier = Modifier.size(190.dp),
                            thickness = 26.dp
                        ) {
                            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                Text("${byCat.size} categories", style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                Text(Fmt.money(spent, cur), style = MaterialTheme.typography.titleLarge)
                            }
                        }
                    }
                    Spacer(Modifier.height(18.dp))
                    byCat.forEach { (cat, amt) ->
                        val pct = (amt / spent).toFloat()
                        Row(Modifier.padding(vertical = 7.dp), verticalAlignment = Alignment.CenterVertically) {
                            CategoryBadge(cat, size = 36)
                            Spacer(Modifier.width(12.dp))
                            Column(Modifier.weight(1f)) {
                                Row {
                                    Text(cat.label, style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.Medium, modifier = Modifier.weight(1f))
                                    Text(Fmt.money(amt, cur), style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.SemiBold)
                                }
                                Spacer(Modifier.height(6.dp))
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    LinearProgressIndicator(
                                        progress = { pct },
                                        modifier = Modifier.weight(1f).height(6.dp).clip(CircleShape),
                                        color = cat.color,
                                        trackColor = MaterialTheme.colorScheme.surfaceVariant,
                                        strokeCap = StrokeCap.Round
                                    )
                                    Spacer(Modifier.width(8.dp))
                                    Text(
                                        "${(pct * 100).toInt()}%",
                                        style = MaterialTheme.typography.labelMedium,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                                        modifier = Modifier.width(34.dp)
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }

        if (trend.any { it.income > 0 || it.expense > 0 }) {
            item {
                SectionCard("Last 6 months") {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        LegendDot(IncomeGreen, "Income")
                        Spacer(Modifier.width(16.dp))
                        LegendDot(ExpenseRed, "Expense")
                    }
                    Spacer(Modifier.height(8.dp))
                    BarChart(
                        series = listOf(trend.map { it.income }, trend.map { it.expense }),
                        colors = listOf(IncomeGreen, ExpenseRed),
                        labels = trend.map { Fmt.monthShort(it.month) },
                        modifier = Modifier.fillMaxWidth().height(200.dp),
                        highlightIndex = trend.lastIndex,
                        valueLabel = { Fmt.compact(it, cur) }
                    )
                    Spacer(Modifier.height(12.dp))
                    val totalIn = trend.sumOf { it.income }
                    val totalOut = trend.sumOf { it.expense }
                    if (totalIn > 0) {
                        val saved = (totalIn - totalOut) / totalIn * 100
                        Text(
                            if (saved >= 0) "You saved ${saved.toInt()}% of your income in these 6 months 🎉"
                            else "You spent ${(-saved).toInt()}% more than you earned in these 6 months",
                            style = MaterialTheme.typography.bodyMedium,
                            color = if (saved >= 0) IncomeGreen else ExpenseRed
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun InsightTile(
    label: String,
    value: String,
    modifier: Modifier,
    footer: @Composable () -> Unit
) {
    SectionCard(modifier = modifier) {
        Text(label, style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
        Spacer(Modifier.height(4.dp))
        Text(value, style = MaterialTheme.typography.titleMedium, maxLines = 1)
        Spacer(Modifier.height(4.dp))
        Row(verticalAlignment = Alignment.CenterVertically) { footer() }
    }
}

@Composable
private fun LegendDot(color: androidx.compose.ui.graphics.Color, label: String) {
    Row(verticalAlignment = Alignment.CenterVertically) {
        Box(Modifier.size(10.dp).clip(CircleShape).background(color))
        Spacer(Modifier.width(6.dp))
        Text(label, style = MaterialTheme.typography.labelMedium)
    }
}
