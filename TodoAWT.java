import java.awt.*;
import java.awt.event.*;
import java.util.*;
import java.io.*;
import java.time.*;
import java.time.format.*;

class Task {
    int id;
    String name, priority, deadline;
    boolean isCompleted;

    Task(int id, String name, String priority, String deadline, boolean isCompleted) {
        this.id = id;
        this.name = name;
        this.priority = priority;
        this.deadline = deadline;
        this.isCompleted = isCompleted;
    }
}

public class TodoAWT extends Frame implements ActionListener {

    TextField taskField, deadlineField;
    Choice priorityChoice;
    Button addBtn, completeBtn, deleteBtn;
   java.awt.List taskList;
    Label statsLabel;

    ArrayList<Task> tasks = new ArrayList<>();
    int id = 1;

    final String FILE_NAME = "tasks.txt";

    TodoAWT() {
        setTitle("Smart To-Do Manager");
        setSize(550, 500);
        setLayout(null);

        Label heading = new Label("SMART TO-DO LIST MANAGER");
        heading.setBounds(150, 30, 300, 30);
        heading.setFont(new Font("Arial", Font.BOLD, 16));
        add(heading);

        Label title = new Label("Task:");
        title.setBounds(50, 80, 50, 30);
        add(title);

        taskField = new TextField();
        taskField.setBounds(100, 80, 150, 30);
        add(taskField);

        Label pLabel = new Label("Priority:");
        pLabel.setBounds(270, 80, 60, 30);
        add(pLabel);

        priorityChoice = new Choice();
        priorityChoice.add("High");
        priorityChoice.add("Medium");
        priorityChoice.add("Low");
        priorityChoice.setBounds(340, 80, 100, 30);
        add(priorityChoice);

        Label dLabel = new Label("Deadline:");
        dLabel.setBounds(50, 120, 70, 30);
        add(dLabel);

        deadlineField = new TextField();
        deadlineField.setBounds(130, 120, 150, 30);
        add(deadlineField);

        Label format = new Label("(dd-MM-yyyy)");
        format.setBounds(290, 120, 100, 30);
        add(format);

        addBtn = new Button("Add");
        addBtn.setBounds(50, 170, 90, 30);
        add(addBtn);

        completeBtn = new Button("Complete");
        completeBtn.setBounds(160, 170, 90, 30);
        add(completeBtn);

        deleteBtn = new Button("Delete");
        deleteBtn.setBounds(270, 170, 90, 30);
        add(deleteBtn);

        taskList = new java.awt.List();
        taskList.setBounds(50, 220, 450, 180);
        add(taskList);

        statsLabel = new Label("Stats:");
        statsLabel.setBounds(50, 420, 450, 30);
        add(statsLabel);

        addBtn.addActionListener(this);
        completeBtn.addActionListener(this);
        deleteBtn.addActionListener(this);

        addWindowListener(new WindowAdapter() {
            public void windowClosing(WindowEvent we) {
                saveTasksToFile();
                dispose();
            }
        });

        loadTasksFromFile();
        updateList();

        setVisible(true);
    }

    public void actionPerformed(ActionEvent e) {

        if (e.getSource() == addBtn) {
            String name = taskField.getText();
            String priority = priorityChoice.getSelectedItem();
            String deadline = deadlineField.getText();

            if (name.isEmpty() || deadline.isEmpty()) {
                System.out.println("Enter all fields!");
                return;
            }

            tasks.add(new Task(id++, name, priority, deadline, false));
            taskField.setText("");
            deadlineField.setText("");

            updateList();
            saveTasksToFile();
        }

        if (e.getSource() == completeBtn) {
            int index = taskList.getSelectedIndex();
            if (index != -1) {
                tasks.get(index).isCompleted = true;
                updateList();
                saveTasksToFile();
            }
        }

        if (e.getSource() == deleteBtn) {
            int index = taskList.getSelectedIndex();
            if (index != -1) {
                tasks.remove(index);
                updateList();
                saveTasksToFile();
            }
        }
    }

    void updateList() {
        taskList.removeAll();

        int completed = 0;
        DateTimeFormatter formatter = DateTimeFormatter.ofPattern("dd-MM-yyyy");

        for (Task t : tasks) {

            if (t.isCompleted) completed++;

            String status = t.isCompleted ? "Completed" : "Pending";

            String day;
            try {
                LocalDate date = LocalDate.parse(t.deadline, formatter);
                day = date.getDayOfWeek().toString();
            } catch (Exception e) {
                day = "Invalid";
            }

            String deadlineStatus = getDeadlineStatus(t.deadline);

            taskList.add(
                t.id + ". " + t.name +
                " (" + t.priority + ")" +
                " [" + status + "]" +
                " | " + t.deadline + " (" + day + ")" +
                " [" + deadlineStatus + "]"
            );
        }

        int total = tasks.size();
        int pending = total - completed;

        statsLabel.setText("Total: " + total +
                " | Completed: " + completed +
                " | Pending: " + pending);
    }

    String getDeadlineStatus(String deadline) {
        try {
            DateTimeFormatter formatter = DateTimeFormatter.ofPattern("dd-MM-yyyy");
            LocalDate taskDate = LocalDate.parse(deadline, formatter);
            LocalDate today = LocalDate.now();

            if (taskDate.isBefore(today)) return "OVERDUE";
            else if (taskDate.isEqual(today)) return "TODAY";
            else return "UPCOMING";

        } catch (Exception e) {
            return "INVALID";
        }
    }

    void saveTasksToFile() {
        try {
            BufferedWriter writer = new BufferedWriter(new FileWriter(FILE_NAME));

            for (Task t : tasks) {
                writer.write(t.id + "," + t.name + "," + t.priority + "," + t.deadline + "," + t.isCompleted);
                writer.newLine();
            }

            writer.close();
        } catch (IOException e) {
            System.out.println("Error saving file");
        }
    }

    void loadTasksFromFile() {
        try {
            File file = new File(FILE_NAME);
            if (!file.exists()) return;

            BufferedReader reader = new BufferedReader(new FileReader(file));
            String line;

            while ((line = reader.readLine()) != null) {
                String[] parts = line.split(",");

                int id = Integer.parseInt(parts[0]);
                String name = parts[1];
                String priority = parts[2];
                String deadline = parts[3];
                boolean isCompleted = Boolean.parseBoolean(parts[4]);

                tasks.add(new Task(id, name, priority, deadline, isCompleted));
                this.id = Math.max(this.id, id + 1);
            }

            reader.close();
        } catch (IOException e) {
            System.out.println("Error loading file");
        }
    }

    public static void main(String[] args) {
        new TodoAWT();
    }
}


