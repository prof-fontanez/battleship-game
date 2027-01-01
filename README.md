# Battleship Game

A Battleship game with a web interface, where you place your ships and play against the computer. **It is under development:** for now, it only runs the console simulation it started from.

This project grew out of [battleship-simulator](https://github.com/prof-fontanez/battleship-simulator), a one-player simulation that illustrates object-oriented Java.

## Plan

- [x] Rules of the game in Java, with tests
- [ ] Game controller for two sides, each with its own board
- [ ] Java web backend
- [ ] React interface to place ships and call shots, showing your board and your opponent's as you know it
- [ ] Two human players

## Project layout

- `server`: the Java code, built with Maven
- `client`: the React interface (not created yet)

## Running it

You need JDK 21 or later and Maven.

**From an IDE:** open `server/pom.xml` as a project and run `Main`.

**From a terminal,** in the `server` folder:

```
mvn test
java -cp target/classes board.Main
```

`mvn test` compiles the code and runs the tests. The second command plays the simulation.

## What the simulation shows

The simulation first shows the board with the ships on it, then announces every shot. After a hit, it shows the board again:

```
coordinates G8 is a miss.
coordinates H4 is a miss.
coordinates E10 is a miss.
coordinates C5 is a hit!
1 . . . . . . . . . 
1 . . . . . . . . . 
1 . . 2 * 2 2 2 . . 
1 . . . . . . . 3 . 
. . . . . . . . 3 o 
. . . . . 4 4 4 3 . 
. . . . . . . o . . 
. . . o . . . . . . 
. . . . . . . . 5 5 
. . . . . . . . . . 
```

Rows are lettered A to J from top to bottom, and columns are numbered 1 to 10 from left to right.

| Symbol | Meaning |
|---|---|
| `.` | Open water |
| `o` | Miss |
| `*` | Hit |
| `1` | Battleship (4 squares) |
| `2` | Carrier (5 squares) |
| `3` | Submarine (3 squares) |
| `4` | Cruiser (3 squares) |
| `5` | Destroyer (2 squares) |

When a ship sinks, the simulation also says which one it was, such as `You sank their carrier`.

## How the code is organized

Each class has one job:

| Class | Job |
|---|---|
| `Main` | Places the ships, connects the other classes and starts the game |
| `Game` | Takes the turns and ends the game |
| `Board` | Knows where the ships are and what was hit |
| `ShotGenerator` | Provides every coordinate once, in random order |
| `ConsoleView` | Does all the printing |

They share a few small types:

| Type | What it represents |
|---|---|
| `Coordinates` | A row and a column |
| `GamePiece` | A ship: its ID and its type |
| `ShipType` | The kinds of ships and their sizes |
| `Orientation` | Vertical or horizontal |
| `LetterCoord` | The letter shown for each row |
| `ShotResult` | What happened with a shot: miss, hit, sunk or already called |
