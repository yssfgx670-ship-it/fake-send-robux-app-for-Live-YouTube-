package com.example.ui.components

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Send
import androidx.compose.material.icons.filled.AddCircle
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.Tune
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import com.example.R
import com.example.data.FakeWalletRepository
import com.example.model.FakeTransaction
import com.example.model.TransactionType
import com.example.ui.BalanceDialogMode
import com.example.ui.theme.CoinGold
import com.example.ui.theme.CoralAlert
import com.example.ui.theme.CyberCyan
import com.example.ui.theme.EmeraldNeon
import java.text.NumberFormat
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin

val AvatarPalette = listOf(
    EmeraldNeon,
    CoinGold,
    CyberCyan,
    Color(0xFFA78BFA),
    Color(0xFFFB7185)
)

fun formatRobux(amount: Long): String {
    return NumberFormat.getNumberInstance(Locale.US).format(amount)
}

fun formatTimestamp(millis: Long): String {
    if (millis <= 0L) return ""
    val formatter = SimpleDateFormat("MMM d, h:mm a", Locale.getDefault())
    return formatter.format(Date(millis))
}

@Composable
fun RobuxHexBadge(
    modifier: Modifier = Modifier,
    size: Dp = 32.dp,
    primaryColor: Color = EmeraldNeon,
    accentColor: Color = CoinGold
) {
    Canvas(modifier = modifier.size(size)) {
        val w = this.size.width
        val h = this.size.height
        val cx = w / 2f
        val cy = h / 2f
        val r = minOf(w, h) * 0.45f

        val hexPath = Path().apply {
            for (i in 0 until 6) {
                val angle = (PI / 3.0) * i - PI / 2.0
                val x = cx + (r * cos(angle)).toFloat()
                val y = cy + (r * sin(angle)).toFloat()
                if (i == 0) moveTo(x, y) else lineTo(x, y)
            }
            close()
        }

        drawPath(
            path = hexPath,
            brush = Brush.linearGradient(
                colors = listOf(primaryColor, primaryColor.copy(alpha = 0.72f))
            )
        )
        drawPath(
            path = hexPath,
            color = accentColor,
            style = Stroke(width = w * 0.08f, cap = StrokeCap.Round, join = StrokeJoin.Round)
        )

        val innerR = r * 0.36f
        val innerSquare = Path().apply {
            moveTo(cx - innerR * 0.65f, cy - innerR * 0.65f)
            lineTo(cx + innerR * 0.65f, cy - innerR * 0.65f)
            lineTo(cx + innerR * 0.65f, cy + innerR * 0.65f)
            lineTo(cx - innerR * 0.65f, cy + innerR * 0.65f)
            close()
        }
        drawPath(
            path = innerSquare,
            color = Color(0xFF0A0F1A)
        )
    }
}

@Composable
fun SimulationPillBanner(modifier: Modifier = Modifier) {
    Surface(
        modifier = modifier,
        shape = RoundedCornerShape(50),
        color = MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.85f),
        border = BorderStroke(1.dp, CoinGold.copy(alpha = 0.45f))
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            Icon(
                imageVector = Icons.Filled.Info,
                contentDescription = null,
                tint = CoinGold,
                modifier = Modifier.size(14.dp)
            )
            Text(
                text = stringResource(R.string.sim_badge_label),
                style = MaterialTheme.typography.labelSmall,
                color = CoinGold,
                fontWeight = FontWeight.Bold
            )
        }
    }
}

@Composable
fun AnimatedBalanceText(
    targetBalance: Long,
    modifier: Modifier = Modifier
) {
    val animatedFloat = remember { Animatable(targetBalance.toFloat()) }
    LaunchedEffect(targetBalance) {
        animatedFloat.animateTo(
            targetValue = targetBalance.toFloat(),
            animationSpec = tween(durationMillis = 520, easing = FastOutSlowInEasing)
        )
    }
    val displayValue = animatedFloat.value.toLong()
    Text(
        text = "${formatRobux(displayValue)} R$",
        style = MaterialTheme.typography.displayMedium,
        color = MaterialTheme.colorScheme.onSurface,
        maxLines = 1,
        overflow = TextOverflow.Ellipsis,
        modifier = modifier
    )
}

