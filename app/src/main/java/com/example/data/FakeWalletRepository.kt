package com.example.data

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.longPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.example.model.FakeTransaction
import com.example.model.TransactionType
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import org.json.JSONArray
import org.json.JSONObject

private val Context.fakeWalletDataStore: DataStore<Preferences> by preferencesDataStore(
    name = "bux_prank_wallet_prefs"
)

data class FakeWalletSnapshot(
    val balance: Long = DEFAULT_STARTER_BALANCE,
    val unlimitedPrankMode: Boolean = false,
    val transactions: List<FakeTransaction> = emptyList()
) {
    companion object {
        const val DEFAULT_STARTER_BALANCE = 25_000L
    }
}

class FakeWalletRepository(private val context: Context) {

    private object Keys {
        val BALANCE = longPreferencesKey("fake_balance")
        val UNLIMITED_MODE = booleanPreferencesKey("unlimited_prank_mode")
        val TRANSACTIONS_JSON = stringPreferencesKey("fake_transactions_json")
    }

    val walletFlow: Flow<FakeWalletSnapshot> = context.fakeWalletDataStore.data.map { prefs ->
        val balance = prefs[Keys.BALANCE] ?: FakeWalletSnapshot.DEFAULT_STARTER_BALANCE
        val unlimited = prefs[Keys.UNLIMITED_MODE] ?: false
        val jsonStr = prefs[Keys.TRANSACTIONS_JSON]
        val list = if (jsonStr.isNullOrBlank()) {
            emptyList()
        } else {
            decodeTransactions(jsonStr)
        }
        FakeWalletSnapshot(
            balance = balance,
            unlimitedPrankMode = unlimited,
            transactions = list
        )
    }

    suspend fun setBalanceAndRecord(
        newBalance: Long,
        transaction: FakeTransaction
    ) {
        context.fakeWalletDataStore.edit { prefs ->
            prefs[Keys.BALANCE] = newBalance.coerceIn(0L, MAX_SIMULATED_BALANCE)
            val existing = decodeTransactions(prefs[Keys.TRANSACTIONS_JSON] ?: "[]")
            val updated = (listOf(transaction) + existing).take(MAX_HISTORY_ITEMS)
            prefs[Keys.TRANSACTIONS_JSON] = encodeTransactions(updated)
        }
    }

    suspend fun recordUnlimitedSend(transaction: FakeTransaction) {
        context.fakeWalletDataStore.edit { prefs ->
            val existing = decodeTransactions(prefs[Keys.TRANSACTIONS_JSON] ?: "[]")
            val updated = (listOf(transaction) + existing).take(MAX_HISTORY_ITEMS)
            prefs[Keys.TRANSACTIONS_JSON] = encodeTransactions(updated)
        }
    }

    suspend fun resetBalance(newBalance: Long = FakeWalletSnapshot.DEFAULT_STARTER_BALANCE) {
        context.fakeWalletDataStore.edit { prefs ->
            prefs[Keys.BALANCE] = newBalance
        }
    }

    suspend fun setUnlimitedMode(enabled: Boolean) {
        context.fakeWalletDataStore.edit { prefs ->
            prefs[Keys.UNLIMITED_MODE] = enabled
        }
    }

    suspend fun clearHistory() {
        context.fakeWalletDataStore.edit { prefs ->
            prefs[Keys.TRANSACTIONS_JSON] = "[]"
        }
    }

    private fun encodeTransactions(items: List<FakeTransaction>): String {
        val array = JSONArray()
        items.forEach { tx ->
            val obj = JSONObject().apply {
                put("id", tx.id)
                put("type", tx.type.name)
                put("amount", tx.amount)
                put("recipient", tx.recipient)
                put("note", tx.note)
                put("avatarColorIndex", tx.avatarColorIndex)
                put("timestampMillis", tx.timestampMillis)
                put("deductedFromBalance", tx.deductedFromBalance)
            }
            array.put(obj)
        }
        return array.toString()
    }

    private fun decodeTransactions(json: String): List<FakeTransaction> {
        return runCatching {
            val array = JSONArray(json)
            buildList {
                for (i in 0 until array.length()) {
                    val obj = array.getJSONObject(i)
                    val typeName = obj.optString("type", TransactionType.ADD_FAKE_ROBUX.name)
                    val type = TransactionType.entries.firstOrNull { it.name == typeName }
                        ?: TransactionType.ADD_FAKE_ROBUX
                    add(
                        FakeTransaction(
                            id = obj.optString("id"),
                            type = type,
                            amount = obj.optLong("amount", 0L),
                            recipient = obj.optString("recipient", ""),
                            note = obj.optString("note", ""),
                            avatarColorIndex = obj.optInt("avatarColorIndex", 0),
                            timestampMillis = obj.optLong("timestampMillis", 0L),
                            deductedFromBalance = obj.optBoolean("deductedFromBalance", true)
                        )
                    )
                }
            }
        }.getOrDefault(emptyList())
    }

    companion object {
        const val MAX_SIMULATED_BALANCE = 999_999_999_999L
        const val MAX_HISTORY_ITEMS = 60
    }
}
