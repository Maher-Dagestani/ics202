package Player;

import DS.Graph;
import DS.QNode;
import DS.Queue;
import DS.Stack;
import objects.Action;
import objects.CurrentRoom;
import objects.Item;

public class Player {
  private CurrentRoom currentRoom;
  private int moves;
  private String name;
  private Inventory inventory;
  private Queue<Mission> missions;
  private Queue<Mission> static_missions;
  private Stack<Action> actions;
  private Graph exit;

  public Player(String name, CurrentRoom currentRoom, Queue<Mission> missions, int moves, Graph exit) {
    this.name = name;
    this.currentRoom = currentRoom;
    this.missions = missions;
    this.static_missions = missions.copy();
    this.moves = moves;
    this.inventory = new Inventory();
    this.exit = exit;
    this.actions = new Stack<>();
  }
  
  public CurrentRoom getCurrentRoom() { return this.currentRoom; }
  public Inventory getInventory() { return this.inventory; }
  public Queue<Mission> getMissions() { return this.missions; }
  public void collectItem(Item item) { this.inventory.add(item); this.decreaseMoves(); }
  public String getName() { return this.name; }
  public int getMoves() { return this.moves; }
  public void decreaseMoves() { this.moves--; }
  public Graph getExit() { return this.exit; }
  public Stack<Action> getActions() { return this.actions; }
  private void undoMission() { missions.addToHead(static_missions.get(static_missions.getSize()-missions.getSize()-1)); }
  public boolean MissionsHas(Item item) {
    if (item == null || item.getId() == null) return false;

    QNode<Mission> q = this.missions.getFront();
    while (q != null) {
      if (q.data != null && item.getId().equals(q.data.getId()))
        return true;
      q = q.next;
    }
    return false;
  }
  public void addAction(Action action) {
    this.actions.push(action);
  }
  public boolean undo() {
    if (actions.isEmpty()) return false;
    Action action = actions.peek();
    if (action.getType().equals(Action.TYPE.MOVE)) {
      currentRoom.move(action.getCurrentRoom().SeeRoom());
      decreaseMoves();
    } else if (action.getType().equals(Action.TYPE.COLLECT)) {
      undoMission();
      action.getCurrentRoom().addItemToRoom(action.getItem());
      this.inventory.delete(action.getItem());
    } else if (action.getType().equals(Action.TYPE.UNLOCK)) {
      undoMission();
      action.getCurrentRoom().lockDoor(action.getCurrentRoom().SeeRoom(), action.getItem());
      this.inventory.add(action.getItem());
    }
    return true;
  }

}
