package Player;

import objects.Item;

public class Mission {
  public enum TYPE {
    COLLECT, REACH
  }

  private TYPE type;
  private String id;
  private Item item;

  public Mission(TYPE type, String id) {
    this(type, id, null);
  }
  
  public Mission(TYPE type, String id, Item item) {
    this.type = type;
    this.id = id;
    this.item = item;
  }

  public String getId() { return this.id; }
  public TYPE getType() { return this.type; }
  public Item getItem() { return this.item; }

  public boolean isEqual(Mission other) { return other != null && this.type == other.type && this.id.equals(other.getId()); }
  
  @Override 
  public String toString() {
    if (this.type.equals(TYPE.COLLECT)) {
      return "Collect the " + item.getName() + " ("+item.getId()+").";
    }
    return "Reach the "+ this.id + ".";
  }

}
