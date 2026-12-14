package app.zfile.data.archive

import app.zfile.domain.model.ArchiveEntry
import app.zfile.domain.model.ArchiveFormat
import java.io.File

/**
 * Archive backend. One engine handles one format family.
 * Extract must never write outside [destination] (zip-slip check belongs in each engine).
 */
interface ArchiveEngine {
    val format: ArchiveFormat
    val supportsPassword: Boolean
    fun list(archive: File, password: String? = null): List<ArchiveEntry>
    fun extract(
        archive: File,
        destination: File,
        password: String? = null,
        onEntry: (ArchiveEntry) -> Unit = {},
    ): Int
}
