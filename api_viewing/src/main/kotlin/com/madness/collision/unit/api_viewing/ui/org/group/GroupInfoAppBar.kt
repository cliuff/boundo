/*
 * Copyright 2025 Clifford Liu
 *
 * Licensed under the Apache License, Version 2.0 (the "License");
 * you may not use this file except in compliance with the License.
 * You may obtain a copy of the License at
 *
 *     http://www.apache.org/licenses/LICENSE-2.0
 *
 * Unless required by applicable law or agreed to in writing, software
 * distributed under the License is distributed on an "AS IS" BASIS,
 * WITHOUT WARRANTIES OR CONDITIONS OF ANY KIND, either express or implied.
 * See the License for the specific language governing permissions and
 * limitations under the License.
 */

package com.madness.collision.unit.api_viewing.ui.org.group

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.Sort
import androidx.compose.material.icons.outlined.Check
import androidx.compose.material.icons.outlined.Edit
import androidx.compose.material.icons.outlined.MoreVert
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.IconButtonDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.selected
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import com.madness.collision.unit.api_viewing.R
import com.madness.collision.unit.api_viewing.ui.org.coll.DeleteConfirmationDialog
import com.madness.collision.unit.api_viewing.ui.org.coll.DropdownMenuDeleteItem
import io.cliuff.boundo.meta.src.Review
import io.cliuff.boundo.meta.src.ReviewLevel
import com.madness.collision.R as MainR

@Review(ReviewLevel.Basic)
@Composable
internal fun GroupInfoSortIconButton(
    sortOrder: GroupAppOrder,
    enabled: Boolean,
    onSelectSortOrder: (GroupAppOrder) -> Unit,
    iconColor: Color,
) {
    var showOptions by remember { mutableStateOf(false) }
    Box {
        IconButton(
            onClick = { showOptions = true },
            enabled = enabled,
            colors = IconButtonDefaults.iconButtonColors(contentColor = iconColor),
        ) {
            Icon(
                imageVector = Icons.AutoMirrored.Outlined.Sort,
                contentDescription = stringResource(MainR.string.text_sort),
            )
        }
        DropdownMenu(
            modifier = Modifier.widthIn(min = 160.dp, max = 260.dp),
            expanded = showOptions && enabled,
            onDismissRequest = { showOptions = false },
            shape = RoundedCornerShape(10.dp),
        ) {
            for (order in GroupAppOrder.entries) {
                val isSelected = order == sortOrder
                val label = when (order) {
                    GroupAppOrder.AppName -> R.string.org_group_info_sort_name
                    GroupAppOrder.UpdateTime -> R.string.org_group_info_sort_modified
                }
                DropdownMenuItem(
                    text = { Text(stringResource(label)) },
                    onClick = {
                        showOptions = false
                        onSelectSortOrder(order)
                    },
                    modifier = Modifier.semantics { selected = isSelected },
                    trailingIcon = {
                        if (isSelected) Icon(Icons.Outlined.Check, contentDescription = null)
                    },
                )
            }
        }
    }
}

@Composable
fun GroupInfoOverflowIconButton(
    onActionEdit: () -> Unit,
    onActionDelete: () -> Unit,
    iconColor: Color,
) {
    var showDelDialog by remember { mutableStateOf(false) }
    if (showDelDialog) {
        DeleteConfirmationDialog(
            title = stringResource(R.string.org_group_info_del_title),
            onConfirm = { showDelDialog = false; onActionDelete() },
            onDismiss = { showDelDialog = false },
        )
    }

    var showOptions by remember { mutableStateOf(false) }
    IconButton(
        onClick = { showOptions = true },
        colors = IconButtonDefaults.iconButtonColors(contentColor = iconColor),
    ) {
        Icon(
            modifier = Modifier.size(22.dp),
            imageVector = Icons.Outlined.MoreVert,
            contentDescription = stringResource(androidx.appcompat.R.string.abc_action_menu_overflow_description),
        )
    }

    DropdownMenu(
        modifier = Modifier.widthIn(min = 160.dp, max = 260.dp),
        expanded = showOptions,
        onDismissRequest = { showOptions = false },
        shape = RoundedCornerShape(10.dp),
    ) {
        DropdownMenuEditItem(
            onClick = {
                showOptions = false
                onActionEdit()
            },
        )
        DropdownMenuDeleteItem(
            text = stringResource(R.string.org_group_info_option_del),
            onClick = {
                showDelDialog = true
                showOptions = false
            },
        )
    }
}

@Review(ReviewLevel.Basic)
@Composable
private fun DropdownMenuEditItem(onClick: () -> Unit) {
    DropdownMenuItem(
        text = {
            Text(
                modifier = Modifier.padding(end = 10.dp),
                text = stringResource(R.string.org_group_info_option_edit),
            )
        },
        onClick = onClick,
        leadingIcon = {
            Icon(
                modifier = Modifier.size(22.dp),
                imageVector = Icons.Outlined.Edit,
                contentDescription = null,
            )
        },
    )
}
