import java.util.*;

// Task class
class Task {
    int id;
    String name;
    boolean isCompleted;

    Task(int id, String name) {
        this.id = id;
        this.name = name;
        this.isCompleted = false;
    }
}

public class Main {
    public static void main(String[] args) {

        Scanner sc = new Scanner(System.in);
        ArrayList<Task> tasks = new ArrayList<>();

        int id = 1;

        while (true) {
            System.out.println("\n===== TO-DO LIST MENU =====");
            System.out.println("1. Add Task");
            System.out.println("2. View Tasks");
            System.out.println("3. Exit");
            System.out.print("Enter choice: ");

            int choice = sc.nextInt();
            sc.nextLine(); // clear buffer

            switch (choice) {

                case 1:
                    System.out.print("Enter task name: ");
                    String name = sc.nextLine();

                    tasks.add(new Task(id++, name));
                    System.out.println("Task added successfully!");
                    break;

                case 2:
                    if (tasks.isEmpty()) {
                        System.out.println("No tasks available.");
                    } else {
                        System.out.println("\n--- Task List ---");
                        for (Task t : tasks) {
                            String status = t.isCompleted ? "[Done]" : "[ ]";
                            System.out.println(t.id + ". " + t.name + " [" + status + "]");
                        }
                    }
                    break;

                case 3:
                    System.out.println("Exiting program...");
                    return;

                default:
                    System.out.println("Invalid choice!");
            }
        }
    }
}