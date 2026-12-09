package ir.sarresid.app.ui.components

import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import ir.sarresid.app.data.Direction
import ir.sarresid.app.data.DueEntity
import ir.sarresid.app.data.DueType

/** تأیید «پرداخت شد / دریافت شد»؛ هم از صفحه‌ی اصلی و هم از تقویم استفاده می‌شود. */
@Composable
fun PayConfirmDialog(
    target: DueEntity,
    onConfirm: () -> Unit,
    onDismiss: () -> Unit
) {
    val receive = target.direction == Direction.RECEIVE
    val extra = if (target.type == DueType.INSTALLMENT) "\nقسط بعدی خودکار برای ماه بعد ثبت می‌شود." else ""
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(if (receive) "ثبت دریافت" else "ثبت پرداخت") },
        text = { Text("«" + target.title + "» " + (if (receive) "دریافت شد؟" else "پرداخت شد؟") + extra) },
        confirmButton = { TextButton(onClick = onConfirm) { Text("بله") } },
        dismissButton = { TextButton(onClick = onDismiss) { Text("نه") } }
    )
}
