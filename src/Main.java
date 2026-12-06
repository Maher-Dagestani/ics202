import java.io.File;

import game.CastleGame;
import game.InvalidCastleFileException;
import ui.UI;
import utils.Term;

public class Main {
	public static void main(String[] args) throws Exception {


    Term terminal = new Term();
    boolean running = true;
    while (running) {
      UI ui = new UI(terminal);
      //take this from the user input at the start as the ducument says, so change it in the future
      String fileName = ui.getFilename();
      String name = ui.getName();

      CastleGame game;
      try {
        //this starts and load the data from the .txt file
        game = new CastleGame(new File(fileName), name);
      }
      catch (InvalidCastleFileException e) {
        String message = e.getMessage();
        ui.showMessage(message == null ? "Invalid castle file." : message);
        continue;
      }

      if (ui.loop(game) == 0) {
        break;
      }
    }
  }
}
