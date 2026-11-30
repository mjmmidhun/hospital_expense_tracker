package com.personal.hospitalexpenses.network

import com.google.gson.annotations.SerializedName

data class ApiResponse(
    val status: String,
    val message: String? = null,
    val entryId: String? = null,
    val users: List<Map<String, Any>>? = null,
    val patients: List<Map<String, Any>>? = null,
    val hospitals: List<Map<String, Any>>? = null,
    val financeSources: List<Map<String, Any>>? = null,
    val hospitalStays: List<Map<String, Any>>? = null,
    val recentExpenses: List<Map<String, Any>>? = null
)

data class ExpensePayload(
    val token: String,
    val action: String = "addExpense",
    val date: String,
    val patient: String,
    val loggedBy: String,
    val category: String,
    val hospital: String,
    val billType: String,
    val paymentMode: String,
    val amount: Double,
    val procedurePurpose: String
)

data class LookupPayload(
    val token: String,
    val action: String = "addLookup",
    val type: String,
    val name: String
)

data class FinancePayload(
    val token: String,
    val action: String = "addFinanceSource",
    val label: String,
    val sourceType: String,
    val totalAllocated: Double
)
