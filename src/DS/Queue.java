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

  public Queue<T> copy() {
    Queue<T> result = new Queue<>();
    QNode<T> n = front;
    while (n != null) {
      result.enqueue(n.data);
      n = n.next;
    }
    return result;
  }

  public void addToHead(T element) {
    QNode<T> q = new QNode<>(element);
    if (front != null) {
      if (front.next != null) {
        QNode<T> n = front;
        front = q;
        front.next = n;
      }
    }
    front = q;
  }

  public int getSize() { return size; }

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

  public T get(int idx) {
    int i=0;
    QNode<T> n = front;
    while (n != null) {
      if (i == idx)
        return n.data;
      n = n.next;
      i++;
    }
    return null;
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
