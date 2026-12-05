package ru.otus.homework.webdriver.pages;

import java.time.Duration;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import org.openqa.selenium.By;
import org.openqa.selenium.JavascriptExecutor;
import org.openqa.selenium.Keys;
import org.openqa.selenium.TimeoutException;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.Select;
import org.openqa.selenium.support.ui.WebDriverWait;
import ru.otus.homework.webdriver.form.FormData;

public class LargeFormPage extends BasePage<LargeFormPage> {

    private static final By FORM = By.id("large-form");
    private static final By HEADING = By.cssSelector("#content h3");
    private static final By FIRST_NAME = By.id("first-name");
    private static final By LAST_NAME = By.id("last-name");
    private static final By EMAIL = By.cssSelector("input[name='email']");
    private static final By PASSWORD = By.cssSelector("input[name='password']");
    private static final By NICKNAME = By.cssSelector("input[name='nickname']");
    private static final By BIRTHDAY = By.id("birthday");
    private static final By AGE = By.cssSelector("input[name='age']");
    private static final By COUNTRY = By.id("country");
    private static final By LANGUAGES = By.cssSelector("select[name='languages[]']");
    private static final By BIO = By.id("bio");
    private static final By EXPERIENCE = By.id("experience");
    private static final By EXPERIENCE_VALUE = By.id("experience-value");
    private static final By COLOR = By.cssSelector("input[name='color']");
    private static final By TERMS = By.id("terms");
    private static final By SUBMIT = By.id("submit");
    private static final By SUBMITTED_TABLE = By.id("submitted-data");

    public LargeFormPage(WebDriver driver) {
        super(driver);
    }

    @Override
    protected String path() {
        return "/large_form";
    }

    @Override
    protected void waitForPage() {
        wait.until(ExpectedConditions.visibilityOfElementLocated(FORM));
        wait.until(ExpectedConditions.visibilityOfElementLocated(SUBMIT));
    }

    @Override
    protected LargeFormPage self() {
        return this;
    }

    public String heading() {
        return wait.until(ExpectedConditions.visibilityOfElementLocated(HEADING)).getText().trim();
    }

    public void fill(FormData data) {
        type(FIRST_NAME, data.firstName(), false);
        type(LAST_NAME, data.lastName(), false);
        type(EMAIL, data.email(), false);
        type(PASSWORD, data.password(), true);
        type(NICKNAME, data.nickname(), false);
        setControlledValue(BIRTHDAY, data.birthday());
        type(AGE, Integer.toString(data.age()), false);
        selectByValue(COUNTRY, data.country());
        selectVisible(LANGUAGES, data.languages());
        type(BIO, data.bio(), false);
        chooseContact(data.contact());
        for (String interest : List.of("testing", "automation", "devops")) {
            setChecked(interestBox(interest), data.interests().contains(interest));
        }
        setControlledValue(EXPERIENCE, Integer.toString(data.experience()));
        setControlledValue(COLOR, data.color());
        setChecked(wait.until(ExpectedConditions.elementToBeClickable(TERMS)), data.acceptTerms());
    }

    public boolean formIsValid() {
        Object valid = javascript(
                "return document.getElementById('large-form').checkValidity();"
        );
        return Boolean.TRUE.equals(valid);
    }

    public String emailValidationMessage() {
        return validationMessage(EMAIL);
    }

    public String ageValidationMessage() {
        return validationMessage(AGE);
    }

    public void setEmail(String email) {
        type(EMAIL, email, false);
    }

    public void setAge(String age) {
        type(AGE, age, false);
    }

    public void clickSubmit() {
        WebElement button = wait.until(ExpectedConditions.elementToBeClickable(SUBMIT));
        scrollIntoView(button);
        button.click();
    }

    public void waitUntilSubmitted() {
        wait.until(ExpectedConditions.textToBe(HEADING, "Form Submitted"));
        wait.until(ExpectedConditions.visibilityOfElementLocated(SUBMITTED_TABLE));
    }

    public boolean submittedWithin(Duration timeout) {
        try {
            new WebDriverWait(driver, timeout).until(webDriver -> isSubmitted());
            return true;
        } catch (TimeoutException exception) {
            return false;
        }
    }

