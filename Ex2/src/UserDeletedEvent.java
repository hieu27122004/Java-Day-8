public class UserDeletedEvent extends Event {
    private final String username;

    public UserDeletedEvent(String source, String username) {
        super(source);
        this.username = username;
    }

    public String getUsername() { return username; }

    @Override
    public String toString() {
        return super.toString() + ", UserDeletedEvent{username='" + username + "'}";
    }
}
