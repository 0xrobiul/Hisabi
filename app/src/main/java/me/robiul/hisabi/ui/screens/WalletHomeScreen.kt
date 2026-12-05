package me.robiul.hisabi.ui.screens

import androidx.compose.animation.core.animateDpAsState
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.KeyboardArrowRight
import androidx.compose.material.icons.automirrored.rounded.ReceiptLong
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.ArrowDownward
import androidx.compose.material.icons.rounded.ArrowUpward
import androidx.compose.material.icons.rounded.Handshake
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.PieChart
import androidx.compose.material.icons.rounded.Repeat
import androidx.compose.material.icons.rounded.Savings
import androidx.compose.material.icons.rounded.SwapHoriz
import androidx.compose.material.icons.rounded.Visibility
import androidx.compose.material.icons.rounded.VisibilityOff
import androidx.compose.material3.Button
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import me.robiul.hisabi.R
import me.robiul.hisabi.data.local.LoanStatus
import me.robiul.hisabi.data.local.TransactionEntity
import me.robiul.hisabi.data.local.TransactionType
import me.robiul.hisabi.ui.components.BankCardVisual
import me.robiul.hisabi.ui.components.BudgetStatusCard
import me.robiul.hisabi.ui.components.HisabiEmptyState
import me.robiul.hisabi.ui.components.IncomeExpenseVicoChart
import me.robiul.hisabi.ui.components.SegmentedPillBar
import me.robiul.hisabi.ui.components.TransactionRow
import me.robiul.hisabi.ui.components.VaultCard
import me.robiul.hisabi.ui.theme.ChampagneGold
import me.robiul.hisabi.ui.theme.InterFontFamily
import me.robiul.hisabi.ui.theme.SemanticExpense
import me.robiul.hisabi.ui.theme.SemanticIncome
import me.robiul.hisabi.ui.theme.SemanticTransfer
import me.robiul.hisabi.ui.viewmodel.LedgerUiState
import me.robiul.hisabi.ui.viewmodel.ReportingPeriod
import me.robiul.hisabi.util.Formatters
import kotlin.math.absoluteValue

