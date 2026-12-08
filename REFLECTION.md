# Project 5 Reflection — Working Draft

## Initial Game Window and Java Runtime Issue


One problem which i encoutered during the project was my getting Java swing window to run. I used Zoo code to replace the orignal spire example with a basic game window for my adventure game.

The problem was that my compiler was using Java 25 while my runtime was using Java 8. This was an environment configuration issue rather than a problem with the game logic.

After correcting the Java runtime configuration, I was able to run the program and display the initial game window.


This showed me the importance of verifying AI-assistance for code. Although zoo corretly reported that the code compiled, but compiling was not enough to confirm that it worked.

In future projects, I would check both the Java compiler and runtime versions before beginning development. I would also continue testing each feature myself instead of relying only on the AI agent's report.

## Milestone 2 — Player Movement and Sprite Integration
During the second stage of my project I had to focus on turning my maze layout into something that player could work with. To do this I added keyboard movement, wall collision detection and some character sprites. 

One thing which I learned during this stage was how to separate the game logic from the graphic interface. GameLogic.java stores the player positions where it could check whether a movement is allowed. Gamepanel.java handles they keyboard inputs and draws the updated player position. 
Another issue was that it was displaying the downloaded player image. The image was a spire sheet which had multiple frames instead of just one individual character. Zoo code used BufferedImage and getSubimage() to extract particular frames from the image.

The animation switched between 2 frames and when a player could successfully move. If the player attempted to move into a wall, the animation did not change because the positon remains the same.
I also addressed the window sizing issue by using frame.pack() instead of manually setting the JFrame dimensions. This helped the window fit the maze without cutting off part of the playing area.

This stage helped me understand how arrays, event listeners, conditional statements and GUI rendering can work together in a game.
For the next stage, I plan to add collectible items, scoring, enemies, multiple levels and my undo feature.

I will continue reviewing the changes proposed by Zoo Code and testing individual features before moving on to the next task.
This is still a working reflection. The final reflection will focus on one specific development problem in more detail, including the original prompts, relevant code changes, verification and recovery process.

## Milestone 3 — Gameplay Difficulty and Verification

One of the biggest problems I was experiencing during the later stage of my project was difficulty of level 2. Although zoo code reported all three mazes were solvable, I noticed during gameplay I kept losing lives because of slime in a corridor.

I asked zoo code to reduce the movement speed of both enemies while keeping the game more difficult. Zoo added methods so it could determine how often the slime and ghost moved based on the current level.

Reducing the movement was not enough to solve entire proble. Zoo found through verification the original slime placement created a forced collision area. It changed the column from slime from 8 to 13.

After balancing the enemy difficulty, I asleo worked on completing the overall flow by adding a title screen and restart functionability. THis required to keep track whether the player  had starter won or lost a game. I learned that restarting involved more than reseting player position because score lives and coins and enemies level must return to their orignal states.

## Extra Feature — Undo State Storage
For my extra, I decided to use a stack because i wanted to connect with the dynamic data structure unit from CS180. I seperated the undo feature into two parts: storing the previous game states and restoring those states.

One important concept during the implementation was the diffence between copying an array and copying the reference. The saved game states need copies of the coin array so that it changes in the current game and do not affect previous states.

This helped me understand how stacks can be used for practical applications such as undo systems and storing previous actions.

After adding the storage of previous game states, I completed the undo feature so it could restore the most recent state where it would use pop() method.
I learned that an undo feature requires restoring more than just the player's position. The score, lives, enemies and collected items also need to be restored so that the game remains consistent.

I learned that an undo feature would require restoring more than just the player position. I would require the score, lives, enemies, collected items also to be restored so that  the game remains consistent.

Zoo reported passing 26 verification checks, including restoring collected coins, recovering lost lives and making surely to safely handle an empty stack.
This feature helped me apply the LIFO principle that I learned during the dynamic data structures unit in CS180 to an actual game.

## Final JUnit Testing
During the final testing stage, I ran 16 JUnit tests to verify the game logic and my undo feature.
I encountered the Java runtime configuration issue again because opening a new PowerShell window restored the previous PATH configuration. Even though the code compiled successfully, JUnit could not discover the tests.
I found that Java runtime configuration issue again because it opened a new powershell window which restored the previous path config. Even though the code compiled successfully, Junit could not discover the tests. 

After correcting the Java runtime version, all of my 16 tests passed with 0 fails. This made me reinforce the importance of checking development environment before assuming that there is error caused by the program itself. It showed me how permanent unit tests can help verify existing features and continue working after new function is added.




