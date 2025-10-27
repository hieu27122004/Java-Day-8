import model.Person;
import pipeline.*;
import java.util.function.*;
import java.util.*;

public class Main {
    public static void main(String[] args) throws Exception {
        // 1. Validator
        DataValidator<Person> validator = p ->
                (p.getName() != null && !p.getName().isEmpty())
                        ? ValidationResult.valid()
                        : ValidationResult.invalid("Name is required");

        validator = validator.and(p -> p.getAge() >= 18
                ? ValidationResult.valid()
                : ValidationResult.invalid("Age < 18"));

        validator = validator.and(p -> p.getEmail().contains("@")
                ? ValidationResult.valid()
                : ValidationResult.invalid("Invalid email"));

        // 2. Transformer
        DataTransformer<Person, Person> transformer = (p) ->
                new Person(
                        capitalize(p.getName()),
                        p.getAge(),
                        p.getEmail().toLowerCase()
                );

        // 3. Error handler
        Function<Person, Either<String, Person>> errorHandler = p -> Either.right(p);

        // 4. Expensive transformation
        Function<Person, Person> expensiveOp = p -> {
            try { Thread.sleep(200); } catch (InterruptedException e) {}
            return p;
        };

        // 5. Build pipeline
        DataProcessingPipeline pipeline = new DataProcessingPipeline(
                validator,
                transformer,
                errorHandler,
                expensiveOp
        );

        // 6. Parse CSV
        List<Person> input = CsvParser.parsePersons("D:/Java-Day-8/Ex1/people.csv", ",");

        // 7. Run (parallel processing true/false)
        List<Either<String, Person>> result = pipeline.process(input, true);

        // 8. Print
        result.forEach(e -> {
            if (e.isRight())
                System.out.println("OK: " + e.getRight().get());
            else
                System.err.println("ERR: " + e.getLeft().get());
        });
    }

    private static String capitalize(String s) {
        if (s == null || s.isEmpty()) return s;
        return Character.toUpperCase(s.charAt(0)) + s.substring(1).toLowerCase();
    }
}
