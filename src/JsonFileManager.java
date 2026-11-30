import java.io.*;
import java.nio.file.*;
import java.util.*;
import java.util.regex.*;

/** Reads and writes users.json and messages.json (simple hand-written JSON, no libraries). */
public class JsonFileManager {
    private static final String USERS_FILE = "data/users.json";
    private static final String MESSAGES_FILE = "data/messages.json";

    // ---------- helpers ----------
    private static String esc(String s) {
        return s.replace("\\", "\\\\").replace("\"", "\\\"").replace("\n", " ");
    }

    private static String unesc(String s) {
        return s.replace("\\\"", "\"").replace("\\\\", "\\");
    }

    private static String readFile(String path) throws IOException {
        Path p = Paths.get(path);
        return Files.exists(p) ? new String(Files.readAllBytes(p)) : "[]";
    }

    private static final Pattern STR = Pattern.compile("\"(\\w+)\"\\s*:\\s*\"((?:[^\"\\\\]|\\\\.)*)\"");
    private static final Pattern NUM = Pattern.compile("\"(\\w+)\"\\s*:\\s*(\\d+)");

    /** Splits the JSON array into one map of fields per object. */
    private static List<Map<String, String>> parse(String json) {
        List<Map<String, String>> list = new ArrayList<>();
        Matcher obj = Pattern.compile("\\{([^{}]*)\\}", Pattern.DOTALL).matcher(json);
        while (obj.find()) {
            String body = obj.group(1);
            Map<String, String> map = new HashMap<>();
            Matcher n = NUM.matcher(body);
            while (n.find()) map.put(n.group(1), n.group(2));
            Matcher s = STR.matcher(body);
            while (s.find()) map.put(s.group(1), unesc(s.group(2)));
            list.add(map);
        }
        return list;
    }

    // ---------- load ----------
    public static void load(ChatService service) {
        try {
            for (Map<String, String> m : parse(readFile(USERS_FILE))) {
                service.addUser(m.get("userId"), m.get("userName"));
            }
            for (Map<String, String> m : parse(readFile(MESSAGES_FILE))) {
                service.loadMessage(new Message(
                        Integer.parseInt(m.get("messageId")), m.get("sender"), m.get("receiver"),
                        m.get("text"), Integer.parseInt(m.get("priority")),
                        m.get("timestamp"), m.get("status")));
            }
        } catch (Exception e) {
            System.out.println("Could not load data files: " + e.getMessage());
        }
    }

    // ---------- save ----------
    public static void save(ChatService service) {
        try {
            Files.createDirectories(Paths.get("data"));

            StringBuilder u = new StringBuilder("[\n");
            List<User> users = new ArrayList<>(service.getUsers());
            users.sort(Comparator.comparing(User::getUserId));
            for (int i = 0; i < users.size(); i++) {
                u.append("  {\n")
                 .append("    \"userId\": \"").append(esc(users.get(i).getUserId())).append("\",\n")
                 .append("    \"userName\": \"").append(esc(users.get(i).getUserName())).append("\"\n")
                 .append("  }").append(i < users.size() - 1 ? "," : "").append("\n");
            }
            u.append("]\n");
            Files.write(Paths.get(USERS_FILE), u.toString().getBytes());

            StringBuilder s = new StringBuilder("[\n");
            List<Message> msgs = service.getHistory();
            for (int i = 0; i < msgs.size(); i++) {
                Message m = msgs.get(i);
                s.append("  {\n")
                 .append("    \"messageId\": ").append(m.getMessageId()).append(",\n")
                 .append("    \"sender\": \"").append(esc(m.getSender())).append("\",\n")
                 .append("    \"receiver\": \"").append(esc(m.getReceiver())).append("\",\n")
                 .append("    \"text\": \"").append(esc(m.getText())).append("\",\n")
                 .append("    \"priority\": ").append(m.getPriority()).append(",\n")
                 .append("    \"timestamp\": \"").append(esc(m.getTimestamp())).append("\",\n")
                 .append("    \"status\": \"").append(m.getStatus()).append("\"\n")
                 .append("  }").append(i < msgs.size() - 1 ? "," : "").append("\n");
            }
            s.append("]\n");
            Files.write(Paths.get(MESSAGES_FILE), s.toString().getBytes());
        } catch (IOException e) {
            System.out.println("Could not save data: " + e.getMessage());
        }
    }
}
