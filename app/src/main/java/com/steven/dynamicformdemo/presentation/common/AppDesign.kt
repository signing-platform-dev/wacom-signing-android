package com.steven.dynamicformdemo.presentation.common

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp

object SigningSpacing {
    val ScreenPadding = 20.dp
    val SectionGap = 18.dp
    val CardPadding = 18.dp
    val ItemGap = 12.dp
}

data class SigningMetric(
    val label: String,
    val value: String
)

enum class SigningStatusTone {
    Success,
    Warning,
    Error,
    Info,
    Neutral
}

private val CalmPrimaryDark = Color(0xFF243B63)
private val CalmPrimarySoft = Color(0xFFEAF2FA)

private val CalmCardBackground = Color(0xFFFFFFFF)
private val CalmCardBorder = Color(0xFFE1E6ED)

private val CalmMainText = Color(0xFF202124)
private val CalmSecondaryText = Color(0xFF5B6472)
private val CalmMutedText = Color(0xFF737B88)

private val CalmSuccessContainer = Color(0xFFF2F8F5)
private val CalmSuccessText = Color(0xFF14532D)

private val CalmWarningContainer = Color(0xFFEAF2FA)
private val CalmWarningText = Color(0xFF243B63)

private val CalmInfoContainer = Color(0xFFF0F3F7)
private val CalmInfoText = Color(0xFF2F3A4A)

private val CalmErrorContainer = Color(0xFFFCF2F1)
private val CalmErrorText = Color(0xFF7F1D1D)

private val CalmNeutralContainer = Color(0xFFF7F9FC)
private val CalmNeutralText = Color(0xFF3F4A5A)

@Composable
fun SigningCard(
    modifier: Modifier = Modifier,
    content: @Composable ColumnScope.() -> Unit
) {
    Card(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(24.dp),
        colors = CardDefaults.cardColors(
            containerColor = CalmCardBackground
        ),
        border = BorderStroke(
            width = 1.dp,
            color = CalmCardBorder
        ),
        elevation = CardDefaults.cardElevation(
            defaultElevation = 1.dp
        )
    ) {
        Column(
            modifier = Modifier.padding(SigningSpacing.CardPadding),
            verticalArrangement = Arrangement.spacedBy(SigningSpacing.ItemGap),
            content = content
        )
    }
}

