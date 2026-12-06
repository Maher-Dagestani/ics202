package ui;

import java.io.IOException;

import utils.KEYS;
import utils.KeyHandler;
import utils.Term;

/**
 * Centered keybindings panel. Opened with '?' and closed with '?' or ESC.
 * Each row is a pair of themed boxes, like the key bar and the other panels.
 */
public class HelpPanel {
  private final Rect HelpRect;
  private final Window HelpWin;
  private final Term terminal;
  private final KeyHandler kh;
  private final int keyW;
  private final int actionX;
  private final int actionW;
  private final String[][] rows = {
    {"TAB / SHIFT+TAB", "Switch between the focused panels"},
    {"UP / DOWN", "Move the cursor in rooms, items and missions"},
    {"ENTER", "Move, collect, unlock a door, or confirm"},
    {"c", "Open the item list of the current room"},
    {"u", "Undo the last action (costs 1 move)"},
    {"l", "Open the leaderboard"},
    {"ESC", "Open the game menu (new game / exit)"},
    {"?", "Open or close this help panel"},
    {"CTRL+Q", "Quit the program"}
  };

  public HelpPanel(Term terminal, KeyHandler kh) {
    this.terminal = terminal;
    this.kh = kh;
    int w = Math.max(30, Math.min(96, terminal.getWidth()-6));
    int h = Math.min(rows.length + 2, Math.max(8, terminal.getHeight()-2));
    this.HelpRect = new Rect((terminal.getWidth()-w)/2, (terminal.getHeight()-h)/2, w, h);
    this.HelpWin = new Window(this.HelpRect, new Color(Theme.WIN));
    this.keyW = Math.max(18, Math.min(24, w/3));
    this.actionX = 2 + keyW + 1;
    this.actionW = Math.max(5, w - actionX - 2);
  }

  public void loop() throws IOException {
    while (true) {
      draw();
      int k = kh.getKey();
      if (k == '?' || KEYS.fromCode(k) == KEYS.ESC)
        return;
    }
  }

  public void draw() {
    this.HelpWin.drawBg();

    int maxRows = Math.min(rows.length, this.HelpRect.h - 2);
    Color keyColor = new Color("#ebb542", "#121212");
    Color actionColor = new Color("#d4d4d4", "#121212");
    for (int i = 0; i < maxRows; i++) {
      cell(2, 1+i, this.keyW, keyColor, rows[i][0], true);
      cell(this.actionX, 1+i, this.actionW, actionColor, rows[i][1], false);
    }
    this.HelpWin.refresh();
  }

  private void cell(int x, int y, int width, Color color, String text, boolean centered) {
    if (width < 1)
      return;
    this.HelpWin.drawBox(new Rect(x, y, width, 1), color);
    int tx = centered ? x + Math.max(0, (width - text.length()) / 2) : x + 1;
    this.HelpWin.print(text, tx, y, color);
  }
}
