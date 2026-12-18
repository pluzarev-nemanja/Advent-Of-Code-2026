import com.nemanjapluzarev.days.*
import org.junit.jupiter.api.DynamicTest
import org.junit.jupiter.api.TestFactory
import kotlin.test.assertEquals

class DaysTest {

    data class Answer<Part1, Part2>(
        val day: Day<Part1, Part2>,
        val partOne: Part1? = null,
        val partTwo: Part2? = null,
    )

    @TestFactory
    fun days() = listOf(
        Answer(Day01, partOne = 164978112, partTwo = 115458408),
        Answer(Day02, partOne = 3692, partTwo = 6079),
        Answer(Day03, partOne = 303, partTwo = 1147),
        Answer(Day04, partOne = 7934, partTwo = 1684),
        Answer(Day05, partOne = 23444, partTwo = 40914088),
        Answer(Day06, partOne = 1562, partTwo = "33,38"),
        Answer(Day07, partOne = 15794 to 14080, partTwo = 11968 to 14206),
        Answer(Day08, partOne = "pwdqrbdgkpbqrgkp", partTwo = "pwrgkbpwdqrggdbp"),
        Answer(Day09, partOne = 7972978718, partTwo = 8699919838),
        Answer(Day10, partOne = 52201304064, partTwo = 1094862744),
        Answer(Day11, partOne = 13059428, partTwo = 142216182003510),
        Answer(Day12, partOne = 816292706885364, partTwo = 0L),
    ).map { answer ->
        DynamicTest.dynamicTest("Day ${answer.day.number} - ${answer.day.title}") {
            answer.day.partOneExamples.forEach { example ->
                assertEquals(example.expected, answer.day.partOne(example.input))
            }
            answer.partOne?.let { expected ->
                assertEquals(expected, answer.day.partOne())
            }

            answer.day.partTwoExamples.forEach { example ->
                assertEquals(example.expected, answer.day.partTwo(example.input))
            }
            answer.partTwo?.let { expected ->
                assertEquals(expected, answer.day.partTwo())
            }
        }
    }
}
