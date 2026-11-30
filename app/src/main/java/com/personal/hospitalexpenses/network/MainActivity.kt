package com.personal.hospitalexpenses

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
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
import androidx.lifecycle.viewmodel.compose.viewModel

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        setContent {
            MaterialTheme(
                colorScheme = lightColorScheme(
                    primary = Color(0xFF0D5C75),
                    secondary = Color(0xFF137547),
                    background = Color(0xFFF7F9FB)
                )
            ) {
                HospitalExpenseApp()
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HospitalExpenseApp(vm: MainViewModel = viewModel()) {
    val state by vm.uiState.collectAsState()
    var selectedTab by remember { mutableIntStateOf(0) }
    var showAddUserDialog by remember { mutableStateOf(false) }
    var showAddPatientDialog by remember { mutableStateOf(false) }

    Scaffold(
        topBar = {
            Column(
                modifier = Modifier
                    .background(MaterialTheme.colorScheme.primary)
                    .padding(12.dp)
            ) {
                Text(
                    text = "Hospital Expenses",
                    color = Color.White,
                    fontWeight = FontWeight.Bold,
                    fontSize = 18.sp
                )

                Spacer(modifier = Modifier.height(8.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    // Active User Chip
                    Surface(
                        shape = RoundedCornerShape(16.dp),
                        color = Color.White.copy(alpha = 0.2f),
                        modifier = Modifier.clickable {
                            showAddUserDialog = true
                        }
                    ) {
                        Row(
                            modifier = Modifier.padding(
                                horizontal = 10.dp,
                                vertical = 6.dp
                            ),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(
                                imageVector = Icons.Default.Person,
                                contentDescription = null,
                                tint = Color.White,
                                modifier = Modifier.size(16.dp)
                            )
                            Spacer(Modifier.width(4.dp))
                            Text(
                                text = "User: ${state.activeUser}",
                                color = Color.White,
                                fontSize = 13.sp
                            )
                            Spacer(Modifier.width(4.dp))
                            Icon(
                                imageVector = Icons.Default.Add,
                                contentDescription = "Add User",
                                tint = Color.White,
                                modifier = Modifier.size(14.dp)
                            )
                        }
                    }

                    // Active Patient Chip
                    Surface(
                        shape = RoundedCornerShape(16.dp),
                        color = Color.White.copy(alpha = 0.2f),
                        modifier = Modifier.clickable {
                            showAddPatientDialog = true
                        }
                    ) {
                        Row(
                            modifier = Modifier.padding(
                                horizontal = 10.dp,
                                vertical = 6.dp
                            ),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(
                                imageVector = Icons.Default.Face,
                                contentDescription = null,
                                tint = Color.White,
                                modifier = Modifier.size(16.dp)
                            )
                            Spacer(Modifier.width(4.dp))
                            Text(
                                text = "Patient: ${state.selectedPatient}",
                                color = Color.White,
                                fontSize = 13.sp
                            )
                            Spacer(Modifier.width(4.dp))
                            Icon(
                                imageVector = Icons.Default.Add,
                                contentDescription = "Add Patient",
                                tint = Color.White,
                                modifier = Modifier.size(14.dp)
                            )
                        }
                    }
                }
            }
        },
        bottomBar = {
            NavigationBar {
                NavigationBarItem(
                    selected = selectedTab == 0,
                    onClick = { selectedTab = 0 },
                    icon = {
                        Icon(
                            Icons.Default.EditNote,
                            contentDescription = "Entries"
                        )
                    },
                    label = { Text("Entries") }
                )
                NavigationBarItem(
                    selected = selectedTab == 1,
                    onClick = { selectedTab = 1 },
                    icon = {
                        Icon(
                            Icons.Default.QueryStats,
                            contentDescription = "Summary"
                        )
                    },
                    label = { Text("Summary") }
                )
                NavigationBarItem(
                    selected = selectedTab == 2,
                    onClick = { selectedTab = 2 },
                    icon = {
                        Icon(
                            Icons.Default.AccountBalanceWallet,
                            contentDescription = "Finance"
                        )
                    },
                    label = { Text("Finance") }
                )
            }
        }
    ) { padding ->
        Box(
            modifier = Modifier
                .padding(padding)
                .fillMaxSize()
        ) {
            when (selectedTab) {
                0 -> EntriesScreen(vm, state)
                1 -> SummaryScreen(state)
                2 -> FinanceScreen(state)
            }

            if (state.isLoading) {
                CircularProgressIndicator(
                    modifier = Modifier.align(Alignment.Center)
                )
            }
        }
    }

    // Add User Dialog
    if (showAddUserDialog) {
        var newName by remember { mutableStateOf("") }

        AlertDialog(
            onDismissRequest = { showAddUserDialog = false },
            title = { Text("Add Family Attendee") },
            text = {
                OutlinedTextField(
                    value = newName,
                    onValueChange = { newName = it },
                    label = { Text("Name") }
                )
            },
            confirmButton = {
                Button(
                    onClick = {
                        if (newName.isNotBlank()) {
                            vm.addLookup("Users", newName)
                            vm.setActiveUser(newName)
                            showAddUserDialog = false
                        }
                    }
                ) {
                    Text("Add")
                }
            }
        )
    }

    // Add Patient Dialog
    if (showAddPatientDialog) {
        var newPat by remember { mutableStateOf("") }

        AlertDialog(
            onDismissRequest = { showAddPatientDialog = false },
            title = { Text("Add Patient") },
            text = {
                OutlinedTextField(
                    value = newPat,
                    onValueChange = { newPat = it },
                    label = { Text("Patient Name") }
                )
            },
            confirmButton = {
                Button(
                    onClick = {
                        if (newPat.isNotBlank()) {
                            vm.addLookup("Patients", newPat)
                            vm.setSelectedPatient(newPat)
                            showAddPatientDialog = false
                        }
                    }
                ) {
                    Text("Add")
                }
            }
        )
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun EntriesScreen(vm: MainViewModel, state: AppState) {
    var category by remember { mutableStateOf("Hospital") }
    var hospital by remember { mutableStateOf("Apollo Hospital") }
    var billType by remember { mutableStateOf("Advance") }
    var paymentMode by remember { mutableStateOf("Reserve (HDFC Loan)") }
    var amountText by remember { mutableStateOf("") }
    var purpose by remember { mutableStateOf("") }
    var isSubmitting by remember { mutableStateOf(false) }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp)
    ) {
        item {
            Card(
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text(
                        text = "Add New Expense",
                        fontWeight = FontWeight.Bold,
                        fontSize = 16.sp
                    )

                    Spacer(Modifier.height(12.dp))

                    // Category Filter Chips
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        listOf("Hospital", "Consultation", "Pharmacy").forEach { cat ->
                            FilterChip(
                                selected = category == cat,
                                onClick = { category = cat },
                                label = { Text(cat) }
                            )
                        }
                    }

                    Spacer(Modifier.height(8.dp))

                    if (category != "Pharmacy") {
                        OutlinedTextField(
                            value = hospital,
                            onValueChange = { hospital = it },
                            label = { Text("Hospital Name") },
                            modifier = Modifier.fillMaxWidth()
                        )
                    }

                    Spacer(Modifier.height(8.dp))

                    // Bill Type Chips
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        listOf("Advance", "Regular", "Final Settlement").forEach { type ->
                            FilterChip(
                                selected = billType == type,
                                onClick = { billType = type },
                                label = { Text(type) }
                            )
                        }
                    }

                    Spacer(Modifier.height(8.dp))

                    OutlinedTextField(
                        value = paymentMode,
                        onValueChange = { paymentMode = it },
                        label = { Text("Payment Mode / Fund Source") },
                        modifier = Modifier.fillMaxWidth()
                    )

                    Spacer(Modifier.height(8.dp))

                    OutlinedTextField(
                        value = amountText,
                        onValueChange = { amountText = it },
                        label = { Text("Amount Paid (₹)") },
                        modifier = Modifier.fillMaxWidth()
                    )

                    Spacer(Modifier.height(8.dp))

                    OutlinedTextField(
                        value = purpose,
                        onValueChange = { purpose = it },
                        label = { Text("Procedure / Purpose Note") },
                        modifier = Modifier.fillMaxWidth()
                    )

                    Spacer(Modifier.height(16.dp))

                    Button(
                        onClick = {
                            if (!isSubmitting && amountText.toDoubleOrNull() != null) {
                                isSubmitting = true
                                vm.submitExpense(
                                    category = category,
                                    hospital = hospital,
                                    billType = billType,
                                    paymentMode = paymentMode,
                                    amount = amountText.toDouble(),
                                    purpose = purpose
                                )
                                amountText = ""
                                purpose = ""
                                isSubmitting = false
                            }
                        },
                        modifier = Modifier.fillMaxWidth(),
                        enabled = !isSubmitting && !state.isLoading
                    ) {
                        Text(if (isSubmitting) "Logging..." else "Submit Expense")
                    }
                }
            }

            Spacer(Modifier.height(20.dp))

            Text(
                text = "Recent Entries",
                fontWeight = FontWeight.Bold,
                fontSize = 16.sp
            )

            Spacer(Modifier.height(8.dp))
        }

        items(state.recentEntries) { item ->
            Card(
                shape = RoundedCornerShape(8.dp),
                colors = CardDefaults.cardColors(containerColor = Color.White),
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 4.dp)
            ) {
                Row(
                    modifier = Modifier
                        .padding(12.dp)
                        .fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column {
                        Text(
                            text = item["Procedure_Purpose"]?.toString()
                                ?: "Medical Bill",
                            fontWeight = FontWeight.SemiBold
                        )
                        Text(
                            text = "${item["Category"]} • ${item["Payment_Mode"]}",
                            fontSize = 12.sp,
                            color = Color.Gray
                        )
                    }

                    Text(
                        text = "₹${item["Amount_INR"]}",
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.primary
                    )
                }
            }
        }
    }
}

