package com.balajiceramics.pricesearch.ui.details

import android.content.Intent
import androidx.compose.foundation.layout.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.ContentCopy
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.FavoriteBorder
import androidx.compose.material.icons.filled.Share
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.unit.dp
import com.balajiceramics.pricesearch.data.database.entities.ProductEntity
import com.balajiceramics.pricesearch.ui.home.formatCurrency

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ProductDetailsScreen(
    viewModel: ProductDetailsViewModel,
    onBackClick: () -> Unit
) {
    val product by viewModel.product.collectAsState()
    val isFavorite by viewModel.isFavorite.collectAsState()
    val context = LocalContext.current
    val clipboardManager = LocalClipboardManager.current

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Product Details") },
                navigationIcon = {
                    IconButton(onClick = onBackClick) {
                        Icon(Icons.Default.ArrowBack, contentDescription = "Back")
                    }
                },
                actions = {
                    IconButton(onClick = { viewModel.toggleFavorite() }) {
                        Icon(
                            if (isFavorite) Icons.Default.Favorite else Icons.Default.FavoriteBorder,
                            contentDescription = "Favorite",
                            tint = if (isFavorite) MaterialTheme.colorScheme.primary else LocalContentColor.current
                        )
                    }
                    product?.let { p ->
                        IconButton(onClick = {
                            clipboardManager.setText(AnnotatedString(p.itemCode))
                        }) {
                            Icon(Icons.Default.ContentCopy, contentDescription = "Copy Item Code")
                        }
                        IconButton(onClick = {
                            val shareIntent = Intent().apply {
                                action = Intent.ACTION_SEND
                                type = "text/plain"
                                putExtra(Intent.EXTRA_TEXT, getShareText(p))
                            }
                            context.startActivity(Intent.createChooser(shareIntent, "Share Product"))
                        }) {
                            Icon(Icons.Default.Share, contentDescription = "Share")
                        }
                    }
                }
            )
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .padding(innerPadding)
                .padding(16.dp)
                .fillMaxSize()
        ) {
            product?.let { p ->
                Text(
                    text = p.itemCode,
                    style = MaterialTheme.typography.headlineMedium,
                    color = MaterialTheme.colorScheme.primary
                )
                Spacer(modifier = Modifier.height(8.dp))
                Text(
                    text = p.description,
                    style = MaterialTheme.typography.titleLarge
                )
                Spacer(modifier = Modifier.height(24.dp))

                DetailItem(label = "Type", value = p.type ?: "-")
                DetailItem(label = "SDP", value = p.sdp?.let { formatCurrency(it) } ?: "-")
                DetailItem(label = "NRP", value = p.nrp?.let { formatCurrency(it) } ?: "-")
                DetailItem(label = "MRP", value = p.mrp?.let { formatCurrency(it) } ?: "-")
                
                if (p.brand != null) {
                    DetailItem(label = "Brand", value = p.brand)
                }
                if (p.category != null) {
                    DetailItem(label = "Category", value = p.category)
                }
            } ?: Box(
                modifier = Modifier.fillMaxSize(),
                contentAlignment = androidx.compose.ui.Alignment.Center
            ) {
                CircularProgressIndicator()
            }
        }
    }
}

@Composable
fun DetailItem(label: String, value: String) {
    Column(modifier = Modifier.padding(vertical = 8.dp)) {
        Text(
            text = label,
            style = MaterialTheme.typography.labelLarge,
            color = MaterialTheme.colorScheme.secondary
        )
        Text(
            text = value,
            style = MaterialTheme.typography.bodyLarge
        )
    }
}

fun getShareText(product: ProductEntity): String {
    return """
        ${product.itemCode}
        ${product.description}
        
        SDP: ${product.sdp?.let { formatCurrency(it) } ?: "-"}
        NRP: ${product.nrp?.let { formatCurrency(it) } ?: "-"}
        MRP: ${product.mrp?.let { formatCurrency(it) } ?: "-"}
    """.trimIndent()
}
