package com.kazemieh.vajehban.feature.onboarding.ui

import kotlin.test.Test
import kotlin.test.assertFalse
import kotlin.test.assertTrue

class LocalProfileTest {
    @Test
    fun invalidContactCannotBeSaved() {
        listOf("", "a", "@", "a@", "@site", "ab c@site", "a@b@site").forEach {
            assertFalse(OnboardingState(name = "Test", email = it).canSubmitSignup)
        }
    }
    @Test
    fun nameIsOnlyRequiredForANewProfile() {
        val contact = OnboardingState(email = " test+qa@example.org ")
        assertTrue(contact.canSubmitLogin)
        assertFalse(contact.canSubmitSignup)
        assertTrue(contact.copy(name = "Test").canSubmitSignup)
    }
}
