# Petri Lab: Grow Your First Colony

## 1. Overview
This Java console application simulates a microbial colony growing inside a Petri dish. The `Microbe` class models individual organisms with encapsulated state, validating inputs and managing feeding, size-based metabolism, survival, and cell division. The `PetriDish` class organizes the microbes in a fixed-size array, advancing simulation time in discrete ticks while tracking population statistics and removing dead cells.

## 2. How to Compile and Run
Ensure you have Java 17 or newer installed. Open a terminal in the root directory of the project (`assignment1-petri-lab/`) and run:

```bash
javac -d out src/*.java
java -cp out Main
java -cp out PetriTests
```

## 3. Screenshots

### Simulation Output (`Main`)
![Main Simulation Output](docs/screenshots/Screenshot&2026-12-16&190612)(docs/screenshots/Screenshot 2026-12-16 190542)(docs/screenshots/Screenshot 2026-12-16 190524)

### Unit Tests (`PetriTests`)
![PetriTests Output](docs/screenshots/Screenshot&2026-12-16&190628)

## 4. Reflection Questions

* **Why is there no setter for `species`, `energy`, and `generation`?**
  In this simulation, a microbe's `species` is immutable (`final`) once created, and `generation` should only increase naturally through the `divide()` method rather than arbitrary external modification. Similarly, `energy` is strictly governed by internal lifecycle mechanics (`eat()`, `live()`, and `divide()`) to preserve data invariants—preventing external code from bypassing the `0–100` bounds, reviving a dead microbe, or forcing division without meeting the energy threshold.

* **Why does `tick()` save `before`, even though a daughter (`energy <= 50`) could not divide in its first tick anyway?**
  Saving `int before = count` isolates the existing population from newly born daughter cells (which are appended to the array starting at index `before`). Even though a daughter cannot divide immediately, iterating up to `count` instead of `before` would cause newborn microbes to execute `live()` and lose energy during the very same tick they were created, and would cause chain-reaction divisions in a single tick if division rules were ever adjusted.

* **One bug encountered and how it was fixed:**
  During boundary testing of `eat(int food)`, checking `if (energy + food > 100)` caused a signed 32-bit integer overflow when `Integer.MAX_VALUE` was passed as `food`, wrapping the sum into a negative number. I fixed this by rewriting the check as `if (food > 100 - energy)` before performing the addition.

## 5. AI Use
Used Gemini to clarify edge-case requirements in the specification (such as integer overflow protection in `eat()` and `Double.NaN` range validation) and to help structure test cases for `PetriTests.java`. All code was manually written, compiled, and verified.