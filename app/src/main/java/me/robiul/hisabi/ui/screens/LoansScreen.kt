package me.robiul.hisabi.ui.screens

import androidx.compose.foundation.background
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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.ArrowDownward
import androidx.compose.material.icons.rounded.ArrowUpward
import androidx.compose.material.icons.rounded.Handshake
import androidx.compose.material3.Button
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import me.robiul.hisabi.data.local.AccountEntity
import me.robiul.hisabi.data.local.LoanDirection
import me.robiul.hisabi.data.local.LoanRecordEntity
import me.robiul.hisabi.data.local.LoanRepaymentEntity
import me.robiul.hisabi.data.local.LoanStatus
import me.robiul.hisabi.ui.components.HisabiSearchField
import me.robiul.hisabi.ui.components.HisabiSubHeader
import me.robiul.hisabi.ui.components.LoanDetailSheet
import me.robiul.hisabi.ui.components.LoanEditorDialog
import me.robiul.hisabi.ui.components.RepaymentEditorDialog
import me.robiul.hisabi.ui.components.SegmentedPillBar
import me.robiul.hisabi.ui.components.VaultCard
import me.robiul.hisabi.ui.components.loanStatusColor
import me.robiul.hisabi.ui.theme.ChampagneGold
import me.robiul.hisabi.ui.theme.InterFontFamily
import me.robiul.hisabi.ui.theme.SemanticExpense
import me.robiul.hisabi.ui.theme.SemanticIncome
import me.robiul.hisabi.ui.viewmodel.LedgerUiState
import me.robiul.hisabi.ui.viewmodel.LoanStatusItem
import me.robiul.hisabi.util.Formatters

private enum class LoanFilterOption(val label: String, val status: LoanStatus?) {
    ALL("All", null),
    ACTIVE("Active", LoanStatus.ACTIVE),
    PARTIALLY_REPAID("Partial", LoanStatus.PARTIALLY_REPAID),
    FULLY_REPAID("Paid", LoanStatus.FULLY_REPAID),
    OVERDUE("Overdue", LoanStatus.OVERDUE),
}

