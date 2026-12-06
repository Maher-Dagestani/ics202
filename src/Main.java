import DS.Graph;
import DS.Queue;
import DS.SLL;
import Player.Mission;
import Player.Player;
import game.Data;
import game.Starter;
import objects.ClosedDoor;
import objects.CurrentRoom;
import objects.Item;
import ui.UI;
import utils.Term;
import ui.Theme;

public class Main {
	public static void main(String[] args) throws Exception {


    Term terminal = new Term();
    boolean running = true;
    while (running) {
      UI ui = new UI(terminal);
      //take this from the user input at the start as the ducument says, so change it in the future
      String fileName = ui.getFilename();
      // String fileName = "castle.txt";


      Data data = null;
      try{
        //this starts and load the data from the .txt file
        Starter starter = new Starter();
        data = starter.start(fileName);
      }
      //integrate this with the ui [currently its a normal print] this should not crash our program
      catch(Exception e){
        System.out.println(e.getMessage());
      }

      //use this to move the player in the map, take items, and more.
      //IMPORTANT: please read the comment in CurrentRoom.java class
      CurrentRoom currentRoom = data.getCurrentroom();

      //this is a Queue that includes all the tasks the player has. i used your mession class
      //dequeue and u get the messions from first to last
      Queue<Mission> missions = data.getMissions();
      SLL<Item> items = data.getItems();
      Graph exit = data.getExit();

      //this is the moves the player has
      int moves = data.getMoves();

      String name = ui.getName();
      // if (name == null) {
      //   System.exit(0);
      // }
      Player player = new Player("name", currentRoom, missions, moves, exit);
      // for (int i = 1; i <= 24; i++) {
      // player.collectItem(new Item("S1", "Iron Key"));
      // }

      if (ui.loop(player, currentRoom, items) == 0) {
        break;
      }
    }
    //
    // currentRoom.move(currentRoom.seeOpenRooms().get(0));
    // currentRoom.move(currentRoom.seeOpenRooms().get(1));
    // viewDoors(currentRoom);
  }
}
