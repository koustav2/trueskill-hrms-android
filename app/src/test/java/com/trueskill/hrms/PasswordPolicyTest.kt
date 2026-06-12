package com.trueskill.hrms

import com.trueskill.hrms.core.common.PasswordPolicy
import com.trueskill.hrms.core.common.Validators
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class PasswordPolicyTest {

    @Test
    fun `valid password passes all rules`() {
        assertTrue(PasswordPolicy.isValid("Passw0rd@123"))
        assertTrue(PasswordPolicy.evaluate("Passw0rd@123").all { it.passed })
    }

    @Test
    fun `weak passwords fail`() {
        assertFalse(PasswordPolicy.isValid("weak"))
        assertFalse(PasswordPolicy.isValid("alllowercase1!")) // no uppercase
        assertFalse(PasswordPolicy.isValid("NoSpecial123"))   // no special char
        assertFalse(PasswordPolicy.isValid("NoNumber@Ab"))    // no number
    }

    @Test
    fun `evaluate returns four rules`() {
        assertEquals(4, PasswordPolicy.evaluate("x").size)
    }

    @Test
    fun `email validation`() {
        assertTrue(Validators.isEmail("john.doe@example.com"))
        assertFalse(Validators.isEmail("not-an-email"))
        assertFalse(Validators.isEmail("a@b"))
    }
}
