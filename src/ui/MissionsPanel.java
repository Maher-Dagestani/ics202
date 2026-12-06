package ui;

import DS.SLL;
import DS.SLLNode;
import DS.Graph;
import DS.QNode;
import DS.Queue;
import Player.Inventory;
import Player.Mission;
import Player.Player;
import Player.Mission.TYPE;
import objects.CurrentRoom;
import objects.ClosedDoor;
import objects.Item;
import utils.KEYS;
import utils.Term;

public class MissionsPanel implements Widget{
  private Player player;
  private Inventory inventory;
  private Queue<Mission> missions;
  private Rect MissionsRect;
  private Window MissionsWin;
  private Color winColor = new Color(Theme.WIN), focusedItemColor = new Color(Theme.FOCUSED);
  private int w, h, idx;
  private boolean focused;
  private Term terminal;

  public MissionsPanel(Term terminal, Player player, SLL<Item> items) {
    this.player = player;
    this.idx = 0;
    this.terminal = terminal;
    this.inventory = player.getInventory();
    this.w = terminal.getWidth()*3/10;
    this.h = terminal.getHeight();
    this.MissionsRect = new Rect(w*7/3+1 , h/2, w, Math.ceilDiv(h, 2));
    this.MissionsWin = new Window(this.MissionsRect, winColor);
    this.focused = false;
    this.winColor.setBrightness(0.6f);
    this.focusedItemColor.setBrightness(0.6f);
    this.missions = player.getMissions();
  }

  @Override
  public void draw() {
    this.MissionsWin.drawBg();
    this.MissionsWin.refresh();
    if (this.missions.getSize() > 0) {
      int pageMax = (this.MissionsRect.h-4)/4;
      int currentPage = idx/ pageMax;
      int pageAmount = (this.missions.getSize()-1)/pageMax;
      int itemsSt = currentPage*pageMax;
      int itemsEnd = Math.min(itemsSt+pageMax, this.missions.getSize());
      int y = 0;
      for (int i=itemsSt; i<itemsEnd; i++) {
        Rect rect = new Rect(this.MissionsRect.x+2, this.MissionsRect.y+2+(y*4), this.w-4, 3);
        Window win = new Window(rect, i==this.idx && focused ? focusedItemColor : winColor);
        String mission = this.missions.get(i).toString();
        win.drawBg();
        win.print(mission, (this.w - mission.length())/2-2, 1);
        win.refresh();
        MissionsWin.print(String.valueOf(currentPage+1)+"/"+String.valueOf(pageAmount+1), (this.w-3)/2, this.MissionsRect.h-2);
        MissionsWin.refresh();
        y++;
      }
    } else {
      MissionsWin.print("No missions.", (this.w-12)/2, this.h/2-1);
      MissionsWin.refresh();
    }

  }

  @Override
  public void update(int k) throws Exception {
    KEYS key = KEYS.fromCode(k);
    if (key == null || !this.focused) return;
    switch (key) {
      case KEYS.UP:
        idx = --idx < 0 ? missions.getSize()-1 : idx;
        break;
      case KEYS.DOWN:
        idx = ++idx >= missions.getSize() ? 0 : idx;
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
