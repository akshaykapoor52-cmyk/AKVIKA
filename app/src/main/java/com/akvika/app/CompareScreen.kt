package com.akvika.app

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

private val ComparePurple = Color(0xFF6257D9)

private data class RetailerOffer(
    val retailer: String,
    val price: String,
    val delivery: String,
    val availability: String,
    val seller: String
)

private data class DealInsight(
    val title: String,
    val description: String,
    val icon: androidx.compose.ui.graphics.vector.ImageVector
)

@Composable
fun CompareScreen() {
    var searchText by remember { mutableStateOf("") }
    var selectedProduct by remember {
        mutableStateOf("Apple iPhone 16")
    }

    val offers = listOf(
        RetailerOffer(
            "Amazon",
            "₹69,900",
            "Free delivery",
            "Demo stock available",
            "Demo seller A"
        ),
        RetailerOffer(
            "Flipkart",
            "₹70,499",
            "Free delivery",
            "Demo stock available",
            "Demo seller B"
        ),
        RetailerOffer(
            "Croma",
            "₹71,900",
            "Delivery charge not verified",
            "Demo availability",
            "Demo seller C"
        )
    )

    val insights = listOf(
        DealInsight(
            "Best Overall Deal",
            "Combines availability, seller trust, ratings, protection information and total price.",
            Icons.Default.EmojiEvents
        ),
        DealInsight(
            "Cheapest Verified Seller",
            "Identifies the lowest total price among offers with explicitly verified seller status.",
            Icons.Default.Savings
        ),
        DealInsight(
            "Highest-Rated Seller",
            "Highlights sellers with valid ratings and recorded customer reviews.",
            Icons.Default.Star
        ),
        DealInsight(
            "Best Protection",
            "Highlights offers with both warranty and return-policy information.",
            Icons.Default.Shield
        )
    )

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 20.dp)
    ) {
        Spacer(Modifier.height(24.dp))

        Text(
            "Product comparison",
            fontSize = 25.sp,
            fontWeight = FontWeight.Bold
        )

        Spacer(Modifier.height(6.dp))

        Text(
            "Compare products carefully before you buy.",
            fontSize = 13.sp,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )

        Spacer(Modifier.height(20.dp))

        OutlinedTextField(
            value = searchText,
            onValueChange = { searchText = it },
            modifier = Modifier.fillMaxWidth(),
            placeholder = {
                Text("Search exact product or model...")
            },
            leadingIcon = {
                Icon(Icons.Default.Search, contentDescription = null)
            },
            singleLine = true,
            shape = RoundedCornerShape(15.dp)
        )

        Spacer(Modifier.height(18.dp))

        Text(
            "SELECTED DEMO PRODUCT",
            fontSize = 11.sp,
            letterSpacing = 1.sp,
            color = ComparePurple,
            fontWeight = FontWeight.Bold
        )

        Spacer(Modifier.height(8.dp))

        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(18.dp)
        ) {
            Column(Modifier.padding(16.dp)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Box(
                        modifier = Modifier
                            .size(65.dp)
                            .background(
                                Color(0xFFF0EEFF),
                                RoundedCornerShape(14.dp)
                            ),
                        contentAlignment = Alignment.Center
                    ) {
                        Text("📱", fontSize = 36.sp)
                    }

                    Spacer(Modifier.width(13.dp))

                    Column {
                        Text(
                            selectedProduct,
                            fontSize = 16.sp,
                            fontWeight = FontWeight.Bold
                        )

                        Text(
                            "128 GB • Black • Demo variant",
                            fontSize = 12.sp,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )

                        Text(
                            "Variant details are illustrative",
                            fontSize = 10.sp,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }

                Spacer(Modifier.height(14.dp))

                OutlinedButton(
                    onClick = {
                        selectedProduct =
                            if (selectedProduct == "Apple iPhone 16") {
                                "Samsung Galaxy S24"
                            } else {
                                "Apple iPhone 16"
                            }
                    },
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text("Switch demo product")
                }
            }
        }

        Spacer(Modifier.height(22.dp))

        Row(verticalAlignment = Alignment.CenterVertically) {
            Text(
                "Retailer offers",
                fontSize = 19.sp,
                fontWeight = FontWeight.Bold,
                modifier = Modifier.weight(1f)
            )

            Text(
                "3 demo offers",
                fontSize = 11.sp,
                color = ComparePurple
            )
        }

        Spacer(Modifier.height(12.dp))

        offers.forEach { offer ->
            RetailerOfferCard(offer)
            Spacer(Modifier.height(12.dp))
        }

        DealIntelligenceSection(insights)

        Spacer(Modifier.height(20.dp))

        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(16.dp)
        ) {
            Column(Modifier.padding(16.dp)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        Icons.Default.VerifiedUser,
                        contentDescription = null,
                        tint = ComparePurple
                    )

                    Spacer(Modifier.width(8.dp))

                    Text(
                        "AKVIKA comparison standards",
                        fontSize = 15.sp,
                        fontWeight = FontWeight.Bold
                    )
                }

                Spacer(Modifier.height(10.dp))

                ComparisonRule("Exact model and variant matching")
                ComparisonRule("Seller and retailer identification")
                ComparisonRule("Delivery charges shown separately")
                ComparisonRule("Availability and source verification")
                ComparisonRule("Last-updated timestamp for live offers")
            }
        }

        Spacer(Modifier.height(14.dp))

        Text(
            "DEMO DATA ONLY",
            color = Color(0xFFB66B00),
            fontSize = 11.sp,
            fontWeight = FontWeight.Bold
        )

        Spacer(Modifier.height(4.dp))

        Text(
            "These prices, sellers, recommendation categories and offers are illustrative examples. They are not live retailer prices or live recommendations and must not be used to make a purchase decision.",
            fontSize = 11.sp,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            lineHeight = 17.sp
        )

        Spacer(Modifier.height(24.dp))
    }
}

