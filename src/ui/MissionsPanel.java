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
  private SLL<Item> items;
  private Rect MissionsRect;
  private Window MissionsWin;
  private Color winColor = new Color(Theme.WIN), focusedItemColor = new Color(Theme.FOCUSED);
  private int w, h;
  private boolean focused;

  public MissionsPanel(Term terminal, Player player, SLL<Item> items) {
    this.player = player;
    this.items = items;
    this.inventory = player.getInventory();
    this.w = terminal.getWidth()*3/10;
    this.h = terminal.getHeight();
    this.MissionsRect = new Rect(w*7/3+1 , h/2, w, h/2);
    this.MissionsWin = new Window(this.MissionsRect, winColor);
    this.focused = false;
    this.winColor.setBrightness(0.6f);
    this.focusedItemColor.setBrightness(0.6f);
  }

  @Override
  public void draw() {
    QNode<Mission> q = player.getMissions().getFront();
    this.MissionsWin.drawBg();
    this.MissionsWin.print(q.data.toString(), 0, 0);
    int i = 0;
    while (q != null) {
      Mission mission = q.data;
      this.MissionsWin.print(mission.toString(), 5, i);
      q = q.next;
      i++;
      i++;
    }
    this.MissionsWin.refresh();
  }


  @Override
  public void update(int k) throws Exception {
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
