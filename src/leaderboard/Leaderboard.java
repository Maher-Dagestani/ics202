package leaderboard;

import DS.SLL;
import DS.SLLNode;
import utils.FileHandler;

public class Leaderboard {
  private SLL<LeaderboardPlayer> leaderboardList;
  private FileHandler leaderboard;
  private String filename;

  public Leaderboard() {
    this("leaderboard.txt");
  }

  public Leaderboard(String filename) {
    this.filename = filename;
    this.leaderboard = new FileHandler(filename, false);
    this.leaderboardList = new SLL<>();
    if (!FileHandler.isFileExist(filename)) 
      this.leaderboard.write("", false);
    
    if (leaderboard.isFileEmpty()) return;

    while (leaderboard.hasNext()) {
      try {
        String name = leaderboard.next();
        int score = Integer.parseInt(leaderboard.next());

        leaderboardList.addToTail(new LeaderboardPlayer(name, score));  
      } catch(Exception e) {
        System.out.println("Error occured in the leaderboard file.");
      }
    }
    leaderboardList.sort();
  }
  
  public SLL<LeaderboardPlayer> getLeaderboard() { return leaderboardList; }

  /** Record one escape. The same name may appear more than once. */
  public void addPlayer(String name, int score) {
    leaderboardList.addToTail(new LeaderboardPlayer(name, score));
    leaderboardList.sort();
    this.saveFile();
  }

  public void saveFile() {
    this.leaderboard.write("", false);
    SLLNode<LeaderboardPlayer> node = getLeaderboard().getHead();
    while (node != null) {
      String text = node.info.getName() + "," + node.info.getScore()+"\n";
      this.leaderboard.write(text, true);
      node = node.next;
    }
  }
}
