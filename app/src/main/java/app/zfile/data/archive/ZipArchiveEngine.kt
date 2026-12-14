package app.zfile.data.archive

import app.zfile.domain.model.ArchiveEntry
import app.zfile.domain.model.ArchiveException
import app.zfile.domain.model.ArchiveFormat
import java.io.File
import java.util.zip.ZipException
import java.util.zip.ZipFile
import java.util.zip.ZipInputStream

/**
 * ZIP engine on top of java.util.zip. Stored and deflated entries work.
 * Encrypted ZIP (ZipCrypto/AES) and exotic methods need the native backend.
 */
class ZipArchiveEngine : ArchiveEngine {

    override val format = ArchiveFormat.ZIP
    override val supportsPassword = false

    override fun list(archive: File, password: String?): List<ArchiveEntry> {
        if (!archive.isFile) throw ArchiveException("File not found: ${archive.name}")
        return try {
            ZipFile(archive).use { zip ->
                zip.entries().asSequence().map { entry ->
                    ArchiveEntry(
                        name = entry.name,
                        sizeBytes = if (entry.size < 0) 0 else entry.size,
                        isDirectory = entry.isDirectory,
                    )
                }.toList()
            }
        } catch (e: ZipException) {
            throw ArchiveException("This ZIP is encrypted or uses an unsupported method.", e)
        } catch (e: Exception) {
            throw ArchiveException("Cannot read ${archive.name}: ${e.message}", e)
        }
    }

    override fun extract(
        archive: File,
        destination: File,
        password: String?,
        onEntry: (ArchiveEntry) -> Unit,
    ): Int {
        if (!destination.exists() && !destination.mkdirs()) {
            throw ArchiveException("Cannot create ${destination.absolutePath}")
        }
        val root = destination.canonicalFile
        var count = 0
        try {
            ZipInputStream(archive.inputStream().buffered()).use { stream ->
                var entry = stream.nextEntry
                val buffer = ByteArray(DEFAULT_BUFFER_SIZE)
                while (entry != null) {
                    val target = File(root, entry.name)
                    // Zip-slip protection.
                    if (!target.canonicalPath.startsWith(root.path + File.separator)) {
                        throw ArchiveException("Unsafe path in archive: ${entry.name}")
                    }
                    if (entry.isDirectory) {
                        target.mkdirs()
                    } else {
                        target.parentFile?.mkdirs()
                        target.outputStream().buffered().use { out ->
                            var read = stream.read(buffer)
                            while (read > 0) {
                                out.write(buffer, 0, read)
                                read = stream.read(buffer)
                            }
                        }
                        count++
                    }
                    onEntry(ArchiveEntry(entry.name, entry.size.coerceAtLeast(0), entry.isDirectory))
                    stream.closeEntry()
                    entry = stream.nextEntry
                }
            }
        } catch (e: ZipException) {
            throw ArchiveException("This ZIP is encrypted. Password support is not built yet.", e)
        }
        return count
    }
}
