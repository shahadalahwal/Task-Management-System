
package assignment3;

public class GenericStack<T> {
    
    private Node<T> top;
    private int size;
    
    public boolean isEmpty(){
        return top == null;
    }
    
    public void push(T data){
        top = new Node(data, top);
        size++;
    }
    
    public T pop(){
        if(isEmpty()){
            return null;
        }
        else{
            T temp = top.getData();
            top = top.getNext();
            size--;
            return temp;
        }
    }
    
    public T peek(){
        if(isEmpty()){
            return null;
        }
        else{
            return top.getData();
        }
    }    
    
    public int size(){
        return size;
    }
    
    
    
    
}
