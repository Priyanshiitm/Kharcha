package com.kharcha.app.data

import java.text.NumberFormat
import java.time.LocalDate
import java.time.YearMonth
import java.time.format.DateTimeFormatter
import java.time.format.TextStyle
import java.util.Locale
import kotlin.math.abs

object Stats {

    fun inMonth(list: List<Transaction>, month: YearMonth): List<Transaction> =
        list.filter { YearMonth.from(it.date) == month }

    fun total(list: List<Transaction>, type: TxType): Double =
        list.filter { it.type == type }.sumOf { it.amount }

    /** Category-wise kharcha, sabse bada pehle */
    fun byCategory(list: List<Transaction>, type: TxType = TxType.EXPENSE): List<Pair<Category, Double>> =
        list.filter { it.type == type }
            .groupBy { it.category }
            .map { (cat, items) -> cat to items.sumOf { it.amount } }
            .sortedByDescending { it.second }

    /** Mahine ke har din ka kharcha (index 0 = 1st tarikh) */
    fun dailyExpenses(list: List<Transaction>, month: YearMonth): List<Double> {
        val days = DoubleArray(month.lengthOfMonth())
        list.forEach {
            if (it.type == TxType.EXPENSE && YearMonth.from(it.date) == month) {
                days[it.date.dayOfMonth - 1] += it.amount
            }
        }
        return days.toList()
    }

    data class MonthSummary(val month: YearMonth, val income: Double, val expense: Double)

    fun lastMonths(list: List<Transaction>, endMonth: YearMonth, count: Int = 6): List<MonthSummary> =
        (count - 1 downTo 0).map { back ->
            val m = endMonth.minusMonths(back.toLong())
            val items = inMonth(list, m)
            MonthSummary(m, total(items, TxType.INCOME), total(items, TxType.EXPENSE))
        }
}

object Fmt {
    private val indian = NumberFormat.getNumberInstance(Locale("en", "IN")).apply {
        maximumFractionDigits = 2
        minimumFractionDigits = 0
    }
    private val western = NumberFormat.getNumberInstance(Locale.US).apply {
        maximumFractionDigits = 2
        minimumFractionDigits = 0
    }

    fun money(amount: Double, symbol: String): String {
        val nf = if (symbol == "₹") indian else western
        val sign = if (amount < 0) "-" else ""
        return "$sign$symbol${nf.format(abs(amount))}"
    }

    /** Graph labels ke liye chhota format: 1.2K, 3.4L */
    fun compact(amount: Double, symbol: String): String {
        val a = abs(amount)
        val text = when {
            symbol == "₹" && a >= 1_00_00_000 -> String.format(Locale.US, "%.1fCr", a / 1_00_00_000)
            symbol == "₹" && a >= 1_00_000 -> String.format(Locale.US, "%.1fL", a / 1_00_000)
            a >= 1_000_000 -> String.format(Locale.US, "%.1fM", a / 1_000_000)
            a >= 1_000 -> String.format(Locale.US, "%.1fK", a / 1_000)
            else -> String.format(Locale.US, "%.0f", a)
        }.replace(".0", "")
        return symbol + text
    }

    fun monthTitle(m: YearMonth): String =
        m.month.getDisplayName(TextStyle.FULL, Locale.getDefault()) + " " + m.year

    fun monthShort(m: YearMonth): String =
        m.month.getDisplayName(TextStyle.SHORT, Locale.getDefault())

    private val dayFmt = DateTimeFormatter.ofPattern("EEE, d MMM", Locale.getDefault())
    private val fullFmt = DateTimeFormatter.ofPattern("d MMM yyyy", Locale.getDefault())

    fun dayHeader(d: LocalDate): String {
        val today = LocalDate.now()
        return when (d) {
            today -> "Today"
            today.minusDays(1) -> "Yesterday"
            else -> d.format(dayFmt)
        }
    }

    fun fullDate(d: LocalDate): String = d.format(fullFmt)
}
