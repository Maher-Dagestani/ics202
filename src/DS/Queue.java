package DS;


public class Queue<T> {
  int size = 0;

  private QNode<T> front;
  private QNode<T> rear;


  public void enqueue(T element) {
    QNode<T> newNode = new QNode<>(element);
    if (isEmpty()) {
      front = newNode;
    } else {
      rear.next = newNode;
    }
    rear = newNode;
    size++;


  }

  public QNode<T> getFront() { return this.front; }
  public T dequeue() {
    if (isEmpty()) {
      return null;
    }
    T element = front.data;
    front = front.next;
    if (front == null) {
      rear = null;
    }
    size--;
    return element;
  }

  public T peek() {
    if (isEmpty()) {
      return null;
    }
    return front.data;
  }

  public boolean isEmpty() {
    return front == null;
  }

}
