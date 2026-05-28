package com.example.ui

import androidx.compose.animation.*
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.GridItemSpan
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material.icons.outlined.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.data.CandyItem
import com.example.viewmodel.CandyViewModel
import kotlin.math.absoluteValue

// Professional Liverpool Pink and associated Bento Colors
val LiverpoolPink = Color(0xFFE10098)
val LiverpoolSoftPink = Color(0xFFFEF7F8) // Cozy light pink backplate
val LiverpoolSoftAccentPink = Color(0xFFFFF0F6) // Soft pastel alert/button
val LiverpoolDarkGrey = Color(0xFF1D1B1C)
val LiverpoolLightBg = Color(0xFFFEF7F8)

val BadgeBulkColor = Color(0xFF7B1FA2)
val BadgePieceColor = Color(0xFF00796B)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DulcerialpDashboard(viewModel: CandyViewModel) {
    val candies by viewModel.filteredCandies.collectAsStateWithLifecycle()
    val searchQuery by viewModel.searchQuery.collectAsStateWithLifecycle()
    val selectedTypeFilter by viewModel.selectedTypeFilter.collectAsStateWithLifecycle()

    val totalCount by viewModel.totalCount.collectAsStateWithLifecycle()
    val bulkCount by viewModel.bulkCount.collectAsStateWithLifecycle()
    val pieceCount by viewModel.pieceCount.collectAsStateWithLifecycle()

    val scannedProduct by viewModel.scannedProduct.collectAsStateWithLifecycle()
    val scanMessage by viewModel.scanMessage.collectAsStateWithLifecycle()

    var showAddDialog by remember { mutableStateOf(false) }
    var showEditDialog by remember { mutableStateOf(false) }
    var itemToEdit by remember { mutableStateOf<CandyItem?>(null) }
    var showDeleteConfirmDialog by remember { mutableStateOf(false) }
    var itemToDelete by remember { mutableStateOf<CandyItem?>(null) }

    var showDetailsDialog by remember { mutableStateOf(false) }
    var itemToView by remember { mutableStateOf<CandyItem?>(null) }

    var showScannerDialog by remember { mutableStateOf(false) }

    val focusManager = LocalFocusManager.current

    Scaffold(
        modifier = Modifier
            .fillMaxSize()
            .testTag("main_scaffold"),
        containerColor = LiverpoolLightBg,
        topBar = {
            Column {
                // Bento Header custom styled block
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(bottomStart = 32.dp, bottomEnd = 32.dp))
                        .background(
                            brush = Brush.verticalGradient(
                                colors = listOf(LiverpoolPink, Color(0xFFC2185B))
                            )
                        )
                        .padding(horizontal = 16.dp, vertical = 20.dp)
                        .statusBarsPadding()
                ) {
                    Column(horizontalAlignment = Alignment.Start) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Column {
                                Text(
                                    text = "SUCURSAL TLAXCALA",
                                    color = Color.White.copy(alpha = 0.8f),
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.Black,
                                    letterSpacing = 1.5.sp
                                )
                                Text(
                                    text = "Dulcería Liverpool",
                                    color = Color.White,
                                    fontSize = 24.sp,
                                    fontWeight = FontWeight.ExtraBold,
                                    letterSpacing = (-0.5).sp
                                )
                            }
                            
                            // Visual storefront logo holder
                            Box(
                                modifier = Modifier
                                    .size(46.dp)
                                    .background(Color.White.copy(alpha = 0.2f), CircleShape)
                                    .border(1.dp, Color.White.copy(alpha = 0.3f), CircleShape),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = Icons.Default.Storefront,
                                    contentDescription = "Liverpool Storefront",
                                    tint = Color.White,
                                    modifier = Modifier.size(22.dp)
                                )
                            }
                        }

                        Spacer(modifier = Modifier.height(14.dp))

                        // Search Bar embedded directly inside header
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(52.dp)
                                .clip(RoundedCornerShape(16.dp))
                                .background(Color.White)
                                .padding(horizontal = 12.dp),
                            contentAlignment = Alignment.CenterStart
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Icon(
                                    imageVector = Icons.Default.Search,
                                    contentDescription = "Search Icon",
                                    tint = LiverpoolPink,
                                    modifier = Modifier.size(20.dp)
                                )
                                Spacer(modifier = Modifier.width(8.dp))
                                Box(modifier = Modifier.weight(1f)) {
                                    if (searchQuery.isEmpty()) {
                                        Text(
                                            text = "Ingresa SKU o nombre...",
                                            color = Color.Gray.copy(alpha = 0.8f),
                                            fontSize = 14.sp
                                        )
                                    }
                                    TextField(
                                        value = searchQuery,
                                        onValueChange = { viewModel.updateSearchQuery(it) },
                                        singleLine = true,
                                        colors = TextFieldDefaults.colors(
                                            focusedContainerColor = Color.Transparent,
                                            unfocusedContainerColor = Color.Transparent,
                                            disabledContainerColor = Color.Transparent,
                                            focusedIndicatorColor = Color.Transparent,
                                            unfocusedIndicatorColor = Color.Transparent
                                        ),
                                        textStyle = LocalTextStyle.current.copy(fontSize = 14.sp, color = LiverpoolDarkGrey),
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .testTag("search_textfield")
                                    )
                                }
                                if (searchQuery.isNotEmpty()) {
                                    IconButton(
                                        onClick = { viewModel.updateSearchQuery("") },
                                        modifier = Modifier.size(32.dp)
                                    ) {
                                        Icon(
                                            imageVector = Icons.Default.Clear,
                                            contentDescription = "Limpiar",
                                            tint = Color.Gray,
                                            modifier = Modifier.size(16.dp)
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }
        },
        floatingActionButton = {
            ExtendedFloatingActionButton(
                onClick = { showAddDialog = true },
                containerColor = LiverpoolPink,
                contentColor = Color.White,
                shape = RoundedCornerShape(16.dp),
                icon = { Icon(Icons.Default.Add, contentDescription = "Agregar Producto") },
                text = { Text("Agregar Dulce", fontWeight = FontWeight.Black, fontSize = 14.sp) },
                modifier = Modifier
                    .navigationBarsPadding()
                    .testTag("add_candy_fab")
            )
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
        ) {
            // Type Filter Chips Row immediately below header
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 10.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "Catálogo:",
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Black,
                    color = Color.Gray.copy(alpha = 0.9f)
                )

                val filters = listOf("Todos", "Piezas", "A Granel")
                filters.forEach { filterName ->
                    val isSelected = selectedTypeFilter == filterName
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(20.dp))
                            .background(if (isSelected) LiverpoolPink else Color.White)
                            .border(
                                BorderStroke(1.dp, if (isSelected) LiverpoolPink else Color.LightGray.copy(alpha = 0.4f)),
                                RoundedCornerShape(20.dp)
                            )
                            .clickable { viewModel.setTypeFilter(filterName) }
                            .padding(horizontal = 14.dp, vertical = 6.dp)
                            .testTag("filter_chip_$filterName"),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = filterName,
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Bold,
                            color = if (isSelected) Color.White else LiverpoolDarkGrey
                        )
                    }
                }
            }

            // Beautiful Bento Grid of Metrics
            MetricsAndScannerShortcut(
                total = totalCount,
                bulk = bulkCount,
                piece = pieceCount,
                onScanClick = { showScannerDialog = true }
            )

            // Main Catalog Layout using a 2-column Bento Grid
            if (candies.isEmpty()) {
                EmptyStateView(
                    hasQuery = searchQuery.isNotEmpty() || selectedTypeFilter != "Todos",
                    onClearSearch = {
                        viewModel.updateSearchQuery("")
                        viewModel.setTypeFilter("Todos")
                    }
                )
            } else {
                LazyVerticalGrid(
                    columns = GridCells.Fixed(2),
                    modifier = Modifier
                        .fillMaxSize()
                        .testTag("candies_lazy_column"),
                    contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 4.dp, bottom = 88.dp),
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    // Let's lay out items where some span 2 columns dynamically
                    items(
                        count = candies.size,
                        key = { index -> candies[index].id },
                        span = { index ->
                            // The very first item and every 4th item afterward is featured (spans both columns)
                            val isLarge = index % 4 == 0
                            GridItemSpan(if (isLarge) 2 else 1)
                        }
                    ) { index ->
                        val candy = candies[index]
                        val isLarge = index % 4 == 0
                        CandyProductCard(
                            candy = candy,
                            isLarge = isLarge,
                            onDetails = {
                                itemToView = candy
                                showDetailsDialog = true
                            },
                            onEdit = {
                                itemToEdit = candy
                                showEditDialog = true
                            },
                            onDelete = {
                                itemToDelete = candy
                                showDeleteConfirmDialog = true
                            }
                        )
                    }
                }
            }
        }
    }

    // Scanning & Price Checker Dialog Modality
    if (showScannerDialog) {
        PriceCheckerScannerDialog(
            scannedItem = scannedProduct,
            message = scanMessage,
            onScanCode = { code -> viewModel.simulateBarcodeScan(code) },
            onClear = { viewModel.clearScanResult() },
            onDismiss = {
                viewModel.clearScanResult()
                showScannerDialog = false
            }
        )
    }

    // Modal adding form Dialog
    if (showAddDialog) {
        CandyEditorDialog(
            title = "Registrar Nuevo Dulce en Tlaxcala",
            onDismiss = { showAddDialog = false },
            onSave = { name, sku, barcode, price, isBulk, bulkUnit, location, notes ->
                viewModel.saveCandyItem(
                    name = name,
                    sku = sku,
                    barcode = barcode,
                    price = price,
                    isBulk = isBulk,
                    bulkUnit = bulkUnit,
                    location = location,
                    notes = notes
                )
                showAddDialog = false
            }
        )
    }

    // Modal editing form Dialog
    if (showEditDialog && itemToEdit != null) {
        val editing = itemToEdit!!
        CandyEditorDialog(
            title = "Editar Información de Dulce",
            candy = editing,
            onDismiss = {
                showEditDialog = false
                itemToEdit = null
            },
            onSave = { name, sku, barcode, price, isBulk, bulkUnit, location, notes ->
                viewModel.saveCandyItem(
                    id = editing.id,
                    name = name,
                    sku = sku,
                    barcode = barcode,
                    price = price,
                    isBulk = isBulk,
                    bulkUnit = bulkUnit,
                    location = location,
                    notes = notes
                )
                showEditDialog = false
                itemToEdit = null
            }
        )
    }

    // Delete Confirmation Dialog
    if (showDeleteConfirmDialog && itemToDelete != null) {
        val deleting = itemToDelete!!
        AlertDialog(
            onDismissRequest = {
                showDeleteConfirmDialog = false
                itemToDelete = null
            },
            title = {
                Text(
                    "Eliminar de Catálogo",
                    fontWeight = FontWeight.Bold,
                    color = Color.Red
                )
            },
            text = {
                Text(
                    "¿Estás seguro que deseas retirar el producto \"${deleting.name}\" (SKU: ${deleting.sku}) del catálogo de Tlaxcala?"
                )
            },
            confirmButton = {
                Button(
                    onClick = {
                        viewModel.deleteCandyItem(deleting)
                        showDeleteConfirmDialog = false
                        itemToDelete = null
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = Color.Red)
                ) {
                    Text("Eliminar", color = Color.White)
                }
            },
            dismissButton = {
                TextButton(
                    onClick = {
                        showDeleteConfirmDialog = false
                        itemToDelete = null
                    }
                ) {
                    Text("Cancelar")
                }
            },
            modifier = Modifier.testTag("delete_confirm_dialog")
        )
    }

    // Product Detailed View Dialog
    if (showDetailsDialog && itemToView != null) {
        CandyDetailsDialog(
            candy = itemToView!!,
            onDismiss = {
                showDetailsDialog = false
                itemToView = null
            },
            onEdit = {
                itemToEdit = itemToView
                showEditDialog = true
                showDetailsDialog = false
                itemToView = null
            },
            onDelete = {
                itemToDelete = itemToView
                showDeleteConfirmDialog = true
                showDetailsDialog = false
                itemToView = null
            }
        )
    }
}