@Composable
fun TransactionRow(
    transaction: FakeTransaction,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val isAddition = transaction.type == TransactionType.ADD_FAKE_ROBUX
    val isSet = transaction.type == TransactionType.SET_BALANCE
    val avatarColor = AvatarPalette[transaction.avatarColorIndex.mod(AvatarPalette.size)]

    val titleText = when (transaction.type) {
        TransactionType.ADD_FAKE_ROBUX -> stringResource(R.string.history_added_vault)
        TransactionType.SET_BALANCE -> stringResource(R.string.history_set_vault)
        TransactionType.SEND_FAKE_ROBUX -> stringResource(R.string.history_sent_to, transaction.recipient)
    }

    val amountPrefix = when (transaction.type) {
        TransactionType.ADD_FAKE_ROBUX -> "+"
        TransactionType.SET_BALANCE -> "="
        TransactionType.SEND_FAKE_ROBUX -> "-"
    }

    val amountColor = when (transaction.type) {
        TransactionType.ADD_FAKE_ROBUX -> EmeraldNeon
        TransactionType.SET_BALANCE -> CyberCyan
        TransactionType.SEND_FAKE_ROBUX -> if (transaction.deductedFromBalance) CoralAlert else CoinGold
    }

    Card(
        modifier = modifier
            .fillMaxWidth()
            .clip(MaterialTheme.shapes.medium)
            .clickable(onClick = onClick)
            .testTag("transaction_item_${transaction.id}"),
        shape = MaterialTheme.shapes.medium,
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.72f)
        ),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.4f))
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 14.dp, vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(44.dp)
                    .clip(CircleShape)
                    .background(avatarColor.copy(alpha = 0.16f)),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = when {
                        isAddition -> Icons.Filled.AddCircle
                        isSet -> Icons.Filled.Tune
                        else -> Icons.AutoMirrored.Filled.Send
                    },
                    contentDescription = null,
                    tint = avatarColor,
                    modifier = Modifier.size(20.dp)
                )
            }

            Spacer(modifier = Modifier.width(12.dp))

            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = titleText,
                    style = MaterialTheme.typography.titleMedium,
                    color = MaterialTheme.colorScheme.onSurface,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                val subtitle = buildString {
                    if (transaction.note.isNotBlank()) {
                        append(transaction.note)
                        append(" • ")
                    }
                    append(formatTimestamp(transaction.timestampMillis))
                }
                Text(
                    text = subtitle,
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }

            Spacer(modifier = Modifier.width(8.dp))

            Text(
                text = "$amountPrefix${formatRobux(transaction.amount)} R$",
                style = MaterialTheme.typography.titleMedium,
                color = amountColor,
                fontWeight = FontWeight.Bold
            )
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun AddOrSetRobuxDialog(
    mode: BalanceDialogMode,
    onDismiss: () -> Unit,
    onConfirm: (amount: Long, note: String) -> Unit
) {
    var amountInput by remember { mutableStateOf("") }
    var noteInput by remember { mutableStateOf("") }
    var errorRes by remember { mutableStateOf<Int?>(null) }

    val quickAmounts = listOf(
        1_000L to "1K",
        10_000L to "10K",
        100_000L to "100K",
        1_000_000L to "1M",
        50_000_000L to "50M"
    )

    Dialog(onDismissRequest = onDismiss) {
        Surface(
            shape = MaterialTheme.shapes.large,
            color = MaterialTheme.colorScheme.surface,
            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(20.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        RobuxHexBadge(size = 28.dp)
                        Text(
                            text = stringResource(
                                if (mode == BalanceDialogMode.ADD) R.string.dialog_add_title
                                else R.string.dialog_set_title
                            ),
                            style = MaterialTheme.typography.titleLarge,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                    }
                    IconButton(
                        onClick = onDismiss,
                        modifier = Modifier.testTag("dialog_close_button")
                    ) {
                        Icon(
                            imageVector = Icons.Filled.Close,
                            contentDescription = stringResource(R.string.cd_close_dialog)
                        )
                    }
                }

                OutlinedTextField(
                    value = amountInput,
                    onValueChange = { raw ->
                        val digits = raw.filter { it.isDigit() }.take(12)
                        amountInput = digits
                        errorRes = null
                    },
                    label = { Text(stringResource(R.string.dialog_amount_label)) },
                    placeholder = { Text(stringResource(R.string.dialog_amount_hint)) },
                    suffix = { Text("R$", color = EmeraldNeon, fontWeight = FontWeight.Bold) },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    singleLine = true,
                    isError = errorRes != null,
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("custom_robux_amount_input")
                )

                if (errorRes != null) {
                    Text(
                        text = stringResource(errorRes!!),
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.error
                    )
                }

                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    quickAmounts.forEach { (value, label) ->
                        FilterChip(
                            selected = amountInput == value.toString(),
                            onClick = {
                                amountInput = value.toString()
                                errorRes = null
                            },
                            label = { Text(label) },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = MaterialTheme.colorScheme.primaryContainer,
                                selectedLabelColor = MaterialTheme.colorScheme.primary
                            ),
                            modifier = Modifier.testTag("dialog_preset_$label")
                        )
                    }
                }

                OutlinedTextField(
                    value = noteInput,
                    onValueChange = { noteInput = it.take(40) },
                    label = { Text(stringResource(R.string.dialog_note_label)) },
                    placeholder = { Text(stringResource(R.string.dialog_note_hint)) },
                    singleLine = true,
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("custom_robux_note_input")
                )

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.End,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    TextButton(
                        onClick = onDismiss,
                        modifier = Modifier.testTag("dialog_cancel_button")
                    ) {
                        Text(stringResource(R.string.dialog_cancel))
                    }
                    Spacer(modifier = Modifier.width(8.dp))
                    Button(
                        onClick = {
                            val parsed = amountInput.toLongOrNull()
                            when {
                                parsed == null || (mode == BalanceDialogMode.ADD && parsed <= 0L) -> {
                                    errorRes = R.string.error_invalid_amount
                                }
                                parsed > FakeWalletRepository.MAX_SIMULATED_BALANCE -> {
                                    errorRes = R.string.error_amount_too_large
                                }
                                else -> onConfirm(parsed, noteInput)
                            }
                        },
                        modifier = Modifier.testTag("dialog_confirm_button")
                    ) {
                        Text(
                            text = stringResource(
                                if (mode == BalanceDialogMode.ADD) R.string.dialog_confirm_add
                                else R.string.dialog_confirm_set
                            )
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun PrankReceiptDialog(
    transaction: FakeTransaction,
    onDismiss: () -> Unit,
    onSendMore: () -> Unit
) {
    val infiniteTransition = rememberInfiniteTransition(label = "sparkle")
    val pulse by infiniteTransition.animateFloat(
        initialValue = 0.85f,
        targetValue = 1.15f,
        animationSpec = infiniteRepeatable(
            animation = tween(1200, easing = LinearEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "pulse"
    )

    Dialog(onDismissRequest = onDismiss) {
        Surface(
            shape = MaterialTheme.shapes.extraLarge,
            color = MaterialTheme.colorScheme.surface,
            border = BorderStroke(1.5.dp, EmeraldNeon.copy(alpha = 0.65f))
        ) {
            Box(modifier = Modifier.fillMaxWidth()) {
                // Subtle decorative celebratory sparkles on Canvas
                Canvas(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(140.dp)
                ) {
                    val points = listOf(
                        Offset(size.width * 0.14f, size.height * 0.25f) to EmeraldNeon,
                        Offset(size.width * 0.86f, size.height * 0.22f) to CoinGold,
                        Offset(size.width * 0.22f, size.height * 0.72f) to CyberCyan,
                        Offset(size.width * 0.78f, size.height * 0.68f) to EmeraldNeon,
                        Offset(size.width * 0.50f, size.height * 0.14f) to CoinGold
                    )
                    points.forEach { (pt, color) ->
                        drawCircle(
                            color = color.copy(alpha = 0.35f),
                            radius = 6f * pulse,
                            center = pt
                        )
                    }
                }

                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(24.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Surface(
                        shape = RoundedCornerShape(50),
                        color = MaterialTheme.colorScheme.secondaryContainer,
                        border = BorderStroke(1.dp, CoinGold.copy(alpha = 0.5f))
                    ) {
                        Text(
                            text = stringResource(R.string.receipt_badge),
                            style = MaterialTheme.typography.labelSmall,
                            color = CoinGold,
                            fontWeight = FontWeight.Bold,
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 5.dp)
                        )
                    }

                    Box(
                        modifier = Modifier
                            .size(64.dp)
                            .clip(CircleShape)
                            .background(EmeraldNeon.copy(alpha = 0.18f)),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Filled.CheckCircle,
                            contentDescription = null,
                            tint = EmeraldNeon,
                            modifier = Modifier.size(38.dp)
                        )
                    }

                    Text(
                        text = stringResource(
                            if (transaction.type == TransactionType.SEND_FAKE_ROBUX) R.string.receipt_sent_title
                            else R.string.receipt_added_title
                        ),
                        style = MaterialTheme.typography.headlineMedium,
                        color = MaterialTheme.colorScheme.onSurface
                    )

                    Text(
                        text = "${formatRobux(transaction.amount)} R$",
                        style = MaterialTheme.typography.displayMedium,
                        color = EmeraldNeon
                    )

                    HorizontalDivider(
                        color = MaterialTheme.colorScheme.outline.copy(alpha = 0.5f),
                        modifier = Modifier.padding(vertical = 4.dp)
                    )

                    ReceiptDetailRow(
                        label = stringResource(R.string.receipt_to_label),
                        value = transaction.recipient
                    )
                    ReceiptDetailRow(
                        label = stringResource(R.string.receipt_tx_id_label),
                        value = transaction.id
                    )
                    ReceiptDetailRow(
                        label = stringResource(R.string.receipt_status_label),
                        value = stringResource(R.string.receipt_status_value),
                        valueColor = EmeraldNeon
                    )
                    if (transaction.note.isNotBlank()) {
                        ReceiptDetailRow(
                            label = stringResource(R.string.receipt_note_label),
                            value = transaction.note
                        )
                    }

                    Spacer(modifier = Modifier.height(6.dp))

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        OutlinedButton(
                            onClick = onSendMore,
                            modifier = Modifier
                                .weight(1f)
                                .height(48.dp)
                                .testTag("receipt_send_more_button")
                        ) {
                            Text(stringResource(R.string.receipt_send_again))
                        }
                        Button(
                            onClick = onDismiss,
                            colors = ButtonDefaults.buttonColors(
                                containerColor = EmeraldNeon,
                                contentColor = Color(0xFF0A0F1A)
                            ),
                            modifier = Modifier
                                .weight(1f)
                                .height(48.dp)
                                .testTag("receipt_done_button")
                        ) {
                            Text(
                                text = stringResource(R.string.receipt_done_cta),
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun ReceiptDetailRow(
    label: String,
    value: String,
    valueColor: Color = MaterialTheme.colorScheme.onSurface
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
        Spacer(modifier = Modifier.width(12.dp))
        Text(
            text = value,
            style = MaterialTheme.typography.labelLarge,
            color = valueColor,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
    }
}
