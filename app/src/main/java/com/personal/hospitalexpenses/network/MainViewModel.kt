package com.personal.hospitalexpenses

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.personal.hospitalexpenses.network.*
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

data class AppState(
    val isLoading: Boolean = false,
    val activeUser: String = "Rahul",
    val selectedPatient: String = "Mummy",
    val users: List<String> = listOf("Rahul"),
    val patients: List<String> = listOf("Mummy"),
    val hospitals: List<String> = listOf("Apollo Hospital", "St Johns Hospital"),
    val financeSources: List<Pair<String, Double>> = listOf(
        "Reserve (HDFC Loan)" to 731547.0,
        "Cash" to 49052.0
    ),
    val totalExpenditure: Double = 268453.0,
    val remainingReserve: Double = 731547.0,
    val recentEntries: List<Map<String, Any>> = emptyList(),
    val errorMessage: String? = null,
    val successMessage: String? = null
)

class MainViewModel : ViewModel() {
    private val _uiState = MutableStateFlow(AppState())
    val uiState = _uiState.asStateFlow()

    private val api = ApiService.create()
    private val token = "MY_SECURE_HOSPITAL_APP_TOKEN_2026"

    init {
        refreshData()
    }

    fun refreshData() {
        viewModelScope.launch {
            _uiState.value = _uiState.value.copy(isLoading = true)

            try {
                val res = api.getInitialData(token = token)

                if (res.isSuccessful && res.body()?.status == "success") {
                    val body = res.body()!!
                    val uList = body.users
                        ?.mapNotNull { it["User_Name"]?.toString() }
                        ?: listOf("Rahul")
                    val pList = body.patients
                        ?.mapNotNull { it["Patient_Name"]?.toString() }
                        ?: listOf("Mummy")
                    val hList = body.hospitals
                        ?.mapNotNull { it["Hospital_Name"]?.toString() }
                        ?: listOf("Apollo", "St Johns")

                    _uiState.value = _uiState.value.copy(
                        isLoading = false,
                        users = uList,
                        patients = pList,
                        hospitals = hList,
                        recentEntries = body.recentExpenses ?: emptyList()
                    )
                } else {
                    _uiState.value = _uiState.value.copy(
                        isLoading = false,
                        errorMessage = res.body()?.message ?: "Error connecting"
                    )
                }
            } catch (e: Exception) {
                _uiState.value = _uiState.value.copy(
                    isLoading = false,
                    errorMessage = e.localizedMessage
                )
            }
        }
    }

    fun setActiveUser(user: String) {
        _uiState.value = _uiState.value.copy(activeUser = user)
    }

    fun setSelectedPatient(p: String) {
        _uiState.value = _uiState.value.copy(selectedPatient = p)
    }

    fun addLookup(type: String, name: String) {
        viewModelScope.launch {
            _uiState.value = _uiState.value.copy(isLoading = true, errorMessage = null)
            try {
                val res = api.addLookup(
                    LookupPayload(
                        token = token,
                        type = type,
                        name = name
                    )
                )
                if (res.isSuccessful && res.body()?.status == "success") {
                    refreshData()
                } else {
                    _uiState.value = _uiState.value.copy(
                        isLoading = false,
                        errorMessage = res.body()?.message ?: "Failed to add $type"
                    )
                }
            } catch (e: Exception) {
                _uiState.value = _uiState.value.copy(
                    isLoading = false,
                    errorMessage = e.localizedMessage ?: "Network error"
                )
            }
        }
    }

    fun submitExpense(
        category: String,
        hospital: String,
        billType: String,
        paymentMode: String,
        amount: Double,
        purpose: String
    ) {
        viewModelScope.launch {
            _uiState.value = _uiState.value.copy(isLoading = true, errorMessage = null)

            try {
                val res = api.submitExpense(
                    ExpensePayload(
                        token = token,
                        date = java.text.SimpleDateFormat(
                            "yyyy-MM-dd",
                            java.util.Locale.getDefault()
                        ).format(java.util.Date()),
                        patient = _uiState.value.selectedPatient,
                        loggedBy = _uiState.value.activeUser,
                        category = category,
                        hospital = hospital,
                        billType = billType,
                        paymentMode = paymentMode,
                        amount = amount,
                        procedurePurpose = purpose
                    )
                )

                if (res.isSuccessful && res.body()?.status == "success") {
                    _uiState.value = _uiState.value.copy(
                        successMessage = "Saved successfully!"
                    )
                    refreshData()
                } else {
                    _uiState.value = _uiState.value.copy(
                        isLoading = false,
                        errorMessage = res.body()?.message ?: "Failed to submit"
                    )
                }
            } catch (e: Exception) {
                _uiState.value = _uiState.value.copy(
                    isLoading = false,
                    errorMessage = e.localizedMessage ?: "Network error"
                )
            }
        }
    }
}
