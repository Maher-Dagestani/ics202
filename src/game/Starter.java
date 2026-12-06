package game;

import java.io.File;

import DS.Graph;
import DS.Queue;
import DS.SLL;
import DS.SLLNode;
import Player.Mission;
import objects.ClosedDoor;
import objects.CurrentRoom;
import objects.Item;
import utils.FileHandler;

public class Starter{


	SLL<Graph> rooms = new SLL<Graph>();
	SLL<Item> items = new SLL<>();
	Queue<Mission> missions = new Queue<Mission>();
	Integer moves = null;
	CurrentRoom  currentRoom = null;
	int line = 0;
	Graph exit = null;


public Data start(String fileName) throws InvalidCastleFileException {
	if (fileName == null || !new File(fileName).isFile()) {
		throw new InvalidCastleFileException("Castle file (" + fileName + ") was not found.");
	}
	FileHandler f = new FileHandler(fileName);
	while (f.hasNext()) {
		//this one gets the first word (ROOM, CONNECT, ITEM, MISSION, START, MOVES, EXIT)
		String token = f.next();
		line = f.getLine();


		if(token.equals("ROOM")){
			String room = nextField(f);
			if(tokenChecker(room) || room == null){
				throw new InvalidCastleFileException("error near line " + line + ": no room is provided");
			}
			if(findRoom(room) != null){
				throw new InvalidCastleFileException("error near line " + line + ": room " + room + " is declared twice");
			}
			rooms.addToTail(new Graph(room));
			checkNoExtra(f);
		}

		else if(token.equals("CONNECT")){
			Item lock = null;
			String room1Name = nextField(f);
			String room2Name = nextField(f);
			Graph room1 = findRoom(room1Name);
			Graph room2 = findRoom(room2Name);
			String maybeKey = f.peek();
			if(maybeKey != null && f.peekLine() == line && tokenChecker(maybeKey) == false){
				String keyId = nextField(f);
				if (keyId == null || keyId.isEmpty()) {
					throw new InvalidCastleFileException("near line " + line + ": a locked door needs an item id");
				}
				lock = new Item(keyId);
			}

			//check both rooms acually exist
			if(room1 == null){
				throw new InvalidCastleFileException("near line " + line + ": you entered the room " + room1Name + " which does not exist");
			}

			if(room2 == null){
				throw new InvalidCastleFileException("near line " + line + ": you entered the room " + room2Name + " which does not exist");
			}

			if(room1 == room2){
				throw new InvalidCastleFileException("near line " + line + ": a room cannot connect to itself");
			}

			//in case path is not locked
			if(lock == null){
				room1.addOpenRoom(room2);
				room2.addOpenRoom(room1);
			}
			//in case it is locked
			else{
				room1.addClosedRoom(new ClosedDoor(room2, lock));
                                room2.addClosedRoom(new ClosedDoor(room1, lock));
			}
			checkNoExtra(f);
		}

		else if(token.equals("ITEM")){
			//this creates an new item using id and name
			String id = nextField(f);
			Item item = new Item(id, nextField(f));
			Graph room = findRoom(nextField(f));
			if(room == null){
				throw new InvalidCastleFileException("near line " + line + ": the item room does not exist [" + room + "]");
			}
			if(findItem(id) != null){
				throw new InvalidCastleFileException("near line " + line + ": item " + id + " is declared twice");
			}
      items.addToTail(item);
			room.addItem(item);
			checkNoExtra(f);
		}
		else if(token.equals("MISSION")){
			String typeToken = nextField(f);
			if(!"COLLECT".equals(typeToken) && !"REACH".equals(typeToken)){
				throw new InvalidCastleFileException("error near line " + line + ": mission must be COLLECT or REACH only, you entered: " + typeToken);
			}

			String id = nextField(f);
			if(tokenChecker(id) || id == null){
			throw new InvalidCastleFileException("error near line " + line + ": no mission id is provided");
			}


			Mission.TYPE type = Mission.TYPE.valueOf(typeToken);
      if (type == Mission.TYPE.COLLECT) {
        Item item = findItem(id);
        if (item != null)
          missions.enqueue(new Mission(type, id, item));
        else 
          throw new InvalidCastleFileException("No Item with id "+id+" in the file.");
      } else {
        if (findRoom(id) == null)
          throw new InvalidCastleFileException("No Room with name "+id+" in the file.");
        missions.enqueue(new Mission(type, id));
      }
			checkNoExtra(f);

			}



		else if(token.equals("START")){
			Graph room = findRoom(nextField(f));
			if (room == null){
				throw new InvalidCastleFileException("error near line "+ line + ": start room does not exist");
			}
			if (currentRoom != null){
				throw new InvalidCastleFileException("error near line "+ line + ": START is declared twice");
			}
			currentRoom = new CurrentRoom(room);
			checkNoExtra(f);
		}



                else if(token.equals("MOVES")){

			if (moves != null){
				throw new InvalidCastleFileException("error near line " + line + ": MOVES is declared twice");
			}
			String movesToken = nextField(f);
			try{
				moves = Integer.parseInt(movesToken);
			}
			catch(Exception e){
				throw new InvalidCastleFileException("error near line " + line + ": MOVES must be a number, you entered: " + movesToken);
			}
			if(moves <= 0){
				throw new InvalidCastleFileException("error near line " + line + ": MOVES must be greater than 0");
			}
			checkNoExtra(f);
               	}

    else if(token.equals("EXIT")){
      Graph room = findRoom(nextField(f));
      if (room == null){
        throw new InvalidCastleFileException("error near line " + line + ": exit room does not exist");
      }
      if (exit != null){
        throw new InvalidCastleFileException("error near line " + line + ": EXIT is declared twice");
      }
      exit = room;
      checkNoExtra(f);
    }
		else{
			throw new InvalidCastleFileException("near line " + line + ", " + token + " is not a known command");
		}
	}

	//check first
	if(exit == null){
		throw new InvalidCastleFileException("you did not add an EXIT, you must add an exit at the end like [EXIT, any-room]");
	}
	if(currentRoom == null){
		throw new InvalidCastleFileException("you did not add a START, you must add a START room, for example START, any-room");
	}
	if(moves == null){
		throw new InvalidCastleFileException("you did not add MOVES, you must add a specific number of MOVES, for example MOVES, 25");
	}

	//every locked door must name a key that is actually declared in the file
	for (int i = 0; i < rooms.getSize(); i++) {
		Graph room = rooms.get(i);
		SLL<ClosedDoor> closed = room.getClosedDoors();
		for (int j = 0; j < closed.getSize(); j++) {
			String keyId = closed.get(j).getKey().getId();
			if (findItem(keyId) == null) {
				throw new InvalidCastleFileException("locked door to " + closed.get(j).getRoom()
						+ " uses key " + keyId + ", but no ITEM with that id exists");
			}
		}
	}

	//now send the data
	Data data = new Data(currentRoom, missions, moves, items, exit);
	return data;
}