@Composable
fun SigningHeaderCard(
    label: String,
    title: String,
    subtitle: String,
    metrics: List<SigningMetric> = emptyList()
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(28.dp),
        colors = CardDefaults.cardColors(
            containerColor = CalmPrimaryDark
        ),
        elevation = CardDefaults.cardElevation(
            defaultElevation = 2.dp
        )
    ) {
        Column(
            modifier = Modifier.padding(22.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            Surface(
                shape = RoundedCornerShape(999.dp),
                color = Color.White.copy(alpha = 0.14f),
                border = BorderStroke(
                    width = 1.dp,
                    color = Color.White.copy(alpha = 0.22f)
                )
            ) {
                Text(
                    text = label,
                    modifier = Modifier.padding(
                        horizontal = 12.dp,
                        vertical = 7.dp
                    ),
                    color = Color.White,
                    style = MaterialTheme.typography.labelLarge,
                    fontWeight = FontWeight.Bold
                )
            }

            Text(
                text = title,
                color = Color.White,
                style = MaterialTheme.typography.headlineMedium,
                fontWeight = FontWeight.Black
            )

            Text(
                text = subtitle,
                color = Color.White.copy(alpha = 0.88f),
                style = MaterialTheme.typography.bodyMedium
            )

            if (metrics.isNotEmpty()) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    metrics.forEach { metric ->
                        SigningHeaderMetricCard(
                            metric = metric,
                            modifier = Modifier.weight(1f)
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun SigningHeaderMetricCard(
    metric: SigningMetric,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier,
        shape = RoundedCornerShape(18.dp),
        color = Color.White.copy(alpha = 0.12f)
    ) {
        Column(
            modifier = Modifier.padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(3.dp)
        ) {
            Text(
                text = metric.value,
                color = Color.White,
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.Black
            )

            Text(
                text = metric.label,
                color = Color.White.copy(alpha = 0.78f),
                style = MaterialTheme.typography.bodySmall,
                fontWeight = FontWeight.SemiBold
            )
        }
    }
}

@Composable
fun SigningSectionHeader(
    title: String,
    subtitle: String? = null
) {
    Column(
        verticalArrangement = Arrangement.spacedBy(4.dp)
    ) {
        Text(
            text = title,
            style = MaterialTheme.typography.titleMedium,
            color = CalmMainText,
            fontWeight = FontWeight.Black
        )

        if (!subtitle.isNullOrBlank()) {
            Text(
                text = subtitle,
                style = MaterialTheme.typography.bodyMedium,
                color = CalmSecondaryText
            )
        }
    }
}

@Composable
fun SigningInfoRow(
    label: String,
    value: String
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        Text(
            text = label,
            modifier = Modifier.weight(0.42f),
            style = MaterialTheme.typography.bodyMedium,
            color = CalmMutedText,
            fontWeight = FontWeight.SemiBold
        )

        Text(
            text = value,
            modifier = Modifier.weight(0.58f),
            style = MaterialTheme.typography.bodyMedium,
            color = CalmMainText,
            fontWeight = FontWeight.SemiBold
        )
    }
}

@Composable
fun SigningDivider() {
    HorizontalDivider(
        color = CalmCardBorder
    )
}

@Composable
fun SigningEmptyStateCard(
    title: String,
    message: String
) {
    SigningCard {
        Text(
            text = title,
            style = MaterialTheme.typography.titleMedium,
            color = CalmMainText,
            fontWeight = FontWeight.Black
        )

        Text(
            text = message,
            style = MaterialTheme.typography.bodyMedium,
            color = CalmSecondaryText
        )
    }
}

@Composable
fun SigningStatusPill(
    text: String,
    tone: SigningStatusTone,
    compact: Boolean = false,
    modifier: Modifier = Modifier
) {
    val colors = statusColors(tone)

    Surface(
        modifier = modifier,
        shape = RoundedCornerShape(999.dp),
        color = colors.container,
        border = BorderStroke(
            width = 1.dp,
            color = colors.text.copy(alpha = 0.14f)
        )
    ) {
        Text(
            text = text,
            modifier = Modifier.padding(
                horizontal = if (compact) 9.dp else 12.dp,
                vertical = if (compact) 5.dp else 7.dp
            ),
            color = colors.text,
            style = MaterialTheme.typography.labelLarge,
            fontWeight = FontWeight.Bold
        )
    }
}

/*
    Compatibility function.

    Some older screens still import SigningInfoPill.
    We keep it here so those screens compile without changing them.
*/
@Composable
fun SigningInfoPill(
    text: String,
    tone: SigningStatusTone = SigningStatusTone.Info,
    compact: Boolean = false,
    modifier: Modifier = Modifier
) {
    SigningStatusPill(
        text = text,
        tone = tone,
        compact = compact,
        modifier = modifier
    )
}

/*
    Extra compatibility overload.

    This supports screens that call:
    SigningInfoPill(label = "...", value = "...")
*/
@Composable
fun SigningInfoPill(
    label: String,
    value: String,
    tone: SigningStatusTone = SigningStatusTone.Info,
    compact: Boolean = false,
    modifier: Modifier = Modifier
) {
    SigningStatusPill(
        text = "$label: $value",
        tone = tone,
        compact = compact,
        modifier = modifier
    )
}

private data class StatusColors(
    val container: Color,
    val text: Color
)

private fun statusColors(
    tone: SigningStatusTone
): StatusColors {
    return when (tone) {
        SigningStatusTone.Success -> {
            StatusColors(
                container = CalmSuccessContainer,
                text = CalmSuccessText
            )
        }

        SigningStatusTone.Warning -> {
            StatusColors(
                container = CalmWarningContainer,
                text = CalmWarningText
            )
        }

        SigningStatusTone.Error -> {
            StatusColors(
                container = CalmErrorContainer,
                text = CalmErrorText
            )
        }

        SigningStatusTone.Info -> {
            StatusColors(
                container = CalmInfoContainer,
                text = CalmInfoText
            )
        }

        SigningStatusTone.Neutral -> {
            StatusColors(
                container = CalmNeutralContainer,
                text = CalmNeutralText
            )
        }
    }
}