// -------------------------------------------------------------
// UI Bento Subcomponents
// -------------------------------------------------------------

@Composable
fun MetricsAndScannerShortcut(
    total: Int,
    bulk: Int,
    piece: Int,
    onScanClick: () -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 4.dp)
            .testTag("metrics_card")
    ) {
        // Row 1: Left (Total Catalogo Hero tile) & Right (Verificador de Precios tile)
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            // Tile 1: Total Catálogo Gradient
            Box(
                modifier = Modifier
                    .weight(1.3f)
                    .height(115.dp)
                    .clip(RoundedCornerShape(24.dp))
                    .background(
                        brush = Brush.linearGradient(
                            colors = listOf(LiverpoolPink, Color(0xFFE53935))
                        )
                    )
                    .padding(16.dp)
            ) {
                Column(
                    modifier = Modifier.fillMaxSize(),
                    verticalArrangement = Arrangement.SpaceBetween
                ) {
                    Text(
                        text = "TOTAL DULCES",
                        color = Color.White.copy(alpha = 0.8f),
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Black,
                        letterSpacing = 1.sp
                    )
                    Row(
                        verticalAlignment = Alignment.Bottom,
                    ) {
                        Text(
                            text = total.toString(),
                            color = Color.White,
                            fontSize = 38.sp,
                            fontWeight = FontWeight.Black,
                            lineHeight = 40.sp
                        )
                        Spacer(modifier = Modifier.width(4.dp))
                        Text(
                            text = "ítems",
                            color = Color.White.copy(alpha = 0.9f),
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Bold,
                            modifier = Modifier.padding(bottom = 6.dp)
                        )
                    }
                    Text(
                        text = "Sucursal Tlaxcala",
                        color = Color.White.copy(alpha = 0.7f),
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold
                    )
                }
            }

            // Tile 2: Clickable Price Consultor (Scanner)
            Box(
                modifier = Modifier
                    .weight(1f)
                    .height(115.dp)
                    .clip(RoundedCornerShape(24.dp))
                    .background(Color.White)
                    .border(
                        BorderStroke(1.dp, Color.LightGray.copy(alpha = 0.3f)),
                        RoundedCornerShape(24.dp)
                    )
                    .clickable { onScanClick() }
                    .padding(14.dp)
                    .testTag("quick_price_checker_btn")
            ) {
                Column(
                    modifier = Modifier.fillMaxSize(),
                    verticalArrangement = Arrangement.SpaceBetween,
                    horizontalAlignment = Alignment.Start
                ) {
                    Box(
                        modifier = Modifier
                            .size(36.dp)
                            .clip(CircleShape)
                            .background(Color(0xFFFFF8E1)),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Default.QrCodeScanner,
                            contentDescription = "Scanner",
                            tint = Color(0xFFFF8F00),
                            modifier = Modifier.size(18.dp)
                        )
                    }
                    
                    Column {
                        Text(
                            text = "Consultar",
                            color = LiverpoolDarkGrey,
                            fontSize = 14.sp,
                            fontWeight = FontWeight.Black
                        )
                        Text(
                            text = "Precios de tienda",
                            color = Color.Gray,
                            fontSize = 11.sp,
                            fontWeight = FontWeight.SemiBold
                        )
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(12.dp))

        // Row 2: Left (Por Pieza count tile) & Right (A Granel count tile)
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            // Tile 3: Por Pieza (Teal Accent Container)
            Box(
                modifier = Modifier
                    .weight(1f)
                    .height(95.dp)
                    .clip(RoundedCornerShape(24.dp))
                    .background(Color(0xFFE0F2F1))
                    .border(BorderStroke(1.dp, Color(0xFFB2DFDB).copy(alpha = 0.5f)), RoundedCornerShape(24.dp))
                    .padding(14.dp)
            ) {
                Column(
                    modifier = Modifier.fillMaxSize(),
                    verticalArrangement = Arrangement.SpaceBetween
                ) {
                    Text(
                        text = "POR PIEZA",
                        color = BadgePieceColor,
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Black,
                        letterSpacing = 0.8.sp
                    )
                    Row(
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = piece.toString(),
                            color = BadgePieceColor,
                            fontSize = 28.sp,
                            fontWeight = FontWeight.Black
                        )
                        Spacer(modifier = Modifier.width(4.dp))
                        Icon(
                            imageVector = Icons.Default.Inventory2,
                            contentDescription = "Piece Icon",
                            tint = BadgePieceColor.copy(alpha = 0.3f),
                            modifier = Modifier.size(20.dp)
                        )
                    }
                    Text(
                        text = "Mercancía Regular",
                        color = BadgePieceColor.copy(alpha = 0.8f),
                        fontSize = 10.sp,
                        fontWeight = FontWeight.Bold
                    )
                }
            }

            // Tile 4: A Granel (Lavender Accent Container)
            Box(
                modifier = Modifier
                    .weight(1f)
                    .height(95.dp)
                    .clip(RoundedCornerShape(24.dp))
                    .background(Color(0xFFF3E5F5))
                    .border(BorderStroke(1.dp, Color(0xFFE1BEE7).copy(alpha = 0.5f)), RoundedCornerShape(24.dp))
                    .padding(14.dp)
            ) {
                Column(
                    modifier = Modifier.fillMaxSize(),
                    verticalArrangement = Arrangement.SpaceBetween
                ) {
                    Text(
                        text = "A GRANEL",
                        color = BadgeBulkColor,
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Black,
                        letterSpacing = 0.8.sp
                    )
                    Row(
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = bulk.toString(),
                            color = BadgeBulkColor,
                            fontSize = 28.sp,
                            fontWeight = FontWeight.Black
                        )
                        Spacer(modifier = Modifier.width(4.dp))
                        Icon(
                            imageVector = Icons.Default.Scale,
                            contentDescription = "Bulk Icon",
                            tint = BadgeBulkColor.copy(alpha = 0.3f),
                            modifier = Modifier.size(20.dp)
                        )
                    }
                    Text(
                        text = "Medido por peso",
                        color = BadgeBulkColor.copy(alpha = 0.8f),
                        fontSize = 10.sp,
                        fontWeight = FontWeight.Bold
                    )
                }
            }
        }
        
        Spacer(modifier = Modifier.height(10.dp))
    }
}

