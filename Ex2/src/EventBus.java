import java.util.*;
import java.util.concurrent.*;
import java.util.function.Predicate;

public class EventBus {
    private final Map<Class<? extends Event>, List<EventHandler<? extends Event>>> handlers = new ConcurrentHashMap<>();
    private final Queue<Event> deadLetterQueue = new ConcurrentLinkedQueue<>();
    private final List<Event> eventStore = Collections.synchronizedList(new ArrayList<>());
    private final ExecutorService executor = Executors.newCachedThreadPool();

    // Đăng ký handler cho loại event cụ thể
    public <T extends Event> void registerHandler(Class<T> eventType, EventHandler<T> handler) {
        handlers.computeIfAbsent(eventType, k -> new CopyOnWriteArrayList<>()).add(handler);
    }

    // Hủy đăng ký handler
    public <T extends Event> void deregisterHandler(Class<T> eventType, EventHandler<T> handler) {
        List<EventHandler<? extends Event>> list = handlers.get(eventType);
        if (list != null) list.remove(handler);
    }

    // Publish: gửi event, routing tới đúng handler, lưu vào event sourcing, async
    public void publish(Event event) {
        eventStore.add(event);
        List<EventHandler<? extends Event>> hs = handlers.getOrDefault(event.getClass(), Collections.emptyList());

        if (hs.isEmpty()) {
            deadLetterQueue.add(event); // Không có handler phù hợp
            return;
        }

        for (EventHandler handler : hs) {
            executor.submit(() -> {
                try {
                    handler.handle(event);
                } catch (Exception ex) {
                    deadLetterQueue.add(event);
                    System.err.println("Error handling event: " + ex.getMessage());
                }
            });
        }
    }

    // Replay lại toàn bộ sự kiện đã xảy ra (event sourcing)
    public void replay() {
        for (Event event : eventStore) {
            List<EventHandler<? extends Event>> hs = handlers.getOrDefault(event.getClass(), Collections.emptyList());
            for (EventHandler handler : hs) {
                try {
                    handler.handle(event);
                } catch (Exception ex) {
                    deadLetterQueue.add(event);
                }
            }
        }
    }

    // Xem các event lỗi
    public List<Event> getDeadLetterEvents() {
        return new ArrayList<>(deadLetterQueue);
    }

    // Tắt thread pool
    public void shutdown() {
        executor.shutdown();
    }
}
