package com.balajiceramics.pricesearch.ui.settings

import java.text.SimpleDateFormat
import java.util.*
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.Upload
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.unit.dp

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SettingsScreen(
    viewModel: SettingsViewModel
) {
    val importState by viewModel.importState.collectAsState()
    val productCount by viewModel.productCount.collectAsState()
    val showSdpNrp by viewModel.showSdpNrp.collectAsState()
    val lastUpdated = remember(productCount) { SimpleDateFormat("dd MMM yyyy", Locale.getDefault()).format(Date()) }

    var showPasswordDialog by remember { mutableStateOf(false) }
    var passwordInput by remember { mutableStateOf("") }
    var passwordError by remember { mutableStateOf<String?>(null) }

    val launcher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.GetContent()
    ) { uri ->
        uri?.let { viewModel.importExcel(it) }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Settings") }
            )
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .padding(innerPadding)
                .padding(16.dp)
                .fillMaxSize()
        ) {
            Card(
                modifier = Modifier.fillMaxWidth(),
                elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text(text = "Price List Status", style = MaterialTheme.typography.titleMedium)
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(text = "Products: $productCount", style = MaterialTheme.typography.bodyLarge)
                    Text(text = "Last Updated: $lastUpdated", style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
            }

            Spacer(modifier = Modifier.height(24.dp))

            Card(
                modifier = Modifier.fillMaxWidth(),
                elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
            ) {
                Row(
                    modifier = Modifier
                        .padding(16.dp)
                        .fillMaxWidth(),
                    verticalAlignment = androidx.compose.ui.Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(text = "Search Results", style = MaterialTheme.typography.titleMedium)
                        Text(text = "Show SDP and NRP in list", style = MaterialTheme.typography.bodyMedium)
                    }
                    Switch(
                        checked = showSdpNrp,
                        onCheckedChange = { viewModel.setShowSdpNrp(it) }
                    )
                }
            }

            Spacer(modifier = Modifier.height(24.dp))

            Button(
                onClick = { launcher.launch("application/vnd.openxmlformats-officedocument.spreadsheetml.sheet") },
                modifier = Modifier.fillMaxWidth()
            ) {
                Icon(Icons.Default.Upload, contentDescription = null)
                Spacer(modifier = Modifier.width(8.dp))
                Text("Import New Price List")
            }

            Spacer(modifier = Modifier.height(16.dp))

            OutlinedButton(
                onClick = { viewModel.clearRecent() },
                modifier = Modifier.fillMaxWidth()
            ) {
                Text("Clear Recent Searches")
            }

            Spacer(modifier = Modifier.height(16.dp))

            OutlinedButton(
                onClick = { showPasswordDialog = true },
                modifier = Modifier.fillMaxWidth(),
                colors = ButtonDefaults.outlinedButtonColors(contentColor = MaterialTheme.colorScheme.error)
            ) {
                Icon(Icons.Default.Delete, contentDescription = null)
                Spacer(modifier = Modifier.width(8.dp))
                Text("Clear Entire Database")
            }

            Spacer(modifier = Modifier.height(24.dp))

            when (val state = importState) {
                is ImportState.Loading -> {
                    CircularProgressIndicator(modifier = Modifier.align(androidx.compose.ui.Alignment.CenterHorizontally))
                    Text("Importing...", modifier = Modifier.align(androidx.compose.ui.Alignment.CenterHorizontally))
                }
                is ImportState.Success -> {
                    AlertDialog(
                        onDismissRequest = { viewModel.resetImportState() },
                        confirmButton = {
                            TextButton(onClick = { viewModel.resetImportState() }) {
                                Text("OK")
                            }
                        },
                        title = { Text("Import Complete") },
                        text = { 
                            Column {
                                Text("${state.count} products imported successfully.")
                                if (state.invalid > 0) {
                                    Text("${state.invalid} rows were invalid.", color = MaterialTheme.colorScheme.error)
                                }
                                if (state.duplicates > 0) {
                                    Text("${state.duplicates} duplicate item codes were skipped.", color = MaterialTheme.colorScheme.tertiary)
                                }
                            }
                        }
                    )
                }
                is ImportState.Error -> {
                    Text(
                        text = state.message,
                        color = MaterialTheme.colorScheme.error,
                        modifier = Modifier.padding(8.dp)
                    )
                }
                else -> {}
            }

            Spacer(modifier = Modifier.weight(1f))

            Row(verticalAlignment = androidx.compose.ui.Alignment.CenterVertically) {
                Icon(Icons.Default.Info, contentDescription = null, tint = MaterialTheme.colorScheme.secondary)
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = "Balaji Ceramics Price Search v1.0",
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.secondary
                )
            }
        }

        if (showPasswordDialog) {
            AlertDialog(
                onDismissRequest = {
                    showPasswordDialog = false
                    passwordInput = ""
                    passwordError = null
                },
                title = { Text("Confirm Deletion") },
                text = {
                    Column {
                        Text("Please enter the admin password to clear the entire product database.")
                        Spacer(modifier = Modifier.height(16.dp))
                        OutlinedTextField(
                            value = passwordInput,
                            onValueChange = {
                                passwordInput = it
                                passwordError = null
                            },
                            label = { Text("Password") },
                            isError = passwordError != null,
                            supportingText = { passwordError?.let { Text(it) } },
                            visualTransformation = PasswordVisualTransformation(),
                            keyboardOptions = androidx.compose.foundation.text.KeyboardOptions(keyboardType = KeyboardType.Number),
                            singleLine = true,
                            modifier = Modifier.fillMaxWidth()
                        )
                    }
                },
                confirmButton = {
                    TextButton(onClick = {
                        viewModel.clearDatabase(
                            password = passwordInput,
                            onSuccess = {
                                showPasswordDialog = false
                                passwordInput = ""
                            },
                            onError = { passwordError = it }
                        )
                    }) {
                        Text("Delete Everything")
                    }
                },
                dismissButton = {
                    TextButton(onClick = {
                        showPasswordDialog = false
                        passwordInput = ""
                        passwordError = null
                    }) {
                        Text("Cancel")
                    }
                }
            )
        }
    }
}
