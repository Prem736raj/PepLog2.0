package com.peplog.app.feature.log

import com.peplog.app.core.common.toUserDecimalOrNull

import androidx.compose.foundation.background
import androidx.compose.foundation.verticalScroll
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
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Done
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import com.peplog.app.core.model.DoseLog
import com.peplog.app.core.model.DoseStatus
import com.peplog.app.core.ui.components.PepLogCard
import com.peplog.app.core.ui.theme.OutfitFontFamily
import com.peplog.app.core.ui.theme.PepLogTheme
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DoseHistoryScreen(
    onBackClick: () -> Unit,
    modifier: Modifier = Modifier,
    viewModel: DoseHistoryViewModel = hiltViewModel()
) {
    val uiState by viewModel.uiState.collectAsState()
    val selectedFilter by viewModel.filterStatus.collectAsState()
    val searchQuery by viewModel.searchQuery.collectAsState()
    val options by viewModel.options.collectAsState()
    var showFilters by androidx.compose.runtime.saveable.rememberSaveable { mutableStateOf(false) }
    var editing by remember { mutableStateOf<DoseLog?>(null) }
    var confirmAction by remember { mutableStateOf<String?>(null) }
    val editError by viewModel.editError.collectAsState()
    val savingEdit by viewModel.savingEdit.collectAsState()

    editing?.let { log ->
        val formatter = remember { java.time.format.DateTimeFormatter.ofPattern("uuuu-MM-dd HH:mm").withResolverStyle(java.time.format.ResolverStyle.STRICT) }
        var dateTime by remember(log.id) {
            mutableStateOf(java.time.Instant.ofEpochMilli(log.actualTime ?: log.scheduledTime)
                .atZone(java.time.ZoneId.systemDefault()).format(formatter))
        }
        var site by remember(log.id) { mutableStateOf(log.injectionSite.orEmpty()) }
        var notes by remember(log.id) { mutableStateOf(log.notes.orEmpty()) }
        var amountText by remember(log.id) { mutableStateOf(log.doseAmount.toString()) }
        var unit by remember(log.id) { mutableStateOf(log.doseUnit) }
        val amount = amountText.toUserDecimalOrNull()
        val timestamp = runCatching {
            val localTime = java.time.LocalDateTime.parse(dateTime, formatter)
            val zone = java.time.ZoneId.systemDefault()
            require(zone.rules.getValidOffsets(localTime).size == 1)
            localTime.atZone(zone).toInstant().toEpochMilli()
        }.getOrNull()
        androidx.compose.material3.AlertDialog(
            onDismissRequest = { if (!savingEdit) { editing = null; confirmAction = null } },
            title = { Text("Edit record") },
            text = {
                Column(modifier = Modifier.verticalScroll(androidx.compose.foundation.rememberScrollState()), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    if (log.status == DoseStatus.TAKEN) {
                        androidx.compose.material3.OutlinedTextField(value = amountText, onValueChange = { amountText = it },
                            label = { Text("Recorded amount") }, singleLine = true,
                            keyboardOptions = androidx.compose.foundation.text.KeyboardOptions(keyboardType = androidx.compose.ui.text.input.KeyboardType.Decimal))
                        Row {
                            com.peplog.app.core.model.DoseUnit.entries.forEach { choice ->
                                FilterChip(selected = unit == choice, onClick = { unit = choice }, label = { Text(choice.name) })
                            }
                        }
                    }
                    androidx.compose.material3.OutlinedTextField(
                        value = dateTime, onValueChange = { dateTime = it },
                        label = { Text("Date and time (YYYY-MM-DD HH:mm)") }, singleLine = true
                    )
                    androidx.compose.material3.OutlinedTextField(
                        value = site, onValueChange = { site = it }, label = { Text("Site") }, singleLine = true
                    )
                    androidx.compose.material3.OutlinedTextField(
                        value = notes, onValueChange = { notes = it }, label = { Text("Notes") }
                    )
                    if (timestamp == null || timestamp > System.currentTimeMillis()) {
                        Text("Enter a valid past date and time.", color = PepLogTheme.colors.accent)
                    }
                    Text("Stock changes tracked by this version are reversed automatically. For older records, check and adjust inventory manually.", style = androidx.compose.material3.MaterialTheme.typography.bodySmall)
                    Row {
                        if (log.status == DoseStatus.TAKEN) androidx.compose.material3.TextButton(enabled = !savingEdit, onClick = { confirmAction = "undo" }) { Text("Undo recording") }
                        androidx.compose.material3.TextButton(enabled = !savingEdit, onClick = { confirmAction = "delete" }) { Text("Delete record") }
                    }
                    editError?.let { Text(it, color = PepLogTheme.colors.accent) }
                }
            },
            confirmButton = {
                androidx.compose.material3.TextButton(
                    enabled = log.status == DoseStatus.TAKEN && !savingEdit && timestamp != null && timestamp in 0..System.currentTimeMillis() && amount != null && amount > 0.0 && amount <= 1_000_000.0,
                    onClick = {
                        if (amount != null) timestamp?.let { viewModel.updateRecord(log, it, site.trim().ifBlank { null }, notes.trim().ifBlank { null }, amount, unit) { editing = null } }
                    }
                ) { Text("Save") }
            },
            dismissButton = {
                androidx.compose.material3.TextButton(enabled = !savingEdit, onClick = { editing = null; confirmAction = null }) { Text("Cancel") }
            }
        )
        confirmAction?.let { action ->
            androidx.compose.material3.AlertDialog(
                onDismissRequest = { if (!savingEdit) confirmAction = null },
                title = { Text(if (action == "delete") "Delete this record?" else "Undo this recording?") },
                text = { Text(if (action == "delete") "This record will be removed. Its tracked stock change will be reversed. The deleted schedule entry will not be recreated." else "This entry will return to pending and its tracked stock change will be reversed.") },
                confirmButton = { androidx.compose.material3.TextButton(enabled = !savingEdit, onClick = {
                    viewModel.removeOrUndo(log, action == "delete") { confirmAction = null; editing = null }
                }) { Text("Confirm") } },
                dismissButton = { androidx.compose.material3.TextButton(enabled = !savingEdit, onClick = { confirmAction = null }) { Text("Cancel") } },
            )
        }
    }

    Scaffold(
        modifier = modifier.fillMaxSize(),
        topBar = {
            TopAppBar(
                title = {
                    Text(
                        text = "History",
                        fontFamily = OutfitFontFamily,
                        fontWeight = FontWeight.Bold,
                        color = PepLogTheme.colors.textPrimary
                    )
                },
                navigationIcon = {
                    IconButton(onClick = onBackClick) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = "Back",
                            tint = PepLogTheme.colors.textPrimary
                        )
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = PepLogTheme.colors.background
                )
            )
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .background(PepLogTheme.colors.background)
                .padding(innerPadding)
        ) {
            androidx.compose.material3.OutlinedTextField(
                value = searchQuery,
                onValueChange = viewModel::updateSearch,
                label = { Text("Search name, site or notes") },
                singleLine = true,
                trailingIcon = {
                    if (searchQuery.isNotEmpty()) {
                        IconButton(onClick = { viewModel.updateSearch("") }) {
                            Icon(Icons.Default.Close, contentDescription = "Clear search")
                        }
                    }
                },
                modifier = Modifier.fillMaxWidth().padding(horizontal = PepLogTheme.spacing.medium),
            )
            Row(modifier = Modifier.fillMaxWidth().padding(horizontal = PepLogTheme.spacing.medium),
                horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                androidx.compose.material3.TextButton(onClick = { showFilters = !showFilters }) {
                    Text(if (showFilters) "Hide filters" else "More filters")
                }
                androidx.compose.material3.TextButton(onClick = viewModel::resetFilters) { Text("Reset") }
            }
            LazyRow(
                contentPadding = PaddingValues(horizontal = PepLogTheme.spacing.medium),
                horizontalArrangement = Arrangement.spacedBy(PepLogTheme.spacing.small),
                modifier = Modifier.fillMaxWidth()
            ) {
                val filters = listOf("All", "Taken", "Missed", "Skipped")
                items(filters) { filter ->
                    FilterChip(
                        selected = selectedFilter == filter,
                        onClick = { 
                            viewModel.updateFilter(filter)
                        },
                        label = { Text(text = filter) }
                    )
                }
            }

            if (showFilters) {
                LazyRow(contentPadding = PaddingValues(horizontal = PepLogTheme.spacing.medium),
                    horizontalArrangement = Arrangement.spacedBy(PepLogTheme.spacing.small)) {
                    items(listOf(null to "All time", 7 to "7 days", 30 to "30 days", 90 to "90 days")) { (days, label) ->
                        FilterChip(selected = options.days == days, onClick = { viewModel.updatePeriod(days) }, label = { Text(label) })
                    }
                }
                LazyRow(contentPadding = PaddingValues(horizontal = PepLogTheme.spacing.medium),
                    horizontalArrangement = Arrangement.spacedBy(PepLogTheme.spacing.small)) {
                    item { FilterChip(selected = options.notesOnly, onClick = viewModel::toggleNotesOnly, label = { Text("With notes") }) }
                    item { FilterChip(selected = options.siteOnly, onClick = viewModel::toggleSiteOnly, label = { Text("With site") }) }
                    item { FilterChip(selected = options.oldestFirst, onClick = viewModel::toggleSort,
                        label = { Text(if (options.oldestFirst) "Oldest first" else "Newest first") }) }
                }
            }

            Spacer(modifier = Modifier.height(PepLogTheme.spacing.medium))

            when (val state = uiState) {
                is DoseHistoryUiState.Loading -> {
                    Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                        CircularProgressIndicator(color = PepLogTheme.colors.primary)
                    }
                }
                is DoseHistoryUiState.Error -> {
                    Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                        Text(text = state.message, color = PepLogTheme.colors.accent)
                    }
                }
                is DoseHistoryUiState.Success -> {
                    if (state.logs.isEmpty()) {
                        EmptyHistoryState()
                    } else {
                        Text(
                            "${state.logs.size} record${if (state.logs.size == 1) "" else "s"}",
                            color = PepLogTheme.colors.textSecondary,
                            style = androidx.compose.material3.MaterialTheme.typography.labelMedium,
                            modifier = Modifier.padding(horizontal = PepLogTheme.spacing.medium),
                        )
                        LazyColumn(
                            contentPadding = PaddingValues(horizontal = PepLogTheme.spacing.medium, vertical = PepLogTheme.spacing.medium),
                            verticalArrangement = Arrangement.spacedBy(0.dp),
                            modifier = Modifier.fillMaxSize()
                        ) {
                            val grouped = state.logs.groupBy { log ->
                                java.time.Instant.ofEpochMilli(log.actualTime ?: log.scheduledTime)
                                    .atZone(java.time.ZoneId.systemDefault()).toLocalDate()
                            }
                            grouped.forEach { (day, records) ->
                                item(key = "date_$day") {
                                    Text(day.format(java.time.format.DateTimeFormatter.ofLocalizedDate(java.time.format.FormatStyle.MEDIUM)),
                                        style = androidx.compose.material3.MaterialTheme.typography.labelLarge,
                                        color = PepLogTheme.colors.textSecondary,
                                        modifier = Modifier.padding(top = 12.dp, bottom = 4.dp))
                                }
                                items(records, key = { "record_${it.id}" }) { log ->
                                    HistoryDoseItem(
                                        log = log,
                                        compoundName = state.compoundNames[log.protocolCompoundId] ?: "Unknown compound",
                                        onEdit = { viewModel.clearEditError(); confirmAction = null; editing = log }
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun HistoryDoseItem(log: DoseLog, compoundName: String, onEdit: () -> Unit) {
    val dateFormat = SimpleDateFormat("MMM d, yyyy • h:mm a", Locale.getDefault())
    val dateStr = dateFormat.format(Date(log.actualTime ?: log.scheduledTime))

    val isTaken = log.status == DoseStatus.TAKEN
    val iconColor = if (isTaken) PepLogTheme.colors.success else PepLogTheme.colors.accent
    Column(modifier = Modifier.fillMaxWidth()) {
        androidx.compose.material3.HorizontalDivider(color = androidx.compose.material3.MaterialTheme.colorScheme.outlineVariant)
        Row(
            modifier = Modifier
                .fillMaxWidth().padding(vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(text = dateStr, color = PepLogTheme.colors.textSecondary, fontSize = 12.sp)
                Text(
                    text = compoundName,
                    fontFamily = OutfitFontFamily,
                    fontWeight = FontWeight.Bold,
                    fontSize = 16.sp,
                    color = PepLogTheme.colors.textPrimary
                )
                Text(
                    text = "${log.doseAmount} ${log.doseUnit.name.lowercase()}",
                    color = PepLogTheme.colors.primary,
                    fontSize = 14.sp,
                    fontWeight = FontWeight.Medium
                )
                listOfNotNull(log.injectionSite, log.injectionSide).joinToString(" ")
                    .takeIf { it.isNotBlank() }?.let { site ->
                        Text("Site: $site", color = PepLogTheme.colors.textSecondary, fontSize = 12.sp)
                    }
                log.notes?.takeIf { it.isNotBlank() }?.let { note ->
                    Text(note, color = PepLogTheme.colors.textSecondary, fontSize = 12.sp, maxLines = 2,
                        overflow = androidx.compose.ui.text.style.TextOverflow.Ellipsis)
                }
            }
            
            Column(horizontalAlignment = Alignment.End) {
                androidx.compose.material3.TextButton(onClick = onEdit) { Text(if (isTaken) "Edit" else "Manage") }
                Text(
                    text = log.status.name,
                    color = iconColor,
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Bold
                )
            }
        }
    }
}

@Composable
private fun EmptyHistoryState(modifier: Modifier = Modifier) {
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        modifier = modifier
            .fillMaxSize()
            .padding(PepLogTheme.spacing.large),
        verticalArrangement = Arrangement.Center
    ) {
        Icon(
            imageVector = Icons.Default.Warning,
            contentDescription = null,
            tint = PepLogTheme.colors.textSecondary.copy(alpha = 0.5f),
            modifier = Modifier.size(64.dp)
        )
        Spacer(modifier = Modifier.height(PepLogTheme.spacing.medium))
        Text(
            text = "No History Found",
            fontFamily = OutfitFontFamily,
            fontWeight = FontWeight.Bold,
            fontSize = 20.sp,
            color = PepLogTheme.colors.textPrimary
        )
        Spacer(modifier = Modifier.height(PepLogTheme.spacing.small))
        Text(
            text = "No records match this search and filter.",
            color = PepLogTheme.colors.textSecondary,
            fontSize = 14.sp,
            textAlign = androidx.compose.ui.text.style.TextAlign.Center
        )
    }
}
