Ics202 project

Students: maher dagestani – mansour mansour

Ids: 202560770 - 

Section:



data structure: what it stores, which operations use it, and why it was chosen

over the alternatives.

1-graph:

 What it stores

 - The graph stores the rooms, though we did not use vanila graphs we modified it slightly so other graph rooms are stored in 2 seperate linkd lists one for open doors and another for closed doors

 Which operations use it:

 - The Starter.java uses it, so it creates the map from the castle.txt file

–	The move player use it to change current room, alongside seeOpenRooms and seeClosedRooms 

 why it was chosen over the alternatives:

  No other data structure from the ones we stuided fit this need except for graphs, since the rooms are connected in a random way



2- linkdlist:

  What it stores:

   Items in rooms, doors in graphs, items in inventory



 Which operations use it:

   It is used by the addItem, takeItem, addOpenRoom, addClosedRoom, seeItemsInRoom, seeOpenRooms, seeClosedRooms, Inventory.add, Inventory.delete, and Leaderboard.addPlayer

 Why it was chosen over the alternatives:

   Whie we could get faster acsess by using array, we picked linkd list because the size of the items is unknows and in that a linkd list is superiur



 3- queue:

  What it stores:

  Messions



   Which operations use it: Starter.start enqueues messions, mission completion dequeues them, and FileHandler stores tokens





 Why it was chosen over the alternatives:

  For messions, we wanted an structure that offers first in first out, since the first messions should be done FIRST, and therefore a queue is the best fit



// todo, countiue this part

 4- stack

  What it stores:

  UNDO



   Which operations use it: undo move, undo item pick, and undo unlocking doors



   Why it was chosen over the alternatives:

   For undo we wanted an structure that offers last in first out, lets say user does A then B then C, when we want to undo we only undo C, which is the last entered, and a stack is the best fit that offers this







The time complexity of each main operation (move, collect, use item, undo, mission

update, item lookup, leaderboard insert and display) as a function of the number of

rooms (R), items (I), actions (A), or players (P):

move: O(R), CurrentRoom.move checks the open doors with SLL.find.

collect: O(I), Graph.takeItem finds and deletes the item in the room, then Inventory.add appends it in O(1).

use item: O(I² + R²), opening a locked door scans the inventory with SLL.get inside a loop and removes the closed door by scanning the other room.

undo: O(R + I) for one undo, Stack.pop is O(1) and reversing a move, a collection, or a door unlock uses move, Inventory.delete, or lockDoor; undoing all actions is O(A × (R + I)).

mission update: O(1) to dequeue the next mission, plus O(I) when checking a COLLECT mission against the inventory.

item lookup: O(I) in a room or inventory with SLL.find, and O(I²) when checking a key in ClosedDoor.openDoor.

leaderboard insert: O(P log P), Leaderboard.addPlayer looks for the player in O(P) and then sorts the list in O(P log P).

leaderboard display: O(P), the sorted SLL is printed from head to tail.



//TODO: post screenshots of output Test runs (screenshots or console output) for: a successful escape, each kind of invalid

action, undo (including undoing a collection that completed a mission), and running out

of moves.



The contributions of each member:

To check the exact contribution for each player pls check the repo history: https://github.com/Maher-Dagestani/ics202

/TODO: add contribution/commints image [by human]

Maher:

Created: graph, rooms, closedDoors, Starter to initialize from the castle.txt file, currentRoom

Test using github workflow :)

Mansour:

The data structure classes, build inventory, messions, undo, and the ui, the text scanner class utils.FileHandler , and refactor



Other classes are made by shared effort, and for more in detailed analizis pls check out the repo





