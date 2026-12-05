package ru.otus.homework.webdriver.config;

import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.util.Properties;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

/**
 * Логин и пароль не записаны в Java-коде. Сначала читаются параметры запуска,
 * затем файл {@code credentials.properties} на classpath: его подхватывает
 * и Maven, и запуск теста из IDE.
 * Системные свойства: {@code login}, {@code password}, {@code passwordConfirm}
 * (дополнительно принимается {@code password.confirm}).
 * Переменные окружения: {@code LOGIN}, {@code PASSWORD}, {@code PASSWORD_CONFIRM}.
 */
public final class TestParameters {

    private static final Logger log = LogManager.getLogger(TestParameters.class);
    private static final String FILE = "credentials.properties";
    private static final Properties FILE_VALUES = loadFile();

    private static final String USAGE = "mvn test -Dlogin=<email> -Dpassword=<пароль> -DpasswordConfirm=<тот же пароль>";

    private static String login;
    private static String password;
    private static String passwordConfirmation;

    private TestParameters() {
    }

    public static String login() {
        if (login == null) {
            login = required("login", null, "LOGIN");
        }
        return login;
    }

    public static String password() {
        if (password == null) {
            password = required("password", null, "PASSWORD");
        }
        return password;
    }

    public static String passwordConfirmation() {
        if (passwordConfirmation == null) {
            passwordConfirmation = required("passwordConfirm", "password.confirm", "PASSWORD_CONFIRM");
        }
        return passwordConfirmation;
    }

    private static String required(String property, String alternateProperty, String environment) {
        String value = nonBlank(System.getProperty(property));
        if (value == null && alternateProperty != null) {
            value = nonBlank(System.getProperty(alternateProperty));
        }
        if (value != null) {
            log.info("Параметр {} передан при запуске", property);
            return value;
        }
        value = nonBlank(System.getenv(environment));
        if (value != null) {
            log.info("Параметр {} передан переменной окружения {}", property, environment);
            return value;
        }
        value = nonBlank(FILE_VALUES.getProperty(property));
        if (value == null && alternateProperty != null) {
            value = nonBlank(FILE_VALUES.getProperty(alternateProperty));
        }
        if (value != null) {
            log.info("Параметр {} прочитан из {}", property, FILE);
            return value;
        }
        throw new IllegalStateException(
                "Не задан параметр " + property + ". Укажите его при запуске или в src/test/resources/"
                        + FILE + ". Запуск: " + USAGE
        );
    }

    private static Properties loadFile() {
        Properties properties = new Properties();
        InputStream input = TestParameters.class.getClassLoader().getResourceAsStream(FILE);
        if (input == null) {
            return properties;
        }
        try (InputStream stream = input;
                InputStreamReader reader = new InputStreamReader(stream, StandardCharsets.UTF_8)) {
            properties.load(reader);
        } catch (IOException exception) {
            throw new IllegalStateException("Не удалось прочитать " + FILE, exception);
        }
        return properties;
    }

    private static String nonBlank(String value) {
        if (value == null || value.isBlank()) {
            return null;
        }
        return value;
    }
}
