package ru.otus.homework.webdriver.form;

/**
 * На странице одно поле пароля. Подтверждение передаётся при запуске
 * и сверяется с паролем до отправки формы.
 */
public final class PasswordConfirmation {

    private PasswordConfirmation() {
    }

    public static boolean matches(String password, String confirmation) {
        return password != null
                && confirmation != null
                && !password.isEmpty()
                && password.equals(confirmation);
    }

    public static void requireMatch(String password, String confirmation) {
        if (!matches(password, confirmation)) {
            throw new IllegalArgumentException("Пароль и подтверждение пароля не совпадают");
        }
    }

    /**
     * Страница результата заменяет пароль звёздочками по числу символов.
     */
    public static String mask(String password) {
        return "*".repeat(password.codePointCount(0, password.length()));
    }
}
