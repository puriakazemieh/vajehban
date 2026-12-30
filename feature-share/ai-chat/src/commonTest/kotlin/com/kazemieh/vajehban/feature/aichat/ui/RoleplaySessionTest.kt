package com.kazemieh.vajehban.feature.aichat.ui

import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse

class RoleplaySessionTest {
    @Test
    fun changingScenarioKeepsLocalHistoryButNeverConsent() {
        val first = AiStudioState(chatInput = "Hallo", completedGoals = setOf(1), consent = true)
        val second = first.switchScenario(first.scenarios.last())
        assertFalse(second.consent)
        assertEquals("", second.chatInput)
        assertEquals(second.selectedScenario.openingDe, second.messages.single().textDe)
        val restored = second.copy(chatInput = "Danke", consent = true).switchScenario(first.selectedScenario)
        assertEquals("Hallo", restored.chatInput)
        assertEquals(first.completedGoals, restored.completedGoals)
        assertEquals(first.messages, restored.messages)
        assertFalse(restored.consent)
        assertEquals("Danke", restored.switchScenario(second.selectedScenario).chatInput)
    }
}
