package com.vsdroid.app.ui.components

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Close
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

/**
 * A slim bar above the editor toolbar that shows the current AI autocomplete suggestion.
 * Tapping the chip inserts it; the X dismisses without inserting.
 */
@Composable
fun AutocompleteBar(
    suggestion: String?,
    options: List<String>,
    onAccept: (String) -> Unit,
    onDismiss: () -> Unit,
    modifier: Modifier = Modifier,
) {
    AnimatedVisibility(
        visible = suggestion != null || options.isNotEmpty(),
        enter   = fadeIn(),
        exit    = fadeOut(),
        modifier = modifier,
    ) {
        Row(
            verticalAlignment     = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(4.dp),
            modifier              = Modifier
                .fillMaxWidth()
                .horizontalScroll(rememberScrollState())
                .padding(horizontal = 8.dp, vertical = 2.dp),
        ) {
            Text(
                text  = "Suggest:",
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.primary,
            )

            val chips = if (options.isNotEmpty()) options else listOfNotNull(suggestion)
            chips.forEach { chip ->
                FilterChip(
                    selected  = false,
                    onClick   = { onAccept(chip) },
                    label     = {
                        Text(
                            text       = chip.take(80),
                            style      = MaterialTheme.typography.bodySmall.copy(
                                fontFamily = FontFamily.Monospace,
                                fontSize   = 11.sp,
                            ),
                            maxLines   = 1,
                        )
                    },
                    leadingIcon = {
                        Icon(Icons.Default.Check, contentDescription = null, modifier = Modifier.padding(0.dp))
                    },
                    colors = FilterChipDefaults.filterChipColors(
                        containerColor         = MaterialTheme.colorScheme.secondaryContainer,
                        labelColor             = MaterialTheme.colorScheme.onSecondaryContainer,
                        iconColor              = MaterialTheme.colorScheme.primary,
                    ),
                )
            }

            IconButton(onClick = onDismiss, modifier = Modifier.padding(0.dp)) {
                Icon(
                    imageVector        = Icons.Default.Close,
                    contentDescription = "Dismiss suggestion",
                    tint               = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
        }
    }
}
