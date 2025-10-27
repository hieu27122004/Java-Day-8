package validation;

import java.util.Collections;
import java.util.List;

public class ValidationResult {
    private final boolean valid;
    private final List<String> errors;

    private static final ValidationResult VALID = new ValidationResult(true, Collections.emptyList());

    private ValidationResult(boolean valid, List<String> errors) {
        this.valid = valid;
        this.errors = errors;
    }

    public static ValidationResult valid() {
        return VALID;
    }

    public static ValidationResult error(String error) {
        return new ValidationResult(false, Collections.singletonList(error));
    }

    public static ValidationResult errors(List<String> errors) {
        return new ValidationResult(false, errors);
    }

    public boolean isValid() {
        return valid;
    }

    public List<String> getErrors() {
        return errors;
    }

    public static ValidationResult combine(List<ValidationResult> results) {
        boolean allValid = results.stream().allMatch(ValidationResult::isValid);
        if (allValid) return valid();
        return errors(results.stream()
                .flatMap(r -> r.getErrors().stream())
                .toList());
    }

    @Override
    public String toString() {
        if (isValid()) return "VALID";
        return "INVALID: " + errors;
    }
}
