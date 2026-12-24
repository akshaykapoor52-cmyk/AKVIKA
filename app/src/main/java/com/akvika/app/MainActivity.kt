
package com.akvika.app

import android.os.Bundle
import android.content.Intent
import android.net.Uri
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.core.splashscreen.SplashScreen.Companion.installSplashScreen
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

private val Navy = Color(0xFF24164F)
private val Purple = Color(0xFF6941C6)
private val Background = Color(0xFFF7F7FC)

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        installSplashScreen()
        super.onCreate(savedInstanceState)
        setContent {
            AkvikaApp()
        }
    }
}

@Composable
fun AkvikaApp() {
    var darkMode by remember { mutableStateOf(false) }

    val colors = if (darkMode) {
        darkColorScheme(
            primary = Color(0xFFB69CFF),
            background = Color(0xFF151522),
            surface = Color(0xFF222233)
        )
    } else {
        lightColorScheme(
            primary = Purple,
            secondary = Color(0xFFFFA43A),
            background = Background,
            surface = Color.White
        )
    }

    MaterialTheme(colorScheme = colors) {
        Surface(
            modifier = Modifier.fillMaxSize(),
            color = MaterialTheme.colorScheme.background
        ) {
            ShoppingHome(
                darkMode = darkMode,
                onThemeChange = { darkMode = it }
            )
        }
    }
}

