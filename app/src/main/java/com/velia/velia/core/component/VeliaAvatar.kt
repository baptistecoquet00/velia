package com.velia.velia.core.component

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.velia.velia.core.theme.Manrope
import com.velia.velia.core.theme.PurpleSoftVelia
import com.velia.velia.core.theme.PurpleVelia

@Composable
fun VeliaAvatar(
    firstName: String,
    lastName: String,
    modifier: Modifier = Modifier,
    size: Dp = 48.dp,
    background: Color = PurpleSoftVelia,
    contentColor: Color = PurpleVelia,
) {
    Box(
        modifier = modifier.size(size).background(background, CircleShape),
        contentAlignment = Alignment.Center,
    ) {
        Text(
            text = initials(firstName, lastName),
            color = contentColor,
            style = TextStyle(fontFamily = Manrope, fontWeight = FontWeight.ExtraBold, fontSize = (size.value * 0.34f).sp),
        )
    }
}

fun initials(firstName: String, lastName: String): String =
    (firstName.take(1) + lastName.take(1)).uppercase()