@Composable
fun CandyProductCard(
    candy: CandyItem,
    isLarge: Boolean = false,
    onDetails: () -> Unit = {},
    onEdit: () -> Unit,
    onDelete: () -> Unit,
    modifier: Modifier = Modifier
) {
    if (isLarge) {
        // Large Spotlight Bento Card (col-span 2)
        Box(
            modifier = modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(28.dp))
                .background(Color.White)
                .border(
                    BorderStroke(1.dp, Color(0xFFE10098).copy(alpha = 0.08f)),
                    RoundedCornerShape(28.dp)
                )
                .clickable { onDetails() }
                .padding(18.dp)
                .testTag("candy_card_${candy.sku}")
        ) {
            Column {
                // Category Tag & SKU
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier
                            .clip(RoundedCornerShape(12.dp))
                            .background(Color(0xFFFFF0F6))
                            .padding(horizontal = 10.dp, vertical = 4.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .size(6.dp)
                                .clip(CircleShape)
                                .background(LiverpoolPink)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = "En Existencia",
                            color = LiverpoolPink,
                            fontSize = 10.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }
                    
                    Column(horizontalAlignment = Alignment.End) {
                        Text(text = "SKU", color = Color.Gray, fontSize = 9.sp, fontWeight = FontWeight.Bold)
                        Text(
                            text = candy.sku,
                            color = LiverpoolPink,
                            fontFamily = FontFamily.Monospace,
                            fontWeight = FontWeight.Black,
                            fontSize = 12.sp
                        )
                    }
                }

                Spacer(modifier = Modifier.height(8.dp))

                // Title and Location
                Text(
                    text = candy.name,
                    color = LiverpoolDarkGrey,
                    fontSize = 21.sp,
                    fontWeight = FontWeight.Black,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )
                
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.padding(top = 4.dp)
                ) {
                    Text(
                        text = if (candy.isBulk) "Categoría: Dulcería a Granel" else "Categoría: Mercancía en Caja/Pieza",
                        color = Color.Gray,
                        fontSize = 12.sp,
                        fontWeight = FontWeight.SemiBold
                    )
                    if (candy.location.isNotBlank()) {
                        Text(text = " • ", color = Color.LightGray, modifier = Modifier.padding(horizontal = 4.dp))
                        Icon(
                            imageVector = Icons.Outlined.Place,
                            contentDescription = "Ubicación",
                            tint = Color.Gray,
                            modifier = Modifier.size(13.dp)
                        )
                        Spacer(modifier = Modifier.width(2.dp))
                        Text(
                            text = candy.location,
                            color = Color.Gray,
                            fontSize = 11.sp,
                            fontWeight = FontWeight.SemiBold
                        )
                    }
                }

                // Decorative barcode representation banner (very design-polished!)
                Spacer(modifier = Modifier.height(14.dp))
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(14.dp))
                        .background(Color(0xFFF8F9FA))
                        .border(BorderStroke(1.dp, Color.LightGray.copy(alpha = 0.3f)), RoundedCornerShape(14.dp))
                        .padding(12.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    BarcodeWidget(
                        code = candy.sku,
                        modifier = Modifier
                            .fillMaxWidth(0.9f)
                            .height(38.dp)
                    )
                    Spacer(modifier = Modifier.height(6.dp))
                    Text(
                        text = if (candy.barcode.isBlank()) candy.sku else candy.barcode,
                        fontFamily = FontFamily.Monospace,
                        fontSize = 10.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color.Gray,
                        letterSpacing = 3.sp
                    )
                }

                Spacer(modifier = Modifier.height(14.dp))

                // Cost Summary row & Quick Bento Action buttons
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            imageVector = if (candy.isBulk) Icons.Default.Scale else Icons.Default.Inventory,
                            contentDescription = "Measure unit icon",
                            tint = Color.Gray,
                            modifier = Modifier.size(16.dp)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = if (candy.isBulk) "Costo por ${candy.bulkUnit}" else "Costo por Pieza",
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Medium,
                            color = Color.Gray
                        )
                    }

                    Text(
                        text = "$${String.format("%.2f", candy.price)} MXN",
                        fontSize = 20.sp,
                        fontWeight = FontWeight.Black,
                        color = LiverpoolDarkGrey
                    )
                }

                if (candy.notes.isNotBlank()) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(top = 10.dp)
                            .background(Color(0xFFFAFAFA), RoundedCornerShape(8.dp))
                            .padding(8.dp)
                    ) {
                        Text(
                            text = candy.notes,
                            fontSize = 11.sp,
                            color = Color.DarkGray,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }

                Spacer(modifier = Modifier.height(14.dp))

                // Bento Quick actions chips horizontally aligned
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    // Update Product Chip
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .height(42.dp)
                            .clip(RoundedCornerShape(12.dp))
                            .background(Color(0xFFFFF0F6))
                            .border(BorderStroke(1.dp, Color(0xFFFFD8E6)), RoundedCornerShape(12.dp))
                            .clickable { onEdit() }
                            .testTag("edit_candy_btn_${candy.sku}"),
                        contentAlignment = Alignment.Center
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(
                                imageVector = Icons.Default.Edit,
                                contentDescription = "Edit icon",
                                tint = LiverpoolPink,
                                modifier = Modifier.size(16.dp)
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = "Editar",
                                color = LiverpoolPink,
                                fontSize = 12.sp,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }

                    // Remove Product Chip
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .height(42.dp)
                            .clip(RoundedCornerShape(12.dp))
                            .background(Color(0xFFFFEBEE))
                            .border(BorderStroke(1.dp, Color(0xFFFFCDD2)), RoundedCornerShape(12.dp))
                            .clickable { onDelete() }
                            .testTag("delete_candy_btn_${candy.sku}"),
                        contentAlignment = Alignment.Center
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(
                                imageVector = Icons.Default.Delete,
                                contentDescription = "Delete icon",
                                tint = Color(0xFFC62828),
                                modifier = Modifier.size(16.dp)
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = "Borrar",
                                color = Color(0xFFC62828),
                                fontSize = 12.sp,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }
                }
            }
        }
    } else {
        // Compact grid item (spans 1 column)
        Box(
            modifier = modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(22.dp))
                .background(Color.White)
                .border(
                    BorderStroke(1.dp, Color.LightGray.copy(alpha = 0.2f)),
                    RoundedCornerShape(22.dp)
                )
                .clickable { onDetails() }
                .padding(12.dp)
                .testTag("candy_card_${candy.sku}")
        ) {
            Column(
                verticalArrangement = Arrangement.SpaceBetween
            ) {
                // Top Category Bullet Label & Delete Button
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(8.dp))
                            .background(if (candy.isBulk) Color(0xFFF3E5F5) else Color(0xFFE0F2F1))
                            .padding(horizontal = 6.dp, vertical = 3.dp)
                    ) {
                        Text(
                            text = if (candy.isBulk) "Granel" else "Pieza",
                            color = if (candy.isBulk) BadgeBulkColor else BadgePieceColor,
                            fontSize = 9.sp,
                            fontWeight = FontWeight.Black
                        )
                    }

                    IconButton(
                        onClick = onDelete,
                        modifier = Modifier
                            .size(28.dp)
                            .testTag("delete_candy_btn_${candy.sku}")
                    ) {
                        Icon(
                            imageVector = Icons.Default.Delete,
                            contentDescription = "Borrar",
                            tint = Color.Red.copy(alpha = 0.6f),
                            modifier = Modifier.size(14.dp)
                        )
                    }
                }

                Spacer(modifier = Modifier.height(6.dp))

                // Title info
                Text(
                    text = candy.name,
                    color = LiverpoolDarkGrey,
                    fontSize = 14.sp,
                    fontWeight = FontWeight.ExtraBold,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )

                Spacer(modifier = Modifier.height(4.dp))

                // Price Value
                Column {
                    Text(
                        text = if (candy.isBulk) "por ${candy.bulkUnit}" else "por pieza",
                        color = Color.Gray,
                        fontSize = 10.sp,
                        fontWeight = FontWeight.Medium
                    )
                    Text(
                        text = "$${String.format("%.2f", candy.price)}",
                        color = LiverpoolPink,
                        fontSize = 16.sp,
                        fontWeight = FontWeight.Black
                    )
                }

                Spacer(modifier = Modifier.height(6.dp))

                // Minimalistic Barcode Canvas representation
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(20.dp)
                        .clip(RoundedCornerShape(4.dp))
                        .border(BorderStroke(0.5.dp, Color.LightGray.copy(alpha = 0.4f)), RoundedCornerShape(4.dp))
                        .padding(2.dp)
                ) {
                    BarcodeWidget(
                        code = candy.sku,
                        modifier = Modifier.fillMaxSize()
                    )
                }

                Text(
                    text = "SKU: ${candy.sku}",
                    color = Color.Gray,
                    fontSize = 9.sp,
                    fontFamily = FontFamily.Monospace,
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier
                        .padding(top = 2.dp)
                        .align(Alignment.CenterHorizontally)
                )
            }
        }
    }
}

