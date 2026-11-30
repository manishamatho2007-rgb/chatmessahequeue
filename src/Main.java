import java.util.*;

/** Menu-driven command-line interface for the Chat Message Queue System. */
public class Main {
    private static final Scanner sc = new Scanner(System.in);
    private static final ChatService service = new ChatService();

    public static void main(String[] args) {
        JsonFileManager.load(service);
        int choice;
        do {
            printMenu();
            choice = readInt("Enter your choice: ");
            switch (choice) {
                case 1:  addUser(); break;
                case 2:  viewUsers(); break;
                case 3:  sendMessage(); break;
                case 4:  readNext(); break;
                case 5:  peekNext(); break;
                case 6:  viewPending(); break;
                case 7:  viewConversation(); break;
                case 8:  searchMessages(); break;
                case 9:  clearInbox(); break;
                case 10: System.out.println("Data saved. Goodbye!"); break;
                default: System.out.println("Invalid choice. Please enter 1-10.");
            }
        } while (choice != 10);
    }

    private static void printMenu() {
        System.out.println("\n===== CHAT MESSAGE QUEUE SYSTEM =====");
        System.out.println(" 1. Add User");
        System.out.println(" 2. View All Users");
        System.out.println(" 3. Send Message (Enqueue)");
        System.out.println(" 4. Read Next Message (Dequeue)");
        System.out.println(" 5. Peek Next Message");
        System.out.println(" 6. View Pending Messages");
        System.out.println(" 7. View Conversation");
        System.out.println(" 8. Search Messages");
        System.out.println(" 9. Clear Inbox");
        System.out.println("10. Exit");
    }

    private static int readInt(String prompt) {
        while (true) {
            System.out.print(prompt);
            try {
                return Integer.parseInt(sc.nextLine().trim());
            } catch (NumberFormatException e) {
                System.out.println("Please enter a valid number.");
            }
        }
    }

    private static String readText(String prompt) {
        System.out.print(prompt);
        return sc.nextLine().trim();
    }

    private static void addUser() {
        String id = readText("User ID (e.g. U101): ");
        String name = readText("User name: ");
        if (id.isEmpty() || name.isEmpty()) {
            System.out.println("ID and name cannot be empty.");
        } else if (service.addUser(id, name)) {
            JsonFileManager.save(service);
            System.out.println("User added.");
        } else {
            System.out.println("User ID already exists.");
        }
    }

    private static void viewUsers() {
        if (service.getUsers().isEmpty()) { System.out.println("No users yet."); return; }
        for (User u : service.getUsers())
            System.out.println(u + "  | pending: " + service.pendingCount(u.getUserId()));
    }

    private static void sendMessage() {
        String from = readText("Sender ID: ");
        String to = readText("Receiver ID: ");
        if (!service.userExists(from) || !service.userExists(to)) {
            System.out.println("Sender or receiver not found."); return;
        }
        String text = readText("Message: ");
        if (text.isEmpty()) { System.out.println("Message cannot be empty."); return; }
        int p = readInt("Priority (1=High, 2=Normal, 3=Low): ");
        if (p < 1 || p > 3) p = 2;
        Message m = service.sendMessage(from, to, text, p);
        JsonFileManager.save(service);
        System.out.println("Message queued: " + m);
    }

    private static void readNext() {
        String id = readText("User ID: ");
        if (!service.userExists(id)) { System.out.println("User not found."); return; }
        Message m = service.readNext(id);
        if (m == null) System.out.println("Inbox is empty.");
        else { JsonFileManager.save(service); System.out.println("Delivered: " + m); }
    }

    private static void peekNext() {
        String id = readText("User ID: ");
        if (!service.userExists(id)) { System.out.println("User not found."); return; }
        Message m = service.peekNext(id);
        System.out.println(m == null ? "Inbox is empty." : "Next in queue: " + m);
    }

    private static void viewPending() {
        String id = readText("User ID: ");
        if (!service.userExists(id)) { System.out.println("User not found."); return; }
        List<Message> list = service.pendingMessages(id);
        if (list.isEmpty()) { System.out.println("No pending messages."); return; }
        System.out.println(list.size() + " pending (in delivery order):");
        for (Message m : list) System.out.println("  " + m);
    }

    private static void viewConversation() {
        String a = readText("First user ID: ");
        String b = readText("Second user ID: ");
        List<Message> list = service.conversation(a, b);
        if (list.isEmpty()) System.out.println("No messages between them.");
        else for (Message m : list) System.out.println("  " + m);
    }

    private static void searchMessages() {
        String k = readText("Keyword: ");
        List<Message> list = service.search(k);
        if (list.isEmpty()) System.out.println("No matching messages.");
        else for (Message m : list) System.out.println("  " + m);
    }

    private static void clearInbox() {
        String id = readText("User ID: ");
        if (!service.userExists(id)) { System.out.println("User not found."); return; }
        int n = service.clearInbox(id);
        JsonFileManager.save(service);
        System.out.println(n + " pending message(s) cleared.");
    }
}
