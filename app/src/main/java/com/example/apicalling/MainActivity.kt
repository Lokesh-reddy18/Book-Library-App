package com.example.apicalling

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.outlined.FavoriteBorder
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import coil.compose.AsyncImage
import com.example.apicalling.model.Book
import com.example.apicalling.viewmodel.BookViewModel

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            MaterialTheme {
                Surface(color = MaterialTheme.colorScheme.background) {
                    AppNavigation()
                }
            }
        }
    }
}

@Composable
fun AppNavigation() {
    val navController = rememberNavController()
    val bookViewModel: BookViewModel = viewModel()

    NavHost(navController = navController, startDestination = "home") {
        composable("home") {
            HomeScreen(
                viewModel = bookViewModel,
                onNavigateToDetails = { bookId -> navController.navigate("details/$bookId") }
            )
        }
        composable(
            route = "details/{bookId}",
            arguments = listOf(navArgument("bookId") { type = NavType.StringType })
        ) { backStackEntry ->
            val bookId = backStackEntry.arguments?.getString("bookId")
            DetailsScreen(bookId = bookId, viewModel = bookViewModel)
        }
    }
}

@Composable
fun HomeScreen(viewModel: BookViewModel, onNavigateToDetails: (String) -> Unit) {
    val displayList = if (viewModel.showFavoritesOnly) {
        viewModel.allBooks.filter { it.isFavorite }
    } else {
        viewModel.allBooks
    }

    Column(modifier = Modifier.fillMaxSize()) {
        Row(
            modifier = Modifier.padding(20.dp).fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Text("Show Favorites Only", style = MaterialTheme.typography.bodyLarge)
            Switch(
                checked = viewModel.showFavoritesOnly,
                onCheckedChange = { viewModel.showFavoritesOnly = it }
            )
        }

        LazyColumn(modifier = Modifier.fillMaxSize()) {
            if (!viewModel.showFavoritesOnly) {
                item {
                    Text("Featured", modifier = Modifier.padding(horizontal = 20.dp), style = MaterialTheme.typography.headlineSmall)
                    LazyRow(
                        contentPadding = PaddingValues(20.dp),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        items(viewModel.allBooks.take(5), key = { "feat_${it.id}" }) { book ->
                            FeaturedItem(book = book, onClick = { onNavigateToDetails(book.id) })
                        }
                    }
                }
            }

            item {
                Text("All Books", modifier = Modifier.padding(20.dp), style = MaterialTheme.typography.headlineSmall)
            }

            items(displayList, key = { it.id }) { book ->
                BookRow(
                    book = book,
                    onFavClick = { viewModel.toggleFavorite(book.id) },
                    onCardClick = { onNavigateToDetails(book.id) }
                )
            }
        }
    }
}

@Composable
fun BookRow(book: Book, onFavClick: () -> Unit, onCardClick: () -> Unit) {
    Card(
        modifier = Modifier.fillMaxWidth().padding(horizontal = 20.dp, vertical = 10.dp).clickable { onCardClick() }
    ) {
        Row(modifier = Modifier.padding(10.dp), verticalAlignment = Alignment.CenterVertically) {
            AsyncImage(
                model = book.thumbnailUrl,
                contentDescription = null,
                modifier = Modifier.size(60.dp),
                contentScale = ContentScale.Crop
            )
            Column(modifier = Modifier.weight(1f).padding(horizontal = 10.dp)) {
                Text(text = book.title, style = MaterialTheme.typography.titleMedium, maxLines = 1)
                Text(text = book.author, style = MaterialTheme.typography.bodySmall)
            }
            IconButton(onClick = onFavClick) {
                Icon(
                    imageVector = if (book.isFavorite) Icons.Filled.Favorite else Icons.Outlined.FavoriteBorder,
                    contentDescription = "Favorite",
                    tint = if (book.isFavorite) Color.Red else Color.Gray
                )
            }
        }
    }
}

@Composable
fun FeaturedItem(book: Book, onClick: () -> Unit) {
    Card(modifier = Modifier.width(120.dp).clickable { onClick() }) {
        Column {
            AsyncImage(
                model = book.thumbnailUrl,
                contentDescription = null,
                modifier = Modifier.height(150.dp).fillMaxWidth(),
                contentScale = ContentScale.Crop
            )
            Text(book.title, maxLines = 1, modifier = Modifier.padding(10.dp), style = MaterialTheme.typography.labelSmall)
        }
    }
}

@Composable
fun DetailsScreen(bookId: String?, viewModel: BookViewModel) {
    val book = viewModel.allBooks.find { it.id == bookId }

    Column(modifier = Modifier.fillMaxSize().padding(20.dp).verticalScroll(rememberScrollState())) {
        if (book != null) {
            Text(text = book.title, style = MaterialTheme.typography.headlineMedium, fontWeight = FontWeight.Bold)
            Text(text = "By ${book.author}", style = MaterialTheme.typography.titleMedium, color = Color.Gray)
            Spacer(modifier = Modifier.height(20.dp))
            AsyncImage(model = book.thumbnailUrl, contentDescription = null, modifier = Modifier.height(250.dp).fillMaxWidth())
            Spacer(modifier = Modifier.height(20.dp))
            Text(text = book.description, style = MaterialTheme.typography.bodyLarge)
        } else {
            Text("Book not found")
        }
    }
}