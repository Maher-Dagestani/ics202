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
  private Color winColor = new Color(Theme.WIN), focusedItemColor = new Color(Theme.GREY), orangeColor = new Color(Theme.ORANGE);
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
    String items = "No items.";
    int heightPad = 0;
    SLLNode<Item> node = currentRoom.SeeRoom().seeItemsInRoom().getHead();
    if (node != null) {
      int maxWidth = w - 23;   // keep the magic number in one named place
      StringBuilder sb = new StringBuilder();
      int lineLen = 0;

      while (node != null) {
        String name = node.info.getName();
        if (lineLen == 0) {
          sb.append(name);
          lineLen = name.length();
        } else if (lineLen + 2 + name.length() > maxWidth) {
          sb.append("\n").append(name);
          heightPad++;
          lineLen = name.length();
        } else {
          sb.append(", ").append(name);
          lineLen += 2 + name.length();
        }
        node = node.next;
      }
      items = sb.toString();
    }
    this.RoomInfoWin.drawBg();
    String[] texts = {"Moves left\t"+String.valueOf(player.getMoves()), "Current Room\t"+currentRoom.SeeRoom().toString(), "Items in the Room  "};
    Rect rect = new Rect(0, 0, 1, 1);
    for (int i=0; i<texts.length; i++) {
      rect = new Rect(2, 2+(i*4), w-4, 3);
      if (i == 2)
        rect.h = rect.h+heightPad;
      this.RoomInfoWin.drawBox(rect, focusedItemColor);
      this.RoomInfoWin.print(texts[i], 3, rect.y+1, focusedItemColor);
    }
    this.RoomInfoWin.print(items, 3+texts[2].length(), rect.y+1, orangeColor);
    // this.RoomInfoWin.print("Moves left: "+String.valueOf(player.getMoves()), 2, 1);
    // this.RoomInfoWin.print("Current Room: "+currentRoom.SeeRoom().toString(), 2, 3);
    // this.RoomInfoWin.print("Items in the Room: "+currentRoom.SeeRoom().seeItemsInRoom().toString(), 2, 5);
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
      this.orangeColor.setBgBrightness(1.0f);
    } else {
      this.winColor.setBrightness(0.6f);
      this.focusedItemColor.setBrightness(0.6f);
      this.orangeColor.setBgBrightness(0.6f);
    }
  }
}
