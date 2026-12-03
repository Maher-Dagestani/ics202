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

public class RoomInfo implements Widget{
  private Player player;
  private Inventory inventory;
  private Rect RoomInfoRect;
  private Window RoomInfoWin;
  private Color winColor = new Color(Theme.WIN), focusedItemColor = new Color(Theme.FOCUSED);
  private int w, h;
  private boolean focused;
  private CurrentRoom currentRoom;

  public RoomInfo(Term terminal, Player player, CurrentRoom currentRoom) {
    this.player = player;
    this.currentRoom = currentRoom;
    this.w = terminal.getWidth()*3/10;
    this.h = terminal.getHeight();
    this.RoomInfoRect = new Rect(w*7/3+1 , 0, w, h/2);
    this.RoomInfoWin = new Window(this.RoomInfoRect, winColor);
    this.focused = false;
    this.winColor.setBrightness(0.6f);
    this.focusedItemColor.setBrightness(0.6f);
  }

  @Override
  public void draw() {
    this.RoomInfoWin.drawBg();
    this.RoomInfoWin.print("Moves left: "+String.valueOf(player.getMoves()), 2, 1);
    this.RoomInfoWin.print("Current Room: "+currentRoom.SeeRoom().toString(), 2, 3);
    this.RoomInfoWin.print("Items in the Room: "+currentRoom.SeeRoom().seeItemsInRoom().toString(), 2, 5);
    this.RoomInfoWin.refresh();
  }


  @Override
  public void update(int k) throws Exception {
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
