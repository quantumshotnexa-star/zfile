package app.zfile.data.archive

import app.zfile.domain.model.ArchiveEntry
import app.zfile.domain.model.ArchiveException
import app.zfile.domain.model.ArchiveFormat
import java.io.File

/**
 * Native backend placeholder. The library is loaded lazily, so the app works
 * without the NDK build. Add a real 7-Zip/RAR backend behind this class later.
 */
object NativeArchiveEngine {
    private val loaded: Boolean by lazy {
        runCatching { System.loadLibrary("zarchive_jni") }.isSuccess
    }

    fun isAvailable(): Boolean = loaded

    fun extract(archive: File, destination: File, password: String?): Int {
        if (!loaded) throw ArchiveException("Native archive engine is not built.")
        return nativeExtract(archive.absolutePath, destination.absolutePath, password)
    }

    fun list(archive: File, password: String?): List<ArchiveEntry> {
        if (!loaded) throw ArchiveException("Native archive engine is not built.")
        val count = nativeList(archive.absolutePath, password)
        if (count < 0) throw ArchiveException("Native listing failed ($count).")
        return emptyList()
    }

    private external fun nativeExtract(
        archivePath: String,
        destinationPath: String,
        password: String?,
    ): Int

    private external fun nativeList(archivePath: String, password: String?): Int

    /** Formats a future native backend must cover. */
    val plannedFormats: List<ArchiveFormat> = listOf(
        ArchiveFormat.SEVEN_ZIP,
        ArchiveFormat.RAR,
        ArchiveFormat.TAR,
        ArchiveFormat.GZIP,
        ArchiveFormat.BZIP2,
        ArchiveFormat.XZ,
        ArchiveFormat.ISO,
    )
}
