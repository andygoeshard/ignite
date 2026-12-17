package com.andyl.ignite.data.network

import java.io.File

/**
 * Resuelve una ruta relativa enviada por el peer dentro de [base].
 *
 * Rechaza rutas absolutas, segmentos vacíos, ".", "..", letras de unidad y
 * cualquier resultado que, canonicalizado, escape de [base]. Se usa para
 * uploads y para /upload/status.
 */
internal fun safeRelativePath(base: File, relative: String): File? = runCatching {
    val normalized = relative.replace('\\', '/').trim().trimStart('/')
    if (normalized.isEmpty()) return@runCatching null
    val segments = normalized.split('/')
    if (segments.any { it.isBlank() || it == "." || it == ".." || it.contains(':') }) {
        return@runCatching null
    }
    val baseCanonical = base.canonicalFile
    val target = File(baseCanonical, segments.joinToString(File.separator)).canonicalFile
    val basePrefix = baseCanonical.path + File.separator
    if (target.path != baseCanonical.path && !target.path.startsWith(basePrefix)) null else target
}.getOrNull()

/** Nombre de archivo simple (sin separadores ni rutas). */
internal fun safeFileName(base: File, name: String?): File? {
    val raw = name?.trim() ?: return null
    if (raw.isEmpty() || raw.contains('/') || raw.contains('\\') || raw.contains(':') ||
        raw == "." || raw == ".."
    ) {
        return null
    }
    return safeRelativePath(base, raw)
}
