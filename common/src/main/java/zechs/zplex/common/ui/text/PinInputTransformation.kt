package zechs.zplex.common.ui.text

import androidx.compose.foundation.text.input.InputTransformation

val PinInputTransformation = InputTransformation {
    val value = asCharSequence()
    if (value.length > 4 || value.any { !it.isDigit() }) {
        revertAllChanges()
    }
}
