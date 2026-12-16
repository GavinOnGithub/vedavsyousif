# Veda vs Yousif

A small turn-based strategy game template written in Java Swing. It uses no
external libraries and can be opened as a regular Java project in jGrasp.

## Run in jGrasp

1. Open `VedaVsYousif.java`.
2. Compile and run the file.
3. Choose **Play against the computer** or **Play with another person (no AI)**.
4. Choose Veda (blue) or Yousif (red).

In two-player mode, pass the keyboard/mouse to the other player after each
turn. The player who selected a side takes the first turn; both players control
their own team, and the computer does not take any turns.

Each side has a 25-health leader and six unique players:

- **Veda:** Corbett, Alejandro, Gavin D, An, Aaron, Milo.
- **Yousif:** Toren, Gavin A, Colin, Hakan, Lucas, Rowan.

Each pair starts directly opposite each other: Corbett/Toren and Milo/Rowan
occupy the outer columns; Alejandro/Gavin A and Aaron/Lucas occupy the next
inner columns; Gavin D/Colin and An/Hakan occupy the two center columns.
Corbett and Milo have 7 HP; all other team members have 10 HP. Click any
character to see their current health and specific attack in the sidebar.
Select one of your units, then click a legal tile to move or an adjacent
opponent to attack.

Corbett, Milo, Toren, and Rowan can shoot an enemy up to 3 tiles away in a
straight or diagonal line for 2 damage. Enemy units block the shot; teammates
do not. Alejandro, Aaron, Gavin A, and Lucas can jump to any empty tile 2
spaces away, then attack one enemy next to the landing tile for 3 damage, or
choose **Jump without attack** to use the jump as a move only. Gavin D, An,
Colin, and Hakan can move up to 2 tiles in a clear straight or diagonal line.
Their **Move then diagonal strike** ability lets you choose a destination tile,
then a diagonally adjacent enemy to hit for 3 damage. These units cannot move
through occupied squares.

Select Veda and use **Call a teammate** to move an ally to an empty tile next to
him. Veda can summon Makani once every five Veda turns; Makani stays for three
Veda turns. Each summon can challenge Yousif once: Yousif moves two tiles
toward Makani or takes 5 damage if blocked. Makani can also strike any enemy
anywhere on the board for 1 damage.

Select Yousif and use **Summon Clementine** to choose any empty tile on the
board. She is stationary, stays for three Yousif turns, and at the end of each
turn heals the adjacent Yousif teammate with the lowest current HP by 1. Yousif
can summon her once every five turns. Select Clementine and use **Sacrifice for
Veda's mark** to remove her and make Veda take double damage for two turns; a
red target appears on Veda while the mark is active. His ram moves up to two
tiles in a straight line and deals 5 damage on contact. Defeat the opposing
leader or all six team players to win. In computer mode, the AI prioritizes
high-value and finishing attacks, avoids threatened movement tiles, and uses
the special attacks strategically.

If you start an ability but cannot find a valid target, use **Cancel action** to
return to normal movement and character selection. Possible movement tiles are
highlighted for the character you inspect, including enemy units.

The computer uses Veda's call ability only once per game and only on a teammate
far from Veda, preventing it from repeatedly pulling the same unit out of
position.
