package game;

import DS.Graph;
import DS.Queue;
import DS.SLL;
import Player.Mission;
import objects.CurrentRoom;
import objects.Item;

public class Data{
	CurrentRoom currentroom;
	Queue<Mission> missions;
	SLL<Item> items;
	int moves;
  Graph exit;




	public Data(CurrentRoom currentroom, Queue<Mission> missions, int moves, SLL<Item> items, Graph exit) {
        	this.currentroom = currentroom;
        	this.missions = missions;
       		this.moves = moves;
       		this.items = items;
          this.exit = exit;
  	 }

    	public CurrentRoom getCurrentroom() {
        	return currentroom;
    	}

    	public Queue<Mission> getMissions() {
        	return missions;
    	}

    	public int getMoves() {
        	return moves;
    	}

      public SLL<Item> getItems() {
          return items;
      }

      public Graph getExit() {
          return this.exit;
      }



}
