package `in`.codelif.jportal.feature.subject

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.material3.FilledTonalIconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import `in`.codelif.jportal.domain.Tally
import `in`.codelif.jportal.domain.shownPercent
import `in`.codelif.jportal.ui.components.Group
import `in`.codelif.jportal.ui.components.SectionHeader
import `in`.codelif.jportal.ui.theme.LocalExtraColors

// more than any subject has left in a semester
private const val MAX_PLANNED = 99

/** where the percentage lands after attending and missing some of the classes still to come */
@Composable
fun Predict(tally: Tally, target: Int) {
    var attend by rememberSaveable { mutableIntStateOf(0) }
    var miss by rememberSaveable { mutableIntStateOf(0) }
    val projected = tally.simulate(attend, miss)

    SectionHeader("Predict") {
        TextButton(onClick = { attend = 0; miss = 0 }, enabled = attend > 0 || miss > 0) { Text("Reset") }
    }
    Group {
        row { Projected(projected, target) }
        row { Counter("Classes to attend", attend) { attend = it } }
        row { Counter("Classes to miss", miss) { miss = it } }
    }
}

@Composable
private fun Projected(tally: Tally, target: Int) {
    val short = tally.percent < target
    val color = if (short) MaterialTheme.colorScheme.error else LocalExtraColors.current.good
    Row(
        Modifier.fillMaxWidth().semantics(mergeDescendants = true) {}.padding(horizontal = 20.dp, vertical = 14.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Column(Modifier.weight(1f)) {
            Text("Projected", style = MaterialTheme.typography.titleMedium)
            Text(
                "${tally.attended} of ${tally.total} classes",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
            // said in words too, so it never rests on colour alone
            Text(if (short) "Below $target%" else "At or above $target%", style = MaterialTheme.typography.bodySmall, color = color)
        }
        // attended extras can push the count past the total, a prediction over 100 only reads as a bug
        Text("${shownPercent(tally.percent.coerceAtMost(100.0), target)}%", style = MaterialTheme.typography.headlineMedium.copy(fontWeight = FontWeight.Bold), color = color)
    }
}

@Composable
private fun Counter(label: String, value: Int, onChange: (Int) -> Unit) {
    Row(
        Modifier.fillMaxWidth().padding(start = 20.dp, end = 12.dp, top = 6.dp, bottom = 6.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Text(label, style = MaterialTheme.typography.bodyLarge, modifier = Modifier.weight(1f))
        Step("−", "One less, $label", enabled = value > 0) { onChange(value - 1) }
        Text(
            "$value",
            style = MaterialTheme.typography.titleMedium,
            textAlign = TextAlign.Center,
            modifier = Modifier.widthIn(min = 40.dp).semantics { contentDescription = "$label, $value" },
        )
        Step("+", "One more, $label", enabled = value < MAX_PLANNED) { onChange(value + 1) }
    }
}

@Composable
private fun Step(sign: String, said: String, enabled: Boolean, onClick: () -> Unit) {
    val haptics = LocalHapticFeedback.current
    FilledTonalIconButton(
        onClick = { haptics.performHapticFeedback(HapticFeedbackType.SegmentTick); onClick() },
        enabled = enabled,
        modifier = Modifier.semantics { contentDescription = said },
    ) {
        // talkback reads the button's label, not the sign
        Text(sign, style = MaterialTheme.typography.titleLarge, modifier = Modifier.clearAndSetSemantics {})
    }
}