    public boolean isSubmitted() {
        List<WebElement> tables = driver.findElements(SUBMITTED_TABLE);
        return !tables.isEmpty() && tables.getFirst().isDisplayed();
    }

    public Map<String, String> submittedFields() {
        wait.until(ExpectedConditions.visibilityOfElementLocated(SUBMITTED_TABLE));
        Map<String, String> fields = new LinkedHashMap<>();
        for (WebElement row : driver.findElements(By.cssSelector("#submitted-data tbody tr"))) {
            List<WebElement> cells = row.findElements(By.tagName("td"));
            fields.put(cells.get(0).getText().trim(), cells.get(1).getText().trim());
        }
        return fields;
    }

    public String experienceLabel() {
        return wait.until(ExpectedConditions.visibilityOfElementLocated(EXPERIENCE_VALUE)).getText().trim();
    }

    private void type(By locator, String value, boolean secret) {
        WebElement element = wait.until(ExpectedConditions.elementToBeClickable(locator));
        scrollIntoView(element);
        element.sendKeys(Keys.chord(Keys.CONTROL, "a"));
        element.sendKeys(Keys.BACK_SPACE);
        element.sendKeys(value);
        String actual = element.getAttribute("value");
        if (!value.equals(actual)) {
            throw new IllegalStateException(secret
                    ? "Поле пароля не приняло введённое значение"
                    : "Поле не приняло значение «" + value + "»");
        }
    }

    /**
     * Дата, ползунок и цвет в headless Chrome надёжнее задаются свойством value.
     * Событие input обновляет подпись лет опыта рядом с ползунком.
     */
    private void setControlledValue(By locator, String value) {
        WebElement element = wait.until(ExpectedConditions.visibilityOfElementLocated(locator));
        scrollIntoView(element);
        Object actual = javascript(
                "const element = arguments[0];"
                        + "const value = arguments[1];"
                        + "const descriptor = Object.getOwnPropertyDescriptor("
                        + "Object.getPrototypeOf(element), 'value');"
                        + "descriptor.set.call(element, value);"
                        + "element.dispatchEvent(new Event('input', {bubbles: true}));"
                        + "element.dispatchEvent(new Event('change', {bubbles: true}));"
                        + "return element.value;",
                element,
                value
        );
        if (!value.equals(actual)) {
            throw new IllegalStateException("Поле не приняло значение «" + value + "»");
        }
    }

    private void selectByValue(By locator, String value) {
        WebElement element = wait.until(ExpectedConditions.elementToBeClickable(locator));
        scrollIntoView(element);
        new Select(element).selectByValue(value);
    }

    private void selectVisible(By locator, List<String> values) {
        WebElement element = wait.until(ExpectedConditions.elementToBeClickable(locator));
        scrollIntoView(element);
        Select select = new Select(element);
        select.deselectAll();
        for (String value : values) {
            select.selectByVisibleText(value);
        }
    }

    private void chooseContact(String contact) {
        WebElement radio = wait.until(ExpectedConditions.elementToBeClickable(
                By.cssSelector("input[type='radio'][name='contact'][value='" + contact + "']")
        ));
        scrollIntoView(radio);
        if (!radio.isSelected()) {
            radio.click();
        }
    }

    private WebElement interestBox(String interest) {
        return wait.until(ExpectedConditions.elementToBeClickable(
                By.cssSelector("input[name='interests[]'][value='" + interest + "']")
        ));
    }

    private void setChecked(WebElement checkbox, boolean checked) {
        scrollIntoView(checkbox);
        if (checkbox.isSelected() != checked) {
            checkbox.click();
        }
    }

    private String validationMessage(By locator) {
        WebElement element = wait.until(ExpectedConditions.visibilityOfElementLocated(locator));
        Object message = javascript("return arguments[0].validationMessage;", element);
        return message == null ? "" : message.toString().trim();
    }

    private Object javascript(String script, Object... arguments) {
        if (!(driver instanceof JavascriptExecutor executor)) {
            throw new IllegalStateException("Драйвер не выполняет JavaScript");
        }
        return executor.executeScript(script, arguments);
    }
}
