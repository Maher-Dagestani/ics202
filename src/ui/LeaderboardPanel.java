package ui;

import java.io.IOException;

import DS.SLL;
import DS.SLLNode;
import Player.Inventory;
import Player.Mission;
import Player.Player;
import objects.CurrentRoom;
import objects.Item;
import utils.KEYS;
import utils.KeyHandler;
import utils.Term;
import leaderboard.Leaderboard;
import leaderboard.LeaderboardPlayer;

public class LeaderboardPanel {
  private Rect LeaderboardRect;
  private Player player;
  private Term terminal;
  private KeyHandler kh;
  private SLL<LeaderboardPlayer> items; 
  private Window LeaderboardWin;
  private Color winColor = new Color(Theme.WIN), focusedItemColor = new Color(Theme.FOCUSED);
  private int w, h, idx;
  private boolean focused;
  private Leaderboard lb;

  public LeaderboardPanel(Term terminal, KeyHandler kh, Player player, Leaderboard leaderboard) {
    this.lb = leaderboard;
    this.items = lb.getLeaderboard();
    this.player = player;
    this.kh = kh;
    this.terminal = terminal;
    this.w = terminal.getWidth()*3/10;
    this.h = terminal.getHeight()-10;
    this.idx = 0;
    this.LeaderboardRect = new Rect((terminal.getWidth()-w)/2, 5, w, h);
    this.LeaderboardWin = new Window(this.LeaderboardRect, winColor);
    this.focused = true;
  }

  public void loop() throws IOException {
    this.items = lb.getLeaderboard();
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
    this.LeaderboardWin.drawBg();
    this.LeaderboardWin.refresh();
    if (this.items.size() > 0) {
      // SLLNode<Item> node = this.items.getHead();
      int pageMax = (this.h-4)/4;
      int currentPage = idx/ pageMax;
      int pageAmount = (this.items.getSize()-1)/pageMax;
      int itemsSt = currentPage*pageMax;
      int itemsEnd = Math.min(itemsSt+pageMax, this.items.getSize());
      int y = 0;
      this.LeaderboardWin.print("Rank", 2, 1);
      this.LeaderboardWin.print("Name", this.w/2-2, 1);
      this.LeaderboardWin.print("Score", this.w-7, 1);
      for (int i=itemsSt; i<itemsEnd; i++) {
        Rect rect = new Rect(this.LeaderboardRect.x+2, this.LeaderboardRect.y+3+(y*4), this.w-4, 3);
        Window win = new Window(rect, i==this.idx && focused ? focusedItemColor : winColor);
        String name = this.items.get(i).getName();
        String score = String.valueOf(this.items.get(i).getScore());
        win.drawBg();
        win.print(String.valueOf(y+1), 2, 1);
        win.print(name, (rect.w-name.length())/2, 1);
        win.print(score, rect.w-3, 1);
        win.refresh();
        LeaderboardWin.print(String.valueOf(currentPage+1)+"/"+String.valueOf(pageAmount+1), (this.w-3)/2, this.h-2);
        LeaderboardWin.refresh();
        y++;
      }
    } else {
      LeaderboardWin.print("Leaderboard is empty.", (this.w-23)/2, this.h/2-1);
      LeaderboardWin.refresh();
    }

  }


  public int update(int k) {
    KEYS key = KEYS.fromCode(k);
    if (key == null || !this.focused) return 0;
    switch (key) {
      case KEYS.UP:
        idx = --idx < 0 ? items.getSize()-1 : idx;
        break;
      case KEYS.DOWN:
        idx = ++idx >= items.getSize() ? 0 : idx;
        break;
      case KEYS.ESC:
        return -1;
      default:
        break;
    }
    return 0;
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
