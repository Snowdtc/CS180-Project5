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


