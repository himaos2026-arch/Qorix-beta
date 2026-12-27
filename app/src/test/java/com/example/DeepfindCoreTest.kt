package com.example

import com.example.core.GuestSignInErrorFormatter
import com.example.core.MathComputeEngine
import com.example.domain.AgentCatalog
import com.example.domain.Department
import com.google.firebase.FirebaseNetworkException
import com.google.firebase.auth.FirebaseAuthException
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class DeepfindCoreTest {

    @Test
    fun guestSignInFailureOnlyReportsConnectionIssueForNetworkErrors() {
        assertTrue(
            GuestSignInErrorFormatter.format(FirebaseNetworkException("network unavailable"))
                .contains("internet connection")
        )
        assertTrue(
            GuestSignInErrorFormatter.format(
                FirebaseAuthException("ERROR_NETWORK_REQUEST_FAILED", "network unavailable")
            ).contains("internet connection")
        )
        assertTrue(
            GuestSignInErrorFormatter.format(
                FirebaseAuthException("ERROR_OPERATION_NOT_ALLOWED", "disabled")
            ).contains("Enable Anonymous sign-in")
        )
        assertTrue(
            GuestSignInErrorFormatter.format(
                FirebaseAuthException("ERROR_APP_NOT_AUTHORIZED", "package mismatch")
            ).contains("package name")
        )
        assertTrue(
            GuestSignInErrorFormatter.format(
                FirebaseAuthException("ERROR_TOO_MANY_REQUESTS", "throttled")
            ).contains("Wait a few minutes")
        )
        assertTrue(
            GuestSignInErrorFormatter.format(
                FirebaseAuthException("ERROR_UNKNOWN", "unknown")
            ).contains("ERROR_UNKNOWN")
        )
        assertFalse(
            GuestSignInErrorFormatter.format(IllegalStateException("unknown"))
                .contains("internet")
        )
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
