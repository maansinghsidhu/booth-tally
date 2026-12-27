package com.northfield.boothtally.ui.modals

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.RadioButton
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.ExperimentalComposeUiApi
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.testTagsAsResourceId
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.northfield.boothtally.R
import com.northfield.boothtally.domain.MakerSku
import com.northfield.boothtally.domain.MarketEvent
import java.util.Locale
import java.util.UUID
import kotlin.math.roundToLong

@OptIn(ExperimentalMaterial3Api::class, ExperimentalComposeUiApi::class)
@Composable
fun SkuEditorSheet(
    eventId: String,
    existingSku: MakerSku?,
    nextSortOrder: Int,
    onSave: (MakerSku) -> Unit,
    onDismiss: () -> Unit,
) {
    var name by rememberSaveable { mutableStateOf(existingSku?.name ?: "") }
    var code by rememberSaveable { mutableStateOf(existingSku?.skuCode ?: "SKU-${nextSortOrder + 1}") }
    var variant by rememberSaveable { mutableStateOf(existingSku?.variantLabel ?: "") }
    var priceText by rememberSaveable {
        mutableStateOf(if (existingSku != null) formatCentsInput(existingSku.retailPriceCents) else "24.00")
    }
    var cogsText by rememberSaveable {
        mutableStateOf(if (existingSku != null) formatCentsInput(existingSku.cogsCents) else "7.50")
    }
    var stockText by rememberSaveable { mutableStateOf((existingSku?.currentStock ?: 15).toString()) }
    var thresholdText by rememberSaveable { mutableStateOf((existingSku?.lowStockThreshold ?: 3).toString()) }
    var errorMsg by rememberSaveable { mutableStateOf<String?>(null) }

    val requiredError = stringResource(R.string.error_required_field)
    val invalidAmountError = stringResource(R.string.error_invalid_amount)

    ModalBottomSheet(onDismissRequest = onDismiss) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .semantics { testTagsAsResourceId = true }
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp)
                .navigationBarsPadding()
                .padding(bottom = 20.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            Text(text = stringResource(R.string.tap_pad_add_sku), style = MaterialTheme.typography.titleLarge)
            SkuIdentityFields(
                name = name,
                onNameChange = { name = it },
                code = code,
                onCodeChange = { code = it },
                variant = variant,
                onVariantChange = { variant = it },
            )
            SkuNumericFields(
                priceText = priceText,
                onPriceChange = { priceText = it },
                cogsText = cogsText,
                onCogsChange = { cogsText = it },
                stockText = stockText,
                onStockChange = { stockText = it },
                thresholdText = thresholdText,
                onThresholdChange = { thresholdText = it },
            )
            if (errorMsg != null) {
                Text(
                    text = errorMsg.orEmpty(),
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.error,
                )
            }
            SheetActionRow(
                saveTag = "btn_save_sku",
                onDismiss = onDismiss,
                onConfirm = {
                    val trimmedName = name.trim()
                    val priceCents = parseDollarsToCents(priceText)
                    val cogsCents = parseDollarsToCents(cogsText)
                    val stock = stockText.trim().toIntOrNull()
                    val threshold = thresholdText.trim().toIntOrNull() ?: 3
                    when {
                        trimmedName.isEmpty() -> errorMsg = requiredError
                        priceCents == null || cogsCents == null || stock == null || stock < 0 -> {
                            errorMsg = invalidAmountError
                        }
                        else -> onSave(
                            buildSkuModel(
                                existingSku = existingSku,
                                eventId = eventId,
                                name = trimmedName,
                                code = code.trim().ifEmpty { "SKU" },
                                variant = variant.trim(),
                                priceCents = priceCents,
                                cogsCents = cogsCents,
                                stock = stock,
                                threshold = threshold,
                                nextSortOrder = nextSortOrder,
                            ),
                        )
                    }
                },
            )
        }
    }
}

