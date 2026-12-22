package tachiyomi.presentation.core.theme

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Shapes
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.unit.dp

val PixelShapes = Shapes(
    extraSmall = RoundedCornerShape(8.dp),
    small = RoundedCornerShape(12.dp),
    medium = RoundedCornerShape(16.dp),
    large = RoundedCornerShape(24.dp),
    extraLarge = RoundedCornerShape(28.dp),
)

/**
 * Corner radii and spacing for Pixel Settings-style segmented card groups.
 */
object SegmentedGroupDefaults {
    val OuterCornerRadius = 24.dp
    val InnerCornerRadius = 4.dp
    val ItemSpacing = 2.dp
    val HorizontalPadding = 16.dp

    val SingleShape: Shape = RoundedCornerShape(OuterCornerRadius)
    val TopShape: Shape = RoundedCornerShape(
        topStart = OuterCornerRadius,
        topEnd = OuterCornerRadius,
        bottomStart = InnerCornerRadius,
        bottomEnd = InnerCornerRadius,
    )
    val MiddleShape: Shape = RoundedCornerShape(InnerCornerRadius)
    val BottomShape: Shape = RoundedCornerShape(
        topStart = InnerCornerRadius,
        topEnd = InnerCornerRadius,
        bottomStart = OuterCornerRadius,
        bottomEnd = OuterCornerRadius,
    )

    fun itemShape(index: Int, count: Int): Shape = when {
        count <= 1 -> SingleShape
        index == 0 -> TopShape
        index == count - 1 -> BottomShape
        else -> MiddleShape
    }
}
