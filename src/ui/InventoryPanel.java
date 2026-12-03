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
  private Inventory inventory;
  private Rect InventoryRect;
  private Window InventoryWin;
  private Color winColor = new Color(Theme.WIN), focusedItemColor = new Color(Theme.FOCUSED);
  private int w, h, idx;
  private boolean focused;

  public InventoryPanel(Term terminal, Player player) {
    this.w = terminal.getWidth()*3/10;
    this.h = terminal.getHeight();
    this.idx = 0;
    this.player = player;
    this.InventoryRect = new Rect(0, 0, w, h);
    this.InventoryWin = new Window(this.InventoryRect, winColor);
    this.inventory = player.getInventory();
    this.focused = false;
    this.winColor.setBrightness(0.6f);
    this.focusedItemColor.setBrightness(0.6f);
  }

  @Override
  public void draw() {
    this.InventoryWin.drawBg();
    this.InventoryWin.refresh();
    if (this.inventory.getSize() > 0) {
      SLLNode<Item> node = this.inventory.getItems().getHead();
      int pageMax = (this.h-4)/4;
      int currentPage = idx/ pageMax;
      int pageAmount = (this.inventory.getSize()-1)/pageMax;
      int itemsSt = currentPage*pageMax;
      int itemsEnd = Math.min(itemsSt+pageMax, this.inventory.getSize());
      int y = 0;
      for (int i=itemsSt; i<itemsEnd; i++) {
        Rect rect = new Rect(this.InventoryRect.x+2, this.InventoryRect.y+2+(y*4), this.w-4, 3);
        Window win = new Window(rect, i==this.idx && focused ? focusedItemColor : winColor);
        String item = this.inventory.getItems().get(i).getName();
        win.drawBg();
        win.print(item, (this.w - item.length())/2-2, 1);
        win.refresh();
        InventoryWin.print(String.valueOf(currentPage+1)+"/"+String.valueOf(pageAmount+1), (this.w-3)/2, this.h-2);
        InventoryWin.refresh();
        y++;
      }
    } else {
      InventoryWin.print("Inventory is empty", (this.w-18)/2, this.h/2-2);
      InventoryWin.print("Explore to collect items!", (this.w-24)/2, this.h/2-1);
      InventoryWin.refresh();
    }

  }


  @Override
  public void update(int k) throws Exception {
    KEYS key = KEYS.fromCode(k);
    if (key == null || !this.focused) return;
    switch (key) {
      case KEYS.UP:
        idx = --idx < 0 ? inventory.getSize()-1 : idx;
        break;
      case KEYS.DOWN:
        idx = ++idx >= inventory.getSize() ? 0 : idx;
        break;
      case KEYS.ENTER:
        player.getInventory().add(new Item(String.valueOf(player.getInventory().getSize()), "Item #"+String.valueOf(player.getInventory().getSize())));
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
