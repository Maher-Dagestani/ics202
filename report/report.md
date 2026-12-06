# Escape the Castle

**ICS 202 - Data Structures and Algorithms - Lab Project Report**

**Students:** Maher Dagestani (202560770), Mansour Mansour (second student ID to be filled)

**Section:** (section to be filled)

## 1. Data Structures

The game uses four data structures, each with a separate job. No collection
from `java.util.*` is used; the list, queue and stack are implemented in the
`DS` package.

### 1.1 Graph - the castle map

**What it stores.** A `Graph` object represents one room. Each room stores its
name, the items currently on the floor, and two singly linked lists of
neighbours:

- `openDoors` - rooms that can be entered directly;
- `closedDoors` - `ClosedDoor` records, each holding the neighbour and the item
  that unlocks that door.

`Starter` keeps the list of all rooms in a separate singly linked list and
builds the graph from `castle.txt`. Connections are added in both directions,
so the graph is undirected.

**Which operations use it.** `Starter.start` creates the rooms and edges.
`CurrentRoom.move` checks the current room's `openDoors` list.
`CastleGame.useItem` calls `CurrentRoom.openDoor`, which moves one door from
the closed list to the open list on both sides. `RoomsPanel` reads the two
lists to display the available rooms, locked doors and required keys.

**Why it was chosen over the alternatives.** The castle is a sparse graph: 10
rooms and 9 connections. An adjacency matrix would waste O(R^2) memory and
would still need a separate structure for the locked/open state. A graph with
adjacency lists stores only the edges that exist, supports an arbitrary castle
file with 8-10 rooms, and makes the two-door-state design natural. A tree is
not sufficient because rooms can be reached through several paths.

### 1.2 Singly linked list - items, doors and scores

**What it stores.** `SLL<T>` stores the room items, the player's inventory, the
open and closed door lists inside every room, the global item catalog used to
look up an item's display name, and the leaderboard records. The class
provides `addToHead`, `addToTail`, `delete`, `find`, `get`, and an iterative
merge sort (`sort`).

**Which operations use it.** `Graph.addItem` and `Graph.takeItem` use the room
item list. `Inventory.add` and `Inventory.delete` use the inventory list.
`Graph.addOpenRoom` / `Graph.addClosedRoom` use the door lists.
`Leaderboard.addPlayer` appends a record and sorts the list. `RoomsPanel` uses
the catalog to resolve a key ID to its display name.

**Why it was chosen over the alternatives.** The number of items is not known
in advance and changes during the game. An array would need a fixed capacity
or repeated resizing and would shift elements on deletion. A singly linked
list inserts at the tail in O(1), removes a node with a reference in O(n) for
this version, and grows without reallocation. The O(n) search is acceptable
because the official castle has only five items.

### 1.3 Queue - the mission order

**What it stores.** `Queue<Mission>` stores the missions in the exact order in
which they appear in the castle file. The front of the queue is the active
mission; missions behind it are pending.

**Which operations use it.** `Starter.start` enqueues each `MISSION` line.
`Player.getActiveMission` and `Player.missionIndexOfItem` read the queue by
index, and `MissionsPanel` displays every mission with its status. Mission
completion advances the active index, so the next mission becomes active.

**Why it was chosen over the alternatives.** The missions must be done in a
fixed first-in-first-out order, and only the first unfinished mission is
active. A queue expresses that rule directly. A plain list would also work,
but it would not document the required order as clearly. Enqueue and dequeue
are O(1); reading mission `k` by index is O(k).

### 1.4 Stack - undo history

**What it stores.** `Stack<Action>` stores successful gameplay actions. An
`Action` records its type (move, collect, unlock), the source room, the target
room, the affected item and the mission index before a collection.

**Which operations use it.** `CastleGame.move`, `CastleGame.collect` and
`CastleGame.useItem` push an action after a successful action. `CastleGame.undo`
pops the most recent action and reverses it. `Player.undo` restores the room,
returns a collected item and its mission, or relocks a door and returns the
key.

**Why it was chosen over the alternatives.** Undo must reverse the most recent
action first. That is last-in-first-out, which is exactly a stack. A queue
would undo the oldest action first and would be wrong. `push`, `pop` and
`peek` are O(1).

### 1.5 Game controller

