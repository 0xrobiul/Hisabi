package me.robiul.hisabi.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ReceiptLong
import androidx.compose.material.icons.automirrored.rounded.Sort
import androidx.compose.material.icons.rounded.CalendarMonth
import androidx.compose.material.icons.rounded.Tune
import androidx.compose.material3.DatePickerDialog
import androidx.compose.material3.DateRangePicker
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberDateRangePickerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import me.robiul.hisabi.data.local.TransactionEntity
import me.robiul.hisabi.data.local.TransactionType
import me.robiul.hisabi.ui.components.HisabiEmptyState
import me.robiul.hisabi.ui.components.HisabiSearchField
import me.robiul.hisabi.ui.components.HisabiTopHeader
import me.robiul.hisabi.ui.components.PillChip
import me.robiul.hisabi.ui.components.SegmentedPillBar
import me.robiul.hisabi.ui.components.TransactionRow
import me.robiul.hisabi.ui.components.VaultCard
import me.robiul.hisabi.ui.theme.InterFontFamily
import me.robiul.hisabi.ui.theme.SemanticExpense
import me.robiul.hisabi.ui.theme.SemanticIncome
import me.robiul.hisabi.ui.viewmodel.LedgerUiState
import me.robiul.hisabi.util.Formatters
import java.time.Instant
import java.time.ZoneId

enum class ActivitySort(val label: String) {
    DATE_DESC("Newest First"),
    DATE_ASC("Oldest First"),
    AMOUNT_DESC("Highest Amount"),
    AMOUNT_ASC("Lowest Amount"),
}

