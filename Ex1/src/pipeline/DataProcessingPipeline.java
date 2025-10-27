package pipeline;

import model.Person;

import java.util.*;
import java.util.function.*;
import java.util.stream.*;

public class DataProcessingPipeline {
    private final DataValidator<Person> validator;
    private final DataTransformer<Person, Person> transformer;
    private final Function<Person, Either<String, Person>> errorHandler;
    private final Function<Person, Person> expensiveTransformMemoized;
    private final PerformanceMonitor monitor = new PerformanceMonitor();

    public DataProcessingPipeline(
            DataValidator<Person> validator,
            DataTransformer<Person, Person> transformer,
            Function<Person, Either<String, Person>> errorHandler,
            Function<Person, Person> expensiveTransform) {
        this.validator = validator;
        this.transformer = transformer;
        this.errorHandler = errorHandler;
        this.expensiveTransformMemoized = Memoizer.memoize(expensiveTransform);
    }

    public List<Either<String, Person>> process(List<Person> input, boolean parallel) {
        monitor.start();
        Stream<Person> stream = parallel ? input.parallelStream() : input.stream();
        List<Either<String, Person>> result = stream
                .map(person -> {
                    ValidationResult res = validator.validate(person);
                    if (!res.isValid()) return Either.<String, Person>left(res.getError());
                    Person t1 = transformer.apply(person);
                    Person t2 = expensiveTransformMemoized.apply(t1);
                    return errorHandler.apply(t2);
                })
                .collect(Collectors.toList());
        monitor.stop();
        System.out.println("Pipeline duration: " + monitor.getDurationMs() + " ms");
        return result;
    }
}