`CastleGame` is the public facade for one game. It owns the player, the castle
data and the leaderboard, and it exposes `move`, `collect`, `useItem`, `undo`,
`showInventory`, `showMissions`, `isWon`, `isLost`, `getScore`, `addScore` and
`displayLeaderboard`. The UI only calls these methods and reads state; it does
not change the game itself. Invalid actions throw `InvalidActionException` with
a player-facing message, while a bad castle file throws
`InvalidCastleFileException`. This keeps the rules in one place and lets the
same game be used from a console test without starting the terminal UI.

## 2. Time Complexity

R = rooms, I = items in the room or inventory, A = actions/missions, P = players.

| Operation | Complexity | Where |
|---|---|---|
| move | O(R + A) | Find the room in the open-door list; check the exit mission index |
| collect | O(I + A) | Find/delete the room item, append to inventory, locate the mission |
| use item | O(I + R) | Find the key in inventory, find/delete the closed door on both sides |
| undo (one action) | O(I + R) | Pop the stack, reverse a move, collection or unlock |
| undo all actions | O(A * (I + R)) | One reversal per recorded action |
| mission update | O(A) | Mission index lookup and queue indexing |
| item lookup | O(I) | Linear search in the room, inventory or catalog |
| leaderboard insert | O(P log P) | Append then merge-sort the list |
| leaderboard display | O(P) | Traverse the sorted list |

Initialization is O(C * (R + I)) in the current implementation: `findRoom` and
`findItem` scan linked lists for every file record, where C is the number of
file records. This is more than fast enough for the required 8-10 rooms.

The loader reads records line by line: a record cannot borrow a field from the
next line, and unexpected extra fields are rejected. Malformed files produce a
line-numbered message such as `error near line 3: a field is missing` instead
of crashing.

## 3. Test Runs

The project includes a console test driver (`Test.java`). Run it with:

```
mvn compile exec:java -Dexec.mainClass=Test
```

The current output is:

```
Successful escape: moves=5, score=5, missions=5/5
Undo collection: mission=0, inventory=empty, torch=back in Kitchen
Invalid wrong item: Item T1 cannot unlock the door to Workshop.
Invalid unlocked door: The door to Workshop is already unlocked.
Undo unlock: door=locked again, K1=back in inventory
Invalid move: Gallery is not connected to Entrance.
Invalid undo: Nothing to undo.
Invalid locked move: The door to Workshop is locked.
Invalid use item: You do not have item K1.
Mission gating: The room is too dark. Current mission: Collect the Torch
Coin escape: moves=2, score=12 (10 coin bonus)
Rank Name Score
1 Coin 12
2 Escape 5
Running out of moves: lost=true, moves=0
All tests passed
```

An interactive run of the complete shortest route ends with:

```
You escaped! Score: 5
```

The test driver covers:

- a successful escape with all five missions completed;
- undo of a collection that completed a mission (the mission becomes active
  again and the Torch returns to the Kitchen);
- undo of an unlock (the door is locked again and K1 returns to the
  inventory);
- invalid movement, an invalid undo, a locked door, a missing item, a wrong
  key, an already-unlocked door and a mission item collected too early;
- collecting the Old coin and escaping with the 10-point bonus;
- running out of moves and losing.

## 4. Contributions

**Maher Dagestani:** graph, rooms, `ClosedDoor`, `CurrentRoom`, `Starter`
loading from `castle.txt`, and the GitHub test workflow.

**Mansour Mansour:** the data-structure classes, inventory, missions, undo,
the terminal UI, `utils.FileHandler` scanning, and refactoring.

Other classes were written jointly. The repository history is available at
https://github.com/Maher-Dagestani/ics202.

## 5. Build and Run

Requirements: JDK 21 and Maven. The terminal UI uses the bundled
`lib/jline-terminal-3.27.1.jar`, which is already referenced by `pom.xml`.

```
mvn compile exec:java -Dexec.mainClass=Main
```

The program asks for a castle file (use `castle.txt`), asks for the player
name, and then starts the game. The leaderboard is stored in
`leaderboard.txt`.

## 6. Optional Extension

The optional Hint action was not implemented. The rest of the required
project is implemented, including the leaderboard, undo, mission gating,
invalid-action messages, winning and losing endings, and the coin bonus.
