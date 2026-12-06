package ui;

import Player.Mission;
import DS.Queue;
import game.CastleGame;
import utils.KEYS;
import utils.Term;

public class MissionsPanel implements Widget{
  private CastleGame game;
  private Queue<Mission> missions;
  private Rect MissionsRect;
  private Window MissionsWin;
  private Color winColor = new Color(Theme.WIN), focusedItemColor = new Color(Theme.FOCUSED);
  private int w, h, idx;
  private boolean focused;

  public MissionsPanel(Term terminal, CastleGame game) {
    this.game = game;
    this.idx = 0;
    this.w = terminal.getWidth()*3/10;
    int screenH = terminal.getHeight();
    this.h = Math.max(2, screenH-1);
    this.MissionsRect = new Rect(w*7/3+1 , screenH/2, w, Math.max(1, this.h - screenH/2));
    this.MissionsWin = new Window(this.MissionsRect, winColor);
    this.focused = false;
    this.winColor.setBrightness(0.6f);
    this.focusedItemColor.setBrightness(0.6f);
    this.missions = game.getMissions();
  }

  @Override
  public void draw() {
    this.MissionsWin.drawBg();
    this.MissionsWin.refresh();
    int size = this.missions.getSize();
    if (size > 0) {
      int pageMax = Math.max(1, (this.MissionsRect.h-4)/4);
      int currentPage = idx/ pageMax;
      int pageAmount = (size-1)/pageMax;
      int itemsSt = currentPage*pageMax;
      int itemsEnd = Math.min(itemsSt+pageMax, size);
      int y = 0;
      for (int i=itemsSt; i<itemsEnd; i++) {
        Rect rect = new Rect(this.MissionsRect.x+2, this.MissionsRect.y+2+(y*4), this.w-4, 3);
        Window win = new Window(rect, i==this.idx && focused ? focusedItemColor : winColor);
        String mission = "[" + game.getMissionStatus(i) + "] " + this.missions.get(i);
        win.drawBg();
        win.print(mission, 2, 1);
        win.refresh();
        y++;
      }
      MissionsWin.print(String.valueOf(currentPage+1)+"/"+String.valueOf(pageAmount+1), (this.w-3)/2, this.MissionsRect.h-2);
      MissionsWin.refresh();
    } else {
      MissionsWin.print("No missions.", (this.w-12)/2, this.h/2-1);
      MissionsWin.refresh();
    }

  }

  @Override
  public void update(int k) throws Exception {
    KEYS key = KEYS.fromCode(k);
    if (key == null || !this.focused) return;
    if (missions.getSize() == 0) return;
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
