package com.example.complainticket.view

import android.net.Uri
import android.os.Bundle
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.livedata.observeAsState
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.ViewModelProvider
import coil.compose.AsyncImage
import com.example.complainticket.repository.ProductRepositoryImpl
import com.example.complainticket.viewmodel.ProductViewModel
import com.example.complainticket.viewmodel.ProductViewModelFactory
import com.example.complainticket.ui.theme.ComplaintTicketTheme

class EditProductActivity : ComponentActivity() {

    private lateinit var productViewModel: ProductViewModel
    private var productId: String = ""

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        productId = intent.getStringExtra("product_id") ?: ""
        if (productId.isEmpty()) {
            Toast.makeText(this, "Invalid complaint ID", Toast.LENGTH_SHORT).show()
            finish()
            return
        }

        val repository = ProductRepositoryImpl()
        productViewModel = ViewModelProvider(
            this,
            ProductViewModelFactory(repository)
        )[ProductViewModel::class.java]

        enableEdgeToEdge()
        setContent {
            ComplaintTicketTheme {
                EditComplaintScreen(productViewModel, productId) {
                    finish()
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun EditComplaintScreen(
    productViewModel: ProductViewModel,
    productId: String,
    onNavigateBack: () -> Unit
) {
    val context = LocalContext.current

    val primaryColor = MaterialTheme.colorScheme.primary
    val backgroundColor = MaterialTheme.colorScheme.background
    val cardColor = MaterialTheme.colorScheme.surface
    val textColor = MaterialTheme.colorScheme.onSurface

    // Observe product data
    val product by productViewModel.products.observeAsState()

    // Form states
    var complaintName by remember { mutableStateOf("") }
    var priority by remember { mutableStateOf("Medium") }
    var description by remember { mutableStateOf("") }
    var department by remember { mutableStateOf("") }
    var location by remember { mutableStateOf("") }
    var selectedImageUri by remember { mutableStateOf<Uri?>(null) }
    var imageUrl by remember { mutableStateOf("") }

    // UI states
    var isLoading by remember { mutableStateOf(false) }
    var isUploadingImage by remember { mutableStateOf(false) }
    var isFormInitialized by remember { mutableStateOf(false) }
    var showPriorityDropdown by remember { mutableStateOf(false) }
    var showDepartmentDropdown by remember { mutableStateOf(false) }

    // Dropdown options
    val priorityOptions = listOf("Low", "Medium", "High", "Urgent")
    val departmentOptions = listOf("IT", "HR", "Facilities", "Finance", "Admin", "Security", "Maintenance", "Other")

    // Load product data
    LaunchedEffect(productId) {
        productViewModel.getProductByID(productId)
    }

    // Initialize form when product data is loaded
    LaunchedEffect(product) {
        product?.let { p ->
            if (!isFormInitialized) {
                complaintName = p.productName
                priority = when (p.price.toInt()) {
                    1 -> "Low"
                    2 -> "Medium"
                    3 -> "High"
                    4 -> "Urgent"
                    else -> "Medium"
                }

                // Extract location from description if it exists
                val desc = p.description
                val locationIndex = desc.indexOf(" | Location: ")
                if (locationIndex != -1) {
                    description = desc.substring(0, locationIndex)
                    location = desc.substring(locationIndex + 12)
                } else {
                    description = desc
                    location = ""
                }

                department = p.category
                imageUrl = p.image
                isFormInitialized = true
            }
        }
    }

    // Image picker launcher
    val imagePickerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.GetContent()
    ) { uri: Uri? ->
        uri?.let {
            selectedImageUri = it
            isUploadingImage = true

            productViewModel.uploadImage(context, it) { uploadedImageUrl ->
                isUploadingImage = false
                if (uploadedImageUrl != null) {
                    imageUrl = uploadedImageUrl
                    Toast.makeText(context, "✅ Evidence updated successfully!", Toast.LENGTH_SHORT).show()
                } else {
                    Toast.makeText(context, "❌ Failed to update evidence", Toast.LENGTH_SHORT).show()
                }
            }
        }
    }

    // Validation
    val isFormValid = complaintName.isNotBlank() &&
            priority.isNotBlank() &&
            department.isNotBlank() &&
            location.isNotBlank()

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Text(
                        "Edit Complaint",
                        color = MaterialTheme.colorScheme.onPrimary,
                        fontWeight = FontWeight.Bold
                    )
                },
                navigationIcon = {
                    IconButton(onClick = onNavigateBack) {
                        Icon(
                            imageVector = Icons.Default.ArrowBack,
                            contentDescription = "Back",
                            tint = MaterialTheme.colorScheme.onPrimary
                        )
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = primaryColor
                )
            )
        }
    ) { innerPadding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    brush = Brush.verticalGradient(
                        colors = listOf(backgroundColor, backgroundColor.copy(alpha = 0.8f), backgroundColor)
                    )
                )
        ) {
            if (product == null) {
                // Loading product data
                Box(
                    modifier = Modifier.fillMaxSize(),
                    contentAlignment = Alignment.Center
                ) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        CircularProgressIndicator(color = primaryColor)
                        Spacer(modifier = Modifier.height(16.dp))
                        Text(
                            "Loading complaint details...",
                            color = textColor
                        )
                    }
                }
            } else {
                Column(
                    modifier = Modifier
                        .padding(innerPadding)
                        .padding(16.dp)
                        .fillMaxSize()
                        .verticalScroll(rememberScrollState())
                ) {
                    // Evidence Upload Section
                    Card(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(200.dp)
                            .shadow(4.dp, RoundedCornerShape(12.dp)),
                        shape = RoundedCornerShape(12.dp),
                        colors = CardDefaults.cardColors(containerColor = cardColor)
                    ) {
                        Box(
                            modifier = Modifier
                                .fillMaxSize()
                                .clickable { imagePickerLauncher.launch("image/*") },
                            contentAlignment = Alignment.Center
                        ) {
                            when {
                                isUploadingImage -> {
                                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                        CircularProgressIndicator(color = primaryColor)
                                        Spacer(modifier = Modifier.height(8.dp))
                                        Text(
                                            "Updating evidence...",
                                            color = textColor,
                                            fontSize = 14.sp
                                        )
                                    }
                                }
                                selectedImageUri != null -> {
                                    AsyncImage(
                                        model = selectedImageUri,
                                        contentDescription = "Updated Evidence",
                                        modifier = Modifier.fillMaxSize(),
                                        contentScale = ContentScale.Crop
                                    )
                                }
                                imageUrl.isNotEmpty() -> {
                                    AsyncImage(
                                        model = imageUrl,
                                        contentDescription = "Complaint Evidence",
                                        modifier = Modifier.fillMaxSize(),
                                        contentScale = ContentScale.Crop
                                    )
                                }
                                else -> {
                                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                        Icon(
                                            imageVector = Icons.Default.Edit,
                                            contentDescription = "Change Evidence",
                                            tint = primaryColor,
                                            modifier = Modifier.size(48.dp)
                                        )
                                        Text(
                                            "Tap to update evidence",
                                            color = Color.Gray,
                                            textAlign = TextAlign.Center
                                        )
                                    }
                                }
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(24.dp))

                    // Complaint Name (instead of Product Name)
                    OutlinedTextField(
                        value = complaintName,
                        onValueChange = { complaintName = it },
                        label = { Text("Complaint Name *") },
                        placeholder = { Text("Brief description of the issue") },
                        leadingIcon = {
                            Icon(
                                imageVector = Icons.Default.Assignment,
                                contentDescription = null,
                                tint = primaryColor
                            )
                        },
                        modifier = Modifier.fillMaxWidth(),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = primaryColor,
                            focusedLabelColor = primaryColor
                        ),
                        singleLine = true
                    )

                    Spacer(modifier = Modifier.height(16.dp))

                    // Priority Dropdown (instead of Price)
                    ExposedDropdownMenuBox(
                        expanded = showPriorityDropdown,
                        onExpandedChange = { showPriorityDropdown = !showPriorityDropdown }
                    ) {
                        OutlinedTextField(
                            value = priority,
                            onValueChange = { },
                            readOnly = true,
                            label = { Text("Priority *") },
                            leadingIcon = {
                                Icon(
                                    imageVector = Icons.Default.PriorityHigh,
                                    contentDescription = null,
                                    tint = when (priority) {
                                        "Low" -> Color(0xFF4CAF50)
                                        "Medium" -> Color(0xFFFF9800)
                                        "High" -> Color(0xFFFF5722)
                                        "Urgent" -> Color(0xFFE91E63)
                                        else -> primaryColor
                                    }
                                )
                            },
                            trailingIcon = {
                                ExposedDropdownMenuDefaults.TrailingIcon(expanded = showPriorityDropdown)
                            },
                            modifier = Modifier
                                .fillMaxWidth()
                                .menuAnchor(),
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedBorderColor = primaryColor,
                                focusedLabelColor = primaryColor
                            )
                        )
                        ExposedDropdownMenu(
                            expanded = showPriorityDropdown,
                            onDismissRequest = { showPriorityDropdown = false }
                        ) {
                            priorityOptions.forEach { option ->
                                DropdownMenuItem(
                                    text = {
                                        Row(verticalAlignment = Alignment.CenterVertically) {
                                            Icon(
                                                imageVector = when (option) {
                                                    "Low" -> Icons.Default.KeyboardArrowDown
                                                    "Medium" -> Icons.Default.Remove
                                                    "High" -> Icons.Default.KeyboardArrowUp
                                                    "Urgent" -> Icons.Default.Warning
                                                    else -> Icons.Default.PriorityHigh
                                                },
                                                contentDescription = null,
                                                tint = when (option) {
                                                    "Low" -> Color(0xFF4CAF50)
                                                    "Medium" -> Color(0xFFFF9800)
                                                    "High" -> Color(0xFFFF5722)
                                                    "Urgent" -> Color(0xFFE91E63)
                                                    else -> primaryColor
                                                },
                                                modifier = Modifier.size(20.dp)
                                            )
                                            Spacer(modifier = Modifier.width(8.dp))
                                            Text(option)
                                        }
                                    },
                                    onClick = {
                                        priority = option
                                        showPriorityDropdown = false
                                    }
                                )
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(16.dp))

                    // Department Dropdown (instead of Category)
                    ExposedDropdownMenuBox(
                        expanded = showDepartmentDropdown,
                        onExpandedChange = { showDepartmentDropdown = !showDepartmentDropdown }
                    ) {
                        OutlinedTextField(
                            value = department,
                            onValueChange = { },
                            readOnly = true,
                            label = { Text("Department *") },
                            leadingIcon = {
                                Icon(
                                    imageVector = Icons.Default.Business,
                                    contentDescription = null,
                                    tint = primaryColor
                                )
                            },
                            trailingIcon = {
                                ExposedDropdownMenuDefaults.TrailingIcon(expanded = showDepartmentDropdown)
                            },
                            modifier = Modifier
                                .fillMaxWidth()
                                .menuAnchor(),
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedBorderColor = primaryColor,
                                focusedLabelColor = primaryColor
                            )
                        )
                        ExposedDropdownMenu(
                            expanded = showDepartmentDropdown,
                            onDismissRequest = { showDepartmentDropdown = false }
                        ) {
                            departmentOptions.forEach { option ->
                                DropdownMenuItem(
                                    text = { Text(option) },
                                    onClick = {
                                        department = option
                                        showDepartmentDropdown = false
                                    }
                                )
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(16.dp))

                    // Location
                    OutlinedTextField(
                        value = location,
                        onValueChange = { location = it },
                        label = { Text("Location *") },
                        placeholder = { Text("Building, Floor, Room number") },
                        leadingIcon = {
                            Icon(
                                imageVector = Icons.Default.LocationOn,
                                contentDescription = null,
                                tint = primaryColor
                            )
                        },
                        modifier = Modifier.fillMaxWidth(),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = primaryColor,
                            focusedLabelColor = primaryColor
                        ),
                        singleLine = true
                    )

                    Spacer(modifier = Modifier.height(16.dp))

                    // Description
                    OutlinedTextField(
                        value = description,
                        onValueChange = { description = it },
                        label = { Text("Detailed Description") },
                        placeholder = { Text("Provide detailed information about the issue...") },
                        leadingIcon = {
                            Icon(
                                imageVector = Icons.Default.Description,
                                contentDescription = null,
                                tint = primaryColor
                            )
                        },
                        modifier = Modifier.fillMaxWidth(),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = primaryColor,
                            focusedLabelColor = primaryColor
                        ),
                        maxLines = 3,
                        minLines = 3
                    )

                    Spacer(modifier = Modifier.height(32.dp))

                    // Update Complaint Button
                    Button(
                        onClick = {
                            if (!isFormValid) {
                                Toast.makeText(context, "❌ Please fill all required fields", Toast.LENGTH_SHORT).show()
                                return@Button
                            }

                            isLoading = true
                            val productData = mutableMapOf<String, Any?>(
                                "productName" to complaintName,
                                "price" to when (priority) {
                                    "Low" -> 1.0
                                    "Medium" -> 2.0
                                    "High" -> 3.0
                                    "Urgent" -> 4.0
                                    else -> 2.0
                                },
                                "description" to if (location.isNotBlank()) "$description | Location: $location" else description,
                                "category" to department,
                                "image" to imageUrl
                            )

                            productViewModel.updateProduct(productId, productData) { success, message ->
                                isLoading = false
                                if (success) {
                                    Toast.makeText(context, "✅ Complaint updated successfully!", Toast.LENGTH_SHORT).show()
                                    onNavigateBack()
                                } else {
                                    Toast.makeText(context, "❌ $message", Toast.LENGTH_LONG).show()
                                }
                            }
                        },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(56.dp),
                        enabled = isFormValid && !isLoading && !isUploadingImage,
                        colors = ButtonDefaults.buttonColors(containerColor = primaryColor),
                        shape = RoundedCornerShape(12.dp)
                    ) {
                        if (isLoading) {
                            CircularProgressIndicator(
                                color = MaterialTheme.colorScheme.onPrimary,
                                modifier = Modifier.size(20.dp)
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Text("Updating complaint...")
                        } else {
                            Icon(
                                imageVector = Icons.Default.Update,
                                contentDescription = null,
                                modifier = Modifier.size(20.dp)
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                "Update Complaint",
                                fontSize = 16.sp,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(16.dp))

                    // Info Card
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        colors = CardDefaults.cardColors(
                            containerColor = primaryColor.copy(alpha = 0.1f)
                        ),
                        shape = RoundedCornerShape(12.dp)
                    ) {
                        Row(
                            modifier = Modifier.padding(16.dp),
                            verticalAlignment = Alignment.Top
                        ) {
                            Icon(
                                imageVector = Icons.Default.Info,
                                contentDescription = null,
                                tint = primaryColor,
                                modifier = Modifier.size(20.dp)
                            )
                            Spacer(modifier = Modifier.width(12.dp))
                            Column {
                                Text(
                                    "Update Information",
                                    fontWeight = FontWeight.Bold,
                                    color = primaryColor
                                )
                                Spacer(modifier = Modifier.height(4.dp))
                                Text(
                                    "• Changes are tracked and logged\n• Evidence updates are optional\n• Priority changes may affect resolution time\n• All fields marked with * are required",
                                    fontSize = 14.sp,
                                    color = textColor.copy(alpha = 0.8f)
                                )
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(16.dp))
                }
            }
        }
    }
}
