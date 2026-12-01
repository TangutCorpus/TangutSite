package com.example.service

import com.example.model.DictionaryArticle
import com.example.model.DictionaryReference
import com.example.model.DictionaryReferenceRequest
import com.example.repository.DictionaryRepository
import java.util.*

class DictionaryService(private val repository: DictionaryRepository) {
    fun getReferenceById(id: UUID?): DictionaryReference {
        require(id != null) { "ID cannot be null" }
        return repository.getReferenceById(id) ?: throw NoSuchElementException("Reference $id not found")
    }

    fun addReference(reference: DictionaryReference): UUID {
        require(reference.name.isNotBlank()) { "Name cannot be blank" }
        require(reference.abbreviation.isNotBlank()) { "Abbreviation cannot be blank" }
        require(reference.version.isNotBlank()) { "Version cannot be blank" }
        return repository.addReference(reference)
    }

    fun updateReference(reference: DictionaryReference): Boolean {
        return repository.updateReference(reference) != 0
    }

    fun deleteReference(id: UUID?): Boolean {
        require(id != null) { "ID cannot be null" }
        return repository.deleteReference(id) != 0
    }

    fun getAllReferences(): List<DictionaryReference> = repository.getAllReferences()

    fun getArticleById(id: UUID?): DictionaryArticle {
        require(id != null) { "ID cannot be empty" }
        return repository.getArticleById(id) ?: throw NoSuchElementException("Article $id not found")
    }

    fun addArticle(article: DictionaryArticle): UUID {
        require(article.character.isNotBlank()) { "Character symbol is required" }
        return repository.addArticle(article)
    }

    fun updateArticle(article: DictionaryArticle): Boolean {
        return repository.updateArticle(article) != 0
    }

    fun deleteArticle(id: UUID?): Boolean {
        require(id != null) { "ID cannot be empty" }
        return repository.deleteArticleById(id) != 0
    }

    fun getAllArticles(): List<DictionaryArticle> = repository.getAllArticles()

    fun searchArticles(query: String): List<DictionaryArticle> = repository.getArticlesByQuery(query)
}