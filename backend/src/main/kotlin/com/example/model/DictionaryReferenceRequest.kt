package com.example.model

import kotlinx.serialization.Serializable

@Serializable
data class DictionaryReferenceRequest(
    val name: String,
    val abbreviation: String,
    val version: String,
){
}