package com.rajmani7584.payloaddumper.ui.screens

import androidx.activity.compose.BackHandler
import androidx.activity.compose.LocalActivity
import androidx.compose.animation.animateContentSize
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material.icons.automirrored.filled.Sort
import androidx.compose.material.icons.automirrored.outlined.ArrowBack
import androidx.compose.material.icons.filled.Cancel
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.FilePresent
import androidx.compose.material.icons.filled.Folder
import androidx.compose.material.icons.filled.MoreVert
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.MenuItemShapes
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.focus.FocusDirection
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.RectangleShape
import androidx.compose.ui.input.nestedscroll.NestedScrollConnection
import androidx.compose.ui.input.nestedscroll.NestedScrollSource
import androidx.compose.ui.input.nestedscroll.nestedScroll
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavHostController
import com.rajmani7584.payloaddumper.MainActivity
import com.rajmani7584.payloaddumper.R
import com.rajmani7584.payloaddumper.model.DataModel
import com.rajmani7584.payloaddumper.model.ExplorerModel
import com.rajmani7584.payloaddumper.model.FileData
import com.rajmani7584.payloaddumper.model.PayloadType
import com.rajmani7584.payloaddumper.model.SortBy
import com.rajmani7584.payloaddumper.ui.components.LocalColors
import com.rajmani7584.payloaddumper.ui.components.LocalContentColor
import com.rajmani7584.payloaddumper.ui.components.components.IconButton
import com.rajmani7584.payloaddumper.ui.components.components.IconButtonVariant
import com.rajmani7584.payloaddumper.ui.components.components.Scaffold
import com.rajmani7584.payloaddumper.ui.components.components.textfield.OutlinedTextField
import com.rajmani7584.payloaddumper.ui.customviews.ScreenTopBar
import java.io.File

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun Selector(appNavController: NavHostController) {
    val mainModel: DataModel = viewModel(LocalActivity.current as MainActivity)
    val dataModel: ExplorerModel = viewModel()
    val currentPath by dataModel.lastDirectory
    val externalStoragePath = mainModel.externalStorage
//    val settings by LocalSettings.current.settings.collectAsState()

    val isDir =
        appNavController.currentBackStackEntry?.arguments?.getBoolean("directory") == true

    LaunchedEffect(Unit) {
        dataModel.setLastDirectory(mainModel.lastDirectory.value)
    }
    val list by dataModel.list
    val canGoBack by dataModel.canGoBack
    val canWrite by dataModel.canWrite
    val invalidPath by dataModel.invalidPath
    val scroll = rememberScrollState(0)
    var query by remember { mutableStateOf("") }
    var showMore by remember { mutableStateOf(false) }
    var sortBy by remember { mutableStateOf(SortBy.NAMEATOZ) }
    var isSearching by remember { mutableStateOf(false) }
    val searchField = remember { FocusRequester() }
    val focusManager = LocalFocusManager.current

    val filtered = remember(query, list) {
        if (query.isBlank()) list
        else list.filter { it.name.contains(query, ignoreCase = true) }
    }

    LaunchedEffect(isSearching) {
        if (!isSearching) focusManager.clearFocus()
    }

    Scaffold(
        topBar = {
            ScreenTopBar(
                title = if (isSearching) "" else stringResource(
                    R.string.selector_header,
                    if (isDir) stringResource(R.string.selector_director) else stringResource(
                        R.string.payload
                    )
                ),
                nav = true,
                navIcon = if (isSearching) Icons.Filled.Cancel else Icons.AutoMirrored.Outlined.ArrowBack,
                onNavClick = {
                    if (query.isNotBlank() || isSearching) {
                        query = ""
                        isSearching = false
                        searchField.requestFocus(FocusDirection.Down)
                        return@ScreenTopBar
                    }
                    appNavController.popBackStack(Screens.App.route, false)
                }) {
                OutlinedTextField(
                    query,
                    onValueChange = { query = it },
                    placeholder = { Text("Search...") },
                    modifier = Modifier.fillMaxWidth(if (isSearching) .9f else 0f).focusRequester(searchField),
                    trailingIcon = {
                        if (query.isNotBlank()) Icon(Icons.Default.Cancel, contentDescription = null, modifier = Modifier.clickable { query = "" })
                    }
                )
                IconButton(
                    modifier = Modifier.width(if (isSearching) 0.dp else Dp.Unspecified),
                    variant = IconButtonVariant.Ghost,
                    onClick = { isSearching = !isSearching;searchField.requestFocus() }) {
                    Icon(
                        Icons.Default.Search,
                        contentDescription = null
                    )
                }
                Box {
                    IconButton(
                        variant = IconButtonVariant.Ghost,
                        onClick = { showMore = true }) {
                        Icon(
                            Icons.AutoMirrored.Default.Sort,
                            contentDescription = null
                        )
                    }
                    DropdownMenu(expanded = showMore, onDismissRequest = { showMore = false }, Modifier.padding(horizontal = 8.dp)) {
                        SortBy.entries.forEach {
                            DropdownMenuItem(
                                selected = it == sortBy,
                                onClick = {
                                    sortBy = it
                                    dataModel.sortFiles(it)
                                    showMore = false
                                },
                                text = {
                                    Text(
                                        when (it) {
                                            SortBy.NEWEST -> "Newest first"
                                            SortBy.OLDEST -> "Oldest first"
                                            SortBy.LARGEST -> "Largest first"
                                            SortBy.SMALLEST -> "Smallest first"
                                            SortBy.NAMEATOZ -> "Name (A - Z)"
                                            SortBy.NAMEZTOA -> "Name (Z - A)"
                                        }
                                    )
                                },
                                shapes = MenuItemShapes(RectangleShape, CircleShape)
                            )
                        }
                    }
                }
            }
        },
        floatingActionButton = {
            if (isDir && canWrite) {
                IconButton(
                    onClick = {
                        mainModel.setOutputDirectory(currentPath)
                        appNavController.popBackStack()
                    }
                ) {
                    Icon(Icons.Default.Check, contentDescription = null, tint = LocalColors.current.surface)
                }
            }
        }
    ) { innerPadding ->
        val fileModifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 4.dp)

        val headerHeightPx = with(LocalDensity.current) { 45.dp.toPx() }
        val minHeightPx = with(LocalDensity.current) { 0.dp.toPx() }
        val headerHeight = remember { mutableFloatStateOf(headerHeightPx) }

        val scrollBehavior = remember {
            object : NestedScrollConnection {
                override fun onPreScroll(available: Offset, source: NestedScrollSource): Offset {
                    val delta = available.y
                    val newHeight = headerHeight.floatValue + delta
                    headerHeight.floatValue = newHeight.coerceIn(minHeightPx, headerHeightPx)
                    return Offset(0f, if (newHeight in minHeightPx..headerHeightPx) delta else 0f)
                }
            }
        }

        Column(
            Modifier
                .fillMaxWidth()
                .padding(innerPadding)
                .nestedScroll(scrollBehavior)
        )
        {
            Row(
                Modifier
                    .horizontalScroll(scroll)
                    .height(with(LocalDensity.current) { headerHeight.floatValue.toDp() })
                    .padding(horizontal = 16.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                val directories =
                    currentPath.replace(externalStoragePath, "Internal Storage").split("/")
                for (index in directories.indices) {

                    if (index != 0)
                        Icon(
                            Icons.AutoMirrored.Filled.KeyboardArrowRight,
                            contentDescription = "",
                            modifier = Modifier.fillMaxHeight()
                        )
                    Box(
                        contentAlignment = Alignment.Center,
                        modifier = Modifier
                            .fillMaxHeight()
                            .clickable(enabled = index != directories.size - 1, onClick = {
                                dataModel.setLastDirectory(
                                    directories.subList(0, index + 1).joinToString("/")
                                        .replace("Internal Storage", externalStoragePath)
                                )
                                query = ""
                                isSearching = false
                            })
                    ) {
                        Text(
                            directories[index],
                            fontStyle = FontStyle.Italic,
                            maxLines = 1
                        )
                    }
                }
            }
            LazyColumn(
                contentPadding = PaddingValues(8.dp),
                verticalArrangement = Arrangement.spacedBy(4.dp),
                modifier = Modifier
                    .fillMaxSize()
                    .background(
                        MaterialTheme.colorScheme.surfaceContainer.copy(
                            alpha = .15f,
                            red = .9f,
                            green = .93f,
                            blue = .95f
                        )
                    )
                    .clip(RoundedCornerShape(8.dp))
                    .border(1.dp, Color.LightGray, RoundedCornerShape(8.dp)),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                if (list.isEmpty()) {
                    item {
                        if (invalidPath) Text(
                            stringResource(R.string.selector_screen_invalid_path),
                            color = Color.Red
                        )
                        else Text(
                            if (File(currentPath).canRead()) stringResource(R.string.selector_empty) else stringResource(
                                R.string.selector_no_permission
                            )
                        )
                    }
                } else {
                    items(filtered.size) {
                        val file = filtered[it]
                        if (file is FileData.Folder) {
                            Box(modifier = fileModifier.clickable(true, onClick = {
                                dataModel.setLastDirectory("$currentPath/${file.name}")
                                query = ""
                                isSearching = false
                            })) {
                                FileButton(
                                    file,
                                    Modifier.padding(vertical = 8.dp)
                                )
                            }
                        } else {
                            if (!isDir) {
                                Box(fileModifier.clickable(true, onClick = {
                                    mainModel.init(
                                        PayloadType.LocalPayload("$currentPath/${file.name}")
                                    )
                                    appNavController.popBackStack()
                                })) {
                                    FileButton(
                                        file,
                                        modifier = Modifier.padding(vertical = 8.dp),
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }
        LaunchedEffect(currentPath) {
            scroll.animateScrollTo(scroll.maxValue)
            mainModel.setLastDirectory(currentPath)
        }

        BackHandler(canGoBack || query.isNotBlank() || isSearching, onBack = {
            if (query.isNotBlank() || isSearching) {
                query = ""
                isSearching = false
                return@BackHandler
            }
            dataModel.setLastDirectory(File(currentPath).parentFile?.absolutePath.toString())
        })
    }
}

@Composable
fun FileButton(
    file: FileData,
    modifier: Modifier
) {
    Row(
        modifier,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(
            when (file) {
                is FileData.File -> Icons.Default.FilePresent
                is FileData.Folder -> Icons.Default.Folder
            },
            contentDescription = null,
            modifier = Modifier.padding(horizontal = 4.dp),
            tint = LocalContentColor.current
        )
        Spacer(Modifier.width(5.dp))
        Text(
            file.name,
            style = MaterialTheme.typography.titleSmall,
            modifier = Modifier.padding(horizontal = 4.dp)
        )
    }
}
