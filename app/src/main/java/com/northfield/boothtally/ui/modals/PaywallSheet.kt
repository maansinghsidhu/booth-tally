package com.northfield.boothtally.ui.modals

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material3.Button
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.ExperimentalComposeUiApi
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.testTagsAsResourceId
import androidx.compose.ui.unit.dp
import com.northfield.boothtally.R
import com.northfield.boothtally.data.billing.BillingManager
import com.northfield.boothtally.data.billing.BillingUiState
import com.northfield.boothtally.ui.theme.BoothMonoMediumStyle

@OptIn(ExperimentalMaterial3Api::class, ExperimentalComposeUiApi::class)
@Composable
fun PaywallSheet(
    billingState: BillingUiState,
    onSelectPlan: (String) -> Unit,
    onRestorePurchases: () -> Unit,
    onDismiss: () -> Unit,
) {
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
            Text(
                text = stringResource(R.string.pro_banner_title),
                style = MaterialTheme.typography.headlineSmall,
            )
            Text(
                text = stringResource(R.string.pro_banner_subtitle),
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )

            PaywallBullet(stringResource(R.string.pro_feature_ai))
            PaywallBullet(stringResource(R.string.pro_feature_sync))
            PaywallBullet(stringResource(R.string.pro_feature_pdf))
            PaywallBullet(stringResource(R.string.pro_feature_variants))

            if (billingState.hasPendingPurchase) {
                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = MaterialTheme.colorScheme.tertiaryContainer,
                ) {
                    Text(
                        text = stringResource(R.string.pro_pending_notice),
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onTertiaryContainer,
                        modifier = Modifier.padding(12.dp),
                    )
                }
            }

            if (!billingState.statusMessage.isNullOrBlank()) {
                Text(
                    text = billingState.statusMessage,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.error,
                )
            }

            PlanOptionCard(
                title = stringResource(R.string.pro_plan_yearly),
                price = billingState.yearly.formattedPrice ?: stringResource(R.string.pro_price_yearly_default),
                highlighted = true,
                tag = "btn_buy_yearly",
                onClick = { onSelectPlan(BillingManager.PRODUCT_YEARLY) },
            )

            PlanOptionCard(
                title = stringResource(R.string.pro_plan_monthly),
                price = billingState.monthly.formattedPrice ?: stringResource(R.string.pro_price_monthly_default),
                highlighted = false,
                tag = "btn_buy_monthly",
                onClick = { onSelectPlan(BillingManager.PRODUCT_MONTHLY) },
            )

            PlanOptionCard(
                title = stringResource(R.string.pro_plan_lifetime),
                price = billingState.lifetime.formattedPrice ?: stringResource(R.string.pro_price_lifetime_default),
                highlighted = false,
                tag = "btn_buy_lifetime",
                onClick = { onSelectPlan(BillingManager.PRODUCT_LIFETIME) },
            )

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
            ) {
                OutlinedButton(
                    onClick = onRestorePurchases,
                    modifier = Modifier
                        .heightIn(min = 48.dp)
                        .testTag("btn_restore_purchases"),
                ) {
                    Text(stringResource(R.string.pro_restore_purchases))
                }
                TextButton(
                    onClick = onDismiss,
                    modifier = Modifier
                        .heightIn(min = 48.dp)
                        .testTag("btn_close_paywall"),
                ) {
                    Text(stringResource(R.string.action_close))
                }
            }
        }
    }
}

@Composable
private fun PaywallBullet(text: String) {
    Row(verticalAlignment = Alignment.CenterVertically) {
        Icon(
            Icons.Rounded.CheckCircle,
            contentDescription = null,
            tint = MaterialTheme.colorScheme.secondary,
        )
        Spacer(modifier = Modifier.width(8.dp))
        Text(text = text, style = MaterialTheme.typography.bodyMedium)
    }
}

@Composable
private fun PlanOptionCard(
    title: String,
    price: String,
    highlighted: Boolean,
    tag: String,
    onClick: () -> Unit,
) {
    Surface(
        shape = RoundedCornerShape(16.dp),
        color = if (highlighted) {
            MaterialTheme.colorScheme.primaryContainer
        } else {
            MaterialTheme.colorScheme.surface
        },
        border = BorderStroke(
            width = if (highlighted) 2.dp else 1.dp,
            color = if (highlighted) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outline,
        ),
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(14.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(text = title, style = MaterialTheme.typography.titleSmall)
                Spacer(modifier = Modifier.height(2.dp))
                Text(
                    text = price,
                    style = BoothMonoMediumStyle,
                    color = MaterialTheme.colorScheme.primary,
                )
            }
            Button(
                onClick = onClick,
                modifier = Modifier
                    .heightIn(min = 48.dp)
                    .testTag(tag),
            ) {
                Text(stringResource(R.string.pro_upgrade_cta))
            }
        }
    }
}
