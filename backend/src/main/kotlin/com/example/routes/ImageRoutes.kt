package com.example.routes

import com.example.service.ImageService
import io.ktor.http.*
import io.ktor.http.content.*
import io.ktor.server.plugins.*
import io.ktor.server.request.*
import io.ktor.server.response.*
import io.ktor.server.routing.*
import java.util.*

fun Route.imageRoutes(imageService: ImageService) {
    post("/image/upload") {
        val multipart = call.receiveMultipart(formFieldLimit = 50L * 1024 * 1024)
        val ids = mutableListOf<UUID>()

        multipart.forEachPart { part ->
            try {
                if (part is PartData.FileItem) {
                    ids += imageService.store(part)
                }
            } finally {
                part.dispose()
            }
        }
        if (ids.isEmpty()) {
            throw BadRequestException("No images uploaded")
        }
        call.respond(
            HttpStatusCode.Created, mapOf(
                "ids" to ids.map(UUID::toString)
            )
        )
    }

    get("/images/{id}") {
        val id = call.parameters["id"]?.let(UUID::fromString) ?: throw BadRequestException("Invalid UUID")
        val file = imageService.getImage(id)
        call.respondFile(file)
    }
}