@Composable
fun SummaryScreen(state: AppState) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp)
    ) {
        Card(
            shape = RoundedCornerShape(12.dp),
            colors = CardDefaults.cardColors(
                containerColor = MaterialTheme.colorScheme.primary
            ),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(modifier = Modifier.padding(16.dp)) {
                Text(
                    text = "Total Patient Expenditure",
                    color = Color.White.copy(alpha = 0.8f),
                    fontSize = 13.sp
                )
                Text(
                    text = "₹2,68,453.00",
                    color = Color.White,
                    fontWeight = FontWeight.Bold,
                    fontSize = 26.sp
                )
                Spacer(Modifier.height(8.dp))
                Text(
                    text = "Remaining Reserve (HDFC Loan): ₹7,31,547.00",
                    color = Color.White.copy(alpha = 0.9f),
                    fontSize = 14.sp
                )
            }
        }

        Spacer(Modifier.height(16.dp))

        Text(
            text = "Facility Stays Duration",
            fontWeight = FontWeight.Bold,
            fontSize = 16.sp
        )

        Spacer(Modifier.height(8.dp))

        Card(modifier = Modifier.fillMaxWidth()) {
            Column(modifier = Modifier.padding(12.dp)) {
                Text(
                    text = "Apollo Hospital: 5 Days (14 Sep – 19 Sep 2026)",
                    fontWeight = FontWeight.Medium
                )
                Divider(Modifier.padding(vertical = 8.dp))
                Text(
                    text = "St. Johns Hospital: 6 Days (18 Sep – 24 Sep 2026)",
                    fontWeight = FontWeight.Medium
                )
            }
        }
    }
}

@Composable
fun FinanceScreen(state: AppState) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp)
    ) {
        Text(
            text = "Capital Pools & Reserves",
            fontWeight = FontWeight.Bold,
            fontSize = 18.sp
        )

        Spacer(Modifier.height(12.dp))

        Card(modifier = Modifier.fillMaxWidth()) {
            Column(modifier = Modifier.padding(14.dp)) {
                Text(
                    text = "HDFC Bank Personal Loan",
                    fontWeight = FontWeight.Bold
                )
                Text(
                    text = "Allocated: ₹10,00,000 | Spent: ₹2,68,453",
                    fontSize = 13.sp,
                    color = Color.Gray
                )
                Spacer(Modifier.height(4.dp))
                Text(
                    text = "Available: ₹7,31,547.00",
                    fontWeight = FontWeight.SemiBold,
                    color = MaterialTheme.colorScheme.secondary
                )
            }
        }
    }
}