@Composable
fun LoansScreen(
    state: LedgerUiState,
    onNavigateBack: () -> Unit,
    onSaveLoan: (LoanRecordEntity) -> Unit,
    onDeleteLoan: (Long) -> Unit,
    onSaveRepayment: (LoanRepaymentEntity) -> Unit,
    onDeleteRepayment: (Long) -> Unit,
) {
    val currency = state.preferences.currencySymbol
    val hideBalances = state.preferences.hideBalances
    val datePattern = state.preferences.dateFormatPattern
    val activeAccounts = remember(state.activeAccounts, state.accounts) {
        state.activeAccounts.ifEmpty { state.accounts }
    }
    val accountMap = remember(state.accounts) { state.accounts.associateBy { it.id } }

    var searchQuery by remember { mutableStateOf("") }
    var selectedFilter by remember { mutableStateOf(LoanFilterOption.ALL) }

    var showLoanEditor by remember { mutableStateOf(false) }
    var editingLoan by remember { mutableStateOf<LoanRecordEntity?>(null) }
    var defaultDirection by remember { mutableStateOf(LoanDirection.LENT) }

    var inspectingLoanId by remember { mutableStateOf<Long?>(null) }
    var repaymentDialogTarget by remember { mutableStateOf<Pair<LoanStatusItem, LoanRepaymentEntity?>?>(null) }

    if (showLoanEditor) {
        val dialogAccounts = remember(activeAccounts, state.accounts, editingLoan) {
            val extra = editingLoan?.accountId?.let { id ->
                state.accounts.firstOrNull { it.id == id && activeAccounts.none { a -> a.id == id } }
            }
            if (extra != null) activeAccounts + extra else activeAccounts
        }
        LoanEditorDialog(
            existing = editingLoan,
            initialDirection = defaultDirection,
            accounts = dialogAccounts,
            defaultAccountId = state.preferences.defaultAccountId,
            currency = currency,
            datePattern = datePattern,
            onDismiss = {
                showLoanEditor = false
                editingLoan = null
            },
            onSave = { loan ->
                onSaveLoan(loan)
                showLoanEditor = false
                editingLoan = null
            },
        )
    }

    repaymentDialogTarget?.let { (loanItem, existingRep) ->
        val repAccounts = remember(activeAccounts, state.accounts, existingRep) {
            val extra = existingRep?.accountId?.let { id ->
                state.accounts.firstOrNull { it.id == id && activeAccounts.none { a -> a.id == id } }
            }
            if (extra != null) activeAccounts + extra else activeAccounts
        }
        RepaymentEditorDialog(
            loanItem = loanItem,
            existingRepayment = existingRep,
            accounts = repAccounts,
            defaultAccountId = state.preferences.defaultAccountId,
            currency = currency,
            datePattern = datePattern,
            onDismiss = { repaymentDialogTarget = null },
            onSave = { rep ->
                onSaveRepayment(rep)
                repaymentDialogTarget = null
            },
        )
    }

    val inspectingItem = inspectingLoanId?.let { id -> state.loans.firstOrNull { it.loan.id == id } }
    inspectingItem?.let { item ->
        LoanDetailSheet(
            item = item,
            accountMap = accountMap,
            currency = currency,
            datePattern = datePattern,
            hideBalances = hideBalances,
            onDismiss = { inspectingLoanId = null },
            onAddRepayment = { repaymentDialogTarget = item to null },
            onEditLoan = {
                editingLoan = item.loan
                defaultDirection = item.loan.direction
                showLoanEditor = true
            },
            onDeleteLoan = {
                inspectingLoanId = null
                onDeleteLoan(item.loan.id)
            },
            onEditRepayment = { rep -> repaymentDialogTarget = item to rep },
            onDeleteRepayment = onDeleteRepayment,
        )
    }

    val filteredLoans = remember(state.loans, searchQuery, selectedFilter) {
        val q = searchQuery.trim().lowercase()
        state.loans.filter { item ->
            val matchesFilter = selectedFilter.status == null || item.status == selectedFilter.status
            val matchesQuery = q.isEmpty() ||
                item.loan.personName.lowercase().contains(q) ||
                item.loan.purpose.lowercase().contains(q)
            matchesFilter && matchesQuery
        }
    }

    val lentLoans = remember(filteredLoans) {
        filteredLoans.filter { it.loan.direction == LoanDirection.LENT }
    }
    val borrowedLoans = remember(filteredLoans) {
        filteredLoans.filter { it.loan.direction == LoanDirection.BORROWED }
    }

    val summary = state.loanSummary

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(horizontal = 20.dp, vertical = 14.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp),
    ) {
        item {
            HisabiSubHeader(
                title = "Loans",
                subtitle = "Receivables & Payables • Offline Ledger",
                onNavigateBack = onNavigateBack,
                trailing = {
                    Button(
                        onClick = {
                            editingLoan = null
                            defaultDirection = LoanDirection.LENT
                            showLoanEditor = true
                        },
                        shape = RoundedCornerShape(14.dp),
                        contentPadding = PaddingValues(horizontal = 14.dp),
                        modifier = Modifier.height(44.dp).testTag("loans_add_button"),
                    ) {
                        Icon(Icons.Rounded.Add, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(modifier = Modifier.width(4.dp))
                        Text("Add", maxLines = 1, softWrap = false)
                    }
                },
            )
        }

        // Unified 2-column Summary Card
        item {
            VaultCard(
                highlighted = true,
                cornerRadius = 24.dp,
                contentPadding = PaddingValues(18.dp),
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(14.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Column(
                        modifier = Modifier.weight(1f),
                        verticalArrangement = Arrangement.spacedBy(4.dp),
                    ) {
                        Text(
                            text = "RECEIVABLE (LENT)",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                        Text(
                            text = Formatters.formatMoney(summary.outstandingReceivablesCents, currency, hideBalances),
                            fontFamily = InterFontFamily,
                            fontWeight = FontWeight.SemiBold,
                            fontSize = 20.sp,
                            color = if (summary.outstandingReceivablesCents > 0L) SemanticIncome else MaterialTheme.colorScheme.onSurface,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                        )
                        Text(
                            text = "Lent ${Formatters.formatCompactMoney(summary.totalLentCents, currency)} • Back ${Formatters.formatCompactMoney(summary.totalReceivedBackCents, currency)}",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                        )
                    }

                    Box(
                        modifier = Modifier
                            .width(1.dp)
                            .height(54.dp)
                            .background(MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.6f)),
                    )

                    Column(
                        modifier = Modifier.weight(1f),
                        horizontalAlignment = Alignment.End,
                        verticalArrangement = Arrangement.spacedBy(4.dp),
                    ) {
                        Text(
                            text = "PAYABLE (BORROWED)",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                        Text(
                            text = Formatters.formatMoney(summary.outstandingPayablesCents, currency, hideBalances),
                            fontFamily = InterFontFamily,
                            fontWeight = FontWeight.SemiBold,
                            fontSize = 20.sp,
                            color = if (summary.outstandingPayablesCents > 0L) SemanticExpense else MaterialTheme.colorScheme.onSurface,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                        )
                        Text(
                            text = "Total ${Formatters.formatCompactMoney(summary.totalBorrowedCents, currency)} • Paid ${Formatters.formatCompactMoney(summary.totalPaidBackCents, currency)}",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                        )
                    }
                }
            }
        }

        // Search
        item {
            HisabiSearchField(
                query = searchQuery,
                onQueryChange = { searchQuery = it },
                placeholder = "Search by person's name...",
                modifier = Modifier.testTag("loans_search_input"),
            )
        }

        // Segmented Status Filter
        item {
            SegmentedPillBar(
                items = LoanFilterOption.entries,
                selectedItem = selectedFilter,
                labelFor = { it.label },
                onSelect = { selectedFilter = it },
                scrollable = true,
                tagFor = { "loans_filter_${it.name.lowercase()}" },
            )
        }

        // Section 1: Money I Lent
        item {
            LoanSectionHeader(
                title = "Money I Lent",
                subtitle = "${lentLoans.size} receivable record(s)",
                icon = Icons.Rounded.ArrowUpward,
                accent = SemanticIncome,
                onQuickAdd = {
                    editingLoan = null
                    defaultDirection = LoanDirection.LENT
                    showLoanEditor = true
                },
            )
        }

        if (lentLoans.isEmpty()) {
            item {
                LoanEmptySectionCard(
                    message = if (state.loans.none { it.loan.direction == LoanDirection.LENT }) {
                        "No money lent recorded yet. Track money you give to friends or colleagues."
                    } else {
                        "No lent records match the current filter."
                    },
                )
            }
        } else {
            items(lentLoans, key = { "lent_${it.loan.id}" }) { item ->
                LoanRecordCard(
                    item = item,
                    accountMap = accountMap,
                    currency = currency,
                    datePattern = datePattern,
                    hideBalances = hideBalances,
                    onClick = { inspectingLoanId = item.loan.id },
                    onQuickRepay = { repaymentDialogTarget = item to null },
                )
            }
        }

        // Section 2: Money I Borrowed
        item {
            LoanSectionHeader(
                title = "Money I Borrowed",
                subtitle = "${borrowedLoans.size} payable record(s)",
                icon = Icons.Rounded.ArrowDownward,
                accent = SemanticExpense,
                onQuickAdd = {
                    editingLoan = null
                    defaultDirection = LoanDirection.BORROWED
                    showLoanEditor = true
                },
            )
        }

        if (borrowedLoans.isEmpty()) {
            item {
                LoanEmptySectionCard(
                    message = if (state.loans.none { it.loan.direction == LoanDirection.BORROWED }) {
                        "No money borrowed recorded yet. Keep track of loans and payables here."
                    } else {
                        "No borrowed records match the current filter."
                    },
                )
            }
        } else {
            items(borrowedLoans, key = { "borrowed_${it.loan.id}" }) { item ->
                LoanRecordCard(
                    item = item,
                    accountMap = accountMap,
                    currency = currency,
                    datePattern = datePattern,
                    hideBalances = hideBalances,
                    onClick = { inspectingLoanId = item.loan.id },
                    onQuickRepay = { repaymentDialogTarget = item to null },
                )
            }
        }

        item { Spacer(modifier = Modifier.height(16.dp)) }
    }
}

@Composable
private fun LoanSectionHeader(
    title: String,
    subtitle: String,
    icon: ImageVector,
    accent: Color,
    onQuickAdd: () -> Unit,
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(10.dp),
            modifier = Modifier.weight(1f),
        ) {
            Box(
                modifier = Modifier
                    .size(34.dp)
                    .clip(RoundedCornerShape(10.dp))
                    .background(accent.copy(alpha = 0.14f)),
                contentAlignment = Alignment.Center,
            ) {
                Icon(icon, contentDescription = null, tint = accent, modifier = Modifier.size(18.dp))
            }
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = title,
                    style = MaterialTheme.typography.titleMedium,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
                Text(
                    text = subtitle,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
            }
        }
        TextButton(
            onClick = onQuickAdd,
            modifier = Modifier.defaultMinSize(minHeight = 48.dp),
        ) {
            Text("+ Add", maxLines = 1, softWrap = false)
        }
    }
}