@Composable
private fun SkuIdentityFields(
    name: String,
    onNameChange: (String) -> Unit,
    code: String,
    onCodeChange: (String) -> Unit,
    variant: String,
    onVariantChange: (String) -> Unit,
) {
    OutlinedTextField(
        value = name,
        onValueChange = onNameChange,
        label = { Text(stringResource(R.string.sku_name_label)) },
        singleLine = true,
        modifier = Modifier
            .fillMaxWidth()
            .testTag("input_sku_name"),
    )
    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        OutlinedTextField(
            value = code,
            onValueChange = onCodeChange,
            label = { Text(stringResource(R.string.sku_code_label)) },
            singleLine = true,
            modifier = Modifier.weight(1f),
        )
        OutlinedTextField(
            value = variant,
            onValueChange = onVariantChange,
            label = { Text(stringResource(R.string.sku_variant_label)) },
            singleLine = true,
            modifier = Modifier.weight(1f),
        )
    }
}

@Composable
private fun SkuNumericFields(
    priceText: String,
    onPriceChange: (String) -> Unit,
    cogsText: String,
    onCogsChange: (String) -> Unit,
    stockText: String,
    onStockChange: (String) -> Unit,
    thresholdText: String,
    onThresholdChange: (String) -> Unit,
) {
    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        OutlinedTextField(
            value = priceText,
            onValueChange = onPriceChange,
            label = { Text(stringResource(R.string.sku_price_label)) },
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
            singleLine = true,
            modifier = Modifier
                .weight(1f)
                .testTag("input_sku_price"),
        )
        OutlinedTextField(
            value = cogsText,
            onValueChange = onCogsChange,
            label = { Text(stringResource(R.string.sku_cogs_label)) },
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
            singleLine = true,
            modifier = Modifier
                .weight(1f)
                .testTag("input_sku_cogs"),
        )
    }
    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        OutlinedTextField(
            value = stockText,
            onValueChange = onStockChange,
            label = { Text(stringResource(R.string.sku_stock_label)) },
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
            singleLine = true,
            modifier = Modifier
                .weight(1f)
                .testTag("input_sku_stock"),
        )
        OutlinedTextField(
            value = thresholdText,
            onValueChange = onThresholdChange,
            label = { Text(stringResource(R.string.sku_low_threshold_label)) },
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
            singleLine = true,
            modifier = Modifier.weight(1f),
        )
    }
}

