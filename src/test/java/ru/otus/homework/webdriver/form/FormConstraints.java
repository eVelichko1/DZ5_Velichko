package ru.otus.homework.webdriver.form;

import java.time.LocalDate;
import java.time.format.DateTimeParseException;
import java.util.ArrayList;
import java.util.List;
import java.util.Set;
import java.util.regex.Pattern;

/**
 * Проверка значений до ввода в страницу. Ограничения совпадают с полями формы:
 * email, возраст 0..120, опыт 0..30, страна, языки, цвет и дата.
 */
public final class FormConstraints {

    private static final Pattern EMAIL = Pattern.compile("^[^@\\s]+@[^@\\s]+\\.[^@\\s]+$");
    private static final Pattern COLOR = Pattern.compile("^#[0-9a-fA-F]{6}$");
    private static final Set<String> COUNTRIES = Set.of("ar", "de", "in", "us");
    private static final Set<String> LANGUAGES = Set.of("English", "German", "Hindi", "Spanish");
    private static final Set<String> CONTACTS = Set.of("email", "phone", "none");
    private static final Set<String> INTERESTS = Set.of("testing", "automation", "devops");

    private FormConstraints() {
    }

    public static void check(FormData data) {
        List<String> errors = new ArrayList<>();
        if (data.firstName().isBlank()) {
            errors.add("имя пустое");
        }
        if (data.lastName().isBlank()) {
            errors.add("фамилия пустая");
        }
        if (!EMAIL.matcher(data.email()).matches()) {
            errors.add("логин должен быть email, сейчас форма его не примет");
        }
        if (data.password().isBlank()) {
            errors.add("пароль пустой");
        }
        if (data.nickname().isBlank()) {
            errors.add("ник пустой");
        }
        try {
            LocalDate.parse(data.birthday());
        } catch (DateTimeParseException exception) {
            errors.add("дата рождения не в формате ГГГГ-ММ-ДД");
        }
        if (data.age() < 0 || data.age() > 120) {
            errors.add("возраст вне диапазона 0..120");
        }
        if (!COUNTRIES.contains(data.country())) {
            errors.add("неизвестная страна");
        }
        if (data.languages().isEmpty() || !LANGUAGES.containsAll(data.languages())) {
            errors.add("языки не из списка формы");
        }
        if (data.bio().isBlank()) {
            errors.add("текст о себе пустой");
        }
        if (!CONTACTS.contains(data.contact())) {
            errors.add("неизвестный способ связи");
        }
        if (data.interests().isEmpty() || !INTERESTS.containsAll(data.interests())) {
            errors.add("интересы не из списка формы");
        }
        if (data.experience() < 0 || data.experience() > 30) {
            errors.add("опыт вне диапазона 0..30");
        }
        if (!COLOR.matcher(data.color()).matches()) {
            errors.add("цвет должен быть в виде #rrggbb");
        }
        if (!data.acceptTerms()) {
            errors.add("условия не приняты");
        }
        if (!errors.isEmpty()) {
            throw new IllegalArgumentException("Поля не прошли проверку: " + String.join("; ", errors));
        }
    }
}
