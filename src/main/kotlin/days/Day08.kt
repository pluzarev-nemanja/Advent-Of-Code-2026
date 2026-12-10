package com.nemanjapluzarev.days

import kotlin.math.sqrt

private data class Password(
    val seed: String, var passwordStartPosition: Int, val passwordLength: Int
) {
    val startIndex: Int
        get() = passwordStartPosition - 1

    val endIndex: Int
        get() = startIndex + passwordLength
}

object Day08 : Day<String, String>(8, "Word Pass") {

    override fun partOne(input: List<String>): String {
        val passwordInfo = input.parseInputPassword()
        var password = passwordInfo.seed
        var step = 1
        while (password.length < passwordInfo.endIndex) {
            password += password.substring(step - 1, 2 * step - 1).reversed()
            step++
        }
        return password.substring(passwordInfo.startIndex, passwordInfo.endIndex)
    }

    override fun partTwo(input: List<String>): String {
        val info = input.parseInputPassword()
        val start = info.startIndex.toLong() + 100_000_000_000_000L
        return (start until start + info.passwordLength)
            .map { charAt(info.seed, it) }
            .joinToString("")
    }

    private fun charAt(seed: String, index: Long): Char {
        val seedLen = seed.length.toLong()
        var idx = index
        while (idx >= seedLen) {
            val rem = idx - seedLen
            var step = sqrt(2.0 * rem).toLong()
            while (step * (step + 1) / 2 <= rem) step++
            while (step * (step - 1) / 2 > rem) step--

            val offset = rem - step * (step - 1) / 2
            idx = (2 * step - 2) - offset
        }
        return seed[idx.toInt()]
    }

    private fun List<String>.parseInputPassword(): Password {
        val (seed, start, length) = map { it.substringAfter(": ") }
        return Password(seed, start.toInt(), length.toInt())
    }

    private val example = """
            Seed: abcde
            Password start: 60
            Password length: 8
        """.trimIndent().lines()

    override val partOneExamples: List<Example<String>> = listOf(Example(example, "dceacbed"))
    override val partTwoExamples: List<Example<String>> = listOf(Example(example, "edebcaac"))
}