@Composable
fun WalletHomeScreen(
    state: LedgerUiState,
    onToggleHideBalances: () -> Unit,
    onSelectPeriod: (ReportingPeriod) -> Unit,
    onOpenAddTransaction: (TransactionType) -> Unit,
    onOpenAddAccount: () -> Unit,
    onOpenAccounts: () -> Unit,
    onOpenAccountDetail: (Long) -> Unit,
    onOpenActivity: () -> Unit,
    onOpenBudgets: () -> Unit,
    onOpenGoals: () -> Unit,
    onOpenRecurring: () -> Unit,
    onOpenLoans: () -> Unit,
    onClickTransaction: (TransactionEntity) -> Unit,
) {
    val currency = state.preferences.currencySymbol
    val hideBalances = state.preferences.hideBalances
    val datePattern = state.preferences.dateFormatPattern
    val accountMap = remember(state.accounts) { state.accounts.associateBy { it.id } }
    val categoryMap = remember(state.categories) { state.categories.associateBy { it.id } }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(vertical = 14.dp),
        verticalArrangement = Arrangement.spacedBy(18.dp),
    ) {
        // Minimal Luxury Header
        item {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Column(verticalArrangement = Arrangement.spacedBy(3.dp)) {
                    Text(
                        text = "Hisabi",
                        style = MaterialTheme.typography.headlineMedium,
                        color = MaterialTheme.colorScheme.onBackground,
                    )
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(5.dp),
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Lock,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.size(12.dp),
                        )
                        Text(
                            text = "${state.activeAccounts.size} active cards • Offline Vault",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }
                }

                Surface(
                    shape = CircleShape,
                    color = MaterialTheme.colorScheme.surfaceContainerLow,
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.6f)),
                ) {
                    IconButton(
                        onClick = onToggleHideBalances,
                        modifier = Modifier
                            .size(48.dp)
                            .testTag("home_toggle_hide_balance"),
                    ) {
                        Icon(
                            imageVector = if (hideBalances) Icons.Rounded.VisibilityOff else Icons.Rounded.Visibility,
                            contentDescription = "Toggle balance visibility",
                            tint = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.size(20.dp),
                        )
                    }
                }
            }
        }

        // 1. Cards First (ON TOP)
        item {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 20.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Text(
                        text = "My Cards",
                        style = MaterialTheme.typography.titleMedium,
                        color = MaterialTheme.colorScheme.onBackground,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.weight(1f),
                    )
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(2.dp),
                    ) {
                        TextButton(
                            onClick = onOpenAddAccount,
                            modifier = Modifier.defaultMinSize(minHeight = 48.dp),
                        ) {
                            Text("+ Add", maxLines = 1, softWrap = false)
                        }
                        if (state.accounts.isNotEmpty()) {
                            TextButton(
                                onClick = onOpenAccounts,
                                modifier = Modifier.defaultMinSize(minHeight = 48.dp),
                            ) {
                                Text("Manage", maxLines = 1, softWrap = false)
                            }
                        }
                    }
                }

                if (state.activeAccounts.isEmpty()) {
                    Box(modifier = Modifier.padding(horizontal = 20.dp)) {
                        EmptyWalletCard(onAddAccount = onOpenAddAccount)
                    }
                } else {
                    val pagerState = rememberPagerState(pageCount = { state.activeAccounts.size })
                    HorizontalPager(
                        state = pagerState,
                        contentPadding = PaddingValues(horizontal = 20.dp),
                        pageSpacing = 12.dp,
                        modifier = Modifier.fillMaxWidth(),
                    ) { page ->
                        val account = state.activeAccounts[page]
                        val pageOffset = ((pagerState.currentPage - page) + pagerState.currentPageOffsetFraction).absoluteValue
                        val scale = 1f - (pageOffset.coerceIn(0f, 1f) * 0.04f)
                        val alpha = 1f - (pageOffset.coerceIn(0f, 1f) * 0.22f)
                        BankCardVisual(
                            account = account,
                            currencySymbol = currency,
                            hideBalances = hideBalances,
                            modifier = Modifier.graphicsLayer {
                                scaleX = scale
                                scaleY = scale
                                this.alpha = alpha
                            },
                            onClick = { onOpenAccountDetail(account.id) },
                        )
                    }

                    if (state.activeAccounts.size > 1) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.Center,
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            repeat(state.activeAccounts.size) { index ->
                                val selected = pagerState.currentPage == index
                                val dotWidth by animateDpAsState(
                                    targetValue = if (selected) 22.dp else 6.dp,
                                    label = "card_indicator_width",
                                )
                                Box(
                                    modifier = Modifier
                                        .padding(horizontal = 3.dp)
                                        .height(5.dp)
                                        .width(dotWidth)
                                        .clip(CircleShape)
                                        .background(
                                            if (selected) MaterialTheme.colorScheme.primary
                                            else MaterialTheme.colorScheme.outlineVariant
                                        )
                                )
                            }
                        }
                    }
                }
            }
        }

        // 2. Compact Portfolio & Available Balance Card
        item {
            PortfolioSummaryStrip(
                totalAvailableCents = state.totalLiquidAccountBalanceCents,
                netWorthCents = state.netWorthCents,
                creditDebtCents = state.totalCreditDebtCents,
                savingsGoalsCents = state.totalSavingsGoalsCents,
                currencySymbol = currency,
                hideBalances = hideBalances,
                modifier = Modifier.padding(horizontal = 20.dp),
            )
        }

        // 3. Streamlined Quick Actions
        item {
            Column(
                modifier = Modifier.padding(horizontal = 20.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                    PrimaryActionPill(
                        label = "Expense",
                        icon = Icons.Rounded.ArrowUpward,
                        tint = SemanticExpense,
                        onClick = { onOpenAddTransaction(TransactionType.EXPENSE) },
                        testTag = "quick_add_expense",
                        modifier = Modifier.weight(1f),
                    )
                    PrimaryActionPill(
                        label = "Income",
                        icon = Icons.Rounded.ArrowDownward,
                        tint = SemanticIncome,
                        onClick = { onOpenAddTransaction(TransactionType.INCOME) },
                        testTag = "quick_add_income",
                        modifier = Modifier.weight(1f),
                    )
                    PrimaryActionPill(
                        label = "Transfer",
                        icon = Icons.Rounded.SwapHoriz,
                        tint = ChampagneGold,
                        onClick = { onOpenAddTransaction(TransactionType.TRANSFER) },
                        testTag = "quick_add_transfer",
                        modifier = Modifier.weight(1f),
                    )
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    SecondaryShortcutChip(
                        label = "Budgets",
                        icon = Icons.Rounded.PieChart,
                        tint = ChampagneGold,
                        onClick = onOpenBudgets,
                        testTag = "quick_open_budgets",
                        modifier = Modifier.weight(1f),
                    )
                    SecondaryShortcutChip(
                        label = "Goals",
                        icon = Icons.Rounded.Savings,
                        tint = SemanticIncome,
                        onClick = onOpenGoals,
                        testTag = "quick_open_goals",
                        modifier = Modifier.weight(1f),
                    )
                    SecondaryShortcutChip(
                        label = "Recurring",
                        icon = Icons.Rounded.Repeat,
                        tint = SemanticTransfer,
                        onClick = onOpenRecurring,
                        testTag = "quick_open_recurring",
                        modifier = Modifier.weight(1f),
                    )
                    SecondaryShortcutChip(
                        label = "Loans",
                        icon = Icons.Rounded.Handshake,
                        tint = ChampagneGold,
                        onClick = onOpenLoans,
                        testTag = "quick_open_loans",
                        modifier = Modifier.weight(1f),
                    )
                }
            }
        }

        // 4. Unified Cashflow Card (Period selector + Income/Expense/Net + Chart)
        item {
            UnifiedCashflowCard(
                selectedPeriod = state.dashboardPeriod,
                incomeCents = state.periodIncomeCents,
                expenseCents = state.periodExpenseCents,
                netCents = state.periodNetCashflowCents,
                chartPoints = state.dashboardChartPoints,
                currencySymbol = currency,
                hideBalances = hideBalances,
                onSelectPeriod = onSelectPeriod,
                modifier = Modifier.padding(horizontal = 20.dp),
            )
        }

        // 5. Compact Loans Banner
        item {
            val overdueCount = remember(state.loans) {
                state.loans.count { it.status == LoanStatus.OVERDUE }
            }
            LoansDashboardCard(
                receivablesCents = state.loanSummary.outstandingReceivablesCents,
                payablesCents = state.loanSummary.outstandingPayablesCents,
                overdueCount = overdueCount,
                currencySymbol = currency,
                hideBalances = hideBalances,
                onClick = onOpenLoans,
                modifier = Modifier.padding(horizontal = 20.dp),
            )
        }

        // 6. Budget Watch (up to 2)
        if (state.budgetStatuses.isNotEmpty()) {
            item {
                Column(
                    modifier = Modifier.padding(horizontal = 20.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Text(
                            text = "Budget Watch",
                            style = MaterialTheme.typography.titleMedium,
                            color = MaterialTheme.colorScheme.onBackground,
                        )
                        TextButton(
                            onClick = onOpenBudgets,
                            modifier = Modifier.defaultMinSize(minHeight = 48.dp),
                        ) {
                            Text("All Budgets")
                        }
                    }
                    state.budgetStatuses.take(2).forEach { status ->
                        BudgetStatusCard(
                            status = status,
                            currencySymbol = currency,
                            hideBalances = hideBalances,
                        )
                    }
                }
            }
        }

        // 7. Recent Activity
        item {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(
                    text = "Recent Activity",
                    style = MaterialTheme.typography.titleMedium,
                    color = MaterialTheme.colorScheme.onBackground,
                )
                TextButton(
                    onClick = onOpenActivity,
                    modifier = Modifier.defaultMinSize(minHeight = 48.dp),
                ) {
                    Text("See All")
                }
            }
        }

        if (state.transactions.isEmpty()) {
            item {
                HisabiEmptyState(
                    icon = Icons.AutoMirrored.Rounded.ReceiptLong,
                    title = "No transactions yet",
                    subtitle = "Tap Expense, Income, or Transfer above to record your first entry.",
                    modifier = Modifier.padding(horizontal = 20.dp),
                )
            }
        } else {
            items(state.transactions.take(5), key = { it.id }) { tx ->
                Box(modifier = Modifier.padding(horizontal = 20.dp)) {
                    TransactionRow(
                        transaction = tx,
                        accountMap = accountMap,
                        categoryMap = categoryMap,
                        currencySymbol = currency,
                        datePattern = datePattern,
                        hideBalances = hideBalances,
                        onClick = { onClickTransaction(tx) },
                    )
                }
            }
        }

        item { Spacer(modifier = Modifier.height(14.dp)) }
    }
}