@OptIn(ExperimentalMaterial3Api::class, ExperimentalComposeUiApi::class)
@Composable
fun FairEditorSheet(
    existingEvent: MarketEvent?,
    onSave: (MarketEvent) -> Unit,
    onDismiss: () -> Unit,
) {
    var name by rememberSaveable { mutableStateOf(existingEvent?.name ?: "") }
    var location by rememberSaveable { mutableStateOf(existingEvent?.location ?: "") }
    var boothFeeText by rememberSaveable {
        mutableStateOf(if (existingEvent != null) formatCentsInput(existingEvent.boothFeeCents) else "125.00")
    }
    var travelText by rememberSaveable {
        mutableStateOf(if (existingEvent != null) formatCentsInput(existingEvent.travelExpenseCents) else "25.00")
    }
    var cardFeeText by rememberSaveable {
        mutableStateOf(String.format(Locale.US, "%.2f", (existingEvent?.cardFeePercentBps ?: 260) / 100.0))
    }
    var taxText by rememberSaveable {
        mutableStateOf(String.format(Locale.US, "%.2f", (existingEvent?.salesTaxRateBps ?: 750) / 100.0))
    }
    var hoursText by rememberSaveable {
        mutableStateOf(String.format(Locale.US, "%.1f", existingEvent?.hoursOpen ?: 6.0))
    }
    var errorMsg by rememberSaveable { mutableStateOf<String?>(null) }

    val requiredError = stringResource(R.string.error_required_field)
    val invalidAmountError = stringResource(R.string.error_invalid_amount)

    ModalBottomSheet(onDismissRequest = onDismiss) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .semantics { testTagsAsResourceId = true }
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp)
                .navigationBarsPadding()
                .padding(bottom = 20.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            Text(text = stringResource(R.string.fair_edit_costs), style = MaterialTheme.typography.titleLarge)
            FairIdentityFields(
                name = name,
                onNameChange = { name = it },
                location = location,
                onLocationChange = { location = it },
                boothFeeText = boothFeeText,
                onBoothFeeChange = { boothFeeText = it },
                travelText = travelText,
                onTravelChange = { travelText = it },
            )
            FairRateFields(
                cardFeeText = cardFeeText,
                onCardFeeChange = { cardFeeText = it },
                taxText = taxText,
                onTaxChange = { taxText = it },
                hoursText = hoursText,
                onHoursChange = { hoursText = it },
            )
            if (errorMsg != null) {
                Text(
                    text = errorMsg.orEmpty(),
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.error,
                )
            }
            SheetActionRow(
                saveTag = "btn_save_fair",
                onDismiss = onDismiss,
                onConfirm = {
                    val trimmedName = name.trim()
                    val feeCents = parseDollarsToCents(boothFeeText)
                    val travelCents = parseDollarsToCents(travelText)
                    val cardPct = cardFeeText.trim().toDoubleOrNull()
                    val taxPct = taxText.trim().toDoubleOrNull()
                    val hours = hoursText.trim().toDoubleOrNull()
                    when {
                        trimmedName.isEmpty() -> errorMsg = requiredError
                        feeCents == null ||
                            travelCents == null ||
                            cardPct == null ||
                            taxPct == null ||
                            hours == null -> {
                            errorMsg = invalidAmountError
                        }
                        else -> onSave(
                            MarketEvent(
                                id = existingEvent?.id ?: "fair-${UUID.randomUUID()}",
                                name = trimmedName,
                                location = location.trim().ifEmpty { "Local Market" },
                                eventDateEpochMs = existingEvent?.eventDateEpochMs ?: System.currentTimeMillis(),
                                boothFeeCents = feeCents,
                                travelExpenseCents = travelCents,
                                cardFeePercentBps = (cardPct.coerceAtLeast(0.0) * 100.0).roundToLong().toInt(),
                                cardFeeFlatCents = existingEvent?.cardFeeFlatCents ?: 10L,
                                salesTaxRateBps = (taxPct.coerceAtLeast(0.0) * 100.0).roundToLong().toInt(),
                                hoursOpen = hours.coerceAtLeast(0.5),
                                isActive = true,
                                updatedAtEpochMs = System.currentTimeMillis(),
                            ),
                        )
                    }
                },
            )
        }
    }
}

@Composable
private fun FairIdentityFields(
    name: String,
    onNameChange: (String) -> Unit,
    location: String,
    onLocationChange: (String) -> Unit,
    boothFeeText: String,
    onBoothFeeChange: (String) -> Unit,
    travelText: String,
    onTravelChange: (String) -> Unit,
) {
    OutlinedTextField(
        value = name,
        onValueChange = onNameChange,
        label = { Text(stringResource(R.string.fair_name_label)) },
        singleLine = true,
        modifier = Modifier
            .fillMaxWidth()
            .testTag("input_fair_name"),
    )
    OutlinedTextField(
        value = location,
        onValueChange = onLocationChange,
        label = { Text(stringResource(R.string.fair_location_label)) },
        singleLine = true,
        modifier = Modifier.fillMaxWidth(),
    )
    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        OutlinedTextField(
            value = boothFeeText,
            onValueChange = onBoothFeeChange,
            label = { Text(stringResource(R.string.fair_booth_fee_label)) },
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
            singleLine = true,
            modifier = Modifier
                .weight(1f)
                .testTag("input_fair_booth_fee"),
        )
        OutlinedTextField(
            value = travelText,
            onValueChange = onTravelChange,
            label = { Text(stringResource(R.string.fair_travel_label)) },
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
            singleLine = true,
            modifier = Modifier
                .weight(1f)
                .testTag("input_fair_travel"),
        )
    }
}

