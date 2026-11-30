package com.velia.velia.user.ui.component

import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.input.OffsetMapping
import androidx.compose.ui.text.input.TransformedText
import androidx.compose.ui.text.input.VisualTransformation

object ClientIdVisualTransformation : VisualTransformation {

    private val groups = listOf(4, 8)

    fun format(raw: String): String = buildString {
        raw.forEachIndexed { index, char ->
            if (index in groups) append(' ')
            append(char)
        }
    }

    override fun filter(text: AnnotatedString): TransformedText {
        val raw = text.text
        val formatted = format(raw)
        val mapping = object : OffsetMapping {
            override fun originalToTransformed(offset: Int): Int =
                offset + groups.count { offset > it }

            override fun transformedToOriginal(offset: Int): Int {
                val spacesBefore = groups.withIndex().count { (index, group) -> offset > group + index }
                return (offset - spacesBefore).coerceIn(0, raw.length)
            }
        }
        return TransformedText(AnnotatedString(formatted), mapping)
    }
}
