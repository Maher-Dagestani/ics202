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
import utils.Term;

public class RoomsPanel implements Widget{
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

  public RoomsPanel(Term terminal, Player player, CurrentRoom currentRoom) {
    this.currentRoom = currentRoom;
    this.w = Math.max(0, terminal.getWidth()*4/5);
    this.h = terminal.getHeight();
    this.idx = 0;
    this.player = player;
    this.RoomsRect = new Rect(w/4 , 0, w, h);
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
    for (i=0; i<roomsAmount; i++) {
      drawBox(i);
    }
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
      case KEYS.ENTER:
        this.currentRoom.move(this.currentRoom.seeOpenRooms().get(idx));
        idx = 0;
        this.roomsAmount = currentRoom.seeOpenRooms().size() + currentRoom.seeClosedRooms().size();
        break;

      default:
        break;
    }
  }

  public void drawBox(int i) {
    int openN = this.currentRoom.seeOpenRooms().size();
    Color color = i==this.idx ? focusedItemColor : winColor;
    String door;
    if (i >= openN) {
      door = currentRoom.seeClosedRooms().get(i-openN).toString();
      color = new Color(Theme.RED);
      if (inventory.has(currentRoom.seeClosedRooms().get(i-openN).getKey()))
        color = new Color(Theme.YELLOW);
      if (i != this.idx)
        color.setBrightness(0.6f);
    }
    else {
      door = currentRoom.seeOpenRooms().get(i).toString();
    }   
    Rect rect = new Rect(this.RoomsRect.x+2, this.RoomsRect.y+2+(i*4), this.w-4, 3);
    Window win = new Window(rect, color);
    win.drawBg();
    win.print(door, (this.w - door.length())/2-2, 1);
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
}
