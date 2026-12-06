package game;

/**
 * Raised when the castle file cannot be loaded or does not follow the
 * format described in the project appendix.
 */
public class InvalidCastleFileException extends RuntimeException {
  public InvalidCastleFileException(String message) {
    super(message);
  }

  public InvalidCastleFileException(String message, Throwable cause) {
    super(message, cause);
  }
}
