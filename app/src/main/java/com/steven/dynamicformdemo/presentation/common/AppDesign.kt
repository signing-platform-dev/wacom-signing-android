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

@Composable
fun SigningCard(
    modifier: Modifier = Modifier,
    content: @Composable ColumnScope.() -> Unit
) {
    Card(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(24.dp),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surface
        ),
        border = BorderStroke(
            width = 1.dp,
            color = MaterialTheme.colorScheme.outlineVariant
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
    val colors = MaterialTheme.colorScheme

    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(28.dp),
        colors = CardDefaults.cardColors(
            containerColor = colors.primaryContainer
        ),
        border = BorderStroke(
            width = 1.dp,
            color = colors.outlineVariant
        ),
        elevation = CardDefaults.cardElevation(
            defaultElevation = 1.dp
        )
    ) {
        Column(
            modifier = Modifier.padding(22.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            Surface(
                shape = RoundedCornerShape(999.dp),
                color = colors.surface.copy(alpha = 0.72f),
                border = BorderStroke(
                    width = 1.dp,
                    color = colors.outlineVariant
                )
            ) {
                Text(
                    text = label,
                    modifier = Modifier.padding(
                        horizontal = 12.dp,
                        vertical = 7.dp
                    ),
                    color = colors.onPrimaryContainer,
                    style = MaterialTheme.typography.labelLarge,
                    fontWeight = FontWeight.Bold
                )
            }

            Text(
                text = title,
                color = colors.onPrimaryContainer,
                style = MaterialTheme.typography.headlineMedium,
                fontWeight = FontWeight.Black
            )

            Text(
                text = subtitle,
                color = colors.onPrimaryContainer.copy(alpha = 0.78f),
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
    val colors = MaterialTheme.colorScheme

    Surface(
        modifier = modifier,
        shape = RoundedCornerShape(18.dp),
        color = colors.surface.copy(alpha = 0.80f),
        border = BorderStroke(
            width = 1.dp,
            color = colors.outlineVariant
        )
    ) {
        Column(
            modifier = Modifier.padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(3.dp)
        ) {
            Text(
                text = metric.value,
                color = colors.onSurface,
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.Black
            )

            Text(
                text = metric.label,
                color = colors.onSurfaceVariant,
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
            color = MaterialTheme.colorScheme.onSurface,
            fontWeight = FontWeight.Black
        )

        if (!subtitle.isNullOrBlank()) {
            Text(
                text = subtitle,
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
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
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            fontWeight = FontWeight.SemiBold
        )

        Text(
            text = value,
            modifier = Modifier.weight(0.58f),
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurface,
            fontWeight = FontWeight.SemiBold
        )
    }
}

@Composable
fun SigningDivider() {
    HorizontalDivider(
        color = MaterialTheme.colorScheme.outlineVariant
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
            color = MaterialTheme.colorScheme.onSurface,
            fontWeight = FontWeight.Black
        )

        Text(
            text = message,
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant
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
            color = colors.text.copy(alpha = 0.18f)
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

@Composable
private fun statusColors(
    tone: SigningStatusTone
): StatusColors {
    val scheme = MaterialTheme.colorScheme

    return when (tone) {
        SigningStatusTone.Success -> StatusColors(
            container = scheme.tertiaryContainer,
            text = scheme.onTertiaryContainer
        )

        SigningStatusTone.Warning -> StatusColors(
            container = Color(0xFFFFF1CC),
            text = Color(0xFF6C4A00)
        )

        SigningStatusTone.Error -> StatusColors(
            container = scheme.errorContainer,
            text = scheme.onErrorContainer
        )

        SigningStatusTone.Info -> StatusColors(
            container = scheme.secondaryContainer,
            text = scheme.onSecondaryContainer
        )

        SigningStatusTone.Neutral -> StatusColors(
            container = scheme.surfaceVariant,
            text = scheme.onSurfaceVariant
        )
    }
}
