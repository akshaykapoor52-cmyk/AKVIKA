
package com.akvika.app

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.rememberScrollState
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

private val ProfilePurple = Color(0xFF6257D9)

@Composable
fun ProfileScreen() {

    var customerName by remember { mutableStateOf("AKVIKA Customer") }
    var email by remember { mutableStateOf("customer@example.com") }
    var selectedMessage by remember { mutableStateOf("") }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 20.dp)
    ) {

        Spacer(Modifier.height(25.dp))

        Text(
            "My Profile",
            fontSize = 26.sp,
            fontWeight = FontWeight.Bold
        )

        Spacer(Modifier.height(20.dp))

        // Customer profile card
        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(20.dp),
            colors = CardDefaults.cardColors(
                containerColor = MaterialTheme.colorScheme.surface
            )
        ) {
            Row(
                modifier = Modifier.padding(18.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {

                Box(
                    modifier = Modifier
                        .size(65.dp)
                        .background(
                            Color(0xFFECE9FF),
                            RoundedCornerShape(50.dp)
                        ),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        Icons.Default.Person,
                        contentDescription = null,
                        tint = ProfilePurple,
                        modifier = Modifier.size(37.dp)
                    )
                }

                Spacer(Modifier.width(14.dp))

                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        customerName,
                        fontSize = 17.sp,
                        fontWeight = FontWeight.Bold
                    )

                    Text(
                        email,
                        fontSize = 12.sp,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )

                    Spacer(Modifier.height(5.dp))

                    Text(
                        "Demo account",
                        fontSize = 10.sp,
                        color = ProfilePurple
                    )
                }

                IconButton(
                    onClick = {
                        selectedMessage = "Profile editing will be available soon."
                    }
                ) {
                    Icon(
                        Icons.Default.Edit,
                        contentDescription = "Edit profile"
                    )
                }
            }
        }

        Spacer(Modifier.height(25.dp))

        Text(
            "MY ACCOUNT",
            fontSize = 11.sp,
            fontWeight = FontWeight.Bold,
            color = ProfilePurple,
            letterSpacing = 1.sp
        )

        Spacer(Modifier.height(12.dp))

        ProfileMenuItem(
            icon = Icons.Default.ShoppingBag,
            title = "My Orders",
            subtitle = "Track, return and manage orders",
            onClick = {
                selectedMessage = "Order history is coming soon."
            }
        )

        ProfileMenuItem(
            icon = Icons.Default.LocationOn,
            title = "Saved Addresses",
            subtitle = "Manage your delivery addresses",
            onClick = {
                selectedMessage = "Address management is coming soon."
            }
        )

        ProfileMenuItem(
            icon = Icons.Default.CreditCard,
            title = "Payment Methods",
            subtitle = "Manage your payment options",
            onClick = {
                selectedMessage = "Payment management is coming soon."
            }
        )

        ProfileMenuItem(
            icon = Icons.Default.Favorite,
            title = "My Wishlist",
            subtitle = "View your saved products",
            onClick = {
                selectedMessage = "Open Wishlist from the bottom navigation."
            }
        )

        Spacer(Modifier.height(20.dp))

        Text(
            "PREFERENCES",
            fontSize = 11.sp,
            fontWeight = FontWeight.Bold,
            color = ProfilePurple,
            letterSpacing = 1.sp
        )

        Spacer(Modifier.height(12.dp))

        ProfileMenuItem(
            icon = Icons.Default.Notifications,
            title = "Notifications",
            subtitle = "Offers, updates and order alerts",
            onClick = {
                selectedMessage = "Notification settings are coming soon."
            }
        )

        ProfileMenuItem(
            icon = Icons.Default.Settings,
            title = "Settings",
            subtitle = "App preferences and account settings",
            onClick = {
                selectedMessage = "Settings are coming soon."
            }
        )

        Spacer(Modifier.height(20.dp))

        Text(
            "HELP & SUPPORT",
            fontSize = 11.sp,
            fontWeight = FontWeight.Bold,
            color = ProfilePurple,
            letterSpacing = 1.sp
        )

        Spacer(Modifier.height(12.dp))

        ProfileMenuItem(
            icon = Icons.Default.HeadsetMic,
            title = "Help Centre",
            subtitle = "Get assistance with your shopping",
            onClick = {
                selectedMessage = "Help Centre is coming soon."
            }
        )

        ProfileMenuItem(
            icon = Icons.Default.Info,
            title = "About AKVIKA",
            subtitle = "Shop Everything. Compare Anything.",
            onClick = {
                selectedMessage = "AKVIKA shopping platform."
            }
        )

        Spacer(Modifier.height(20.dp))

        OutlinedButton(
            onClick = {
                selectedMessage = "Logout will be available after account authentication is implemented."
            },
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(14.dp)
        ) {
            Icon(
                Icons.Default.Logout,
                contentDescription = null,
                tint = Color(0xFFE05252)
            )

            Spacer(Modifier.width(8.dp))

            Text(
                "Logout",
                color = Color(0xFFE05252)
            )
        }

        if (selectedMessage.isNotEmpty()) {
            Spacer(Modifier.height(15.dp))

            Text(
                selectedMessage,
                color = ProfilePurple,
                fontSize = 12.sp
            )
        }

        Spacer(Modifier.height(25.dp))

        Text(
            "AKVIKA • Version 1.0",
            modifier = Modifier.align(Alignment.CenterHorizontally),
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            fontSize = 11.sp
        )

        Spacer(Modifier.height(25.dp))
    }
}

@Composable
private fun ProfileMenuItem(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    title: String,
    subtitle: String,
    onClick: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
            .padding(vertical = 13.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {

        Box(
            modifier = Modifier
                .size(43.dp)
                .background(
                    Color(0xFFF0EEFF),
                    RoundedCornerShape(13.dp)
                ),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                icon,
                contentDescription = null,
                tint = ProfilePurple
            )
        }

        Spacer(Modifier.width(13.dp))

        Column(modifier = Modifier.weight(1f)) {
            Text(
                title,
                fontSize = 14.sp,
                fontWeight = FontWeight.SemiBold
            )

            Text(
                subtitle,
                fontSize = 11.sp,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }

        Icon(
            Icons.Default.ChevronRight,
            contentDescription = null,
            tint = MaterialTheme.colorScheme.onSurfaceVariant
        )
    }
}
