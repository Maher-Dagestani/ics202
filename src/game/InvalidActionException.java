package game;

/**
 * Raised when the player asks for an action that is not allowed by the
 * current state of the game. The message is written for the player.
 */
public class InvalidActionException extends RuntimeException {
  public InvalidActionException(String message) {
    super(message);
  }
}