@Composable
fun ShoppingHome(
    darkMode: Boolean,
    onThemeChange: (Boolean) -> Unit
) {
    var searchText by remember { mutableStateOf("") }
    var selectedCategory by remember { mutableStateOf("All") }
    var selectedTab by remember { mutableIntStateOf(0) }
    var message by remember { mutableStateOf("") }
    var showRetailerSearch by remember { mutableStateOf(false) }
    val context = LocalContext.current

    val categories = listOf(
        "All", "Electronics", "Fashion", "Mobiles",
        "Home", "Beauty", "Appliances"
    )

    val retailerTargets = listOf(
        "Amazon" to "amazon.in",
        "Flipkart" to "flipkart.com",
        "Meesho" to "meesho.com",
        "Tata CLiQ" to "tatacliq.com",
        "Myntra" to "myntra.com",
        "AJIO" to "ajio.com",
        "Croma" to "croma.com",
        "Reliance Digital" to "reliancedigital.in",
        "Zepto" to "zepto.com",
        "Blinkit" to "blinkit.com",
        "JioMart" to "jiomart.com",
        "BigBasket" to "bigbasket.com"
    )

    Scaffold(
        containerColor = MaterialTheme.colorScheme.background,
        bottomBar = {
            NavigationBar {
                val tabs = listOf(
                    "Home", "Categories", "Compare", "Wishlist", "Profile"
                )

                val icons = listOf(
                    Icons.Default.Home,
                    Icons.Default.Menu,
                    Icons.Default.CompareArrows,
                    Icons.Default.FavoriteBorder,
                    Icons.Default.Person
                )

                tabs.forEachIndexed { index, tab ->
                    NavigationBarItem(
                        selected = selectedTab == index,
                        onClick = {
                            selectedTab = index
                            message = ""
                        },
                        icon = {
                            Icon(icons[index], contentDescription = tab)
                        },
                        label = {
                            Text(tab, fontSize = 10.sp)
                        }
                    )
                }
            }
        }
    ) { padding ->

        when (selectedTab) {

            1 -> Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(padding)
            ) {
                CategoriesScreen(
                    onCategorySelected = { category ->
                        selectedCategory = category
                        selectedTab = 0
                        message = "$category selected"
                    }
                )
            }

            2 -> Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(padding)
            ) {
                CompareScreen()
            }

            3 -> Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(padding)
            ) {
                WishlistScreen()
            }

            // Profile screen
            4 -> Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(padding)
            ) {
                ProfileScreen()
            }

            else -> Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(padding)
                    .verticalScroll(rememberScrollState())
                    .padding(bottom = 16.dp)
            ) {

                // Header
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 20.dp, vertical = 18.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column {
                        Text(
                            "AVENZA",
                            fontSize = 27.sp,
                            fontWeight = FontWeight.ExtraBold,
                            color = MaterialTheme.colorScheme.primary
                        )

                        Text(
                            "SHOP SMART. SHOP WITH TRUST.",
                            fontSize = 8.sp,
                            letterSpacing = 1.sp,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }

                    Row(verticalAlignment = Alignment.CenterVertically) {
                        IconButton(
                            onClick = {
                                onThemeChange(!darkMode)
                            }
                        ) {
                            Icon(
                                if (darkMode) Icons.Default.LightMode
                                else Icons.Default.DarkMode,
                                contentDescription = "Change theme"
                            )
                        }

                        IconButton(
                            onClick = {
                                message = "Your cart is coming soon"
                            }
                        ) {
                            Icon(
                                Icons.Default.ShoppingCart,
                                contentDescription = "Cart"
                            )
                        }
                    }
                }

                // Delivery location
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 20.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        Icons.Default.LocationOn,
                        contentDescription = null,
                        tint = Purple
                    )

                    Spacer(Modifier.width(6.dp))

                    Text(
                        "Delivering to India",
                        fontSize = 13.sp,
                        fontWeight = FontWeight.Medium
                    )

                    Spacer(Modifier.weight(1f))

                    Text(
                        "Change",
                        color = Purple,
                        fontSize = 12.sp,
                        modifier = Modifier.clickable {
                            message = "Delivery location selection coming soon"
                        }
                    )
                }

                Spacer(Modifier.height(18.dp))

                // Search
                OutlinedTextField(
                    value = searchText,
                    onValueChange = { searchText = it },
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 20.dp),
                    placeholder = {
                        Text("Search products, brands and stores...")
                    },
                    leadingIcon = {
                        Icon(Icons.Default.Search, contentDescription = null)
                    },
                    trailingIcon = {
                        IconButton(
                            onClick = {
                                if (searchText.isBlank()) {
                                    message = "Enter a product name to search."
                                } else {
                                    showRetailerSearch = true
                                }
                            }
                        ) {
                            Icon(
                                Icons.Default.Search,
                                contentDescription = "Search retailers"
                            )
                        }
                    },
                    singleLine = true,
                    shape = RoundedCornerShape(16.dp)
                )

                Spacer(Modifier.height(22.dp))

                // Hero banner
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 20.dp)
                        .background(
                            color = Navy,
                            shape = RoundedCornerShape(24.dp)
                        )
                        .padding(22.dp)
                ) {
                    Text(
                        "SMARTER SHOPPING STARTS HERE",
                        color = Color(0xFFC8C1FF),
                        fontSize = 10.sp,
                        letterSpacing = 1.sp
                    )

                    Spacer(Modifier.height(12.dp))

                    Text(
                        "Find the best.\nPay the right price.",
                        color = Color.White,
                        fontSize = 27.sp,
                        fontWeight = FontWeight.Bold,
                        lineHeight = 34.sp
                    )

                    Spacer(Modifier.height(10.dp))

                    Text(
                        "Discover products and compare deals across stores.",
                        color = Color(0xFFE1E0F2),
                        fontSize = 13.sp
                    )

                    Spacer(Modifier.height(18.dp))

                    Button(
                        onClick = {
                            if (searchText.isBlank()) {
                                message = "Enter a product name in the search box first."
                            } else {
                                showRetailerSearch = true
                            }
                        },
                        colors = ButtonDefaults.buttonColors(
                            containerColor = Color.White,
                            contentColor = Navy
                        )
                    ) {
                        Text(
                            "Explore products",
                            fontWeight = FontWeight.Bold
                        )

                        Spacer(Modifier.width(6.dp))

                        Icon(
                            Icons.Default.ArrowForward,
                            contentDescription = null
                        )
                    }
                }

                Spacer(Modifier.height(26.dp))

                // Categories
                SectionHeading("Shop by category", "View all")

                Row(
                    modifier = Modifier
                        .horizontalScroll(rememberScrollState())
                        .padding(horizontal = 20.dp),
                    horizontalArrangement = Arrangement.spacedBy(9.dp)
                ) {
                    categories.forEach { category ->
                        FilterChip(
                            selected = selectedCategory == category,
                            onClick = {
                                selectedCategory = category
                                message = "$category selected"
                            },
                            label = {
                                Text(category)
                            }
                        )
                    }
                }

                Spacer(Modifier.height(24.dp))

                // Comparison feature
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 20.dp)
                        .background(
                            MaterialTheme.colorScheme.surface,
                            RoundedCornerShape(20.dp)
                        )
                        .padding(18.dp)
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            Icons.Default.CompareArrows,
                            contentDescription = null,
                            tint = Purple
                        )

                        Spacer(Modifier.width(9.dp))

                        Text(
                            "Compare before you buy",
                            fontSize = 17.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }

                    Spacer(Modifier.height(8.dp))

                    Text(
                        "Compare the exact product and variant across retailers. " +
                            "See prices, ratings and offers together.",
                        fontSize = 12.sp,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        lineHeight = 19.sp
                    )

                    Spacer(Modifier.height(12.dp))

                    OutlinedButton(
                        onClick = {
                            selectedTab = 2
                            message = ""
                        },
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text("Start comparing")
                    }
                }

                Spacer(Modifier.height(24.dp))

                // Product discovery
                SectionHeading("Discover products", "Search")

                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 20.dp),
                    shape = RoundedCornerShape(18.dp)
                ) {
                    Column(Modifier.padding(18.dp)) {
                        Text(
                            "One search. Twelve stores.",
                            fontWeight = FontWeight.Bold,
                            fontSize = 17.sp
                        )
                        Spacer(Modifier.height(6.dp))
                        Text(
                            "Search retailer listings without displaying made-up prices. " +
                                "Verified live price comparison will be added when retailer feeds are connected.",
                            fontSize = 12.sp,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            lineHeight = 18.sp
                        )
                        Spacer(Modifier.height(12.dp))
                        Button(
                            onClick = {
                                if (searchText.isBlank()) {
                                    message = "Enter a product name in the search box first."
                                } else {
                                    showRetailerSearch = true
                                }
                            },
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text("Search across stores")
                        }
                    }
                }

                Spacer(Modifier.height(24.dp))

                // Retailers
                SectionHeading("Popular stores", "Explore")

                Row(
                    modifier = Modifier
                        .horizontalScroll(rememberScrollState())
                        .padding(horizontal = 20.dp),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    retailerTargets.forEach { target ->
                        val store = target.first
                        Card(
                            modifier = Modifier
                                .width(115.dp)
                                .clickable {
                                    if (searchText.isBlank()) {
                                        message = "Enter a product name first, then choose a store."
                                    } else {
                                        val url = "https://www.google.com/search?q=" +
                                            Uri.encode("site:${target.second} ${searchText.trim()}")
                                        context.startActivity(
                                            Intent(Intent.ACTION_VIEW, Uri.parse(url))
                                        )
                                    }
                                },
                            shape = RoundedCornerShape(15.dp)
                        ) {
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(16.dp),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    store,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 14.sp
                                )
                            }
                        }
                    }
                }

                Spacer(Modifier.height(18.dp))

                if (message.isNotEmpty()) {
                    Text(
                        message,
                        modifier = Modifier.padding(horizontal = 20.dp),
                        color = Purple,
                        fontSize = 12.sp
                    )
                }

                Spacer(Modifier.height(20.dp))

                Text(
                    "AVENZA  •  Shop Smart. Shop with Trust.",
                    modifier = Modifier.align(Alignment.CenterHorizontally),
                    fontSize = 11.sp,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
    }

    if (showRetailerSearch) {
        AlertDialog(
            onDismissRequest = { showRetailerSearch = false },
            title = {
                Text("Search ${searchText.trim()} on")
            },
            text = {
                Column(
                    modifier = Modifier
                        .heightIn(max = 420.dp)
                        .verticalScroll(rememberScrollState())
                ) {
                    Text(
                        "Choose a retailer. Results open externally and are not verified AVENZA prices.",
                        fontSize = 12.sp,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Spacer(Modifier.height(8.dp))

                    retailerTargets.forEach { target ->
                        TextButton(
                            onClick = {
                                val url = "https://www.google.com/search?q=" +
                                    Uri.encode("site:${target.second} ${searchText.trim()}")
                                context.startActivity(
                                    Intent(Intent.ACTION_VIEW, Uri.parse(url))
                                )
                                showRetailerSearch = false
                            },
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text(
                                target.first,
                                modifier = Modifier.fillMaxWidth()
                            )
                        }
                    }
                }
            },
            confirmButton = {
                TextButton(onClick = { showRetailerSearch = false }) {
                    Text("Close")
                }
            }
        )
    }
}

