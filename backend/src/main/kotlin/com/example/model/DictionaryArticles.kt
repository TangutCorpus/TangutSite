package com.example.model

import org.jetbrains.exposed.sql.Table

object DictionaryArticles : Table() {
    val id = uuid("id")
    val character = text("character")
    val unicodeCode = text("unicode_code")
    val details = text("details")
    val corpusExamples = text("corpus_examples")
    val gallery = text("gallery")
    override val primaryKey = PrimaryKey(id)
}