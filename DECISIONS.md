# CS180 Project 5 — Maze Adventure

**Name:** [Your full name]

## Game Overview

My project is 2d maze adventure game developed using Java Swing. The goal of the game is to navigate through different mazes, then collect items and avoid enemies until a player reaches the exit.

I want to keep the game simple while using programming concepts that I learned throughout CS180, including arrays, object-oriented programming, stacks, and GUI development.

## Extra Feature: Undo Movement


My planned extra feature is undo system that enables the player to return to a previous game state. I plan to use stack so i can store previous states because a stack follows the (LIFO principle).

The feature will be tested by checking whether previous positions and relevant game states are restored correctly and whether undo works safely when the stack is empty.

## Decomposition

| Step | Task | Oracle |
|---|---|---|
| 1 | Create the initial game window | Compile and visually inspect |
| 2 | Create and display the maze using a 2D array | Visual inspection |
| 3 | Add the player character | Visual inspection |
| 4 | Implement keyboard movement | Run and test |
| 5 | Prevent movement through walls | JUnit and manual testing |
| 6 | Add coins, keys and an exit | JUnit and manual testing |
| 7 | Implement two types of enemies | JUnit and visual inspection |
| 8 | Add scoring, lives, winning and losing | JUnit and manual testing |
| 9 | Add three different levels | Run and test |
| 10 | Implement title screen and restart | Manual testing |
| 11 | Store previous game states in a stack | JUnit |
| 12 | Implement undo and restore game states | JUnit and manual testing |
| 13 | Add character artwork and animation | Visual inspection |
| 14 | Test and debug the completed game | JUnit and manual testing |

## Grader Tour

To be completed after the game features have been implemented and verified.

## Entry 1 — Creating the Game Window

**Prompt(s):** I asked Zoo Code to replace the original sprite example with a simple Java Swing window and game panel without dependencies on the original sprite classes.

**Result:** ACCEPTED. Zoo modified Main.java and GamePanel.java. Main.java creates the JFrame, while GamePanel.java extends JPanel and provides the drawing area for the game.

**Verified by:** I compiled both Java files using javac and attempted to run the program. The initial compilation succeeded, but running the program produced an UnsupportedClassVersionError.

**Went wrong:** My Java compiler was using Java 25, while the runtime was using Java 8. I corrected the Java runtime configuration and was able to open the game window. This showed me that successfully compiling a program does not necessarily mean it will run correctly.

## Entry 2 — Creating the Maze Layout

**Prompt(s):** I asked Zoo Code to create a maze using a two-dimensional integer array, separate the maze data from the GUI, and draw the maze inside the existing game window.

**Result:** ACCEPTED. Zoo created GameLogic.java and updated GamePanel.java and Main.java. The maze contains 15 rows and 20 columns, with 1 representing walls and 0 representing walkable spaces.

**Verified by:** I ran the program and visually inspected the maze. The game displayed brown walls and tan paths inside the window.

**Went wrong:** The maze rendered successfully, although the initial window appeared to clip part of the bottom of the maze. This is something to address when implementing player movement.

## Additional Entries

Pending further development and verification.

## Artwork Credits

- OpenGameArt.org — Hero: https://opengameart.org/content/hero-character-sprite-sheet
-2D Slime Animated: https://opengameart.org/content/2d-slime-animated
-Ghost-Like RPG Character: https://opengameart.org/content/ghost-like-rpg-character
-Key Sprite: https://opengameart.org/content/key-sprite
-Coin: https://opengameart.org/content/coin-6
-Door: https://opengameart.org/content/dungeon-door-40x40
- License: CC0
- Individual sprites used: To be updated after selecting and implementing the artwork.