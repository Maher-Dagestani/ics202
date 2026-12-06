/* 
   Usage:
     FileHandler f = new FileHandler("filename");
     while (f.hasNext()) {
       String token = f.next();
     }

     f.write("Hello\n", false);
     write(Data, true if add to the file, false if rewrite the whole file)
*/

package utils;

import DS.Queue;
import java.io.File;
import java.io.FileWriter;
import java.io.FileNotFoundException;
import java.io.IOException;
import java.util.Scanner;
import java.nio.file.Files;
import java.nio.file.Path;

public class FileHandler {
  private File file;
  private String filename;
  private Queue<String> tokens;
  private Queue<Integer> lines;
  private int lastLine;

  public FileHandler(String filename) {
    this(filename, true);
  }

  public FileHandler(String filename, boolean printError) {
    this.file = new File(filename);
    this.filename = filename;
    this.tokens = new Queue<>();
    this.lines = new Queue<>();
    this.lastLine = 0;

    try (Scanner reader = new Scanner(this.file)) {
      int lineNumber = 0;
      while (reader.hasNextLine()) {
        String line = reader.nextLine();
        lineNumber++;
        String stripped = line.strip();
        if (stripped.isEmpty() || stripped.startsWith("#"))
          continue;
        int st = 0;
        int end = line.indexOf(',');
        while (end != -1) {
          String token = line.substring(st, end);
          tokens.enqueue(token.strip());
          lines.enqueue(lineNumber);
          st = end + 1;
          end = line.indexOf(',', st);
        }
        tokens.enqueue(line.substring(st, line.length()).strip());
        lines.enqueue(lineNumber);

      }
    } catch (FileNotFoundException e) {
      if (printError)
        System.out.printf("File (%s) not found.\n", filename);
    }
  }

  public String next() {
    Integer line = lines.dequeue();
    lastLine = line == null ? 0 : line;
    return tokens.dequeue();
  }
  public String peek() { return tokens.peek(); }
  public int peekLine() {
    Integer line = lines.peek();
    return line == null ? -1 : line;
  }
  public int getLine() { return lastLine; }
  public boolean hasNext() { return !tokens.isEmpty(); }
  public boolean isFileEmpty() { return file.length() == 0; }
  public static boolean isFileExist(String file) {
    Path path = Path.of(file);
    return Files.exists(path);
  }
  public void write(String text, boolean append) {
    try {
      FileWriter writer = new FileWriter(this.filename, append);
      writer.write(text);
      writer.close();
    } catch(IOException e) {
      System.out.println("Couldn't write to the leaderboard.");
    }
  }
}