@Composable
fun SectionHeading(title: String, action: String) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 20.dp)
            .padding(bottom = 14.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            title,
            fontSize = 19.sp,
            fontWeight = FontWeight.Bold,
            modifier = Modifier.weight(1f)
        )

        Text(
            action,
            fontSize = 12.sp,
            color = Purple,
            modifier = Modifier.clickable { }
        )
    }
}

@Composable
fun ProductCard(
    name: String,
    price: String,
    emoji: String,
    onCompare: () -> Unit
) {
    Card(
        modifier = Modifier.width(165.dp),
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surface
        )
    ) {
        Column(modifier = Modifier.padding(12.dp)) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(110.dp)
                    .background(
                        Color(0xFFF0EEFF),
                        RoundedCornerShape(13.dp)
                    ),
                contentAlignment = Alignment.Center
            ) {
                Text(emoji, fontSize = 47.sp)
            }

            Spacer(Modifier.height(12.dp))

            Text(
                name,
                fontWeight = FontWeight.SemiBold,
                fontSize = 13.sp,
                maxLines = 1
            )

            Spacer(Modifier.height(4.dp))

            Text(
                price,
                color = Purple,
                fontSize = 17.sp,
                fontWeight = FontWeight.Bold
            )

            Spacer(Modifier.height(9.dp))

            OutlinedButton(
                onClick = onCompare,
                modifier = Modifier.fillMaxWidth(),
                contentPadding = PaddingValues(4.dp)
            ) {
                Icon(
                    Icons.Default.CompareArrows,
                    contentDescription = null,
                    modifier = Modifier.size(15.dp)
                )

                Spacer(Modifier.width(4.dp))

                Text("Compare", fontSize = 11.sp)
            }
        }
    }
}
