public class Main {
    public static void main(String[] args) throws InterruptedException {
        EventBus eventBus = new EventBus();

        // 1. Handler: log khi user được tạo
        EventHandler<UserCreatedEvent> logCreated = event -> System.out.println("[LOG] User created: " + event.getUsername());

        // 2. Handler: chỉ xử lý admin
        EventHandler<UserCreatedEvent> adminOnlyHandler = logCreated.withFilter(e -> e.getUsername().startsWith("admin"));

        // 3. Handler: xóa user
        EventHandler<UserDeletedEvent> deleteHandler = event -> {
            System.out.println("[DELETE] User deleted: " + event.getUsername());
            if (event.getUsername().equals("fail")) throw new RuntimeException("Simulated handler error!");
        };

        // Đăng ký handler
        eventBus.registerHandler(UserCreatedEvent.class, logCreated);
        eventBus.registerHandler(UserCreatedEvent.class, adminOnlyHandler);
        eventBus.registerHandler(UserDeletedEvent.class, deleteHandler);

        // Publish events
        eventBus.publish(new UserCreatedEvent("system", "admin01"));
        eventBus.publish(new UserCreatedEvent("system", "user02"));
        eventBus.publish(new UserDeletedEvent("system", "john"));
        eventBus.publish(new UserDeletedEvent("system", "fail"));

        // Chờ async xử lý xong
        Thread.sleep(500);

        // In event lỗi (dead letter)
        System.out.println("\n[DEAD LETTER QUEUE]");
        eventBus.getDeadLetterEvents().forEach(System.out::println);

        // Replay lại toàn bộ event đã publish
        System.out.println("\n[REPLAY ALL EVENTS]");
        eventBus.replay();

        // Tắt thread pool
        eventBus.shutdown();
    }
}