@Composable
private fun LoanRecordCard(
    item: LoanStatusItem,
    accountMap: Map<Long, AccountEntity>,
    currency: String,
    datePattern: String,
    hideBalances: Boolean,
    onClick: () -> Unit,
    onQuickRepay: () -> Unit,
) {
    val loan = item.loan
    val statusColor = loanStatusColor(item.status)
    val isLent = loan.direction == LoanDirection.LENT
    val linkedAccountName = loan.accountId?.let { accountMap[it]?.name ?: "Removed Account" }
    val remainingColor = when {
        item.remainingCents == 0L -> SemanticIncome
        item.status == LoanStatus.OVERDUE -> SemanticExpense
        isLent -> SemanticIncome
        else -> SemanticExpense
    }

    VaultCard(
        modifier = Modifier.testTag("loan_card_${loan.id}"),
        cornerRadius = 20.dp,
        contentPadding = PaddingValues(16.dp),
        onClick = onClick,
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.Top,
        ) {
            Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                Text(
                    text = loan.personName,
                    style = MaterialTheme.typography.titleMedium,
                    color = MaterialTheme.colorScheme.onSurface,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
                val metaParts = buildList {
                    if (linkedAccountName != null) {
                        add(if (isLent) "From: $linkedAccountName" else "To: $linkedAccountName")
                    }
                    if (loan.purpose.isNotBlank()) add(loan.purpose)
                }
                if (metaParts.isNotEmpty()) {
                    Text(
                        text = metaParts.joinToString(" • "),
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                }
            }
            Box(
                modifier = Modifier
                    .clip(RoundedCornerShape(10.dp))
                    .background(statusColor.copy(alpha = 0.16f))
                    .padding(horizontal = 10.dp, vertical = 4.dp),
            ) {
                Text(
                    text = item.status.label,
                    style = MaterialTheme.typography.labelMedium,
                    fontWeight = FontWeight.SemiBold,
                    color = statusColor,
                )
            }
        }

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
        ) {
            Column {
                Text(
                    text = "Original Amount",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
                Text(
                    text = Formatters.formatMoney(loan.principalAmountCents, currency, hideBalances),
                    fontFamily = InterFontFamily,
                    fontWeight = FontWeight.Medium,
                    fontSize = 14.sp,
                    color = MaterialTheme.colorScheme.onSurface,
                )
            }
            Column(horizontalAlignment = Alignment.End) {
                Text(
                    text = "Remaining",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
                Text(
                    text = Formatters.formatMoney(item.remainingCents, currency, hideBalances),
                    fontFamily = InterFontFamily,
                    fontWeight = FontWeight.SemiBold,
                    fontSize = 15.sp,
                    color = remainingColor,
                )
            }
        }

        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(6.dp)
                .clip(RoundedCornerShape(50))
                .background(MaterialTheme.colorScheme.surfaceContainerHigh),
        ) {
            Box(
                modifier = Modifier
                    .fillMaxWidth(item.progressPercent / 100f)
                    .height(6.dp)
                    .clip(RoundedCornerShape(50))
                    .background(statusColor),
            )
        }

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Text(
                text = loan.dueDateMs?.let { "Due: ${Formatters.formatDateOnly(it, datePattern)}" }
                    ?: "${if (isLent) "Given" else "Borrowed"}: ${Formatters.formatDateOnly(loan.loanDateMs, datePattern)}",
                style = MaterialTheme.typography.bodySmall,
                color = if (item.status == LoanStatus.OVERDUE) SemanticExpense else MaterialTheme.colorScheme.onSurfaceVariant,
            )
            if (item.remainingCents > 0L) {
                OutlinedButton(
                    onClick = onQuickRepay,
                    shape = RoundedCornerShape(12.dp),
                    contentPadding = PaddingValues(horizontal = 14.dp, vertical = 4.dp),
                    modifier = Modifier.defaultMinSize(minHeight = 40.dp).testTag("loan_repay_${loan.id}"),
                ) {
                    Text(
                        text = if (isLent) "Receive" else "Pay Back",
                        style = MaterialTheme.typography.labelMedium,
                    )
                }
            }
        }
    }
}

@Composable
private fun LoanEmptySectionCard(message: String) {
    VaultCard(cornerRadius = 18.dp, contentPadding = PaddingValues(16.dp)) {
        Row(
            horizontalArrangement = Arrangement.spacedBy(12.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Icon(
                imageVector = Icons.Rounded.Handshake,
                contentDescription = null,
                tint = ChampagneGold.copy(alpha = 0.7f),
                modifier = Modifier.size(22.dp),
            )
            Text(
                text = message,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
    }
}
