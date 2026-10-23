package com.juan.lift.data.local

import java.io.ByteArrayInputStream
import java.io.File
import java.io.InputStream
import java.nio.file.Files
import kotlinx.coroutines.runBlocking
import org.junit.Assert.*
import org.junit.Test

class ExerciseImageFilesTest {
    @Test fun importAndCameraPathsBelongToThePrivateDirectory() = runBlocking {
        val root = Files.createTempDirectory("lift-images-test").toFile()
        try {
            val directory = File(root, "exercise_images")
            val images = ExerciseImageFiles(directory)
            val camera = images.createCameraFile()
            assertEquals(directory, camera.parentFile)
            assertFalse(camera.exists())
            val path = images.importImage { ByteArrayInputStream(byteArrayOf(1, 2, 3)) }!!
            assertArrayEquals(byteArrayOf(1, 2, 3), File(path).readBytes())
            assertTrue(images.deleteOwned(path))
            assertFalse(File(path).exists())
            val outside = File(root, "keep.img").apply { writeText("keep") }
            assertFalse(images.deleteOwned(outside.absolutePath))
            assertTrue(outside.exists())
        } finally { root.deleteRecursively() }
    }
    @Test fun failedOrMissingStreamsDoNotLeavePartialImages() = runBlocking {
        val root = Files.createTempDirectory("lift-images-test").toFile()
        try {
            val images = ExerciseImageFiles(root)
            assertNull(images.importImage { null })
            assertNull(images.importImage { object : InputStream() { override fun read(): Int = error("read failed") } })
            assertTrue(root.listFiles().orEmpty().isEmpty())
        } finally { root.deleteRecursively() }
    }
}
