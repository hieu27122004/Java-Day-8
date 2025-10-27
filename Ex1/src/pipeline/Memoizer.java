package pipeline;

import java.util.concurrent.ConcurrentHashMap;
import java.util.function.Function;

public class Memoizer {
    public static <T, R> Function<T, R> memoize(Function<T, R> function) {
        ConcurrentHashMap<T, R> cache = new ConcurrentHashMap<>();
        return input -> cache.computeIfAbsent(input, function);
    }
}