@Composable
private fun PortfolioSummaryStrip(
    totalAvailableCents: Long,
    netWorthCents: Long,
    creditDebtCents: Long,
    savingsGoalsCents: Long,
    currencySymbol: String,
    hideBalances: Boolean,
    modifier: Modifier = Modifier,
) {
    val goldAccent = MaterialTheme.colorScheme.primary
    VaultCard(
        modifier = modifier,
        highlighted = true,
        cornerRadius = 22.dp,
        contentPadding = PaddingValues(18.dp),
    ) {
        Column(verticalArrangement = Arrangement.spacedBy(3.dp)) {
            Text(
                text = "TOTAL AVAILABLE BALANCE",
                style = MaterialTheme.typography.labelMedium,
                letterSpacing = 1.0.sp,
                color = goldAccent,
            )
            Text(
                text = Formatters.formatMoney(totalAvailableCents, currencySymbol, hideBalances),
                fontFamily = InterFontFamily,
                fontWeight = FontWeight.SemiBold,
                fontSize = 27.sp,
                letterSpacing = (-0.6).sp,
                color = MaterialTheme.colorScheme.onSurface,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
        }

        HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.6f))

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            PortfolioStat(
                label = "Net Worth",
                value = Formatters.formatMoney(netWorthCents, currencySymbol, hideBalances),
                valueColor = MaterialTheme.colorScheme.onSurface,
                modifier = Modifier.weight(1f),
            )
            PortfolioStat(
                label = "Credit Due",
                value = Formatters.formatMoney(creditDebtCents, currencySymbol, hideBalances),
                valueColor = if (creditDebtCents > 0L) SemanticExpense else MaterialTheme.colorScheme.onSurface,
                modifier = Modifier.weight(1f),
            )
            PortfolioStat(
                label = "Goals Saved",
                value = Formatters.formatMoney(savingsGoalsCents, currencySymbol, hideBalances),
                valueColor = goldAccent,
                modifier = Modifier.weight(1f),
            )
        }
    }
}

