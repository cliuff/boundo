/*
 * Copyright 2024 Clifford Liu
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

import android.content.pm.ApplicationInfo
import android.content.pm.PackageInfo
import androidx.activity.compose.BackHandler
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.WindowInsetsSides
import androidx.compose.foundation.layout.add
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.only
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.text.input.rememberTextFieldState
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.BugReport
import androidx.compose.material.icons.outlined.Android
import androidx.compose.material.icons.outlined.Cancel
import androidx.compose.material.icons.outlined.ExpandMore
import androidx.compose.material3.Checkbox
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBarDefaults
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextField
import androidx.compose.material3.TextFieldDefaults
import androidx.compose.material3.rememberSearchBarState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.Stable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.snapshotFlow
import androidx.compose.runtime.toMutableStateList
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.madness.collision.chief.app.BoundoTheme
import com.madness.collision.chief.app.LocalPageNavController
import com.madness.collision.chief.layout.scaffoldWindowInsets
import com.madness.collision.ui.comp.ClassicTopAppBar
import com.madness.collision.unit.api_viewing.R
import com.madness.collision.unit.api_viewing.ui.org.coll.CollAppGroupRow
import com.madness.collision.unit.api_viewing.ui.org.coll.CollAppHeading
import com.madness.collision.unit.api_viewing.ui.org.coll.CollAppItem
import com.madness.collision.unit.api_viewing.ui.org.coll.CompactCollAppItemStyle
import com.madness.collision.unit.api_viewing.ui.org.coll.DetailedCollAppItemStyle
import com.madness.collision.unit.api_viewing.ui.org.coll.LocalCollAppItemStyle
import com.madness.collision.unit.api_viewing.ui.org.coll.collAppGroupHeading
import com.madness.collision.unit.api_viewing.ui.org.coll.getGroup
import com.madness.collision.unit.api_viewing.ui.org.comp.OrgSearchBar
import com.madness.collision.util.dev.PreviewCombinedColorLayout
import com.madness.collision.util.ui.AppIconPackageInfo
import io.cliuff.boundo.org.model.CollInfo
import io.cliuff.boundo.org.model.OrgGroup
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.flow.debounce
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.drop
import kotlinx.coroutines.launch

@Stable
interface GroupEditorEventHandler {
    fun getAppLabel(pkgName: String): String
    fun getAppPartition(pkgName: String): String?
    fun getAppGroups(pkgName: String): List<String>
    fun setQueryFilter(query: String)
    fun selectColl(coll: CollInfo)
    fun setCollName(name: String)
    fun setGroupName(name: String)
    fun setAppSelected(pkgName: String, selected: Boolean)
    fun submitEdits()
}

@Composable
fun GroupEditorPage(
    modCollId: Int = -1,
    modGroupId: Int = -1,
) {
    val viewModel = viewModel<GroupEditorViewModel>()
    val context = LocalContext.current
    LaunchedEffect(Unit) { viewModel.init(context, modCollId, modGroupId) }
    val eventHandler = rememberGroupEditorEventHandler(viewModel)
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val (groupName, selPkgs, filterPkgs, installedApps, installedAppsGrouping, isLoading, isSubmitOk, collName, selColl, collList, modPkgs) = uiState

    val navController = LocalPageNavController.current
    LaunchedEffect(isSubmitOk) { if (isSubmitOk) navController.navigateBack() }

    GroupScaffold(
        title = when {
            (modGroupId > 0) -> stringResource(R.string.org_group_edit_title_mod)
            else -> stringResource(R.string.org_group_edit_title_create)
        },
        submitText = when {
            (modGroupId > 0) -> stringResource(R.string.org_group_edit_submit_mod)
            else -> stringResource(R.string.org_group_edit_submit_create)
        },
        eventHandler = eventHandler,
    ) { innerPadding ->
        GroupContent(
            modifier = Modifier.fillMaxWidth(),
            collName = collName,
            modCollName = modGroupId <= 0,
            groupName = groupName,
            eventHandler = eventHandler,
            collList = collList,
            filterPkgs = filterPkgs,
            selectedPkgs = selPkgs,
            modifyingPkgs = modPkgs,
            installedApps = installedApps,
            installedAppsGrouping = installedAppsGrouping,
            contentPadding = innerPadding,
        )
    }
}

@Composable
private fun rememberGroupEditorEventHandler(viewModel: GroupEditorViewModel) =
    remember<GroupEditorEventHandler> {
        object : GroupEditorEventHandler {
            override fun getAppLabel(pkgName: String) =
                viewModel.getPkgLabel(pkgName)
            override fun getAppPartition(pkgName: String) =
                viewModel.getPkgPartition(pkgName)
            override fun getAppGroups(pkgName: String) =
                viewModel.getPkgGroups(pkgName).map(OrgGroup::name)
            override fun setQueryFilter(query: String) =
                viewModel.setQueryFilter(query)
            override fun selectColl(coll: CollInfo) =
                viewModel.selectColl(coll)
            override fun setCollName(name: String) =
                viewModel.setCollName(name)
            override fun setGroupName(name: String) =
                viewModel.setGroupName(name)
            override fun setAppSelected(pkgName: String, selected: Boolean) =
                viewModel.setPkgSelected(pkgName, selected)
            override fun submitEdits() =
                viewModel.submitEdits()
        }
    }

@Composable
private fun GroupScaffold(
    title: String,
    submitText: String,
    eventHandler: GroupEditorEventHandler,
    content: @Composable (PaddingValues) -> Unit,
) {
    val (topBarInsets, bottomBarInsets, contentInsets) =
        scaffoldWindowInsets(shareCutout = 12.dp, shareStatusBar = 8.dp, shareWaterfall = 8.dp)
    Scaffold(
        topBar = {
            ClassicTopAppBar(
                title = { Text(title) },
                windowInsets = topBarInsets
                    .only(WindowInsetsSides.Horizontal + WindowInsetsSides.Top),
            )
        },
        bottomBar = {
            val (isEnabled, setEnabled) = remember { mutableIntStateOf(1) }
            GroupFooter(
                submitText = submitText,
                onSubmit = { setEnabled(0); eventHandler.submitEdits() },
                enabled = isEnabled == 1,
                windowInsets = bottomBarInsets
                    .only(WindowInsetsSides.Horizontal + WindowInsetsSides.Bottom)
                    .add(WindowInsets(top = 10.dp, bottom = 20.dp)),
            )
        },
        containerColor = Color.Transparent,
        contentWindowInsets = contentInsets,
        content = content,
    )
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun GroupContent(
    collName: String,
    groupName: String,
    eventHandler: GroupEditorEventHandler,
    modifier: Modifier = Modifier,
    modCollName: Boolean = true,
    collList: List<CollInfo> = emptyList(),
    filterPkgs: Set<String>? = null,
    selectedPkgs: Set<String> = emptySet(),
    modifyingPkgs: Set<String> = emptySet(),
    installedApps: List<PackageInfo> = emptyList(),
    installedAppsGrouping: List<Int> = emptyList(),
    contentPadding: PaddingValues = PaddingValues(),
) {
    // override app list sections to show filter results
    val (installedApps, installedAppsGrouping) = remember(filterPkgs, installedApps) {
        if (installedApps.isNotEmpty() && filterPkgs != null) {
            val filter = when {
                filterPkgs.isEmpty() -> emptyList()
                else -> installedApps.filter { it.packageName in filterPkgs }
            }
            filter to listOf(0, 0, 0, 0, 0, filter.size)
        } else {
            installedApps to installedAppsGrouping
        }
    }

    val detailed = remember(installedAppsGrouping) {
        List(installedAppsGrouping.size + 2) { false }.toMutableStateList()
    }
    val (selectedApps, selUnInstPkgs, selNewApps) = remember(filterPkgs, selectedPkgs, modifyingPkgs, installedApps) {
        // show nothing when installed apps are not obtained yet
        if (installedApps.isEmpty() || filterPkgs != null)
            return@remember Triple(emptyList<PackageInfo>(), emptyList(), emptyList())
        when (modifyingPkgs.size) {
            0 -> Triple(emptyList(), emptyList(), emptyList())
            1 -> {
                val newSelPkgs = selectedPkgs - modifyingPkgs.first()
                val newList = if (newSelPkgs.isEmpty()) emptyList()
                else installedApps.filter { it.packageName in newSelPkgs }
                when (val selInstApp = installedApps.find { it.packageName in modifyingPkgs }) {
                    null -> Triple(emptyList(), modifyingPkgs.toList(), newList)
                    else -> Triple(listOf(selInstApp), emptyList(), newList)
                }
            }
            else -> {
                val mutSelPkgs = modifyingPkgs.toMutableSet()
                val newSelPkgs = selectedPkgs - modifyingPkgs
                val modList = installedApps.filter { mutSelPkgs.remove(it.packageName) }
                val newList = if (newSelPkgs.isEmpty()) emptyList()
                else installedApps.filter { it.packageName in newSelPkgs }
                Triple(modList, mutSelPkgs.toList(), newList)
            }
        }
    }
    val context = LocalContext.current
    val defAppIcon = remember { context.packageManager.defaultActivityIcon }

    val listState = rememberLazyListState()
    val searchBarState = rememberSearchBarState()
    val searchTextFieldState = rememberTextFieldState()
    val coroutineScope = rememberCoroutineScope()

    // clear the query when navigating back (lifecycle tied to the page)
    BackHandler(enabled = searchTextFieldState.text.isNotEmpty()) {
        coroutineScope.launch {
            // scroll to top (in case scrolled away from search bar)
            val searchBarIndex = if (modCollName) 2 else 1
            if (listState.firstVisibleItemIndex > searchBarIndex) {
                listState.scrollToItem(searchBarIndex)
            }
            // collapse search bar (clears focus and collapses keyboard)
            searchBarState.animateToCollapsed()
            // clear the query (resets the app list)
            searchTextFieldState.edit { replace(0, length, "") }
        }
    }

    // handle query text changes with debounce (lifecycle tied to the page).
    // expanded/focused: input changes; collapsed: clear input
    LaunchedEffect(searchTextFieldState, eventHandler) {
        snapshotFlow { searchTextFieldState.text }
            .distinctUntilChanged()
            .drop(1)  // ignore default value
            .debounce { if (it.isEmpty()) 0 else 250 }
            .collectLatest { eventHandler.setQueryFilter(it.toString()) }
    }

    LazyColumn(
        modifier = modifier,
        state = listState,
        contentPadding = contentPadding,
    ) {
        if (modCollName) {
            item(key = "@group.coll", contentType = "Coll") {
                GroupColl(
                    modifier = Modifier.padding(horizontal = 20.dp, vertical = 20.dp),
                    name = collName,
                    collList = collList,
                    onNameChange = eventHandler::setCollName,
                    onSelectColl = eventHandler::selectColl,
                )
            }
        }
        item(key = "@group.header", contentType = "Group") {
            GroupName(
                modifier = Modifier.padding(horizontal = 20.dp, vertical = 20.dp),
                name = groupName,
                onNameChange = eventHandler::setGroupName,
            )
        }

        // show search bar after app list is available, or while searching
        if (installedApps.isNotEmpty() || searchTextFieldState.text.isNotEmpty()) {
            item(key = "@group.search", contentType = "Search") {
                OrgSearchBar(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 20.dp)
                        .padding(top = 20.dp, bottom = 8.dp),
                    state = searchBarState,
                    textFieldState = searchTextFieldState,
                )
            }
        }

        if (selUnInstPkgs.isNotEmpty()) {
            item(key = "@group.sec.uninst", contentType = "AppHeading") {
                CollAppHeading(
                    modifier = Modifier.animateItem().appHeadingPadding(),
                    name = stringResource(R.string.org_common_sec_uninstalled, selUnInstPkgs.size),
                )
            }
        }
        items(selUnInstPkgs, key = { app -> app }, contentType = { "App" }) { app ->
            val itemStyle = DetailedCollAppItemStyle
            CompositionLocalProvider(LocalCollAppItemStyle provides itemStyle) {
                GroupItem(
                    modifier = Modifier.animateItem().padding(horizontal = 20.dp, vertical = 8.dp),
                    name = eventHandler.getAppLabel(app),
                    pkgName = app,
                    selected = app in selectedPkgs,
                    iconModel = defAppIcon,
                    onCheckedChange = { chk -> eventHandler.setAppSelected(app, chk) },
                    includedGroups = eventHandler.getAppGroups(app),
                )
            }
        }

        if (selectedApps.isNotEmpty()) {
            item(key = "@group.sec.sel", contentType = "AppHeading") {
                CollAppHeading(
                    modifier = Modifier.animateItem().appHeadingPadding(),
                    name = stringResource(R.string.org_group_edit_sec_sel, selectedApps.size),
                    changeViewText = when {
                        detailed[0] -> stringResource(R.string.org_common_view_detailed)
                        else -> stringResource(R.string.org_common_view_compact)
                    },
                    onChangeView = { detailed[0] = !detailed[0] },
                )
            }
        }
        items(selectedApps, key = { app -> app.packageName + "$" }, contentType = { "App" }) { app ->
            val icPkg = app.applicationInfo?.let { AppIconPackageInfo(app, it) }
            val isSys = app.applicationInfo?.run { flags and ApplicationInfo.FLAG_SYSTEM != 0 } == true
            val isDebuggable = app.applicationInfo?.run { flags and ApplicationInfo.FLAG_DEBUGGABLE != 0 } == true
            val itemStyle = if (detailed[0]) DetailedCollAppItemStyle else CompactCollAppItemStyle
            CompositionLocalProvider(LocalCollAppItemStyle provides itemStyle) {
            GroupItem(
                modifier = Modifier.animateItem().padding(horizontal = 20.dp, vertical = 8.dp),
                name = eventHandler.getAppLabel(app.packageName),
                pkgName = app.packageName,
                selected = app.packageName in selectedPkgs,
                iconModel = icPkg,
                typeText = eventHandler.getAppPartition(app.packageName),
                typeIcon = if (isDebuggable) Icons.Filled.BugReport else if (isSys) Icons.Outlined.Android else null,
                onCheckedChange = { chk -> eventHandler.setAppSelected(app.packageName, chk) },
                includedGroups = eventHandler.getAppGroups(app.packageName),
            )
            }
        }

        val newAppViewIndex = detailed.lastIndex
        if (selNewApps.isNotEmpty()) {
            item(key = "@group.sec.new", contentType = "AppHeading") {
                CollAppHeading(
                    modifier = Modifier.animateItem().appHeadingPadding(),
                    name = stringResource(R.string.org_group_edit_sec_sel_new, selNewApps.size),
                    changeViewText = when {
                        detailed[newAppViewIndex] -> stringResource(R.string.org_common_view_detailed)
                        else -> stringResource(R.string.org_common_view_compact)
                    },
                    onChangeView = { detailed[newAppViewIndex] = !detailed[newAppViewIndex] },
                )
            }
        }
        items(selNewApps, key = { app -> app.packageName + "$" }, contentType = { "App" }) { app ->
            val icPkg = app.applicationInfo?.let { AppIconPackageInfo(app, it) }
            val isSys = app.applicationInfo?.run { flags and ApplicationInfo.FLAG_SYSTEM != 0 } == true
            val isDebuggable = app.applicationInfo?.run { flags and ApplicationInfo.FLAG_DEBUGGABLE != 0 } == true
            val itemStyle = if (detailed[newAppViewIndex]) DetailedCollAppItemStyle else CompactCollAppItemStyle
            CompositionLocalProvider(LocalCollAppItemStyle provides itemStyle) {
                GroupItem(
                    modifier = Modifier.animateItem().padding(horizontal = 20.dp, vertical = 8.dp),
                    name = eventHandler.getAppLabel(app.packageName),
                    pkgName = app.packageName,
                    selected = app.packageName in selectedPkgs,
                    iconModel = icPkg,
                    typeText = eventHandler.getAppPartition(app.packageName),
                    typeIcon = if (isDebuggable) Icons.Filled.BugReport else if (isSys) Icons.Outlined.Android else null,
                    onCheckedChange = { chk -> eventHandler.setAppSelected(app.packageName, chk) },
                    includedGroups = eventHandler.getAppGroups(app.packageName),
                )
            }
        }

        for (sectionIndex in installedAppsGrouping.indices) {
            val sectionApps = installedApps.getGroup(installedAppsGrouping, sectionIndex)
            if (sectionApps.isNotEmpty()) {
                item(key = "@group.sec.apps$sectionIndex", contentType = "AppHeading") {
                    CollAppHeading(
                        modifier = Modifier.animateItem().appHeadingPadding(),
                        name = collAppGroupHeading(sectionIndex, sectionApps.size.toString()),
                        changeViewText = when {
                            detailed[sectionIndex + 1] -> stringResource(R.string.org_common_view_detailed)
                            else -> stringResource(R.string.org_common_view_compact)
                        },
                        onChangeView = { detailed[sectionIndex + 1] = !detailed[sectionIndex + 1] },
                    )
                }
            }
            items(sectionApps, key = { app -> app.packageName }, contentType = { "App" }) { app ->
                val icPkg = app.applicationInfo?.let { AppIconPackageInfo(app, it) }
                val isSys = app.applicationInfo?.run { flags and ApplicationInfo.FLAG_SYSTEM != 0 } == true
                val isDebuggable = app.applicationInfo?.run { flags and ApplicationInfo.FLAG_DEBUGGABLE != 0 } == true
                val itemStyle = if (detailed[sectionIndex + 1]) DetailedCollAppItemStyle else CompactCollAppItemStyle
                CompositionLocalProvider(LocalCollAppItemStyle provides itemStyle) {
                GroupItem(
                    modifier = Modifier.animateItem().padding(horizontal = 20.dp, vertical = 8.dp),
                    name = eventHandler.getAppLabel(app.packageName),
                    pkgName = app.packageName,
                    selected = app.packageName in selectedPkgs,
                    iconModel = icPkg,
                    typeText = eventHandler.getAppPartition(app.packageName),
                    typeIcon = if (isDebuggable) Icons.Filled.BugReport else if (isSys) Icons.Outlined.Android else null,
                    onCheckedChange = { chk -> eventHandler.setAppSelected(app.packageName, chk) },
                    includedGroups = eventHandler.getAppGroups(app.packageName),
                )
                }
            }
        }
    }
}

private fun Modifier.appHeadingPadding(): Modifier =
    padding(horizontal = 20.dp).padding(top = 8.dp, bottom = 0.dp)

@Composable
private fun GroupFooter(
    submitText: String,
    onSubmit: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    windowInsets: WindowInsets = NavigationBarDefaults.windowInsets,
) {
    Surface(modifier = modifier) {
        Box(modifier = Modifier.windowInsetsPadding(windowInsets)) {
            OutlinedButton(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp, vertical = 5.dp),
                onClick = onSubmit,
                enabled = enabled,
            ) {
                Text(
                    text = submitText,
                    color = MaterialTheme.colorScheme.onSurface,
                    fontSize = 13.sp,
                    lineHeight = 15.sp,
                )
            }
        }
    }
}

@Composable
private fun GroupColl(
    name: String,
    collList: List<CollInfo>,
    onNameChange: (String) -> Unit,
    onSelectColl: (CollInfo) -> Unit,
    modifier: Modifier = Modifier,
) {
    Column(modifier = modifier) {
        Text(
            text = stringResource(R.string.org_group_edit_coll_name),
            color = MaterialTheme.colorScheme.onSurface,
            fontSize = 18.sp,
            lineHeight = 20.sp,
            fontWeight = FontWeight.Medium,
        )
        Spacer(modifier = Modifier.height(18.dp))
        TextField(
            modifier = Modifier.fillMaxWidth(),
            value = name,
            onValueChange = onNameChange,
            placeholder = {
                Text(
                    text = stringResource(R.string.org_group_edit_coll_name_hint),
                    fontSize = 14.sp,
                    lineHeight = 14.sp,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
            },
            trailingIcon = {
                if (collList.isNotEmpty()) {
                    val (showCollList, setShowCollList) = remember { mutableStateOf(false) }
                    IconButton(onClick = { setShowCollList(true) }) {
                        Icon(
                            imageVector = Icons.Outlined.ExpandMore,
                            contentDescription = null,
                        )
                    }
                    DropdownMenu(expanded = showCollList, onDismissRequest = { setShowCollList(false) }) {
                        GroupCollItem(collList = collList, onSelectItem = { _, coll ->
                            setShowCollList(false)
                            onSelectColl(coll)
                        })
                    }
                }
            },
            keyboardOptions = KeyboardOptions(
                keyboardType = KeyboardType.Text, imeAction = ImeAction.Done),
            keyboardActions = KeyboardActions.Default,
            singleLine = true,
            shape = RoundedCornerShape(10.dp),
            colors = TextFieldDefaults.colors(
                focusedIndicatorColor = Color.Transparent,
                unfocusedIndicatorColor = Color.Transparent,
            ),
        )
    }
}

@Composable
private fun GroupCollItem(collList: List<CollInfo>, onSelectItem: (Int, CollInfo) -> Unit) {
    for (i in collList.indices) {
        DropdownMenuItem(
            modifier = Modifier.widthIn(min = 180.dp),
            text = {
                Text(
                    text = collList[i].name,
                    color = MaterialTheme.colorScheme.onSurface,
                    fontSize = 13.sp,
                    lineHeight = 13.sp,
                )
            },
            onClick = { onSelectItem(i, collList[i]) },
        )
    }
}

@Composable
private fun GroupName(name: String, onNameChange: (String) -> Unit, modifier: Modifier = Modifier) {
    Column(modifier = modifier) {
        Text(
            text = stringResource(R.string.org_group_edit_group_name),
            color = MaterialTheme.colorScheme.onSurface,
            fontSize = 18.sp,
            lineHeight = 20.sp,
            fontWeight = FontWeight.Medium,
        )
        Spacer(modifier = Modifier.height(18.dp))
        TextField(
            modifier = Modifier.fillMaxWidth(),
            value = name,
            onValueChange = onNameChange,
            placeholder = {
                Text(
                    text = stringResource(R.string.org_group_edit_group_name_hint),
                    fontSize = 14.sp,
                    lineHeight = 14.sp,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
            },
            trailingIcon = {
                if (name.isNotEmpty()) {
                    IconButton(onClick = { onNameChange("") }) {
                        Icon(
                            imageVector = Icons.Outlined.Cancel,
                            contentDescription = null,
                        )
                    }
                }
            },
            keyboardOptions = KeyboardOptions(
                keyboardType = KeyboardType.Text, imeAction = ImeAction.Done),
            keyboardActions = KeyboardActions.Default,
            singleLine = true,
            shape = RoundedCornerShape(10.dp),
            colors = TextFieldDefaults.colors(
                focusedIndicatorColor = Color.Transparent,
                unfocusedIndicatorColor = Color.Transparent,
            ),
        )
    }
}

@Composable
private fun GroupItem(
    name: String,
    pkgName: String,
    selected: Boolean,
    iconModel: Any?,
    onCheckedChange: (Boolean) -> Unit,
    modifier: Modifier = Modifier,
    typeText: String? = null,
    typeIcon: ImageVector? = null,
    includedGroups: List<String> = emptyList(),
) {
    Row(
        modifier = Modifier.clickable { onCheckedChange(!selected) }.then(modifier),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        CollAppItem(
            modifier = Modifier.weight(1f),
            name = name,
            iconModel = iconModel,
            typeText = typeText,
            typeIcon = typeIcon,
            secondaryText = pkgName,
            desc = { CollAppGroupRow(names = includedGroups) },
        )
        Checkbox(
            checked = selected,
            onCheckedChange = onCheckedChange,
        )
    }
}

internal fun PseudoGroupEditorEventHandler() =
    object : GroupEditorEventHandler {
        override fun getAppLabel(pkgName: String) = ""
        override fun getAppPartition(pkgName: String) = null
        override fun getAppGroups(pkgName: String) = emptyList<String>()
        override fun setQueryFilter(query: String) {}
        override fun selectColl(coll: CollInfo) {}
        override fun setCollName(name: String) {}
        override fun setGroupName(name: String) {}
        override fun setAppSelected(pkgName: String, selected: Boolean) {}
        override fun submitEdits() {}
    }

@Composable
@PreviewCombinedColorLayout
private fun GroupEditorPreview() {
    BoundoTheme {
        val eventHandler = remember { PseudoGroupEditorEventHandler() }
        Surface(color = MaterialTheme.colorScheme.background) {
            GroupScaffold(
                title = "Unnamed Group",
                submitText = "Add group",
                eventHandler = eventHandler,
            ) { innerPadding ->
                GroupContent(
                    modifier = Modifier.fillMaxWidth(),
                    collName = "",
                    groupName = "Preview Group",
                    eventHandler = eventHandler,
                    contentPadding = innerPadding,
                )
            }
        }
    }
}
