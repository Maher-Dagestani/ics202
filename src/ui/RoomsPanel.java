package ui;

import DS.SLL;
import DS.SLLNode;
import DS.Graph;
import game.CastleGame;
import game.InvalidActionException;
import objects.CurrentRoom;
import objects.ClosedDoor;
import objects.Item;
import utils.KeyHandler;
import utils.Term;
import utils.KEYS;

public class RoomsPanel implements Widget{
  private Term terminal;
  private KeyHandler kh;
  private CastleGame game;
  private SLL<Item> items;
  private Rect RoomsRect;
  private Window RoomsWin;
  private Color winColor = new Color(Theme.WIN), focusedItemColor = new Color(Theme.FOCUSED);
  private int w, h, idx;
  private boolean focused;
  private CurrentRoom currentRoom;
  private int roomsAmount;

  public RoomsPanel(Term terminal, KeyHandler kh, CastleGame game) {
    this.game = game;
    this.items = game.getItems();
    this.terminal = terminal;
    this.kh = kh;
    this.currentRoom = game.getCurrentRoom();
    this.w = terminal.getWidth()*4/10;
    this.h = terminal.getHeight()-1;
    this.idx = 0;
    this.RoomsRect = new Rect(w*3/4 , 0, w, h);
    this.RoomsWin = new Window(this.RoomsRect, winColor);
    this.focused = false;
    this.winColor.setBrightness(0.6f);
    this.focusedItemColor.setBrightness(0.6f);
    this.roomsAmount = currentRoom.seeOpenRooms().size() + currentRoom.seeClosedRooms().size();
  }

  @Override
  public void draw() {
    refreshCounts();
    if (idx >= roomsAmount)
      idx = 0;
    this.RoomsWin.drawBg();
    this.RoomsWin.refresh();
    int i;
    int pageMax = Math.max(1, (this.h-4)/4);
    int currentPage = idx/ pageMax;
    int pageAmount = Math.max(0, (roomsAmount-1)/pageMax);
    int itemsSt = currentPage*pageMax;
    int itemsEnd = Math.min(itemsSt+pageMax, roomsAmount);

    for (i=itemsSt; i<itemsEnd; i++) {
      drawBox(i, itemsSt);
    }
    RoomsWin.print(String.valueOf(currentPage+1)+"/"+String.valueOf(pageAmount+1), (this.w-3)/2, this.h-2);
    RoomsWin.refresh();
  }


  @Override
  public void update(int k) throws Exception {
    KEYS key = KEYS.fromCode(k);
    if (!this.focused) return;
    refreshCounts();
    if (roomsAmount == 0) return;
    if (idx >= roomsAmount)
      idx = 0;
    switch (key) {
      case KEYS.UP:
        idx = --idx < 0 ? roomsAmount-1 : idx;
        break;
      case KEYS.DOWN:
        idx = ++idx >= roomsAmount ? 0 : idx;
        break;
      case KEYS.ENTER: {
        int openCount = currentRoom.seeOpenRooms().size();

        if (idx < openCount) {
          Graph target = currentRoom.seeOpenRooms().get(idx);
          try {
            game.move(target.toString());
            idx = 0;
            refreshCounts();
          } catch (InvalidActionException e) {
            message(e.getMessage());
          }
        } else {
          ClosedDoor closed = currentRoom.seeClosedRooms().get(idx - openCount);
          Graph target = closed.getRoom();
          Item needed = findItemById(closed.getKey().getId());
          String keyName = needed != null ? needed.getName() : closed.getKey().getId();

          if (game.getInventory().has(closed.getKey())) {
            int answer = ask("Use " + keyName + " (" + closed.getKey().getId()
                + ") to unlock the door to " + target + "?");
            if (answer == 1) {
              try {
                game.useItem(closed.getKey().getId(), target.toString());
                idx = 0;
                refreshCounts();
              } catch (InvalidActionException e) {
                message(e.getMessage());
              }
            }
          } else {
            message("You need " + keyName + " (" + closed.getKey().getId()
                + ") to unlock the door to " + target + ".");
          }
        }
        break;
      }
      case null:
        if (k == 'c') {
          try {
            ItemsPanel ip = new ItemsPanel(terminal, kh, game);
            this.setFocus(false);
            this.draw();
            ip.loop();
            this.setFocus(true);
            this.draw();
          } catch (Exception e) {
            e.printStackTrace();
            System.exit(0);
          }
        }
        break;
      default:
        break;
    }
  }

  public void drawBox(int i, int itemsSt) {
    int slot = i-itemsSt;
    int openN = this.currentRoom.seeOpenRooms().size();
    int closedN = this.currentRoom.seeClosedRooms().size();
    if (i < 0 || i >= openN + closedN)
      return;

    Color color = i==this.idx ? focusedItemColor : winColor;
    Graph room;
    String door, requirement = "";
    if (i >= openN) {
      ClosedDoor closed = currentRoom.seeClosedRooms().get(i-openN);
      if (closed == null)
        return;
      room = closed.getRoom();
      door = room.toString();
      Item item = closed.getKey();
      SLLNode<Item> n = items.getHead();
      while (n != null) {
        if (n.info.getId().equals(item.getId())) {
          item = n.info;
          break;
        }
        n = n.next;
      }
      requirement = "Requires "+item.getName()+" ("+item.getId()+")";
      color = new Color(Theme.RED);
      if (game.getInventory().has(closed.getKey()))
        color = new Color(Theme.YELLOW);
      if (i != this.idx)
        color.setBrightness(0.6f);
    }
    else {
      room = currentRoom.seeOpenRooms().get(i);
      if (room == null)
        return;
      door = room.toString();
    }   
    int x = (this.w - door.length())/2-2;
    Rect rect = new Rect(this.RoomsRect.x+2, this.RoomsRect.y+2+(slot*4), this.w-4, 3);
    Window win = new Window(rect, color);
    win.drawBg();
    if (room.equals(currentRoom.getPreviousRoom())) {
      x = (this.w - door.length() - 15)/2-2;
      color.setFgBrightness(0.3f);
      win.print("(Previous Room)", x+door.length()+1, 1, color);
      color.setFgBrightness(1.0f);
    }
    if (!requirement.isEmpty()) {
      x = (this.w - door.length() - requirement.length())/2-2;
      color.setFgBrightness(0.7f);
      win.print(requirement, x+door.length()+1, 1, color);
      color.setFgBrightness(1.0f);
    }
    win.print(door, x, 1);
    win.refresh();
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

  private void refreshCounts() {
    this.roomsAmount = currentRoom.seeOpenRooms().size() + currentRoom.seeClosedRooms().size();
  }

  private Item findItemById(String id) {
    SLLNode<Item> node = items.getHead();
    while (node != null) {
      if (node.info.getId().equals(id))
        return node.info;
      node = node.next;
    }
    return null;
  }

  private void message(String text) {
    Popup popup = new Popup(terminal, kh, text, "OK", new Color(Theme.FOCUSED));
    try {
      this.setFocus(false);
      this.draw();
      popup.loop();
      this.setFocus(true);
      this.draw();
    } catch (Exception e) {
    }
  }

  private int ask(String text) {
    Popup popup = new Popup(terminal, kh, text, "No", "Yes", new Color(Theme.RED), new Color(Theme.GREEN));
    try {
      this.setFocus(false);
      this.draw();
      popup.loop();
      this.setFocus(true);
      this.draw();
    } catch (Exception e) {
    }
    return popup.getAnswer();
  }
}
