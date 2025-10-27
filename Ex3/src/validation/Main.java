package validation;

import java.util.*;

public class Main {
    static class User {
        String username;
        String password;
        String confirmPassword;
        Integer age;
        String email;

        public User(String username, String password, String confirmPassword, Integer age, String email) {
            this.username = username;
            this.password = password;
            this.confirmPassword = confirmPassword;
            this.age = age;
            this.email = email;
        }

        public String getUsername() { return username; }
        public String getPassword() { return password; }
        public String getConfirmPassword() { return confirmPassword; }
        public Integer getAge() { return age; }
        public String getEmail() { return email; }
    }

    public static void main(String[] args) {
        Locale en = Locale.ENGLISH;

        Rule<User> usernameRule = user ->
                Rules.<String>notNull("Username", en)
                        .and(Rules.minLength(3, en))
                        .apply(user.getUsername());

        Rule<User> emailRule = user ->
                Rules.<String>notNull("Email", en)
                        .and(Rules.matches("^[A-Za-z0-9+_.-]+@(.+)$", "Invalid email"))
                        .apply(user.getEmail());

        Rule<User> ageRule = user -> {
            Rule<Integer> ageFieldRule = Rules.<Integer>notNull("Age", en)
                    .and(Rules.range(18, 150, en));
            return ageFieldRule.apply(user.getAge());

        };

        Rule<User> passwordMatch = Rules.crossField(
                user -> Objects.equals(user.getPassword(), user.getConfirmPassword()),
                "Password and confirmation do not match"
        );

        Validator<User> userValidator = new Validator<User>()
                .addRule(usernameRule)
                .addRule(emailRule)
                .addRule(ageRule)
                .addRule(passwordMatch);

        User user = new User("abc", "123456", "123456", 20, "mail@example.com");
        System.out.println("Valid user: " + userValidator.validate(user));

        User badUser = new User("a", "pw", "pwx", 15, "badmail");
        System.out.println("Invalid user: " + userValidator.validate(badUser));

        User nullUser = new User(null, null, null, null, null);
        System.out.println("Null user: " + userValidator.validate(nullUser));
    }
}