@Composable
private fun PortfolioStat(
    label: String,
    value: String,
    valueColor: Color,
    modifier: Modifier = Modifier,
) {
    Column(modifier = modifier, verticalArrangement = Arrangement.spacedBy(2.dp)) {
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
        )
        Text(
            text = value,
            fontFamily = InterFontFamily,
            fontWeight = FontWeight.SemiBold,
            fontSize = 13.sp,
            color = valueColor,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
        )
    }
}

@Composable
private fun PrimaryActionPill(
    label: String,
    icon: ImageVector,
    tint: Color,
    onClick: () -> Unit,
    testTag: String,
    modifier: Modifier = Modifier,
) {
    val shape = RoundedCornerShape(18.dp)
    Surface(
        modifier = modifier
            .defaultMinSize(minHeight = 54.dp)
            .clip(shape)
            .clickable(onClick = onClick)
            .testTag(testTag),
        shape = shape,
        color = MaterialTheme.colorScheme.surfaceContainerLow,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.6f)),
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 12.dp),
            horizontalArrangement = Arrangement.Center,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Box(
                modifier = Modifier
                    .size(28.dp)
                    .clip(CircleShape)
                    .background(tint.copy(alpha = 0.16f)),
                contentAlignment = Alignment.Center,
            ) {
                Icon(icon, contentDescription = null, tint = tint, modifier = Modifier.size(16.dp))
            }
            Spacer(modifier = Modifier.width(7.dp))
            Text(
                text = label,
                style = MaterialTheme.typography.labelLarge,
                fontWeight = FontWeight.SemiBold,
                color = MaterialTheme.colorScheme.onSurface,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
        }
    }
}

