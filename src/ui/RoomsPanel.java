package ui;

import DS.SLL;
import DS.SLLNode;
import DS.Graph;
import Player.Inventory;
import Player.Player;
import objects.CurrentRoom;
import objects.Action;
import objects.ClosedDoor;
import objects.Item;
import utils.KeyHandler;
import utils.Term;
import utils.KEYS;

public class RoomsPanel implements Widget{
  private Term terminal;
  private KeyHandler kh;
  private Player player;
  private Inventory inventory;
  private SLL<Item> items;
  private Rect RoomsRect;
  private Window RoomsWin;
  private Color winColor = new Color(Theme.WIN), focusedItemColor = new Color(Theme.FOCUSED);
  private int w, h, idx;
  private boolean focused;
  private CurrentRoom currentRoom;
  private int roomsAmount;

  public RoomsPanel(Term terminal, KeyHandler kh, Player player, CurrentRoom currentRoom, SLL<Item> items) {
    this.items = items;
    this.terminal = terminal;
    this.kh = kh;
    this.currentRoom = currentRoom;
    this.w = terminal.getWidth()*4/10;
    this.h = terminal.getHeight();
    this.idx = 0;
    this.player = player;
    this.RoomsRect = new Rect(w*3/4 , 0, w, h);
    this.RoomsWin = new Window(this.RoomsRect, winColor);
    this.inventory = player.getInventory();
    this.focused = false;
    this.winColor.setBrightness(0.6f);
    this.focusedItemColor.setBrightness(0.6f);
    this.roomsAmount = currentRoom.seeOpenRooms().size() + currentRoom.seeClosedRooms().size();
  }

  @Override
  public void draw() {
    this.RoomsWin.drawBg();
    this.RoomsWin.refresh();
    int i;
    int pageMax = (this.h-4)/4;
    int currentPage = idx/ pageMax;
    int pageAmount = (roomsAmount-1)/pageMax;
    int itemsSt = currentPage*pageMax;
    int itemsEnd = Math.min(itemsSt+pageMax, roomsAmount);
    int y = 0;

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
          if (target.equals(player.getExit())) {
            if (player.getMissions().getSize() == 1) {
              player.addAction(new Action(Action.TYPE.MOVE, currentRoom));
              enterRoom(target);
            } else {
              Popup popup = new Popup(terminal, kh, "First You Should "+player.getMissions().getFront().data, "OK", Theme.FOCUSED);
              this.setFocus(false);
              this.draw();
              popup.loop();
              this.setFocus(true);
              this.draw();
            }
          } else {
            enterRoom(target);
          }
        } else {
          ClosedDoor closed = currentRoom.seeClosedRooms().get(idx - openCount);
          Graph target = closed.getRoom();
          if (inventory.has(closed.getKey())) {
            Popup popup = new Popup(terminal, kh, "Are you sure to open " + target.toString(), "No", "Yes", Theme.RED, Theme.GREEN);
            this.setFocus(false);
            this.draw();
            popup.loop();
            this.setFocus(true);
            this.draw();
            if (popup.getAnswer() == 1) {
              player.addAction(new Action(Action.TYPE.UNLOCK, currentRoom, closed.getKey()));
              currentRoom.openDoor(closed, inventory.getItems());
              player.decreaseMoves();
              inventory.delete(closed.getKey());
            }
          }
        }
        break;
      }
      case null:
        if (k == 'c') {
          try {
            ItemsPanel ip = new ItemsPanel(terminal, kh, player, currentRoom);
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
    Color color = i==this.idx ? focusedItemColor : winColor;
    Graph room;
    String door, requirement = "";
    if (i >= openN) {
      room = currentRoom.seeClosedRooms().get(i-openN).getRoom();
      door = room.toString();
      Item item = currentRoom.seeClosedRooms().get(i-openN).getKey();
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
      if (inventory.has(currentRoom.seeClosedRooms().get(i-openN).getKey()))
        color = new Color(Theme.YELLOW);
      if (i != this.idx)
        color.setBrightness(0.6f);
    }
    else {
      room = currentRoom.seeOpenRooms().get(i);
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

  private void enterRoom(Graph target) {
    currentRoom.move(target);
    player.decreaseMoves();
    idx = 0;
    roomsAmount = currentRoom.seeOpenRooms().size() + currentRoom.seeClosedRooms().size();
  }
}
