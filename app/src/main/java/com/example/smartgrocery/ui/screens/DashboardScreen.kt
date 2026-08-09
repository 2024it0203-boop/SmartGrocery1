package com.example.smartgrocery.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.smartgrocery.data.local.GroceryItem
import com.example.smartgrocery.data.local.Invoice
import com.example.smartgrocery.ui.components.StatCard
import com.example.smartgrocery.ui.components.StatusChip
import com.example.smartgrocery.ui.theme.*
import com.example.smartgrocery.ui.viewmodel.GroceryViewModel
import java.text.SimpleDateFormat
import java.util.*

@Composable
fun DashboardScreen(
    viewModel: GroceryViewModel,
    onNavigateToPos: () -> Unit,
    onNavigateToInventory: () -> Unit,
    onNavigateToCustomers: () -> Unit,
    onNavigateToReports: () -> Unit
) {
    val settings by viewModel.storeSettings.collectAsState()
    val allItems by viewModel.allItems.collectAsState()
    val lowStockItems by viewModel.lowStockItems.collectAsState()
    val recentInvoices by viewModel.recentInvoices.collectAsState()
    val totalSales by viewModel.totalSales.collectAsState()
    val allCustomers by viewModel.allCustomers.collectAsState()

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .background(BackgroundLight)
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        // Welcome Header Banner
        item {
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("dashboard_header_card"),
                shape = RoundedCornerShape(20.dp),
                colors = CardDefaults.cardColors(containerColor = GreenPrimary)
            ) {
                Column(
                    modifier = Modifier.padding(20.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column {
                            Text(
                                text = "Welcome to",
                                style = MaterialTheme.typography.bodyMedium,
                                color = Color.White.copy(alpha = 0.8f)
                            )
                            Text(
                                text = settings.storeName,
                                style = MaterialTheme.typography.headlineMedium,
                                fontWeight = FontWeight.Bold,
                                color = Color.White
                            )
                        }
                        Box(
                            modifier = Modifier
                                .size(44.dp)
                                .clip(CircleShape)
                                .background(Color.White.copy(alpha = 0.2f)),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Default.Storefront,
                                contentDescription = "Store",
                                tint = Color.White
                            )
                        }
                    }
                }
            }
        }

        // Stat Cards Grid (2x2)
        item {
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    StatCard(
                        title = "Total Sales",
                        value = "${settings.currencySymbol}%.2f".format(totalSales),
                        icon = Icons.Default.PointOfSale,
                        iconColor = GreenPrimary,
                        containerColor = GreenContainer,
                        modifier = Modifier.weight(1f),
                        testTag = "stat_total_sales"
                    )
                    StatCard(
                        title = "Invoices",
                        value = "${recentInvoices.size}",
                        icon = Icons.Default.ReceiptLong,
                        iconColor = SecondaryTeal,
                        containerColor = SecondaryContainer,
                        modifier = Modifier.weight(1f),
                        testTag = "stat_invoices"
                    )
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    StatCard(
                        title = "Total Products",
                        value = "${allItems.size}",
                        icon = Icons.Default.Inventory2,
                        iconColor = AccentGold,
                        containerColor = AccentGoldContainer,
                        modifier = Modifier.weight(1f),
                        testTag = "stat_total_products"
                    )
                    StatCard(
                        title = "Low Stock Alerts",
                        value = "${lowStockItems.size}",
                        icon = Icons.Default.Warning,
                        iconColor = LowStockWarning,
                        containerColor = LowStockContainer,
                        modifier = Modifier.weight(1f),
                        testTag = "stat_low_stock"
                    )
                }
            }
        }

        // Quick Actions Section
        item {
            Text(
                text = "Quick Actions",
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.Bold
            )
            Spacer(modifier = Modifier.height(8.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                QuickActionButton(
                    text = "New Sale / POS",
                    icon = Icons.Default.ShoppingCartCheckout,
                    containerColor = GreenPrimary,
                    contentColor = Color.White,
                    onClick = onNavigateToPos,
                    modifier = Modifier.weight(1f),
                    testTag = "quick_pos"
                )
                QuickActionButton(
                    text = "Manage Stock",
                    icon = Icons.Default.AddBox,
                    containerColor = GreenContainer,
                    contentColor = GreenOnContainer,
                    onClick = onNavigateToInventory,
                    modifier = Modifier.weight(1f),
                    testTag = "quick_inventory"
                )
            }
            Spacer(modifier = Modifier.height(8.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                QuickActionButton(
                    text = "Customers",
                    icon = Icons.Default.Group,
                    containerColor = SecondaryContainer,
                    contentColor = SecondaryTeal,
                    onClick = onNavigateToCustomers,
                    modifier = Modifier.weight(1f),
                    testTag = "quick_customers"
                )
                QuickActionButton(
                    text = "Reports",
                    icon = Icons.Default.BarChart,
                    containerColor = AccentGoldContainer,
                    contentColor = AccentGold,
                    onClick = onNavigateToReports,
                    modifier = Modifier.weight(1f),
                    testTag = "quick_reports"
                )
            }
        }

        // Low Stock Banner (if any)
        if (lowStockItems.isNotEmpty()) {
            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "Low Stock Warnings (${lowStockItems.size})",
                        style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.Bold,
                        color = LowStockWarning
                    )
                    TextButton(onClick = onNavigateToInventory) {
                        Text("View All")
                    }
                }

                Card(
                    modifier = Modifier.fillMaxWidth(),
                    colors = CardDefaults.cardColors(containerColor = LowStockContainer),
                    shape = RoundedCornerShape(16.dp)
                ) {
                    Column(modifier = Modifier.padding(12.dp)) {
                        lowStockItems.take(3).forEach { item ->
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(vertical = 6.dp),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Column {
                                    Text(item.name, fontWeight = FontWeight.Bold)
                                    Text(
                                        "Category: ${item.category}",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = TextSecondary
                                    )
                                }
                                StatusChip(
                                    text = "${item.stockQuantity} ${item.unit} left",
                                    containerColor = Color.White,
                                    contentColor = LowStockWarning
                                )
                            }
                        }
                    }
                }
            }
        }

        // Recent Invoices / Sales Section
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "Recent Transactions",
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.Bold
                )
                TextButton(onClick = onNavigateToReports) {
                    Text("History")
                }
            }

            if (recentInvoices.isEmpty()) {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(12.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(24.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Text("No transactions yet. Start a new sale!", color = TextSecondary)
                    }
                }
            } else {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    recentInvoices.take(5).forEach { invoice ->
                        InvoiceRowItem(invoice = invoice, currencySymbol = settings.currencySymbol)
                    }
                }
            }
        }
    }
}

