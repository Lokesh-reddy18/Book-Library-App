package com.example.apicalling.model

data class Book(
    val id: String,
    val title: String,
    val author: String,
    val description: String,
    val thumbnailUrl: String,
    var isFavorite: Boolean = false
)