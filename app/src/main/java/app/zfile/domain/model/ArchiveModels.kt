package app.zfile.domain.model

/** Kind of archive container. The extensions are a heuristic, not a trustable check. */
enum class ArchiveFormat(val label: String, val extensions: Set<String>) {
    ZIP("ZIP", setOf("zip", "apk", "jar", "xapk", "apks", "epub")),
    SEVEN_ZIP("7Z", setOf("7z")),
    RAR("RAR", setOf("rar")),
    TAR("TAR", setOf("tar")),
    GZIP("GZIP", setOf("gz", "tgz")),
    BZIP2("BZIP2", setOf("bz2", "tbz2")),
    XZ("XZ", setOf("xz", "txz")),
    ISO("ISO", setOf("iso", "img")),
    ;

    companion object {
        /** Returns the format for [fileName], or null when the name has no known archive extension. */
        fun fromName(fileName: String): ArchiveFormat? {
            val lower = fileName.lowercase()
            val ext = lower.substringAfterLast('.', missingDelimiterValue = "")
            if (ext.isEmpty()) return null
            return entries.firstOrNull { ext in it.extensions }
        }
    }
}

/** How one file takes part in a split (multi-volume) archive set. */
enum class VolumeRole { NONE, FIRST, MIDDLE, LAST }

data class VolumeInfo(val role: VolumeRole, val baseName: String)

/**
 * Guesses the role of a file inside a split archive set.
 * Plan only: the real role is confirmed when the archive is opened.
 */
fun detectVolume(fileName: String): VolumeInfo {
    val lower = fileName.lowercase()

    val numeric = lower.substringAfterLast('.', "")
    if (numeric.length == 3 && numeric.all { it.isDigit() }) {
        val index = numeric.toInt()
        val role = if (index == 1) VolumeRole.FIRST else VolumeRole.MIDDLE
        return VolumeInfo(role, fileName.substringBeforeLast('.'))
    }

    val partIndex = Regex("""\.part\d+$""").find(lower)
    if (partIndex != null) {
        val digits = partIndex.value.filter { it.isDigit() }.toIntOrNull() ?: 1
        val role = if (digits == 1) VolumeRole.FIRST else VolumeRole.MIDDLE
        return VolumeInfo(role, fileName.substring(0, partIndex.range.first))
    }

    val volume = Regex("""\.(z|r)\d{2,}$""").find(lower)
    if (volume != null) {
        val digits = volume.value.filter { it.isDigit() }.toIntOrNull() ?: 0
        val role = if (digits == 0) VolumeRole.FIRST else VolumeRole.MIDDLE
        return VolumeInfo(role, fileName.substring(0, volume.range.first))
    }

    return VolumeInfo(VolumeRole.NONE, fileName.substringBeforeLast('.'))
}
