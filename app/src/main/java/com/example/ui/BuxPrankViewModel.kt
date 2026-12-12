package com.example.ui

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.data.FakeWalletRepository
import com.example.data.FakeWalletSnapshot
import com.example.model.FakeTransaction
import com.example.model.TransactionType
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import java.util.UUID

enum class NavTab {
    WALLET,
    SEND,
    HISTORY
}

enum class BalanceDialogMode {
    ADD,
    SET
}

data class BuxPrankUiState(
    val selectedTab: NavTab = NavTab.WALLET,
    val balance: Long = FakeWalletSnapshot.DEFAULT_STARTER_BALANCE,
    val unlimitedPrankMode: Boolean = false,
    val transactions: List<FakeTransaction> = emptyList(),
    val balanceDialogMode: BalanceDialogMode? = null,
    val isSending: Boolean = false,
    val sendingRecipient: String = "",
    val activeReceipt: FakeTransaction? = null,
    val sendErrorResId: Int? = null
)

class BuxPrankViewModel(
    private val repository: FakeWalletRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow(BuxPrankUiState())
    val uiState: StateFlow<BuxPrankUiState> = _uiState.asStateFlow()

    init {
        viewModelScope.launch {
            repository.walletFlow.collect { snapshot ->
                _uiState.update { state ->
                    state.copy(
                        balance = snapshot.balance,
                        unlimitedPrankMode = snapshot.unlimitedPrankMode,
                        transactions = snapshot.transactions
                    )
                }
            }
        }
    }

    fun selectTab(tab: NavTab) {
        _uiState.update { it.copy(selectedTab = tab, sendErrorResId = null) }
    }

    fun openBalanceDialog(mode: BalanceDialogMode) {
        _uiState.update { it.copy(balanceDialogMode = mode) }
    }

    fun closeBalanceDialog() {
        _uiState.update { it.copy(balanceDialogMode = null) }
    }

    fun addFakeRobux(amount: Long, note: String = "") {
        if (amount <= 0L) return
        viewModelScope.launch {
            val current = _uiState.value.balance
            val updatedBalance = (current + amount).coerceAtMost(FakeWalletRepository.MAX_SIMULATED_BALANCE)
            val tx = FakeTransaction(
                id = generatePrankId(),
                type = TransactionType.ADD_FAKE_ROBUX,
                amount = amount,
                recipient = "Vault",
                note = note.trim(),
                avatarColorIndex = 0,
                timestampMillis = System.currentTimeMillis(),
                deductedFromBalance = false
            )
            repository.setBalanceAndRecord(updatedBalance, tx)
            _uiState.update { it.copy(balanceDialogMode = null) }
        }
    }

    fun setCustomFakeBalance(newBalance: Long, note: String = "") {
        val clamped = newBalance.coerceIn(0L, FakeWalletRepository.MAX_SIMULATED_BALANCE)
        viewModelScope.launch {
            val tx = FakeTransaction(
                id = generatePrankId(),
                type = TransactionType.SET_BALANCE,
                amount = clamped,
                recipient = "Vault",
                note = note.trim(),
                avatarColorIndex = 1,
                timestampMillis = System.currentTimeMillis(),
                deductedFromBalance = false
            )
            repository.setBalanceAndRecord(clamped, tx)
            _uiState.update { it.copy(balanceDialogMode = null) }
        }
    }

    fun resetBalance() {
        viewModelScope.launch {
            repository.resetBalance(FakeWalletSnapshot.DEFAULT_STARTER_BALANCE)
        }
    }

    fun toggleUnlimitedMode(enabled: Boolean) {
        viewModelScope.launch {
            repository.setUnlimitedMode(enabled)
            _uiState.update { it.copy(sendErrorResId = null) }
        }
    }

    fun clearSendError() {
        _uiState.update { it.copy(sendErrorResId = null) }
    }

    fun sendFakeRobux(
        rawRecipient: String,
        amount: Long,
        note: String,
        avatarColorIndex: Int,
        emptyRecipientErrorRes: Int,
        invalidAmountErrorRes: Int,
        insufficientBalanceErrorRes: Int
    ) {
        val cleanedRecipient = rawRecipient.trim()
        if (cleanedRecipient.isEmpty()) {
            _uiState.update { it.copy(sendErrorResId = emptyRecipientErrorRes) }
            return
        }
        val formattedRecipient = if (cleanedRecipient.startsWith("@")) {
            cleanedRecipient
        } else {
            "@$cleanedRecipient"
        }
        if (amount <= 0L) {
            _uiState.update { it.copy(sendErrorResId = invalidAmountErrorRes) }
            return
        }
        val currentState = _uiState.value
        if (!currentState.unlimitedPrankMode && amount > currentState.balance) {
            _uiState.update { it.copy(sendErrorResId = insufficientBalanceErrorRes) }
            return
        }

        viewModelScope.launch {
            _uiState.update {
                it.copy(
                    isSending = true,
                    sendingRecipient = formattedRecipient,
                    sendErrorResId = null
                )
            }
            delay(850L)

            val tx = FakeTransaction(
                id = generatePrankId(),
                type = TransactionType.SEND_FAKE_ROBUX,
                amount = amount,
                recipient = formattedRecipient,
                note = note.trim(),
                avatarColorIndex = avatarColorIndex,
                timestampMillis = System.currentTimeMillis(),
                deductedFromBalance = !currentState.unlimitedPrankMode
            )

            if (currentState.unlimitedPrankMode) {
                repository.recordUnlimitedSend(tx)
            } else {
                val updatedBalance = (currentState.balance - amount).coerceAtLeast(0L)
                repository.setBalanceAndRecord(updatedBalance, tx)
            }

            _uiState.update {
                it.copy(
                    isSending = false,
                    sendingRecipient = "",
                    activeReceipt = tx
                )
            }
        }
    }

    fun openReceipt(transaction: FakeTransaction) {
        _uiState.update { it.copy(activeReceipt = transaction) }
    }

    fun dismissReceipt() {
        _uiState.update { it.copy(activeReceipt = null) }
    }

    fun clearHistory() {
        viewModelScope.launch {
            repository.clearHistory()
        }
    }

    private fun generatePrankId(): String {
        val code = UUID.randomUUID().toString().replace("-", "").take(8).uppercase()
        return "PRK-$code"
    }

    class Factory(private val repository: FakeWalletRepository) : ViewModelProvider.Factory {
        @Suppress("UNCHECKED_CAST")
        override fun <T : ViewModel> create(modelClass: Class<T>): T {
            return BuxPrankViewModel(repository) as T
        }
    }
}
