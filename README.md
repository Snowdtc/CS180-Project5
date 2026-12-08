# Maze Adventure

CS180 Project 5 — Purdue University

**Developer:** Himank Yadav

## Description

Maze Adventure is a 2D maze adventure game developed using Java Swing. The objective is to navigate through three increasingly difficult mazes, collect coins and keys, avoid enemies and reach the final exit.

## Features

- Three different maze layouts
- Player movement and wall collision detection
- Animated player and slime sprites
- Collectible coins and keys
- Locked exit doors
- Patrolling slime enemy
- Chasing ghost enemy
- Score and lives system
- Title screen
- Winning and losing screens
- Restart functionality
- Stack-based undo system
- Status bar displaying game information
- 16 permanent JUnit tests

## Controls

| Key | Action |
|---|---|
| ENTER | Start the game |
| Up arrow | Move up |
| Down arrow | Move down |
| Left arrow | Move left |
| Right arrow | Move right |
| U | Undo the previous move |
| N | Skip to the next level for demonstration |
| R | Restart from an ending screen |

## Gameplay


The player starts with 3 lives. Each collected coin awards 10 points. The player must collect the key before reaching the exit.

The slime patrols a corridor while the ghost attempts to chase the player. Enemy collisions remove one life. Completing a level restores one life, which is up to a maximum of three.


The player wins after completing all three levels and loses when all lives are lost.

## Extra Feature — Undo

The undo feature uses a Stack of GameState objects to store previous game states.

Before each successful movement, the game saves a snapshot containing the player position, enemy positions, score, lives, collectibles and other relevant information.

Pressing U restores the most recent saved state. Undo history is cleared when restarting or changing levels.

## Requirements

- Java JDK 25
- JUnit Platform Console Standalone 1.14.3 for testing

## Running the Game

From the project directory:

```bash
java Main.java
```

Alternatively, compile and run:

```bash
javac Main.java GamePanel.java GameLogic.java GameState.java
java Main
```

## Running JUnit Tests

Place junit-platform-console-standalone-1.14.3.jar in the project directory.

Compile:

```bash
javac -cp junit-platform-console-standalone-1.14.3.jar *.java
```

Run the tests:

```bash
java -jar junit-platform-console-standalone-1.14.3.jar execute -cp . --scan-class-path
```

## Test Results

- Total tests: 16
- Successful tests: 16
- Failed tests: 0
- Undo-specific tests: 6

## Project Files

| File | Purpose |
|---|---|
| Main.java | Creates the game window |
| GamePanel.java | Handles graphical rendering and keyboard input |
| GameLogic.java | Stores game information and implements gameplay rules |
| GameState.java | Stores snapshots for the undo feature |
| GameLogicTests.java | Contains permanent JUnit tests |
| DECISIONS.md | Development decision log |
| REFLECTION.md | Project reflection |
| PNG files | Game artwork |

## Artwork

Character and object artwork was obtained from OpenGameArt.org. See DECISIONS.md for individual artwork sources and credits.

## Development Status

All planned major gameplay features have been implemented. All 16 JUnit tests passed during final automated testing.