@Composable
private fun FairRateFields(
    cardFeeText: String,
    onCardFeeChange: (String) -> Unit,
    taxText: String,
    onTaxChange: (String) -> Unit,
    hoursText: String,
    onHoursChange: (String) -> Unit,
) {
    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        OutlinedTextField(
            value = cardFeeText,
            onValueChange = onCardFeeChange,
            label = { Text(stringResource(R.string.fair_card_fee_label)) },
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
            singleLine = true,
            modifier = Modifier.weight(1f),
        )
        OutlinedTextField(
            value = taxText,
            onValueChange = onTaxChange,
            label = { Text(stringResource(R.string.fair_tax_rate_label)) },
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
            singleLine = true,
            modifier = Modifier.weight(1f),
        )
        OutlinedTextField(
            value = hoursText,
            onValueChange = onHoursChange,
            label = { Text(stringResource(R.string.fair_hours_label)) },
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
            singleLine = true,
            modifier = Modifier.weight(1f),
        )
    }
}

@Composable
private fun SheetActionRow(
    saveTag: String,
    onDismiss: () -> Unit,
    onConfirm: () -> Unit,
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(10.dp),
    ) {
        OutlinedButton(
            onClick = onDismiss,
            modifier = Modifier
                .weight(1f)
                .heightIn(min = 48.dp),
        ) {
            Text(stringResource(R.string.action_cancel))
        }
        Button(
            onClick = onConfirm,
            modifier = Modifier
                .weight(1f)
                .heightIn(min = 48.dp)
                .testTag(saveTag),
        ) {
            Text(stringResource(R.string.action_save))
        }
    }
}

@OptIn(ExperimentalComposeUiApi::class)
@Composable
fun CustomSaleDialog(
    onSave: (label: String, priceCents: Long, cogsCents: Long) -> Unit,
    onDismiss: () -> Unit,
) {
    var label by rememberSaveable { mutableStateOf("Custom Booth Item") }
    var priceText by rememberSaveable { mutableStateOf("20.00") }
    var cogsText by rememberSaveable { mutableStateOf("5.00") }
    var errorMsg by rememberSaveable { mutableStateOf<String?>(null) }
    val invalidError = stringResource(R.string.error_invalid_amount)

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(stringResource(R.string.tap_pad_quick_sale)) },
        text = {
            Column(
                modifier = Modifier.semantics { testTagsAsResourceId = true },
                verticalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                OutlinedTextField(
                    value = label,
                    onValueChange = { label = it },
                    label = { Text(stringResource(R.string.sku_name_label)) },
                    singleLine = true,
                    modifier = Modifier.testTag("input_custom_sale_label"),
                )
                OutlinedTextField(
                    value = priceText,
                    onValueChange = { priceText = it },
                    label = { Text(stringResource(R.string.sku_price_label)) },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                    singleLine = true,
                    modifier = Modifier.testTag("input_custom_sale_price"),
                )
                OutlinedTextField(
                    value = cogsText,
                    onValueChange = { cogsText = it },
                    label = { Text(stringResource(R.string.sku_cogs_label)) },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                    singleLine = true,
                )
                if (errorMsg != null) {
                    Text(
                        text = errorMsg.orEmpty(),
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.error,
                    )
                }
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    val p = parseDollarsToCents(priceText)
                    val c = parseDollarsToCents(cogsText)
                    if (p == null || c == null || p <= 0L) {
                        errorMsg = invalidError
                    } else {
                        onSave(label.trim().ifEmpty { "Custom Item" }, p, c)
                    }
                },
                modifier = Modifier
                    .semantics { testTagsAsResourceId = true }
                    .testTag("btn_confirm_custom_sale"),
            ) {
                Text(stringResource(R.string.action_save))
            }
        },
        dismissButton = {
            TextButton(
                onClick = onDismiss,
                modifier = Modifier.semantics { testTagsAsResourceId = true },
            ) {
                Text(stringResource(R.string.action_cancel))
            }
        },
    )
}

