# CS180 Project 5 — Maze Adventure

**Name:** Himank Yadav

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

## Grader Tour

1. Run the game and press ENTER on the title screen.
2. Use the arrow keys to navigate through the maze.
3. Attempt to move into a wall to demonstrate collision detection.
4. Collect coins to increase the score by 10 points each.
5. Collect the key before reaching the exit door.
6. Observe the slime patrolling and the ghost chasing the player.
7. Observe the score, lives, level, key status and undo counter in the status bar.
8. Press U after moving to demonstrate the undo feature. Undo restores the previous game state, including collected coins and score.
9. Press N to skip to the next level for demonstration purposes. There are three levels with different maze layouts and enemy movement speeds.
10. Complete all three levels to reach the winning screen, or lose all three lives to reach the game-over screen.
11. Press R on an ending screen to restart the game.

Undo history is cleared when changing levels or restarting. Undo can also recover a previous state after game over but cannot be used after winning.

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

## Entry 3 — Player Movement and Wall Collisions

Prompt(s): I asked Zoo Code to add a playable character to my maze game using the arrow keys. I also asked it to prevent the player from moving through walls or outside the maze and fix the window clipping issue.
Result:  ACCEPTED. Zoo update the gamelogic.java to store the player row and column. It added a moveplay() method that checks whether the next position was withinz the maze and it is a walkable path. Game panel.java was updated with a KeyListener to handle arrow key inputs.
Verified by: I reviewed the movement conditions and ran the game so I could inspect the players movement. The movement logic checks the next tile before changing the players position.
Went wrong: The previous window used frame.setSize(), which would cause part of the to be clipped because the window dimensions would include a title bar and border. Zoo replaced the frame.pack() allowed the window to fit the panel properly.
Entry 4 — Player Sprite and Animation
Prompt(s): I asked Zoo Code to replace the character drawn using rectangles and circles with my downloaded player.png sprite. I wanted it to display an individual character frame instead of the entire sprite sheet and add a simple walking animation.
Result: It accepted. Zoo modified GamePane.java so it could load the player image using ImageIO and Buffered Image. The spire shet had dimensiosn of 240x488 pixels. Zoo used getSubimage() so it could extract frames and alternate between two frames when player could move.
Verified by: Zoo successfully compiled the Java files and performed an offscreen rendering test. I reviewed the image-loading and animation code to understand how individual frames were extracted and displayed inside the maze.
Went wrong: The downloaded player image had many animation frames than single character image. This drew the entire image which would not work correctly. Zoo did this by extracting frames and scaling them to fit inside the maze.
Additional Entries
Further entries will cover collectibles, enemy movement, levels, game screens, undo functionality and JUnit testing.

## Entry 4 — Collectibles, Scoring and Exit Door

**Prompt(s):** I asked Zoo Code to add coins, a key and an exit door using the images that I downloaded. Each coin should increase the score by 10, and the player should only be able to complete the level after collecting the key.

**Result:** Accepted. Zoo updated gamelogic so it could store the coin positions where it can use arrays and boolean varaibles. It also added methods so it could check wheter the player collected item or reach the exit. Gamepanel.java it was updated to show image and status bar showing score and key status.


**Verified by:** Zoo compiled the program and performed a temporary BFS test to check whether the collectibles and exit were reachable. It also tested whether the exit remained locked without the key and whether collecting coins increased the score correctly.

**Went wrong:** Adding a status bar required additional space above the maze. Zoo increased the preferred panel height from 600 to 640 pixels so that the maze would not be clipped.

## Entry 6 — Enemy Movement and Lives

**Prompt(s):** I asked Zoo Code to implement two different types of enemies using slime.png and ghost.png. I wanted the slime to patrol a corridor while the ghost attempted to follow the player. I also requested three lives and a game-over condition.

Result: ACCPETED. Zoo addded seperate movement rules for both enemies. The slime reveres direction when it reaches a wall, while the ghost would attempt to move toward a player position. Enemy collisions would remove one life and reset the character to their position without restting or score.

