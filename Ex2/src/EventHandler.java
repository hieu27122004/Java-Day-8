import java.util.function.Predicate;

@FunctionalInterface
public interface EventHandler<T extends Event> {
    void handle(T event);

    default EventHandler<T> andThen(EventHandler<T> next) {
        return event -> {
            this.handle(event);
            next.handle(event);
        };
    }

    default EventHandler<T> withFilter(Predicate<T> filter) {
        return event -> {
            if (filter.test(event)) {
                this.handle(event);
            }
        };
    }
}