@OptIn(ExperimentalComposeUiApi::class)
@Composable
fun SwitchFairDialog(
    events: List<MarketEvent>,
    onSelectEvent: (String) -> Unit,
    onDismiss: () -> Unit,
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(stringResource(R.string.fair_switch_button)) },
        text = {
            Column(
                modifier = Modifier
                    .semantics { testTagsAsResourceId = true }
                    .verticalScroll(rememberScrollState()),
            ) {
                for (event in events) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .heightIn(min = 48.dp)
                            .clickable { onSelectEvent(event.id) }
                            .padding(vertical = 4.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        RadioButton(
                            selected = event.isActive,
                            onClick = { onSelectEvent(event.id) },
                        )
                        Column {
                            Text(text = event.name, style = MaterialTheme.typography.titleSmall)
                            Text(
                                text = event.location,
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                            )
                        }
                    }
                }
            }
        },
        confirmButton = {
            TextButton(
                onClick = onDismiss,
                modifier = Modifier.semantics { testTagsAsResourceId = true },
            ) {
                Text(stringResource(R.string.action_close))
            }
        },
    )
}

@OptIn(ExperimentalComposeUiApi::class)
@Composable
fun DeleteSkuDialog(
    sku: MakerSku,
    onConfirm: () -> Unit,
    onDismiss: () -> Unit,
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(stringResource(R.string.sku_delete_confirm_title)) },
        text = {
            Column(modifier = Modifier.semantics { testTagsAsResourceId = true }) {
                Text(stringResource(R.string.sku_delete_confirm_body, sku.name))
            }
        },
        confirmButton = {
            Button(
                onClick = onConfirm,
                modifier = Modifier
                    .semantics { testTagsAsResourceId = true }
                    .testTag("btn_confirm_delete_sku"),
            ) {
                Text(stringResource(R.string.action_delete))
            }
        },
        dismissButton = {
            TextButton(
                onClick = onDismiss,
                modifier = Modifier.semantics { testTagsAsResourceId = true },
            ) {
                Text(stringResource(R.string.action_cancel))
            }
        },
    )
}

private fun buildSkuModel(
    existingSku: MakerSku?,
    eventId: String,
    name: String,
    code: String,
    variant: String,
    priceCents: Long,
    cogsCents: Long,
    stock: Int,
    threshold: Int,
    nextSortOrder: Int,
): MakerSku = MakerSku(
    id = existingSku?.id ?: "sku-${UUID.randomUUID()}",
    eventId = eventId,
    name = name,
    skuCode = code,
    variantLabel = variant,
    retailPriceCents = priceCents,
    cogsCents = cogsCents,
    wholesalePriceCents = existingSku?.wholesalePriceCents ?: 0L,
    initialStock = existingSku?.initialStock ?: stock,
    currentStock = stock,
    lowStockThreshold = threshold.coerceAtLeast(0),
    accentColorHex = existingSku?.accentColorHex ?: 0xFFC84B31L,
    sortOrder = existingSku?.sortOrder ?: nextSortOrder,
    updatedAtEpochMs = System.currentTimeMillis(),
)

private fun parseDollarsToCents(raw: String): Long? {
    val clean = raw.trim().replace("$", "").replace(",", "")
    val value = clean.toDoubleOrNull() ?: return null
    if (value < 0.0 || value.isNaN() || value.isInfinite()) return null
    return (value * 100.0).roundToLong()
}

private fun formatCentsInput(cents: Long): String =
    String.format(Locale.US, "%.2f", cents.toDouble() / 100.0)
