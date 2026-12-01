package ui;

public interface Widget extends Comparable<Widget> {
  void draw();
  void update(int k) throws Exception;
  void setFocus(boolean x);
 
  @Override
  default int compareTo(Widget other) {
    return 0;
  }
}