@Composable
private fun SecondaryShortcutChip(
    label: String,
    icon: ImageVector,
    tint: Color,
    onClick: () -> Unit,
    testTag: String,
    modifier: Modifier = Modifier,
) {
    val shape = RoundedCornerShape(14.dp)
    Surface(
        modifier = modifier
            .defaultMinSize(minHeight = 48.dp)
            .clip(shape)
            .clickable(onClick = onClick)
            .testTag(testTag),
        shape = shape,
        color = MaterialTheme.colorScheme.surfaceContainerLow,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.55f)),
    ) {
        Column(
            modifier = Modifier.padding(horizontal = 4.dp, vertical = 9.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(4.dp),
        ) {
            Icon(icon, contentDescription = label, tint = tint, modifier = Modifier.size(18.dp))
            Text(
                text = label,
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
        }
    }
}

@Composable
private fun UnifiedCashflowCard(
    selectedPeriod: ReportingPeriod,
    incomeCents: Long,
    expenseCents: Long,
    netCents: Long,
    chartPoints: List<me.robiul.hisabi.ui.viewmodel.PeriodChartPoint>,
    currencySymbol: String,
    hideBalances: Boolean,
    onSelectPeriod: (ReportingPeriod) -> Unit,
    modifier: Modifier = Modifier,
) {
    val positiveNet = netCents >= 0L
    val netColor = if (positiveNet) SemanticIncome else SemanticExpense

    VaultCard(
        modifier = modifier,
        cornerRadius = 24.dp,
        contentPadding = PaddingValues(16.dp),
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                Text(
                    text = "Cashflow",
                    style = MaterialTheme.typography.titleMedium,
                    color = MaterialTheme.colorScheme.onSurface,
                )
                Text(
                    text = "${selectedPeriod.label} overview",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
            Box(
                modifier = Modifier
                    .clip(RoundedCornerShape(50))
                    .background(netColor.copy(alpha = 0.14f))
                    .padding(horizontal = 10.dp, vertical = 5.dp),
            ) {
                Text(
                    text = "Net ${Formatters.formatMoney(netCents, currencySymbol, hideBalances, showPlus = positiveNet)}",
                    fontFamily = InterFontFamily,
                    fontWeight = FontWeight.SemiBold,
                    fontSize = 12.sp,
                    color = netColor,
                    maxLines = 1,
                    softWrap = false,
                )
            }
        }

        SegmentedPillBar(
            items = ReportingPeriod.entries,
            selectedItem = selectedPeriod,
            labelFor = { it.label },
            onSelect = onSelectPeriod,
            scrollable = true,
            tagFor = { "period_chip_${it.name.lowercase()}" },
        )

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(16.dp))
                .background(MaterialTheme.colorScheme.surfaceContainer)
                .padding(horizontal = 14.dp, vertical = 12.dp),
            horizontalArrangement = Arrangement.spacedBy(12.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            CashflowHalfMetric(
                label = "Income",
                amountCents = incomeCents,
                currencySymbol = currencySymbol,
                hideBalances = hideBalances,
                accentColor = SemanticIncome,
                icon = Icons.Rounded.ArrowDownward,
                modifier = Modifier.weight(1f),
            )
            Box(
                modifier = Modifier
                    .width(1.dp)
                    .height(32.dp)
                    .background(MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.6f)),
            )
            CashflowHalfMetric(
                label = "Expenses",
                amountCents = expenseCents,
                currencySymbol = currencySymbol,
                hideBalances = hideBalances,
                accentColor = SemanticExpense,
                icon = Icons.Rounded.ArrowUpward,
                modifier = Modifier.weight(1f),
            )
        }

        IncomeExpenseVicoChart(
            points = chartPoints,
            showIncomeSeries = true,
        )

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.Center,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            ChartLegendDot(color = SemanticIncome, label = "Income")
            Spacer(modifier = Modifier.width(18.dp))
            ChartLegendDot(color = SemanticExpense, label = "Expenses")
        }
    }
}

@Composable
private fun CashflowHalfMetric(
    label: String,
    amountCents: Long,
    currencySymbol: String,
    hideBalances: Boolean,
    accentColor: Color,
    icon: ImageVector,
    modifier: Modifier = Modifier,
) {
    Row(
        modifier = modifier,
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(10.dp),
    ) {
        Box(
            modifier = Modifier
                .size(30.dp)
                .clip(CircleShape)
                .background(accentColor.copy(alpha = 0.14f)),
            contentAlignment = Alignment.Center,
        ) {
            Icon(icon, contentDescription = label, tint = accentColor, modifier = Modifier.size(15.dp))
        }
        Column(verticalArrangement = Arrangement.spacedBy(1.dp)) {
            Text(
                text = label,
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
            Text(
                text = Formatters.formatMoney(amountCents, currencySymbol, hideBalances),
                fontFamily = InterFontFamily,
                fontWeight = FontWeight.SemiBold,
                fontSize = 14.sp,
                color = accentColor,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
        }
    }
}

@Composable
private fun ChartLegendDot(color: Color, label: String) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(6.dp),
    ) {
        Box(
            modifier = Modifier
                .size(7.dp)
                .clip(CircleShape)
                .background(color),
        )
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
    }
}

