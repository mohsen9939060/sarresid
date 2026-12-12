package ir.sarresid.app.ui.components

import androidx.compose.runtime.Composable
import androidx.compose.runtime.compositionLocalOf
import ir.sarresid.app.core.MoneyFormat
import ir.sarresid.app.core.MoneyUnit

/** اگر true باشد همه‌ی مبلغ‌ها در رابط به‌جای عدد «•••••» نشان داده می‌شوند (حالت حریم خصوصی). */
val LocalHideAmounts = compositionLocalOf { false }

const val HIDDEN_AMOUNT = "•••••"

/** مثل `MoneyFormat.format`، ولی در حالت حریم خصوصی مبلغ را مخفی می‌کند. */
@Composable
fun amountText(rial: Long, unit: MoneyUnit): String =
    if (LocalHideAmounts.current) HIDDEN_AMOUNT + " " + unit.labelFa else MoneyFormat.format(rial, unit)

/** مثل `MoneyFormat.compact`، ولی در حالت حریم خصوصی مبلغ را مخفی می‌کند. */
@Composable
fun compactAmountText(rial: Long, unit: MoneyUnit): String =
    if (LocalHideAmounts.current) HIDDEN_AMOUNT else MoneyFormat.compact(rial, unit)
