package com.zhangke.framework.composable

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Check
import androidx.compose.material3.ButtonGroupDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.ToggleButton
import androidx.compose.material3.ToggleButtonDefaults
import androidx.compose.material3.ToggleButtonSize
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.role
import androidx.compose.ui.semantics.semantics

/** Equal-width connected buttons for distinct [options], with selection owned by the caller. */
@Composable
fun <T> SingleSelectButtonGroup(
    options: List<T>,
    selectedOption: T,
    onOptionSelected: (T) -> Unit,
    modifier: Modifier = Modifier,
    selectedItemWeight: Float = 1.1F,
    showCheckmark: Boolean = true,
    label: @Composable (T) -> Unit,
) {
    if (options.isEmpty()) return
    Row(
        modifier = modifier.selectableGroup(),
        horizontalArrangement = Arrangement.spacedBy(ButtonGroupDefaults.ConnectedSpaceBetween),
    ) {
        options.forEachIndexed { index, option ->
            val selected = option == selectedOption
            ToggleButton(
                checked = selected,
                onCheckedChange = { checked -> if (checked) onOptionSelected(option) },
                modifier = Modifier.weight(if (selected) selectedItemWeight else 1f)
                    .semantics { role = Role.RadioButton },
                buttonSize = ToggleButtonSize.Small,
                icon = if (selected && showCheckmark) {
                    { Icon(Icons.Filled.Check, contentDescription = null) }
                } else null,
                shapes = when {
                    options.size == 1 -> ToggleButtonDefaults.shapesFor(ToggleButtonSize.Small)
                    index == 0 -> ButtonGroupDefaults.connectedLeadingButtonShapes()
                    index == options.lastIndex -> ButtonGroupDefaults.connectedTrailingButtonShapes()
                    else -> ButtonGroupDefaults.connectedMiddleButtonShapes()
                },
            ) {
                label(option)
            }
        }
    }
}
