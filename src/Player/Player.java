package Player;

import DS.Graph;
import DS.QNode;
import DS.Queue;
import DS.SLLNode;
import DS.Stack;
import objects.Action;
import objects.CurrentRoom;
import objects.Item;

/**
 * The player's state during one game.
 *
 * Missions are kept in their file order; only the mission at
 * {@code activeMission} may be worked on, earlier ones are completed and
 * later ones are pending. That index is the single source of truth for
 * mission progress and is restored by undo.
 */
public class Player {
  private final CurrentRoom currentRoom;
  private final int startingMoves;
  private int moves;
  private final String name;
  private final Inventory inventory;
  private final Queue<Mission> missions;
  private int activeMission;
  private final Stack<Action> actions;
  private final Graph exit;

  public Player(String name, CurrentRoom currentRoom, Queue<Mission> missions, int moves, Graph exit) {
    this.name = name;
    this.currentRoom = currentRoom;
    this.missions = missions;
    this.moves = moves;
    this.startingMoves = moves;
    this.inventory = new Inventory();
    this.exit = exit;
    this.actions = new Stack<>();
    this.activeMission = 0;
  }

  public CurrentRoom getCurrentRoom() { return this.currentRoom; }
  public Inventory getInventory() { return this.inventory; }
  public Queue<Mission> getMissions() { return this.missions; }
  public void collectItem(Item item) { this.inventory.add(item); this.decreaseMoves(); }
  public String getName() { return this.name; }
  public int getMoves() { return this.moves; }
  public int getStartingMoves() { return this.startingMoves; }
  public int getActionsUsed() { return this.startingMoves - this.moves; }
  public void decreaseMoves() { this.moves--; }
  public Graph getExit() { return this.exit; }
  public Stack<Action> getActions() { return this.actions; }

  public int getActiveMissionIndex() { return this.activeMission; }

  public Mission getActiveMission() {
    if (activeMission < 0 || activeMission >= missions.getSize())
      return null;
    QNode<Mission> node = missions.getFront();
    int index = 0;
    while (node != null) {
      if (index == activeMission)
        return node.data;
      node = node.next;
      index++;
    }
    return null;
  }

  /** Index of the COLLECT mission whose target is this item, or -1. */
  public int missionIndexOfItem(String itemId) {
    if (itemId == null)
      return -1;
    QNode<Mission> node = missions.getFront();
    int index = 0;
    while (node != null) {
      Mission mission = node.data;
      if (mission != null && mission.getType() == Mission.TYPE.COLLECT
          && itemId.equals(mission.getId()))
        return index;
      node = node.next;
      index++;
    }
    return -1;
  }

  public String getMissionStatus(int index) {
    if (index < activeMission) return "completed";
    if (index == activeMission) return "active";
    return "pending";
  }

  public int getMissionsCompleted() {
    return Math.min(activeMission, missions.getSize());
  }

  /** A short description of the mission the player must do now. */
  public String getCurrentMissionText() {
    Mission mission = getActiveMission();
    if (mission == null)
      return "none";
    if (mission.getType() == Mission.TYPE.COLLECT)
      return "Collect the " + mission.getItem().getName();
    return "Reach the " + mission.getId();
  }

  public void completeActiveMission() {
    if (activeMission < missions.getSize())
      activeMission++;
  }

  /**
   * Entering the exit is allowed once every mission before the REACH exit
   * mission is completed (or every mission, if the file has no REACH exit).
   */
  public boolean isExitAllowed() {
    int reach = reachMissionIndex(exit);
    if (reach == -1)
      return activeMission >= missions.getSize();
    return activeMission == reach;
  }

  private int reachMissionIndex(Graph room) {
    if (room == null)
      return -1;
    QNode<Mission> node = missions.getFront();
    int index = 0;
    while (node != null) {
      Mission mission = node.data;
      if (mission != null && mission.getType() == Mission.TYPE.REACH
          && room.toString().equals(mission.getId()))
        return index;
      node = node.next;
      index++;
    }
    return -1;
  }

  /** Score = moves left, plus 10 points for every coin carried. */
  public int getScore() {
    return Math.max(0, moves) + 10 * countCoins();
  }

  private int countCoins() {
    int coins = 0;
    SLLNode<Item> node = inventory.getItems().getHead();
    while (node != null) {
      if (node.info.getName().toLowerCase().contains("coin"))
        coins++;
      node = node.next;
    }
    return coins;
  }

  public void addAction(Action action) {
    this.actions.push(action);
  }

  /**
   * Reverse the most recent successful action and charge one move for the
   * undo. Undo itself is never pushed onto the stack.
   *
   * @return false when there is nothing to undo (nothing changes).
   */
  public boolean undo() {
    if (actions.isEmpty())
      return false;

    Action action = actions.pop();
    switch (action.getType()) {
      case MOVE:
        currentRoom.move(action.getSourceRoom());
        decreaseMoves();
        break;
      case COLLECT:
        action.getSourceRoom().addItem(action.getItem());
        inventory.delete(action.getItem());
        activeMission = action.getPreviousMissionIndex();
        decreaseMoves();
        break;
      case UNLOCK:
        action.getSourceRoom().closeDoor(action.getTargetRoom(), action.getItem());
        inventory.add(action.getItem());
        decreaseMoves();
        break;
      default:
        break;
    }
    return true;
  }
}