// Custom Deterministic Barcode Canvas Widget
@Composable
fun BarcodeWidget(code: String, modifier: Modifier = Modifier) {
    Canvas(modifier = modifier) {
        val width = size.width
        val height = size.height

        // Solid clear workspace background
        drawRect(color = Color.White)

        // Generate deterministic lines sequence from hashing digits
        val cleanCode = code.filter { it.isDigit() }.ifBlank { "7501" }
        val deterministicSeed = cleanCode.hashCode().absoluteValue.toString().padStart(8, '5') + cleanCode

        val stripeCount = (deterministicSeed.length * 3.5).toInt().coerceIn(24, 48)
        val stripeWidth = width / stripeCount

        for (i in 0 until stripeCount) {
            val idx = i % deterministicSeed.length
            val digit = deterministicSeed[idx].digitToIntOrNull() ?: 5

            val isBar = (digit * (i + 1)) % 3 != 0
            if (isBar) {
                val multiplier = if (digit % 2 == 0) 1.2f else 0.7f
                val finalBarWidth = (stripeWidth * multiplier).coerceAtMost(stripeWidth * 2f)

                drawRect(
                    color = Color.Black,
                    topLeft = Offset(i * stripeWidth, 0f),
                    size = Size(finalBarWidth, height)
                )
            }
        }
    }
}

@Composable
fun EmptyStateView(
    hasQuery: Boolean,
    onClearSearch: () -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(32.dp)
            .testTag("empty_state_view"),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Icon(
            imageVector = if (hasQuery) Icons.Outlined.SearchOff else Icons.Outlined.Inventory2,
            contentDescription = "Empty catalogue",
            tint = LiverpoolPink.copy(alpha = 0.4f),
            modifier = Modifier.size(72.dp)
        )
        Spacer(modifier = Modifier.height(16.dp))
        Text(
            text = if (hasQuery) "Sin resultados" else "Dulcería vacía",
            fontSize = 18.sp,
            fontWeight = FontWeight.Bold,
            color = LiverpoolDarkGrey
        )
        Spacer(modifier = Modifier.height(6.dp))
        Text(
            text = if (hasQuery) {
                "No encontramos mercancías en Tlaxcala que coincidan con tus filtros. Intenta buscar otro término."
            } else {
                "El catálogo de la sucursal Tlaxcala está vacío por el momento. ¡Registra tus productos dulces ahora!"
            },
            fontSize = 13.sp,
            color = Color.Gray,
            textAlign = TextAlign.Center
        )
        Spacer(modifier = Modifier.height(20.dp))
        if (hasQuery) {
            Button(
                onClick = onClearSearch,
                colors = ButtonDefaults.buttonColors(containerColor = LiverpoolPink)
            ) {
                Text("Limpiar Búsqueda", color = Color.White, fontWeight = FontWeight.Bold)
            }
        }
    }
}

