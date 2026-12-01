package com.example.model

import kotlinx.serialization.Contextual
import kotlinx.serialization.Serializable
import java.util.UUID

@Serializable
data class DictionaryReference(
    @Contextual val id: UUID,
    val name: String,
    val abbreviation: String,
    val version: String,
)