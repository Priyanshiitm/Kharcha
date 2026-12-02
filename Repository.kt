package com.kharcha.app.data

import android.content.Context
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import org.json.JSONArray
import org.json.JSONObject
import java.io.File
import java.time.LocalDate

/**
 * Saara data phone ke andar hi (offline) ek JSON file mein save hota hai.
 * Koi server ya internet ki zaroorat nahi.
 */
class Repository(context: Context) {

    private val file = File(context.filesDir, "transactions.json")
    private val prefs = context.getSharedPreferences("kharcha_prefs", Context.MODE_PRIVATE)

    private val _transactions = MutableStateFlow(load())
    val transactions: StateFlow<List<Transaction>> = _transactions.asStateFlow()

    private val _settings = MutableStateFlow(loadSettings())
    val settings: StateFlow<AppSettings> = _settings.asStateFlow()

    fun upsert(tx: Transaction) {
        val updated = _transactions.value.filterNot { it.id == tx.id } + tx
        persist(updated)
    }

    fun delete(id: Long) {
        persist(_transactions.value.filterNot { it.id == id })
    }

    fun replaceAll(list: List<Transaction>) = persist(list)

    fun clearAll() = persist(emptyList())

    fun updateSettings(settings: AppSettings) {
        prefs.edit()
            .putFloat("budget", settings.monthlyBudget.toFloat())
            .putString("currency", settings.currency)
            .apply()
        _settings.value = settings
    }

    private fun persist(list: List<Transaction>) {
        val sorted = list.sortedWith(compareByDescending<Transaction> { it.date }.thenByDescending { it.id })
        _transactions.value = sorted
        val arr = JSONArray()
        sorted.forEach { tx ->
            arr.put(
                JSONObject()
                    .put("id", tx.id)
                    .put("type", tx.type.name)
                    .put("amount", tx.amount)
                    .put("category", tx.category.name)
                    .put("note", tx.note)
                    .put("date", tx.date.toEpochDay())
            )
        }
        try {
            val tmp = File(file.parentFile, "transactions.tmp")
            tmp.writeText(arr.toString())
            if (!tmp.renameTo(file)) {
                file.writeText(arr.toString())
                tmp.delete()
            }
        } catch (_: Exception) {
            // Storage error: data memory mein rahega, agli save par dobara try hoga
        }
    }

    private fun load(): List<Transaction> {
        return try {
            if (!file.exists()) return emptyList()
            val arr = JSONArray(file.readText())
            (0 until arr.length()).mapNotNull { i ->
                val o = arr.getJSONObject(i)
                runCatching {
                    Transaction(
                        id = o.getLong("id"),
                        type = TxType.valueOf(o.getString("type")),
                        amount = o.getDouble("amount"),
                        category = Category.valueOf(o.getString("category")),
                        note = o.optString("note", ""),
                        date = LocalDate.ofEpochDay(o.getLong("date"))
                    )
                }.getOrNull()
            }.sortedWith(compareByDescending<Transaction> { it.date }.thenByDescending { it.id })
        } catch (_: Exception) {
            emptyList()
        }
    }

    private fun loadSettings(): AppSettings = AppSettings(
        monthlyBudget = prefs.getFloat("budget", 0f).toDouble(),
        currency = prefs.getString("currency", "₹") ?: "₹"
    )
}
