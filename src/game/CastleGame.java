package game;

import java.io.File;

import DS.Graph;
import DS.Queue;
import DS.SLL;
import DS.SLLNode;
import Player.Inventory;
import Player.Mission;
import Player.Player;
import leaderboard.Leaderboard;
import leaderboard.LeaderboardPlayer;
import objects.Action;
import objects.ClosedDoor;
import objects.CurrentRoom;
import objects.Item;

/**
 * The public game controller. It owns one player's game and is the single
 * place where the rules are applied. The UI only asks for actions and reads
 * the current state, so the game can also be played without the terminal UI.
 */
public class CastleGame {
  private final Data data;
  private final Player player;
  private final Leaderboard leaderboard;
  private boolean won;

  public CastleGame(File castleFile, String playerName) throws InvalidCastleFileException {
    this(castleFile, playerName, new Leaderboard());
  }

  public CastleGame(File castleFile, String playerName, Leaderboard leaderboard)
      throws InvalidCastleFileException {
    if (castleFile == null) {
      throw new InvalidCastleFileException("No castle file was provided.");
    }
    if (!castleFile.isFile()) {
      throw new InvalidCastleFileException("Castle file (" + castleFile.getPath() + ") was not found.");
    }

    Data loaded;
    try {
      loaded = new Starter().start(castleFile.getPath());
    } catch (InvalidCastleFileException e) {
      throw e;
    } catch (RuntimeException e) {
      throw new InvalidCastleFileException(e.getMessage(), e);
    }

    this.data = loaded;
    this.player = new Player(playerName, data.getCurrentroom(), data.getMissions(),
        data.getMoves(), data.getExit());
    this.leaderboard = leaderboard;
    this.won = false;
  }

  /* ------------------------------ actions ------------------------------ */

  /** Move to a connected room through an unlocked door. */
  public void move(String roomName) throws InvalidActionException {
    checkRunning();

    Graph target = findOpenRoom(roomName);
    if (target == null) {
      if (findClosedDoor(roomName) != null) {
        throw new InvalidActionException("The door to " + roomName + " is locked.");
      }
      throw new InvalidActionException(roomName + " is not connected to " + currentRoomName() + ".");
    }

    if (target.equals(player.getExit()) && !player.isExitAllowed()) {
      throw new InvalidActionException("First you must " + player.getCurrentMissionText());
    }

    player.addAction(Action.move(currentRoom().SeeRoom(), target));
    currentRoom().move(target);
    player.decreaseMoves();

    if (target.equals(player.getExit())) {
      player.completeActiveMission();
      addScore(player.getName(), player.getScore());
      won = true;
    }
  }

  /** Move an item from the current room into the inventory. */
  public void collect(String itemId) throws InvalidActionException {
    checkRunning();

    Item item = findRoomItem(itemId);
    if (item == null) {
      throw new InvalidActionException("There is no item " + itemId + " in " + currentRoomName() + ".");
    }

    int missionIndex = player.missionIndexOfItem(itemId);
    int active = player.getActiveMissionIndex();
    if (missionIndex != -1 && missionIndex != active) {
      throw new InvalidActionException("The room is too dark. Current mission: "
          + player.getCurrentMissionText());
    }

    boolean completesMission = missionIndex != -1 && missionIndex == active;
    player.addAction(Action.collect(currentRoom().SeeRoom(), item, active, completesMission));
    player.collectItem(item);
    currentRoom().SeeRoom().takeItem(item);
    if (completesMission) {
      player.completeActiveMission();
    }
  }

  /** Use an inventory item to unlock the door to a connected room. */
  public void useItem(String itemId, String roomName) throws InvalidActionException {
    checkRunning();

    ClosedDoor closed = findClosedDoor(roomName);
    if (closed == null) {
      if (findOpenRoom(roomName) != null) {
        throw new InvalidActionException("The door to " + roomName + " is already unlocked.");
      }
      throw new InvalidActionException(roomName + " is not connected to " + currentRoomName() + ".");
    }

    Item item = findInventoryItem(itemId);
    if (item == null) {
      throw new InvalidActionException("You do not have item " + itemId + ".");
    }
    if (!item.isEqual(closed.getKey())) {
      throw new InvalidActionException("Item " + itemId + " cannot unlock the door to " + roomName + ".");
    }

    player.addAction(Action.unlock(currentRoom().SeeRoom(), closed.getRoom(), item));
    currentRoom().openDoor(closed, player.getInventory().getItems());
    player.decreaseMoves();
    player.getInventory().delete(item);
  }