// -------------------------------------------------------------
// Scanner / Price Checker Station
// -------------------------------------------------------------

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PriceCheckerScannerDialog(
    scannedItem: CandyItem?,
    message: String?,
    onScanCode: (String) -> Unit,
    onClear: () -> Unit,
    onDismiss: () -> Unit
) {
    var manualCodeInput by remember { mutableStateOf("") }
    val focusManager = LocalFocusManager.current

    Dialog(onDismissRequest = onDismiss) {
        Card(
            modifier = Modifier
                .fillMaxWidth()
                .padding(8.dp)
                .testTag("scanner_console_dialog"),
            shape = RoundedCornerShape(28.dp),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
            elevation = CardDefaults.cardElevation(defaultElevation = 8.dp)
        ) {
            Column(
                modifier = Modifier
                    .padding(20.dp)
                    .fillMaxWidth(),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                // Dialog Top Row
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            imageVector = Icons.Default.QrCodeScanner,
                            contentDescription = "Scanner icon",
                            tint = LiverpoolPink,
                            modifier = Modifier.size(24.dp)
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = "Consultor / Escáner",
                            fontSize = 18.sp,
                            fontWeight = FontWeight.Black,
                            color = LiverpoolDarkGrey
                        )
                    }

                    IconButton(onClick = onDismiss) {
                        Icon(Icons.Default.Close, contentDescription = "Close dialog")
                    }
                }

                Text(
                    text = "Módulo Verificador de Precios — Tlaxcala",
                    color = Color.Gray,
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier.align(Alignment.Start)
                )

                Spacer(modifier = Modifier.height(14.dp))

                // Realistic Barcode Scanning Zone
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(96.dp)
                        .clip(RoundedCornerShape(16.dp))
                        .background(Color(0xFFFAFAFA))
                        .border(1.dp, Color.LightGray.copy(alpha = 0.4f), RoundedCornerShape(16.dp))
                        .padding(12.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        BarcodeWidget(
                            code = manualCodeInput.ifBlank { "7501" },
                            modifier = Modifier
                                .width(180.dp)
                                .height(38.dp)
                        )
                        
                        Spacer(modifier = Modifier.height(6.dp))
                        // Laser red effect
                        Box(
                            modifier = Modifier
                                .width(200.dp)
                                .height(2f.dp)
                                .background(Color.Red)
                        )
                    }
                }

                Spacer(modifier = Modifier.height(16.dp))

                // Input field manual code
                OutlinedTextField(
                    value = manualCodeInput,
                    onValueChange = {
                        manualCodeInput = it
                        onScanCode(it) 
                    },
                    label = { Text("Ingresa o escanea el SKU / Código", fontSize = 12.sp) },
                    placeholder = { Text("Ejem: 40010834", fontSize = 13.sp) },
                    leadingIcon = {
                        Icon(
                            imageVector = Icons.Default.Nfc,
                            contentDescription = "NFC code icon",
                            tint = Color.Gray
                        )
                    },
                    trailingIcon = {
                        if (manualCodeInput.isNotEmpty()) {
                            IconButton(onClick = {
                                manualCodeInput = ""
                                onClear()
                            }) {
                                Icon(Icons.Default.Clear, contentDescription = "Clear code input", tint = Color.Gray)
                            }
                        }
                    },
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    shape = RoundedCornerShape(12.dp),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = LiverpoolPink,
                        focusedLabelColor = LiverpoolPink
                    ),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("scanner_input_field")
                )

                Spacer(modifier = Modifier.height(8.dp))

                // Suggestion chips
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "Demo SKU:",
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color.Gray
                    )

                    val demoSKUs = listOf("40010834", "750105531001", "750100871021")
                    demoSKUs.forEach { sampleSku ->
                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(20.dp))
                                .background(Color.Gray.copy(alpha = 0.08f))
                                .clickable {
                                    manualCodeInput = sampleSku
                                    onScanCode(sampleSku)
                                    focusManager.clearFocus()
                                }
                                .padding(horizontal = 8.dp, vertical = 4.dp)
                        ) {
                            Text(
                                text = if (sampleSku.length > 8) sampleSku.take(4) + "..." else sampleSku,
                                fontSize = 10.sp,
                                fontWeight = FontWeight.Black,
                                color = LiverpoolDarkGrey
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(18.dp))

                // Crossing results states
                Crossfade(targetState = scannedItem, label = "scan_result_anim") { matchedItem ->
                    if (matchedItem != null) {
                        Card(
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("scan_result_successful_card"),
                            shape = RoundedCornerShape(18.dp),
                            colors = CardDefaults.cardColors(containerColor = LiverpoolSoftAccentPink)
                        ) {
                            Column(
                                modifier = Modifier.padding(14.dp)
                            ) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text(
                                        text = "¡PRODUCTO ENCONTRADO!",
                                        fontSize = 10.sp,
                                        fontWeight = FontWeight.Black,
                                        color = LiverpoolPink,
                                        letterSpacing = 1.sp
                                    )

                                    Box(
                                        modifier = Modifier
                                            .clip(RoundedCornerShape(6.dp))
                                            .background(
                                                if (matchedItem.isBulk) BadgeBulkColor.copy(alpha = 0.12f)
                                                else BadgePieceColor.copy(alpha = 0.12f)
                                            )
                                            .padding(horizontal = 6.dp, vertical = 2.dp)
                                    ) {
                                        Text(
                                            text = if (matchedItem.isBulk) "A Granel" else "Detalle",
                                            fontSize = 9.sp,
                                            fontWeight = FontWeight.Black,
                                            color = if (matchedItem.isBulk) BadgeBulkColor else BadgePieceColor
                                        )
                                    }
                                }

                                Text(
                                    text = matchedItem.name,
                                    fontSize = 18.sp,
                                    fontWeight = FontWeight.Black,
                                    color = LiverpoolDarkGrey,
                                    modifier = Modifier.padding(top = 4.dp)
                                )

                                Spacer(modifier = Modifier.height(8.dp))

                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.SpaceBetween
                                ) {
                                    Column {
                                        Text(
                                            text = "Precio Registrado:",
                                            fontSize = 11.sp,
                                            color = Color.Gray,
                                            fontWeight = FontWeight.Bold
                                        )
                                        Text(
                                            text = "$${String.format("%.2f", matchedItem.price)} MXN",
                                            fontSize = 22.sp,
                                            fontWeight = FontWeight.Black,
                                            color = LiverpoolPink
                                        )
                                        Text(
                                            text = if (matchedItem.isBulk) "Medido por: ${matchedItem.bulkUnit}" else "por Pieza",
                                            fontSize = 11.sp,
                                            color = Color.DarkGray,
                                            fontWeight = FontWeight.Bold
                                        )
                                    }

                                    Column(horizontalAlignment = Alignment.End) {
                                        Text(
                                            text = "SKU:",
                                            fontSize = 9.sp,
                                            color = Color.Gray,
                                            fontWeight = FontWeight.Bold
                                        )
                                        Text(
                                            text = matchedItem.sku,
                                            fontSize = 12.sp,
                                            fontFamily = FontFamily.Monospace,
                                            fontWeight = FontWeight.Bold,
                                            color = LiverpoolDarkGrey
                                        )
                                        if (matchedItem.location.isNotBlank()) {
                                            Spacer(modifier = Modifier.height(3.dp))
                                            Text(
                                                text = "📍 ${matchedItem.location}",
                                                fontSize = 11.sp,
                                                fontWeight = FontWeight.SemiBold,
                                                color = Color.DarkGray
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    } else {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .background(Color.Gray.copy(alpha = 0.05f), RoundedCornerShape(12.dp))
                                .padding(12.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = message ?: "Por favor ingresa un SKU para realizar la búsqueda automática del precio de dulcería.",
                                fontSize = 12.sp,
                                color = if (message?.contains("No se encontró") == true) Color(0xFFC62828) else Color.Gray,
                                fontWeight = FontWeight.Medium,
                                textAlign = TextAlign.Center
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(14.dp))

                Button(
                    onClick = onDismiss,
                    colors = ButtonDefaults.buttonColors(containerColor = LiverpoolPink),
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(12.dp)
                ) {
                    Text("Volver al Catálogo", fontWeight = FontWeight.Black)
                }
            }
        }
    }
}

// -------------------------------------------------------------
// Interactive Editor Form Dialog
// -------------------------------------------------------------

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CandyEditorDialog(
    title: String,
    candy: CandyItem? = null,
    onDismiss: () -> Unit,
    onSave: (
        name: String,
        sku: String,
        barcode: String,
        price: Double,
        isBulk: Boolean,
        bulkUnit: String,
        location: String,
        notes: String
    ) -> Unit
) {
    var nameState by remember { mutableStateOf(candy?.name ?: "") }
    var skuState by remember { mutableStateOf(candy?.sku ?: "") }
    var barcodeState by remember { mutableStateOf(candy?.barcode ?: "") }
    var priceState by remember { mutableStateOf(candy?.price?.toString() ?: "") }
    var isBulkState by remember { mutableStateOf(candy?.isBulk ?: false) }
    var bulkUnitState by remember { mutableStateOf(candy?.bulkUnit ?: "Pieza") }
    var locationState by remember { mutableStateOf(candy?.location ?: "") }
    var notesState by remember { mutableStateOf(candy?.notes ?: "") }

    var errorsState by remember { mutableStateOf<Map<String, String>>(emptyMap()) }

    Dialog(onDismissRequest = onDismiss) {
        Card(
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = 12.dp)
                .testTag("candy_editor_dialog"),
            shape = RoundedCornerShape(24.dp),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
            elevation = CardDefaults.cardElevation(defaultElevation = 8.dp)
        ) {
            Column(
                modifier = Modifier
                    .padding(18.dp)
                    .fillMaxWidth()
            ) {
                // Header
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = title,
                        fontSize = 18.sp,
                        fontWeight = FontWeight.Black,
                        color = LiverpoolDarkGrey
                    )
                    IconButton(onClick = onDismiss) {
                        Icon(Icons.Default.Close, contentDescription = "Close form")
                    }
                }

                Spacer(modifier = Modifier.height(12.dp))

                LazyColumn(
                    modifier = Modifier
                        .fillMaxWidth()
                        .weight(1f, fill = false),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    item {
                        OutlinedTextField(
                            value = nameState,
                            onValueChange = {
                                nameState = it
                                errorsState = errorsState - "name"
                            },
                            label = { Text("Nombre del Producto") },
                            placeholder = { Text("Ej: Gummy Worms Neon") },
                            isError = errorsState.containsKey("name"),
                            singleLine = true,
                            shape = RoundedCornerShape(12.dp),
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedBorderColor = LiverpoolPink,
                                focusedLabelColor = LiverpoolPink
                            ),
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("form_input_name")
                        )
                        if (errorsState.containsKey("name")) {
                            Text(
                                text = errorsState["name"] ?: "",
                                color = Color.Red,
                                fontSize = 11.sp,
                                modifier = Modifier.padding(start = 4.dp, top = 2.dp)
                            )
                        }
                    }

                    item {
                        OutlinedTextField(
                            value = skuState,
                            onValueChange = {
                                skuState = it.filter { c -> c.isDigit() }
                                errorsState = errorsState - "sku"
                            },
                            label = { Text("Código SKU del Producto") },
                            placeholder = { Text("Ej: 40010834") },
                            isError = errorsState.containsKey("sku"),
                            singleLine = true,
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                            shape = RoundedCornerShape(12.dp),
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedBorderColor = LiverpoolPink,
                                focusedLabelColor = LiverpoolPink
                            ),
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("form_input_sku")
                        )
                        if (errorsState.containsKey("sku")) {
                            Text(
                                text = errorsState["sku"] ?: "",
                                color = Color.Red,
                                fontSize = 11.sp,
                                modifier = Modifier.padding(start = 4.dp, top = 2.dp)
                            )
                        }
                    }

                    item {
                        OutlinedTextField(
                            value = barcodeState,
                            onValueChange = { barcodeState = it.filter { c -> c.isDigit() } },
                            label = { Text("Código de Barras (Opcional)") },
                            placeholder = { Text("Dejar vacío para autogenerar del SKU") },
                            singleLine = true,
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                            shape = RoundedCornerShape(12.dp),
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedBorderColor = LiverpoolPink,
                                focusedLabelColor = LiverpoolPink
                            ),
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("form_input_barcode")
                        )
                        Spacer(modifier = Modifier.height(2.dp))
                        Text(
                            text = "Si se deja vacío, el código de barras coincide automáticamente con el SKU.",
                            fontSize = 11.sp,
                            color = Color.Gray,
                            modifier = Modifier.padding(start = 4.dp)
                        )
                    }

                    item {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                OutlinedTextField(
                                    value = priceState,
                                    onValueChange = {
                                        priceState = it
                                        errorsState = errorsState - "price"
                                    },
                                    label = { Text("Precio ($ MXN)") },
                                    placeholder = { Text("Ej: 34.50") },
                                    isError = errorsState.containsKey("price"),
                                    singleLine = true,
                                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                                    shape = RoundedCornerShape(12.dp),
                                    colors = OutlinedTextFieldDefaults.colors(
                                        focusedBorderColor = LiverpoolPink,
                                        focusedLabelColor = LiverpoolPink
                                    ),
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .testTag("form_input_price")
                                )
                                if (errorsState.containsKey("price")) {
                                    Text(
                                        text = errorsState["price"] ?: "",
                                        color = Color.Red,
                                        fontSize = 11.sp,
                                        modifier = Modifier.padding(start = 4.dp, top = 2.dp)
                                    )
                                }
                            }

                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = "¿Es mercancía a granel?",
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = Color.Gray,
                                    modifier = Modifier.padding(bottom = 2.dp)
                                )
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .height(56.dp)
                                        .border(1.dp, Color.LightGray, RoundedCornerShape(12.dp))
                                        .clickable {
                                            isBulkState = !isBulkState
                                            bulkUnitState = if (isBulkState) "100g" else "Pieza"
                                        }
                                        .padding(horizontal = 8.dp)
                                ) {
                                    Checkbox(
                                        checked = isBulkState,
                                        onCheckedChange = {
                                            isBulkState = it
                                            bulkUnitState = if (isBulkState) "100g" else "Pieza"
                                        },
                                        colors = CheckboxDefaults.colors(checkedColor = LiverpoolPink),
                                        modifier = Modifier.testTag("form_checkbox_isbulk")
                                    )
                                    Text(
                                        text = if (isBulkState) "A Granel" else "Detalle / Pieza",
                                        fontSize = 12.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = LiverpoolDarkGrey
                                    )
                                }
                            }
                        }
                    }

                    item {
                        Column {
                            Text(
                                text = "Unidad de Medida del Precio:",
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Bold,
                                color = Color.Gray,
                                modifier = Modifier.padding(bottom = 4.dp)
                            )
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                val units = if (isBulkState) listOf("100g", "Kg") else listOf("Pieza", "Paquete", "Caja")
                                if (!units.contains(bulkUnitState)) {
                                    bulkUnitState = units.first()
                                }

                                units.forEach { unit ->
                                    val isSelected = bulkUnitState == unit
                                    Box(
                                        modifier = Modifier
                                            .clip(RoundedCornerShape(30.dp))
                                            .background(if (isSelected) LiverpoolPink else Color.Gray.copy(alpha = 0.1f))
                                            .clickable { bulkUnitState = unit }
                                            .padding(horizontal = 14.dp, vertical = 6.dp)
                                            .testTag("unit_pill_$unit"),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Text(
                                            text = unit,
                                            color = if (isSelected) Color.White else Color.DarkGray,
                                            fontSize = 11.sp,
                                            fontWeight = FontWeight.Bold
                                        )
                                    }
                                }
                            }
                        }
                    }

                    item {
                        OutlinedTextField(
                            value = locationState,
                            onValueChange = { locationState = it },
                            label = { Text("Ubicación en Dulcería (Estante / Isla)") },
                            placeholder = { Text("Ej: Isla Central Tolvas") },
                            singleLine = true,
                            shape = RoundedCornerShape(12.dp),
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedBorderColor = LiverpoolPink,
                                focusedLabelColor = LiverpoolPink
                            ),
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("form_input_location")
                        )
                    }

                    item {
                        OutlinedTextField(
                            value = notesState,
                            onValueChange = { notesState = it },
                            label = { Text("Notas / Comentarios") },
                            placeholder = { Text("Ej: Dulce navideño importado") },
                            shape = RoundedCornerShape(12.dp),
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedBorderColor = LiverpoolPink,
                                focusedLabelColor = LiverpoolPink
                            ),
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("form_input_notes")
                        )
                    }
                }

                Spacer(modifier = Modifier.height(18.dp))

                // Action buttons
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    TextButton(
                        onClick = onDismiss,
                        modifier = Modifier.weight(1f)
                    ) {
                        Text("Cancelar", color = Color.Gray, fontWeight = FontWeight.Black)
                    }

                    Button(
                        onClick = {
                            val errors = mutableMapOf<String, String>()
                            if (nameState.trim().isEmpty()) {
                                errors["name"] = "Por favor ingresa un nombre"
                            }
                            if (skuState.trim().isEmpty()) {
                                errors["sku"] = "Por favor ingresa un SKU"
                            }
                            val priceParsed = priceState.toDoubleOrNull()
                            if (priceParsed == null || priceParsed < 0.0) {
                                errors["price"] = "Precio inválido o vacío"
                            }

                            if (errors.isEmpty()) {
                                onSave(
                                    nameState,
                                    skuState,
                                    barcodeState,
                                    priceParsed!!,
                                    isBulkState,
                                    bulkUnitState,
                                    locationState,
                                    notesState
                                )
                            } else {
                                errorsState = errors
                            }
                        },
                        colors = ButtonDefaults.buttonColors(containerColor = LiverpoolPink),
                        modifier = Modifier
                            .weight(1.5f)
                            .testTag("form_save_btn"),
                        shape = RoundedCornerShape(12.dp)
                    ) {
                        Text("Guardar", color = Color.White, fontWeight = FontWeight.Bold)
                    }
                }
            }
        }
    }
}

