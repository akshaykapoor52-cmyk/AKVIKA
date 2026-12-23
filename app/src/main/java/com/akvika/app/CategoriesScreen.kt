
package com.akvika.app

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

data class ShopCategory(
    val name: String,
    val emoji: String,
    val description: String
)

@Composable
fun CategoriesScreen(
    onCategorySelected: (String) -> Unit
) {
    val categories = listOf(
        ShopCategory("Mobiles", "📱", "Smartphones and accessories"),
        ShopCategory("Electronics", "💻", "Laptops, TVs and gadgets"),
        ShopCategory("Fashion", "👕", "Clothing and everyday style"),
        ShopCategory("Footwear", "👟", "Shoes, sneakers and sandals"),
        ShopCategory("Home & Kitchen", "🏠", "Furniture and home essentials"),
        ShopCategory("Beauty", "💄", "Skincare and beauty products"),
        ShopCategory("Appliances", "🧊", "Home and kitchen appliances"),
        ShopCategory("Watches", "⌚", "Smart and classic watches"),
        ShopCategory("Gaming", "🎮", "Consoles and gaming accessories"),
        ShopCategory("Sports", "🏏", "Fitness and sports equipment"),
        ShopCategory("Books", "📚", "Books and learning"),
        ShopCategory("Grocery", "🛒", "Daily essentials")
    )

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .padding(horizontal = 20.dp)
    ) {
        Spacer(Modifier.height(24.dp))

        Text(
            text = "Explore categories",
            fontSize = 25.sp,
            fontWeight = FontWeight.Bold,
            color = MaterialTheme.colorScheme.onBackground
        )

        Spacer(Modifier.height(6.dp))

        Text(
            text = "Find what you need across shopping categories.",
            fontSize = 13.sp,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )

        Spacer(Modifier.height(20.dp))

        LazyVerticalGrid(
            columns = GridCells.Fixed(2),
            modifier = Modifier.fillMaxSize(),
            verticalArrangement = Arrangement.spacedBy(13.dp),
            horizontalArrangement = Arrangement.spacedBy(13.dp),
            contentPadding = PaddingValues(bottom = 24.dp)
        ) {
            items(categories) { category ->
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(155.dp)
                        .clickable {
                            onCategorySelected(category.name)
                        },
                    shape = RoundedCornerShape(18.dp),
                    colors = CardDefaults.cardColors(
                        containerColor = MaterialTheme.colorScheme.surface
                    ),
                    elevation = CardDefaults.cardElevation(
                        defaultElevation = 2.dp
                    )
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(15.dp),
                        verticalArrangement = Arrangement.SpaceBetween
                    ) {
                        Box(
                            modifier = Modifier
                                .size(49.dp)
                                .background(
                                    Color(0xFFF0EEFF),
                                    RoundedCornerShape(14.dp)
                                ),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = category.emoji,
                                fontSize = 27.sp
                            )
                        }

                        Column {
                            Text(
                                text = category.name,
                                fontSize = 15.sp,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.onSurface
                            )

                            Spacer(Modifier.height(3.dp))

                            Text(
                                text = category.description,
                                fontSize = 10.sp,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                lineHeight = 14.sp
                            )
                        }
                    }
                }
            }
        }
    }
}
