package ui;

import utils.Term;
import utils.KeyHandler;

import java.io.IOException;

import utils.KEYS;

public class Popup{
  private Window win, rWin, lWin;
  private Term terminal;
  private KeyHandler kh;
  private Rect rect, rRect, lRect;
  private int w, h;
  private String title, rText, lText;
  private Color winColor, rColor, lColor;
  private int selectedBtn;

  public Popup(Term terminal, KeyHandler kh, String title, String text, Color color) {
    this(terminal, kh, title, text, "", color, null);
  }
  public Popup(Term terminal, KeyHandler kh, String title, String rText, String lText, Color rColor, Color lColor) {
    this.terminal = terminal;
    this.kh = kh;
    this.selectedBtn= 0;
    this.winColor = new Color("#d4d4d4", "#121212");
    this.w = terminal.getWidth();
    this.h = terminal.getHeight();
    int boxw = Math.max(terminal.getWidth()/4, Math.max(title.length()+8, 10+rText.length() + lText.length()));
    int boxh = 8;
    this.rect = new Rect((this.w - boxw)/2, (this.h-boxh)/2, boxw, boxh);
    this.rRect = new Rect(this.rect.x+2, this.rect.y+4, this.rect.w/2 - 4, 3);
    this.lRect = new Rect(this.rRect.x+this.rRect.w+4, this.rect.y+4, this.rect.w/2 - 4, 3);
    this.win = new Window(rect, winColor);
    this.rWin = new Window(rRect, rColor);
    this.lWin = new Window(lRect, lColor);
    this.title = title;
    this.rText = rText;
    this.lText = lText;
    this.rColor = rColor;
    this.lColor = lColor;
  }

  public int getAnswer() { return selectedBtn; }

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
    win.drawBg();
    win.print(this.title, (this.rect.w-this.title.length())/2, 1);
    win.refresh();
    if (lText.isEmpty()) {
      int w = Math.max(rText.length(), rect.w/4);
      Rect rect = new Rect((this.rect.w-w)/2, 4, w, 3);
      win.drawBox(rect, new Color(Theme.FOCUSED));
      win.print(rText, (this.rect.w-rText.length())/2, 5, new Color(Theme.FOCUSED));
      win.refresh();
      return;
    }
    if (selectedBtn == 0) {
      rWin.drawBg();
      lWin.drawBox(new Rect(0, 0, this.lRect.w, this.lRect.h), this.winColor);
      rWin.print(rText, (this.rRect.w-this.rText.length())/2, 1, this.rColor);
      lWin.print(lText, (this.lRect.w-this.lText.length())/2, 1, this.winColor);
      rWin.refresh();
      lWin.refresh();
    } else {
      lWin.drawBg();
      rWin.drawBox(new Rect(0, 0, this.rRect.w, this.rRect.h), this.winColor);
      rWin.print(rText, (this.rRect.w-this.rText.length())/2, 1, this.winColor);
      lWin.print(lText, (this.lRect.w-this.lText.length())/2, 1, this.lColor);
      rWin.refresh();
      lWin.refresh();
    }
  }

  public int update(int k) {
    KEYS key = KEYS.fromCode(k);
    if (key == KEYS.RIGHT || key == KEYS.LEFT)
      selectedBtn = selectedBtn == 0 ? 1 : 0;
    else if (key == KEYS.ENTER)
        return -1;
    else if (key == KEYS.ESC) {
      selectedBtn = -1;
      return -1;
    }
    return -2;
  }
}
