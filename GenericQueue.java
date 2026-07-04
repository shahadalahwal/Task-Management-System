
package assignment3;

public class GenericQueue <T> {
    
    private Node<T> head;
    private Node<T> tail;
    private int size;
    
    public boolean isEmpty(){
        return head == null;
    }
    
    public void enqueue(T data){
        if(isEmpty()){
            head = new Node<T> (data, head);
            tail = head;
        }else{
            tail.setNext(new Node<T> (data, tail.getNext()));
            tail = tail.getNext();
        }
        
        size++;
    }
    
    public T dequeue(){
        
        if(isEmpty()){
            return null;
        }
 
        T data = head.getData();
        if(head.getNext() == null){
            head = head.getNext();
            tail = tail.getNext();
        }else
            head = head.getNext();
        
        size--;
        return data;

    }
    
    public T peek(){
        if(isEmpty())
            return null;
        else
            return head.getData();
    }
    
    public int size(){
        return size;
    }
}
