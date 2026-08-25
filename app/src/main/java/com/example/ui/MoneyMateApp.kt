package com.example.ui

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.data.local.entity.GoalEntity
import com.example.data.local.entity.InboxItemEntity
import com.example.data.local.entity.TransactionEntity
import com.example.ui.components.*
import com.example.ui.screens.*
import com.example.ui.theme.*

@Composable
fun MoneyMateApp(viewModel: MoneyMateViewModel) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val snackbarHostState = remember { SnackbarHostState() }

    // Dialog & Sheet States
    var showAddTransactionSheet by remember { mutableStateOf(false) }
    var selectedTransactionForEdit by remember { mutableStateOf<TransactionEntity?>(null) }
    var showSimulateSmsDialog by remember { mutableStateOf(false) }
    var showAddGoalDialog by remember { mutableStateOf(false) }
    var selectedGoalForEdit by remember { mutableStateOf<GoalEntity?>(null) }
    var showSetBudgetDialog by remember { mutableStateOf(false) }
    var selectedInboxItemForEdit by remember { mutableStateOf<InboxItemEntity?>(null) }

    // Handle Snackbar messages
    LaunchedEffect(uiState.snackbarMessage) {
        uiState.snackbarMessage?.let { msg ->
            snackbarHostState.showSnackbar(msg)
            viewModel.clearSnackbar()
        }
    }

    if (!uiState.userProfile.isOnboardingCompleted) {
        OnboardingScreen(
            onComplete = { name, cur, inc, tgt, initBal ->
                viewModel.completeOnboarding(name, cur, inc, tgt, initBal)
            }
        )
    } else {
        Scaffold(
            snackbarHost = { SnackbarHost(snackbarHostState) },
            bottomBar = {
                NavigationBar(
                    containerColor = CardBgLight,
                    tonalElevation = 6.dp,
                    modifier = Modifier.testTag("bottom_navigation_bar")
                ) {
                    NavigationBarItem(
                        selected = uiState.currentTab == NavSection.HOME,
                        onClick = { viewModel.setTab(NavSection.HOME) },
                        icon = { Icon(Icons.Default.Home, contentDescription = "Home", modifier = Modifier.size(22.dp)) },
                        label = { Text("Home", fontWeight = FontWeight.Bold, fontSize = 11.sp) },
                        colors = NavigationBarItemDefaults.colors(
                            selectedIconColor = SkyBlue600,
                            selectedTextColor = SkyBlue600,
                            indicatorColor = SkyBlueLight,
                            unselectedIconColor = Slate400,
                            unselectedTextColor = Slate400
                        ),
                        modifier = Modifier.testTag("nav_item_home")
                    )

                    NavigationBarItem(
                        selected = uiState.currentTab == NavSection.INBOX,
                        onClick = { viewModel.setTab(NavSection.INBOX) },
                        icon = {
                            BadgedBox(
                                badge = {
                                    if (uiState.pendingInboxCount > 0) {
                                        Badge(
                                            containerColor = SkyBlue500,
                                            contentColor = Color.White
                                        ) {
                                            Text(uiState.pendingInboxCount.toString(), fontWeight = FontWeight.Bold)
                                        }
                                    }
                                }
                            ) {
                                Icon(Icons.Default.Inbox, contentDescription = "Inbox", modifier = Modifier.size(22.dp))
                            }
                        },
                        label = { Text("Inbox", fontWeight = FontWeight.Bold, fontSize = 11.sp) },
                        colors = NavigationBarItemDefaults.colors(
                            selectedIconColor = SkyBlue600,
                            selectedTextColor = SkyBlue600,
                            indicatorColor = SkyBlueLight,
                            unselectedIconColor = Slate400,
                            unselectedTextColor = Slate400
                        ),
                        modifier = Modifier.testTag("nav_item_inbox")
                    )

                    NavigationBarItem(
                        selected = uiState.currentTab == NavSection.GOALS,
                        onClick = { viewModel.setTab(NavSection.GOALS) },
                        icon = { Icon(Icons.Default.Savings, contentDescription = "Goals", modifier = Modifier.size(22.dp)) },
                        label = { Text("Goals", fontWeight = FontWeight.Bold, fontSize = 11.sp) },
                        colors = NavigationBarItemDefaults.colors(
                            selectedIconColor = SkyBlue600,
                            selectedTextColor = SkyBlue600,
                            indicatorColor = SkyBlueLight,
                            unselectedIconColor = Slate400,
                            unselectedTextColor = Slate400
                        ),
                        modifier = Modifier.testTag("nav_item_goals")
                    )

                    NavigationBarItem(
                        selected = uiState.currentTab == NavSection.REPORTS,
                        onClick = { viewModel.setTab(NavSection.REPORTS) },
                        icon = { Icon(Icons.Default.BarChart, contentDescription = "Reports", modifier = Modifier.size(22.dp)) },
                        label = { Text("Reports", fontWeight = FontWeight.Bold, fontSize = 11.sp) },
                        colors = NavigationBarItemDefaults.colors(
                            selectedIconColor = SkyBlue600,
                            selectedTextColor = SkyBlue600,
                            indicatorColor = SkyBlueLight,
                            unselectedIconColor = Slate400,
                            unselectedTextColor = Slate400
                        ),
                        modifier = Modifier.testTag("nav_item_reports")
                    )
                }
            },
            floatingActionButton = {
                if (uiState.currentTab == NavSection.HOME || uiState.currentTab == NavSection.REPORTS) {
                    FloatingActionButton(
                        onClick = { showAddTransactionSheet = true },
                        containerColor = SkyBlue500,
                        contentColor = Color.White,
                        shape = RoundedCornerShape(16.dp),
                        elevation = FloatingActionButtonDefaults.elevation(defaultElevation = 6.dp),
                        modifier = Modifier.size(56.dp).testTag("fab_add_transaction")
                    ) {
                        Icon(Icons.Default.Add, contentDescription = "Add Transaction", modifier = Modifier.size(28.dp))
                    }
                }
            }
        ) { paddingValues ->
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(paddingValues)
            ) {
                when (uiState.currentTab) {
                    NavSection.HOME -> {
                        HomeScreen(
                            uiState = uiState,
                            onAddTransactionClick = { showAddTransactionSheet = true },
                            onSimulateSmsClick = { showSimulateSmsDialog = true },
                            onTransactionClick = { txn -> selectedTransactionForEdit = txn },
                            onGoToInbox = { viewModel.setTab(NavSection.INBOX) },
                            onGoToGoals = { viewModel.setTab(NavSection.GOALS) }
                        )
                    }
                    NavSection.INBOX -> {
                        InboxScreen(
                            uiState = uiState,
                            onApproveItem = { item -> viewModel.approveInboxItem(item) },
                            onDiscardItem = { item -> viewModel.discardInboxItem(item.id) },
                            onEditItem = { item -> selectedInboxItemForEdit = item },
                            onApproveAll = { viewModel.approveAllPendingInbox() },
                            onClearAll = { viewModel.clearAllPendingInbox() },
                            onSimulateSmsClick = { showSimulateSmsDialog = true }
                        )
                    }
                    NavSection.GOALS -> {
                        GoalsScreen(
                            uiState = uiState,
                            onAddGoalClick = { showAddGoalDialog = true },
                            onEditGoalClick = { goal -> selectedGoalForEdit = goal },
                            onContributeToGoal = { goal, amt -> viewModel.contributeToGoal(goal, amt) },
                            onDeleteGoal = { goal -> viewModel.deleteGoal(goal) },
                            onSetBudgetClick = { showSetBudgetDialog = true },
                            onDeleteBudget = { cat -> viewModel.removeCategoryBudget(cat) }
                        )
                    }
                    NavSection.REPORTS -> {
                        ReportsScreen(
                            uiState = uiState,
                            onSelectMonthOffset = { offset -> viewModel.setSelectedMonthOffset(offset) },
                            onSearchQueryChange = { query -> viewModel.setSearchQuery(query) },
                            onFilterTypeChange = { type -> viewModel.setFilterType(type) },
                            onFilterCategoryChange = { cat -> viewModel.setFilterCategory(cat) },
                            onDownloadPdfReport = { ctx -> viewModel.generateAndSharePdf(ctx) },
                            onTransactionClick = { txn -> selectedTransactionForEdit = txn }
                        )
                    }
                }
            }
        }
    }

    // Add / Edit Transaction Sheet
    if (showAddTransactionSheet || selectedTransactionForEdit != null) {
        AddEditTransactionSheet(
            existingTransaction = selectedTransactionForEdit,
            currencySymbol = uiState.userProfile.currencySymbol,
            onDismiss = {
                showAddTransactionSheet = false
                selectedTransactionForEdit = null
            },
            onSave = { title, amount, type, category, dateMillis, note ->
                if (selectedTransactionForEdit == null) {
                    viewModel.addTransaction(title, amount, type, category, dateMillis, note)
                } else {
                    val updated = selectedTransactionForEdit!!.copy(
                        title = title,
                        amount = amount,
                        type = type,
                        category = category,
                        dateMillis = dateMillis,
                        note = note
                    )
                    viewModel.updateTransaction(updated)
                }
            },
            onDelete = { txn ->
                viewModel.deleteTransaction(txn)
            }
        )
    }

    // Simulate / Parse Bank SMS Dialog
    if (showSimulateSmsDialog) {
        SimulateSmsDialog(
            onDismiss = { showSimulateSmsDialog = false },
            onParseText = { rawText ->
                viewModel.processIncomingMessageText(rawText)
            }
        )
    }

    // Add / Edit Goal Dialog
    if (showAddGoalDialog || selectedGoalForEdit != null) {
        AddGoalDialog(
            existingGoal = selectedGoalForEdit,
            currencySymbol = uiState.userProfile.currencySymbol,
            onDismiss = {
                showAddGoalDialog = false
                selectedGoalForEdit = null
            },
            onSave = { name, targetAmount, currentSaved, targetDays ->
                if (selectedGoalForEdit == null) {
                    viewModel.addGoal(
                        name = name,
                        targetAmount = targetAmount,
                        currentSaved = currentSaved,
                        targetDateMillis = System.currentTimeMillis() + (targetDays * 24 * 60 * 60 * 1000L)
                    )
                } else {
                    viewModel.updateGoal(
                        selectedGoalForEdit!!.copy(
                            name = name,
                            targetAmount = targetAmount,
                            currentSaved = currentSaved,
                            targetDateMillis = System.currentTimeMillis() + (targetDays * 24 * 60 * 60 * 1000L)
                        )
                    )
                }
            }
        )
    }

    // Set Category Budget Dialog
    if (showSetBudgetDialog) {
        SetBudgetDialog(
            currencySymbol = uiState.userProfile.currencySymbol,
            onDismiss = { showSetBudgetDialog = false },
            onSave = { category, amount ->
                viewModel.setCategoryBudget(category, amount)
            }
        )
    }

    // Edit Inbox Item Dialog
    if (selectedInboxItemForEdit != null) {
        val item = selectedInboxItemForEdit!!
        EditInboxItemDialog(
            item = item,
            currencySymbol = uiState.userProfile.currencySymbol,
            onDismiss = { selectedInboxItemForEdit = null },
            onApprove = { customTitle, customCategory, customAmount ->
                viewModel.approveInboxItem(
                    item = item,
                    customTitle = customTitle,
                    customCategory = customCategory,
                    customAmount = customAmount
                )
            }
        )
    }
}
