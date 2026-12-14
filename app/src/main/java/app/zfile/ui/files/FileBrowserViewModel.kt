package app.zfile.ui.files

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import app.zfile.data.FileRepository
import app.zfile.data.FileSystemRepository
import app.zfile.data.archive.ArchiveRepository
import app.zfile.domain.model.FileItem
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import java.io.File

data class BrowserState(
    val path: String = FileSystemRepository.rootPath(),
    val items: List<FileItem> = emptyList(),
    val selected: Set<String> = emptySet(),
    val loading: Boolean = false,
    val error: String? = null,
    val notice: String? = null,
    val progress: String? = null,
    val confirmDelete: Boolean = false,
    val newFolderDialog: Boolean = false,
)

class FileBrowserViewModel(
    private val files: FileRepository = FileSystemRepository(),
    private val archives: ArchiveRepository = ArchiveRepository(),
) : ViewModel() {

    private val _state = MutableStateFlow(BrowserState())
    val state: StateFlow<BrowserState> = _state.asStateFlow()

    private var loadJob: Job? = null

    init {
        load(_state.value.path)
    }

    fun open(path: String) = load(path)

    fun refresh() = load(_state.value.path)

    fun up() {
        val parent = File(_state.value.path).parent ?: return
        load(parent)
    }

    fun home() = load(FileSystemRepository.rootPath())

    private fun load(path: String) {
        loadJob?.cancel()
        loadJob = viewModelScope.launch {
            _state.update { it.copy(loading = true, error = null, path = path, selected = emptySet()) }
            val result = runCatching { files.list(path) }
            _state.update { current ->
                result.fold(
                    onSuccess = { current.copy(items = it, loading = false) },
                    onFailure = {
                        current.copy(
                            items = emptyList(),
                            loading = false,
                            error = it.message ?: "Cannot open this folder.",
                        )
                    },
                )
            }
        }
    }

    fun toggle(item: FileItem) {
        _state.update { current ->
            val next = current.selected.toMutableSet()
            if (!next.add(item.path)) next.remove(item.path)
            current.copy(selected = next)
        }
    }

    fun clearSelection() = _state.update { it.copy(selected = emptySet()) }

    fun selectAll() = _state.update { it.copy(selected = it.items.map { item -> item.path }.toSet()) }

    /** Archives get selected so the extract action is one tap away. */
    fun openFile(item: FileItem) {
        if (item.format != null) {
            _state.update {
                it.copy(selected = setOf(item.path), notice = "Tap Extract to unpack ${item.name}.")
            }
        } else {
            _state.update { it.copy(notice = "No viewer for ${item.name} yet.") }
        }
    }

    fun showNewFolder(show: Boolean) = _state.update { it.copy(newFolderDialog = show) }

    fun createFolder(name: String) {
        val target = name.trim()
        if (target.isEmpty()) return
        viewModelScope.launch {
            val result = runCatching { files.createFolder(_state.value.path, target) }
            _state.update {
                it.copy(
                    newFolderDialog = false,
                    notice = result.exceptionOrNull()?.message ?: "Folder created: $target",
                )
            }
            if (result.isSuccess) load(_state.value.path)
        }
    }

    fun requestDelete() = _state.update { it.copy(confirmDelete = true) }

    fun cancelDelete() = _state.update { it.copy(confirmDelete = false) }

    fun confirmDelete() {
        val targets = _state.value.items.filter { it.path in _state.value.selected }
        if (targets.isEmpty()) return
        viewModelScope.launch {
            _state.update { it.copy(confirmDelete = false, loading = true) }
            val result = runCatching { files.delete(targets) }
            _state.update {
                it.copy(
                    loading = false,
                    selected = emptySet(),
                    notice = result.fold(
                        onSuccess = { count -> "Deleted $count item(s)" },
                        onFailure = { error -> error.message ?: "Delete failed" },
                    ),
                )
            }
            load(_state.value.path)
        }
    }

    /** Extracts the first selected archive into a sibling folder. */
    fun extractSelected() {
        val archive = _state.value.items.firstOrNull {
            it.path in _state.value.selected && it.format != null
        }
        if (archive == null) {
            _state.update { it.copy(notice = "Select an archive file first.") }
            return
        }
        val engine = archives.engineFor(archive.format)
        if (engine == null) {
            _state.update { it.copy(notice = "${archive.format?.label} needs the native engine.") }
            return
        }
        viewModelScope.launch {
            _state.update { it.copy(progress = "Extracting ${archive.name}…") }
            val source = File(archive.path)
            val destination = File(source.parentFile, source.name.substringBeforeLast('.'))
            val result = runCatching {
                archives.extract(source, destination) { entry ->
                    _state.update { it.copy(progress = "Writing $entry") }
                }
            }
            _state.update {
                it.copy(
                    progress = null,
                    selected = emptySet(),
                    notice = result.fold(
                        onSuccess = { done -> "Extracted ${done.files} file(s)" },
                        onFailure = { error -> error.message ?: "Extraction failed" },
                    ),
                )
            }
            if (result.isSuccess) load(_state.value.path)
        }
    }

    fun clearMessages() = _state.update { it.copy(error = null, notice = null) }

    companion object {
        val Factory: ViewModelProvider.Factory = object : ViewModelProvider.Factory {
            @Suppress("UNCHECKED_CAST")
            override fun <T : ViewModel> create(modelClass: Class<T>): T =
                FileBrowserViewModel() as T
        }
    }
}
