package com.t3s1fy.imagelist

import android.os.Bundle
import android.widget.ImageView
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.layout.asPaddingValues
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Clear
import androidx.compose.material.icons.filled.GridOn
import androidx.compose.material.icons.filled.List
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.compose.ui.viewinterop.AndroidView
import com.bumptech.glide.Glide

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            GalleryApp()
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun GalleryApp() {
    val gallery = remember { mutableStateListOf<Picture>().apply { addAll(generatePictures()) } }
    var searchText by remember { mutableStateOf("") }
    var isGrid by remember { mutableStateOf(false) }
    var showAddDialog by remember { mutableStateOf(false) }

    // фильтрация по автору без учета регистра
    val filteredGallery = remember(searchText, gallery) {
        if (searchText.isBlank()) gallery
        else gallery.filter { it.author.contains(searchText, ignoreCase = true) }
    }

    Scaffold(
        topBar = {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(WindowInsets.statusBars.asPaddingValues()) // 👈 автоматически отступает от выреза
                    .padding(8.dp)
            ) {
                TextField(
                    value = searchText,
                    onValueChange = { searchText = it },
                    label = { Text("Поиск по автору") },
                    modifier = Modifier.fillMaxWidth(),
                    singleLine = true
                )
            }
        },
        floatingActionButton = {
            Column(
                horizontalAlignment = Alignment.End,
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                FloatingActionButton(
                    onClick = { gallery.clear() },
                    containerColor = MaterialTheme.colorScheme.errorContainer
                ) {
                    Icon(Icons.Default.Clear, contentDescription = "Очистить всё")
                }

                FloatingActionButton(
                    onClick = { isGrid = !isGrid }
                ) {
                    Icon(
                        if (isGrid) Icons.Default.List else Icons.Default.GridOn,
                        contentDescription = "Переключить режим"
                    )
                }

                FloatingActionButton(
                    onClick = { showAddDialog = true }
                ) {
                    Icon(Icons.Default.Add, contentDescription = "Добавить")
                }
            }
        }
    ) { padding ->
        Box(modifier = Modifier.padding(padding)) {
            if (filteredGallery.isEmpty()) {
                Box(
                    modifier = Modifier.fillMaxSize(),
                    contentAlignment = Alignment.Center
                ) {
                    Text("Нет изображений")
                }
            } else if (isGrid) {
                LazyVerticalGrid(
                    columns = GridCells.Fixed(2),
                    contentPadding = PaddingValues(8.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    items(filteredGallery.size) { index ->
                        PictureCard(
                            picture = filteredGallery[index]
                        )
                    }
                }
            } else {
                LazyColumn(
                    contentPadding = PaddingValues(8.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    items(filteredGallery) { picture ->
                        PictureCard(picture)
                    }
                }
            }

            // диалог добавления новой картинки
            if (showAddDialog) {
                AddPictureDialog(
                    onAdd = { author, url ->
                        val newPic = Picture(
                            id = (1..1000).random(),
                            author = author.trim(),
                            url = url.trim()
                        )
                        val exists = gallery.any { it.url == newPic.url || it.id == newPic.id }
                        if (!exists) {
                            gallery.add(newPic)
                        }
                        showAddDialog = false
                    },
                    onDismiss = { showAddDialog = false }
                )
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AddPictureDialog(onAdd: (String, String) -> Unit, onDismiss: () -> Unit) {
    var author by remember { mutableStateOf("") }
    var url by remember { mutableStateOf("") }

    AlertDialog(
        onDismissRequest = onDismiss,
        confirmButton = {
            TextButton(
                onClick = {
                    if (author.isNotBlank() && url.isNotBlank()) {
                        onAdd(author, url)
                    }
                }
            ) {
                Text("Добавить")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Отмена")
            }
        },
        title = { Text("Добавить новое изображение") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                TextField(
                    value = author,
                    onValueChange = { author = it },
                    label = { Text("Автор") },
                    modifier = Modifier.fillMaxWidth(),
                    singleLine = true
                )
                TextField(
                    value = url,
                    onValueChange = { url = it },
                    label = { Text("URL изображения") },
                    modifier = Modifier.fillMaxWidth(),
                    singleLine = true
                )
            }
        }
    )
}


@Composable
fun PictureCard(picture: Picture) {
    val context = LocalContext.current

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .wrapContentHeight()
            .padding(4.dp),
        shape = RoundedCornerShape(12.dp)
    ) {
        Column {
            AndroidView(
                factory = { ctx ->
                    ImageView(ctx).apply {
                        layoutParams = android.view.ViewGroup.LayoutParams(
                            android.view.ViewGroup.LayoutParams.MATCH_PARENT,
                            400
                        )
                        scaleType = ImageView.ScaleType.CENTER_CROP
                    }
                },
                update = { imageView ->
                    Glide.with(context)
                        .load(picture.url)
                        .centerCrop()
                        .into(imageView)
                },
                modifier = Modifier.fillMaxWidth()
            )

            Text(
                text = "Автор: ${picture.author}",
                modifier = Modifier.padding(8.dp)
            )
        }
    }
}
