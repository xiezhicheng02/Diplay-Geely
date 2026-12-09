package com.shilapi.xcertplay.engine.hud
import java.io.File
import java.io.IOException
import java.nio.file.Files
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.fail
import org.junit.Assume.assumeTrue
import org.junit.Before
import org.junit.Test

class AmbientWorkerOwnerLockSymlinkTest {
    private fun tempDir() = Files.createTempDirectory("ambient-lock-symlink").toFile()

    /**
     * Windows without the "Create symbolic links" privilege (or developer mode) refuses
     * [Files.createSymbolicLink] with an [IOException]. These tests exercise a symlinked lock
     * path, so they only make sense where the platform can build one.
     */
    @Before fun requireSymlinkSupport() {
        val dir = tempDir()
        try {
            val target = File(dir, "target")
            Files.createSymbolicLink(File(dir, "probe").toPath(), target.toPath())
        } catch (_: IOException) {
            assumeTrue("this platform does not let a test create symbolic links", false)
        } catch (_: UnsupportedOperationException) {
            assumeTrue("this platform has no symbolic link support", false)
        } finally {
            dir.deleteRecursively()
        }
    }

    @Test fun aPlantedSymlinkIsRefusedAndItsTargetIsNotCreated() {
        val dir = tempDir()
        try {
            val victim = File(dir, "victim")
            val lock = File(dir, "lock")
            Files.createSymbolicLink(lock.toPath(), victim.toPath())
            try {
                AmbientWorkerOwnerLock.tryAcquire(lock)?.close()
                fail("a symlinked lock path must be refused")
            } catch (_: IOException) { }
            assertFalse("the worker created a file through the symlink", victim.exists())
        } finally { dir.deleteRecursively() }
    }

    @Test fun aSymlinkToAnExistingFileIsRefused() {
        val dir = tempDir()
        try {
            val victim = File(dir, "victim").apply { writeText("keep") }
            val lock = File(dir, "lock")
            Files.createSymbolicLink(lock.toPath(), victim.toPath())
            try {
                AmbientWorkerOwnerLock.tryAcquire(lock)?.close()
                fail("a symlinked lock path must be refused")
            } catch (_: IOException) { }
            assertEquals("keep", victim.readText())
        } finally { dir.deleteRecursively() }
    }

    @Test fun aRegularFileInsideASymlinkedDirectoryStillLocks() {
        val dir = tempDir()
        try {
            val real = File(dir, "real").apply { mkdir() }
            val linked = File(dir, "linked")
            Files.createSymbolicLink(linked.toPath(), real.toPath())
            AmbientWorkerOwnerLock.tryAcquire(File(linked, "lock")).also { assertNotNull(it) }?.close()
        } finally { dir.deleteRecursively() }
    }
}
