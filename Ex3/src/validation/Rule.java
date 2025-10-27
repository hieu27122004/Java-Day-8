package validation;

@FunctionalInterface
public interface Rule<T> {
    ValidationResult apply(T value);

    default Rule<T> and(Rule<T> other) {
        return value -> {
            ValidationResult result = this.apply(value);
            if (result.isValid()) return other.apply(value);
            return result;
        };
    }

    default Rule<T> or(Rule<T> other) {
        return value -> {
            ValidationResult result = this.apply(value);
            if (result.isValid()) return result;
            return other.apply(value);
        };
    }
}
