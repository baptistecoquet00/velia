package com.velia.velia.core.format

import java.math.BigDecimal
import java.math.RoundingMode
import java.text.DecimalFormat
import java.text.DecimalFormatSymbols

// Format français du cahier des charges : "12 480,35 €", débits "−42,18 €", crédits "+2 850,00 €".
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

/** "12 480,35 €" (toujours sans signe ; valeur absolue). */
fun BigDecimal.toEuro(decimals: Int = 2): String = formatter(decimals).format(abs()) + " €"

/** "+2 850,00 €" si positif, "−42,18 €" si négatif. */
fun BigDecimal.toSignedEuro(decimals: Int = 2): String = when {
    signum() < 0 -> "$MINUS${toEuro(decimals)}"
    signum() > 0 -> "+${toEuro(decimals)}"
    else -> toEuro(decimals)
}

/** Données sensibles masquées par défaut : "•••• 4821". */
fun String.maskedTail(visible: Int = 4): String = "•••• " + filter { !it.isWhitespace() }.takeLast(visible)

/** IBAN masqué : "FR76 •••• 4821". */
fun String.maskedIban(): String {
    val compact = filter { !it.isWhitespace() }
    return compact.take(4) + " " + compact.maskedTail()
}