// ============================================================================
// Beautiful Product Illustration Canvas-Based Vector Drawer
// ============================================================================
@Composable
fun CandyProductIllustration(name: String, isBulk: Boolean, modifier: Modifier = Modifier) {
    val candyColor = remember(name) {
        val lower = name.lowercase()
        when {
            lower.contains("choc") || lower.contains("turín") || lower.contains("cocoa") -> Color(0xFF5D4037) // Chocolate Cocoa Brown
            lower.contains("fresa") || lower.contains("cereza") || lower.contains("goma") -> Color(0xFFE91E63) // Strawberry Pink
            lower.contains("menta") || lower.contains("limón") -> Color(0xFF009688) // Mint Teal
            lower.contains("naranja") || lower.contains("mango") -> Color(0xFFFF9800) // Orange Mango
            lower.contains("azul") || lower.contains("mora") -> Color(0xFF1E88E5) // Blue Berry
            else -> LiverpoolPink // Sucursal Liverpool Signature Pink
        }
    }

    Box(
        modifier = modifier
            .clip(RoundedCornerShape(24.dp))
            .background(candyColor.copy(alpha = 0.08f))
            .border(BorderStroke(1.5.dp, candyColor.copy(alpha = 0.15f)), RoundedCornerShape(24.dp)),
        contentAlignment = Alignment.Center
    ) {
        Canvas(modifier = Modifier.fillMaxSize().padding(24.dp)) {
            val w = size.width
            val h = size.height
            val cx = w / 2f
            val cy = h / 2f

            val lower = name.lowercase()
            when {
                lower.contains("choc") || lower.contains("turín") || lower.contains("cocoa") -> {
                    // Draw Chocolate bar
                    val rectW = w * 0.55f
                    val rectH = h * 0.45f
                    // Base chocolate block
                    drawRoundRect(
                        color = candyColor,
                        topLeft = Offset(cx - rectW / 2f, cy - rectH / 2f),
                        size = Size(rectW, rectH),
                        cornerRadius = androidx.compose.ui.geometry.CornerRadius(12f, 12f)
                    )
                    // Draw chocolate grids inside
                    val innerW = rectW * 0.35f
                    val innerH = rectH * 0.35f
                    drawRoundRect(
                        color = Color.Black.copy(alpha = 0.15f),
                        topLeft = Offset(cx - rectW / 2.3f, cy - rectH / 2.3f),
                        size = Size(innerW, innerH),
                        cornerRadius = androidx.compose.ui.geometry.CornerRadius(6f, 6f)
                    )
                    drawRoundRect(
                        color = Color.Black.copy(alpha = 0.15f),
                        topLeft = Offset(cx + rectW / 12f, cy - rectH / 2.3f),
                        size = Size(innerW, innerH),
                        cornerRadius = androidx.compose.ui.geometry.CornerRadius(6f, 6f)
                    )
                    drawRoundRect(
                        color = Color.Black.copy(alpha = 0.15f),
                        topLeft = Offset(cx - rectW / 2.3f, cy + rectH / 12f),
                        size = Size(innerW, innerH),
                        cornerRadius = androidx.compose.ui.geometry.CornerRadius(6f, 6f)
                    )
                    drawRoundRect(
                        color = Color.Black.copy(alpha = 0.15f),
                        topLeft = Offset(cx + rectW / 12f, cy + rectH / 12f),
                        size = Size(innerW, innerH),
                        cornerRadius = androidx.compose.ui.geometry.CornerRadius(6f, 6f)
                    )
                }
                lower.contains("goma") || lower.contains("oso") || lower.contains("panda") -> {
                    // Draw gummy bear/drop candy
                    // Head
                    drawCircle(
                        color = candyColor,
                        radius = h * 0.15f,
                        center = Offset(cx, cy - h * 0.12f)
                    )
                    // Ears
                    drawCircle(
                        color = candyColor,
                        radius = h * 0.06f,
                        center = Offset(cx - w * 0.15f, cy - h * 0.23f)
                    )
                    drawCircle(
                        color = candyColor,
                        radius = h * 0.06f,
                        center = Offset(cx + w * 0.15f, cy - h * 0.23f)
                    )
                    // Body
                    drawRoundRect(
                        color = candyColor,
                        topLeft = Offset(cx - w * 0.2f, cy - h * 0.02f),
                        size = Size(w * 0.4f, h * 0.32f),
                        cornerRadius = androidx.compose.ui.geometry.CornerRadius(20f, 20f)
                    )
                    // Little shiny reflection
                    drawCircle(
                        color = Color.White.copy(alpha = 0.4f),
                        radius = h * 0.03f,
                        center = Offset(cx - w * 0.06f, cy - h * 0.15f)
                    )
                }
                isBulk -> {
                    // Draw traditional Glass Candy Jar
                    // Lid
                    drawRect(
                        color = Color.Gray,
                        topLeft = Offset(cx - w * 0.18f, cy - h * 0.32f),
                        size = Size(w * 0.36f, h * 0.07f)
                    )
                    drawCircle(
                        color = Color.Gray,
                        radius = h * 0.04f,
                        center = Offset(cx, cy - h * 0.34f)
                    )
                    // Jar content filled with matching candy spheres
                    drawRoundRect(
                        color = Color.LightGray.copy(alpha = 0.4f),
                        topLeft = Offset(cx - w * 0.3f, cy - h * 0.25f),
                        size = Size(w * 0.6f, h * 0.52f),
                        cornerRadius = androidx.compose.ui.geometry.CornerRadius(16f, 16f)
                    )
                    // Colorful candy balls inside
                    drawCircle(color = Color(0xFFFFC107), radius = h * 0.08f, center = Offset(cx - w * 0.08f, cy + h * 0.1f))
                    drawCircle(color = candyColor, radius = h * 0.08f, center = Offset(cx + w * 0.08f, cy + h * 0.07f))
                    drawCircle(color = Color(0xFF00B0FF), radius = h * 0.08f, center = Offset(cx, cy - h * 0.08f))
                }
                else -> {
                    // Wrapper candy with tied twists on side
                    val candyW = w * 0.44f
                    val candyH = h * 0.3f
                    // Left twisted knot triangle
                    val leftPath = androidx.compose.ui.graphics.Path().apply {
                        moveTo(cx - candyW / 2f, cy)
                        lineTo(cx - candyW * 0.72f, cy - candyH / 2f)
                        lineTo(cx - candyW * 0.72f, cy + candyH / 2f)
                        close()
                    }
                    drawPath(path = leftPath, color = candyColor.copy(alpha = 0.8f))
                    
                    // Right twisted knot triangle
                    val rightPath = androidx.compose.ui.graphics.Path().apply {
                        moveTo(cx + candyW / 2f, cy)
                        lineTo(cx + candyW * 0.72f, cy - candyH / 2f)
                        lineTo(cx + candyW * 0.72f, cy + candyH / 2f)
                        close()
                    }
                    drawPath(path = rightPath, color = candyColor.copy(alpha = 0.8f))

                    // Solid cute wrapped belly
                    drawRoundRect(
                        color = candyColor,
                        topLeft = Offset(cx - candyW / 2f, cy - candyH / 2f),
                        size = Size(candyW, candyH),
                        cornerRadius = androidx.compose.ui.geometry.CornerRadius(28f, 28f)
                    )
                    // Visual white candy stripe decoration
                    drawRoundRect(
                        color = Color.White.copy(alpha = 0.25f),
                        topLeft = Offset(cx - candyW / 4f, cy - candyH / 2f),
                        size = Size(candyW / 2f, candyH),
                        cornerRadius = androidx.compose.ui.geometry.CornerRadius(0f, 0f)
                    )
                }
            }
        }
    }
}

