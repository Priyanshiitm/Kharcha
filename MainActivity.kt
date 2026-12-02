package com.kharcha.app

import android.content.Intent
import android.os.Bundle
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.List
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material3.ExtendedFloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.core.content.FileProvider
import androidx.lifecycle.viewmodel.compose.viewModel
import com.kharcha.app.data.Transaction
import com.kharcha.app.ui.screens.AddEditSheet
import com.kharcha.app.ui.screens.AnalyticsScreen
import com.kharcha.app.ui.screens.BudgetDialog
import com.kharcha.app.ui.screens.DashboardScreen
import com.kharcha.app.ui.screens.SettingsScreen
import com.kharcha.app.ui.screens.TransactionsScreen
import com.kharcha.app.ui.theme.KharchaTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            KharchaTheme {
                KharchaApp()
            }
        }
    }
}

private data class Tab(val label: String, val icon: @Composable () -> Unit)

@Composable
fun KharchaApp(vm: ExpenseViewModel = viewModel()) {
    val context = LocalContext.current
    val all by vm.transactions.collectAsState()
    val settings by vm.settings.collectAsState()
    val month by vm.month.collectAsState()

    var tab by rememberSaveable { mutableIntStateOf(0) }
    var sheetOpen by remember { mutableStateOf(false) }
    var editing by remember { mutableStateOf<Transaction?>(null) }
    var budgetDialog by remember { mutableStateOf(false) }

    fun openEditor(tx: Transaction?) {
        editing = tx
        sheetOpen = true
    }

    val tabs = listOf(
        Tab("Home") { Icon(Icons.Default.Home, contentDescription = null) },
        Tab("Analytics") { Icon(painterResource(R.drawable.ic_chart), contentDescription = null) },
        Tab("History") { Icon(Icons.Default.List, contentDescription = null) },
        Tab("Settings") { Icon(Icons.Default.Settings, contentDescription = null) },
    )

    Scaffold(
        containerColor = MaterialTheme.colorScheme.background,
        bottomBar = {
            NavigationBar(containerColor = MaterialTheme.colorScheme.surface) {
                tabs.forEachIndexed { i, t ->
                    NavigationBarItem(
                        selected = tab == i,
                        onClick = { tab = i },
                        icon = t.icon,
                        label = { Text(t.label) }
                    )
                }
            }
        },
        floatingActionButton = {
            if (tab != 3) {
                ExtendedFloatingActionButton(
                    onClick = { openEditor(null) },
                    icon = { Icon(Icons.Default.Add, contentDescription = null) },
                    text = { Text("Add") },
                    containerColor = MaterialTheme.colorScheme.primary,
                    contentColor = MaterialTheme.colorScheme.onPrimary
                )
            }
        }
    ) { padding ->
        AnimatedContent(
            targetState = tab,
            transitionSpec = { fadeIn() togetherWith fadeOut() },
            label = "tabs"
        ) { current ->
            Box(Modifier.fillMaxSize()) {
                when (current) {
                    0 -> DashboardScreen(
                        all = all, settings = settings, month = month, contentPadding = padding,
                        onPrev = vm::previousMonth, onNext = vm::nextMonth,
                        onEdit = { openEditor(it) },
                        onSeeAll = { tab = 2 },
                        onSetBudget = { budgetDialog = true },
                        onLoadDemo = { vm.loadDemoData() }
                    )
                    1 -> AnalyticsScreen(
                        all = all, settings = settings, month = month, contentPadding = padding,
                        onPrev = vm::previousMonth, onNext = vm::nextMonth
                    )
                    2 -> TransactionsScreen(
                        all = all, settings = settings, month = month, contentPadding = padding,
                        onPrev = vm::previousMonth, onNext = vm::nextMonth,
                        onEdit = { openEditor(it) }
                    )
                    else -> SettingsScreen(
                        settings = settings,
                        txCount = all.size,
                        contentPadding = padding,
                        onEditBudget = { budgetDialog = true },
                        onCurrency = vm::setCurrency,
                        onExport = {
                            if (all.isEmpty()) {
                                Toast.makeText(context, "Nothing to export yet", Toast.LENGTH_SHORT).show()
                            } else {
                                val file = vm.exportCsv()
                                val uri = FileProvider.getUriForFile(context, "${context.packageName}.fileprovider", file)
                                val send = Intent(Intent.ACTION_SEND).apply {
                                    type = "text/csv"
                                    putExtra(Intent.EXTRA_STREAM, uri)
                                    putExtra(Intent.EXTRA_SUBJECT, "Kharcha export")
                                    addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
                                }
                                context.startActivity(Intent.createChooser(send, "Export transactions"))
                            }
                        },
                        onLoadDemo = {
                            vm.loadDemoData()
                            Toast.makeText(context, "Sample data loaded", Toast.LENGTH_SHORT).show()
                        },
                        onClearAll = { vm.clearAll() }
                    )
                }
            }
        }
    }

    if (sheetOpen) {
        val current = editing
        AddEditSheet(
            existing = current,
            currency = settings.currency,
            onDismiss = { sheetOpen = false },
            onSave = { type, amount, category, note, date ->
                vm.save(current?.id, type, amount, category, note, date)
                sheetOpen = false
            },
            onDelete = {
                current?.let { vm.delete(it.id) }
                sheetOpen = false
            }
        )
    }

    if (budgetDialog) {
        BudgetDialog(
            current = settings.monthlyBudget,
            currency = settings.currency,
            onDismiss = { budgetDialog = false },
            onSave = {
                vm.setBudget(it)
                budgetDialog = false
            }
        )
    }
}
