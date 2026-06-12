package com.trueskill.hrms.core.common

/** Client-side mirror of the backend password policy (Change Password screen rules). */
object PasswordPolicy {
    data class Rule(val label: String, val passed: Boolean)

    fun evaluate(password: String): List<Rule> = listOf(
        Rule("At least 8 characters", password.length >= 8),
        Rule("One uppercase letter", password.any { it.isUpperCase() }),
        Rule("One number", password.any { it.isDigit() }),
        Rule("One special character", password.any { !it.isLetterOrDigit() }),
    )

    fun isValid(password: String): Boolean = evaluate(password).all { it.passed }
}

object Validators {
    private val EMAIL_REGEX = Regex("^[A-Za-z0-9._%+-]+@[A-Za-z0-9.-]+\\.[A-Za-z]{2,}$")
    fun isEmail(value: String): Boolean = EMAIL_REGEX.matches(value.trim())
    fun isNotBlank(value: String): Boolean = value.trim().isNotEmpty()
}
