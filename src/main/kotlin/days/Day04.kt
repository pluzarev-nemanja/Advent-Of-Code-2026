package com.nemanjapluzarev.days

object Day04 : Day<Int, Int>(4, "Perilous Pier") {

    override fun partOne(input: List<String>): Int =
        input.sumOf { barcode -> smallestPeriod(barcode) }


    override fun partTwo(input: List<String>): Int =
        smallestPeriod(input.joinToString(""))

    private fun smallestPeriod(barcode: String): Int =
        (1..barcode.length).first { p -> isValid(barcode, p) }

    private fun isValid(barcode: String, p: Int): Boolean =
        barcode
            .withIndex()
            .filter { it.value != '?' }
            .groupBy { it.index % p }
            .values
            .all { group -> group.map { it.value }.distinct().size <= 1 }

    private val example = listOf(
        "rgbrgbrgbr",
        "?rv",
        "o??v???y",
        "??bg?v??",
        "??b?????",
        "???"
    )
    private val example2 = listOf(
        "rro??",
        "?g",
        "?g???",
        "??r?????",
        "??g?",
        "??",
        "yy?v?o",
        "???v",
        "b?g??",
        "?y??v?or",
        "????r?o",
        "??",
        "?????",
        "?r??v?r"
    )
    override val partOneExamples: List<Example<Int>> = listOf(Example(example, 16))
    override val partTwoExamples: List<Example<Int>> = listOf(Example(example2, 16))
}