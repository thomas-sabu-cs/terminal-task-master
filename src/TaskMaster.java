import java.io.IOException;
import java.nio.file.*;
import java.time.LocalDate;
import java.time.format.DateTimeParseException;
import java.util.*;

/**
 * Terminal Task Master
 * A feature-rich CLI task manager in pure Java.
 */
public class TaskMaster {

    // ANSI colors
    private static final String RESET = "\u001B[0m";
    private static final String CYAN = "\u001B[36m";
    private static final String GREEN = "\u001B[32m";
    private static final String YELLOW = "\u001B[33m";
    private static final String RED = "\u001B[31m";
    private static final String PURPLE = "\u001B[35m";
    private static final String BOLD = "\u001B[1m";

    private static final String STORAGE_FILE = "tasks.json";

    private static final Scanner scanner = new Scanner(System.in);
    private static final List<Task> tasks = new ArrayList<>();
    private static int nextId = 1;

    public static void main(String[] args) {
        loadTasks();
        printBanner();

        boolean running = true;
        while (running) {
            printMenu();
            String choice = scanner.nextLine().trim();
            switch (choice) {
                case "1":
                    addTask();
                    break;
                case "2":
                    listTasks();
                    break;
                case "3":
                    markTaskCompleted();
                    break;
                case "4":
                    deleteTask();
                    break;
                case "5":
                    searchTasks();
                    break;
                case "6":
                    listSmartViews();
                    break;
                case "7":
                    saveTasks();
                    System.out.println(GREEN + "Goodbye! Your tasks are saved in " + STORAGE_FILE + RESET);
                    running = false;
                    break;
                default:
                    System.out.println(RED + "Invalid option. Please try again." + RESET);
            }
        }
    }

    // === Core UI ===

    private static void printBanner() {
        System.out.println(PURPLE + BOLD +
                "\n============================" +
                "\n   TERMINAL TASK MASTER" +
                "\n============================" + RESET);
        System.out.println(CYAN + "A tiny but mighty Java CLI task manager.\n" + RESET);
    }

    private static void printMenu() {
        System.out.println(BOLD + "\nMain Menu" + RESET);
        System.out.println("1) Add task");
        System.out.println("2) List all tasks");
        System.out.println("3) Mark task as completed");
        System.out.println("4) Delete task");
        System.out.println("5) Search tasks");
        System.out.println("6) Smart views (overdue, today, high priority)");
        System.out.println("7) Exit");
        System.out.print(CYAN + "Choose an option: " + RESET);
    }

    // === Task operations ===

    private static void addTask() {
        System.out.println(BOLD + "\nAdd New Task" + RESET);

        System.out.print("Title: ");
        String title = scanner.nextLine().trim();
        if (title.isEmpty()) {
            System.out.println(RED + "Title cannot be empty." + RESET);
            return;
        }

        System.out.print("Description (optional): ");
        String description = scanner.nextLine().trim();

        Priority priority = askPriority();

        LocalDate dueDate = askDueDate();

        Task task = new Task(nextId++, title, description, priority, dueDate, false);
        tasks.add(task);
        saveTasks();
        System.out.println(GREEN + "Task added with ID " + task.id + RESET);
    }

    private static void listTasks() {
        if (tasks.isEmpty()) {
            System.out.println(YELLOW + "No tasks yet. Add one!" + RESET);
            return;
        }

        System.out.println(BOLD + "\nAll Tasks" + RESET);
        tasks.stream()
                .sorted(Comparator
                        .comparing(Task::isCompleted)
                        .thenComparing(Task::getDueDateNullLast)
                        .thenComparing(Task::getPriorityWeight).reversed())
                .forEach(TaskMaster::printTask);
    }

    private static void markTaskCompleted() {
        if (tasks.isEmpty()) {
            System.out.println(YELLOW + "No tasks to update." + RESET);
            return;
        }
        int id = askTaskId("Enter task ID to mark as completed: ");
        Task task = findTaskById(id);
        if (task == null) {
            System.out.println(RED + "No task found with that ID." + RESET);
            return;
        }
        if (task.completed) {
            System.out.println(YELLOW + "Task is already completed." + RESET);
            return;
        }
        task.completed = true;
        saveTasks();
        System.out.println(GREEN + "Task marked as completed." + RESET);
    }

    private static void deleteTask() {
        if (tasks.isEmpty()) {
            System.out.println(YELLOW + "No tasks to delete." + RESET);
            return;
        }
        int id = askTaskId("Enter task ID to delete: ");
        Task task = findTaskById(id);
        if (task == null) {
            System.out.println(RED + "No task found with that ID." + RESET);
            return;
        }
        tasks.remove(task);
        saveTasks();
        System.out.println(GREEN + "Task deleted." + RESET);
    }

