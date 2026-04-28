# TypingRaceSimulator

Object Oriented Programming Project — ECS414U

**Author:** Aayan Saad

## Project Structure

TypingRaceSimulator/
├── Part1/    # Textual simulation (Java, command-line)
└── Part2/    # GUI simulation (Java Swing)

## Part 1 — Textual Simulation

### How to compile

cd Part1
javac Typist.java TypingRace.java

### How to run

The race is started by calling startRace() on a TypingRace object:

java TypingRace

A simple way to test is to use the main method already in TypingRace.java which sets up three typists and starts the race automatically.

## Part 2 — GUI Simulation

### How to compile

cd Part2
javac Typist.java TypingRaceGUI.java

### How to run

java TypingRaceGUI

This opens a graphical window where you can configure typists, choose a passage, set difficulty modifiers, and watch the race. After each race, stats and a leaderboard are displayed.

## Dependencies

- Java Development Kit (JDK) 11 or higher
- No external libraries required for either part
- Part 2 uses Java Swing (included in standard JDK)

## Notes

- All code compiles and runs using standard command-line tools
- No IDE-specific configuration required
- Part 1 starter code was originally written by Ty Posaurus and contained bugs which have been identified and fixed