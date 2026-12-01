package ui;

import DS.SLL;
import DS.SLLNode;
import Player.Inventory;
import Player.Player;
import objects.Item;
import utils.KEYS;
import utils.Term;

public class InventoryPanel implements Widget{
  private Player player;
  private SLL<Item> inventory;
  private Rect InventoryRect;
  private Window InventoryWin;
  private Color winColor = new Color(Theme.WIN), focusedItemColor = new Color(Theme.FOCUSED);
  private int w, h, idx;
  private boolean focused;

  public InventoryPanel(Term terminal, Player player) {
    this.w = Math.max(40, terminal.getWidth()/5);
    this.h = terminal.getHeight();
    this.idx = 0;
    this.player = player;
    this.InventoryRect = new Rect(0, 0, w, h);
    this.InventoryWin = new Window(this.InventoryRect, winColor);
    this.inventory = player.getInventory().getItems();
    this.focused = false;
    this.winColor.setBrightness(0.6f);
    this.focusedItemColor.setBrightness(0.6f);
  }

  @Override
  public void draw() {
    this.InventoryWin.drawBg();
    this.InventoryWin.refresh();
    SLLNode<Item> node = this.inventory.getHead();

    int i = 0;
    while (node != null) {
      Rect rect = new Rect(this.InventoryRect.x+2, this.InventoryRect.y+2+(i*4), this.w-4, 3);
      Window win = new Window(rect, i==this.idx ? focusedItemColor : winColor);
      String item = node.info.getName();
      win.drawBg();
      win.print(item, (this.w - item.length())/2-2, 1);
      win.refresh();

      node = node.next;
      i++;
    }

  }


  @Override
  public void update(int k) throws Exception {
    KEYS key = KEYS.fromCode(k);
    if (key == null || !this.focused) return;
    switch (key) {
      case KEYS.UP:
        idx = --idx < 0 ? inventory.size()-1 : idx;
        break;
      case KEYS.DOWN:
        idx = ++idx >= inventory.size() ? 0 : idx;
        break;

      default:
        break;
    }
  }
  
  @Override
  public void setFocus(boolean x) { 
    this.focused = x;
    if (focused) {
      this.winColor.setBrightness(1.0f);
      this.focusedItemColor.setBrightness(1.0f);
    } else {
      this.winColor.setBrightness(0.6f);
      this.focusedItemColor.setBrightness(0.6f);
    }
  }
}
