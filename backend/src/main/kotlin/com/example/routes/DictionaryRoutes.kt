package com.example.routes

import com.example.model.DictionaryArticle
import com.example.model.DictionaryArticleRequest
import com.example.model.DictionaryArticles
import com.example.model.DictionaryReference
import com.example.model.DictionaryReferenceRequest
import com.example.service.DictionaryService
import com.example.utils.toUUIDOrNull
import io.ktor.http.*
import io.ktor.server.request.*
import io.ktor.server.response.*
import io.ktor.server.routing.*
import java.util.*

fun Route.dictionaryRoutes(service: DictionaryService) {
    route("/dict") {
        get("/references"){
            call.respond(service.getAllReferences())
        }

        get("/references/{id}"){
            val id = call.parameters["id"]?.toUUIDOrNull()
            try {
                call.respond(service.getReferenceById(id))
            } catch (e: NoSuchElementException) {
                call.respond(HttpStatusCode.NotFound, e.message ?: "Reference not found")
            }
        }

        post("/references"){
            val refRequest = call.receive<DictionaryReferenceRequest>()
            val ref = DictionaryReference(
                id = UUID.randomUUID(),
                name = refRequest.name,
                abbreviation = refRequest.abbreviation,
                version = refRequest.version,
            )
            val id = service.addReference(ref)
            call.respond(HttpStatusCode.Created, id.toString())
        }

        put("/references/{id}") {
            val id = call.parameters["id"]?.toUUIDOrNull() ?: return@put
            val ref = call.receive<DictionaryReference>()
            if (service.updateReference(ref.copy(id = id))) {
                call.respond(HttpStatusCode.OK, "Reference updated")
            } else {
                call.respond(HttpStatusCode.NotModified)
            }
        }

        delete("/references/{id}") {
            val id = call.parameters["id"]?.toUUIDOrNull()
            if (service.deleteReference(id)) {
                call.respond(HttpStatusCode.OK, "Reference deleted")
            } else {
                call.respond(HttpStatusCode.NotFound)
            }
        }

        get("/articles") {
            call.respond(service.getAllArticles())
        }

        get("/articles/{id}") {
            val id = call.parameters["id"]?.toUUIDOrNull()
            try {
                call.respond(service.getArticleById(id))
            } catch (e: NoSuchElementException) {
                call.respond(HttpStatusCode.NotFound, e.message ?: "Article not found")
            }
        }

        post("/articles") {
            val articleRequest = call.receive<DictionaryArticleRequest>()
            val article = DictionaryArticle(
                id = UUID.randomUUID(),
                character = articleRequest.character,
                unicodeCode = articleRequest.unicodeCode,
                details = articleRequest.details,
                corpusExamples = articleRequest.corpusExamples,
                gallery = articleRequest.gallery,
            )
            val id = service.addArticle(article)
            call.respond(HttpStatusCode.Created, id.toString())
        }

        put("/articles/{id}") {
            val id = call.parameters["id"]?.toUUIDOrNull() ?: return@put
            val article = call.receive<DictionaryArticle>()
            if (service.updateArticle(article.copy(id = id))) {
                call.respond(HttpStatusCode.OK, "Article updated")
            } else {
                call.respond(HttpStatusCode.NotModified)
            }
        }

        delete("/articles/{id}") {
            val id = call.parameters["id"]?.toUUIDOrNull()
            if (service.deleteArticle(id)) {
                call.respond(HttpStatusCode.OK, "Article deleted")
            } else {
                call.respond(HttpStatusCode.NotFound)
            }
        }
    }
}