package com.kharcha.app

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import com.kharcha.app.data.AppSettings
import com.kharcha.app.data.Category
import com.kharcha.app.data.Fmt
import com.kharcha.app.data.Repository
import com.kharcha.app.data.Transaction
import com.kharcha.app.data.TxType
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import java.io.File
import java.time.LocalDate
import java.time.YearMonth
import kotlin.random.Random

class ExpenseViewModel(app: Application) : AndroidViewModel(app) {

    private val repo = Repository(app)

    val transactions: StateFlow<List<Transaction>> = repo.transactions
    val settings: StateFlow<AppSettings> = repo.settings

    private val _month = MutableStateFlow(YearMonth.now())
    val month: StateFlow<YearMonth> = _month.asStateFlow()

    fun previousMonth() { _month.value = _month.value.minusMonths(1) }

    fun nextMonth() {
        if (_month.value < YearMonth.now()) _month.value = _month.value.plusMonths(1)
    }

    fun save(
        id: Long?,
        type: TxType,
        amount: Double,
        category: Category,
        note: String,
        date: LocalDate
    ) {
        repo.upsert(
            Transaction(
                id = id ?: System.currentTimeMillis(),
                type = type,
                amount = amount,
                category = category,
                note = note.trim(),
                date = date
            )
        )
    }

    fun delete(id: Long) = repo.delete(id)

    fun setBudget(value: Double) = repo.updateSettings(settings.value.copy(monthlyBudget = value))

    fun setCurrency(symbol: String) = repo.updateSettings(settings.value.copy(currency = symbol))

    fun clearAll() = repo.clearAll()

    /** CSV file banata hai jo share (WhatsApp, Gmail, Drive) ki ja sakti hai */
    fun exportCsv(): File {
        val dir = File(getApplication<Application>().cacheDir, "exports").apply { mkdirs() }
        val file = File(dir, "kharcha_export.csv")
        val sb = StringBuilder("Date,Type,Category,Amount,Note\n")
        transactions.value.forEach { tx ->
            val note = tx.note.replace("\"", "\"\"")
            sb.append(tx.date).append(',')
                .append(tx.type.name.lowercase()).append(',')
                .append('"').append(tx.category.label).append('"').append(',')
                .append(tx.amount).append(',')
                .append('"').append(note).append('"').append('\n')
        }
        file.writeText(sb.toString())
        return file
    }

    /** Demo ke liye pichhle 4 mahine ka sample data */
    fun loadDemoData() {
        val rnd = Random(42)
        val list = mutableListOf<Transaction>()
        var id = System.currentTimeMillis()
        val today = LocalDate.now()
        val start = today.minusMonths(4).withDayOfMonth(1)
        var d = start
        val notes = mapOf(
            Category.FOOD to listOf("Swiggy order", "Lunch with friends", "Chai & samosa", "Zomato dinner"),
            Category.GROCERIES to listOf("BigBasket", "Vegetables", "DMart monthly"),
            Category.TRANSPORT to listOf("Uber", "Metro recharge", "Petrol", "Auto"),
            Category.SHOPPING to listOf("Amazon", "Myntra", "Shoes"),
            Category.ENTERTAINMENT to listOf("Movie tickets", "Netflix", "Spotify"),
            Category.HEALTH to listOf("Pharmacy", "Gym"),
        )
        while (!d.isAfter(today)) {
            if (d.dayOfMonth == 1) {
                list += Transaction(id++, TxType.INCOME, 55000.0, Category.SALARY, "Monthly salary", d)
                list += Transaction(id++, TxType.EXPENSE, 15000.0, Category.RENT, "House rent", d)
            }
            if (d.dayOfMonth == 5) {
                list += Transaction(id++, TxType.EXPENSE, (1200 + rnd.nextInt(900)).toDouble(), Category.BILLS, "Electricity bill", d)
                list += Transaction(id++, TxType.EXPENSE, 599.0, Category.BILLS, "Mobile & WiFi", d)
            }
            if (d.dayOfMonth == 18 && rnd.nextBoolean()) {
                list += Transaction(id++, TxType.INCOME, (5000 + rnd.nextInt(10000)).toDouble(), Category.FREELANCE, "Freelance project", d)
            }
            repeat(rnd.nextInt(0, 3)) {
                val cat = notes.keys.random(rnd)
                val amount = when (cat) {
                    Category.FOOD -> 80 + rnd.nextInt(600)
                    Category.GROCERIES -> 300 + rnd.nextInt(1800)
                    Category.TRANSPORT -> 40 + rnd.nextInt(450)
                    Category.SHOPPING -> 500 + rnd.nextInt(3000)
                    Category.ENTERTAINMENT -> 150 + rnd.nextInt(700)
                    else -> 200 + rnd.nextInt(1200)
                }
                list += Transaction(id++, TxType.EXPENSE, amount.toDouble(), cat, notes.getValue(cat).random(rnd), d)
            }
            d = d.plusDays(1)
        }
        repo.replaceAll(list)
        if (settings.value.monthlyBudget <= 0.0) setBudget(35000.0)
    }

    fun money(amount: Double) = Fmt.money(amount, settings.value.currency)
}
