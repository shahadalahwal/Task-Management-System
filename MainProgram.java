
package assignment3;
import java.util.ArrayList;
import java.io.*;
import java.util.Scanner;
public class MainProgram {
    
    private static TaskQueue regularQ = new TaskQueue();
    private static TaskQueue urgentQ = new TaskQueue();
    private static TaskStack pausedS = new TaskStack();
    private static Task activeTask;
    private static ArrayList<Task> allTasks = new ArrayList<>();
    private static int nextId = 1;
    
    public static void main(String[] args) throws Exception{
        
        File inputFile = new File("sim.txt");
        
        if(!(inputFile.exists())){
            System.out.println("The file does not exist. "); // a print statement just incase the file does not exist
            System.exit(0);
        }
        
        Scanner input = new Scanner(inputFile);
        
        while(input.hasNext()){
            
            String read = input.nextLine();
            commandParser(read); // every line read will be sent to the commanParser method
            
        }
        
        input.close();
        
        
        
        
    }
    
    public static void commandParser(String command){
        
        if(command.startsWith("ADD")){
            String[] word = command.split("[\"\"]");  // i took the sentence that stated with the word add and removed the comment around the name
            String name = word[1];
            int id = Integer.parseInt(word[2].trim()); // then separated them and put each in their own variables 
            addTask(name, id);
            
        }        
        else if(command.matches("START")){
            processNext();
        }
        else if(command.matches("RESUME")){
            resumeTask();
        }
        else if(command.matches("PAUSE")){
            pauseTask(false);
        } 
        else if(command.matches("COMPLETE")){
            completeTask();
        }   
        else if(command.matches("STATS")){
            displayStats();
        } 
        else{
           System.out.println("[Error] Invalid commandencountered: \"" + command + "\" — command not recognized");
        }
        
    }
    
    public static void addTask(String name , int id){
            Task task = new Task(nextId, name, Status.PENDING);
            allTasks.add(task);
            
        if(id == 1){
            regularQ.enqueue(task);
            System.out.println("[ADD] Task #" + nextId + " \"" + name + "\" added to regular queue." ); // if the id is 1 then we add it to the regularQ
            nextId++;
        }
        else if(id == 2){
            urgentQ.enqueue(task);
            System.out.println("[ADD] Task #" + nextId + " \"" + name + "\" added to urgent queue." ); // and if the id is 2 then we add it to the urgentQ
            nextId++;
            pauseTask(id == 2); // which will be true
            processNext(); // if the task was urgent we send it to the processNext method
        }
            
    }
    
    public static void processNext(){
        
        if(activeTask != null){
            System.out.println("[START] Already in progress: #" + activeTask.getId() + " \"" + activeTask.getName() + "\" ." ); // we can't work on something else if there is still another task or even the same task is in the activeTask so we print this statment
            return;
        }
        else if(!(urgentQ.isEmpty())){ // first thing we check is the urgentQ and then the rest 
            Task task = urgentQ.dequeue(); 
            task.setStatus(Status.IN_PROGRESS); // change the status to in_progress
            activeTask = task;
            System.out.println("[START] Now in progress: #" + activeTask.getId() + " \"" + activeTask.getName() + "\" ." );
            
            if(urgentQ.isEmpty()) // if the urgentQ was empty we reumse the tasks found in the resumeTask method
                resumeTask();
        }
        else if(!(pausedS.isEmpty())){
            Task task = pausedS.pop();
            task.setStatus(Status.IN_PROGRESS);
            activeTask = task;   
            System.out.println("[START] Now in progress: #" + activeTask.getId() + " \"" + activeTask.getName() + "\" ." );
        }
        else if(!(regularQ.isEmpty())){
            Task task = regularQ.dequeue();
            task.setStatus(Status.IN_PROGRESS);
            activeTask = task;   
            System.out.println("[START] Now in progress: #" + activeTask.getId() + " \"" + activeTask.getName() + "\" ." );
        }else
             System.out.println("[START] No tasks available.");
        
        
        
            
        
    }
    
