package ui;

import Player.Inventory;
import game.CastleGame;
import utils.KEYS;
import utils.Term;

public class InventoryPanel implements Widget{
  private Inventory inventory;
  private Rect InventoryRect;
  private Window InventoryWin;
  private Color winColor = new Color(Theme.WIN), focusedItemColor = new Color(Theme.FOCUSED);
  private int w, h, idx;
  private boolean focused;

  public InventoryPanel(Term terminal, CastleGame game) {
    this.w = terminal.getWidth()*3/10;
    this.h = terminal.getHeight()-1;
    this.idx = 0;
    this.InventoryRect = new Rect(0, 0, w, h);
    this.InventoryWin = new Window(this.InventoryRect, winColor);
    this.inventory = game.getInventory();
    this.focused = false;
    this.winColor.setBrightness(0.6f);
    this.focusedItemColor.setBrightness(0.6f);
  }

  @Override
  public void draw() {
    if (this.inventory.getSize() == 0)
      this.idx = 0;
    else if (this.idx >= this.inventory.getSize())
      this.idx = this.inventory.getSize() - 1;
    this.InventoryWin.drawBg();
    this.InventoryWin.refresh();
    if (this.inventory.getSize() > 0) {
      int pageMax = Math.max(1, (this.h-4)/4);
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
    if (inventory.getSize() == 0) {
      idx = 0;
      return;
    }
    if (idx >= inventory.getSize())
      idx = 0;
    switch (key) {
      case KEYS.UP:
        idx = --idx < 0 ? inventory.getSize()-1 : idx;
        break;
      case KEYS.DOWN:
        idx = ++idx >= inventory.getSize() ? 0 : idx;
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
