package com.mieabiye.georgesmartagriculturaldss.ui.screen

import android.content.Context
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.mieabiye.georgesmartagriculturaldss.R
import com.mieabiye.georgesmartagriculturaldss.data.database.DatabaseProvider
import com.mieabiye.georgesmartagriculturaldss.data.entity.FarmRecord
import kotlinx.coroutines.launch
import java.math.BigDecimal
import java.math.RoundingMode
import java.text.NumberFormat
import java.time.Instant
import java.time.LocalDate
import java.time.ZoneId
import java.time.format.DateTimeFormatter
import java.util.Currency
import java.util.Locale

private data class FarmCurrency(
    val code: String,
    val symbol: String,
    val name: String
)

private val farmCurrencies = listOf(
    FarmCurrency("RUB", "₽", "Russian Ruble"),
    FarmCurrency("USD", "$", "US Dollar"),
    FarmCurrency("EUR", "€", "Euro"),
    FarmCurrency("GBP", "£", "British Pound"),
    FarmCurrency("CAD", "$", "Canadian Dollar"),
    FarmCurrency("NGN", "₦", "Nigerian Naira")
)

@Composable
fun FarmRecordScreen() {

    val context = LocalContext.current

    val database = remember {
        DatabaseProvider.getDatabase(context)
    }

    val scope = rememberCoroutineScope()

    val preferences = remember {
        context.getSharedPreferences(
            "farm_record_preferences",
            Context.MODE_PRIVATE
        )
    }

    var selectedCurrency by remember {
        mutableStateOf(
            preferences.getString("selected_currency", "RUB") ?: "RUB"
        )
    }

    var currencyMenuExpanded by remember {
        mutableStateOf(false)
    }

    var records by remember {
        mutableStateOf<List<FarmRecord>>(emptyList())
    }

    var showDialog by remember { mutableStateOf(false) }
    var showDatePicker by remember { mutableStateOf(false) }

    var recordToDelete by remember {
        mutableStateOf<FarmRecord?>(null)
    }

    var selectedRecord by remember {
        mutableStateOf<FarmRecord?>(null)
    }

    var recordType by remember { mutableStateOf("INCOME") }
    var description by remember { mutableStateOf("") }
    var details by remember { mutableStateOf("") }

    var quantity by remember { mutableStateOf("") }
    var unit by remember { mutableStateOf("") }
    var rate by remember { mutableStateOf("") }

    var errorMessage by remember { mutableStateOf("") }

    var selectedRecordDate by remember {
        mutableStateOf(LocalDate.now())
    }

    val datePickerState = rememberDatePickerState(
        initialSelectedDateMillis = LocalDate.now()
            .toEpochDay() * 86_400_000L
    )

    fun loadRecords() {
        scope.launch {
            records = database.farmRecordDao().getAllRecords()
        }
    }

    LaunchedEffect(Unit) {
        loadRecords()
    }

    // Calculate summaries for the selected currency only.
    val currencyRecords = records.filter {
        it.currency == selectedCurrency
    }

    val totalIncome = currencyRecords
        .filter { it.recordType == "INCOME" }
        .sumOf { it.amountMinor }

    val totalExpenses = currencyRecords
        .filter { it.recordType == "EXPENSE" }
        .sumOf { it.amountMinor }

    val profit = totalIncome - totalExpenses

    val enteredQuantity = quantity.trim()
        .replace(',', '.')
        .toBigDecimalOrNull()

    val enteredRate = rate.trim()
        .replace(',', '.')
        .toBigDecimalOrNull()

    val calculatedTotalMinor = try {
        if (
            enteredQuantity != null &&
            enteredRate != null &&
            enteredQuantity > BigDecimal.ZERO &&
            enteredRate > BigDecimal.ZERO
        ) {
            enteredQuantity
                .multiply(enteredRate)
                .multiply(BigDecimal("100"))
                .setScale(0, RoundingMode.HALF_UP)
                .longValueExact()
        } else {
            null
        }
    } catch (e: ArithmeticException) {
        null
    }

    val incomeText = stringResource(R.string.income_type)
    val expenseText = stringResource(R.string.expense_type)

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {

        Text(
            text = stringResource(R.string.farm_record_screen_title),
            style = MaterialTheme.typography.headlineMedium
        )

        Text(
            stringResource(R.string.farm_record_screen_description)
        )

        // Currency selection
        Text(
            text = stringResource(R.string.currency),
            style = MaterialTheme.typography.titleMedium
        )

        Box {
            OutlinedButton(
                onClick = {
                    currencyMenuExpanded = true
                },
                modifier = Modifier.fillMaxWidth()
            ) {
                val currentCurrency = farmCurrencies.firstOrNull {
                    it.code == selectedCurrency
                } ?: farmCurrencies.first()

                Text(
                    "${currentCurrency.code} (${currentCurrency.symbol}) - ${currentCurrency.name}"
                )
            }

            DropdownMenu(
                expanded = currencyMenuExpanded,
                onDismissRequest = {
                    currencyMenuExpanded = false
                }
            ) {
                farmCurrencies.forEach { currency ->

                    DropdownMenuItem(
                        text = {
                            Text(
                                "${currency.code} (${currency.symbol}) - ${currency.name}"
                            )
                        },
                        onClick = {

                            selectedCurrency = currency.code

                            preferences.edit()
                                .putString(
                                    "selected_currency",
                                    currency.code
                                )
                                .apply()

                            currencyMenuExpanded = false
                        }
                    )
                }
            }
        }

        SummaryCard(
            title = stringResource(R.string.total_income),
            amountMinor = totalIncome,
            currencyCode = selectedCurrency
        )

        SummaryCard(
            title = stringResource(R.string.total_expenses),
            amountMinor = totalExpenses,
            currencyCode = selectedCurrency
        )

        SummaryCard(
            title = stringResource(R.string.net_profit_loss),
            amountMinor = profit,
            currencyCode = selectedCurrency
        )

        Button(
            onClick = {
                recordType = "INCOME"
                description = ""
                details = ""
                quantity = ""
                unit = ""
                rate = ""
                errorMessage = ""
                selectedRecordDate = LocalDate.now()
                showDialog = true
            },
            modifier = Modifier.fillMaxWidth()
        ) {
            Text(stringResource(R.string.add_income))
        }

        OutlinedButton(
            onClick = {
                recordType = "EXPENSE"
                description = ""
                details = ""
                quantity = ""
                unit = ""
                rate = ""
                errorMessage = ""
                selectedRecordDate = LocalDate.now()
                showDialog = true
            },
            modifier = Modifier.fillMaxWidth()
        ) {
            Text(stringResource(R.string.add_expense))
        }

        Text(
            text = stringResource(R.string.farm_records),
            style = MaterialTheme.typography.titleLarge
        )

        if (records.isEmpty()) {

            Text(stringResource(R.string.no_farm_records))

        } else {

            records.forEach { record ->

                val recordTypeText = if (record.recordType == "INCOME") {
                    incomeText
                } else {
                    expenseText
                }

                Card(
                    modifier = Modifier.fillMaxWidth()
                ) {

                    Column(
                        modifier = Modifier.padding(12.dp),
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {

                        Text(
                            text = record.description,
                            style = MaterialTheme.typography.titleMedium
                        )

                        Text(
                            stringResource(
                                R.string.record_type,
                                recordTypeText
                            )
                        )

                        Text(
                            stringResource(
                                R.string.record_date,
                                formatRecordDate(record.recordDate)
                            )
                        )

                        if (record.rateMinor > 0L) {

                            Text(
                                stringResource(
                                    R.string.quantity_label,
                                    record.quantity,
                                    record.unit
                                )
                            )

                            Text(
                                stringResource(
                                    R.string.rate_per_unit_currency_value,
                                    record.unit,
                                    formatMoney(
                                        record.rateMinor,
                                        record.currency
                                    )
                                )
                            )
                        }

                        Text(
                            stringResource(
                                R.string.total_amount,
                                formatMoney(
                                    record.amountMinor,
                                    record.currency
                                )
                            )
                        )

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {

                            TextButton(
                                onClick = {
                                    selectedRecord = record
                                }
                            ) {
                                Text(stringResource(R.string.view_details))
                            }

                            TextButton(
                                onClick = {
                                    recordToDelete = record
                                }
                            ) {
                                Text(
                                    text = stringResource(R.string.delete),
                                    color = MaterialTheme.colorScheme.error
                                )
                            }
                        }
                    }
                }
            }
        }
    }

    // Add income or expense dialog
    if (showDialog) {

        AlertDialog(
            onDismissRequest = {
                showDialog = false
            },
            title = {
                Text(
                    if (recordType == "INCOME") {
                        stringResource(R.string.add_farm_income)
                    } else {
                        stringResource(R.string.add_farm_expense)
                    }
                )
            },
            text = {

                Column(
                    modifier = Modifier
                        .heightIn(max = 450.dp)
                        .verticalScroll(rememberScrollState()),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {

                    OutlinedTextField(
                        value = description,
                        onValueChange = { description = it },
                        label = {
                            Text(stringResource(R.string.description))
                        },
                        modifier = Modifier.fillMaxWidth(),
                        singleLine = true
                    )

                    OutlinedTextField(
                        value = details,
                        onValueChange = { details = it },
                        label = {
                            Text(stringResource(R.string.detailed_description))
                        },
                        placeholder = {
                            Text(
                                stringResource(
                                    R.string.transaction_details_placeholder
                                )
                            )
                        },
                        modifier = Modifier.fillMaxWidth(),
                        minLines = 3,
                        maxLines = 5
                    )

                    OutlinedTextField(
                        value = quantity,
                        onValueChange = { quantity = it },
                        label = {
                            Text(stringResource(R.string.quantity))
                        },
                        modifier = Modifier.fillMaxWidth(),
                        singleLine = true
                    )

                    OutlinedTextField(
                        value = unit,
                        onValueChange = { unit = it },
                        label = {
                            Text(stringResource(R.string.unit_of_measurement))
                        },
                        modifier = Modifier.fillMaxWidth(),
                        singleLine = true
                    )

                    OutlinedTextField(
                        value = rate,
                        onValueChange = { rate = it },
                        label = {
                            Text(stringResource(R.string.rate_per_unit_currency_label))
                        },
                        modifier = Modifier.fillMaxWidth(),
                        singleLine = true
                    )

                    Text(
                        text = stringResource(
                            R.string.calculated_total,
                            calculatedTotalMinor?.let {
                                formatMoney(it, selectedCurrency)
                            } ?: stringResource(
                                R.string.enter_valid_quantity_rate
                            )
                        ),
                        style = MaterialTheme.typography.titleMedium,
                        color = MaterialTheme.colorScheme.primary
                    )
                    Text(
                        text = "${stringResource(R.string.currency)}: $selectedCurrency"
                    )

                    OutlinedButton(
                        onClick = {

                            datePickerState.selectedDateMillis =
                                selectedRecordDate
                                    .atStartOfDay(ZoneId.of("UTC"))
                                    .toInstant()
                                    .toEpochMilli()

                            showDatePicker = true
                        },
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text(
                            stringResource(
                                R.string.transaction_date,
                                selectedRecordDate.toString()
                            )
                        )
                    }

                    if (errorMessage.isNotEmpty()) {
                        Text(
                            text = errorMessage,
                            color = MaterialTheme.colorScheme.error
                        )
                    }
                }
            },
            confirmButton = {

                TextButton(
                    onClick = {

                        val quantityValue = quantity.trim()
                            .replace(',', '.')
                            .toBigDecimalOrNull()

                        val rateValue = rate.trim()
                            .replace(',', '.')
                            .toBigDecimalOrNull()

                        if (description.isBlank()) {

                            errorMessage = context.getString(
                                R.string.enter_description_error
                            )

                        } else if (
                            quantityValue == null ||
                            quantityValue <= BigDecimal.ZERO
                        ) {

                            errorMessage = context.getString(
                                R.string.valid_quantity_error
                            )

                        } else if (unit.isBlank()) {

                            errorMessage = context.getString(
                                R.string.enter_unit_error
                            )

                        } else if (
                            rateValue == null ||
                            rateValue <= BigDecimal.ZERO
                        ) {

                            errorMessage = context.getString(
                                R.string.valid_rate_error
                            )

                        } else {

                            val amountMinor = try {

                                quantityValue
                                    .multiply(rateValue)
                                    .multiply(BigDecimal("100"))
                                    .setScale(0, RoundingMode.HALF_UP)
                                    .longValueExact()

                            } catch (e: ArithmeticException) {
                                null
                            }

                            val rateMinor = try {

                                rateValue
                                    .multiply(BigDecimal("100"))
                                    .setScale(0, RoundingMode.HALF_UP)
                                    .longValueExact()

                            } catch (e: ArithmeticException) {
                                null
                            }

                            if (
                                amountMinor == null ||
                                amountMinor <= 0L ||
                                rateMinor == null ||
                                rateMinor <= 0L ||
                                !quantityValue.toDouble().isFinite()
                            ) {
                                errorMessage = context.getString(
                                    R.string.invalid_values_error
                                )

                            } else {

                                val recordDateMillis = selectedRecordDate
                                    .atStartOfDay(ZoneId.systemDefault())
                                    .toInstant()
                                    .toEpochMilli()

                                scope.launch {

                                    database.farmRecordDao().insertRecord(
                                        FarmRecord(
                                            recordType = recordType,
                                            description = description.trim(),
                                            details = details.trim(),
                                            amountMinor = amountMinor,
                                            currency = selectedCurrency,
                                            recordDate = recordDateMillis,
                                            quantity = quantityValue.toDouble(),
                                            unit = unit.trim(),
                                            rateMinor = rateMinor
                                        )
                                    )

                                    records = database.farmRecordDao()
                                        .getAllRecords()

                                    showDialog = false
                                }
                            }
                        }
                    }
                ) {
                    Text(stringResource(R.string.save))
                }
            },
            dismissButton = {

                TextButton(
                    onClick = {
                        showDialog = false
                    }
                ) {
                    Text(stringResource(R.string.cancel))
                }
            }
        )
    }

    // View record details dialog
    selectedRecord?.let { record ->

        AlertDialog(
            onDismissRequest = {
                selectedRecord = null
            },
            title = {
                Text(stringResource(R.string.transaction_details))
            },
            text = {

                val recordTypeText = if (record.recordType == "INCOME") {
                    incomeText
                } else {
                    expenseText
                }

                Column(
                    modifier = Modifier
                        .heightIn(max = 450.dp)
                        .verticalScroll(rememberScrollState()),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {

                    Text(
                        text = record.description,
                        style = MaterialTheme.typography.titleLarge
                    )

                    HorizontalDivider()

                    Text(
                        stringResource(
                            R.string.record_type_label,
                            recordTypeText
                        )
                    )

                    Text(
                        stringResource(
                            R.string.detailed_description_label,
                            record.details.ifBlank {
                                stringResource(
                                    R.string.no_additional_description
                                )
                            }
                        )
                    )

                    Text(
                        stringResource(
                            R.string.quantity_label,
                            record.quantity,
                            record.unit
                        )
                    )
                    Text(
                        stringResource(
                            R.string.rate_per_unit_currency_value,
                            record.unit,
                            formatMoney(
                                record.rateMinor,
                                record.currency
                            )
                        )
                    )

                    Text(
                        stringResource(
                            R.string.total_amount,
                            formatMoney(
                                record.amountMinor,
                                record.currency
                            )
                        ),
                        style = MaterialTheme.typography.titleMedium,
                        color = MaterialTheme.colorScheme.primary
                    )

                    Text(
                        stringResource(
                            R.string.transaction_date_label,
                            formatRecordDate(record.recordDate)
                        )
                    )
                }
            },
            confirmButton = {

                TextButton(
                    onClick = {
                        selectedRecord = null
                    }
                ) {
                    Text(stringResource(R.string.close))
                }
            }
        )
    }

    // Date picker dialog
    if (showDatePicker) {

        DatePickerDialog(
            onDismissRequest = {
                showDatePicker = false
            },
            confirmButton = {

                TextButton(
                    onClick = {

                        datePickerState.selectedDateMillis?.let { millis ->

                            selectedRecordDate = Instant.ofEpochMilli(millis)
                                .atZone(ZoneId.of("UTC"))
                                .toLocalDate()
                        }

                        showDatePicker = false
                    }
                ) {
                    Text(stringResource(R.string.confirm))
                }
            },
            dismissButton = {

                TextButton(
                    onClick = {
                        showDatePicker = false
                    }
                ) {
                    Text(stringResource(R.string.cancel))
                }
            }
        ) {
            DatePicker(state = datePickerState)
        }
    }

    // Delete confirmation dialog
    recordToDelete?.let { record ->

        AlertDialog(
            onDismissRequest = {
                recordToDelete = null
            },
            title = {
                Text(stringResource(R.string.confirm_deletion))
            },
            text = {
                Text(
                    stringResource(
                        R.string.delete_record_confirmation,
                        record.description
                    )
                )
            },
            confirmButton = {

                TextButton(
                    onClick = {

                        scope.launch {

                            database.farmRecordDao().deleteRecord(record)

                            records = database.farmRecordDao()
                                .getAllRecords()

                            recordToDelete = null
                        }
                    }
                ) {
                    Text(
                        stringResource(R.string.yes_delete),
                        color = MaterialTheme.colorScheme.error
                    )
                }
            },
            dismissButton = {

                TextButton(
                    onClick = {
                        recordToDelete = null
                    }
                ) {
                    Text(stringResource(R.string.cancel))
                }
            }
        )
    }
}
@Composable
private fun SummaryCard(
    title: String,
    amountMinor: Long,
    currencyCode: String
) {
    Card(
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(
            modifier = Modifier.padding(16.dp)
        ) {
            Text(
                text = title,
                style = MaterialTheme.typography.titleMedium
            )

            Text(
                text = formatMoney(amountMinor, currencyCode),
                style = MaterialTheme.typography.headlineSmall
            )
        }
    }
}

private fun formatMoney(
    amountMinor: Long,
    currencyCode: String
): String {

    val locale = when (currencyCode) {
        "RUB" -> Locale("ru", "RU")
        "USD" -> Locale.US
        "EUR" -> Locale.GERMANY
        "GBP" -> Locale.UK
        "CAD" -> Locale.CANADA
        "NGN" -> Locale("en", "NG")
        else -> Locale.getDefault()
    }

    val formatter = NumberFormat.getCurrencyInstance(locale)
    formatter.currency = Currency.getInstance(currencyCode)

    return formatter.format(amountMinor / 100.0)
}

private fun formatRecordDate(timestamp: Long): String {

    val date = Instant.ofEpochMilli(timestamp)
        .atZone(ZoneId.systemDefault())
        .toLocalDate()

    return date.format(
        DateTimeFormatter.ofPattern("dd MMM yyyy", Locale.getDefault())
    )
}
