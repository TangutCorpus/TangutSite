package com.example.model

import kotlinx.serialization.Serializable

@Serializable
data class DictionaryArticleRequest(
    val character: String,
    val unicodeCode: String,
    val details: String,
    val corpusExamples: String,
    val gallery: String,
)