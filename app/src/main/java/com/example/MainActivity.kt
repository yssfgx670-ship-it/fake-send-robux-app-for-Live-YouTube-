package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Send
import androidx.compose.material.icons.automirrored.outlined.Send
import androidx.compose.material.icons.filled.AccountBalanceWallet
import androidx.compose.material.icons.filled.ReceiptLong
import androidx.compose.material.icons.outlined.AccountBalanceWallet
import androidx.compose.material.icons.outlined.ReceiptLong
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.NavigationRailItemDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.data.FakeWalletRepository
import com.example.ui.BalanceDialogMode
import com.example.ui.BuxPrankViewModel
import com.example.ui.NavTab
import com.example.ui.components.AddOrSetRobuxDialog
import com.example.ui.components.PrankReceiptDialog
import com.example.ui.screens.HistoryScreen
import com.example.ui.screens.SendScreen
import com.example.ui.screens.WalletScreen
import com.example.ui.theme.BuxPrankTheme
import com.example.ui.theme.EmeraldNeon

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        val repository = FakeWalletRepository(applicationContext)
        val factory = BuxPrankViewModel.Factory(repository)

        setContent {
            BuxPrankTheme {
                val viewModel: BuxPrankViewModel = viewModel(factory = factory)
                BuxPrankApp(viewModel = viewModel)
            }
        }
    }
}

@Composable
fun BuxPrankApp(viewModel: BuxPrankViewModel) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()

    if (uiState.selectedTab != NavTab.WALLET) {
        BackHandler {
            viewModel.selectTab(NavTab.WALLET)
        }
    }

    BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
        val useRail = maxWidth >= 600.dp

        Scaffold(
            modifier = Modifier.fillMaxSize(),
            containerColor = MaterialTheme.colorScheme.background,
            contentWindowInsets = WindowInsets.safeDrawing,
            bottomBar = {
                if (!useRail) {
                    NavigationBar(
                        containerColor = MaterialTheme.colorScheme.surface,
                        windowInsets = WindowInsets.navigationBars
                    ) {
                        NavTab.entries.forEach { tab ->
                            val selected = uiState.selectedTab == tab
                            NavigationBarItem(
                                selected = selected,
                                onClick = { viewModel.selectTab(tab) },
                                icon = {
                                    Icon(
                                        imageVector = tabIcon(tab, selected),
                                        contentDescription = stringResource(tabLabelRes(tab))
                                    )
                                },
                                label = { Text(stringResource(tabLabelRes(tab))) },
                                colors = NavigationBarItemDefaults.colors(
                                    selectedIconColor = EmeraldNeon,
                                    selectedTextColor = EmeraldNeon,
                                    indicatorColor = MaterialTheme.colorScheme.primaryContainer
                                ),
                                modifier = Modifier.testTag("nav_tab_${tab.name.lowercase()}")
                            )
                        }
                    }
                }
            }
        ) { innerPadding ->
            Row(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding)
            ) {
                if (useRail) {
                    NavigationRail(
                        containerColor = MaterialTheme.colorScheme.surface,
                        modifier = Modifier
                            .fillMaxHeight()
                            .windowInsetsPadding(WindowInsets.navigationBars)
                    ) {
                        NavTab.entries.forEach { tab ->
                            val selected = uiState.selectedTab == tab
                            NavigationRailItem(
                                selected = selected,
                                onClick = { viewModel.selectTab(tab) },
                                icon = {
                                    Icon(
                                        imageVector = tabIcon(tab, selected),
                                        contentDescription = stringResource(tabLabelRes(tab))
                                    )
                                },
                                label = { Text(stringResource(tabLabelRes(tab))) },
                                colors = NavigationRailItemDefaults.colors(
                                    selectedIconColor = EmeraldNeon,
                                    selectedTextColor = EmeraldNeon,
                                    indicatorColor = MaterialTheme.colorScheme.primaryContainer
                                ),
                                modifier = Modifier.testTag("rail_tab_${tab.name.lowercase()}")
                            )
                        }
                    }
                }

                Box(modifier = Modifier.weight(1f)) {
                    when (uiState.selectedTab) {
                        NavTab.WALLET -> WalletScreen(
                            uiState = uiState,
                            onQuickAddRobux = { amount -> viewModel.addFakeRobux(amount) },
                            onOpenAddDialog = { viewModel.openBalanceDialog(BalanceDialogMode.ADD) },
                            onOpenSetDialog = { viewModel.openBalanceDialog(BalanceDialogMode.SET) },
                            onResetBalance = { viewModel.resetBalance() },
                            onToggleUnlimitedMode = { enabled -> viewModel.toggleUnlimitedMode(enabled) },
                            onNavigateToSend = { viewModel.selectTab(NavTab.SEND) },
                            onNavigateToHistory = { viewModel.selectTab(NavTab.HISTORY) },
                            onTransactionClick = { tx -> viewModel.openReceipt(tx) }
                        )

                        NavTab.SEND -> SendScreen(
                            uiState = uiState,
                            onSendFakeRobux = { recipient, amount, note, colorIdx ->
                                viewModel.sendFakeRobux(
                                    rawRecipient = recipient,
                                    amount = amount,
                                    note = note,
                                    avatarColorIndex = colorIdx,
                                    emptyRecipientErrorRes = R.string.error_empty_recipient,
                                    invalidAmountErrorRes = R.string.error_invalid_amount,
                                    insufficientBalanceErrorRes = R.string.error_insufficient_balance
                                )
                            },
                            onClearError = { viewModel.clearSendError() }
                        )

                        NavTab.HISTORY -> HistoryScreen(
                            uiState = uiState,
                            onTransactionClick = { tx -> viewModel.openReceipt(tx) },
                            onClearHistory = { viewModel.clearHistory() }
                        )
                    }
                }
            }
        }
    }

    val dialogMode = uiState.balanceDialogMode
    if (dialogMode != null) {
        AddOrSetRobuxDialog(
            mode = dialogMode,
            onDismiss = { viewModel.closeBalanceDialog() },
            onConfirm = { amount, note ->
                if (dialogMode == BalanceDialogMode.ADD) {
                    viewModel.addFakeRobux(amount, note)
                } else {
                    viewModel.setCustomFakeBalance(amount, note)
                }
            }
        )
    }

    val receipt = uiState.activeReceipt
    if (receipt != null) {
        PrankReceiptDialog(
            transaction = receipt,
            onDismiss = { viewModel.dismissReceipt() },
            onSendMore = {
                viewModel.dismissReceipt()
                viewModel.selectTab(NavTab.SEND)
            }
        )
    }
}

private fun tabLabelRes(tab: NavTab): Int = when (tab) {
    NavTab.WALLET -> R.string.nav_wallet
    NavTab.SEND -> R.string.nav_send
    NavTab.HISTORY -> R.string.nav_history
}

private fun tabIcon(tab: NavTab, selected: Boolean) = when (tab) {
    NavTab.WALLET -> if (selected) Icons.Filled.AccountBalanceWallet else Icons.Outlined.AccountBalanceWallet
    NavTab.SEND -> if (selected) Icons.AutoMirrored.Filled.Send else Icons.AutoMirrored.Outlined.Send
    NavTab.HISTORY -> if (selected) Icons.Filled.ReceiptLong else Icons.Outlined.ReceiptLong
}
