package ui;

import java.io.IOException;

import DS.SLL;
import DS.SLLNode;
import Player.Inventory;
import Player.Mission;
import Player.Player;
import objects.Action;
import objects.CurrentRoom;
import objects.Item;
import utils.KEYS;
import utils.KeyHandler;
import utils.Term;

public class ItemsPanel {
  private Rect ItemsPanelRect;
  private CurrentRoom currentRoom;
  private Player player;
  private Term terminal;
  private KeyHandler kh;
  private SLL<Item> items; 
  private Window ItemsPanelWin;
  private Color winColor = new Color(Theme.WIN), focusedItemColor = new Color(Theme.FOCUSED);
  private int w, h, idx;
  private boolean focused;

  public ItemsPanel(Term terminal, KeyHandler kh, Player player, CurrentRoom currentRoom) {
    this.items = currentRoom.SeeRoom().seeItemsInRoom();
    this.currentRoom = currentRoom;
    this.player = player;
    this.kh = kh;
    this.terminal = terminal;
    this.w = terminal.getWidth()*3/10;
    this.h = terminal.getHeight()-10;
    this.idx = 0;
    this.ItemsPanelRect = new Rect((terminal.getWidth()-w)/2, 5, w, h);
    this.ItemsPanelWin = new Window(this.ItemsPanelRect, winColor);
    this.focused = true;
  }

  public void loop() throws IOException {
    boolean running = true;
    int k = -1;
    while (running) {
      draw();

      k = kh.getKey();
      KEYS key = KEYS.fromCode(k);

      int res = update(k);
      if (res == -1)
        running = false;
    }
  }

  public void draw() {
    this.ItemsPanelWin.drawBg();
    this.ItemsPanelWin.refresh();
    if (this.items.size() > 0) {
      int pageMax = (this.h-4)/4;
      int currentPage = idx/ pageMax;
      int pageAmount = (this.items.getSize()-1)/pageMax;
      int itemsSt = currentPage*pageMax;
      int itemsEnd = Math.min(itemsSt+pageMax, this.items.getSize());
      int y = 0;
      for (int i=itemsSt; i<itemsEnd; i++) {
        Rect rect = new Rect(this.ItemsPanelRect.x+2, this.ItemsPanelRect.y+2+(y*4), this.w-4, 3);
        Window win = new Window(rect, i==this.idx && focused ? focusedItemColor : winColor);
        String item = this.items.get(i).getName();
        win.drawBg();
        win.print(item, (this.w - item.length())/2-2, 1);
        win.refresh();
        ItemsPanelWin.print(String.valueOf(currentPage+1)+"/"+String.valueOf(pageAmount+1), (this.w-3)/2, this.h-2);
        ItemsPanelWin.refresh();
        y++;
      }
    } else {
      ItemsPanelWin.print("No Items in this room.", (this.w-23)/2, this.h/2-1);
      ItemsPanelWin.refresh();
    }

  }


  public int update(int k) {
    KEYS key = KEYS.fromCode(k);
    if (key == null || !this.focused) return -2;
    switch (key) {
      case KEYS.UP:
        idx = --idx < 0 ? items.getSize()-1 : idx;
        break;
      case KEYS.DOWN:
        idx = ++idx >= items.getSize() ? 0 : idx;
        break;
      case KEYS.ESC:
        return -1;
      case KEYS.ENTER:
        if (items.size() > 0) {
          Mission mission = player.getMissions().getFront().data;
          if (mission.getItem().getId().equals(items.get(idx).getId()) || !player.MissionsHas(items.get(idx))) {
            Popup popup = new Popup(terminal, kh, "Are you sure to collect ("+items.get(idx).getName()+") ?", "No", "Yes", new Color(Theme.RED), new Color(Theme.GREEN));
            try {
              setFocus(false);
              draw();
              popup.loop();
              setFocus(true);
              draw();
              if (popup.getAnswer() == 1) {
                player.addAction(new Action(Action.TYPE.COLLECT, currentRoom, items.get(idx)));
                player.collectItem(items.get(idx));
                if (player.MissionsHas(items.get(idx))) {
                  player.getMissions().dequeue();
                }
                currentRoom.SeeRoom().takeItem(items.get(idx));
                return -1;
              }
            } catch (IOException e) {
            }
          } else {
            Popup popup = new Popup(terminal, kh, "To collect ("+items.get(idx).getName()+") you have to "+mission, "OK", new Color(Theme.FOCUSED));
            try {
              setFocus(false);
              draw();
              popup.loop();
              setFocus(true);
              draw();
              if (popup.getAnswer() == 1) {
                player.collectItem(items.get(idx));
                currentRoom.SeeRoom().takeItem(items.get(idx));
                // items.delete(idx);
                return -1;
              }
            } catch (IOException e) {
            }
          }
        }
        break;
      default:
        break;
    }
    return -2;
  }
  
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
