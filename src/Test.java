import java.io.File;

import DS.Graph;
import DS.SLL;
import Player.Mission;
import game.CastleGame;
import game.Data;
import game.InvalidActionException;
import game.Starter;
import leaderboard.Leaderboard;
import objects.CurrentRoom;
import objects.Item;

public class Test {
	public static void main(String[] args) {

		//add more tests here:
		Graph a = new Graph("A");
		Graph b = new Graph("B");
		a.addOpenRoom(b);
		b.addOpenRoom(a);
		CurrentRoom room = new CurrentRoom(a);
		room.move(b);
		if(room.seeOpenRooms().find(a) == false){
			throw new AssertionError("move error");
		}
		Item key = new Item("k1", "key");
		room.addItemToRoom(key);
		if(room.seeItemsInRoom().find(key) == false){
			throw new AssertionError("addItemToRoom error");
		}
		room.takeItem(key);
		if(room.seeItemsInRoom().find(key)){
			throw new AssertionError("takeItem error");
		}

		Graph c = new Graph("C");
		Graph d = new Graph("D");
		c.addOpenRoom(d);
		d.addOpenRoom(c);
		CurrentRoom cdRoom = new CurrentRoom(c);
		Item doorKey = new Item("dk1", "door key");

		cdRoom.lockDoor(d, doorKey);
		if(c.getOpenDoors().find(d) || d.getOpenDoors().find(c)){
			throw new AssertionError("lock error: door still open");
		}
		if(c.getClosedDoors().size() != 1 || d.getClosedDoors().size() != 1){
			throw new AssertionError("lock error: door not closed on both rooms");
		}

		SLL<Item> inventory = new SLL<Item>();
		inventory.addToTail(doorKey);
		cdRoom.openDoor(c.getClosedDoors().get(0), inventory);
		if(!c.getOpenDoors().find(d) || !d.getOpenDoors().find(c)){
			throw new AssertionError("unlock error: door not open on both rooms");
		}
		if(!c.getClosedDoors().isEmpty() || !d.getClosedDoors().isEmpty()){
			throw new AssertionError("unlock error: door still closed on both rooms");
		}
		cdRoom.move(d);
		Starter starter = new Starter();
		Data data = starter.start("test.txt");
		if (data == null || data.getMoves() != 5) {
			throw new AssertionError("starter data error");
		}
		if (!data.getCurrentroom().seeOpenRooms().get(0).toString().equals("Hall")) {
			throw new AssertionError("connect error");
		}
		Mission exitMission = data.getMissions().dequeue();
		if (exitMission == null || !exitMission.getId().equals("Exit")) {
			throw new AssertionError("exit mission error");
		}

		File leaderboardFile = new File("test_leaderboard.txt");
		leaderboardFile.delete();
		Leaderboard leaderboard = new Leaderboard("test_leaderboard.txt");

		testEscape(leaderboard);
		testUndo();
		testUndoUnlock();
		testInvalidActions();
		testMissionGating();
		testCoinEscape(leaderboard);
		testLoss(leaderboard);

		leaderboardFile.delete();
		System.out.println("All tests passed");
	}

	private static void testEscape(Leaderboard leaderboard) {
		CastleGame game = new CastleGame(new File("castle.txt"), "Escape", leaderboard);
		game.move("Hall");
		game.move("Kitchen");
		game.collect("T1");
		game.move("Hall");
		game.move("Library");
		game.move("Study");
		game.collect("K1");
		game.move("Library");
		game.move("Hall");
		game.useItem("K1", "Workshop");
		game.move("Workshop");
		game.collect("K2");
		game.useItem("K2", "Armory");
		game.move("Armory");
		game.collect("S1");
		game.move("Workshop");
		game.move("Hall");
		game.move("Gallery");
		game.useItem("S1", "Exit");
		game.move("Exit");

		if (!game.isWon() || game.isLost()) {
			throw new AssertionError("escape error: game not won");
		}
		if (game.getMoves() != 5 || game.getScore() != 5) {
			throw new AssertionError("escape error: wrong score");
		}
		if (game.getMissionsCompleted() != 5) {
			throw new AssertionError("escape error: missions not complete");
		}
		if (leaderboard.getLeaderboard().get(0).getScore() != 5) {
			throw new AssertionError("leaderboard error: saved moves instead of score");
		}
		System.out.println("Successful escape: moves=" + game.getMoves()
				+ ", score=" + game.getScore() + ", missions="
				+ game.getMissionsCompleted() + "/" + game.getMissions().getSize());
	}

	private static void testUndo() {
		CastleGame game = new CastleGame(new File("castle.txt"), "Undo");
		game.move("Hall");
		game.move("Kitchen");
		game.collect("T1");
		if (game.getActiveMissionIndex() != 1) {
			throw new AssertionError("undo error: mission did not advance");
		}
		game.undo();
		if (game.getActiveMissionIndex() != 0) {
			throw new AssertionError("undo error: mission was not restored");
		}
		if (game.getInventory().getSize() != 0) {
			throw new AssertionError("undo error: item stayed in inventory");
		}
		if (!game.getCurrentRoom().seeItemsInRoom().find(new Item("T1"))) {
			throw new AssertionError("undo error: item did not return to room");
		}
		System.out.println("Undo collection: mission=0, inventory=empty, torch=back in Kitchen");
	}

