package com.vsdroid.app.ui.components

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.expandHorizontally
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkHorizontally
import androidx.compose.foundation.background
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.PushPin
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.vsdroid.app.data.model.EditorTab

@Composable
fun TabBar(
    tabs: List<EditorTab>,
    activeTabId: String?,
    onTabSelected: (String) -> Unit,
    onTabClosed: (String) -> Unit,
    onTabPinned: (String) -> Unit,
    modifier: Modifier = Modifier,
) {
    val scrollState = rememberScrollState()
    val activeIndex = tabs.indexOfFirst { it.id == activeTabId }
    val haptic = LocalHapticFeedback.current

    // Auto-scroll to bring active tab into view
    LaunchedEffect(activeTabId) {
        if (activeIndex >= 0) {
            val approxTabWidth = 160
            scrollState.animateScrollTo((activeIndex * approxTabWidth).coerceAtLeast(0))
        }
    }

    Row(
        modifier = modifier
            .fillMaxWidth()
            .height(40.dp)
            .background(MaterialTheme.colorScheme.surfaceVariant)
            .horizontalScroll(scrollState),
    ) {
        tabs.forEach { tab ->
            val isActive = tab.id == activeTabId
            TabItem(
                tab = tab,
                isActive = isActive,
                onSelected = { onTabSelected(tab.id) },
                onClose = { onTabClosed(tab.id) },
                onPin = {
                    haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                    onTabPinned(tab.id)
                },
            )
        }
    }
}

@Composable
private fun TabItem(
    tab: EditorTab,
    isActive: Boolean,
    onSelected: () -> Unit,
    onClose: () -> Unit,
    onPin: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val background = if (isActive)
        MaterialTheme.colorScheme.surface
    else
        MaterialTheme.colorScheme.surfaceVariant

    val textColor = if (isActive)
        MaterialTheme.colorScheme.onSurface
    else
        MaterialTheme.colorScheme.onSurfaceVariant

    Box(
        modifier = modifier
            .height(40.dp)
            .background(background)
            .pointerInput(tab.id) {
                detectTapGestures(
                    onTap = { onSelected() },
                    onLongPress = { onPin() },
                )
            },
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier.padding(start = 12.dp, end = 4.dp),
        ) {
            // Pin indicator
            AnimatedVisibility(
                visible = tab.isPinned,
                enter = fadeIn() + expandHorizontally(),
                exit = fadeOut() + shrinkHorizontally(),
            ) {
                Icon(
                    imageVector = Icons.Default.PushPin,
                    contentDescription = "Pinned",
                    tint = MaterialTheme.colorScheme.primary,
                    modifier = Modifier
                        .height(12.dp)
                        .width(12.dp)
                        .padding(end = 4.dp),
                )
            }

            Text(
                text = tab.displayTitle,
                style = MaterialTheme.typography.labelMedium,
                color = textColor,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier.width(120.dp),
            )

            Spacer(modifier = Modifier.width(2.dp))

            // Close button — only visible when not pinned
            if (!tab.isPinned) {
                IconButton(
                    onClick = onClose,
                    modifier = Modifier
                        .height(28.dp)
                        .width(28.dp),
                ) {
                    Icon(
                        imageVector = Icons.Default.Close,
                        contentDescription = "Close ${tab.title}",
                        tint = textColor.copy(alpha = 0.7f),
                        modifier = Modifier
                            .height(14.dp)
                            .width(14.dp),
                    )
                }
            } else {
                Spacer(modifier = Modifier.width(28.dp))
            }
        }

        // Active tab indicator bar at the top
        if (isActive) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(2.dp)
                    .background(MaterialTheme.colorScheme.primary)
                    .align(Alignment.TopCenter),
            )
        }
    }
}
