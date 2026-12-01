package com.example.repository

import com.example.model.DictionaryArticle
import com.example.model.DictionaryArticles
import com.example.model.DictionaryReference
import com.example.model.DictionaryReferences
import com.example.utils.BaseRSQLVisitor
import com.example.utils.CustomIlikeOp
import com.example.utils.isRsql
import cz.jirutka.rsql.parser.RSQLParser
import cz.jirutka.rsql.parser.ast.ComparisonNode
import org.jetbrains.exposed.sql.*
import org.jetbrains.exposed.sql.SqlExpressionBuilder.eq
import org.jetbrains.exposed.sql.transactions.transaction
import java.util.*

class DictionaryRepository(private val db: Database) {
    init {
        transaction(db) {
            SchemaUtils.create(DictionaryArticles)
            SchemaUtils.create(DictionaryReferences)
        }
    }

    fun getReferenceById(id: UUID): DictionaryReference? = transaction(db) {
        DictionaryReferences.selectAll().where { DictionaryArticles.id eq id }.map(::toRefence).singleOrNull()
    }

    fun updateReference(dictionaryReference: DictionaryReference) = transaction(db) {
        DictionaryReferences.update({ DictionaryArticles.id eq dictionaryReference.id }) {
            it[id] = dictionaryReference.id
            it[name] = dictionaryReference.name
            it[abbreviation] = dictionaryReference.abbreviation
            it[version] = dictionaryReference.version
        }
    }

    fun deleteReference(id: UUID) = transaction(db) {
        DictionaryReferences.deleteWhere { DictionaryReferences.id eq id }
    }

    fun addReference(dictionaryReference: DictionaryReference) = transaction(db) {
        DictionaryReferences.insert {
            it[id] = dictionaryReference.id
            it[name] = dictionaryReference.name
            it[abbreviation] = dictionaryReference.abbreviation
            it[version] = dictionaryReference.version
        } get DictionaryReferences.id
    }

    fun getAllReferences(): List<DictionaryReference> = transaction(db) {
        DictionaryReferences.selectAll().map(::toRefence)
    }

    fun getArticleById(id: UUID): DictionaryArticle? = transaction(db) {
        DictionaryArticles
            .selectAll()
            .where { DictionaryArticles.id eq id }
            .map(::toDictionaryArticle)
            .singleOrNull()
    }

    fun getArticlesByQuery(query: String): List<DictionaryArticle> = transaction(db) {
        val expression = if (query.isRsql()) {
            RSQLParser().parse(query).accept(DictionaryRSQLVisitor())
        } else {
            buildGlobalDictionarySearch(query)
        }
        DictionaryArticles.selectAll().where { expression }.map(::toDictionaryArticle)
    }

    private fun buildGlobalDictionarySearch(query: String): Op<Boolean> {
        val p = "%$query%"
        return listOf<Op<Boolean>>(
            CustomIlikeOp(DictionaryArticles.character, stringParam(p)),
            CustomIlikeOp(DictionaryArticles.details, stringParam(p)),
            CustomIlikeOp(DictionaryArticles.corpusExamples, stringParam(p)),
            CustomIlikeOp(DictionaryArticles.gallery, stringParam(p))
        ).reduce { acc, op -> acc or op }
    }

    fun addArticle(article: DictionaryArticle) = transaction(db) {
        DictionaryArticles.insert {
            it[id] = article.id
            it[character] = article.character
            it[unicodeCode] = article.unicodeCode
            it[details] = article.details
            it[corpusExamples] = article.corpusExamples
            it[gallery] = article.gallery
        } get DictionaryArticles.id
    }

    fun updateArticle(article: DictionaryArticle) = transaction(db) {
        DictionaryArticles.update({ DictionaryArticles.id eq article.id }) {
            it[character] = article.character
            it[unicodeCode] = article.unicodeCode
            it[details] = article.details
            it[corpusExamples] = article.corpusExamples
            it[gallery] = article.gallery
        }
    }

    fun deleteArticleById(id: UUID) = transaction(db) {
        DictionaryArticles.deleteWhere {
            DictionaryArticles.id eq id
        }
    }

    fun getAllArticles(): List<DictionaryArticle> = transaction(db) {
        DictionaryArticles
            .selectAll()
            .map(::toDictionaryArticle)
    }
}

private fun toDictionaryArticle(row: ResultRow) = DictionaryArticle(
    id = row[DictionaryArticles.id],
    character = row[DictionaryArticles.character],
    unicodeCode = row[DictionaryArticles.unicodeCode],
    details = row[DictionaryArticles.details],
    corpusExamples = row[DictionaryArticles.corpusExamples],
    gallery = row[DictionaryArticles.gallery]
)

private fun toRefence(row: ResultRow) = DictionaryReference(
    id = row[DictionaryReferences.id],
    name = row[DictionaryReferences.name],
    abbreviation = row[DictionaryReferences.abbreviation],
    version = row[DictionaryReferences.version],
)


private class DictionaryRSQLVisitor : BaseRSQLVisitor() {

    override fun visit(node: ComparisonNode): Op<Boolean> {
        val selector = node.selector
        val arg = node.arguments[0]
        return when (selector) {
            "id" ->
                applyUUIDComparison(
                    DictionaryArticles.id,
                    node.operator,
                    arg
                )

            "character" ->
                applyTextComparison(
                    DictionaryArticles.character,
                    node.operator,
                    arg
                )

            "details" ->
                applyTextComparison(
                    DictionaryArticles.details,
                    node.operator,
                    arg
                )

            "corpusExamples" ->
                applyTextComparison(
                    DictionaryArticles.corpusExamples,
                    node.operator,
                    arg
                )

            "gallery" ->
                applyTextComparison(
                    DictionaryArticles.gallery,
                    node.operator,
                    arg
                )

            else ->
                throw IllegalArgumentException("Unknown field: $selector")
        }
    }
}