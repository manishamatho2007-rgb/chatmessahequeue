/**
 * Represents one chat message.
 * priority: 1 = HIGH, 2 = NORMAL, 3 = LOW
 * status  : PENDING (waiting in queue) or DELIVERED (already read)
 */
public class Message {
    private int messageId;
    private String sender;
    private String receiver;
    private String text;
    private int priority;
    private String timestamp;
    private String status;

    public Message(int messageId, String sender, String receiver, String text,
                   int priority, String timestamp, String status) {
        this.messageId = messageId;
        this.sender = sender;
        this.receiver = receiver;
        this.text = text;
        this.priority = priority;
        this.timestamp = timestamp;
        this.status = status;
    }

    public int getMessageId() { return messageId; }
    public String getSender() { return sender; }
    public String getReceiver() { return receiver; }
    public String getText() { return text; }
    public int getPriority() { return priority; }
    public String getTimestamp() { return timestamp; }
    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }

    public String getPriorityName() {
        switch (priority) {
            case 1: return "HIGH";
            case 3: return "LOW";
            default: return "NORMAL";
        }
    }

    @Override
    public String toString() {
        return "#" + messageId + " [" + getPriorityName() + "] " + sender + " -> " + receiver
                + " (" + timestamp + ") : " + text + "  {" + status + "}";
    }
}
