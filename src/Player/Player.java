package Player;

import DS.Graph;
import DS.Queue;
import DS.Stack;
import objects.CurrentRoom;
import objects.Item;

public class Player {
  private CurrentRoom currentRoom;
  private int moves;
  private String name;
  private Inventory inventory;
  private Queue<Mission> missions;

  public Player(String name, CurrentRoom currentRoom, Queue<Mission> missions, int moves) {
    this.name = name;
    this.currentRoom = currentRoom;
    this.missions = missions;
    this.moves = moves;
    this.inventory = new Inventory();
  }
  
  public CurrentRoom getCurrentRoom() { return currentRoom; }
  public Inventory getInventory() { return inventory; }
  public Queue<Mission> getMissions() { return missions; }
  public void collectItem(Item item) { inventory.add(item); }
  public int getMoves() { return moves; }
  public void decreaseMoves() { moves--; }

}
