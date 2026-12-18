# Advent of Code 2026

Kotlin solutions for [Advent of Code 2026](https://adventofcode.com/2026) — puzzles solved day by day, with example-driven tests and a small shared runner.

<p align="center">
  <img src="assets/calendar.gif" alt="Advent of Code 2026 calendar — 24 stars" width="700" />
</p>

<p align="center">
  <strong>24★</strong> · days 1–12 complete · Kotlin / JVM
</p>

## Progress

| Day | Title | ★★ |
|----:|-------|:--:|
| 01 | Dusty Shed | ★★ |
| 02 | Fulminating Farmland | ★★ |
| 03 | Foggy Forest | ★★ |
| 04 | Perilous Pier | ★★ |
| 05 | Rhythmic Factory | ★★ |
| 06 | Obscured Airfield | ★★ |
| 07 | Lava Flows | ★★ |
| 08 | Word Pass | ★★ |
| 09 | Peaceful Parlor | ★★ |
| 10 | Icy Expanse | ★★ |
| 11 | Sprawling Warehouse | ★★ |
| 12 | Unfathomable Workshop | ★★ |

## Structure

```
src/main/kotlin/
  Main.kt                 # run one day or all days
  days/DayXX.kt           # one object per puzzle
  input/InputReader.kt    # loads DayXX.txt from resources
src/main/resources/       # personal puzzle inputs (not always committed)
src/test/kotlin/          # examples + locked answers
```

Each day implements `Day<Part1, Part2>` with:

- `partOne` / `partTwo` for the real input  
- example fixtures for the sample boards from the puzzle text  

## Run

JDK **25** + Gradle wrapper:

```bash
./gradlew test
```

In IntelliJ, run `MainKt` with a day number (or no args for every day):

```text
=== Day 09: Peaceful Parlor ===
|> Part 1: 7972978718
|> Part 2: 8699919838
```

Puzzle inputs: `src/main/resources/DayXX.txt`.

## Credits

Puzzle text & calendar art © [Advent of Code](https://adventofcode.com/) — please [support the project](https://adventofcode.com/2026/support) if you enjoy it.