	//read one field that must be on the same line as the record command
	private String nextField(FileHandler f){
		String value = f.next();
		if (value == null || f.getLine() != line) {
			throw new InvalidCastleFileException("error near line " + line + ": a field is missing");
		}
		return value;
	}

	//a record may not have unused tokens at the end of its line
	private void checkNoExtra(FileHandler f){
		if (f.peek() != null && f.peekLine() == line) {
			throw new InvalidCastleFileException("error near line " + line + ": unexpected token " + f.peek());
		}
	}

	//check if the token is valaid, return true if token is the first in line (ROOM, CONNECT, etc)
	private boolean tokenChecker(String token){

		if (token == null) {
			return false;
		}
		//a short if statment
		if (token.equals("ROOM") || token.equals("CONNECT") || token.equals("ITEM")
    || token.equals("MISSION") || token.equals("START") || token.equals("MOVES")
    || token.equals("EXIT")) {
			return true;
		}
		return false;
	}


	private Graph findRoom(String roomString){
		SLLNode<Graph> node = rooms.getHead();
		while (node != null) {
			if (node.info.toString().equals(roomString)) {
				return node.info;
			}
			node = node.next;
		}
		return null;
	}

	private Item findItem(String id){
		SLLNode<Item> node = items.getHead();
		while (node != null) {
			if (node.info.getId().equals(id))
				return node.info;
			node = node.next;
		}
		return null;
	}

}
