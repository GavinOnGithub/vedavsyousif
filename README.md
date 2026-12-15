# Veda vs Yousif

A small turn-based strategy game template written in Java Swing. It uses no
external libraries and can be opened as a regular Java project in jGrasp.

## Run in jGrasp

1. Open `VedaVsYousif.java`.
2. Compile and run the file.
3. Choose Veda (blue) or Yousif (red).

Each side has a 25-health leader behind six 10-health players: Corbet, Aaron,
Gavin, Hakon, Colin, and Milo. Move a unit one square at a time by selecting it
and clicking an empty neighboring square. Click an adjacent opponent to attack.
Select Veda or Yousif to show that leader's special-move button; select Makani
to show his challenge button. Defeat the opposing leader or all six team
players to win. The computer controls the other side.

On Yousif's turn, use **Yousif: Ram** and select a square up to two tiles away
in a straight line. Yousif moves forward and deals 5 damage if he rams an
opponent.

On Veda's turn, use **Charge Makani** twice; each charge uses a turn. Makani
appears beside Veda with 10 health and stays for three Veda turns. Use
**Challenge Yousif** once while Makani is on the board: Yousif is forced to move
two squares closer to Makani, or takes 5 damage if blocked.
