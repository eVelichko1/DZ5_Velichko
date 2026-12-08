package ru.otus.homework.webdriver;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.Duration;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.Map;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtensionContext;
import org.junit.jupiter.api.extension.RegisterExtension;
import org.junit.jupiter.api.extension.TestWatcher;
import org.openqa.selenium.OutputType;
import org.openqa.selenium.TakesScreenshot;
import org.openqa.selenium.WebDriver;
import ru.otus.homework.webdriver.config.TestParameters;
import ru.otus.homework.webdriver.driver.ChromeDriverFactory;
import ru.otus.homework.webdriver.driver.ChromeLaunchMode;
import ru.otus.homework.webdriver.form.FormConstraints;
import ru.otus.homework.webdriver.form.FormData;
import ru.otus.homework.webdriver.form.PasswordConfirmation;
import ru.otus.homework.webdriver.pages.LargeFormPage;

class LargeFormTest {

    private static final Logger log = LogManager.getLogger(LargeFormTest.class);
    private static final Path LOG_FILE = Path.of("logs", "webdriver-test.log");
    private static final String PASSWORDS_MATCH = "Пароль и подтверждение совпадают";

    private WebDriver driver;

    @RegisterExtension
    final TestWatcher screenshots = new TestWatcher() {
        @Override
        public void testFailed(ExtensionContext context, Throwable cause) {
            saveScreenshot(context.getRequiredTestMethod().getName());
        }
    };

    @BeforeEach
    void openBrowser() {
        driver = ChromeDriverFactory.create(ChromeLaunchMode.HEADLESS);
    }

    @AfterEach
    void closeBrowser() {
        if (driver != null) {
            driver.quit();
        }
    }

    @Test
    @DisplayName("Форма: все поля уходят на страницу результата, пароль совпадает с подтверждением")
    void submittedPageShowsEveryEnteredField() throws IOException {
        String login = TestParameters.login();
        String password = TestParameters.password();
        String confirmation = TestParameters.passwordConfirmation();

        log.info("Логин и пароль получены");
        PasswordConfirmation.requireMatch(password, confirmation);
        log.info(PASSWORDS_MATCH);

        FormData data = FormData.forAccount(login, password);
        FormConstraints.check(data);
        log.info("Поля формы прошли проверку до ввода");

        LargeFormPage page = new LargeFormPage(driver);
        log.info("Открываю {}", page.url());
        page.open();
        assertThat(page.heading()).isEqualTo("Large Form");

        page.fill(data);
        assertThat(page.experienceLabel()).isEqualTo(Integer.toString(data.experience()));
        assertThat(page.formIsValid()).isTrue();
        log.info("Браузер принял форму, нажимаю Submit");
        page.clickSubmit();
        page.waitUntilSubmitted();

        assertThat(page.heading()).isEqualTo("Form Submitted");
        Map<String, String> actual = page.submittedFields();
        log.info("Страница показала отправленные поля: {}", actual);
        assertThat(actual).containsExactlyEntriesOf(data.expectedOnResultPage());

        String logs = Files.readString(LOG_FILE);
        assertThat(logs).contains(PASSWORDS_MATCH);
    }

    @Test
    @DisplayName("Пароль не совпадает с подтверждением — форма не отправляется")
    void mismatchedPasswordConfirmationDoesNotSubmit() {
        String password = TestParameters.password();
        String wrongConfirmation = password + "x";

        LargeFormPage page = new LargeFormPage(driver);
        page.open();
        log.info("Открыта форма, сверяю пароль с заведомо другим подтверждением");
        assertThat(PasswordConfirmation.matches(password, wrongConfirmation)).isFalse();
        assertThatThrownBy(() -> PasswordConfirmation.requireMatch(password, wrongConfirmation))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessageContaining("не совпадают");

        log.info("Подтверждение не совпало, кнопка Submit не нажимается");
        assertThat(page.isSubmitted()).isFalse();
        assertThat(page.heading()).isEqualTo("Large Form");
    }

    @Test
    @DisplayName("Браузер не отправляет форму с некорректным email")
    void invalidEmailStaysOnTheForm() {
        LargeFormPage page = new LargeFormPage(driver);
        page.open();
        page.setEmail("not-an-email");

        log.info("Email не прошёл проверку браузера: {}", page.emailValidationMessage());
        assertThat(page.formIsValid()).isFalse();
        assertThat(page.emailValidationMessage()).isNotBlank();

        page.clickSubmit();
        assertThat(page.submittedWithin(Duration.ofSeconds(2))).isFalse();
        assertThat(page.heading()).isEqualTo("Large Form");
    }

    @Test
    @DisplayName("Браузер не отправляет форму, если возраст больше 120")
    void ageAboveMaximumStaysOnTheForm() {
        LargeFormPage page = new LargeFormPage(driver);
        page.open();
        page.setAge("121");

        log.info("Возраст не прошёл проверку браузера: {}", page.ageValidationMessage());
        assertThat(page.formIsValid()).isFalse();
        assertThat(page.ageValidationMessage()).isNotBlank();

        page.clickSubmit();
        assertThat(page.submittedWithin(Duration.ofSeconds(2))).isFalse();
        assertThat(page.heading()).isEqualTo("Large Form");
    }

    private void saveScreenshot(String name) {
        if (!(driver instanceof TakesScreenshot screenshot)) {
            return;
        }
        try {
            Path directory = Path.of("target", "screenshots");
            Files.createDirectories(directory);
            String stamp = LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyyMMdd-HHmmss"));
            Path file = directory.resolve(name + "-" + stamp + ".png");
            Files.write(file, screenshot.getScreenshotAs(OutputType.BYTES));
            log.info("Снимок падения: {}", file.toAbsolutePath());
        } catch (IOException | RuntimeException ignored) {
            // Снимок нужен только для разбора падения и не должен скрывать исходную ошибку.
        }
    }
}
