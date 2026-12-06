package ui;

import java.io.IOException;

import DS.SLL;
import game.CastleGame;
import game.InvalidActionException;
import objects.Item;
import utils.KEYS;
import utils.KeyHandler;
import utils.Term;

public class ItemsPanel {
  private Rect ItemsPanelRect;
  private CastleGame game;
  private Term terminal;
  private KeyHandler kh;
  private SLL<Item> items; 
  private Window ItemsPanelWin;
  private Color winColor = new Color(Theme.WIN), focusedItemColor = new Color(Theme.FOCUSED);
  private int w, h, idx;
  private boolean focused;

  public ItemsPanel(Term terminal, KeyHandler kh, CastleGame game) {
    this.items = game.getCurrentRoom().SeeRoom().seeItemsInRoom();
    this.game = game;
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
      int res = update(k);
      if (res == -1)
        running = false;
    }
  }

  public void draw() {
    this.ItemsPanelWin.drawBg();
    this.ItemsPanelWin.refresh();
    if (this.items.size() > 0) {
      int pageMax = Math.max(1, (this.h-4)/4);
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
          Item item = items.get(idx);
          int answer = ask("Collect the " + item.getName() + " (" + item.getId() + ")?");
          if (answer == 1) {
            try {
              game.collect(item.getId());
              return -1;
            } catch (InvalidActionException e) {
              message(e.getMessage());
            }
          }
        }
        break;
      default:
        break;
    }
    return -2;
  }

  /** Show an OK message without changing focus permanently. */
  private void message(String text) {
    Popup popup = new Popup(terminal, kh, text, "OK", new Color(Theme.FOCUSED));
    try {
      setFocus(false);
      draw();
      popup.loop();
      setFocus(true);
      draw();
    } catch (IOException e) {
    }
  }

  /** Ask a yes/no question; returns 1 for yes. */
  private int ask(String text) {
    Popup popup = new Popup(terminal, kh, text, "No", "Yes", new Color(Theme.RED), new Color(Theme.GREEN));
    try {
      setFocus(false);
      draw();
      popup.loop();
      setFocus(true);
      draw();
    } catch (IOException e) {
    }
    return popup.getAnswer();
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
