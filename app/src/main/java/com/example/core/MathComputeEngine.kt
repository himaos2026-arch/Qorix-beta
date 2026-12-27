package com.example.core

import kotlin.math.sqrt

data class ComputationResult(
    val toolName: String,
    val inputLabel: String,
    val summary: String,
    val details: String,
    val classification: String
)

/**
 * Deterministic on-device mathematical experimentation sandbox.
 * Strictly separates finite experimental evidence from mathematical proof.
 */
object MathComputeEngine {

    fun isPrime(n: Long): Boolean {
        if (n < 2L) return false
        if (n == 2L || n == 3L) return true
        if (n % 2L == 0L || n % 3L == 0L) return false
        var i = 5L
        while (i * i <= n) {
            if (n % i == 0L || n % (i + 2L) == 0L) return false
            i += 6L
        }
        return true
    }

    fun analyzeCollatz(startInput: Long, maxSteps: Int = 5000): ComputationResult {
        val start = startInput.coerceAtLeast(1L)
        var current = start
        var steps = 0
        var peak = start
        val preview = mutableListOf(start)

        while (current != 1L && steps < maxSteps) {
            current = if (current % 2L == 0L) {
                current / 2L
            } else {
                if (current > (Long.MAX_VALUE - 1L) / 3L) {
                    return ComputationResult(
                        toolName = "Collatz Trajectory",
                        inputLabel = "n = $start",
                        summary = "Overflow guard triggered at step $steps.",
                        details = "Value exceeded 64-bit signed integer range before reaching 1.\nFirst terms: ${preview.joinToString(" -> ")}",
                        classification = "EXPERIMENTAL (INCOMPLETE)"
                    )
                }
                3L * current + 1L
            }
            if (current > peak) peak = current
            steps++
            if (preview.size < 20) preview.add(current)
        }

        val reachedOne = current == 1L
        val summary = if (reachedOne) {
            "n = $start reached 1 in $steps steps (peak = $peak)."
        } else {
            "n = $start did not reach 1 within $maxSteps steps (last = $current, peak = $peak)."
        }
        val details = buildString {
            appendLine("Trajectory preview: ${preview.joinToString(" -> ")}${if (steps >= preview.size) " -> ..." else ""}")
            appendLine("Total stopping time: $steps")
            appendLine("Maximum value attained: $peak")
            appendLine("Note: Finite verification supports evidence only; it is NOT a proof of the Collatz Conjecture.")
        }
        return ComputationResult(
            toolName = "Collatz Trajectory",
            inputLabel = "n = $start",
            summary = summary,
            details = details.trim(),
            classification = if (reachedOne) "EXPERIMENTAL (FINITE CHECK)" else "EXPERIMENTAL (LIMIT REACHED)"
        )
    }

    fun checkGoldbach(evenInput: Long): ComputationResult {
        val n = when {
            evenInput < 4L -> 4L
            evenInput % 2L != 0L -> evenInput + 1L
            else -> evenInput
        }.coerceAtMost(1_000_000L)

        val pairs = mutableListOf<Pair<Long, Long>>()
        var p = 2L
        while (p <= n / 2L) {
            val q = n - p
            if (isPrime(p) && isPrime(q)) {
                pairs.add(p to q)
                if (pairs.size >= 8) break
            }
            p = if (p == 2L) 3L else p + 2L
        }

        val summary = if (pairs.isNotEmpty()) {
            "Found ${pairs.size}${if (pairs.size == 8) "+" else ""} prime partition(s) for $n (first: ${pairs.first().first} + ${pairs.first().second})."
        } else {
            "No Goldbach partition found for $n — double-check input!"
        }
        val details = buildString {
            appendLine("Input even integer: $n")
            if (pairs.isNotEmpty()) {
                appendLine("Sample partitions: ${pairs.joinToString(", ") { "${it.first}+${it.second}" }}")
            }
            appendLine("Note: Checking a single integer is experimental evidence, not a proof of Goldbach's Conjecture.")
        }
        return ComputationResult(
            toolName = "Goldbach Partition Finder",
            inputLabel = "n = $n",
            summary = summary,
            details = details.trim(),
            classification = if (pairs.isNotEmpty()) "EXPERIMENTAL (FINITE CHECK)" else "COUNTEREXAMPLE CANDIDATE"
        )
    }

    fun scanTwinPrimes(limitInput: Long): ComputationResult {
        val limit = limitInput.coerceIn(10L, 100_000L)
        val pairs = mutableListOf<Pair<Long, Long>>()
        var n = 3L
        while (n + 2L <= limit) {
            if (isPrime(n) && isPrime(n + 2L)) {
                pairs.add(n to (n + 2L))
            }
            n += 2L
        }
        val last = pairs.lastOrNull()
        val summary = if (last != null) {
            "Found ${pairs.size} twin prime pairs up to $limit (largest: (${last.first}, ${last.second}))."
        } else {
            "No twin prime pairs found up to $limit."
        }
        val firstPreview = pairs.take(8).joinToString(", ") { "(${it.first},${it.second})" }
        val details = buildString {
            appendLine("Upper bound: $limit")
            appendLine("Total twin prime pairs: ${pairs.size}")
            appendLine("First pairs: $firstPreview")
            if (last != null) appendLine("Largest pair in range: (${last.first}, ${last.second})")
            appendLine("Note: Finite prime counts do not prove infinitude of twin primes.")
        }
        return ComputationResult(
            toolName = "Twin Prime Scanner",
            inputLabel = "limit = $limit",
            summary = summary,
            details = details.trim(),
            classification = "EXPERIMENTAL (FINITE COUNT)"
        )
    }

    fun checkPrimeFactorsAndAbundance(input: Long): ComputationResult {
        val n = input.coerceIn(2L, 1_000_000_000L)
        var rem = n
        val factors = mutableListOf<Pair<Long, Int>>()
        var d = 2L
        val limit = sqrt(rem.toDouble()).toLong() + 1L
        while (d <= limit && rem > 1L) {
            var count = 0
            while (rem % d == 0L) {
                rem /= d
                count++
            }
            if (count > 0) factors.add(d to count)
            d = if (d == 2L) 3L else d + 2L
            if (d * d > rem) break
        }
        if (rem > 1L) factors.add(rem to 1)

        // Sum of proper divisors via multiplicative formula
        var sigma = 1L
        for ((p, exp) in factors) {
            var term = 1L
            var pow = 1L
            repeat(exp) {
                pow *= p
                term += pow
            }
            sigma *= term
        }
        val properSum = sigma - n
        val type = when {
            properSum == n -> "PERFECT"
            properSum > n -> "ABUNDANT"
            else -> "DEFICIENT"
        }
        val factorStr = factors.joinToString(" * ") { (p, e) -> if (e == 1) "$p" else "$p^$e" }
        return ComputationResult(
            toolName = "Factorization & Abundance",
            inputLabel = "n = $n",
            summary = "$n = $factorStr · $type (s(n) = $properSum).",
            details = buildString {
                appendLine("Prime factorization: $factorStr")
                appendLine("Sum of all divisors sigma(n): $sigma")
                appendLine("Sum of proper divisors s(n): $properSum")
                appendLine("Parity: ${if (n % 2L == 0L) "EVEN" else "ODD"} · Classification: $type")
                appendLine("Note: Odd perfect numbers remain an open problem (no example known below 10^1500).")
            }.trim(),
            classification = if (n % 2L == 1L && type == "PERFECT") "COUNTEREXAMPLE CANDIDATE" else "EXPERIMENTAL (DETERMINISTIC)"
        )
    }
}