@Composable
private fun LoansDashboardCard(
    receivablesCents: Long,
    payablesCents: Long,
    overdueCount: Int,
    currencySymbol: String,
    hideBalances: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    VaultCard(
        modifier = modifier
            .defaultMinSize(minHeight = 48.dp)
            .testTag("home_loans_summary_card"),
        cornerRadius = 20.dp,
        contentPadding = PaddingValues(16.dp),
        onClick = onClick,
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                modifier = Modifier.weight(1f),
            ) {
                Box(
                    modifier = Modifier
                        .size(28.dp)
                        .clip(RoundedCornerShape(8.dp))
                        .background(ChampagneGold.copy(alpha = 0.14f)),
                    contentAlignment = Alignment.Center,
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Handshake,
                        contentDescription = "Loans and Borrowings",
                        tint = ChampagneGold,
                        modifier = Modifier.size(16.dp),
                    )
                }
                Text(
                    text = "Loans & Borrowings",
                    style = MaterialTheme.typography.titleSmall,
                    color = MaterialTheme.colorScheme.onSurface,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
            }
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp),
            ) {
                if (overdueCount > 0) {
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(8.dp))
                            .background(SemanticExpense.copy(alpha = 0.16f))
                            .padding(horizontal = 8.dp, vertical = 3.dp),
                    ) {
                        Text(
                            text = "$overdueCount Overdue",
                            style = MaterialTheme.typography.labelSmall,
                            color = SemanticExpense,
                        )
                    }
                }
                Icon(
                    imageVector = Icons.AutoMirrored.Rounded.KeyboardArrowRight,
                    contentDescription = "Manage loans",
                    tint = ChampagneGold,
                    modifier = Modifier.size(18.dp),
                )
            }
        }
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
        ) {
            Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                Text(
                    text = "Lent (Receivable)",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
                Text(
                    text = Formatters.formatMoney(receivablesCents, currencySymbol, hideBalances),
                    fontFamily = InterFontFamily,
                    fontWeight = FontWeight.SemiBold,
                    fontSize = 15.sp,
                    color = if (receivablesCents > 0L) SemanticIncome else MaterialTheme.colorScheme.onSurface,
                )
            }
            Column(
                horizontalAlignment = Alignment.End,
                verticalArrangement = Arrangement.spacedBy(2.dp),
            ) {
                Text(
                    text = "Borrowed (Payable)",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
                Text(
                    text = Formatters.formatMoney(payablesCents, currencySymbol, hideBalances),
                    fontFamily = InterFontFamily,
                    fontWeight = FontWeight.SemiBold,
                    fontSize = 15.sp,
                    color = if (payablesCents > 0L) SemanticExpense else MaterialTheme.colorScheme.onSurface,
                )
            }
        }
    }
}

@Composable
private fun EmptyWalletCard(onAddAccount: () -> Unit) {
    VaultCard(
        highlighted = true,
        cornerRadius = 24.dp,
        contentPadding = PaddingValues(18.dp),
    ) {
        Column(
            modifier = Modifier.fillMaxWidth(),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            Image(
                painter = painterResource(id = R.drawable.img_empty_wallet),
                contentDescription = "Luxury matte-black card illustration",
                contentScale = ContentScale.Crop,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(140.dp)
                    .clip(RoundedCornerShape(18.dp)),
            )
            Text(
                text = "Add your first Cash, Bank, or MFS card",
                style = MaterialTheme.typography.titleMedium,
                color = MaterialTheme.colorScheme.onSurface,
            )
            Text(
                text = "Create bKash, Nagad, Rocket, Upay, Bank, or Cash cards to track your balances privately offline.",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
            Button(
                onClick = onAddAccount,
                shape = RoundedCornerShape(16.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(48.dp)
                    .testTag("empty_add_account_button"),
            ) {
                Icon(Icons.Rounded.Add, contentDescription = null, modifier = Modifier.size(18.dp))
                Spacer(modifier = Modifier.width(6.dp))
                Text("Add Account / Card", fontWeight = FontWeight.SemiBold)
            }
        }
    }
}
