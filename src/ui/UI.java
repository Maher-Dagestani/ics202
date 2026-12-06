package ui;

import utils.KeyHandler;
import utils.FileHandler;
import utils.Term;
import utils.KEYS;

import java.io.IOException;

import game.CastleGame;
import game.InvalidActionException;

public class UI {
  private Term terminal;
  private CastleGame game;
  private KeyHandler kh;
  private Color winColor;
  private int w, h;
  private Widget[] widgets;
  private int winIdx;
  private KeyBar keyBar;

  public UI(Term terminal) throws Exception {
    this.terminal = terminal;
    this.winIdx = 1;
    this.terminal.enterAlt();
    this.kh = new KeyHandler(terminal.getReader());
    this.terminal.setCursorVisiblity(false);
    this.terminal.setCursor(5);
    this.w = terminal.getWidth();
    this.h = terminal.getHeight();
    this.winColor = new Color("#d4d4d4", "#1e1e1e");
    this.widgets = new Widget[4];
    this.keyBar = new KeyBar(terminal);
  }

  public int loop(CastleGame game) throws Exception {
    this.game = game;

    Rect rect = new Rect(0, 0, w, h);
    Window win = new Window(rect , winColor);

    this.widgets[0] = new InventoryPanel(this.terminal, game);
    this.widgets[1] = new RoomsPanel(this.terminal, this.kh, game);
    this.widgets[2] = new RoomInfo(this.terminal, game);
    this.widgets[3] = new MissionsPanel(this.terminal, game);
    LeaderboardPanel lbp = new LeaderboardPanel(terminal, kh, game.getLeaderboard());
    int k = -1;
    win.drawBg();
    win.refresh();
    boolean running = true;
    boolean isWin = false;
    this.drawAll();
    while (running) {
      Widget currentWidget = this.widgets[winIdx];
      setFocus(winIdx);
      drawAll();
      currentWidget.draw();

      k = kh.getKey();
      KEYS key = KEYS.fromCode(k);
      if (key == KEYS.TAB) {
        winIdx++;
        if (winIdx >= widgets.length) winIdx = 0;
      } else if (key == KEYS.STAB) {
        winIdx--;
        if (winIdx < 0) winIdx = widgets.length-1;
      } else if (key == KEYS.ESC) {
        Popup esc_popup = new Popup(terminal, kh, "Choose your action", "Exit", "New game", new Color(Theme.RED), new Color(Theme.FOCUSED));
        setFocus(-1);
        drawAll();
        esc_popup.loop();
        if (esc_popup.getAnswer() == 0) {
          if (quit(currentWidget) != -1)
            return 0;
        } else if (esc_popup.getAnswer() == 1) {
          return 1;
        }
      } else if (key == KEYS.CTRL_Q) {
        quit(currentWidget);
      } else if (k == 'l') {
        setFocus(-1);
        currentWidget.draw();
        lbp.loop();
      } else if (k == '?') {
        HelpPanel help = new HelpPanel(terminal, kh);
        setFocus(-1);
        drawAll();
        help.loop();
        drawAll();
      } else if (k == 'u') {
        if (!game.canUndo()) {
          Popup no_undo_popup = new Popup(terminal, kh, "Nothing to undo.", "OK", new Color(Theme.FOCUSED));
          setFocus(-1);
          currentWidget.draw();
          no_undo_popup.loop();
        } else {
          Popup undo_popup = new Popup(terminal, kh, "Undo: "+game.peekUndo()+"? (costs 1 move)", "Cancel", "Yes", new Color(Theme.FOCUSED), new Color(Theme.RED));
          setFocus(-1);
          currentWidget.draw();
          undo_popup.loop();
          if (undo_popup.getAnswer() == 1) {
            try {
              game.undo();
            } catch (InvalidActionException e) {
              Popup error = new Popup(terminal, kh, e.getMessage(), "OK", new Color(Theme.FOCUSED));
              error.loop();
            }
          }
        }
      } else
        currentWidget.update(k);

      // The winning move ends the game immediately; losing needs a check too.
      if (game.isWon()) {
        running = false;
        isWin = true;
      } else if (game.isLost()) {
        running = false;
        isWin = false;
      }

    }
    return endGame(isWin, game.getScore());
  }

