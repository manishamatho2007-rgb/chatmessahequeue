import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.*;

/**
 * Core logic of the chat system.
 *
 * Collections used:
 *  - HashMap<String, User>                  : users by userId (fast lookup)
 *  - HashMap<String, PriorityQueue<Message>>: one inbox queue per user
 *  - ArrayList<Message>                     : full message history
 */
public class ChatService {
    private Map<String, User> users = new HashMap<>();
    private Map<String, PriorityQueue<Message>> inboxes = new HashMap<>();
    private List<Message> history = new ArrayList<>();
    private int nextMessageId = 1;

    // High priority first; same priority -> oldest message first (FIFO)
    private static final Comparator<Message> ORDER =
            Comparator.comparingInt(Message::getPriority)
                      .thenComparingInt(Message::getMessageId);

    // ---------- Users ----------
    public boolean addUser(String id, String name) {
        if (users.containsKey(id)) return false;          // no duplicate IDs
        users.put(id, new User(id, name));
        inboxes.put(id, new PriorityQueue<>(ORDER));
        return true;
    }

    public Collection<User> getUsers() { return users.values(); }
    public boolean userExists(String id) { return users.containsKey(id); }

    // ---------- Sending ----------
    public Message sendMessage(String from, String to, String text, int priority) {
        if (!users.containsKey(from) || !users.containsKey(to)) return null;
        String time = LocalDateTime.now().format(DateTimeFormatter.ofPattern("dd-MM-yyyy HH:mm"));
        Message m = new Message(nextMessageId++, from, to, text, priority, time, "PENDING");
        history.add(m);
        inboxes.get(to).offer(m);                          // ENQUEUE
        return m;
    }

    // ---------- Reading ----------
    /** Removes and returns the next message (DEQUEUE). Returns null if inbox is empty. */
    public Message readNext(String userId) {
        PriorityQueue<Message> q = inboxes.get(userId);
        if (q == null || q.isEmpty()) return null;
        Message m = q.poll();
        m.setStatus("DELIVERED");
        return m;
    }

    /** Looks at the next message without removing it (PEEK). */
    public Message peekNext(String userId) {
        PriorityQueue<Message> q = inboxes.get(userId);
        return (q == null) ? null : q.peek();
    }

    public int pendingCount(String userId) {
        PriorityQueue<Message> q = inboxes.get(userId);
        return (q == null) ? 0 : q.size();
    }

    /** Pending messages in the order they will be delivered. */
    public List<Message> pendingMessages(String userId) {
        PriorityQueue<Message> q = inboxes.get(userId);
        if (q == null) return new ArrayList<>();
        List<Message> list = new ArrayList<>(q);
        list.sort(ORDER);
        return list;
    }

    /** Removes all pending messages of a user; they stay in history as DELIVERED. */
    public int clearInbox(String userId) {
        PriorityQueue<Message> q = inboxes.get(userId);
        if (q == null) return 0;
        int n = q.size();
        for (Message m : q) m.setStatus("DELIVERED");
        q.clear();
        return n;
    }

    // ---------- History & search ----------
    public List<Message> getHistory() { return history; }

    public List<Message> conversation(String a, String b) {
        List<Message> result = new ArrayList<>();
        for (Message m : history) {
            boolean ab = m.getSender().equals(a) && m.getReceiver().equals(b);
            boolean ba = m.getSender().equals(b) && m.getReceiver().equals(a);
            if (ab || ba) result.add(m);
        }
        return result;
    }

    public List<Message> search(String keyword) {
        List<Message> result = new ArrayList<>();
        String k = keyword.toLowerCase();
        for (Message m : history) {
            if (m.getText().toLowerCase().contains(k)) result.add(m);
        }
        return result;
    }

    // ---------- Used when loading from JSON ----------
    public void loadMessage(Message m) {
        history.add(m);
        if (m.getMessageId() >= nextMessageId) nextMessageId = m.getMessageId() + 1;
        if ("PENDING".equals(m.getStatus()) && inboxes.containsKey(m.getReceiver())) {
            inboxes.get(m.getReceiver()).offer(m);
        }
    }
}
