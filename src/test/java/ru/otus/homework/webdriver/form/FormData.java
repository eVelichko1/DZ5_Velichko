package ru.otus.homework.webdriver.form;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * Значения большой формы. Логин записывается в email, пароль — в поле password.
 */
public record FormData(
        String firstName,
        String lastName,
        String email,
        String password,
        String nickname,
        String birthday,
        int age,
        String country,
        List<String> languages,
        String bio,
        String contact,
        List<String> interests,
        int experience,
        String color,
        boolean acceptTerms
) {

    public static FormData forAccount(String email, String password) {
        return new FormData(
                "Мария",
                "Петрова",
                email,
                password,
                "masha",
                "2001-09-15",
                24,
                "de",
                List.of("English", "German"),
                "Проверка валидации и отправки формы",
                "phone",
                List.of("testing", "automation"),
                12,
                "#3366cc",
                true
        );
    }

    public Map<String, String> expectedOnResultPage() {
        Map<String, String> fields = new LinkedHashMap<>();
        fields.put("first_name", firstName);
        fields.put("last_name", lastName);
        fields.put("email", email);
        fields.put("password", PasswordConfirmation.mask(password));
        fields.put("nickname", nickname);
        fields.put("birthday", birthday);
        fields.put("age", Integer.toString(age));
        fields.put("country", country);
        fields.put("languages", String.join(", ", languages));
        fields.put("bio", bio);
        fields.put("contact", contact);
        fields.put("interests", String.join(", ", interests));
        fields.put("experience", Integer.toString(experience));
        fields.put("color", color);
        if (acceptTerms) {
            fields.put("terms", "accepted");
        }
        fields.put("form_id", "large-form");
        return fields;
    }

    @Override
    public String toString() {
        return "FormData[email=" + email + ", passwordLength=" + password.length() + "]";
    }
}