	private static void testUndoUnlock() {
		CastleGame game = new CastleGame(new File("castle.txt"), "UndoUnlock");
		game.move("Hall");
		game.move("Kitchen");
		game.collect("T1");
		game.move("Hall");
		game.move("Library");
		game.move("Study");
		game.collect("K1");
		game.move("Library");
		game.move("Hall");
		try {
			game.useItem("T1", "Workshop");
			throw new AssertionError("undo unlock error: wrong key was allowed");
		} catch (InvalidActionException e) {
			System.out.println("Invalid wrong item: " + e.getMessage());
		}
		game.useItem("K1", "Workshop");
		try {
			game.useItem("T1", "Workshop");
			throw new AssertionError("undo unlock error: unlocked door reused");
		} catch (InvalidActionException e) {
			System.out.println("Invalid unlocked door: " + e.getMessage());
		}
		if (game.getCurrentRoom().seeClosedRooms().size() != 0) {
			throw new AssertionError("undo unlock error: door did not open");
		}
		game.undo();
		if (game.getCurrentRoom().seeClosedRooms().size() != 1) {
			throw new AssertionError("undo unlock error: door did not relock");
		}
		if (!game.getInventory().has(new Item("K1"))) {
			throw new AssertionError("undo unlock error: key did not return");
		}
		System.out.println("Undo unlock: door=locked again, K1=back in inventory");
	}

	private static void testInvalidActions() {
		CastleGame game = new CastleGame(new File("castle.txt"), "Invalid");
		try {
			game.move("Gallery");
			throw new AssertionError("invalid error: disconnected move was allowed");
		} catch (InvalidActionException e) {
			System.out.println("Invalid move: " + e.getMessage());
		}
		try {
			game.undo();
			throw new AssertionError("invalid error: empty undo was allowed");
		} catch (InvalidActionException e) {
			System.out.println("Invalid undo: " + e.getMessage());
		}
		game.move("Hall");
		try {
			game.move("Workshop");
			throw new AssertionError("invalid error: locked door was allowed");
		} catch (InvalidActionException e) {
			System.out.println("Invalid locked move: " + e.getMessage());
		}
		try {
			game.useItem("K1", "Workshop");
			throw new AssertionError("invalid error: missing item was allowed");
		} catch (InvalidActionException e) {
			System.out.println("Invalid use item: " + e.getMessage());
		}
	}

	private static void testMissionGating() {
		CastleGame game = new CastleGame(new File("castle.txt"), "Gating");
		game.move("Hall");
		game.move("Library");
		game.move("Study");
		int moves = game.getMoves();
		try {
			game.collect("K1");
			throw new AssertionError("gating error: K1 collected too early");
		} catch (InvalidActionException e) {
			System.out.println("Mission gating: " + e.getMessage());
		}
		if (game.getMoves() != moves) {
			throw new AssertionError("gating error: invalid collect used a move");
		}
	}

	private static void testCoinEscape(Leaderboard leaderboard) {
		CastleGame game = new CastleGame(new File("castle.txt"), "Coin", leaderboard);
		game.move("Hall");
		game.move("Kitchen");
		game.move("Cellar");
		game.collect("C1");
		game.move("Kitchen");
		game.collect("T1");
		game.move("Hall");
		game.move("Library");
		game.move("Study");
		game.collect("K1");
		game.move("Library");
		game.move("Hall");
		game.useItem("K1", "Workshop");
		game.move("Workshop");
		game.collect("K2");
		game.useItem("K2", "Armory");
		game.move("Armory");
		game.collect("S1");
		game.move("Workshop");
		game.move("Hall");
		game.move("Gallery");
		game.useItem("S1", "Exit");
		game.move("Exit");

		if (!game.isWon() || game.getScore() != 12) {
			throw new AssertionError("coin escape error: wrong score");
		}
		if (leaderboard.getLeaderboard().get(0).getScore() != 12) {
			throw new AssertionError("coin leaderboard error: coin bonus missing");
		}
		System.out.println("Coin escape: moves=" + game.getMoves()
				+ ", score=" + game.getScore() + " (10 coin bonus)");
		game.displayLeaderboard();
	}

	private static void testLoss(Leaderboard leaderboard) {
		CastleGame game = new CastleGame(new File("test.txt"), "Loss", leaderboard);
		game.move("Hall");
		game.move("Entrance");
		game.move("Hall");
		game.move("Entrance");
		game.move("Hall");
		if (!game.isLost() || game.isWon()) {
			throw new AssertionError("loss error: game did not end after 5 moves");
		}
		System.out.println("Running out of moves: lost=" + game.isLost() + ", moves=" + game.getMoves());
	}
}