@Composable
fun QuickActionButton(
    text: String,
    icon: ImageVector,
    containerColor: Color,
    contentColor: Color,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    testTag: String = ""
) {
    Button(
        onClick = onClick,
        modifier = modifier
            .height(56.dp)
            .testTag(testTag),
        shape = RoundedCornerShape(14.dp),
        colors = ButtonDefaults.buttonColors(
            containerColor = containerColor,
            contentColor = contentColor
        )
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.Center
        ) {
            Icon(imageVector = icon, contentDescription = text, modifier = Modifier.size(22.dp))
            Spacer(modifier = Modifier.width(8.dp))
            Text(text = text, fontWeight = FontWeight.Bold)
        }
    }
}

@Composable
fun InvoiceRowItem(
    invoice: Invoice,
    currencySymbol: String
) {
    val dateFormat = SimpleDateFormat("MMM dd, hh:mm a", Locale.getDefault())

    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(12.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White)
    ) {
        Row(
            modifier = Modifier
                .padding(14.dp)
                .fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Box(
                    modifier = Modifier
                        .size(40.dp)
                        .background(GreenContainer, CircleShape),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Default.Receipt,
                        contentDescription = "Invoice",
                        tint = GreenPrimary
                    )
                }
                Spacer(modifier = Modifier.width(12.dp))
                Column {
                    Text(
                        text = invoice.customerName,
                        fontWeight = FontWeight.Bold,
                        style = MaterialTheme.typography.bodyLarge
                    )
                    Text(
                        text = "#${invoice.invoiceNumber} • ${dateFormat.format(Date(invoice.timestamp))}",
                        style = MaterialTheme.typography.bodySmall,
                        color = TextSecondary
                    )
                }
            }
            Column(horizontalAlignment = Alignment.End) {
                Text(
                    text = "$currencySymbol%.2f".format(invoice.finalAmount),
                    fontWeight = FontWeight.Bold,
                    style = MaterialTheme.typography.titleMedium,
                    color = GreenPrimary
                )
                StatusChip(
                    text = invoice.paymentMethod,
                    containerColor = if (invoice.paymentMethod == "Credit") LowStockContainer else GreenContainer,
                    contentColor = if (invoice.paymentMethod == "Credit") LowStockWarning else GreenOnContainer
                )
            }
        }
    }
}
