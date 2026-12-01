package com.example.model

import kotlinx.serialization.Contextual
import kotlinx.serialization.Serializable
import java.util.*

@Serializable
data class DictionaryArticle(
    @Contextual val id: UUID = UUID.randomUUID(),
    val character: String,
    val unicodeCode: String,
    val details: String,
    val corpusExamples: String,
    val gallery: String,
)