package objects;

public class Action {
  public enum TYPE {
    MOVE, COLLECT, UNLOCK
  };

  private TYPE type;
  private Item item;
  private CurrentRoom currentRoom;

  public Action(TYPE type, CurrentRoom currentRoom) {
    this.type = type;
    this.currentRoom = currentRoom;
  }

  public Action(TYPE type, CurrentRoom currentRoom, Item item) {
    this.type = type;
    this.currentRoom = currentRoom;
    this.item = item;
  }

  public TYPE getType() { return type; }
  public Item getItem() { return item; }
  public CurrentRoom getCurrentRoom() { return currentRoom; }

  @Override
  public String toString() {
    switch (type) {
      case TYPE.MOVE:
        return "Move back to "+this.currentRoom.SeeRoom().toString();
      case TYPE.COLLECT:
        return "Drop the "+this.item.getName();
      case TYPE.UNLOCK:
        return "Lock the Room "+this.currentRoom.SeeRoom().toString();
      default:
        return "";
    }
  }
}
