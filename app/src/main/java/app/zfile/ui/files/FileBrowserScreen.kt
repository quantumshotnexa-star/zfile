package app.zfile.ui.files

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.VerticalDivider
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import app.zfile.data.FileSystemRepository
import app.zfile.domain.model.FileItem

@Composable
fun FileBrowserScreen(
    left: FileBrowserViewModel,
    right: FileBrowserViewModel,
) {
    val leftState by left.state.collectAsStateWithLifecycle()
    val rightState by right.state.collectAsStateWithLifecycle()
    val isWide = LocalConfiguration.current.screenWidthDp >= 840
    val snackbarHostState = remember { SnackbarHostState() }
    val rootPath = remember { FileSystemRepository.rootPath() }

    LaunchedEffect(leftState.notice, leftState.error) {
        val message = leftState.error ?: leftState.notice
        if (message != null) {
            snackbarHostState.showSnackbar(message)
            left.clearMessages()
        }
    }

    Scaffold(
        containerColor = MaterialTheme.colorScheme.background,
        snackbarHost = { SnackbarHost(snackbarHostState) },
        floatingActionButton = {
            FloatingActionButton(
                onClick = { left.showNewFolder(true) },
                containerColor = MaterialTheme.colorScheme.secondary,
                contentColor = MaterialTheme.colorScheme.onSecondary,
                shape = RoundedCornerShape(20.dp),
            ) {
                Icon(Icons.Filled.Add, contentDescription = "New folder")
            }
        },
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .padding(innerPadding)
                .fillMaxSize(),
        ) {
            val selectedCount = leftState.selected.size
            if (selectedCount > 0) {
                SelectionTopBar(
                    count = selectedCount,
                    canExtract = leftState.items.any {
                        it.path in leftState.selected && it.format != null
                    },
                    onClose = left::clearSelection,
                    onExtract = left::extractSelected,
                    onDelete = left::requestDelete,
                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                )
            } else {
                FilesTopBar(
                    title = "My Files",
                    subtitle = subtitleForFolder(leftState.items),
                    onMenu = left::home,
                    onRefresh = left::refresh,
                    onSelectAll = left::selectAll,
                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                )
            }

            val progress = leftState.progress
            if (progress != null) {
                Column(modifier = Modifier.fillMaxWidth()) {
                    Text(
                        text = progress,
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.padding(start = 24.dp, top = 8.dp),
                    )
                    LinearProgressIndicator(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 24.dp, vertical = 8.dp),
                    )
                }
            }

            if (isWide) {
                Row(modifier = Modifier.fillMaxSize()) {
                    BrowserPane(
                        state = leftState,
                        rootPath = rootPath,
                        modifier = Modifier.weight(1f).fillMaxHeight(),
                        onNavigate = left::open,
                        onOpen = left::open,
                        onToggle = left::toggle,
                        onFileClick = left::openFile,
                    )
                    VerticalDivider()
                    BrowserPane(
                        state = rightState,
                        rootPath = rootPath,
                        modifier = Modifier.weight(1f).fillMaxHeight(),
                        onNavigate = right::open,
                        onOpen = right::open,
                        onToggle = right::toggle,
                        onFileClick = right::openFile,
                    )
                }
            } else {
                BrowserPane(
                    state = leftState,
                    rootPath = rootPath,
                    modifier = Modifier.fillMaxSize(),
                    onNavigate = left::open,
                    onOpen = left::open,
                    onToggle = left::toggle,
                    onFileClick = left::openFile,
                )
            }
        }
    }

    if (leftState.confirmDelete) {
        AlertDialog(
            onDismissRequest = left::cancelDelete,
            title = { Text("Delete ${leftState.selected.size} item(s)?") },
            text = { Text("This removes the files from storage. It cannot be undone.") },
            confirmButton = {
                TextButton(onClick = left::confirmDelete) { Text("Delete") }
            },
            dismissButton = {
                TextButton(onClick = left::cancelDelete) { Text("Cancel") }
            },
        )
    }

    if (leftState.newFolderDialog) {
        var name by rememberSaveable { mutableStateOf("") }
        AlertDialog(
            onDismissRequest = { left.showNewFolder(false) },
            title = { Text("New folder") },
            text = {
                OutlinedTextField(
                    value = name,
                    onValueChange = { name = it },
                    label = { Text("Folder name") },
                    singleLine = true,
                )
            },
            confirmButton = {
                TextButton(onClick = { left.createFolder(name); name = "" }) { Text("Create") }
            },
            dismissButton = {
                TextButton(onClick = { left.showNewFolder(false); name = "" }) { Text("Cancel") }
            },
        )
    }
}

@Composable
private fun BrowserPane(
    state: BrowserState,
    rootPath: String,
    modifier: Modifier = Modifier,
    onNavigate: (String) -> Unit,
    onOpen: (String) -> Unit,
    onToggle: (FileItem) -> Unit,
    onFileClick: (FileItem) -> Unit,
) {
    Column(modifier = modifier) {
        BreadcrumbBar(
            path = state.path,
            rootPath = rootPath,
            onNavigate = onNavigate,
        )
        if (state.loading) {
            LinearProgressIndicator(modifier = Modifier.fillMaxWidth())
        }
        if (state.items.isEmpty() && !state.loading) {
            EmptyFolder()
        } else {
            LazyColumn(
                modifier = Modifier.fillMaxSize(),
                contentPadding = PaddingValues(horizontal = 12.dp, vertical = 4.dp),
                verticalArrangement = Arrangement.spacedBy(2.dp),
            ) {
                items(state.items, key = { it.path }) { item ->
                    FileRow(
                        item = item,
                        selected = item.path in state.selected,
                        onClick = {
                            when {
                                state.selected.isNotEmpty() -> onToggle(item)
                                item.isDirectory -> onOpen(item.path)
                                else -> onFileClick(item)
                            }
                        },
                        onLongClick = { onToggle(item) },
                    )
                }
            }
        }
    }
}

private fun subtitleForFolder(items: List<FileItem>): String {
    val folders = items.count { it.isDirectory }
    val files = items.size - folders
    return "$folders folders, $files files"
}
