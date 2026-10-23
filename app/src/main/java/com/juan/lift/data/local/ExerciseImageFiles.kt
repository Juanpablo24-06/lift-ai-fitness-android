package com.juan.lift.data.local

import java.io.File
import java.io.InputStream
import java.util.UUID
import kotlinx.coroutines.*

/** Owned image files stay in one private directory; native pickers only supply streams. */
class ExerciseImageFiles(private val directory: File) {
    fun createCameraFile(): File {
        check(directory.isDirectory || directory.mkdirs()) { "Cannot create exercise image directory" }
        return File(directory, "exercise_${UUID.randomUUID()}.jpg")
    }
    suspend fun importImage(openInput: () -> InputStream?): String? = withContext(Dispatchers.IO) {
        var target: File? = null
        try {
            check(directory.isDirectory || directory.mkdirs())
            val input = openInput() ?: return@withContext null
            input.use {
                target = File(directory, "exercise_${UUID.randomUUID()}.img")
                target!!.outputStream().use(it::copyTo)
            }
            currentCoroutineContext().ensureActive()
            target?.absolutePath
        } catch (cancelled: CancellationException) {
            target?.delete()
            throw cancelled
        } catch (_: Exception) {
            target?.delete()
            null
        }
    }
    fun deleteOwned(path: String): Boolean {
        if (path.isBlank()) return false
        return runCatching {
            val file = File(path).canonicalFile
            file.parentFile == directory.canonicalFile && file.isFile && file.delete()
        }.getOrDefault(false)
    }
}
