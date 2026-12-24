package com.akvika.app

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.akvika.app.data.ApiClient
import com.akvika.app.data.FlipkartProduct
import kotlinx.coroutines.launch

@Composable
fun LiveProductSearch() {
    var query by remember { mutableStateOf("") }
    var products by remember { mutableStateOf<List<FlipkartProduct>>(emptyList()) }
    var loading by remember { mutableStateOf(false) }
    var message by remember { mutableStateOf("") }
    var searched by remember { mutableStateOf(false) }
    val scope = rememberCoroutineScope()

    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        OutlinedTextField(
            value = query,
            onValueChange = { query = it },
            modifier = Modifier.fillMaxWidth(),
            placeholder = { Text("Search exact product or model...") },
            leadingIcon = {
                Icon(Icons.Default.Search, contentDescription = null)
            },
            singleLine = true,
            shape = RoundedCornerShape(15.dp),
            enabled = !loading
        )

        Button(
            onClick = {
                scope.launch {
                    loading = true
                    searched = true
                    message = ""
                    products = emptyList()

                    try {
                        val response = ApiClient.api.searchProducts(
                            query = query.trim(),
                            limit = 10
                        )

                        if (response.isSuccessful) {
                            products = response.body()?.products.orEmpty()
                            if (products.isEmpty()) {
                                message = "No products found for this search."
                            }
                        } else {
                            message = when (response.code()) {
                                503 -> "Flipkart search is not configured yet. Affiliate API credentials are required."
                                502 -> "Flipkart could not complete the search. Please try again later."
                                else -> "Search failed (HTTP ${response.code()}). Please try again."
                            }
                        }
                    } catch (error: Exception) {
                        message = "Unable to connect to AVENZA. Check your internet connection and try again."
                    } finally {
                        loading = false
                    }
                }
            },
            modifier = Modifier.fillMaxWidth(),
            enabled = query.isNotBlank() && !loading
        ) {
            if (loading) {
                CircularProgressIndicator(
                    modifier = Modifier.size(18.dp),
                    strokeWidth = 2.dp
                )
                Spacer(Modifier.width(8.dp))
                Text("Searching...")
            } else {
                Icon(Icons.Default.Search, contentDescription = null)
                Spacer(Modifier.width(8.dp))
                Text("Search products")
            }
        }

        if (message.isNotBlank()) {
            Text(
                message,
                fontSize = 13.sp,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }

        products.forEach { product ->
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(14.dp)
            ) {
                Column(Modifier.padding(14.dp)) {
                    Text(
                        product.title ?: "Unknown product",
                        style = MaterialTheme.typography.titleSmall
                    )
                    product.brand?.let {
                        Text("Brand: $it", fontSize = 12.sp)
                    }
                    product.price?.let {
                        Text(
                            "${product.currency ?: "INR"} $it",
                            style = MaterialTheme.typography.titleMedium
                        )
                    }
                    Text(
                        "Retailer: ${product.retailer ?: "Flipkart"}",
                        fontSize = 12.sp
                    )
                    Text(
                        "Seller: ${product.seller ?: "Not provided"}",
                        fontSize = 12.sp
                    )
                    Text(
                        when (product.inStock) {
                            true -> "In stock"
                            false -> "Out of stock"
                            null -> "Stock status not provided"
                        },
                        fontSize = 12.sp
                    )
                }
            }
        }

        if (searched && products.isEmpty() && message.isBlank() && !loading) {
            Text("No results to display.", fontSize = 12.sp)
        }
    }
}
