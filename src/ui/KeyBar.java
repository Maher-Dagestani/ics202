package ui;

import utils.Term;

/**
 * One-row key hint bar pinned to the bottom, styled like draw_bar(): every
 * binding is a dark label chip followed by a bright key chip, and the chips
 * are stretched so the pairs fill the whole terminal width.
 */
public class KeyBar {
  private final Term terminal;
  private final Window win;
  private final String[][] binds = {
    {"Move", "\u2191\u2193"},
    {"Select", "ENTER"},
    {"Collect", "c"},
    {"Undo", "u"},
    {"Ranks", "l"},
    {"Menu", "ESC"},
    {"Help", "?"},
    {"Panel", "TAB"}
  };

  public KeyBar(Term terminal) {
    this.terminal = terminal;
    this.win = new Window(new Rect(0, terminal.getHeight()-1, terminal.getWidth(), 1),
                          new Color("#d4d4d4", "#1e1e1e"));
  }

  public void draw() {
    this.win.drawBg();
    int width = this.terminal.getWidth();
    int n = binds.length;
    int[] titleWanted = new int[n];
    int[] keyWanted = new int[n];
    int total = 0;

    for (int i = 0; i < n; i++) {
      titleWanted[i] = binds[i][0].length() + 2;
      keyWanted[i] = binds[i][1].length() + 2;
      total += titleWanted[i] + keyWanted[i];
    }

    // If even the padded chips are too wide, drop the padding first, then
    // drop the least important chips from the end.
    if (total > width) {
      total = 0;
      for (int i = 0; i < n; i++) {
        titleWanted[i] = binds[i][0].length();
        keyWanted[i] = binds[i][1].length();
        total += titleWanted[i] + keyWanted[i];
      }
    }

    int count = n;
    while (count > 0 && total > width) {
      count--;
      total -= titleWanted[count] + keyWanted[count];
    }
    if (count == 0)
      return;

    int extra = width - total;
    int per = extra / count;
    int rem = extra % count;
    int x = 0;
    Color titleColor = new Color("#d4d4d4", "#1e1e1e");
    Color keyColor = new Color("#d4d4d4", "#121212");

    for (int i = 0; i < count; i++) {
      int pairExtra = per + (i < rem ? 1 : 0);
      int titleExtra = pairExtra / 2;
      int keyExtra = pairExtra - titleExtra;
      int tw = titleWanted[i] + titleExtra;
      int kw = keyWanted[i] + keyExtra;

      chip(binds[i][0], x, tw, titleColor);
      x += tw;
      chip(binds[i][1], x, kw, keyColor);
      x += kw;
    }
    this.win.refresh();
  }

  private void chip(String text, int x, int width, Color color) {
    if (width < 1)
      return;
    this.win.drawBox(new Rect(x, 0, width, 1), color);
    int tx = x + Math.max(0, (width - text.length()) / 2);
    this.win.print(text, tx, 0, color);
  }
}
