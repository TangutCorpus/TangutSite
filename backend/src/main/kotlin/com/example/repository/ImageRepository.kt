package com.example.repository

import java.io.File
import java.nio.file.Files
import java.nio.file.StandardCopyOption
import java.util.UUID

class ImageRepository {
    private val uploadDir =
        File(System.getProperty("user.dir"), "uploads").apply { mkdirs() }

    fun store(extension: String, tempFile: File): UUID {

        val id = UUID.randomUUID()

        val target =
            File(uploadDir, "$id.$extension")

        Files.move(
            tempFile.toPath(),
            target.toPath(),
            StandardCopyOption.REPLACE_EXISTING
        )

        return id
    }

    fun get(id: UUID): File {

        return uploadDir
            .listFiles()
            ?.firstOrNull {
                it.nameWithoutExtension == id.toString()
            }
            ?: throw NoSuchElementException("Image not found")
    }
}