Verified by: Zoo compiled the game and reported testing enemy movement, collisions, animation, life reduction and the game-over condition. Its tests also confirmed that collected coins and score were preserved after a collision.

## Entry 7 — Multiple Levels, Difficulty Balancing and Game Flow

After balancing the enemy difficulty, I asked Zoo code to add a title screen so it could seperate winning and losing screens and a way to restart the game.


Zoo added a boolean called started to control whether the game has begun. It also added a restart() method that resets the score, lives, level, collectibles, player position and enemy positions.

The title screen displays the instructions and existing character images. The player presses ENTER to start and R to restart after winning or losing.

Zoo also reported of passing all 22 verificaiton checks so it could include testing whether movement was blocked on the title screen and to restart correctly reset the game state. It also performed an offscreen rendering tests for the title, gameplay and ending screens.

Zoo reported passing all 22 verification checks, including testing whether movement was blocked on the title screen and whether restarting correctly reset the game state. It also performed offscreen rendering tests for the title, gameplay and ending screens.

## Entry 8 — Undo Feature Using a Stack

**Prompt(s):** I asked Zoo Code to begin implementing my extra feature using a stack. I wanted to store the previous game state before every successful player movement without implementing the actual undo control yet.

**Result:** It accepeted. Zoo created gamestate.java so it could store player position, enemy position, score lives and collect items, it also addded a stack of gamestate object in game logic.

The saveState() method pushes a snapshot onto the stack before a successful movement. Blocked movements do not create a new snapshot.

**Verified by:** Zoo showed this by passing all 11 verification checks. These included that it was checking that succesfful movements added states to the stack, it blocked movement did not add states, and restarting or chang levels cleared at the undo history.


**Potential issue addressed:**  One important part of storing the game state was copying the coinActive array instead of storing a reference to the orginal array. If both objects shared the same array, it would collect coin and could also modify and previosly saved state. Zoo created indepedent copies of the array to prevent this problem

The next step is to implement restoring previous game states using the pop() method and connecting the undo feature to the U key.

**Part 2 — Restoring Previous Game States**

**Prompt(s):** I asked Zoo code to complete the undo feature by implementing an undo() method that gets the recent game state using the pop() method. I also requested that the U key as the undo control and undo counter in the status bar.

**Result**: Accepted. Zoo implemented undo() in GameLogic.java and it updated the GamePanel.java to handle the U key. The method gets the player position, enemy positions, score,, lives and movement counter and the game conditions.

The undo feature also allows the player to recover from a game-over condition if previous states are available. Undo is disabled after winning, and the history is cleared when restarting or changing levels.

**Verified by**: Zoo reported that it passed all 26 behavior checks. These checks showed that undo restores all the collected coins, it removes the points, restore key and recovers lost lives.

**Went wrong / precautions**: Restoring only the playler position would create inconsistencies with the score, and enemy positions. To prevent this the implementation restored the entire relevant game state. The coin array is copied so it could prevent changes to  previous snapshots.
This completed both decomposition steps for my extra feature: storing previous states and restoring previous states using a stack.

JUnit Verification — Initial Tests: I encountered an issue where VS code would not recognize the Junit imports. I downloaded the JUnited standalone JAR file and compiled the Java Files using the classpath option in PowerShell.

I then ran the Junit test suite, so all 7 tests passed with 0 failures in 81 millieconds. These tests verified the initial score, lives, level and key status, coin status, empty undo stack and handling of an empty undo operation.

More tests will be added to verify player movement, wall collisions, restart functionality and restore of previous game states.

**JUnit Verification** — Final Results

I created GameLogicTests.java where it contained 16 Junit tests to verify my game logic. Six of these tests cover my extra feature, undo history, restore player movement, multiple consecutive undo, block movements, restore collected coins and score.
First my 7 sevent tests passed successfully. After adding the remaining 9 tests I found a issue where my Junit reported 0 tests found. I discovered that my compiler was using Java 25 while my runtime was java 28.
 I corrected the Path Configuration in powershell so that the compiler and run time used same java version.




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