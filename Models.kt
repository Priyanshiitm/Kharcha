package com.kharcha.app.data

import androidx.compose.ui.graphics.Color
import java.time.LocalDate

enum class TxType { EXPENSE, INCOME }

enum class Category(
    val label: String,
    val emoji: String,
    private val argb: Long,
    val type: TxType
) {
    FOOD("Food & Dining", "🍔", 0xFFFF7043, TxType.EXPENSE),
    GROCERIES("Groceries", "🛒", 0xFF66BB6A, TxType.EXPENSE),
    TRANSPORT("Transport", "🚕", 0xFF42A5F5, TxType.EXPENSE),
    SHOPPING("Shopping", "🛍️", 0xFFAB47BC, TxType.EXPENSE),
    BILLS("Bills & Utilities", "💡", 0xFFFFB300, TxType.EXPENSE),
    RENT("Rent", "🏠", 0xFF8D6E63, TxType.EXPENSE),
    HEALTH("Health", "💊", 0xFFEF5350, TxType.EXPENSE),
    ENTERTAINMENT("Entertainment", "🎬", 0xFFEC407A, TxType.EXPENSE),
    EDUCATION("Education", "📚", 0xFF5C6BC0, TxType.EXPENSE),
    TRAVEL("Travel", "✈️", 0xFF26C6DA, TxType.EXPENSE),
    OTHER("Other", "📦", 0xFF78909C, TxType.EXPENSE),

    SALARY("Salary", "💼", 0xFF2E7D32, TxType.INCOME),
    FREELANCE("Freelance", "💻", 0xFF00897B, TxType.INCOME),
    GIFT("Gifts", "🎁", 0xFFD81B60, TxType.INCOME),
    OTHER_INCOME("Other income", "💰", 0xFF7CB342, TxType.INCOME);

    val color: Color get() = Color(argb)

    companion object {
        fun forType(type: TxType): List<Category> = entries.filter { it.type == type }
    }
}

data class Transaction(
    val id: Long,
    val type: TxType,
    val amount: Double,
    val category: Category,
    val note: String,
    val date: LocalDate
)

data class AppSettings(
    val monthlyBudget: Double = 0.0,
    val currency: String = "₹"
)
