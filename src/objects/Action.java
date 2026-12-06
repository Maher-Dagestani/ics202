package objects;

import DS.Graph;

/**
 * One successful gameplay action, kept on the undo stack.
 *
 * The record stores everything needed to reverse the action: the room it
 * happened in, the other side of the door (for moves and unlocks), the item
 * and the mission state before a collection.
 */
public class Action {
  public enum TYPE {
    MOVE, COLLECT, UNLOCK
  }

  private final TYPE type;
  private final Graph sourceRoom;
  private final Graph targetRoom;
  private final Item item;
  private final int previousMissionIndex;
  private final boolean completedMission;

  private Action(TYPE type, Graph sourceRoom, Graph targetRoom, Item item,
                 int previousMissionIndex, boolean completedMission) {
    this.type = type;
    this.sourceRoom = sourceRoom;
    this.targetRoom = targetRoom;
    this.item = item;
    this.previousMissionIndex = previousMissionIndex;
    this.completedMission = completedMission;
  }

  /** A move from one room to another. */
  public static Action move(Graph from, Graph to) {
    return new Action(TYPE.MOVE, from, to, null, 0, false);
  }

  /** Unlocking the door between two rooms with a key. */
  public static Action unlock(Graph from, Graph to, Item key) {
    return new Action(TYPE.UNLOCK, from, to, key, 0, false);
  }

  /** Collecting an item; remember whether it completed the active mission. */
  public static Action collect(Graph room, Item item, int previousMissionIndex, boolean completedMission) {
    return new Action(TYPE.COLLECT, room, null, item, previousMissionIndex, completedMission);
  }

  public TYPE getType() { return type; }
  public Graph getSourceRoom() { return sourceRoom; }
  public Graph getTargetRoom() { return targetRoom; }
  public Item getItem() { return item; }
  public int getPreviousMissionIndex() { return previousMissionIndex; }
  public boolean completedMission() { return completedMission; }

  @Override
  public String toString() {
    switch (type) {
      case MOVE:
        return "move back to " + sourceRoom;
      case COLLECT:
        return "put the " + item.getName() + " back in " + sourceRoom;
      case UNLOCK:
        return "lock the door to " + targetRoom;
      default:
        return "";
    }
  }
}
