package ir.sarresid.app.ui.lock

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import ir.sarresid.app.core.PersianDigits
import ir.sarresid.app.ui.UnlockResult
import kotlinx.coroutines.delay

/** صفحه‌ی قفل: نقطه‌های پین و صفحه‌کلید عددی. با رسیدن به طول پین، خودکار بررسی می‌شود. */
@Composable
fun LockScreen(
    pinLength: Int,
    biometricAvailable: Boolean,
    onSubmitPin: (String) -> UnlockResult,
    onBiometric: () -> Unit
) {
    var entered by remember { mutableStateOf("") }
    var message by remember { mutableStateOf<String?>(null) }
    var waitSeconds by remember { mutableStateOf(0) }

    // شمارش معکوس بعد از چند پین اشتباه
    LaunchedEffect(waitSeconds) {
        if (waitSeconds > 0) {
            delay(1000L)
            waitSeconds -= 1
            if (waitSeconds == 0) message = null
        }
    }
    // اثر انگشت خودکار هنگام باز شدن صفحه‌ی قفل
    LaunchedEffect(Unit) {
        if (biometricAvailable) onBiometric()
    }

    fun press(digit: String) {
        if (waitSeconds > 0) return
        val next = entered + digit
        if (next.length < pinLength) {
            entered = next
            message = null
            return
        }
        val result = onSubmitPin(next)
        entered = ""
        if (!result.success) {
            if (result.waitSeconds > 0) {
                waitSeconds = result.waitSeconds
                message = "چند بار پین اشتباه زده‌ای؛ کمی صبر کن."
            } else {
                message = "پین اشتباه است."
            }
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .safeDrawingPadding()
            .padding(24.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Text(text = "🔒", style = MaterialTheme.typography.displayMedium)
        Spacer(modifier = Modifier.height(8.dp))
        Text(
            text = "سررسید قفل است",
            style = MaterialTheme.typography.titleLarge,
            fontWeight = FontWeight.Bold,
            color = MaterialTheme.colorScheme.onBackground
        )
        Text(
            text = "پین خودت را وارد کن",
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
        Spacer(modifier = Modifier.height(20.dp))
        Row(horizontalArrangement = Arrangement.spacedBy(14.dp)) {
            for (i in 0 until pinLength) {
                Box(
                    modifier = Modifier
                        .size(16.dp)
                        .clip(CircleShape)
                        .background(
                            if (i < entered.length) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.surfaceVariant
                        )
                )
            }
        }
        Spacer(modifier = Modifier.height(12.dp))
        Text(
            text = if (waitSeconds > 0) {
                (message ?: "") + " " + PersianDigits.toPersian(waitSeconds.toString()) + " ثانیه"
            } else {
                message ?: " "
            },
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.error,
            textAlign = TextAlign.Center,
            modifier = Modifier.height(44.dp)
        )

        // صفحه‌کلید عددی همیشه چپ‌به‌راست است (۱ ۲ ۳ از چپ)، مثل همه‌ی گوشی‌ها.
        CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Ltr) {
            Column(verticalArrangement = Arrangement.spacedBy(12.dp), horizontalAlignment = Alignment.CenterHorizontally) {
                val rows = listOf(listOf("1", "2", "3"), listOf("4", "5", "6"), listOf("7", "8", "9"))
                for (row in rows) {
                    Row(horizontalArrangement = Arrangement.spacedBy(16.dp)) {
                        for (digit in row) {
                            Key(label = PersianDigits.toPersian(digit), onClick = { press(digit) })
                        }
                    }
                }
                Row(horizontalArrangement = Arrangement.spacedBy(16.dp)) {
                    if (biometricAvailable) {
                        Key(label = "👆", onClick = onBiometric)
                    } else {
                        Spacer(modifier = Modifier.size(72.dp))
                    }
                    Key(label = PersianDigits.toPersian("0"), onClick = { press("0") })
                    Key(label = "⌫", onClick = {
                        if (entered.isNotEmpty()) entered = entered.dropLast(1)
                    })
                }
            }
        }
    }
}

@Composable
private fun Key(label: String, onClick: () -> Unit) {
    Box(
        modifier = Modifier
            .size(72.dp)
            .clip(CircleShape)
            .background(MaterialTheme.colorScheme.surfaceVariant)
            .clickable(role = Role.Button, onClick = onClick),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.headlineSmall,
            fontWeight = FontWeight.Bold,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
    }
}
