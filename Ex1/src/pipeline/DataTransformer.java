package pipeline;

import java.util.function.Function;

@FunctionalInterface
public interface DataTransformer<T, R> extends Function<T, R> {
    default <V> DataTransformer<T, V> andThen(DataTransformer<R, V> next) {
        return input -> next.apply(this.apply(input));
    }

    default DataTransformer<T, R> withLogging(String stepName) {
        return input -> {
            System.out.println("Executing step: " + stepName);
            R result = this.apply(input);
            System.out.println("Completed step: " + stepName);
            return result;
        };
    }
}
