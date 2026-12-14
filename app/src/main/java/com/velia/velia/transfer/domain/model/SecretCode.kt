package com.velia.velia.transfer.domain.model

object SecretCode {
    const val LENGTH = 6

    fun sanitize(input: String): String = input.filter { it.isDigit() }.take(LENGTH)

    fun isValid(code: String): Boolean = code.length == LENGTH && code.all { it.isDigit() }
}
