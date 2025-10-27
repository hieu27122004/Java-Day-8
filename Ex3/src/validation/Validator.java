package validation;

import java.util.ArrayList;
import java.util.List;

public class Validator<T> {
    private final List<Rule<T>> rules = new ArrayList<>();

    public Validator<T> addRule(Rule<T> rule) {
        rules.add(rule);
        return this;
    }

    public ValidationResult validate(T object) {
        return ValidationResult.combine(rules.stream()
                .map(rule -> rule.apply(object))
                .toList());
    }
}
