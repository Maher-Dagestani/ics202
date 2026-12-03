package DS;

public class QNode<T> {
  public T data;
  public QNode<T> next;

  public QNode(T data) {
    this.data = data;
    this.next = null;
  }
}
