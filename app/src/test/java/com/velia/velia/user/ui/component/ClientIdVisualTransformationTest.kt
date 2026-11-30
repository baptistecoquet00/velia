package com.velia.velia.user.ui.component

import androidx.compose.ui.text.AnnotatedString
import org.junit.Assert.assertEquals
import org.junit.Test

class ClientIdVisualTransformationTest {

    @Test
    fun `groups the client id as four four two`() {
        assertEquals("0482 1937 55", ClientIdVisualTransformation.format("0482193755"))
        assertEquals("0482", ClientIdVisualTransformation.format("0482"))
        assertEquals("0482 1", ClientIdVisualTransformation.format("04821"))
    }

    @Test
    fun `offsets map both ways`() {
        val transformed = ClientIdVisualTransformation.filter(AnnotatedString("0482193755"))
        val mapping = transformed.offsetMapping
        (0..10).forEach { original ->
            assertEquals(original, mapping.transformedToOriginal(mapping.originalToTransformed(original)))
        }
        assertEquals(12, mapping.originalToTransformed(10))
        assertEquals(4, mapping.transformedToOriginal(5))
    }
}
