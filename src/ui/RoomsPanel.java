package ui;

import DS.SLL;
import DS.SLLNode;
import DS.Graph;
import Player.Inventory;
import Player.Player;
import objects.CurrentRoom;
import objects.ClosedDoor;
import objects.Item;
import utils.KEYS;
import utils.KeyHandler;
import utils.Term;

public class RoomsPanel implements Widget{
  private Term terminal;
  private KeyHandler kh;
  private Player player;
  private Inventory inventory;
  private Rect RoomsRect;
  private Window RoomsWin;
  private Color winColor = new Color(Theme.WIN), focusedItemColor = new Color(Theme.FOCUSED);
  private int w, h, idx;
  private boolean focused;
  private CurrentRoom currentRoom;
  private String currentRoomName;
  private int roomsAmount;

  public RoomsPanel(Term terminal, KeyHandler kh, Player player, CurrentRoom currentRoom) {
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
    this.currentRoomName = currentRoom.SeeRoom().toString();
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

    // for (int j=0; j<closed.size(); j++) {
    //   Rect rect = new Rect(this.RoomsRect.x+2, this.RoomsRect.y+2+((i+j)*4), this.w-4, 3);
    //   Window win = new Window(rect, (j+i)==this.idx ? focusedItemColor : winColor);
    //   String door = closed.get(j).toString();
    //   win.drawBg();
    //   win.print(door, (this.w - door.length())/2-2, 1);
    //   win.refresh();
    // }

    // this.RoomsWin.print(String.valueOf(roomsAmount)+" "+String.valueOf(idx), 0, 0);
    // this.RoomsWin.print(this.currentRoom.seeOpenRooms().get(idx).toString(), 0, 2);
    // this.RoomsWin.refresh();

  }


  @Override
  public void update(int k) throws Exception {
    KEYS key = KEYS.fromCode(k);
    if (key == null || !this.focused) return;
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
          enterRoom(target);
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
              currentRoom.openDoor(closed, inventory.getItems());
              player.decreaseMoves();
              inventory.delete(closed.getKey());
            }
          }
        }
        break;
      }

      default:
        break;
    }
  }

  public void drawBox(int i, int itemsSt) {
    int slot = i-itemsSt;
    int openN = this.currentRoom.seeOpenRooms().size();
    Color color = i==this.idx ? focusedItemColor : winColor;
    Graph room;
    String door;
    if (i >= openN) {
      room = currentRoom.seeClosedRooms().get(i-openN).getRoom();
      door = room.toString();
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
