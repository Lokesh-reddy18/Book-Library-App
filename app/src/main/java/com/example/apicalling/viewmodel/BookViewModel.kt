package com.example.apicalling.viewmodel

import androidx.compose.runtime.*
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.apicalling.model.Book
import com.example.apicalling.network.RetrofitInstance
import kotlinx.coroutines.launch

class BookViewModel : ViewModel() {
    var allBooks by mutableStateOf<List<Book>>(listOf())
    var showFavoritesOnly by mutableStateOf(false)

    init {
        fetchBooks()
    }

    private fun fetchBooks() {
        viewModelScope.launch {
            try {
                val response = RetrofitInstance.api.getBooks("android+development")
                allBooks = response.items?.map { item ->
                    Book(
                        id = item.id,
                        title = item.volumeInfo.title,
                        author = item.volumeInfo.authors?.firstOrNull() ?: "Unknown",
                        description = item.volumeInfo.description ?: "",
                        thumbnailUrl = item.volumeInfo.imageLinks?.thumbnail?.replace("http", "https") ?: ""
                    )
                } ?: listOf()
            } catch (e: Exception) {
                e.printStackTrace()
            }
        }
    }

    fun toggleFavorite(bookId: String) {
        allBooks = allBooks.map {
            if (it.id == bookId) it.copy(isFavorite = !it.isFavorite) else it
        }
    }
}