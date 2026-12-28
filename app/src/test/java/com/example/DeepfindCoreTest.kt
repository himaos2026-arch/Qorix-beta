package com.example

import com.example.core.GuestSignInErrorFormatter
import com.example.core.MathComputeEngine
import com.example.domain.AgentCatalog
import com.example.domain.Department
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class DeepfindCoreTest {

    @Test
    fun guestSignInExplainsWhenAnonymousProviderIsDisabled() {
        val message = GuestSignInErrorFormatter.format(
            errorCode = "ERROR_OPERATION_NOT_ALLOWED",
            message = "Operation not allowed"
        )

        assertTrue(message.contains("Anonymous"))
        assertFalse(message.contains("internet"))
    }

    @Test
    fun guestSignInOnlySuggestsInternetCheckForNetworkErrors() {
        val message = GuestSignInErrorFormatter.format(
            errorCode = "ERROR_NETWORK_REQUEST_FAILED",
            message = "A network error occurred"
        )

        assertTrue(message.contains("internet connection"))
    }

    @Test
    fun guestSignInReportsOtherFirebaseFailuresWithoutBlamingInternet() {
        val rateLimited = GuestSignInErrorFormatter.format("ERROR_TOO_MANY_REQUESTS", "blocked")
        val unknown = GuestSignInErrorFormatter.format("ERROR_INTERNAL_ERROR", "unknown")

        assertTrue(rateLimited.contains("Wait a few minutes"))
        assertTrue(unknown.contains("ERROR_INTERNAL_ERROR"))
        assertFalse(unknown.contains("internet"))
    }

    @Test
    fun catalogHasExactlyNineUniqueAgentsMatchingTeamRoster() {
        val agents = AgentCatalog.allAgents
        assertEquals(9, agents.size)
        assertEquals(9, agents.map { it.id }.toSet().size)
        assertEquals((1..9).toList(), agents.map { it.number })
        assertEquals(9, agents.map { it.department }.toSet().size)
        Department.entries.forEach { dept ->
            assertEquals(1, AgentCatalog.byDepartment(dept).size)
        }

        val expectedNames = listOf(
            "CEO Agent",
            "Research Agent",
            "Math Agent",
            "Coding Agent",
            "Exam Agent",
            "Analyst Agent",
            "Creative Agent",
            "Security Agent",
            "Personal Assistant"
        )
        assertEquals(expectedNames, agents.map { it.name })

        // Verify every specialist has a complete individual expertise profile
        agents.forEach { agent ->
            assertTrue("${agent.id} name blank", agent.name.isNotBlank())
            assertTrue("${agent.id} role blank", agent.role.isNotBlank())
            assertTrue("${agent.id} expertise blank", agent.expertise.isNotBlank())
            assertTrue("${agent.id} systemInstruction blank", agent.systemInstruction.isNotBlank())
            assertTrue("${agent.id} tools empty", agent.tools.isNotEmpty())
            assertTrue("${agent.id} capabilities empty", agent.capabilities.size >= 3)
            assertTrue("${agent.id} communicationRule blank", agent.communicationRule.isNotBlank())
            assertTrue("${agent.id} verificationRule blank", agent.verificationRule.isNotBlank())
            assertTrue("${agent.id} starterPrompt blank", agent.starterPrompt.isNotBlank())
        }
    }

    @Test
    fun autoSelectTeamRoutesMathAndIncludesCritics() {
        val team = AgentCatalog.autoSelectTeam("Investigate the Collatz conjecture modulo 16")
        assertTrue(team.any { it.id == "agent_01" }) // CEO Agent
        assertTrue(team.any { it.id == "agent_03" }) // Math Agent
        assertTrue(team.any { it.id == "agent_02" }) // Research Agent
        assertTrue(team.any { it.id == "agent_06" }) // Analyst Agent
    }

    @Test
    fun mathComputeEngineProducesCorrectDeterministicResults() {
        val collatz27 = MathComputeEngine.analyzeCollatz(27)
        assertTrue(collatz27.summary.contains("111 steps"))
        assertTrue(collatz27.summary.contains("peak = 9232"))

        val goldbach28 = MathComputeEngine.checkGoldbach(28)
        assertTrue(goldbach28.summary.contains("5 + 23"))

        assertTrue(MathComputeEngine.isPrime(97))
        assertFalse(MathComputeEngine.isPrime(91))

        val twin = MathComputeEngine.scanTwinPrimes(20)
        // Twin prime pairs <= 20: (3,5), (5,7), (11,13), (17,19)
        assertTrue(twin.summary.contains("4 twin prime pairs"))

        val perfect28 = MathComputeEngine.checkPrimeFactorsAndAbundance(28)
        assertTrue(perfect28.summary.contains("PERFECT"))
    }
}
