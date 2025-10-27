public class UserCreatedEvent extends Event {
    private final String username;

    public UserCreatedEvent(String source, String username) {
        super(source);
        this.username = username;
    }

    public String getUsername() { return username; }

    @Override
    public String toString() {
        return super.toString() + ", UserCreatedEvent{username='" + username + "'}";
    }
}
