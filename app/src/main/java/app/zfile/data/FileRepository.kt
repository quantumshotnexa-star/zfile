package app.zfile.data

import app.zfile.domain.model.ArchiveFormat
import app.zfile.domain.model.FileItem
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.File

interface FileRepository {
    suspend fun list(path: String): List<FileItem>
    suspend fun createFolder(parentPath: String, name: String): FileItem
    suspend fun delete(items: List<FileItem>): Int
}

/**
 * Plain java.io implementation. It needs all-files access on Android 11 and higher,
 * because the app reads and writes paths outside its own sandbox.
 */
class FileSystemRepository : FileRepository {

    override suspend fun list(path: String): List<FileItem> = withContext(Dispatchers.IO) {
        val dir = File(path)
        val children = dir.listFiles() ?: emptyArray()
        children
            .map { file ->
                val isDir = file.isDirectory
                FileItem(
                    name = file.name,
                    path = file.absolutePath,
                    isDirectory = isDir,
                    sizeBytes = if (isDir) 0L else file.length(),
                    lastModified = file.lastModified(),
                    childCount = if (isDir) file.listFiles()?.size else null,
                    format = if (isDir) null else ArchiveFormat.fromName(file.name),
                )
            }
            .sortedWith(compareByDescending<FileItem> { it.isDirectory }.thenBy { it.name.lowercase() })
    }

    override suspend fun createFolder(parentPath: String, name: String): FileItem =
        withContext(Dispatchers.IO) {
            val target = File(parentPath, name)
            if (!target.mkdirs()) error("Cannot create folder: $name")
            FileItem(
                name = target.name,
                path = target.absolutePath,
                isDirectory = true,
                sizeBytes = 0L,
                lastModified = target.lastModified(),
                childCount = 0,
            )
        }

    override suspend fun delete(items: List<FileItem>): Int = withContext(Dispatchers.IO) {
        var removed = 0
        for (item in items) {
            if (File(item.path).deleteRecursively()) removed++
        }
        removed
    }

    companion object {
        /** First storage root we show. Scoped replacement for audio/image roots comes later. */
        fun rootPath(): String = android.os.Environment.getExternalStorageDirectory().absolutePath
    }
}