  public int endGame(boolean state, int score) throws IOException {
    String text = state
        ? "You escaped! Score: " + score
        : "Game over, you ran out of moves.";
    while (true) {
      Popup esc_popup = new Popup(terminal, kh, text, "Exit", "New game", new Color(Theme.RED), new Color(Theme.FOCUSED));
      setFocus(-1);
      drawAll();
      esc_popup.loop();
      if (esc_popup.getAnswer() == 0) {
        Popup popup = new Popup(terminal, kh, "Are you sure you want to quit?", "Cancel", "Yes", Theme.FOCUSED, Theme.RED);
        setFocus(-1);
        popup.loop();
        if (popup.getAnswer() == 1){
          this.terminal.close();
          return 0;
        } else {
          drawAll();
        }
      } else if (esc_popup.getAnswer() == 1) {
        return 1;
      }
    }
  }

  /** Show a plain message popup (used for castle loading errors). */
  public void showMessage(String text) throws IOException {
    String message = text == null ? "Invalid castle file." : text;
    int max = Math.max(10, this.w - 10);
    if (message.length() > max)
      message = message.substring(0, max - 3) + "...";
    Popup popup = new Popup(terminal, kh, message, "OK", new Color(Theme.FOCUSED));
    popup.loop();
  }

  public String getFilename() throws Exception {
    Rect rect = new Rect(0, 0, this.w, this.h);
    Window win = new Window(rect, new Color(Theme.WIN));
    int tf_w = Math.max(this.w/5, 40);
    Rect tf_rect = new Rect((this.w-tf_w)/2, (this.h-3)/2, tf_w, 3);
    TextField name = new TextField("Enter filename...", tf_rect, new Color(Theme.FOCUSED));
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
        if (FileHandler.isFileExist(name.getText())) {
          return name.getText();
        } else {
          Popup popup = new Popup(terminal, kh, "File ("+name.getText()+") not found.", "OK", Theme.FOCUSED);
          popup.loop();
        }
      }
    }
    this.terminal.close();
    return null;
  }

  public String getName() throws Exception {
    Rect rect = new Rect(0, 0, this.w, this.h);
    Window win = new Window(rect, new Color(Theme.WIN));
    int tf_w = Math.max(this.w/5, 40);
    Rect tf_rect = new Rect((this.w-tf_w)/2, (this.h-3)/2, tf_w, 3);
    TextField name = new TextField("Enter your name...", tf_rect, new Color(Theme.FOCUSED));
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
      if (key == KEYS.ENTER && name.getText().length() > 0) {
        this.terminal.setCursorVisiblity(false);
        return name.getText();
      }
    }
    this.terminal.close();
    return null;
  }

  public int quit(Widget currentWidget) throws IOException {
    Popup popup = new Popup(terminal, kh, "Are you sure you want to quit?", "Cancel", "Yes", Theme.FOCUSED, Theme.RED);
    setFocus(-1);
    currentWidget.draw();
    popup.loop();
    int answer = popup.getAnswer();
    if (answer == 1){
      this.terminal.close();
    } else {
      drawAll();
      return -1;
    }
    return -2;
  }

  public void drawAll() {
    for (int i=0; i<this.widgets.length; i++) {
      this.widgets[i].draw();
    }
    this.keyBar.draw();
  }

  public void setFocus(int idx) {
    for (int i=0; i<this.widgets.length; i++) {
      if (i != idx || idx == -1)
        this.widgets[i].setFocus(false);
      else 
        this.widgets[i].setFocus(true);
    }
  }
}