  /** Reverse the most recent successful action. Undo itself costs one move. */
  public void undo() throws InvalidActionException {
    checkRunning();
    if (!player.undo()) {
      throw new InvalidActionException("Nothing to undo.");
    }
  }

  /* ------------------------------ display ------------------------------ */

  public void showInventory() {
    Inventory inventory = player.getInventory();
    if (inventory.getSize() == 0) {
      System.out.println("Inventory: empty");
      return;
    }

    System.out.println("Inventory:");
    SLLNode<Item> node = inventory.getItems().getHead();
    while (node != null) {
      System.out.println("  " + node.info.getId() + " - " + node.info.getName());
      node = node.next;
    }
  }

  public void showMissions() {
    Queue<Mission> missions = player.getMissions();
    System.out.println("Missions:");
    for (int i = 0; i < missions.getSize(); i++) {
      System.out.println("  [" + player.getMissionStatus(i) + "] " + missions.get(i));
    }
  }

  public void addScore(String playerName, int score) {
    leaderboard.addPlayer(playerName, score);
  }

  public void displayLeaderboard() {
    SLL<LeaderboardPlayer> list = leaderboard.getLeaderboard();
    System.out.println("Rank Name Score");
    SLLNode<LeaderboardPlayer> node = list.getHead();
    int previousScore = Integer.MIN_VALUE;
    int rank = 0;
    int index = 0;
    while (node != null) {
      LeaderboardPlayer record = node.info;
      if (index == 0 || record.getScore() != previousScore) {
        rank = index + 1;
      }
      previousScore = record.getScore();
      System.out.println(rank + " " + record.getName() + " " + record.getScore());
      node = node.next;
      index++;
    }
  }

  /* ------------------------------- state ------------------------------- */

  public boolean isWon() { return won; }
  public boolean isLost() { return !won && player.getMoves() <= 0; }
  public int getScore() { return player.getScore(); }

  public boolean canUndo() { return !won && !player.getActions().isEmpty(); }
  public Action peekUndo() { return player.getActions().peek(); }

  public CurrentRoom getCurrentRoom() { return player.getCurrentRoom(); }
  public Player getPlayer() { return player; }
  public Inventory getInventory() { return player.getInventory(); }
  public Queue<Mission> getMissions() { return player.getMissions(); }
  public SLL<Item> getItems() { return data.getItems(); }
  public Leaderboard getLeaderboard() { return leaderboard; }

  public String getName() { return player.getName(); }
  public int getMoves() { return player.getMoves(); }
  public int getStartingMoves() { return player.getStartingMoves(); }
  public int getActiveMissionIndex() { return player.getActiveMissionIndex(); }
  public int getMissionsCompleted() { return player.getMissionsCompleted(); }
  public String getMissionStatus(int index) { return player.getMissionStatus(index); }
  public String getCurrentMissionText() { return player.getCurrentMissionText(); }
  public Graph getExit() { return player.getExit(); }

  /* ------------------------------ helpers ------------------------------ */

  private CurrentRoom currentRoom() {
    return player.getCurrentRoom();
  }

  private String currentRoomName() {
    return currentRoom().SeeRoom().toString();
  }

  private void checkRunning() {
    if (won) {
      throw new InvalidActionException("The game is already over.");
    }
  }

  private Graph findOpenRoom(String roomName) {
    SLLNode<Graph> node = currentRoom().seeOpenRooms().getHead();
    while (node != null) {
      if (node.info.toString().equals(roomName)) {
        return node.info;
      }
      node = node.next;
    }
    return null;
  }

  private ClosedDoor findClosedDoor(String roomName) {
    SLLNode<ClosedDoor> node = currentRoom().seeClosedRooms().getHead();
    while (node != null) {
      if (node.info.getRoom().toString().equals(roomName)) {
        return node.info;
      }
      node = node.next;
    }
    return null;
  }

  private Item findInventoryItem(String itemId) {
    SLLNode<Item> node = player.getInventory().getItems().getHead();
    while (node != null) {
      if (node.info.getId().equals(itemId)) {
        return node.info;
      }
      node = node.next;
    }
    return null;
  }

  private Item findRoomItem(String itemId) {
    SLLNode<Item> node = currentRoom().seeItemsInRoom().getHead();
    while (node != null) {
      if (node.info.getId().equals(itemId)) {
        return node.info;
      }
      node = node.next;
    }
    return null;
  }
}