// ============================================================================
// Gorgeous, Spacious & Minimalist Modern Details Dialog
// ============================================================================
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CandyDetailsDialog(
    candy: CandyItem,
    onDismiss: () -> Unit,
    onEdit: () -> Unit,
    onDelete: () -> Unit
) {
    Dialog(onDismissRequest = onDismiss) {
        Card(
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = 12.dp)
                .testTag("candy_details_dialog"),
            shape = RoundedCornerShape(32.dp),
            colors = CardDefaults.cardColors(containerColor = Color.White),
            elevation = CardDefaults.cardElevation(defaultElevation = 12.dp)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(24.dp)
            ) {
                // Header Row (Category badge and Close simple tag)
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier
                            .clip(RoundedCornerShape(12.dp))
                            .background(
                                if (candy.isBulk) BadgeBulkColor.copy(alpha = 0.1f)
                                else BadgePieceColor.copy(alpha = 0.1f)
                            )
                            .padding(horizontal = 12.dp, vertical = 6.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .size(8.dp)
                                .clip(CircleShape)
                                .background(if (candy.isBulk) BadgeBulkColor else BadgePieceColor)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = if (candy.isBulk) "Dulcería a Granel" else "Mercancía en Caja/Pieza",
                            color = if (candy.isBulk) BadgeBulkColor else BadgePieceColor,
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Black
                        )
                    }

                    // Simple clean close button at top-right
                    IconButton(
                        onClick = onDismiss,
                        modifier = Modifier
                            .size(36.dp)
                            .background(Color.Gray.copy(alpha = 0.08f), CircleShape)
                    ) {
                        Icon(
                            imageVector = Icons.Default.Close,
                            contentDescription = "Cerrar",
                            tint = Color.DarkGray,
                            modifier = Modifier.size(16.dp)
                        )
                    }
                }

                Spacer(modifier = Modifier.height(16.dp))

                // Custom Graphic Illustration
                CandyProductIllustration(
                    name = candy.name,
                    isBulk = candy.isBulk,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(160.dp)
                        .align(Alignment.CenterHorizontally)
                )

                Spacer(modifier = Modifier.height(20.dp))

                // Detailed Candy Name
                Text(
                    text = candy.name,
                    color = LiverpoolDarkGrey,
                    fontSize = 24.sp,
                    fontWeight = FontWeight.Black,
                    lineHeight = 28.sp,
                    textAlign = TextAlign.Start,
                    modifier = Modifier.fillMaxWidth()
                )

                Spacer(modifier = Modifier.height(8.dp))

                // Metadata list (SKU & Location)
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(16.dp)
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "SKU DE TIENDA",
                            color = Color.Gray,
                            fontSize = 9.sp,
                            fontWeight = FontWeight.Bold,
                            letterSpacing = 0.5.sp
                        )
                        Text(
                            text = candy.sku,
                            color = LiverpoolPink,
                            fontFamily = FontFamily.Monospace,
                            fontWeight = FontWeight.Black,
                            fontSize = 14.sp
                        )
                    }
                    
                    if (candy.location.isNotBlank()) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "UBICACIÓN / ESTANTE",
                                color = Color.Gray,
                                fontSize = 9.sp,
                                fontWeight = FontWeight.Bold,
                                letterSpacing = 0.5.sp
                            )
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(
                                    imageVector = Icons.Default.Place,
                                    contentDescription = null,
                                    tint = LiverpoolPink,
                                    modifier = Modifier.size(14.dp)
                                )
                                Spacer(modifier = Modifier.width(4.dp))
                                Text(
                                    text = candy.location,
                                    color = LiverpoolDarkGrey,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 13.sp
                                )
                            }
                        }
                    }
                }

                Spacer(modifier = Modifier.height(16.dp))

                // Highlighted Price Card (Elegant Minimalist Bento Chunk)
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(20.dp))
                        .background(LiverpoolPink.copy(alpha = 0.05f))
                        .border(BorderStroke(1.dp, LiverpoolPink.copy(alpha = 0.12f)), RoundedCornerShape(20.dp))
                        .padding(16.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column {
                            Text(
                                text = if (candy.isBulk) "PRECIO REGULAR POR ${candy.bulkUnit.uppercase()}" else "PRECIO REGULAR INDIVIDUAL",
                                color = Color.Gray,
                                fontSize = 9.sp,
                                fontWeight = FontWeight.Bold,
                                letterSpacing = 0.5.sp
                            )
                            Spacer(modifier = Modifier.height(2.dp))
                            Text(
                                text = "$${String.format("%.2f", candy.price)} ${if (candy.isBulk) "x ${candy.bulkUnit}" else "MXN"}",
                                color = LiverpoolDarkGrey,
                                fontSize = 22.sp,
                                fontWeight = FontWeight.Black
                            )
                        }

                        // Sparkles / Price label decorative icon
                        Box(
                            modifier = Modifier
                                .size(42.dp)
                                .background(LiverpoolPink.copy(alpha = 0.1f), CircleShape),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Default.Sell,
                                contentDescription = null,
                                tint = LiverpoolPink,
                                modifier = Modifier.size(20.dp)
                            )
                        }
                    }
                }

                if (candy.notes.isNotBlank()) {
                    Spacer(modifier = Modifier.height(12.dp))
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(16.dp))
                            .background(Color(0xFFFAFAFA))
                            .padding(12.dp)
                    ) {
                        Text(
                            text = "NOTAS COMPLEMENTARIAS",
                            color = Color.Gray,
                            fontSize = 8.sp,
                            fontWeight = FontWeight.Bold,
                            letterSpacing = 0.5.sp
                        )
                        Spacer(modifier = Modifier.height(2.dp))
                        Text(
                            text = candy.notes,
                            color = Color.DarkGray,
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Medium
                        )
                    }
                }

                // Decorative barcode representation at the bottom as requested: "y hasta abajo el codigo de barras"
                Spacer(modifier = Modifier.height(20.dp))
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(16.dp))
                        .background(Color(0xFFF8F9FA))
                        .border(BorderStroke(1.dp, Color.LightGray.copy(alpha = 0.25f)), RoundedCornerShape(16.dp))
                        .padding(vertical = 12.dp, horizontal = 16.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Text(
                        text = "CÓDIGO DE BARRAS / SKU",
                        color = Color.Gray,
                        fontSize = 8.sp,
                        fontWeight = FontWeight.Bold,
                        letterSpacing = 0.8.sp,
                        modifier = Modifier.padding(bottom = 6.dp)
                    )

                    BarcodeWidget(
                        code = candy.sku,
                        modifier = Modifier
                            .fillMaxWidth(0.85f)
                            .height(44.dp)
                    )
                    
                    Spacer(modifier = Modifier.height(4.dp))
                    
                    Text(
                        text = if (candy.barcode.isBlank()) candy.sku else candy.barcode,
                        fontFamily = FontFamily.Monospace,
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color.Black,
                        letterSpacing = 4.sp
                    )
                }

                // Spacing before extra large, spacious actions
                Spacer(modifier = Modifier.height(24.dp))

                // Extra Large Actions Buttons for high intuitive tapping
                Column(
                    modifier = Modifier.fillMaxWidth(),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    // 1. Large prominent Close (Cerrar) button
                    Button(
                        onClick = onDismiss,
                        colors = ButtonDefaults.buttonColors(containerColor = LiverpoolPink),
                        shape = RoundedCornerShape(16.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .heightIn(min = 54.dp)
                            .testTag("details_close_btn")
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.Center
                        ) {
                            Icon(Icons.Default.ArrowBack, contentDescription = null, tint = Color.White)
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = "Regresar al Catálogo",
                                color = Color.White,
                                fontWeight = FontWeight.Black,
                                fontSize = 16.sp
                            )
                        }
                    }

                    // 2. Large Secondary buttons side-by-side
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        // Edit button
                        OutlinedButton(
                            onClick = onEdit,
                            border = BorderStroke(1.5.dp, LiverpoolPink.copy(alpha = 0.3f)),
                            colors = ButtonDefaults.outlinedButtonColors(containerColor = Color(0xFFFFF0F6)),
                            shape = RoundedCornerShape(16.dp),
                            modifier = Modifier
                                .weight(1f)
                                .heightIn(min = 50.dp)
                                .testTag("details_edit_btn")
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Icon(Icons.Default.Edit, contentDescription = null, tint = LiverpoolPink)
                                Spacer(modifier = Modifier.width(6.dp))
                                Text(
                                    text = "Editar",
                                    color = LiverpoolPink,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 14.sp
                                )
                            }
                        }

                        // Delete button
                        OutlinedButton(
                            onClick = onDelete,
                            border = BorderStroke(1.5.dp, Color(0xFFFFCDD2)),
                            colors = ButtonDefaults.outlinedButtonColors(containerColor = Color(0xFFFFEBEE)),
                            shape = RoundedCornerShape(16.dp),
                            modifier = Modifier
                                .weight(1f)
                                .heightIn(min = 50.dp)
                                .testTag("details_delete_btn")
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Icon(Icons.Default.Delete, contentDescription = null, tint = Color(0xFFC62828))
                                Spacer(modifier = Modifier.width(6.dp))
                                Text(
                                    text = "Eliminar",
                                    color = Color(0xFFC62828),
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 14.sp
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}