    private static void searchTasks() {
        if (tasks.isEmpty()) {
            System.out.println(YELLOW + "No tasks to search." + RESET);
            return;
        }
        System.out.print("Enter keyword to search (title/description): ");
        String keyword = scanner.nextLine().trim().toLowerCase();
        if (keyword.isEmpty()) {
            System.out.println(RED + "Keyword cannot be empty." + RESET);
            return;
        }

        List<Task> results = new ArrayList<>();
        for (Task t : tasks) {
            if (t.title.toLowerCase().contains(keyword) ||
                t.description.toLowerCase().contains(keyword)) {
                results.add(t);
            }
        }

        if (results.isEmpty()) {
            System.out.println(YELLOW + "No tasks matched your search." + RESET);
        } else {
            System.out.println(BOLD + "\nSearch Results" + RESET);
            results.forEach(TaskMaster::printTask);
        }
    }

    private static void listSmartViews() {
        if (tasks.isEmpty()) {
            System.out.println(YELLOW + "No tasks yet." + RESET);
            return;
        }

        System.out.println(BOLD + "\nSmart Views" + RESET);
        System.out.println("1) Overdue tasks");
        System.out.println("2) Due today");
        System.out.println("3) High priority");
        System.out.print(CYAN + "Choose an option: " + RESET);
        String choice = scanner.nextLine().trim();

        LocalDate today = LocalDate.now();
        List<Task> view = new ArrayList<>();

        switch (choice) {
            case "1":
                for (Task t : tasks) {
                    if (!t.completed && t.dueDate != null && t.dueDate.isBefore(today)) {
                        view.add(t);
                    }
                }
                System.out.println(BOLD + "\nOverdue Tasks" + RESET);
                break;
            case "2":
                for (Task t : tasks) {
                    if (!t.completed && t.dueDate != null && t.dueDate.isEqual(today)) {
                        view.add(t);
                    }
                }
                System.out.println(BOLD + "\nTasks Due Today" + RESET);
                break;
            case "3":
                for (Task t : tasks) {
                    if (!t.completed && t.priority == Priority.HIGH) {
                        view.add(t);
                    }
                }
                System.out.println(BOLD + "\nHigh Priority Tasks" + RESET);
                break;
            default:
                System.out.println(RED + "Invalid option." + RESET);
                return;
        }

        if (view.isEmpty()) {
            System.out.println(YELLOW + "No tasks in this view." + RESET);
        } else {
            view.stream()
                .sorted(Comparator
                        .comparing(Task::isCompleted)
                        .thenComparing(Task::getDueDateNullLast)
                        .thenComparing(Task::getPriorityWeight).reversed())
                .forEach(TaskMaster::printTask);
        }
    }

    // === Helpers ===

    private static Priority askPriority() {
        while (true) {
            System.out.print("Priority [1=LOW, 2=MEDIUM, 3=HIGH] (default MEDIUM): ");
            String input = scanner.nextLine().trim();
            if (input.isEmpty()) {
                return Priority.MEDIUM;
            }
            switch (input) {
                case "1": return Priority.LOW;
                case "2": return Priority.MEDIUM;
                case "3": return Priority.HIGH;
                default:
                    System.out.println(RED + "Invalid priority. Try again." + RESET);
            }
        }
    }

    private static LocalDate askDueDate() {
        while (true) {
            System.out.print("Due date (YYYY-MM-DD, optional – leave empty to skip): ");
            String input = scanner.nextLine().trim();
            if (input.isEmpty()) {
                return null;
            }
            try {
                return LocalDate.parse(input);
            } catch (DateTimeParseException e) {
                System.out.println(RED + "Invalid date format. Try again." + RESET);
            }
        }
    }

    private static int askTaskId(String prompt) {
        while (true) {
            System.out.print(prompt);
            String input = scanner.nextLine().trim();
            try {
                return Integer.parseInt(input);
            } catch (NumberFormatException e) {
                System.out.println(RED + "Please enter a valid numeric ID." + RESET);
            }
        }
    }

    private static Task findTaskById(int id) {
        for (Task t : tasks) {
            if (t.id == id) return t;
        }
        return null;
    }

    private static void printTask(Task t) {
        String status = t.completed ? (GREEN + "✔ DONE" + RESET) : (YELLOW + "✗ TODO" + RESET);
        String priorityColor;
        switch (t.priority) {
            case HIGH: priorityColor = RED; break;
            case LOW: priorityColor = GREEN; break;
            default: priorityColor = CYAN;
        }

        String due = (t.dueDate == null) ? "No due date" : t.dueDate.toString();
        String title = t.completed ? (GREEN + t.title + RESET) : t.title;

        System.out.println(String.format(
                "\n[%d] %s\n   %sPriority:%s %s%s%s | Due: %s\n   %s",
                t.id,
                status,
                BOLD, RESET,
                priorityColor, t.priority, RESET,
                due,
                t.description.isEmpty() ? "<​no description>" : t.description
        ));
    }

