package com.example.ui

import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Clear
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.Kitchen
import androidx.compose.material.icons.filled.QrCodeScanner
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.ui.components.AddItemDialog
import com.example.ui.components.ExpiryRadarBanner
import com.example.ui.components.ItemDetailSheet
import com.example.ui.components.PantryItemCard
import com.example.ui.components.StorageFilterChips
import com.example.ui.engagement.ActiveSupporterBadge
import com.example.ui.engagement.DonationDialog
import com.example.ui.engagement.HomeDonationBanner
import com.example.ui.engagement.MilestoneCelebrationDialog
import com.example.ui.engagement.PostOperationSuccessCard

@Composable
fun PantryHomeScreen(
    viewModel: PantryViewModel,
    onNavigateToScanner: () -> Unit,
    onNavigateToRecipes: () -> Unit,
    modifier: Modifier = Modifier
) {
    val items by viewModel.filteredItems.collectAsState()
    val expiringItems by viewModel.expiringSoonItems.collectAsState()
    val lowStockItems by viewModel.lowStockItems.collectAsState()
    val searchQuery by viewModel.searchQuery.collectAsState()
    val selectedLocation by viewModel.selectedLocation.collectAsState()
    val selectedCategory by viewModel.selectedCategory.collectAsState()
    val showOnlyLowStock by viewModel.showOnlyLowStock.collectAsState()
    val selectedItemForDetail by viewModel.selectedItemForDetail.collectAsState()
    val postOperationSavedItem by viewModel.postOperationSavedItem.collectAsState()
    val celebrateMilestone by viewModel.celebrateMilestone.collectAsState()

    var showAddDialog by remember { mutableStateOf(false) }
    var showDonationDialog by remember { mutableStateOf(false) }
    var isSupporter by remember { mutableStateOf(viewModel.engagementManager.isSupporter()) }
    var showDonationBanner by remember { mutableStateOf(viewModel.engagementManager.shouldShowDonationBanner()) }
    val focusManager = LocalFocusManager.current

    BoxWithConstraints(modifier = modifier.fillMaxSize()) {
        val isWideScreen = maxWidth >= 600.dp
        val isAnyFilterActive = selectedLocation != null || selectedCategory != null || searchQuery.isNotBlank() || showOnlyLowStock

        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 16.dp)
                .testTag("pantry_home_screen")
        ) {
            Spacer(modifier = Modifier.height(12.dp))

            // Adaptive App Header
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier.padding(end = 8.dp)
                    ) {
                        Text(
                            text = stringResource(R.string.app_name),
                            style = MaterialTheme.typography.headlineMedium,
                            fontWeight = FontWeight.Black,
                            color = MaterialTheme.colorScheme.primary,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Surface(
                            color = MaterialTheme.colorScheme.primaryContainer,
                            shape = RoundedCornerShape(8.dp)
                        ) {
                            Text(
                                text = stringResource(R.string.smart_pantry_badge),
                                fontSize = 10.sp,
                                fontWeight = FontWeight.ExtraBold,
                                color = MaterialTheme.colorScheme.onPrimaryContainer,
                                modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp),
                                maxLines = 1
                            )
                        }
                    }
                    Text(
                        text = stringResource(R.string.sister_app_subtitle),
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }

                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    if (isSupporter) {
                        ActiveSupporterBadge()
                    }
                    IconButton(
                        onClick = { showDonationDialog = true },
                        modifier = Modifier
                            .size(38.dp)
                            .testTag("action_support_dev")
                    ) {
                        Icon(
                            imageVector = Icons.Default.Favorite,
                            contentDescription = stringResource(R.string.donation_dialog_title),
                            tint = if (isSupporter) androidx.compose.ui.graphics.Color(0xFFD97706) else MaterialTheme.colorScheme.primary,
                            modifier = Modifier.size(20.dp)
                        )
                    }
                    OutlinedButton(
                        onClick = { showAddDialog = true },
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier.testTag("quick_add_button")
                    ) {
                        Icon(imageVector = Icons.Default.Add, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.width(4.dp))
                        Text(
                            text = stringResource(R.string.quick_add),
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Bold,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            // Search Bar at top of pantry inventory view
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("pantry_search_bar")
            ) {
                OutlinedTextField(
                    value = searchQuery,
                    onValueChange = { viewModel.setSearchQuery(it) },
                    placeholder = {
                        Text(
                            text = stringResource(R.string.search_hint),
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    },
                    leadingIcon = {
                        Icon(imageVector = Icons.Default.Search, contentDescription = null)
                    },
                    trailingIcon = {
                        if (searchQuery.isNotEmpty()) {
                            IconButton(
                                onClick = {
                                    viewModel.setSearchQuery("")
                                    focusManager.clearFocus()
                                },
                                modifier = Modifier.testTag("clear_search_button")
                            ) {
                                Icon(
                                    imageVector = Icons.Default.Clear,
                                    contentDescription = stringResource(R.string.cd_clear_search)
                                )
                            }
                        }
                    },
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(
                        imeAction = ImeAction.Search
                    ),
                    keyboardActions = KeyboardActions(
                        onSearch = { focusManager.clearFocus() }
                    ),
                    shape = RoundedCornerShape(14.dp),
                    colors = OutlinedTextFieldDefaults.colors(
                        unfocusedBorderColor = MaterialTheme.colorScheme.surfaceVariant,
                        focusedBorderColor = MaterialTheme.colorScheme.primary
                    ),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("search_bar")
                )
            }

            Spacer(modifier = Modifier.height(8.dp))

            // Storage Location & Low Stock Filter Chips (Scrollable horizontally)
            com.example.ui.components.StorageFilterChips(
                selectedLocation = selectedLocation,
                onLocationSelected = { viewModel.setSelectedLocation(it) },
                showOnlyLowStock = showOnlyLowStock,
                lowStockCount = lowStockItems.size,
                onLowStockToggled = { viewModel.setShowOnlyLowStock(!showOnlyLowStock) },
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState())
            )

            Spacer(modifier = Modifier.height(6.dp))

            // Food Category / Type Filter Chips (e.g., Dairy, Produce, Grains)
            com.example.ui.components.CategoryFilterChips(
                selectedCategory = selectedCategory,
                onCategorySelected = { viewModel.setSelectedCategory(it) },
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState())
            )

            Spacer(modifier = Modifier.height(10.dp))

            // Expiry Radar Alert Banner (Shown when items <= 3 days)
            if (expiringItems.isNotEmpty()) {
                ExpiryRadarBanner(
                    expiringItems = expiringItems,
                    onFindRecipesClicked = onNavigateToRecipes
                )
                Spacer(modifier = Modifier.height(10.dp))
            }

            // Post-Operation Success Card (Value Realization Moment, e.g. after item consumed / saved)
            postOperationSavedItem?.let { savedName ->
                PostOperationSuccessCard(
                    itemName = savedName,
                    onTipDevClick = {
                        viewModel.dismissPostOperationSuccess()
                        showDonationDialog = true
                    },
                    onDismissClick = {
                        viewModel.dismissPostOperationSuccess()
                    }
                )
                Spacer(modifier = Modifier.height(10.dp))
            }

            // Home Screen Compact Donation Banner (Smart engagement: 3+ operations, 3+ launches, 2+ days)
            if (showDonationBanner && !isSupporter) {
                HomeDonationBanner(
                    onSupportClick = { showDonationDialog = true },
                    onDismissClick = {
                        viewModel.engagementManager.onDismissDonationBanner()
                        showDonationBanner = false
                    }
                )
                Spacer(modifier = Modifier.height(10.dp))
            }

            // Pantry Items List / Adaptive Grid
            if (items.isEmpty()) {
                Box(
                    contentAlignment = Alignment.Center,
                    modifier = Modifier
                        .fillMaxWidth()
                        .weight(1f)
                ) {
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        modifier = Modifier.padding(24.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Default.Kitchen,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.primary.copy(alpha = 0.5f),
                            modifier = Modifier.size(64.dp)
                        )
                        Spacer(modifier = Modifier.height(12.dp))
                        Text(
                            text = if (isAnyFilterActive) {
                                if (searchQuery.isNotBlank()) {
                                    stringResource(R.string.empty_search_results, searchQuery)
                                } else {
                                    stringResource(R.string.empty_filter_title)
                                }
                            } else {
                                stringResource(R.string.empty_pantry_title)
                            },
                            fontWeight = FontWeight.Bold,
                            fontSize = 18.sp,
                            color = MaterialTheme.colorScheme.onSurface,
                            textAlign = androidx.compose.ui.text.style.TextAlign.Center
                        )
                        Spacer(modifier = Modifier.height(6.dp))
                        Text(
                            text = if (isAnyFilterActive) {
                                stringResource(R.string.empty_filter_body)
                            } else {
                                stringResource(R.string.empty_pantry_body)
                            },
                            fontSize = 13.sp,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            textAlign = androidx.compose.ui.text.style.TextAlign.Center,
                            modifier = Modifier.padding(horizontal = 16.dp)
                        )
                        Spacer(modifier = Modifier.height(16.dp))
                        if (isAnyFilterActive) {
                            Button(
                                onClick = { viewModel.clearFilters() },
                                colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.primary),
                                shape = RoundedCornerShape(12.dp),
                                modifier = Modifier.testTag("clear_filters_button")
                            ) {
                                Icon(imageVector = Icons.Default.Clear, contentDescription = null, modifier = Modifier.size(16.dp))
                                Spacer(modifier = Modifier.width(6.dp))
                                Text(stringResource(R.string.clear_filters))
                            }
                        } else {
                            Button(
                                onClick = onNavigateToScanner,
                                colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.primary),
                                shape = RoundedCornerShape(12.dp)
                            ) {
                                Icon(imageVector = Icons.Default.QrCodeScanner, contentDescription = null)
                                Spacer(modifier = Modifier.width(8.dp))
                                Text(stringResource(R.string.empty_pantry_scan_btn))
                            }
                        }
                    }
                }
            } else if (isWideScreen) {
                // Adaptive Grid on tablets, foldables, and wide screens (1 to N columns based on width)
                LazyVerticalGrid(
                    columns = GridCells.Adaptive(minSize = 300.dp),
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp),
                    modifier = Modifier.weight(1f)
                ) {
                    items(items, key = { it.id }) { item ->
                        PantryItemCard(
                            item = item,
                            onItemClick = { viewModel.selectItemForDetail(item) },
                            onConsumeClick = { viewModel.markConsumed(item) },
                            onDeleteClick = { viewModel.deleteItem(item) }
                        )
                    }
                }
            } else {
                // Single column vertical list on compact phone screens
                LazyColumn(
                    verticalArrangement = Arrangement.spacedBy(10.dp),
                    modifier = Modifier.weight(1f)
                ) {
                    items(items, key = { it.id }) { item ->
                        PantryItemCard(
                            item = item,
                            onItemClick = { viewModel.selectItemForDetail(item) },
                            onConsumeClick = { viewModel.markConsumed(item) },
                            onDeleteClick = { viewModel.deleteItem(item) }
                        )
                    }
                    item {
                        Spacer(modifier = Modifier.height(16.dp))
                    }
                }
            }
        }
    }

    // Item Detail Bottom Sheet
    selectedItemForDetail?.let { item ->
        ItemDetailSheet(
            item = item,
            onDismiss = { viewModel.selectItemForDetail(null) },
            onConsume = { viewModel.markConsumed(item) },
            onWaste = { viewModel.markWasted(item) },
            onDelete = { viewModel.deleteItem(item) },
            onFindRecipes = {
                viewModel.selectItemForDetail(null)
                onNavigateToRecipes()
            }
        )
    }

    // Add Item Dialog
    if (showAddDialog) {
        AddItemDialog(
            onDismiss = { showAddDialog = false },
            onSave = { newItem ->
                viewModel.savePantryItem(newItem)
                showAddDialog = false
            }
        )
    }

    // Milestone Celebration Dialog
    celebrateMilestone?.let { milestoneCount ->
        MilestoneCelebrationDialog(
            milestoneCount = milestoneCount,
            onSupportClick = {
                viewModel.dismissMilestoneCelebration()
                viewModel.engagementManager.onMilestoneCelebrated(milestoneCount)
                showDonationDialog = true
            },
            onDismissClick = {
                viewModel.dismissMilestoneCelebration()
                viewModel.engagementManager.onMilestoneCelebrated(milestoneCount)
            }
        )
    }

    // Multi-method Donation Dialog
    if (showDonationDialog) {
        DonationDialog(
            engagementManager = viewModel.engagementManager,
            onDismiss = { showDonationDialog = false },
            onDonated = {
                isSupporter = true
                showDonationBanner = false
            }
        )
    }
}
