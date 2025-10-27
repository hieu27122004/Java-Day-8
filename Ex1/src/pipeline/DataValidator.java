package pipeline;

@FunctionalInterface
public interface DataValidator<T> {
    ValidationResult validate(T data);

    default DataValidator<T> and(DataValidator<T> other) {
        return data -> {
            ValidationResult r1 = this.validate(data);
            return !r1.isValid() ? r1 : other.validate(data);
        };
    }

    default DataValidator<T> or(DataValidator<T> other) {
        return data -> {
            ValidationResult r1 = this.validate(data);
            return r1.isValid() ? r1 : other.validate(data);
        };
    }
}