private enum class ActivityPrimaryTab(val label: String, val type: TransactionType?) {
    ALL("All", null),
    EXPENSE("Expense", TransactionType.EXPENSE),
    INCOME("Income", TransactionType.INCOME),
    TRANSFER("Transfer", TransactionType.TRANSFER),
}

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun ActivityScreen(
    state: LedgerUiState,
    onSelectTransaction: (TransactionEntity) -> Unit,
) {
    var searchQuery by remember { mutableStateOf("") }
    var filterType by remember { mutableStateOf<TransactionType?>(null) }
    var filterCategoryId by remember { mutableStateOf<Long?>(null) }
    var filterAccountId by remember { mutableStateOf<Long?>(null) }
    var sortBy by remember { mutableStateOf(ActivitySort.DATE_DESC) }
    var showSortMenu by remember { mutableStateOf(false) }
    var showDatePicker by remember { mutableStateOf(false) }
    var showFiltersPanel by remember { mutableStateOf(false) }
    var rangeStartMs by remember { mutableStateOf<Long?>(null) }
    var rangeEndMs by remember { mutableStateOf<Long?>(null) }

    val accountMap = remember(state.accounts) { state.accounts.associateBy { it.id } }
    val categoryMap = remember(state.categories) { state.categories.associateBy { it.id } }
    val currency = state.preferences.currencySymbol
    val hideBalances = state.preferences.hideBalances
    val datePattern = state.preferences.dateFormatPattern

    val activeExtraFilterCount = remember(filterType, filterAccountId, filterCategoryId, rangeStartMs) {
        var count = 0
        if (filterType == TransactionType.SAVINGS_CONTRIBUTION || filterType == TransactionType.ADJUSTMENT) count++
        if (filterAccountId != null) count++
        if (filterCategoryId != null) count++
        if (rangeStartMs != null) count++
        count
    }

    val filtered = remember(
        state.transactions,
        searchQuery,
        filterType,
        filterCategoryId,
        filterAccountId,
        sortBy,
        rangeStartMs,
        rangeEndMs,
    ) {
        val q = searchQuery.trim().lowercase()
        val list = state.transactions.filter { tx ->
            val matchesQuery = q.isEmpty() ||
                tx.title.lowercase().contains(q) ||
                tx.description.lowercase().contains(q) ||
                tx.notes.lowercase().contains(q) ||
                tx.tagsCsv.lowercase().contains(q) ||
                tx.categoryNameSnapshot.lowercase().contains(q)
            val matchesType = filterType == null || tx.type == filterType
            val matchesCat = filterCategoryId == null || tx.categoryId == filterCategoryId
            val matchesAcc = filterAccountId == null || tx.accountId == filterAccountId || tx.toAccountId == filterAccountId
            val matchesRange = (rangeStartMs == null || tx.timestamp >= rangeStartMs!!) &&
                (rangeEndMs == null || tx.timestamp <= rangeEndMs!!)
            matchesQuery && matchesType && matchesCat && matchesAcc && matchesRange
        }

        when (sortBy) {
            ActivitySort.DATE_DESC -> list.sortedByDescending { it.timestamp }
            ActivitySort.DATE_ASC -> list.sortedBy { it.timestamp }
            ActivitySort.AMOUNT_DESC -> list.sortedByDescending { kotlin.math.abs(it.amountCents) + it.feeCents }
            ActivitySort.AMOUNT_ASC -> list.sortedBy { kotlin.math.abs(it.amountCents) + it.feeCents }
        }
    }

    val groupedByDate = remember(filtered, sortBy) {
        if (sortBy == ActivitySort.DATE_DESC || sortBy == ActivitySort.DATE_ASC) {
            filtered.groupBy { Formatters.toLocalDate(it.timestamp) }
        } else {
            emptyMap()
        }
    }

    if (showDatePicker) {
        val pickerState = rememberDateRangePickerState()
        DatePickerDialog(
            onDismissRequest = { showDatePicker = false },
            confirmButton = {
                TextButton(
                    onClick = {
                        val s = pickerState.selectedStartDateMillis
                        val e = pickerState.selectedEndDateMillis
                        rangeStartMs = s
                        rangeEndMs = e?.let {
                            Instant.ofEpochMilli(it).atZone(ZoneId.systemDefault())
                                .toLocalDate().plusDays(1).atStartOfDay(ZoneId.systemDefault())
                                .toInstant().toEpochMilli() - 1L
                        }
                        showDatePicker = false
                    }
                ) { Text("Apply") }
            },
            dismissButton = {
                TextButton(
                    onClick = {
                        rangeStartMs = null
                        rangeEndMs = null
                        showDatePicker = false
                    }
                ) { Text("Clear") }
            },
        ) {
            DateRangePicker(state = pickerState)
        }
    }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(horizontal = 20.dp, vertical = 14.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        item {
            HisabiTopHeader(
                title = "Activity",
                subtitle = "${filtered.size} matching transaction(s)",
                trailing = {
                    Surface(
                        shape = CircleShape,
                        color = if (rangeStartMs != null) MaterialTheme.colorScheme.primaryContainer else MaterialTheme.colorScheme.surfaceContainerLow,
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.6f)),
                    ) {
                        IconButton(
                            onClick = { showDatePicker = true },
                            modifier = Modifier.size(44.dp).testTag("activity_date_range_button"),
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.CalendarMonth,
                                contentDescription = "Filter by date range",
                                tint = if (rangeStartMs != null) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurface,
                                modifier = Modifier.size(19.dp),
                            )
                        }
                    }

                    Box {
                        Surface(
                            shape = CircleShape,
                            color = MaterialTheme.colorScheme.surfaceContainerLow,
                            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.6f)),
                        ) {
                            IconButton(
                                onClick = { showSortMenu = true },
                                modifier = Modifier.size(44.dp).testTag("activity_sort_button"),
                            ) {
                                Icon(
                                    imageVector = Icons.AutoMirrored.Rounded.Sort,
                                    contentDescription = "Sort transactions",
                                    tint = MaterialTheme.colorScheme.onSurface,
                                    modifier = Modifier.size(19.dp),
                                )
                            }
                        }
                        DropdownMenu(expanded = showSortMenu, onDismissRequest = { showSortMenu = false }) {
                            ActivitySort.entries.forEach { option ->
                                DropdownMenuItem(
                                    text = { Text(option.label) },
                                    onClick = {
                                        sortBy = option
                                        showSortMenu = false
                                    },
                                )
                            }
                        }
                    }
                },
            )
        }

        item {
            HisabiSearchField(
                query = searchQuery,
                onQueryChange = { searchQuery = it },
                placeholder = "Search title, notes, category, #tags...",
                modifier = Modifier.testTag("activity_search_input"),
            )
        }

        // Single clean segmented bar + Filters toggle pill
        item {
            val activeTab = ActivityPrimaryTab.entries.firstOrNull { it.type == filterType }
                ?: ActivityPrimaryTab.ALL

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                SegmentedPillBar(
                    items = ActivityPrimaryTab.entries,
                    selectedItem = activeTab,
                    labelFor = { it.label },
                    onSelect = { tab -> filterType = tab.type },
                    modifier = Modifier.weight(1f),
                )

                val filtersActive = showFiltersPanel || activeExtraFilterCount > 0
                Box(
                    modifier = Modifier
                        .defaultMinSize(minHeight = 48.dp)
                        .clip(RoundedCornerShape(16.dp))
                        .background(
                            if (filtersActive) MaterialTheme.colorScheme.primaryContainer
                            else MaterialTheme.colorScheme.surfaceContainerLow
                        )
                        .border(
                            1.dp,
                            if (filtersActive) MaterialTheme.colorScheme.primary.copy(alpha = 0.45f)
                            else MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.6f),
                            RoundedCornerShape(16.dp),
                        )
                        .clickable { showFiltersPanel = !showFiltersPanel }
                        .padding(horizontal = 12.dp),
                    contentAlignment = Alignment.Center,
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(5.dp),
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Tune,
                            contentDescription = "More filters",
                            tint = if (filtersActive) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.size(17.dp),
                        )
                        if (activeExtraFilterCount > 0) {
                            Text(
                                text = "$activeExtraFilterCount",
                                fontFamily = InterFontFamily,
                                fontWeight = FontWeight.SemiBold,
                                fontSize = 12.sp,
                                color = MaterialTheme.colorScheme.primary,
                            )
                        }
                    }
                }
            }
        }

        // Collapsible advanced filters (Accounts, Categories, Other Types)
        item {
            AnimatedVisibility(visible = showFiltersPanel) {
                VaultCard(contentPadding = PaddingValues(14.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Text(
                            text = "Filter By",
                            style = MaterialTheme.typography.titleSmall,
                        )
                        if (activeExtraFilterCount > 0 || filterType != null) {
                            TextButton(
                                onClick = {
                                    filterType = null
                                    filterAccountId = null
                                    filterCategoryId = null
                                    rangeStartMs = null
                                    rangeEndMs = null
                                }
                            ) {
                                Text("Reset All")
                            }
                        }
                    }

                    Text(
                        text = "Other Types",
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalArrangement = Arrangement.spacedBy(6.dp),
                    ) {
                        listOf(TransactionType.SAVINGS_CONTRIBUTION, TransactionType.ADJUSTMENT).forEach { t ->
                            PillChip(
                                label = t.label,
                                selected = filterType == t,
                                onClick = { filterType = if (filterType == t) null else t },
                            )
                        }
                    }

                    if (state.accounts.isNotEmpty()) {
                        Text(
                            text = "Accounts",
                            style = MaterialTheme.typography.labelMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                        Row(
                            modifier = Modifier.horizontalScroll(rememberScrollState()),
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                        ) {
                            state.accounts.forEach { acc ->
                                PillChip(
                                    label = acc.name,
                                    selected = filterAccountId == acc.id,
                                    onClick = { filterAccountId = if (filterAccountId == acc.id) null else acc.id },
                                )
                            }
                        }
                    }

                    if (state.categories.isNotEmpty()) {
                        Text(
                            text = "Categories",
                            style = MaterialTheme.typography.labelMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                        Row(
                            modifier = Modifier.horizontalScroll(rememberScrollState()),
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                        ) {
                            state.categories.forEach { cat ->
                                PillChip(
                                    label = cat.name,
                                    selected = filterCategoryId == cat.id,
                                    onClick = { filterCategoryId = if (filterCategoryId == cat.id) null else cat.id },
                                )
                            }
                        }
                    }
                }
            }
        }

        if (filtered.isEmpty()) {
            item {
                HisabiEmptyState(
                    icon = Icons.AutoMirrored.Rounded.ReceiptLong,
                    title = "No matching transactions",
                    subtitle = "Try clearing your search query or adjusting the active period and filters.",
                )
            }
        } else if (groupedByDate.isNotEmpty()) {
            groupedByDate.forEach { (date, dayTxs) ->
                val dayIncome = dayTxs.filter { it.type == TransactionType.INCOME }.sumOf { it.amountCents }
                val dayExpense = dayTxs.filter { it.type == TransactionType.EXPENSE }.sumOf { it.amountCents + it.feeCents }

                item(key = "header_$date") {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(top = 6.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Text(
                            text = Formatters.formatGroupDateHeader(date, datePattern),
                            style = MaterialTheme.typography.labelLarge,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                        Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                            if (dayIncome > 0L) {
                                Text(
                                    text = Formatters.formatMoney(dayIncome, currency, hideBalances, showPlus = true),
                                    fontFamily = InterFontFamily,
                                    fontWeight = FontWeight.SemiBold,
                                    fontSize = 12.sp,
                                    color = SemanticIncome,
                                )
                            }
                            if (dayExpense > 0L) {
                                Text(
                                    text = Formatters.formatMoney(-dayExpense, currency, hideBalances),
                                    fontFamily = InterFontFamily,
                                    fontWeight = FontWeight.SemiBold,
                                    fontSize = 12.sp,
                                    color = SemanticExpense,
                                )
                            }
                        }
                    }
                }

                items(dayTxs, key = { it.id }) { tx ->
                    TransactionRow(
                        transaction = tx,
                        accountMap = accountMap,
                        categoryMap = categoryMap,
                        currencySymbol = currency,
                        datePattern = datePattern,
                        hideBalances = hideBalances,
                        onClick = { onSelectTransaction(tx) },
                    )
                }
            }
        } else {
            items(filtered, key = { it.id }) { tx ->
                TransactionRow(
                    transaction = tx,
                    accountMap = accountMap,
                    categoryMap = categoryMap,
                    currencySymbol = currency,
                    datePattern = datePattern,
                    hideBalances = hideBalances,
                    onClick = { onSelectTransaction(tx) },
                )
            }
        }

        item { Spacer(modifier = Modifier.height(16.dp)) }
    }
}
