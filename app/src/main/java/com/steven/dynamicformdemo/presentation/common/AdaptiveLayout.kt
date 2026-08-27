package com.steven.dynamicformdemo.presentation.common

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyListScope
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp

object SigningLayout {
    val ExpandedWidth = 840.dp
    val WideWidth = 1100.dp
    val MaxContentWidth = 1180.dp
    val MaxLoginWidth = 640.dp
}

private fun horizontalScreenPadding(
    availableWidth: Dp,
    isExpanded: Boolean
): Dp {
    return when {
        availableWidth >= SigningLayout.WideWidth -> 40.dp
        isExpanded -> 28.dp
        else -> SigningSpacing.ScreenPadding
    }
}

@Composable
fun SigningAdaptiveScrollableScreen(
    modifier: Modifier = Modifier,
    maxContentWidth: Dp = SigningLayout.MaxContentWidth,
    contentAlignment: Alignment = Alignment.TopCenter,
    content: @Composable ColumnScope.(isExpanded: Boolean) -> Unit
) {
    BoxWithConstraints(
        modifier = modifier.fillMaxSize()
    ) {
        val isExpanded = maxWidth >= SigningLayout.ExpandedWidth
        val horizontalPadding = horizontalScreenPadding(maxWidth, isExpanded)

        Box(
            modifier = Modifier.fillMaxSize(),
            contentAlignment = contentAlignment
        ) {
            Column(
                modifier = Modifier
                    .widthIn(max = maxContentWidth)
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState())
                    .imePadding()
                    .navigationBarsPadding()
                    .padding(
                        horizontal = horizontalPadding,
                        vertical = SigningSpacing.ScreenPadding
                    ),
                verticalArrangement = Arrangement.spacedBy(SigningSpacing.SectionGap)
            ) {
                content(isExpanded)
            }
        }
    }
}

@Composable
fun SigningAdaptiveLazyScreen(
    modifier: Modifier = Modifier,
    maxContentWidth: Dp = SigningLayout.MaxContentWidth,
    content: LazyListScope.(isExpanded: Boolean) -> Unit
) {
    BoxWithConstraints(
        modifier = modifier.fillMaxSize()
    ) {
        val isExpanded = maxWidth >= SigningLayout.ExpandedWidth
        val horizontalPadding = horizontalScreenPadding(maxWidth, isExpanded)

        Box(
            modifier = Modifier.fillMaxSize(),
            contentAlignment = Alignment.TopCenter
        ) {
            LazyColumn(
                modifier = Modifier
                    .widthIn(max = maxContentWidth)
                    .fillMaxSize()
                    .navigationBarsPadding(),
                contentPadding = PaddingValues(
                    horizontal = horizontalPadding,
                    vertical = SigningSpacing.ScreenPadding
                ),
                verticalArrangement = Arrangement.spacedBy(SigningSpacing.SectionGap)
            ) {
                content(isExpanded)
            }
        }
    }
}

@Composable
fun SigningAdaptivePair(
    isExpanded: Boolean,
    modifier: Modifier = Modifier,
    first: @Composable () -> Unit,
    second: @Composable () -> Unit
) {
    if (isExpanded) {
        Row(
            modifier = modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(SigningSpacing.SectionGap),
            verticalAlignment = Alignment.Top
        ) {
            Box(
                modifier = Modifier.weight(1f)
            ) {
                first()
            }

            Box(
                modifier = Modifier.weight(1f)
            ) {
                second()
            }
        }
    } else {
        Column(
            modifier = modifier.fillMaxWidth(),
            verticalArrangement = Arrangement.spacedBy(SigningSpacing.SectionGap)
        ) {
            first()
            second()
        }
    }
}
