package ui;

import ui.Window;
import utils.KEYS;
import ui.Rect;
import ui.Color;

public class TextField {
  private Window win;
  private boolean focused;
  private int cursorIdx;
  private Rect rect;
  private Color color;

  private StringBuilder text;
  private String placeholder;


  public TextField(String placeholder, Rect rect, Color color) {
    this.placeholder = placeholder;
    this.text = new StringBuilder();
    this.rect = rect;
    this.color = color;
    this.win = new Window(this.rect, this.color);
    this.focused = false;
  }

  public int getCursorIndex() { return text.length() > 0 ? cursorIdx : -1; }

  public void draw() {
    if (text.isEmpty() || !this.focused) color.setFgBrightness(0.6f);
    else color.setFgBrightness(1.0f);
    win.drawBg();
    win.print(text.isEmpty() ? placeholder : text.toString(), 1, 1, this.color);
    win.refresh();
  }

  public void update(int k) {
    KEYS key = KEYS.fromCode(k);
    if (!focused) return;
    if (key == null) {
      if (text.length() < this.rect.w-2) {
        text.insert(cursorIdx, (char)k);
        cursorIdx++;
      }
    } else {
      switch (key) {
        case KEYS.RIGHT:
          cursorIdx++;
          cursorIdx = Math.min(cursorIdx, text.length());
          break;
        case KEYS.LEFT:
          cursorIdx--;
          cursorIdx = Math.max(cursorIdx, 0);
          break;
        case KEYS.BACKSPACE:
          if (text.length() > 0 && cursorIdx > 0) {
            text.deleteCharAt(--cursorIdx);

          }
          break;
        default:
          break;
      }
    }
  }

  public void setFocus(boolean x) { this.focused = x; }
  public void toggleFocus() { this.focused = !this.focused; }
  public String getText() { return text.toString(); }
  
}
