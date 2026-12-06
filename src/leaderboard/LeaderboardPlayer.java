package leaderboard;

public class LeaderboardPlayer implements Comparable<LeaderboardPlayer> {
  private String name;
  private int score;

  public LeaderboardPlayer(String name, int score) {
    this.name = name;
    this.score = score;
  }

  public String getName() { return this.name; }
  public int getScore() { return this.score; }

  public void setScore(int score) { this.score = score; }

  public boolean equals(LeaderboardPlayer player) {
    return this.name.equals(player.getName());
  }

  /** Highest score first; equal scores are ordered alphabetically by name. */
  @Override 
  public int compareTo(LeaderboardPlayer player) {
    int byScore = Integer.compare(player.getScore(), this.score);
    if (byScore != 0)
      return byScore;
    return this.name.compareTo(player.getName());
  }
}
