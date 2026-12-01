package com.example.service

import com.example.repository.ImageRepository
import io.ktor.http.content.*
import io.ktor.server.plugins.*
import io.ktor.utils.io.jvm.javaio.*
import java.io.File
import java.util.*
import javax.imageio.ImageIO

class ImageService(private val imageRepository: ImageRepository) {
    private val supportedFormats = setOf("jpg", "jpeg", "png")
    private val maxBytes = 50L * 1024 * 1024

    fun store(file: PartData.FileItem): UUID {
        val fileName = file.originalFileName ?: throw BadRequestException("File name is null")
        val extension = fileName.substringAfterLast('.', "").lowercase()
        val contentType = file.contentType?.contentSubtype?.lowercase()
        if (extension !in supportedFormats || contentType !in supportedFormats) {
            throw BadRequestException(
                "Unsupported file type '$contentType' / '$extension'"
            )
        }
        val tempFile = kotlin.io.path.createTempFile("upload-", ".$extension").toFile()

        try {
            copyWithLimit(
                input = file.provider().toInputStream(), outputFile = tempFile, maxBytes = maxBytes
            )
            if (!isImage(tempFile)) {
                throw BadRequestException("File is not a valid image")
            }
            return imageRepository.store(extension, tempFile)
        } finally {
            tempFile.delete()
        }
    }

    fun getImage(id: UUID): File {
        return imageRepository.get(id)
    }

    private fun isImage(file: File): Boolean {
        return runCatching {
            ImageIO.createImageInputStream(file).use { stream ->
                stream != null && ImageIO.getImageReaders(stream).hasNext()
            }
        }.getOrDefault(false)
    }

    private fun copyWithLimit(input: java.io.InputStream, outputFile: File, maxBytes: Long) {
        input.use { inputStream ->
            outputFile.outputStream().use { output ->
                val buffer = ByteArray(DEFAULT_BUFFER_SIZE)
                var total = 0L
                while (true) {
                    val read = inputStream.read(buffer)
                    if (read == -1) {
                        break
                    }
                    total += read
                    if (total > maxBytes) {
                        throw BadRequestException(
                            "File exceeds ${maxBytes / (1024 * 1024)} MB"
                        )
                    }
                    output.write(buffer, 0, read)
                }
            }
        }
    }
}