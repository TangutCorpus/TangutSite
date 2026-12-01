package com.example.model

import org.jetbrains.exposed.sql.Table

object DictionaryReferences: Table() {
    val id = uuid("id")
    val name = text("name")
    val abbreviation = text("abbreviation")
    val version = text("version")
    override val primaryKey = PrimaryKey(id)
}