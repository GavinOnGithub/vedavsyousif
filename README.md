# Veda vs Yousif

A small turn-based strategy game template written in Java Swing. It uses no
external libraries and can be opened as a regular Java project in jGrasp.

## Run in jGrasp

1. Open `VedaVsYousif.java`.
2. Compile and run the file.
3. Choose Veda (blue) or Yousif (red).

Each side has a 25-health leader behind six players: Corbet and Milo have 7 HP;
Aaron, Gavin, Hakon, and Colin have 10 HP. Click any character to see their
current health and specific attack in the sidebar. Select one of your units, then click
an empty neighboring square to move or an adjacent opponent to attack.

Corbet and Milo can shoot an unobstructed enemy up to 3 tiles away for 2 damage.
Aaron and Colin can jump over an occupied tile to an empty tile 2 spaces away,
then attack one enemy next to the landing tile for 3 damage. Gavin and Hakon
can move diagonally and deal 3 damage with their attacks.

Select Veda and use **Call a teammate** to move an ally to an empty tile next to
him. Veda can also charge twice to summon Makani for three Veda turns. Select
Yousif and use **Heal a teammate** to restore up to 3 HP, at the cost of 2 HP to
Yousif; his ram ability remains available too. Yousif's ram moves up to two
tiles in a straight line and deals 5 damage on contact. Select Makani to use his
one-time challenge: Yousif moves two tiles toward him or takes 5 damage if
blocked. Defeat the opposing leader or all six team players to win. The computer
controls the other side and uses the new attacks.

If you start an ability but cannot find a valid target, use **Cancel action** to
return to normal movement and character selection.

On Yousif's turn, use **Yousif: Ram** and select a square up to two tiles away
in a straight line. Yousif moves forward and deals 5 damage if he rams an
opponent.

On Veda's turn, use **Charge Makani** twice; each charge uses a turn. Makani
appears beside Veda with 10 health and stays for three Veda turns. Use
**Challenge Yousif** once while Makani is on the board: Yousif is forced to move
two squares closer to Makani, or takes 5 damage if blocked.
