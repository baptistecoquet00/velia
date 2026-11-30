package com.velia.velia.user.domain.stateflow

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class LoginStateFlowTest {

    private val login = mutableLoginStateFlow()

    @Test
    fun `client id can be typed one digit at a time`() {
        "0482".forEachIndexed { index, _ -> login.updateClientId("0482".take(index + 1)) }
        assertEquals("0482", login.form.value.clientId)
    }

    @Test
    fun `client id keeps only digits`() {
        login.updateClientId("04a8 2-19")
        assertEquals("048219", login.form.value.clientId)
    }

    @Test
    fun `client id is capped at ten digits`() {
        login.updateClientId("048219375512")
        assertEquals("0482193755", login.form.value.clientId)
    }

    @Test
    fun `secret code keeps only digits and is capped at six`() {
        login.updateSecretCode("12a3 4567")
        assertEquals("123456", login.form.value.secretCode)
    }

    @Test
    fun `cannot submit while lengths are incomplete`() {
        login.updateClientId("048219375")
        login.updateSecretCode("123456")
        assertFalse(login.form.value.canSubmit)

        login.updateClientId("0482193755")
        login.updateSecretCode("12345")
        assertFalse(login.form.value.canSubmit)
    }

    @Test
    fun `can submit with ten digit client id and six digit code`() {
        login.updateClientId("0482193755")
        login.updateSecretCode("123456")
        assertTrue(login.form.value.canSubmit)
    }

    @Test
    fun `remember me can be toggled`() {
        assertTrue(login.form.value.rememberMe)
        login.setRememberMe(false)
        assertFalse(login.form.value.rememberMe)
    }

    @Test
    fun `clear secret code keeps the client id`() {
        login.updateClientId("0482193755")
        login.updateSecretCode("123456")
        login.clearSecretCode()
        assertEquals("0482193755", login.form.value.clientId)
        assertEquals("", login.form.value.secretCode)
    }

    @Test
    fun `read only view follows the mutable state`() {
        val readOnly = login.asLoginStateFlow()
        login.updateClientId("123")
        assertEquals("123", readOnly.form.value.clientId)
    }
}