    public static void pauseTask(boolean urgentTask){
        if(activeTask != null){  // if the activeTask is not null then we pause the task and change it's status and we push it to the pauseS stack
          activeTask.setStatus(Status.PAUSED);
          pausedS.push(activeTask);
          if(urgentTask) 
                System.out.println("[PREEMPT] Active task paused due to urgent arrival: #" + activeTask.getId() + " \"" + activeTask.getName() + "\" is pushed to stack." ); // only if it was an urgent task
          else
                System.out.println("[PAUSE] Paused: #" + activeTask.getId() + " \"" + activeTask.getName() + "\" is pushed to stack." );
          
          activeTask = null;
          
        }
        else{
            System.out.println("[PAUSE] No active task to pause. "); 
        }
            
    }
    
    public static void resumeTask(){ 
        if(activeTask == null){   // if the activeTask is null then we check is the pausedS is empty
            
            if(!(pausedS.isEmpty())){ // if the pausedS is not empty then we pop the task and change it's status to in_progress and we resume the task
            Task task = pausedS.pop();
            task.setStatus(Status.IN_PROGRESS);
            activeTask = task;
            System.out.println("[RESUME] Resumed: #" + activeTask.getId() + " \"" + activeTask.getName() + "\"");
            }else
                System.out.println("[RESUME] No paused tasks to resume.");
        
        }else 
            return; 
        
    }
    
    public static void completeTask(){
        if(activeTask != null){ // if there is still a task in the activeTask then we change the status of the task to completed and make the activeTask null
            activeTask.setStatus(Status.COMPLETED);
            System.out.println("[COMPLETE] Completed: #" + activeTask.getId() + " \"" + activeTask.getName() + "\"");
            activeTask = null;
        }
    }
    
    public static void displayStats(){
        ArrayList<String> pending = new ArrayList<>(); // created 4 String arraylists to store the name and id of the task
        int pend = 0;
        ArrayList<String> inProgress = new ArrayList<>();
        int prog = 0;
        ArrayList<String> paused = new ArrayList<>();
        int pause = 0;
        ArrayList<String> completed = new ArrayList<>();
        int complete = 0;
        
        for(int i=0; i < allTasks.size() ; i++){ // made a for loop so that i can save each task in a separate arraylist
            if(allTasks.get(i).getStatus() == Status.PENDING){
                String id = String.valueOf(allTasks.get(i).getId()); // converted the Id to a string so that I can concatenate it with the name and store them both in the arraylist
                pending.add("#"+id + " \""+allTasks.get(i).getName()+ "\"");// here i concatenated both the Id and the name for the task that is being pended and stored them in the pending arraylist
                pend++; // incremented the count everytime the status appears pending 
            }
            else if(allTasks.get(i).getStatus() == Status.IN_PROGRESS){
                String id = String.valueOf(allTasks.get(i).getId()); 
                inProgress.add("#"+id + " \""+allTasks.get(i).getName()+ "\"");
                prog++;
            }
            else if(allTasks.get(i).getStatus() == Status.PAUSED){
                String id = String.valueOf(allTasks.get(i).getId());
                paused.add("#"+id + " \""+allTasks.get(i).getName()+ "\"");
                pause++;
            }
            else if(allTasks.get(i).getStatus() == Status.COMPLETED)  { 
                String id = String.valueOf(allTasks.get(i).getId());
                completed.add("#"+id + " \""+allTasks.get(i).getName()+ "\"");
                complete++;
            }
        }
        
        System.out.println("[STATS]");
        System.out.println("------------------------------------");

        System.out.println("Pending: " + pending);
        System.out.println("In Progress: "+  inProgress);
        System.out.println("Paused: "+paused);
        System.out.println("Completed: "+completed);
        System.out.println("Counts — pending=" +pend + ", in_progress=" + prog + ", paused=" + pause + ", completed=" + complete + " | urgentQ=" + urgentQ.size()
        + ", regularQ=" + regularQ.size() + ", pausedS=" + pausedS.size());
        
        System.out.println("------------------------------------");
        
    }
    
}
