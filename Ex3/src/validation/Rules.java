package validation;

import java.util.Locale;
import java.util.function.Predicate;

public class Rules {
    public static <T> Rule<T> notNull(String fieldName, Locale locale) {
        String msg = switch (locale.getLanguage()) {
            case "vi" -> fieldName + " không được để trống";
            default -> fieldName + " cannot be null";
        };
        return value -> value != null
                ? ValidationResult.valid()
                : ValidationResult.error(msg);
    }

    public static Rule<String> minLength(int minLength, Locale locale) {
        String msg = switch (locale.getLanguage()) {
            case "vi" -> "Độ dài tối thiểu là " + minLength;
            default -> "Minimum length is " + minLength;
        };
        return value -> value != null && value.length() >= minLength
                ? ValidationResult.valid()
                : ValidationResult.error(msg);
    }

    public static Rule<String> matches(String regex, String message) {
        return value -> value != null && value.matches(regex)
                ? ValidationResult.valid()
                : ValidationResult.error(message);
    }

    public static <T extends Comparable<T>> Rule<T> range(T min, T max, Locale locale) {
        return value -> {
            if (value == null) return ValidationResult.error(locale.getLanguage().equals("vi") ? "Giá trị không được để trống" : "Value cannot be null");
            if (value.compareTo(min) < 0) return ValidationResult.error((locale.getLanguage().equals("vi") ? "Giá trị nhỏ nhất: " : "Value below minimum: ") + min);
            if (value.compareTo(max) > 0) return ValidationResult.error((locale.getLanguage().equals("vi") ? "Giá trị lớn nhất: " : "Value above maximum: ") + max);
            return ValidationResult.valid();
        };
    }

    public static <T> Rule<T> custom(Predicate<T> predicate, String errorMessage) {
        return value -> predicate.test(value)
                ? ValidationResult.valid()
                : ValidationResult.error(errorMessage);
    }

    public static <T> Rule<T> crossField(Predicate<T> predicate, String message) {
        return value -> predicate.test(value)
                ? ValidationResult.valid()
                : ValidationResult.error(message);
    }
}
