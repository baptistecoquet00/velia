package com.velia.velia.core.format

import java.math.BigDecimal
import java.math.RoundingMode
import java.text.DecimalFormat
import java.text.DecimalFormatSymbols

private const val NARROW_NBSP = ' '
private const val MINUS = '−'

private fun formatter(decimals: Int): DecimalFormat {
    val symbols = DecimalFormatSymbols().apply {
        groupingSeparator = NARROW_NBSP
        decimalSeparator = ','
    }
    val pattern = if (decimals == 0) "#,##0" else "#,##0." + "0".repeat(decimals)
    return DecimalFormat(pattern, symbols).apply { roundingMode = RoundingMode.HALF_UP }
}

fun BigDecimal.toEuro(decimals: Int = 2): String = formatter(decimals).format(abs()) + " €"

fun BigDecimal.toSignedEuro(decimals: Int = 2): String = when {
    signum() < 0 -> "$MINUS${toEuro(decimals)}"
    signum() > 0 -> "+${toEuro(decimals)}"
    else -> toEuro(decimals)
}

fun String.maskedTail(visible: Int = 4): String = "•••• " + filter { !it.isWhitespace() }.takeLast(visible)

fun String.maskedIban(): String {
    val compact = filter { !it.isWhitespace() }
    return compact.take(4) + " " + compact.maskedTail()
}
