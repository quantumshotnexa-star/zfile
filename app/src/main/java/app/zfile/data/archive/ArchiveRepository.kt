package app.zfile.data.archive

import app.zfile.domain.model.ArchiveException
import app.zfile.domain.model.ArchiveFormat
import app.zfile.domain.model.ExtractResult
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.File

/**
 * Picks an engine for a format and runs the work off the main thread.
 * Formats without an engine report a clear message instead of failing silently.
 */
class ArchiveRepository(
    private val engines: List<ArchiveEngine> = listOf(ZipArchiveEngine()),
) {
    fun engineFor(format: ArchiveFormat?): ArchiveEngine? =
        engines.firstOrNull { it.format == format }

    suspend fun extract(
        archive: File,
        destination: File,
        password: String? = null,
        onEntry: (String) -> Unit = {},
    ): ExtractResult = withContext(Dispatchers.IO) {
        val format = ArchiveFormat.fromName(archive.name)
            ?: throw ArchiveException("Unknown archive: ${archive.name}")
        val engine = engineFor(format)
            ?: throw ArchiveException("${format.label} is not built yet.")
        val count = engine.extract(archive, destination, password) { entry ->
            onEntry(entry.name)
        }
        ExtractResult(count, destination.absolutePath)
    }
}
