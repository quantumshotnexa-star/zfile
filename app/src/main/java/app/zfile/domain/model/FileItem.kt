package app.zfile.domain.model

/** One row in the file list. Paths are absolute file system paths. */
data class FileItem(
    val name: String,
    val path: String,
    val isDirectory: Boolean,
    val sizeBytes: Long,
    val lastModified: Long,
    val childCount: Int? = null,
    val format: ArchiveFormat? = null,
)

/** One member inside an archive. */
data class ArchiveEntry(
    val name: String,
    val sizeBytes: Long,
    val isDirectory: Boolean,
)

data class ExtractResult(val files: Int, val destinationPath: String)

class ArchiveException(message: String, cause: Throwable? = null) : Exception(message, cause)