    // === Persistence (very light JSON-like format) ===

    private static void saveTasks() {
        StringBuilder sb = new StringBuilder();
        sb.append("[\n");
        for (int i = 0; i < tasks.size(); i++) {
            Task t = tasks.get(i);
            sb.append("  {\n");
            sb.append("    \"id\": ").append(t.id).append(",\n");
            sb.append("    \"title\": \"").append(escape(t.title)).append("\",\n");
            sb.append("    \"description\": \"").append(escape(t.description)).append("\",\n");
            sb.append("    \"priority\": \"").append(t.priority.name()).append("\",\n");
            sb.append("    \"dueDate\": ").append(t.dueDate == null ? "null" : "\"" + t.dueDate + "\"").append(",\n");
            sb.append("    \"completed\": ").append(t.completed).append("\n");
            sb.append("  }");
            if (i < tasks.size() - 1) sb.append(",");
            sb.append("\n");
        }
        sb.append("]\n");

        try {
            Files.write(Paths.get(STORAGE_FILE), sb.toString().getBytes());
        } catch (IOException e) {
            System.out.println(RED + "Warning: Failed to save tasks: " + e.getMessage() + RESET);
        }
    }

    private static void loadTasks() {
        Path path = Paths.get(STORAGE_FILE);
        if (!Files.exists(path)) {
            return; // Nothing to load
        }
        try {
            String content = Files.readString(path).trim();
            if (content.isEmpty() || content.equals("[]")) {
                return;
            }
            parseTasks(content);
            // Ensure nextId is greater than any existing id
            for (Task t : tasks) {
                nextId = Math.max(nextId, t.id + 1);
            }
        } catch (IOException e) {
            System.out.println(RED + "Warning: Failed to load existing tasks: " + e.getMessage() + RESET);
        }
    }

    // Very lightweight parser for the specific format we generate above.
    private static void parseTasks(String json) {
        tasks.clear();
        // Split by "}," boundaries for objects
        String[] objects = json.split("\\},");
        for (String obj : objects) {
            if (!obj.contains("{")) continue;
            String block = obj.substring(obj.indexOf("{") + 1, obj.lastIndexOf("}") == -1 ? obj.length() : obj.lastIndexOf("}"));
            Map<String, String> map = new HashMap<>();
            String[] lines = block.split("\n");
            for (String line : lines) {
                line = line.trim();
                if (!line.contains(":")) continue;
                String[] parts = line.split(":", 2);
                String key = parts[0].trim().replace("\"", "");
                String value = parts[1].trim();
                if (value.endsWith(",")) value = value.substring(0, value.length() - 1);
                value = value.trim();
                map.put(key, value);
            }
            try {
                int id = Integer.parseInt(map.get("id"));
                String title = unescape(stripQuotes(map.get("title")));
                String description = unescape(stripQuotes(map.get("description")));
                Priority priority = Priority.valueOf(stripQuotes(map.get("priority")));
                String dueStr = map.get("dueDate");
                LocalDate dueDate = "null".equals(dueStr) ? null : LocalDate.parse(stripQuotes(dueStr));
                boolean completed = Boolean.parseBoolean(map.get("completed"));

                tasks.add(new Task(id, title, description, priority, dueDate, completed));
            } catch (Exception ignored) {
                // Skip invalid entries
            }
        }
    }

    private static String escape(String s) {
        return s.replace("\\", "\\\\").replace("\"", "\\\"");
    }

    private static String unescape(String s) {
        return s.replace("\\\"", "\"").replace("\\\\", "\\");
    }

    private static String stripQuotes(String s) {
        if (s == null) return null;
        if (s.startsWith("\"") && s.endsWith("\"") && s.length() >= 2) {
            return s.substring(1, s.length() - 1);
        }
        return s;
    }

    // === Inner Types ===

    enum Priority {
        LOW, MEDIUM, HIGH
    }

    static class Task {
        int id;
        String title;
        String description;
        Priority priority;
        LocalDate dueDate;
        boolean completed;

        Task(int id, String title, String description, Priority priority, LocalDate dueDate, boolean completed) {
            this.id = id;
            this.title = title;
            this.description = description;
            this.priority = priority;
            this.dueDate = dueDate;
            this.completed = completed;
        }

        boolean isCompleted() {
            return completed;
        }

        LocalDate getDueDateNullLast() {
            return dueDate == null ? LocalDate.MAX : dueDate;
        }

        int getPriorityWeight() {
            switch (priority) {
                case HIGH: return 3;
                case MEDIUM: return 2;
                case LOW: return 1;
                default: return 0;
            }
        }
    }
}
