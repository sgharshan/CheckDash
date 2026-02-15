package com.example.shopapp.ui

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.shopapp.data.ScratchCard
import com.example.shopapp.data.ShiftReport
import com.example.shopapp.data.ShiftRepository
import com.example.shopapp.data.StaffShift
import com.example.shopapp.data.Temperatures
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

import com.example.shopapp.data.AppSettings
import com.example.shopapp.data.SettingsRepository

class ShiftViewModel(application: Application) : AndroidViewModel(application) {
    private val repository = ShiftRepository(application)
    private val settingsRepository = SettingsRepository(application)
    
    private val _uiState = MutableStateFlow(ShiftReport())
    val uiState: StateFlow<ShiftReport> = _uiState.asStateFlow()

    private val _appSettings = MutableStateFlow(AppSettings())
    val appSettings: StateFlow<AppSettings> = _appSettings.asStateFlow()

    private val _historyList = MutableStateFlow<List<java.io.File>>(emptyList())
    val historyList: StateFlow<List<java.io.File>> = _historyList.asStateFlow()

    init {
        loadData()
        loadSettings()
        loadHistory()
    }
    
    fun loadHistory() {
        viewModelScope.launch {
            _historyList.value = withContext(Dispatchers.IO) {
                repository.getHistoryList()
            }
        }
    }
    
    fun endShift() {
        viewModelScope.launch {
            // Save current report to history
            withContext(Dispatchers.IO) {
                repository.saveToHistory(_uiState.value)
            }
            
            // Allow resetting or just notify saved
            loadHistory()
        }
    }

    // Call this when user wants to view a past report
    fun loadHistoryReport(file: java.io.File) {
        viewModelScope.launch {
            _uiState.value = withContext(Dispatchers.IO) {
                repository.loadHistoryReport(file)
            }
        }
    }

    fun deleteHistoryItem(file: java.io.File) {
        viewModelScope.launch {
            withContext(Dispatchers.IO) {
                repository.deleteHistoryItem(file)
            }
            loadHistory()
        }
    }

    fun loadData() {
        viewModelScope.launch {
            _uiState.value = withContext(Dispatchers.IO) {
                repository.loadShiftReport()
            }
        }
    }

    fun loadSettings() {
        viewModelScope.launch {
            _appSettings.value = withContext(Dispatchers.IO) {
                settingsRepository.loadSettings()
            }
            // If report is empty/fresh, maybe we should update prices? 
            // For now, let's just make sure when we Reset, we use new prices.
        }
    }

    private fun saveData() {
        viewModelScope.launch {
            withContext(Dispatchers.IO) {
                repository.saveShiftReport(_uiState.value)
            }
        }
    }
    
    private fun saveSettings() {
        viewModelScope.launch {
            withContext(Dispatchers.IO) {
                settingsRepository.saveSettings(_appSettings.value)
            }
        }
    }

    fun updateShopName(name: String) {
        _appSettings.update { it.copy(shopName = name) }
        saveSettings()
    }

    fun updatePasscode(passcode: String?) {
        _appSettings.update { it.copy(passcode = passcode) }
        saveSettings()
    }

    fun updateCardPrice(index: Int, price: Int) {
        _appSettings.update { current ->
            val newPrices = current.cardPrices.toMutableMap()
            newPrices[index] = price
            current.copy(cardPrices = newPrices)
        }
        saveSettings()
        
        // Also update current state if it exists
        _uiState.update { currentState ->
            val newCards = currentState.scratchCards.toMutableList()
            val cardIndex = newCards.indexOfFirst { it.index == index }
            if (cardIndex != -1) {
                newCards[cardIndex] = newCards[cardIndex].copy(price = price)
            }
            currentState.copy(scratchCards = newCards)
        }
        saveData()
    }

    fun updateStaff(index: Int, update: (StaffShift) -> StaffShift) {
        _uiState.update { currentState ->
            val newStaff = currentState.staff.toMutableList()
            if (index in newStaff.indices) {
                newStaff[index] = update(newStaff[index])
            }
            currentState.copy(staff = newStaff)
        }
        saveData()
    }

    fun addStaffMember() {
        _uiState.update { currentState ->
            val newStaff = currentState.staff.toMutableList()
            val newId = (newStaff.maxOfOrNull { it.id } ?: 0) + 1
            newStaff.add(StaffShift(id = newId))
            currentState.copy(staff = newStaff)
        }
        saveData()
    }

    fun removeStaffMember(index: Int) {
        _uiState.update { currentState ->
            val newStaff = currentState.staff.toMutableList()
            if (index in newStaff.indices) {
                newStaff.removeAt(index)
            }
            currentState.copy(staff = newStaff)
        }
        saveData()
    }

    fun updateScratchCard(index: Int, update: (ScratchCard) -> ScratchCard) {
        _uiState.update { currentState ->
            val newCards = currentState.scratchCards.toMutableList()
            val cardIndex = newCards.indexOfFirst { it.index == index }
            if (cardIndex != -1) {
                newCards[cardIndex] = update(newCards[cardIndex])
            }
            currentState.copy(scratchCards = newCards)
        }
        saveData()
    }

    fun updateTemperatures(newTemperatures: Temperatures) {
        _uiState.update { currentState ->
            currentState.copy(temperatures = newTemperatures)
        }
        saveData()
    }



    fun reset() {
        // Reset to empty report, but use CURRENT configured prices
        val currentPrices = _appSettings.value.cardPrices
        val defaultCards = (1..20).map { 
            ScratchCard(it, currentPrices[it] ?: 0) 
        }
        
        _uiState.value = ShiftReport(scratchCards = defaultCards)
        repository.clearData()
    }

    fun getTotalSales(): Int {
        return _uiState.value.scratchCards.sumOf { it.total }
    }
    
    fun getTotalHours(): String {
        var totalMinutes = 0
        _uiState.value.staff.forEach { staff ->
             if (staff.shiftStart.isNotEmpty() && staff.shiftEnd.isNotEmpty()) {
                try {
                    val startParts = staff.shiftStart.split(":")
                    val endParts = staff.shiftEnd.split(":")
                    val startMin = startParts[0].toInt() * 60 + startParts[1].toInt()
                    val endMin = endParts[0].toInt() * 60 + endParts[1].toInt()
                    val diff = endMin - startMin
                    if (diff > 0) {
                        totalMinutes += diff
                    }
                } catch (e: Exception) {
                    // Ignore invalid times
                }
            }
        }
        val hours = totalMinutes / 60
        val minutes = totalMinutes % 60
        return "${hours}h ${minutes}m"
    }

    fun generatePdf() {
        val generator = com.example.shopapp.utils.PdfGenerator(getApplication())
        generator.generatePdf(_uiState.value, _appSettings.value.shopName) // Pass shop name
    }
}
