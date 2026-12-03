package ui;

import utils.KeyHandler;
import utils.Term;
import utils.KEYS;
import DS.SLL;
import DS.SLLNode;
import Player.Player;
import objects.CurrentRoom;
import objects.Item;

public class UI {
  private Term terminal;
  private KeyHandler kh;
  private InventoryPanel inventoryPanel;
  private Color winColor;
  private int w, h;
  private Widget[] widgets;
  private int winIdx;
  private SLL<Item> items;

  public UI() throws Exception {
    this.terminal = new Term();
    this.winIdx = 0;
    this.terminal.enterAlt();
    this.kh = new KeyHandler(terminal.getReader());
    this.terminal.setCursorVisiblity(false);
    this.terminal.setCursor(5);
    this.w = terminal.getWidth();
    this.h = terminal.getHeight();
    this.winColor = new Color("#d4d4d4", "#1e1e1e");
    this.widgets = new Widget[4];
  }
  public void loop(Player player, CurrentRoom currentRoom, SLL<Item> items) throws Exception {
    this.items = items;

    Rect rect = new Rect(0, 0, w, h);
    Window win = new Window(rect , winColor);

    this.widgets[0] = new InventoryPanel(this.terminal, player);
    this.widgets[1] = new RoomsPanel(this.terminal, this.kh, player, currentRoom);
    this.widgets[2] = new RoomInfo(this.terminal, player, currentRoom);
    this.widgets[3] = new MissionsPanel(this.terminal, player, items);
    Popup popup = new Popup(terminal, kh, "Are you sure you want to quit?", "Cancel", "Yes", Theme.FOCUSED, Theme.RED);
    int k = -1;
    win.drawBg();
    win.refresh();
    boolean running = true;
    this.drawAll();
    int oldWinIdx = winIdx;
    while (running) {
      Widget currentWidget = this.widgets[winIdx];
      // Widget currentWidget = this.widgets[0];
      setFocus(winIdx);
      if (oldWinIdx != winIdx)
        drawAll();
      else
        currentWidget.draw();
      // win.print(String.valueOf(winIdx), 0, 0);
      // win.refresh();

      k = kh.getKey();
      KEYS key = KEYS.fromCode(k);
      if (key == KEYS.TAB) {
        oldWinIdx = winIdx;
        winIdx = winIdx == 0 ? 1 : 0;
      } if (key == KEYS.CTRL_Q) {
        setFocus(-1);
        currentWidget.draw();
        popup.loop();
        int answer = popup.getAnswer();
        if (answer == 1){
          this.terminal.close();
          break;
        } else {
          drawAll();
        }
      } else
        currentWidget.update(k);
    }
    this.terminal.close();
  }

  public String getName() throws Exception {
    Rect rect = new Rect(0, 0, this.w, this.h);
    Window win = new Window(rect, this.winColor);
    Color tf_color = new Color(winColor);
    tf_color.setBgBrightness(0.6f);
    int tf_w = Math.max(this.w/5, 40);
    Rect tf_rect = new Rect((this.w-tf_w)/2, (this.h-3)/2, tf_w, 3);
    TextField name = new TextField("Enter your name...", tf_rect, tf_color);
    name.setFocus(true);
    int k = -1;
    int idx;
    KEYS key = KEYS.fromCode(k);
    while (key != KEYS.CTRL_Q) {
      win.drawBg();
      win.refresh();
      name.draw();
      if ((idx = name.getCursorIndex()) != -1) {
        terminal.setCursorVisiblity(true);
        terminal.setCursorPosition(tf_rect.x+idx+1, tf_rect.y+1);
      } else terminal.setCursorVisiblity(false);

      k = this.kh.getKey();
      key = KEYS.fromCode(k);
      name.update(k);
      if (key == KEYS.ENTER) {
        this.terminal.setCursorVisiblity(false);
        return name.getText();
      }
    }
    this.terminal.close();
    return null;
  }

  public void drawAll() {
    for (int i=0; i<this.widgets.length; i++) {
      this.widgets[i].draw();
    }
  }

  public void setFocus(int idx) {
    for (int i=0; i<this.widgets.length; i++) {
      if (i != idx || idx == -1)
        this.widgets[i].setFocus(false);
      else 
        this.widgets[i].setFocus(true);
    }
  }
  public void update(int k) {

  }
}
