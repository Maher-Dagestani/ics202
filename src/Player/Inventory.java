package Player;

import DS.SLL;
import DS.SLLNode;
import objects.Item;

public class Inventory {
  private SLL<Item> items;
  private int size;

  public Inventory() {
    this.items = new SLL<>();
  }

  public void add(Item item) {
    items.addToTail(item);
    size++;
  }

  public boolean delete(Item item) {
    if (items.delete(item)) {
      size--;
      return true;
    }
    return false;
  }

  public int getSize() { return size; }

  public SLL<Item> getItems() { return items; }
  public boolean has(Item item) {
    SLLNode<Item> node = items.getHead();
    while (node != null) {
      if (node.info.isEqual(item)) 
        return true;
      node = node.next;
    }
    return false;
  }

  @Override
  public String toString() {
    StringBuilder sb = new StringBuilder();
    SLLNode<Item> node = items.getHead();
    while (node != null) {
      sb.append(node.info.getName() + ", " + node.info.getId() + "\n");
      node = node.next;
    }

    return sb.toString();
  }

}
