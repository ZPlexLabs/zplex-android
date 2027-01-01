package zechs.zplex.common.ui.theme

import androidx.compose.material3.Shapes
import androidx.compose.material3.Typography
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontVariation
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.sp
import zechs.zplex.common.R

private val ZplexFontFamily = FontFamily(
    Font(R.font.robotoflex, weight = FontWeight.W100),
    Font(R.font.robotoflex, weight = FontWeight.W200),
    Font(R.font.robotoflex, weight = FontWeight.W300),
    Font(R.font.robotoflex, weight = FontWeight.Normal),
    Font(R.font.robotoflex, weight = FontWeight.W500),
    Font(R.font.robotoflex, weight = FontWeight.W600),
    Font(R.font.robotoflex, weight = FontWeight.W700),
    Font(R.font.robotoflex, weight = FontWeight.W800),
    Font(R.font.robotoflex, weight = FontWeight.W900),
    Font(
        resId = R.font.robotoflex,
        weight = FontWeight.Normal,
        style = FontStyle.Italic,
        variationSettings = FontVariation.Settings(
            FontVariation.weight(400),
            FontVariation.slant(-10f)
        )
    )
)

val ZplexTypography = Typography(
    displaySmall = TextStyle(fontFamily = ZplexFontFamily, fontSize = 36.sp, lineHeight = 44.sp),
    headlineSmall = TextStyle(fontFamily = ZplexFontFamily, fontSize = 24.sp, lineHeight = 32.sp),
    titleLarge = TextStyle(fontFamily = ZplexFontFamily, fontSize = 22.sp, lineHeight = 28.sp),
    bodyLarge = TextStyle(fontFamily = ZplexFontFamily, fontSize = 16.sp, lineHeight = 24.sp)
)

val ZplexShapes = Shapes()

object ZplexMotion {
    const val EmphasizedDurationMillis = 400
    const val StandardDurationMillis = 300
}