@Composable
private fun DealIntelligenceSection(insights: List<DealInsight>) {
    var expanded by remember { mutableStateOf(false) }

    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(19.dp),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surface
        )
    ) {
        Column(Modifier.padding(16.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(
                    Icons.Default.AutoAwesome,
                    contentDescription = null,
                    tint = ComparePurple,
                    modifier = Modifier.size(25.dp)
                )

                Spacer(Modifier.width(9.dp))

                Column(Modifier.weight(1f)) {
                    Text(
                        "AKVIKA Deal Intelligence",
                        fontSize = 17.sp,
                        fontWeight = FontWeight.Bold
                    )

                    Text(
                        "Understand why an offer stands out",
                        fontSize = 11.sp,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }

                Text(
                    "DEMO",
                    color = ComparePurple,
                    fontSize = 10.sp,
                    fontWeight = FontWeight.Bold
                )
            }

            Spacer(Modifier.height(12.dp))

            Text(
                "Four ways to evaluate a deal",
                fontSize = 13.sp,
                fontWeight = FontWeight.SemiBold
            )

            Spacer(Modifier.height(10.dp))

            insights.forEach { insight ->
                DealInsightRow(insight)
            }

            HorizontalDivider(
                modifier = Modifier.padding(vertical = 12.dp)
            )

            TextButton(
                onClick = { expanded = !expanded },
                modifier = Modifier.fillMaxWidth()
            ) {
                Text(
                    if (expanded) {
                        "Hide ranking explanation"
                    } else {
                        "How AKVIKA ranks offers"
                    }
                )

                Spacer(Modifier.width(5.dp))

                Icon(
                    if (expanded) Icons.Default.ExpandLess
                    else Icons.Default.ExpandMore,
                    contentDescription = null
                )
            }

            if (expanded) {
                Text(
                    "1. Check offer availability.\n" +
                        "2. Evaluate seller verification status.\n" +
                        "3. Consider valid seller ratings and reviews.\n" +
                        "4. Check warranty and return-policy information.\n" +
                        "5. Compare total price, including delivery.\n\n" +
                        "Only eligible, verified and fresh offers with a known total price enter the current recommendation ranking.",
                    fontSize = 12.sp,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    lineHeight = 19.sp
                )
            }
        }
    }
}

@Composable
private fun DealInsightRow(insight: DealInsight) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 8.dp),
        verticalAlignment = Alignment.Top
    ) {
        Box(
            modifier = Modifier
                .size(38.dp)
                .background(
                    Color(0xFF6257D9).copy(alpha = 0.10f),
                    RoundedCornerShape(11.dp)
                ),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                insight.icon,
                contentDescription = null,
                tint = ComparePurple,
                modifier = Modifier.size(20.dp)
            )
        }

        Spacer(Modifier.width(11.dp))

        Column {
            Text(
                insight.title,
                fontSize = 13.sp,
                fontWeight = FontWeight.Bold
            )

            Spacer(Modifier.height(3.dp))

            Text(
                insight.description,
                fontSize = 11.sp,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                lineHeight = 16.sp
            )
        }
    }
}

@Composable
private fun RetailerOfferCard(offer: RetailerOffer) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(17.dp),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surface
        )
    ) {
        Column(Modifier.padding(15.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(
                    offer.retailer,
                    fontSize = 16.sp,
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier.weight(1f)
                )

                Text(
                    offer.price,
                    fontSize = 18.sp,
                    fontWeight = FontWeight.ExtraBold,
                    color = ComparePurple
                )
            }

            HorizontalDivider(
                modifier = Modifier.padding(vertical = 11.dp)
            )

            OfferDetail("Seller", offer.seller)
            OfferDetail("Delivery", offer.delivery)
            OfferDetail("Availability", offer.availability)

            Spacer(Modifier.height(8.dp))

            Text(
                "Demo offer • Not verified",
                fontSize = 10.sp,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}

@Composable
private fun OfferDetail(label: String, value: String) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 3.dp),
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Text(
            label,
            fontSize = 12.sp,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )

        Text(
            value,
            fontSize = 12.sp,
            fontWeight = FontWeight.Medium
        )
    }
}

@Composable
private fun ComparisonRule(text: String) {
    Row(
        modifier = Modifier.padding(vertical = 5.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(
            Icons.Default.CheckCircle,
            contentDescription = null,
            tint = ComparePurple,
            modifier = Modifier.size(17.dp)
        )

        Spacer(Modifier.width(9.dp))

        Text(text, fontSize = 12.sp)
    }
}
